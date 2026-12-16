# Kata 3 — Cliente de un servicio web con HttpClient y Gson

Ingeniería del Software II · ULPGC

## Objetivo

En esta kata consumo un servicio web real desde Java. El programa hace un `GET` con `java.net.http.HttpClient`, convierte la respuesta JSON en objetos Java con Gson, transforma esos datos y guarda el resultado en un fichero JSON (UTF-8), también con Gson.

El servicio que uso es **randomuser.me**, el mismo que trae el código base del profesor. Devuelve usuarios inventados. De cada uno me quedo con el nombre, el género, la edad y la nacionalidad. Después filtro los que tienen una **edad mínima** y genero un resumen.

## Requisitos

- **JDK 21** (yo uso Temurin 21). El código base venía preparado para otra versión y lo dejé en 21 en el `pom.xml`.
- **Maven** (el que trae IntelliJ sirve).
- Dependencias, que se descargan solas con Maven:
  - `com.google.code.gson:gson` 2.15.0
  - `org.junit.jupiter:junit-jupiter` 5.11.4 (solo tests)

## Compilar, probar y ejecutar

```bash
mvn compile          # compila
mvn test             # pasa los 12 tests
mvn -q exec:java     # ejecuta con la URL por defecto
```

Para usar otra URL o cambiar la edad mínima se pasan como argumentos (la URL primero, la edad después):

```bash
mvn -q exec:java "-Dexec.args=https://randomuser.me/api/?results=50&seed=otra 40"
```

Desde IntelliJ también se puede ejecutar con el ▶ de `Main`, y los argumentos se ponen en *Modify Run Configuration → Program arguments*.

El resultado se guarda en `output/summary.json`. Esa carpeta está en el `.gitignore` porque se genera en cada ejecución.

## Estructura

```
src/main/java/software/ulpgc/katas/
├── Main.java                         configuración: URL, edad mínima, timeout y fichero de salida
├── domain/
│   ├── UserSummarizer.java           la transformación (filtro + resumen)
│   └── model/
│       ├── User.java                 usuario tal como lo usa mi programa
│       └── UserSummary.java          resultado que se guarda en JSON
├── ports/
│   ├── UserStore.java                "dame los usuarios"
│   ├── SummaryWriter.java            "guarda el resumen"
│   └── UserServiceException.java     error del servicio con su motivo
└── adapters/
    ├── RandomUserStore.java          HttpClient + Gson (lo único que habla con la red)
    ├── RandomUserResponse.java       DTO con los campos que leo del JSON externo
    └── JsonFileSummaryWriter.java    Gson → fichero UTF-8
```

He mantenido la idea de puertos y adaptadores que tenía el código del profesor:

- **`HttpClient` solo aparece en `RandomUserStore`.** Ninguna otra clase sabe que hay una red por medio.
- **`UserSummarizer` recibe una `List<User>` y devuelve un `UserSummary`.** No sabe nada de HTTP, de JSON ni de ficheros, así que se prueba con objetos normales.
- **El JSON externo y el de salida tienen cada uno su clase.** `RandomUserResponse` modela lo que llega y `UserSummary` lo que se escribe. Si la API cambiase un campo, solo tocaría el DTO.
- **La URL, la edad mínima, el timeout y la ruta de salida están en `Main`**, fuera de la transformación.

## Servicio y contrato

**Petición:**

```
GET https://randomuser.me/api/?results=20&seed=ulpgc&inc=name,gender,dob,nat
```

- `results=20`: cuántos usuarios quiero.
- `seed=ulpgc`: con la misma semilla la API devuelve siempre los mismos usuarios. Así la respuesta es repetible y se puede comparar.
- `inc=...`: solo pido los campos que uso.

**Respuesta esperada:** código **200** y un objeto con una lista `results`. De cada elemento leo:

| Campo del JSON | Para qué lo uso |
|---|---|
| `name.first`, `name.last` | nombre completo |
| `gender` | recuento por género |
| `dob.age` | filtro y edad media |
| `nat` | recuento por nacionalidad |

Cualquier otro campo se ignora.

**Salida (`output/summary.json`):**

| Campo | Significado |
|---|---|
| `minimumAge` | edad mínima usada en el filtro |
| `total` | usuarios que cumplen el filtro |
| `averageAge` | edad media de esos usuarios, con un decimal |
| `byGender` | cuántos hay de cada género |
| `byNationality` | cuántos hay de cada nacionalidad (código de país) |
| `oldest` | nombre del usuario de más edad entre los filtrados |
| `names` | sus nombres, ordenados alfabéticamente |

## Ejemplo: entrada y resultado

En la carpeta `examples/` dejé una respuesta de prueba y el resultado que tiene que salir.

**Entrada** (`examples/sample-response.json`, resumida):

```json
{"results": [
  {"gender": "female", "name": {"first": "Ana",   "last": "Ruiz"},   "dob": {"age": 34}, "nat": "ES"},
  {"gender": "male",   "name": {"first": "John",  "last": "Smith"},  "dob": {"age": 25}, "nat": "US"},
  {"gender": "female", "name": {"first": "Marie", "last": "Dubois"}, "dob": {"age": 61}, "nat": "FR"},
  {"gender": "male",   "name": {"first": "Liam",  "last": "Brown"},  "dob": {"age": 47}, "nat": "GB"}
]}
```

**Resultado con edad mínima 30** (`examples/expected-summary.json`):

