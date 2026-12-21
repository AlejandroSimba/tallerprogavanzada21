# API reactiva de pedidos — Taller individual 2.1

**Universidad de las Fuerzas Armadas ESPE · Programación Avanzada, NRC 36759**  
Estudiante: Sebastián Alejandro Simba Onofa.

API de consulta de pedidos en memoria con Spring Boot 3.5.7, Java 21 y Spring WebFlux. Integra las interfaces funcionales Predicate, Function, Consumer y Supplier, Streams API, Mono, Flux y pruebas automatizadas. No requiere base de datos.

## Inicio rápido

Requisitos: JDK 21 y Maven 3.9 o superior. Abrir el POM en IntelliJ IDEA como proyecto Maven o ejecutar desde una terminal:

```bash
mvn clean test
mvn spring-boot:run
```

La API queda disponible en http://localhost:8080. El proyecto usa Netty como servidor reactivo, no Spring MVC. Para generar el JAR ejecutable: `mvn clean package`.

### Ejecución desde Windows

Desde la carpeta que contiene `pom.xml`, abrir una terminal de PowerShell en VS Code o el IDE elegido y comprobar las herramientas:

```powershell
java -version
mvn -v
```

Si Java o Maven recién instalados no se reconocen, cerrar y volver a abrir el IDE o actualizar el PATH de la sesión. `mvn -v` debe mostrar Java 21. Mantener la terminal del servidor abierta y hacer las consultas desde una segunda terminal. Para detener el servidor, usar `Ctrl+C`.

## Endpoints

| Método | Ruta | Respuesta |
|---|---|---|
| GET | /api/pedidos | 200: seis pedidos, Flux |
| GET | /api/pedidos/aprobados | 200: ids 1, 2, 3 y 6, aprobados con total >= 100 |
| GET | /api/pedidos/2 | 200: pedido de Luis, total 100, Mono |
| GET | /api/pedidos/999 | 404: pedido no encontrado |
| GET | /api/pedidos/eventos | 200: text/event-stream, seis eventos separados aproximadamente un segundo |

```bash
curl -i http://localhost:8080/api/pedidos
curl -i http://localhost:8080/api/pedidos/aprobados
curl -i http://localhost:8080/api/pedidos/2
curl -i http://localhost:8080/api/pedidos/999
curl -iN -H "Accept: text/event-stream" http://localhost:8080/api/pedidos/eventos
```

En PowerShell, utilizar `curl.exe` en lugar de `curl` para evitar el alias de Windows PowerShell:

```powershell
curl.exe -i http://localhost:8080/api/pedidos
curl.exe -i http://localhost:8080/api/pedidos/aprobados
curl.exe -i http://localhost:8080/api/pedidos/2
curl.exe -i http://localhost:8080/api/pedidos/999
curl.exe -i -N http://localhost:8080/api/pedidos/eventos
```

El parámetro `-i` muestra el estado y las cabeceras HTTP; `-N` evita el almacenamiento intermedio de la salida de SSE. El caso 404 es esperado. La colección de Postman es opcional.

## Datos y programación funcional

| id | cliente | total | estado |
|---:|---|---:|---|
| 1 | Ana | 150 | APROBADO |
| 2 | Luis | 100 | APROBADO |
| 3 | Ana | 220 | APROBADO |
| 4 | Carlos | 75 | APROBADO |
| 5 | Luis | 180 | PENDIENTE |
| 6 | Beatriz | 130 | APROBADO |

El resultado de `clientesAprobados()` es `[ANA, BEATRIZ, LUIS]`. Se calcula mediante filter, map, distinct, sorted y toList sin modificar los datos originales. El Consumer y el Supplier se ejecutan en la demostración inicial de consola, fuera del pipeline HTTP.

## Pruebas automatizadas

- `PedidoServiceTest`: cinco pruebas unitarias (límite 100, exclusión de pendiente, nombres únicos/ordenados, inexistencia, SSE con tiempo virtual).
- `PedidoControllerTest`: cinco pruebas de integración HTTP reales con servidor en puerto aleatorio y WebTestClient (listado, filtro, 200 por id, 404 y SSE).
- JUnit 5 y Reactor StepVerifier; patrón Arrange–Act–Assert en las pruebas del servicio.
- Para repetir todas las verificaciones HTTP reales, con la API iniciada, ejecutar `python scripts/verificar_api.py`.

Las pruebas de sistema y aceptación se documentan como escenarios manuales, no como pruebas automatizadas.

Resultados registrados el 20/12/2026: las cinco consultas se verificaron en Windows con PowerShell, y el [workflow de GitHub Actions #2](https://github.com/AlejandroSimba/tallerprogavanzada21/actions/runs/50667175506) ejecutó diez pruebas automatizadas sin fallos, con `BUILD SUCCESS`. El mismo workflow registró seis eventos SSE en aproximadamente 6 segundos. Se distingue esta verificación técnica de una prueba de aceptación con usuarios finales.

## Arquitectura

`Cliente HTTP → PedidoController → PedidoService → List<Pedido>`

El servicio devuelve Publishers (Mono/Flux) y el controlador únicamente adapta las rutas y el error 404. Spring WebFlux se suscribe para escribir la respuesta. No hay llamadas block(), subscribe() ni Thread.sleep() en las capas de aplicación.
