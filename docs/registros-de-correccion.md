# Registros de corrección · Hangman

Ambas correcciones están en el commit
[`f256e1a`](https://github.com/Giordy-col/hangman/commit/f256e1a3cf86f6e0b66c280ceb39d53a42379bbf).
Se detectaron al ejecutar la [matriz de pruebas](matriz-de-pruebas.md).

---

## R-01 · Mensaje engañoso cuando `palabras.txt` está vacío (prueba G-05)

**Problema.** Si `palabras.txt` existe pero no tiene palabras, la interfaz mostraba
«No se pudo leer palabras.txt: El archivo palabras.txt está vacío». El archivo **sí** se
podía leer. El mensaje confunde al usuario, porque lo lleva a revisar permisos en vez
de agregar palabras.

**Pasos para reproducirlo.**
1. Reemplazar `palabras.txt` por un archivo con solo líneas en blanco.
2. Ejecutar `Main`, escribir un nombre válido y pulsar **Nueva partida**.
3. Leer el mensaje. Evidencia: [antes](evidencias/P05-palabras-vacio-ANTES.jpg).

**Causa.** `RepositorioPalabras.elegirPalabraAleatoria()` lanzaba una `IOException`
genérica para el archivo vacío. En `HangmanController.onNuevaPartida()` esa excepción
caía en el mismo `catch (IOException e)` que los errores de lectura reales, y ese
`catch` antepone «No se pudo leer palabras.txt:».

**Cambio.**
- Nueva clase `ArchivoVacioException extends IOException` en el modelo.
- `RepositorioPalabras` lanza `ArchivoVacioException` cuando no hay palabras.
- `HangmanController` la captura **antes** que la `IOException` general, con su propio mensaje:
  «El archivo palabras.txt está vacío. Agrega al menos una palabra (una por línea) y pulsa «Nueva partida».»

**Resultado de la nueva prueba.** Con las mismas condiciones aparece el mensaje nuevo,
no se crea ninguna partida y *Nueva partida* sigue disponible. Evidencia:
[después](evidencias/P05-palabras-vacio-DESPUES.jpg).

---

## R-02 · Error de guardado sin explicación (prueba G-09)

**Problema.** Cuando no se puede escribir `historial.txt`, el resultado de la partida
seguía visible (correcto), pero el mensaje decía solo
«No se pudo guardar el resultado en historial.txt: historial.txt». El usuario no sabe
qué pasó ni si la partida quedó registrada.

**Pasos para reproducirlo.**
1. Crear una **carpeta** llamada `historial.txt` en la raíz del proyecto.
2. Ejecutar `Main`, iniciar una partida y terminarla (ganar o perder).
3. Leer el mensaje bajo el resultado. Evidencia: [antes](evidencias/P09-fallo-guardado-ANTES.jpg).

**Causa.** El controlador armaba el mensaje con `e.getMessage()`. En las excepciones
de `java.nio.file` (`AccessDeniedException`, `NoSuchFileException`, etc.)
`getMessage()` devuelve solo la **ruta del archivo**, no el motivo. En Windows, escribir
sobre una carpeta produce una `AccessDeniedException`.

**Cambio.** Nuevo método privado `describirError(IOException e)` en `HangmanController`.
Traduce el tipo de excepción a una causa entendible:

- `NoSuchFileException`: «el archivo no existe».
- `AccessDeniedException`: «no hay permiso para usar el archivo (puede estar bloqueado, ser de solo lectura o ser una carpeta)».
- `FileSystemException` con motivo: el motivo del sistema operativo.
- Cualquier otra excepción: su mensaje.

Se usa en `finalizarPartida()` (guardar) y en `onVerHistorial()` (leer). Al guardar, el
mensaje agrega «Esta partida no quedó registrada.».

**Resultado de la nueva prueba.** Con las mismas condiciones se ve
«Victoria · La palabra era: CONTROLADOR» y debajo: «No se pudo guardar el resultado en
historial.txt: no hay permiso para usar el archivo (puede estar bloqueado, ser de solo
lectura o ser una carpeta). Esta partida no quedó registrada.». Evidencia:
[después](evidencias/P09-fallo-guardado-DESPUES.jpg).
