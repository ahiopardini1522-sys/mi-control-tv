package com.ahio.controltcl.net

import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream

/** Escritor mínimo de protobuf (lo justo para hablar con la tele). */
class Pb {
    private val out = ByteArrayOutputStream()

    private fun varint(value: Long) {
        var v = value
        while (true) {
            if ((v and 0x7FL.inv()) == 0L) {
                out.write(v.toInt())
                return
            }
            out.write(((v and 0x7FL) or 0x80L).toInt())
            v = v ushr 7
        }
    }

    fun int(field: Int, value: Int): Pb {
        varint((field shl 3).toLong())
        varint(value.toLong() and 0xFFFFFFFFL)
        return this
    }

    fun bytes(field: Int, value: ByteArray): Pb {
        varint(((field shl 3) or 2).toLong())
        varint(value.size.toLong())
        out.write(value, 0, value.size)
        return this
    }

    fun str(field: Int, value: String): Pb = bytes(field, value.toByteArray(Charsets.UTF_8))

    fun msg(field: Int, value: Pb): Pb = bytes(field, value.build())

    fun build(): ByteArray = out.toByteArray()
}

/** Lector mínimo de protobuf. */
class PbMsg(data: ByteArray) {
    private val fields = HashMap<Int, MutableList<Any>>()

    init {
        var i = 0
        loop@ while (i < data.size) {
            val (tag, afterTag) = readVarint(data, i)
            i = afterTag
            val field = (tag ushr 3).toInt()
            when ((tag and 7L).toInt()) {
                0 -> {
                    val (v, next) = readVarint(data, i)
                    i = next
                    add(field, v)
                }
                2 -> {
                    val (len, next) = readVarint(data, i)
                    i = next
                    val end = i + len.toInt()
                    if (len < 0 || end > data.size) break@loop
                    add(field, data.copyOfRange(i, end))
                    i = end
                }
                1 -> i += 8
                5 -> i += 4
                else -> break@loop
            }
        }
    }

    private fun add(field: Int, v: Any) {
        fields.getOrPut(field) { mutableListOf() }.add(v)
    }

    fun has(field: Int): Boolean = fields.containsKey(field)

    fun int(field: Int, default: Long = 0L): Long = (fields[field]?.firstOrNull() as? Long) ?: default

    fun msg(field: Int): PbMsg? = (fields[field]?.firstOrNull() as? ByteArray)?.let { PbMsg(it) }

    companion object {
        fun readVarint(d: ByteArray, start: Int): Pair<Long, Int> {
            var result = 0L
            var shift = 0
            var i = start
            while (i < d.size && shift < 64) {
                val b = d[i].toInt() and 0xFF
                i++
                result = result or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) break
                shift += 7
            }
            return result to i
        }
    }
}

/** Cada mensaje va precedido por su largo (varint). */
object Frame {
    fun write(out: OutputStream, payload: ByteArray) {
        synchronized(out) {
            val header = ByteArrayOutputStream()
            var x = payload.size
            while (x >= 0x80) {
                header.write((x and 0x7F) or 0x80)
                x = x ushr 7
            }
            header.write(x)
            out.write(header.toByteArray() + payload)
            out.flush()
        }
    }

    fun read(input: InputStream): ByteArray {
        var len = 0
        var shift = 0
        while (true) {
            val b = input.read()
            if (b < 0) throw EOFException("La tele cerró la conexión")
            len = len or ((b and 0x7F) shl shift)
            if ((b and 0x80) == 0) break
            shift += 7
            if (shift > 28) throw EOFException("Mensaje inválido")
        }
        val buf = ByteArray(len)
        var off = 0
        while (off < len) {
            val n = input.read(buf, off, len - off)
            if (n < 0) throw EOFException("La tele cerró la conexión")
            off += n
        }
        return buf
    }
}
