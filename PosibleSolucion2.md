# Propuesta de solución orientada a objetos

La solución debería obligar al alumnado a modelar el problema con clases propias, herencia y polimorfismo. La idea propuesta es válida, pero conviene ajustar algunas responsabilidades para que cada clase tenga un motivo claro para existir y para que la jerarquía de fotos no sea solo decorativa.

## Decisión principal

El programa se ejecutará por línea de comandos recibiendo el fichero de entrada:

```bash
./gradlew run --args="examples/sample-1.in"
```

A partir de ese fichero, la aplicación leerá las tres líneas del problema, validará los datos, convertirá cada nombre de archivo en un objeto de dominio, ordenará las fotos por fecha y hora, y generará un script de salida llamado `<lugar>.sh`, por ejemplo `Japan.sh` o `Paris.sh`.

## Arquitectura propuesta

| Clase | Responsabilidad |
|-------|-----------------|
| `Main` | Punto de entrada. Llama al parser de argumentos y arranca la aplicación. |
| `ArgumentParser` | Valida los argumentos de línea de comandos y devuelve la ruta del fichero de entrada. |
| `PhotoRenamerApp` | Coordina el caso de uso completo: leer, procesar y escribir. |
| `InputFileReader` | Lee el fichero de entrada, comprueba que tiene el formato esperado y construye un objeto `TripInput`. |
| `TripInput` | Estructura de datos con el lugar, los nombres de fotos de smartphone y los nombres de fotos réflex. |
| `PhotoFile` | Superclase abstracta que representa una foto con nombre original y fecha/hora. |
| `SmartphonePhotoFile` | Subclase que interpreta nombres con formato `IMG_YYYYMMDD_HHMMSS.jpg`. |
| `ReflexPhotoFile` | Subclase que interpreta nombres con formato `PDDMMYY_HHMMSS.jpg`. |
| `PhotoProcessor` | Convierte los nombres originales en objetos `PhotoFile`, registra errores, ordena las fotos válidas y genera los destinos finales. |
| `PhotoTypeStats` | Guarda las fotos leídas, correctas y erróneas de un tipo de cámara. |
| `ProcessingResult` | Agrupa los comandos generados y las estadísticas necesarias para mostrar el resumen por consola. |
| `RenameCommand` | Representa un comando `mv origen destino`. |
| `ScriptWriter` | Genera el fichero `.sh` a partir de los comandos calculados. |

## Flujo de ejecución

1. `Main` recibe los argumentos del programa.
2. `ArgumentParser` comprueba que se ha recibido exactamente una ruta de fichero.
3. `PhotoRenamerApp` recibe la ruta validada.
4. `InputFileReader` lee el fichero y devuelve un `TripInput`.
5. `PhotoProcessor` crea objetos `SmartphonePhotoFile` y `ReflexPhotoFile` solo para los nombres válidos.
6. Cada foto sabe extraer su propia fecha y hora gracias al polimorfismo.
7. `PhotoProcessor` cuenta fotos leídas, correctas y erróneas por tipo.
8. `PhotoProcessor` genera nombres destino con el formato `<lugar>_000.jpg`, `<lugar>_001.jpg`, etc.
9. `ScriptWriter` crea el fichero `<lugar>.sh` con los comandos `mv`.
10. `PhotoRenamerApp` muestra por consola el resumen incluido en `ProcessingResult`.

## Jerarquía de fotos

La parte más importante para forzar POO es evitar resolver todos los formatos con `if` repartidos por el código. La solución recomendada es que exista una superclase abstracta:

```kotlin
abstract class PhotoFile(
    val originalName: String
) {
    abstract val takenAt: LocalDateTime
}
```

Y dos implementaciones:

```kotlin
class SmartphonePhotoFile(originalName: String) : PhotoFile(originalName) {
    override val takenAt: LocalDateTime = // parseo IMG_YYYYMMDD_HHMMSS.jpg
}

class ReflexPhotoFile(originalName: String) : PhotoFile(originalName) {
    override val takenAt: LocalDateTime = // parseo PDDMMYY_HHMMSS.jpg
}
```

De esta forma, `PhotoProcessor` no necesita saber cómo se interpreta cada formato. Solo trabaja con una lista de `PhotoFile`:

```kotlin
val orderedPhotos = photos.sortedBy { it.takenAt }
```

Esto fuerza polimorfismo real: cada subclase calcula la fecha de una manera diferente, pero el procesador usa todas las fotos mediante el tipo común `PhotoFile`.

## Procesamiento recomendado

