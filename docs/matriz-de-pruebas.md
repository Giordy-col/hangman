# Matriz de pruebas · Hangman (Miniproyecto 2)

**Repositorio:** https://github.com/Giordy-col/hangman  
**Ejecución:** 1 y 2 de diciembre de 2026, Windows 11, IntelliJ IDEA 2026.2.3, JavaFX 17.0.10 (ejecutado con `Main` desde IntelliJ).  
**Estados:** ✅ Pasa · ⚠️ Pasa con defecto (ver registro de corrección)

> **Cómo se simularon los fallos de archivo:** `palabras.txt` e `historial.txt` se renombraron temporalmente (archivo ausente), se reemplazaron por un archivo con solo líneas en blanco (archivo vacío) o por una **carpeta con el mismo nombre** (archivo que no se puede leer ni escribir). Al terminar cada prueba se restauraron los archivos originales.

## Parte 2 · Vista y controlador

| ID | Escenario | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| G-01 | Nombre vacío | Programa recién abierto, campo *Jugador* vacío | Pulsar **Nueva partida** | No inicia la partida y pide el nombre | Mensaje «Escribe el nombre del jugador antes de iniciar.»; no aparecen casillas; intentos 6 de 6 | ✅ | [captura](evidencias/P01-nombre-vacio.jpg) |
| G-02 | Nombre con coma | Campo *Jugador* = `Ana,Maria` | Pulsar **Nueva partida** | No inicia y explica que no se permiten comas | Mensaje «El nombre no puede contener comas.»; no aparecen casillas | ✅ | [captura](evidencias/P02-nombre-con-coma.jpg) |
| G-03 | Ver historial antes de que exista | `historial.txt` no existe | Pulsar **Ver historial** | Indica que no hay partidas guardadas, sin error | La lista muestra «No hay partidas guardadas.» | ✅ | [captura](evidencias/P03-historial-no-existe.jpg) |
| G-04 | `palabras.txt` ausente | Archivo renombrado; nombre `Giordy` | Pulsar **Nueva partida** | Mensaje de archivo faltante; *Nueva partida* sigue disponible | «No se encontró el archivo palabras.txt. Agrégalo y pulsa «Nueva partida» otra vez.» | ✅ | [captura](evidencias/P04-palabras-ausente.jpg) |
| G-05 | `palabras.txt` vacío | Archivo con solo 2 líneas en blanco | Pulsar **Nueva partida** | Mensaje claro de archivo vacío | **1.ª ejecución:** «No se pudo leer palabras.txt: El archivo palabras.txt está vacío» (el archivo sí se leyó: mensaje engañoso). **Tras R-01:** «El archivo palabras.txt está vacío. Agrega al menos una palabra (una por línea) y pulsa «Nueva partida».» | ⚠️ → ✅ | [antes](evidencias/P05-palabras-vacio-ANTES.jpg) · [después](evidencias/P05-palabras-vacio-DESPUES.jpg) |
| G-06 | `palabras.txt` inaccesible | `palabras.txt` es una carpeta | Pulsar **Nueva partida** | Mensaje de que no se puede leer; *Nueva partida* sigue disponible | «No hay permiso para leer palabras.txt. Revisa el archivo y vuelve a intentar.» | ✅ | [captura](evidencias/P06-palabras-inaccesible.jpg) |
| G-07 | Reintentar sin cerrar el programa | Después de G-06 se restaura `palabras.txt` | Pulsar **Nueva partida** otra vez | La partida inicia sin reiniciar la aplicación | Inicia: 7 casillas vacías, «Intentos restantes: 6 de 6 · Errores: 0» | ✅ | [captura](evidencias/P07-reintento-sin-reiniciar.jpg) |
| G-08 | Dato inválido | Partida en curso, 6 intentos | Teclear `5` y luego `#` | Informa dato inválido y **no** descuenta intentos | ««5» no es una letra válida…» y ««#» no es una letra válida…»; intentos **6 → 6** | ✅ | [con 5](evidencias/P08a-dato-invalido-5.jpg) · [con #](evidencias/P08b-dato-invalido-numeral.jpg) |
| G-09 | Fallo al guardar el historial | `historial.txt` es una carpeta; partida con «palabra» | Completar la palabra (victoria) | Se informa el error y el resultado **sigue visible** | **1.ª ejecución:** «Victoria · La palabra era: PALABRA» visible, pero el error decía solo «…historial.txt: historial.txt». **Tras R-02:** «…no hay permiso para usar el archivo (puede estar bloqueado, ser de solo lectura o ser una carpeta). Esta partida no quedó registrada.» | ⚠️ → ✅ | [antes](evidencias/P09-fallo-guardado-ANTES.jpg) · [después](evidencias/P09-fallo-guardado-DESPUES.jpg) |
| G-10 | Teclear después del resultado | Partida ganada (G-09) | Teclear `z` | No cambia la partida | «La partida terminó. Pulsa «Nueva partida» para jugar otra vez.»; casillas y letras probadas sin cambios (no aparece Z) | ✅ | [captura](evidencias/P10-tecla-tras-resultado.jpg) |
| G-11 | El resultado se guarda una sola vez | `historial.txt` restaurado con **5 líneas** | Ganar «computador», teclear `x` y pulsar **Ver historial** | Se agrega exactamente 1 línea; la letra posterior no agrega otra | `historial.txt` pasó de 5 a **6 líneas**; última línea `Giordy,computador,Victoria,3`; las 5 anteriores se conservan | ✅ | [captura](evidencias/P11-historial-una-linea.jpg) |
| G-12 | Derrota al sexto error | Partida con «evento» | Teclear 6 letras que no están (A, I, U, L, W, R) | «Derrota», palabra revelada, intentos 0 | «Derrota · La palabra era: EVENTO»; letras faltantes en rojo; «Intentos restantes: 0 de 6 · Errores: 6» | ✅ | [captura](evidencias/G12-derrota-sexto-error.png) |

