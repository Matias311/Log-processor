# Log Processor 

> Un proyecto de aprendizaje enfocado en **multithreading en Java** y cómo aprovechar threads para optimizar operaciones I/O como el procesamiento de archivos.

## ¿Qué es este proyecto?

Log Processor es un ejercicio práctico para entender:

- **Conceptos de threads**: Cómo crearlos, manejarlos y coordinarlos en Java
- **Procesamiento concurrente**: Usando `ExecutorService` y `FutureTask` para paralelizar trabajo
- **Stream API**: Procesamiento eficiente de colecciones con programación funcional
- **Buenas prácticas**: Validación de nulos, manejo de errores y acceso seguro en código concurrente

El objetivo es demostrar que **los threads son poderosos cuando se usan correctamente**, pero también introducen complejidad que requiere diseño cuidadoso.

## ¿Qué hace?

Log Processor lee archivos `.log`, los parsea en información estructurada y genera estadísticas de cada archivo:

1. **Conteo de Servicios** - Cuántas veces aparece cada servicio en los archivos `.log`
2. **Estadísticas de Pagos Fallidos** - Total de operaciones de pago fallidas
3. **Detección de Usuarios Sospechosos** - Identifica usuarios con más de 3 eventos ERROR/WARN
4. **Total de Entradas** - Cantidad total de operaciones en un archivo

**Todo esto se hace con concurrencia**, permitiendo procesar múltiples archivos en paralelo para optimizar el tiempo de ejecución.

## Estructura de los Logs

Los logs deben seguir este formato delimitado por pipes:

```
YYYY-MM-DD HH:MM:SS|LEVEL|SERVICE|MESSAGE|key1=value1 key2=value2
```

**Ejemplos:**
```
2026-03-28 10:15:23|INFO|AuthService|User login success|userId=101
2026-03-28 10:16:10|ERROR|PaymentService|Payment failed|userId=101 amount=2500
2026-03-28 10:17:45|WARN|AuthService|Password attempt failed|userId=102
2026-03-28 10:18:01|INFO|OrderService|Order created|orderId=5001 userId=101
```

**Niveles soportados:** `FATAL`, `ERROR`, `WARN`, `INFO`, `DEBUG`, `TRACE`

## Requerimientos

- **Java 17 o superior**
- **Maven 3.6+**
- Sin dependencias externas

## Instalación y Ejecución

### 1. Clonar el repositorio

```bash
git clone <URL> && cd log-processor
```

### 2. Preparar archivos de log

Crea un directorio `logs/` en la raíz del proyecto y coloca tus archivos `.log`:

```bash
mkdir -p logs
cp tu-archivo.log logs/
```

### 3. Ejecutar el proyecto

```bash
mvn clean compile exec:java -Dexec.mainClass="com.logprocesor.app.App"
```

## Estructura del Proyecto

```
log-processor/
├── src/main/java/com/logprocesor/app/
│   ├── App.java                 # Punto de entrada, gestiona pool de threads
│   ├── model/
│   │   ├── LogStructure.java    # Modelo inmutable para datos de log
│   │   ├── LoggerLevel.java     # Enum para niveles de log
│   │   └── LoggerSummary.java   # Resumen de estadísticas
│   ├── service/
│   │   ├── LogProducer.java     # Lee y parsea archivos de log
│   │   └── LogConsumer.java     # Procesa logs y genera estadísticas (Callable)
│   └── util/
│       ├── ParserLog.java       # Parsea líneas individuales de log
│       └── ChecksData.java      # Utilidades de validación
├── logs/                         # Directorio para archivos .log
├── pom.xml                       # Configuración de Maven
└── README.md                     # Este archivo
```

## Arquitectura de Threading

### ¿Cómo funciona?

**1. Thread Principal** (`App.java`)
- Descubre todos los archivos `.log` en el directorio `logs/`
- Crea un pool de threads fijo con 4 workers
- Envía cada archivo como una tarea separada

**2. Worker Threads** (via `ExecutorService`)
- Cada thread recibe una tarea `LogConsumer`
- Lee y parsea el archivo asignado
- Procesa los datos de forma independiente sin sincronización
- Devuelve las estadísticas en un `LoggerSummary`

**3. Thread Principal** (continuación)
- Recolecta resultados de todos los threads via `Future.get()`
- Imprime las estadísticas

### ¿Por qué threads aquí?

- **Operaciones I/O**: Leer archivos es lento; los threads mantienen la CPU ocupada mientras uno espera el disco

- **Tareas independientes**: Cada archivo se procesa por separado sin estado compartido

- **Escalabilidad**: Procesa 1 archivo o 100 sin cambiar el código (solo ajustar tamaño del pool)

- **Costo**: El overhead de threads solo vale la pena con archivos grandes o muchos archivos

##  Conceptos Clave de Aprendizaje

### 1. ExecutorService y Pools de Threads

```java
ExecutorService executor = Executors.newFixedThreadPool(4);
// Los threads se distribuyen automáticamente entre tareas
futures.add(executor.submit(task));
```

**Aprendizaje:** No creas threads manualmente; usa `ExecutorService` para gestión automática.

### 2. Callable y Future

```java
public class LogConsumer implements Callable<LoggerSummary> {
    @Override
    public LoggerSummary call() throws Exception {
        // Procesa y devuelve un resultado
        return LoggerSummary.of(...);
    }
}
// El resultado se puede recuperar después
LoggerSummary resultado = future.get();
```

**Aprendizaje:** `Callable` es mejor que `Runnable` cuando necesitas un valor de retorno.

### 3. Validación de Nulos en Streams

```java
// MAL: Explota si extraInfo es null
.map(l -> l.getExtraInformation().get("userId"))

// BIEN: Valida antes de acceder
.filter(l -> {
    Map<String, String> extraInfo = l.getExtraInformation();
    if (extraInfo == null) {
        return false;
    }
    String userId = extraInfo.get("userId");
    return userId != null 
        && !userId.isEmpty() 
        && (level.contains("ERROR") || level.contains("WARN"));
})
```

**Aprendizaje:** En código concurrente, una validación extra puede ahorrar horas de debugging.

### 4. Stream API con groupingBy()

```java
// Agrupa y cuenta usuarios sospechosos
.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
.entrySet()
.stream()
.filter(e -> e.getValue() > 3)  // Más de 3 errores/warnings
.map(Map.Entry::getKey)
.toList()
```

**Aprendizaje:** `groupingBy()` es más eficiente que hacer manuales bucles for con HashMaps.

## Manejo de Errores

La aplicación maneja varios escenarios de error:

- **Formato de fecha inválido**: Registra el error y salta la línea
- **Nivel de log inválido**: Registra el error y salta la línea
- **Archivos faltantes**: Si no existe el directorio `logs/`, se ejecuta sin hacer nada
- **Excepciones concurrentes**: Los stack traces se imprimen a stderr con contexto completo

## Lo que Aprendí

Este proyecto demuestra:

1. Cuándo usar threads (operaciones I/O, tareas independientes)
2. Cómo usar `ExecutorService` de forma segura
3. Cómo manejar nulos en código concurrente
4. Manejo adecuado de errores con stack traces
5. Mejores prácticas con Stream API
6. Modelos de datos inmutables para seguridad en threads
7. Por qué la precedencia de operadores importa en expresiones complejas