El procesamiento debería devolver tanto los comandos como las estadísticas que se muestran por consola. Podría tener este aspecto:

```kotlin
data class PhotoTypeStats(
    val read: Int,
    val correct: Int,
    val errors: Int
)

data class ProcessingResult(
    val commands: List<RenameCommand>,
    val reflexStats: PhotoTypeStats,
    val smartphoneStats: PhotoTypeStats
) {
    val totalCorrectPhotos: Int
        get() = reflexStats.correct + smartphoneStats.correct
}

class PhotoProcessor {
    fun process(input: TripInput): ProcessingResult {
        val smartphonePhotos = buildValidSmartphonePhotos(input.smartphoneFiles)
        val reflexPhotos = buildValidReflexPhotos(input.reflexFiles)

        val photos = smartphonePhotos + reflexPhotos

        val commands = photos
            .sortedBy { it.takenAt }
            .mapIndexed { index, photo ->
                RenameCommand(
                    source = photo.originalName,
                    target = "${input.place}_${index.toString().padStart(3, '0')}.jpg"
                )
            }

        return ProcessingResult(
            commands = commands,
            reflexStats = PhotoTypeStats(
                read = input.reflexFiles.size,
                correct = reflexPhotos.size,
                errors = input.reflexFiles.size - reflexPhotos.size
            ),
            smartphoneStats = PhotoTypeStats(
                read = input.smartphoneFiles.size,
                correct = smartphonePhotos.size,
                errors = input.smartphoneFiles.size - smartphonePhotos.size
            )
        )
    }

    private fun buildValidSmartphonePhotos(names: List<String>): List<PhotoFile> =
        names.mapNotNull { name -> createSmartphonePhotoOrNull(name) }

    private fun buildValidReflexPhotos(names: List<String>): List<PhotoFile> =
        names.mapNotNull { name -> createReflexPhotoOrNull(name) }
}
```

Los métodos `createSmartphonePhotoOrNull` y `createReflexPhotoOrNull` representan la validación del patrón, la conversión a fecha/hora y el registro del error cuando el nombre no sea correcto.

## Validaciones mínimas

Para que el ejercicio tenga más calidad, se deberían controlar estos errores:

| Caso | Comportamiento esperado |
|------|-------------------------|
| No se pasa argumento | Mostrar error indicando el uso correcto. |
| Se pasan demasiados argumentos | Mostrar error indicando el uso correcto. |
| El fichero no existe | Mostrar error de lectura. |
| El fichero no tiene tres líneas | Mostrar error de formato. |
| El lugar está vacío o contiene espacios | Mostrar error de formato. |
| Un nombre de smartphone no cumple el patrón | Mostrar error indicando el fichero problemático. |
| Un nombre réflex no cumple el patrón | Mostrar error indicando el fichero problemático. |
| Fecha u hora inválida | Mostrar error de formato. |

No es necesario crear una interfaz gráfica. En este ejercicio, la interfaz de usuario puede ser la línea de comandos.

## Estructura de paquetes sugerida

```text
src/main/kotlin/
└── org/iesra/
    ├── Main.kt
    ├── app/
    │   └── PhotoRenamerApp.kt
    ├── cli/
    │   └── ArgumentParser.kt
    ├── io/
    │   ├── InputFileReader.kt
    │   └── ScriptWriter.kt
    ├── model/
    │   ├── PhotoFile.kt
    │   ├── SmartphonePhotoFile.kt
    │   ├── ReflexPhotoFile.kt
    │   ├── PhotoTypeStats.kt
    │   ├── ProcessingResult.kt
    │   ├── RenameCommand.kt
    │   └── TripInput.kt
    ├── database/
    │   ├── DatabaseConnectionFactory.kt
    │   ├── ProcessingSummaryDao.kt
    │   └── JdbcProcessingSummaryDao.kt
    └── service/
        ├── PhotoProcessor.kt
        └── ProcessingSummaryService.kt
```

## Criterios que se podrían exigir al alumnado

- El programa debe ejecutarse pasando el fichero de entrada por argumentos.
- Debe existir una clase responsable de parsear argumentos.
- Debe existir una clase aplicación que coordine el flujo.
- La lectura del fichero y la escritura del script deben estar separadas en clases diferentes.
- Debe existir una jerarquía de clases para representar los tipos de foto.
- El código que ordena y genera comandos debe trabajar contra la superclase `PhotoFile`.
- No se debería resolver todo el problema dentro de `main`.
- No se deberían mezclar lectura de fichero, parseo de nombres, ordenación y escritura en una única clase.

