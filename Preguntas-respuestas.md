# Posibles respuestas a las preguntas de evaluación

Estas respuestas son orientativas. Sirven como referencia de corrección, pero no son la única forma válida de responder. El alumnado puede usar otros nombres o pequeñas variaciones si la solución mantiene las mismas responsabilidades.

## UD1, RA1: Estructura de un programa informático

1. Identifica los bloques principales de tu solución (`Main`, parser de argumentos, aplicación, lector, procesador, escritor y modelos). Explica qué responsabilidad tiene cada bloque y por qué no debe estar todo el código dentro de `main`.

Respuesta a pregunta 1:

Una respuesta correcta debería identificar al menos estos bloques: `Main`, `ArgumentParser`, `PhotoRenamerApp`, `InputFileReader`, `PhotoProcessor`, `ScriptWriter` y los modelos (`TripInput`, `PhotoFile`, `RenameCommand`, `ProcessingResult`, etc.). `Main` solo debe arrancar el programa; `ArgumentParser` valida argumentos; `PhotoRenamerApp` coordina el caso de uso; `InputFileReader` lee y valida el fichero; `PhotoProcessor` transforma fotos en comandos; `ScriptWriter` genera el `.sh`; y los modelos guardan datos del dominio. No debe estar todo en `main` porque mezclaría entrada, validación, procesamiento y salida, haciendo el código difícil de probar, mantener y explicar.

2. Localiza en tu solución ejemplos de variables, constantes o literales, operadores y conversiones de tipos. Explica para qué se usan en el procesamiento de nombres, fechas, contadores y rutas de fichero.

Respuesta a pregunta 2:

Una respuesta correcta puede citar variables como `inputPath`, `place`, `smartphoneFiles`, `reflexFiles`, `commands` o `index`. Como constantes o literales pueden aparecer patrones de expresiones regulares, extensiones como `.jpg`, `.sh`, prefijos como `IMG_` o `P`, y el relleno `"0"` para formar nombres como `Paris_003.jpg`. Los operadores aparecen al concatenar listas, comparar condiciones, calcular errores (`read - correct`) o construir cadenas. Las conversiones pueden aparecer al transformar un `String` en `Path`, extraer partes numéricas de una fecha, convertir un índice a `String` y aplicar `padStart(3, '0')`.

## UD2, RA3: Estructuras de control, depuración y excepciones

3. Explica qué estructuras de selección y repetición aparecen en tu solución para validar argumentos, recorrer listas de fotos, detectar formatos incorrectos y generar los comandos `mv`.

Respuesta a pregunta 3:

Una respuesta correcta debe mencionar estructuras de selección como `if`, `when` o validaciones con condiciones para comprobar número de argumentos, existencia del fichero, número de líneas y formato de cada nombre. También debe mencionar estructuras de repetición o recorridos de colecciones, por ejemplo `for`, `map`, `mapNotNull`, `forEach`, `filter`, `sortedBy` o `mapIndexed`, usadas para recorrer fotos, crear objetos válidos, ordenar por `orderKey` y generar comandos `mv`.

4. Describe qué excepciones o errores controla tu programa cuando el fichero de entrada no existe, tiene menos de tres líneas o contiene nombres de foto con formato incorrecto. Indica en qué clase gestionas cada caso.

Respuesta a pregunta 4:

Una respuesta correcta debería separar errores de argumentos, lectura y formato. `ArgumentParser` puede controlar que haya exactamente un argumento. `InputFileReader` puede controlar que el fichero exista, que pueda leerse y que tenga exactamente tres líneas. `PhotoProcessor` o las clases de foto pueden controlar nombres que no cumplen el patrón, fechas inválidas u horas inválidas. Los errores deben mostrarse por consola con mensajes claros y contarse en las estadísticas sin detener necesariamente todo el procesamiento si solo fallan algunas fotos.

## UD3, RA6: Tipos avanzados de datos y colecciones

5. Explica qué colecciones utilizas para almacenar las fotos de smartphone, las fotos réflex y la lista final de comandos. Justifica por qué usas la que usas y no otra.

Respuesta a pregunta 5:

Una respuesta correcta puede justificar el uso de `List<String>` para los nombres leídos, `List<PhotoFile>` para las fotos válidas y `List<RenameCommand>` para los comandos generados. `List` es adecuada porque el orden importa, permite recorrer, transformar y ordenar los elementos, y no hace falta una clave de búsqueda como en un `Map`. Tampoco es ideal un `Set` si queremos conservar elementos y trabajar con orden explícito, salvo que se quisiera eliminar duplicados, que no es el objetivo principal del enunciado.