```json
{
  "minimumAge": 30,
  "total": 3,
  "averageAge": 47.3,
  "byGender": { "female": 2, "male": 1 },
  "byNationality": { "ES": 1, "FR": 1, "GB": 1 },
  "oldest": "Marie Dubois",
  "names": ["Ana Ruiz", "Liam Brown", "Marie Dubois"]
}
```

John (25) se queda fuera. La media es (34 + 61 + 47) / 3 = 47,3.

## Errores

Cada fallo se distingue con un motivo distinto (`UserServiceException.Reason`), y el programa lo muestra por la salida de error:

| Situación | Lo que se ve |
|---|---|
| El servidor responde con un código que no es 200 | `HTTP_ERROR: ... answered HTTP 404` |
| No se puede conectar (servidor apagado, sin red) | `CONNECTION_FAILED: Could not connect to ...` |
| El servidor tarda más que el timeout (10 s) | `TIMEOUT: No answer from ... after 10000 ms` |
| La respuesta no es JSON o no tiene `results` | `INVALID_JSON: ...` |

El código de estado se comprueba **antes** de intentar leer el JSON.

También compruebo los argumentos antes de hacer la petición. Si la edad no es un número, es negativa o la URL no empieza por `http://` o `https://`, sale un mensaje claro y el programa termina con código 3:

```
> mvn -q exec:java "-Dexec.args=https://randomuser.me/api/ abc"
The minimum age must be a whole number: abc
```

## Verificación

### Tests automáticos (`mvn test`)

Los tests de `RandomUserStore` levantan un servidor HTTP local (`com.sun.net.httpserver.HttpServer`, que ya viene con el JDK) y le hacen responder lo que necesito en cada caso. Así no dependo de internet y los datos están controlados.

| Caso | Test |
|---|---|
| Respuesta conocida → usuarios correctos | `RandomUserStoreTest.known_response_is_converted_to_users` |
| Error HTTP 500 | `http_error_is_reported_as_http_error` |
| Cuerpo que no es JSON | `body_that_is_not_json_is_reported_as_invalid_json` |
| JSON sin `results` | `json_without_results_is_reported_as_invalid_json` |
| Servidor apagado | `closed_server_is_reported_as_connection_failure` |
| Servidor lento (timeout) | `slow_server_is_reported_as_timeout` |
| Filtro, media, recuento y orden | `UserSummarizerTest` (3 tests) |
| JSON escrito en UTF-8 | `JsonFileSummaryWriterTest` (2 tests) |
| Todo el recorrido → igual a `expected-summary.json` | `EndToEndTest` |

Resultado: `Tests run: 12, Failures: 0, Errors: 0`.

### Repetir la comprobación a mano con un servidor local

El JDK trae `jwebserver`, un servidor de ficheros sencillo. Con él se puede servir la respuesta de ejemplo y comparar el resultado (en PowerShell, desde la carpeta del proyecto):

```powershell
# 1. En una terminal, servir la carpeta examples
jwebserver -d "$PWD\examples" -p 8000

# 2. En otra terminal, ejecutar contra el servidor local
mvn -q exec:java "-Dexec.args=http://localhost:8000/sample-response.json"

# 3. Comparar el JSON generado con el esperado (debe salir True)
(Get-Content output\summary.json -Raw | ConvertFrom-Json | ConvertTo-Json -Depth 5) -eq (Get-Content examples\expected-summary.json -Raw | ConvertFrom-Json | ConvertTo-Json -Depth 5)
```

Con el mismo servidor se pueden provocar los errores:

```powershell
mvn -q exec:java "-Dexec.args=http://localhost:8000/no-existe.json"          # HTTP_ERROR 404
mvn -q exec:java "-Dexec.args=http://localhost:8000/expected-summary.json"   # INVALID_JSON (no tiene results)
# y con jwebserver parado (Ctrl+C):
mvn -q exec:java "-Dexec.args=http://localhost:8000/sample-response.json"    # CONNECTION_FAILED
```

Lo he probado así y salen exactamente esos resultados.

### Ejecución contra el servicio real

```
> mvn -q exec:java
Received 20 users, 12 aged 50 or more. Summary saved to output\summary.json
```

Como uso `seed=ulpgc`, si lo repites te tienen que salir los mismos 12 usuarios y la misma media (67.3), y el de más edad es Maurice Wood. Por defecto la edad mínima es 50; el ejemplo de `examples/` usa 30 porque así se ve mejor el filtro con solo 4 usuarios.

## Repeticiones

| Rep | Fecha | Tiempo | Qué hice |
|---|---|---|---|
| 1 | 15/12/2026 | ~8 min | Implementación completa con filtro de edad mínima 30 |
| 2 | 15–16/12/2026 | ~6 min | **Cambio de campo:** el resumen también cuenta por nacionalidad (`nat`). **Cambio de filtro:** la edad mínima por defecto pasa a 50 |
| 3 | 16/12/2026 | ~5 min | **Cambio de campo:** el resumen añade `oldest`, el usuario de más edad. Además, `Main` valida los argumentos |

El servicio fue el mismo en las tres repeticiones. Lo que cambié fue el filtro y los campos del resumen. En la primera tardé más porque tuve que entender el JSON de randomuser y montar los tests con el servidor local. En las otras dos ya solo tocaba el resumen, los tests y el ejemplo, y fue mucho más rápido.

## Vídeo

El vídeo lo subiré a YouTube cuando lo grabe y lo enlazaré aquí.