## Extensión para RA9

Esta extensión solo aplicaría al alumnado que tenga que ser evaluado del RA9. La funcionalidad base del ejercicio sigue siendo la lectura del fichero, el procesamiento de fotos y la generación del script.

Para RA9 se puede añadir una persistencia mínima en base de datos relacional. Tras procesar correctamente el fichero, la aplicación insertaría un resumen con el lugar y el número de fotos correctas.

Modelo de datos propuesto:

| Tabla | Campo | Tipo sugerido | Descripción |
|-------|-------|---------------|-------------|
| `resumen_procesamiento` | `id` | Entero autoincremental | Identificador interno. |
| `resumen_procesamiento` | `lugar` | Texto | Lugar procesado. |
| `resumen_procesamiento` | `numero_fotos_correctas` | Entero | Total de fotos válidas procesadas. |

Ejemplo de registro:

```json
{
  "lugar": "Paris",
  "numero_fotos_correctas": 10
}
```

Sentencia de creación de la tabla:

```sql
CREATE TABLE resumen_procesamiento (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    lugar VARCHAR(100) NOT NULL,
    numero_fotos_correctas INTEGER NOT NULL
);
```

La operación obligatoria para RA9 sería solo el alta del CRUD, es decir, insertar el resumen después de ejecutar el programa:

```sql
INSERT INTO resumen_procesamiento (lugar, numero_fotos_correctas)
VALUES ('Paris', 10);
```

En la arquitectura se incorporarían estas clases adicionales:

| Clase | Responsabilidad |
|-------|-----------------|
| `ProcessingSummary` | Modelo con el lugar y el número de fotos correctas. |
| `ProcessingSummaryService` | Servicio que recibe el resultado del procesamiento y decide si debe guardar el resumen. |
| `ProcessingSummaryDao` | Interfaz DAO con la operación de inserción del resumen. |
| `JdbcProcessingSummaryDao` | Implementación JDBC del DAO. De momento solo implementa el `insert`. |
| `DatabaseConnectionFactory` | Clase encargada de crear la conexión con la base de datos, si se quiere separar esa responsabilidad. |

`PhotoRenamerApp` seguiría coordinando el flujo. Después de obtener el `ProcessingResult` y escribir el script, llamaría a `ProcessingSummaryService`. El servicio construiría un `ProcessingSummary` con el lugar y `result.totalCorrectPhotos`, y delegaría la persistencia en el DAO.

La idea sería mantener separadas las responsabilidades:

- La aplicación coordina el caso de uso completo.
- El servicio prepara la información que se quiere guardar.
- El DAO conoce los detalles de JDBC y SQL.

Ejemplo de modelo:

```kotlin
data class ProcessingSummary(
    val place: String,
    val correctPhotos: Int
)
```

Ejemplo de servicio:

```kotlin
class ProcessingSummaryService(
    private val processingSummaryDao: ProcessingSummaryDao
) {
    fun saveSummary(place: String, correctPhotos: Int) {
        val summary = ProcessingSummary(
            place = place,
            correctPhotos = correctPhotos
        )

        processingSummaryDao.insert(summary)
    }
}
```

Ejemplo de DAO:

```kotlin
interface ProcessingSummaryDao {
    fun insert(summary: ProcessingSummary)
}
```

Ejemplo de implementación JDBC del DAO:

```kotlin
class JdbcProcessingSummaryDao(
    private val connectionFactory: DatabaseConnectionFactory
) : ProcessingSummaryDao {

    override fun insert(summary: ProcessingSummary) {
        val sql = """
            INSERT INTO resumen_procesamiento (lugar, numero_fotos_correctas)
            VALUES (?, ?)
        """.trimIndent()

        connectionFactory.getConnection().use { connection ->
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, summary.place)
                statement.setInt(2, summary.correctPhotos)
                statement.executeUpdate()
            }
        }
    }
}
```

El resto de operaciones del DAO (`findAll`, `findById`, `update`, `delete`) no tendrían que implementarse en la práctica. Se dejan para la pregunta teórica sobre el resto del CRUD.

## Valoración de la idea inicial

La idea inicial es adecuada porque separa entrada, procesamiento y salida. El cambio principal que recomiendo es hacer que la clase base de foto represente una foto ya interpretable por fecha y hora, no solo un nombre a renombrar.

También conviene que el procesador devuelva comandos de renombrado (`RenameCommand`) en lugar de devolver solo nombres finales. Así el generador del script no necesita reconstruir información y solo transforma objetos en líneas de texto.