6. Tu solución puede usar expresiones regulares para validar nombres como `IMG_20210613_104512.jpg` o `P130621_083827.jpg`. Escribe qué comprueba cada patrón y explica cómo se relaciona con la creación de objetos `SmartphonePhotoFile` y `ReflexPhotoFile`.

Respuesta a pregunta 6:

Una respuesta correcta debe explicar que el patrón de smartphone valida algo similar a `IMG_YYYYMMDD_HHMMSS.jpg`, separando año, mes, día, hora, minuto y segundo. El patrón de réflex valida algo similar a `PDDMMYY_HHMMSS.jpg`, separando día, mes, año de dos dígitos, hora, minuto y segundo. Si el nombre coincide con el patrón y la fecha/hora es válida, se puede crear un `SmartphonePhotoFile` o un `ReflexPhotoFile`; si no coincide, se registra un error y no se crea el objeto.

## UD4, RA2: Fundamentos de programación orientada a objetos

7. Explica qué objetos instancias durante la ejecución del programa y por qué usas un objeto y no un tipo primitivo/básico. Por ejemplo: `TripInput`, `PhotoFile`, `RenameCommand`, etc.

Respuesta a pregunta 7:

Una respuesta correcta debería explicar que `TripInput` agrupa el lugar y las dos listas de fotos; `SmartphonePhotoFile` y `ReflexPhotoFile` representan fotos con comportamiento propio; `RenameCommand` une origen y destino de un comando; `ProcessingResult` agrupa comandos y estadísticas; y `PhotoTypeStats` representa contadores de lectura, aciertos y errores. Se usan objetos porque cada concepto tiene varios datos relacionados y, en algunos casos, comportamiento propio. Usar solo `String`, `Int` o listas sueltas haría más difícil saber qué representa cada valor.

8. Elige una clase de tu solución y explica sus propiedades, sus métodos, su constructor y un ejemplo de llamada a uno de sus métodos desde otra clase.

Respuesta a pregunta 8:

Una respuesta correcta puede elegir, por ejemplo, `ScriptWriter`. Sus propiedades pueden ser ninguna o una ruta base, según la implementación. Su método principal puede ser `write(place: String, commands: List<RenameCommand>)`. Su constructor puede ser vacío o recibir dependencias. Un ejemplo de llamada sería desde `PhotoRenamerApp`: `scriptWriter.write(input.place, result.commands)`. También sería válido explicar `PhotoProcessor`, con un método `process(input: TripInput): ProcessingResult`, o `InputFileReader`, con `read(inputPath: Path): TripInput`.

## UD5, RA4: Programas organizados en clases

9. Justifica por qué tu solución está dividida en varias clases en lugar de resolverse con funciones sueltas. Relaciona tu respuesta con cohesión, separación de responsabilidades y mantenimiento.

Respuesta a pregunta 9:

Una respuesta correcta debe defender que cada clase tiene una responsabilidad concreta. Esto mejora la cohesión porque cada clase agrupa código relacionado; mejora la separación de responsabilidades porque leer ficheros, validar argumentos, procesar fotos y escribir scripts no están mezclados; y mejora el mantenimiento porque se puede modificar una parte sin cambiar todo el programa. También facilita probar por separado el parser, el lector, el procesador y el escritor.

10. Explica qué modificadores de visibilidad usas en las clases de tu solución. Indica qué miembros deben ser públicos y cuáles deben ser privados, por ejemplo en `PhotoProcessor`, `InputFileReader` o `ScriptWriter`.

Respuesta a pregunta 10:

Una respuesta correcta debería indicar que los métodos que forman la API de una clase son públicos, por ejemplo `parse`, `run`, `read`, `process` o `write`. En cambio, los métodos auxiliares deben ser privados, como `createSmartphonePhotoOrNull`, `createReflexPhotoOrNull`, validaciones internas o funciones de formateo. Las propiedades internas de una clase también deberían ser privadas si no deben usarse desde fuera. Así se protege el estado interno y se evita que otras clases dependan de detalles de implementación.

## UD6, RA7: Herencia, polimorfismo e interfaces

11. Explica la jerarquía formada por `PhotoFile`, `SmartphonePhotoFile` y `ReflexPhotoFile`. Indica cuál es la superclase, cuáles son las subclases y qué comportamiento sobrescribe o especializa cada una.

Respuesta a pregunta 11:

Una respuesta correcta debe indicar que `PhotoFile` es la superclase abstracta y que `SmartphonePhotoFile` y `ReflexPhotoFile` son subclases. `PhotoFile` contiene lo común, por ejemplo `originalName` y una propiedad o método abstracto como `orderKey`. Cada subclase especializa cómo se interpreta su nombre de archivo y cómo se obtiene la clave `YYYYMMDDHHMMSS`: smartphone lee `IMG_YYYYMMDD_HHMMSS.jpg` y réflex lee `PDDMMYY_HHMMSS.jpg`.

12. Justifica por qué el procesador trabaja con una lista de `PhotoFile` y no con dos listas separadas todo el tiempo. Relaciona tu respuesta con polimorfismo y con la ordenación por la clave `YYYYMMDDHHMMSS`.

Respuesta a pregunta 12:

Una respuesta correcta debería explicar que, una vez creados los objetos válidos, todas las fotos pueden tratarse como `PhotoFile`. Gracias al polimorfismo, el procesador no necesita saber si una foto viene de smartphone o réflex para ordenarla: solo usa `photo.orderKey`. Esto permite unir ambas listas, ordenar una sola colección y generar nombres destino correlativos. Si se mantuvieran dos listas separadas todo el tiempo, habría que duplicar lógica o mezclar manualmente ambos tipos.

## UD7, RA5: Entrada y salida de información

13. Describe el flujo completo de entrada y salida: cómo recibes la ruta por consola, cómo lees el fichero `.in`, qué comprobaciones haces, cómo interpretas sus tres líneas, qué mensajes de resumen o error muestras por consola, cómo generas el fichero `<lugar>.sh` y qué tipos de ficheros usas.

Respuesta a pregunta 13:

Una respuesta correcta debería describir que el programa recibe la ruta por argumentos de línea de comandos, valida que haya exactamente una ruta, lee el fichero `.in`, comprueba que exista y tenga tres líneas, interpreta la primera como lugar, la segunda como fotos de smartphone y la tercera como fotos réflex. Después valida cada nombre, procesa solo fotos correctas, genera el fichero `<lugar>.sh` con comandos `mv origen destino` y muestra por consola errores de formato y estadísticas: fotos leídas, correctas y erróneas por tipo. Los ficheros usados son el fichero de entrada `.in` y el fichero de salida `.sh`.

14. Indica qué alternativas ofrece Kotlin para leer y escribir ficheros. Compara opciones como `File`, `Path`, `readLines`, `bufferedReader`, `writeText` y `bufferedWriter`, y justifica cuál usarías en esta solución.

Respuesta a pregunta 14:

Una respuesta correcta puede comparar `File` de `java.io` y `Path` de `java.nio.file`. `readLines` es simple para ficheros pequeños como este, porque solo hay tres líneas. `bufferedReader` es útil para ficheros grandes o lectura controlada. Para escribir, `writeText` es sencillo si se construye todo el contenido del script, mientras que `bufferedWriter` es útil si se escribe línea a línea. Una solución razonable sería usar `Path` para representar rutas y funciones de lectura/escritura simples porque el fichero de entrada es pequeño y el script de salida no debería ser grande.

## UD9, RA9: Bases de datos relacionales

15. Explica qué objetos importantes de la librería JDBC usas en el `insert` de esta ampliación y para qué sirve cada uno, por ejemplo `DriverManager`, `Connection` y `PreparedStatement`. Indica también para qué serviría `ResultSet` en una consulta.

Respuesta a pregunta 15:

Una respuesta correcta debe explicar que `DriverManager` puede crear una conexión a partir de una URL de base de datos, `Connection` representa la conexión abierta con la base de datos y `PreparedStatement` permite preparar una sentencia SQL parametrizada, asignar valores con `setString` y `setInt`, y ejecutar el `INSERT` con `executeUpdate`. `ResultSet` no se necesita para el `insert`, pero serviría en consultas `SELECT` para recorrer las filas devueltas por la base de datos.

16. Propón cómo completarías el resto del CRUD sobre la tabla `resumen_procesamiento`, sin implementarlo: consulta de resúmenes, modificación de un registro incorrecto y borrado de un resumen almacenado.

Respuesta a pregunta 16:

Una respuesta correcta debería proponer métodos del DAO como `findAll()`, `findById(id)`, `update(summary)` y `deleteById(id)`. `findAll` haría un `SELECT id, lugar, procesadas FROM resumen_procesamiento`; `findById` consultaría un registro concreto; `update` modificaría el lugar o el número de fotos procesadas con un `UPDATE`; y `deleteById` eliminaría un resumen con `DELETE`. También puede mencionar que las consultas devolverían objetos `ProcessingSummary` y que deberían usarse `PreparedStatement` para evitar concatenar valores directamente en SQL.