## Parte 1 · Modelo y archivos

| ID | Escenario | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| C-01 | Letra repetida dentro de la palabra | `palabras.txt` temporal con **solo** `programa`; jugador `santiago` | Nueva partida y teclear `a`, luego `r` | Cada letra revela todas sus posiciones a la vez, sin descontar intentos | `a`: `_ _ _ _ _ A _ A`, «¡Bien! La letra A aparece 2 veces.». `r`: «La letra R aparece 2 veces.». Intentos 6 de 6 | ✅ | [con a](evidencias/C01a-letra-repetida-a.png) · [con r](evidencias/C01b-letra-repetida-r.png) |
| C-02 | Letra incorrecta y repetida | Después de C-01, 6 intentos | Teclear `z` y luego `z` otra vez | 1.ª vez: 6 → 5. 2.ª vez: 5 → 5 y aviso de letra repetida | 1.ª: «La letra Z no está en la palabra. Pierdes un intento.», intentos **6 → 5**. 2.ª: «Ya probaste la letra Z. No se descuentan intentos.», intentos **5 → 5** | ✅ | [1.ª vez](evidencias/C02a-letra-incorrecta-z.png) · [2.ª vez](evidencias/C02b-letra-repetida-sin-descuento.png) |
| C-03 | Victoria | Después de C-02 | Completar la palabra y teclear una letra más | «Victoria», palabra revelada; una letra más no cambia la partida | «Victoria · La palabra era: PROGRAMA»; la tecla posterior solo muestra «La partida terminó. Pulsa «Nueva partida» para jugar otra vez.» | ✅ | [victoria](evidencias/C03a-victoria.png) · [tecla después](evidencias/C03b-tecla-tras-victoria.png) |
| C-04 | Dos partidas seguidas | Después de C-03 | Pulsar **Nueva partida**, perder con 6 letras incorrectas (Z X Q W K J) y pulsar **Ver historial** | La partida nueva reinicia casillas, letras e intentos; queda una línea por partida | Al iniciar: casillas vacías, 6 de 6, letras probadas «-». Derrota al sexto error. `historial.txt` quedó con `santiago,programa,Victoria,1` y `santiago,programa,Derrota,6`: la primera se conserva | ✅ | [nueva partida](evidencias/C04a-nueva-partida-reinicia.png) · [derrota](evidencias/C04b-derrota-sexto-error.png) · [Ver historial](evidencias/C04c-historial-dos-partidas.png) · [archivo](evidencias/C04d-historial-archivo.png) |

## Resumen

- **Parte 2:** 12 pruebas ejecutadas; 10 pasaron en la primera ejecución y 2 mostraron defectos en los mensajes (G-05 y G-09). Se corrigieron y la nueva prueba pasó (ver [registros de corrección](registros-de-correccion.md)).
- **Parte 1:** 4 pruebas ejecutadas; las 4 pasaron en la primera ejecución.
- **Total:** 16 pruebas; 14 pasaron en la primera ejecución y 2 se corrigieron (R-01 y R-02).