Con esta estructura, el ejercicio fuerza POO de forma natural:

- Hay objetos de dominio (`TripInput`, `PhotoFile`, `RenameCommand`).
- Hay herencia (`PhotoFile`, `SmartphonePhotoFile`, `ReflexPhotoFile`).
- Hay polimorfismo (`takenAt` se obtiene de forma distinta según el tipo real de foto).
- Hay separación de responsabilidades.
- Hay validación de entrada y errores controlados.

## Preguntas de evaluación por RA

Estas preguntas están pensadas para que el alumnado explique y defienda la solución desarrollada, relacionando el código con los resultados de aprendizaje.

### UD1, RA1: Estructura de un programa informático

1. Identifica los bloques principales de la solución (`Main`, parser de argumentos, aplicación, lector, procesador, escritor y modelos). Explica qué responsabilidad tiene cada bloque y por qué no debería estar todo el código dentro de `main`.
2. Localiza en la solución ejemplos de variables, constantes o literales, operadores y conversiones de tipos. Explica para qué se usan en el procesamiento de nombres, fechas, contadores y rutas de fichero.

### UD2, RA3: Estructuras de control, depuración y excepciones

1. Explica qué estructuras de selección y repetición aparecen en la solución para validar argumentos, recorrer listas de fotos, detectar formatos incorrectos y generar los comandos `mv`.
2. Describe qué excepciones o errores debería controlar el programa cuando el fichero de entrada no existe, tiene menos de tres líneas o contiene nombres de foto con formato incorrecto. Indica en qué clase gestionarías cada caso.

### UD3, RA6: Tipos avanzados de datos y colecciones

1. Explica qué colecciones se utilizan para almacenar las fotos de smartphone, las fotos réflex y la lista final de comandos. Justifica por qué una `List` es adecuada para este problema.
2. La solución puede usar expresiones regulares para validar nombres como `IMG_20210613_104512.jpg` o `P130621_083827.jpg`. Escribe qué debería comprobar cada patrón y explica cómo se relaciona con la creación de objetos `SmartphonePhotoFile` y `ReflexPhotoFile`.

### UD4, RA2: Fundamentos de programación orientada a objetos

1. Explica qué objetos se instancian durante la ejecución del programa y qué información guarda cada uno (`TripInput`, `PhotoFile`, `RenameCommand`, etc.).
2. Elige una clase de la solución y explica sus propiedades, sus métodos, su constructor y un ejemplo de llamada a uno de sus métodos desde otra clase.

### UD5, RA4: Programas organizados en clases

1. Justifica por qué la solución está dividida en varias clases en lugar de resolverse con funciones sueltas. Relaciona tu respuesta con cohesión, separación de responsabilidades y mantenimiento.
2. Explica qué modificadores de visibilidad usarías en las clases de la solución. Indica qué miembros deberían ser públicos y cuáles deberían ser privados, por ejemplo en `PhotoProcessor`, `InputFileReader` o `ScriptWriter`.

### UD6, RA7: Herencia, polimorfismo e interfaces

1. Explica la jerarquía formada por `PhotoFile`, `SmartphonePhotoFile` y `ReflexPhotoFile`. Indica cuál es la superclase, cuáles son las subclases y qué comportamiento sobrescribe o especializa cada una.
2. Justifica por qué el procesador debería trabajar con una lista de `PhotoFile` y no con dos listas separadas todo el tiempo. Relaciona tu respuesta con polimorfismo y con la ordenación por fecha y hora.

### UD7, RA5: Entrada y salida de información

1. Describe el flujo completo de entrada y salida: cómo se recibe la ruta por consola, cómo se lee el fichero `.in`, cómo se interpretan sus tres líneas, qué mensajes de resumen o error se muestran por consola y cómo se genera el fichero `<lugar>.sh`.
2. Indica qué alternativas ofrece Kotlin para leer y escribir ficheros. Compara opciones como `File`, `Path`, `readLines`, `bufferedReader`, `writeText` y `bufferedWriter`, y justifica cuál usarías en esta solución.

### UD9, RA9: Bases de datos relacionales

1. Explica qué objetos importantes de la librería JDBC usarías en esta ampliación y para qué sirve cada uno, por ejemplo `DriverManager`, `Connection`, `PreparedStatement` y `ResultSet`.
2. Propón cómo completarías el resto del CRUD sobre la tabla `resumen_procesamiento`, sin implementarlo: consulta de resúmenes, modificación de un registro incorrecto y borrado de un resumen almacenado.
