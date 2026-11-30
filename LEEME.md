# Control TCL — Etapa 1

Control remoto para la tele TCL (Android TV / Google TV) desde el celular, por wifi.

## Qué trae esta etapa
- Busca sola las teles en el wifi (o escribís la IP a mano).
- Emparejamiento con el código de 6 caracteres que muestra la tele (se hace una sola vez).
- Encender/apagar, Entrada (HDMI), Ajustes, Inicio, Atrás, Menú.
- Flechas y OK (si mantenés apretado, repite).
- Volumen +/−, silencio, canal +/−, Guía, Info, TV, último canal, subtítulos.
- Play/pausa, adelantar, retroceder, anterior, siguiente, stop.
- Botones rojo, verde, amarillo y azul, teclado numérico.
- Teclado para escribir en los buscadores de la tele.
- Accesos directos: YouTube, Netflix, Prime Video, Disney+, Max, Spotify.
- Se reconecta sola a la última tele.

## Cómo sacar el APK (sin instalar nada en la compu)
1. En GitHub creá un repositorio nuevo, por ejemplo `control-tcl`.
2. Descomprimí el zip y subí **todo el contenido** de la carpeta `ControlTCL`
   (incluida la carpeta oculta `.github`) con *Add file → Upload files*.
3. Entrá a la pestaña **Actions**. Se pone a compilar solo (unos 5 minutos).
   Si no arranca, elegí "Compilar APK" → *Run workflow*.
4. Cuando termine con la tilde verde, abrí la ejecución y bajá **ControlTCL-APK**.
   Adentro está `ControlTCL.apk`. Pasalo al celular e instalalo.

## Primera vez
1. Celular y tele en el mismo wifi, tele prendida.
2. Abrí la app y tocá tu TCL en la lista.
3. En la tele aparece un código de 6 caracteres: escribilo en el celular.
4. Listo. Las próximas veces conecta directo.

Si una app de los accesos directos no abre, avisame y cambio el enlace.
