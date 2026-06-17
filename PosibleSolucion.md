# Propuesta de solución orientada a objetos

En esta solución quiero que modeles el problema con clases propias, herencia y polimorfismo. No se trata solo de que el programa funcione; también debes demostrar que sabes separar responsabilidades y que cada clase tiene un motivo claro para existir.

## Decisión principal

Tu programa se ejecutará por línea de comandos recibiendo el fichero de entrada:

```bash
./gradlew run --args="examples/sample-1.in"
```

A partir de ese fichero, tu aplicación debe leer las tres líneas del problema, validar los datos, convertir cada nombre de archivo en un objeto de dominio, ordenar las fotos por fecha y hora, y generar un script de salida llamado `<lugar>.sh`, por ejemplo `Japan.sh` o `Paris.sh`.

## Arquitectura que debes construir

| Clase | Responsabilidad |
|-------|-----------------|
| `Main` | Será el punto de entrada. Llamará al parser de argumentos y arrancará la aplicación. |
| `ArgumentParser` | Validará los argumentos de línea de comandos y devolverá la ruta del fichero de entrada. |
| `PhotoRenamerApp` | Coordinará el caso de uso completo: leer, procesar y escribir. |
| `InputFileReader` | Leerá el fichero de entrada, comprobará que tiene el formato esperado y construirá un objeto `TripInput`. |
| `TripInput` | Guardará el lugar, los nombres de fotos de smartphone y los nombres de fotos réflex. |
| `PhotoFile` | Será la superclase abstracta que representa una foto con nombre original y clave de ordenación. |
| `SmartphonePhotoFile` | Interpretará nombres con formato `IMG_YYYYMMDD_HHMMSS.jpg`. |
| `ReflexPhotoFile` | Interpretará nombres con formato `PDDMMYY_HHMMSS.jpg`. |
| `PhotoProcessor` | Convertirá nombres originales en objetos `PhotoFile`, registrará errores, ordenará fotos válidas y generará destinos finales. |
| `PhotoTypeStats` | Guardará las fotos leídas, correctas y erróneas de un tipo de cámara. |
| `ProcessingResult` | Agrupará los comandos generados y las estadísticas necesarias para mostrar el resumen por consola. |
| `RenameCommand` | Representará un comando `mv origen destino`. |
| `ScriptWriter` | Generará el fichero `.sh` a partir de los comandos calculados. |

## Flujo de ejecución

Tu programa debe seguir este flujo:

1. `Main` recibe los argumentos del programa.
2. `ArgumentParser` comprueba que se ha recibido exactamente una ruta de fichero.
3. `PhotoRenamerApp` recibe la ruta validada.
4. `InputFileReader` lee el fichero y devuelve un `TripInput`.
5. `PhotoProcessor` crea objetos `SmartphonePhotoFile` y `ReflexPhotoFile` solo para los nombres válidos.
6. Cada foto calcula su propia clave de ordenación `YYYYMMDDHHMMSS` gracias al polimorfismo.
7. `PhotoProcessor` cuenta fotos leídas, correctas y erróneas por tipo.
8. `PhotoProcessor` genera nombres destino con el formato `<lugar>_000.jpg`, `<lugar>_001.jpg`, etc.
9. `ScriptWriter` crea el fichero `<lugar>.sh` con los comandos `mv`.
10. `PhotoRenamerApp` muestra por consola el resumen incluido en `ProcessingResult`.

## Jerarquía de fotos

Aquí es donde debes demostrar la parte de herencia y polimorfismo. Evita resolver todos los formatos con `if` repartidos por el código. La idea es que tengas una superclase abstracta:

```kotlin
abstract class PhotoFile(
    val originalName: String
) {
    abstract val orderKey: String
}
```

Y dos implementaciones:

```kotlin
class SmartphonePhotoFile(originalName: String) : PhotoFile(originalName) {
    override val orderKey: String = // genera YYYYMMDDHHMMSS
}

class ReflexPhotoFile(originalName: String) : PhotoFile(originalName) {
    override val orderKey: String = // genera YYYYMMDDHHMMSS
}
```

Con esta estructura, `PhotoProcessor` no necesita saber cómo se interpreta cada formato. Trabaja con una lista de `PhotoFile`:

```kotlin
val orderedPhotos = photos.sortedBy { it.orderKey }
```

La clave `orderKey` debe ser siempre una cadena con el formato `YYYYMMDDHHMMSS`. Como todos los componentes tienen longitud fija, ordenar alfabéticamente esas cadenas produce el mismo resultado que ordenar cronológicamente. Por ejemplo, `"20210613083827"` va antes que `"20210613104512"`.

Esto es polimorfismo real: cada subclase calcula la clave de ordenación de una manera diferente, pero el procesador utiliza todas las fotos mediante el tipo común `PhotoFile`.

## Procesamiento recomendado

Tu procesamiento debe devolver tanto los comandos como las estadísticas que se muestran por consola. Puede tener este aspecto:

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
            .sortedBy { it.orderKey }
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

Los métodos `createSmartphonePhotoOrNull` y `createReflexPhotoOrNull` representan la validación del patrón, la generación de la clave `YYYYMMDDHHMMSS` y el registro del error cuando el nombre no sea correcto.

## Validaciones mínimas

Como mínimo, tu solución debe controlar estos casos:

| Caso | Comportamiento esperado |
|------|-------------------------|
| No se pasa argumento | Muestra un error indicando el uso correcto. |
| Se pasan demasiados argumentos | Muestra un error indicando el uso correcto. |
| El fichero no existe | Muestra un error de lectura. |
| El fichero no tiene tres líneas | Muestra un error de formato. |
| El lugar está vacío o contiene espacios | Muestra un error de formato. |
| Un nombre de smartphone no cumple el patrón | Muestra un error indicando el fichero problemático. |
| Un nombre réflex no cumple el patrón | Muestra un error indicando el fichero problemático. |
| Fecha u hora inválida | Muestra un error de formato. |

No necesitas crear una interfaz gráfica. En este ejercicio, la interfaz de usuario es la línea de comandos.

## Estructura de paquetes sugerida

Puedes organizar el proyecto así:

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

## Criterios que debes cumplir

- Tu programa debe ejecutarse pasando el fichero de entrada por argumentos.
- Debe existir una clase responsable de parsear argumentos.
- Debe existir una clase aplicación que coordine el flujo.
- Debes separar la lectura del fichero y la escritura del script en clases diferentes.
- Debe existir una jerarquía de clases para representar los tipos de foto.
- El código que ordena y genera comandos debe trabajar contra la superclase `PhotoFile`.
- No debes resolver todo el problema dentro de `main`.
- No debes mezclar lectura de fichero, parseo de nombres, ordenación y escritura en una única clase.

## Extensión para RA9

Esta extensión solo debes hacerla si tienes que recuperar o demostrar el RA9. La funcionalidad base del ejercicio sigue siendo la lectura del fichero, el procesamiento de fotos y la generación del script.

Para RA9, añade una persistencia mínima en base de datos relacional. Tras procesar correctamente el fichero, tu aplicación insertará un resumen con el lugar y el número de fotos correctas.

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

La operación obligatoria para RA9 es solo el alta del CRUD, es decir, insertar el resumen después de ejecutar el programa:

```sql
INSERT INTO resumen_procesamiento (lugar, numero_fotos_correctas)
VALUES ('Paris', 10);
```

Para esta parte, incorpora estas clases adicionales:

| Clase | Responsabilidad |
|-------|-----------------|
| `ProcessingSummary` | Modelo con el lugar y el número de fotos correctas. |
| `ProcessingSummaryService` | Servicio que recibe el resultado del procesamiento y decide si debe guardar el resumen. |
| `ProcessingSummaryDao` | Interfaz DAO con la operación de inserción del resumen. |
| `JdbcProcessingSummaryDao` | Implementación JDBC del DAO. De momento solo implementa el `insert`. |
| `DatabaseConnectionFactory` | Clase encargada de crear la conexión con la base de datos, si separas esa responsabilidad. |

`PhotoRenamerApp` seguirá coordinando el flujo. Después de obtener el `ProcessingResult` y escribir el script, llamará a `ProcessingSummaryService`. El servicio construirá un `ProcessingSummary` con el lugar y `result.totalCorrectPhotos`, y delegará la persistencia en el DAO.

Mantén separadas las responsabilidades:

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

El resto de operaciones del DAO (`findAll`, `findById`, `update`, `delete`) no tienes que implementarlas en la práctica. Las trabajaremos como pregunta teórica sobre el resto del CRUD.

## Valoración de la propuesta

Esta propuesta separa entrada, procesamiento y salida. El punto importante es que la clase base de foto represente una foto interpretable mediante una clave de ordenación, no solo un nombre a renombrar.

También debes devolver comandos de renombrado (`RenameCommand`) en lugar de devolver solo nombres finales. Así `ScriptWriter` no reconstruye información: solo transforma objetos en líneas de texto.

Con esta estructura, tu solución demuestra POO de forma natural:

- Creas objetos de dominio (`TripInput`, `PhotoFile`, `RenameCommand`).
- Usas herencia (`PhotoFile`, `SmartphonePhotoFile`, `ReflexPhotoFile`).
- Usas polimorfismo (`orderKey` se obtiene de forma distinta según el tipo real de foto).
- Separas responsabilidades.
- Validas la entrada y controlas errores.

## Preguntas de evaluación por RA

Estas preguntas sirven para que expliques y defiendas la solución que has desarrollado, relacionando el código con los resultados de aprendizaje.

### UD1, RA1: Estructura de un programa informático

1. Identifica los bloques principales de tu solución (`Main`, parser de argumentos, aplicación, lector, procesador, escritor y modelos). Explica qué responsabilidad tiene cada bloque y por qué no debe estar todo el código dentro de `main`.
2. Localiza en tu solución ejemplos de variables, constantes o literales, operadores y conversiones de tipos. Explica para qué se usan en el procesamiento de nombres, fechas, contadores y rutas de fichero.

### UD2, RA3: Estructuras de control, depuración y excepciones

1. Explica qué estructuras de selección y repetición aparecen en tu solución para validar argumentos, recorrer listas de fotos, detectar formatos incorrectos y generar los comandos `mv`.
2. Describe qué excepciones o errores controla tu programa cuando el fichero de entrada no existe, tiene menos de tres líneas o contiene nombres de foto con formato incorrecto. Indica en qué clase gestionas cada caso.

### UD3, RA6: Tipos avanzados de datos y colecciones

1. Explica qué colecciones utilizas para almacenar las fotos de smartphone, las fotos réflex y la lista final de comandos. Justifica por qué una `List` es adecuada para este problema.
2. Tu solución puede usar expresiones regulares para validar nombres como `IMG_20210613_104512.jpg` o `P130621_083827.jpg`. Escribe qué comprueba cada patrón y explica cómo se relaciona con la creación de objetos `SmartphonePhotoFile` y `ReflexPhotoFile`.

### UD4, RA2: Fundamentos de programación orientada a objetos

1. Explica qué objetos instancias durante la ejecución del programa y qué información guarda cada uno (`TripInput`, `PhotoFile`, `RenameCommand`, etc.).
2. Elige una clase de tu solución y explica sus propiedades, sus métodos, su constructor y un ejemplo de llamada a uno de sus métodos desde otra clase.

### UD5, RA4: Programas organizados en clases

1. Justifica por qué tu solución está dividida en varias clases en lugar de resolverse con funciones sueltas. Relaciona tu respuesta con cohesión, separación de responsabilidades y mantenimiento.
2. Explica qué modificadores de visibilidad usas en las clases de tu solución. Indica qué miembros deben ser públicos y cuáles deben ser privados, por ejemplo en `PhotoProcessor`, `InputFileReader` o `ScriptWriter`.

### UD6, RA7: Herencia, polimorfismo e interfaces

1. Explica la jerarquía formada por `PhotoFile`, `SmartphonePhotoFile` y `ReflexPhotoFile`. Indica cuál es la superclase, cuáles son las subclases y qué comportamiento sobrescribe o especializa cada una.
2. Justifica por qué el procesador trabaja con una lista de `PhotoFile` y no con dos listas separadas todo el tiempo. Relaciona tu respuesta con polimorfismo y con la ordenación por la clave `YYYYMMDDHHMMSS`.

### UD7, RA5: Entrada y salida de información

1. Describe el flujo completo de entrada y salida: cómo recibes la ruta por consola, cómo lees el fichero `.in`, cómo interpretas sus tres líneas, qué mensajes de resumen o error muestras por consola y cómo generas el fichero `<lugar>.sh`.
2. Indica qué alternativas ofrece Kotlin para leer y escribir ficheros. Compara opciones como `File`, `Path`, `readLines`, `bufferedReader`, `writeText` y `bufferedWriter`, y justifica cuál usarías en esta solución.

### UD9, RA9: Bases de datos relacionales

1. Explica qué objetos importantes de la librería JDBC usas en esta ampliación y para qué sirve cada uno, por ejemplo `DriverManager`, `Connection`, `PreparedStatement` y `ResultSet`.
2. Propón cómo completarías el resto del CRUD sobre la tabla `resumen_procesamiento`, sin implementarlo: consulta de resúmenes, modificación de un registro incorrecto y borrado de un resumen almacenado.
