# Algoritmo Bully – Elección de coordinador

Simulación en Java del **Algoritmo Bully** para elegir un nuevo coordinador cuando el actual falla en un sistema distribuido. Práctica 10 de Sistemas Distribuidos (UNL).

Cada proceso del sistema es un objeto, y la red se simula con una clase que entrega los mensajes, los registra y les aplica una demora. Todo se compila y se ejecuta con Docker, así que no hace falta tener Java instalado.

## Estructura

```
ape-algoritmo-bully/
├── README.md
├── capturas/                 # Capturas de cada parte de la práctica
└── Practica_Bully/
    ├── src/
    │   ├── Main.java
    │   ├── Proceso.java
    │   ├── TipoMensaje.java
    │   ├── Red.java
    │   └── Bully.java
    ├── Dockerfile
    ├── docker-compose.yml
    ├── .dockerignore
    └── .gitignore
```

## Requisitos

- Docker
- Docker Compose

## Ejecución

Desde la carpeta `Practica_Bully`:

```bash
cd Practica_Bully
docker compose build

docker compose run --rm bully parte2      # Procesos, P5 como coordinador y prueba de envío
docker compose run --rm bully simulacion  # Falla de P5, elección y resumen (modo por defecto)
docker compose run --rm bully comparar    # Misma simulación con 5, 10, 15 y 20 procesos

docker compose down                       # Limpia la red y los contenedores
```

Sin Compose:

```bash
docker build -t practica-bully .
docker run --rm practica-bully simulacion
```

## Código

### `TipoMensaje.java`

Enum con los mensajes que pueden intercambiar los procesos:

| Mensaje | Uso |
|---|---|
| `ELECTION` | Inicia una elección; se envía a los procesos de ID mayor |
| `OK` | Respuesta de un proceso activo de ID mayor: "sigo vivo, yo me encargo" |
| `COORDINATOR` | El ganador anuncia a todos que es el nuevo coordinador |
| `PING` | Solo para comprobar si el coordinador sigue respondiendo |

### `Proceso.java`

Representa un proceso (nodo) del sistema.

- `id`: identificador único.
- `activo`: `true` si está funcionando, `false` si está caído.
- `coordinador`: ID del coordinador que conoce este proceso.
- `enviarMensaje(destino, tipo, red)`: envía un mensaje a otro proceso a través de la red. Devuelve `true` si el destino está activo y lo recibió, o `false` si está inactivo y nadie responde.
- `esCoordinador()`: indica si el proceso es el coordinador actual (un proceso caído nunca lo es).
- `toString()`: muestra el proceso como `P4 (activo) [coordinador]` o `P5 (inactivo)`.

### `Red.java`

Simula la red por la que viajan los mensajes.

- **Constantes:** `LATENCIA_MS = 20` es lo que tarda un mensaje en llegar a un proceso activo. `TIMEOUT_MS = 100` es lo que se espera antes de dar por caído a un proceso que no responde. Ambas se aplican con `Thread.sleep`.
- **`enviar(origen, destino, tipo)`:** suma el mensaje a su contador, espera la latencia o el timeout según el destino esté activo o no, y guarda e imprime una línea numerada:
  ```
  [01] ELECTION     P2 -> P3
  [05] ELECTION     P2 -> P5   (sin respuesta: P5 inactivo)
  ```
- **`contar(tipo)`:** cantidad de mensajes enviados de un tipo.
- **`totalEleccion()`:** suma de `ELECTION`, `OK` y `COORDINATOR`. El `PING` no se cuenta.
- **`mostrarResumen()`:** imprime la cantidad de mensajes por tipo y el total.
- Con `new Red(false)` los mensajes se cuentan pero no se imprimen. Así lo usa el modo `comparar`.

### `Bully.java`

Contiene el algoritmo de elección.

`eleccion(procesos, iniciador, red, narrar)` funciona por rondas para que el resultado sea siempre el mismo:

1. El iniciador envía `ELECTION` a todos los procesos con ID mayor.
2. Cada proceso activo que lo recibe responde `OK` y queda pendiente de iniciar su propia elección.
3. Los procesos pendientes hacen su elección una sola vez cada uno, en orden ascendente de ID. Para eso se usa un `TreeSet` de pendientes y otro de los que ya iniciaron.
4. El proceso que no recibe ningún `OK`, es decir, el activo de mayor ID, gana.
5. `anunciarCoordinador(...)` hace que el ganador envíe `COORDINATOR` a todos los demás procesos activos, y cada uno actualiza su campo `coordinador`.

Si `narrar` es `true`, imprime cada paso de la elección (quién la inicia, si recibió `OK` y quién gana).

### `Main.java`

Punto de entrada. Recibe el modo de ejecución como argumento; si no recibe ninguno, usa `simulacion`.

- `crearProcesos(n)`: crea P1 a Pn, todos activos.
- `asignarCoordinador(procesos, id)`: hace que todos reconozcan al mismo coordinador.
- `mostrarProcesos(procesos)`: imprime la lista de procesos con su estado.
- `parte2()`: crea P1 a P5, define a P5 como coordinador y hace una prueba de envío con un `PING` de P1 a P5.
- `fallaYEleccion(procesos, narrar)`: desactiva al coordinador (el proceso de mayor ID), P2 le envía un `PING` en una red aparte y detecta la falla, y luego P2 inicia la elección. Mide con `System.nanoTime()` el tiempo desde la detección hasta el último `COORDINATOR` y devuelve un `record Resultado(red, coordinador, tiempoMs)`.
- `simulacion()`: ejecuta la parte 2, luego `fallaYEleccion` narrando cada mensaje, muestra el estado final de los procesos y al final imprime el resumen de mensajes, el nuevo coordinador y el tiempo de convergencia.
- `comparar()`: repite `fallaYEleccion` sin narrar con 5, 10, 15 y 20 procesos y muestra los resultados en una tabla.

### Docker

El `Dockerfile` usa la imagen `eclipse-temurin:21-jdk`, compila todos los archivos de `src/` y usa `ENTRYPOINT` para que el modo se pase como argumento:

```dockerfile
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src/ ./src/
RUN javac -d out src/*.java
ENTRYPOINT ["java", "-cp", "out", "Main"]
CMD ["simulacion"]
```

`docker-compose.yml` define un solo servicio, `bully`, que construye esa imagen.

## Ejemplo de salida

Modo `simulacion` (fragmento):

```
=== Parte 3: Simulación de falla del coordinador ===
P5 (coordinador) falla y queda inactivo.
...
Detección de la falla:
[01] PING         P2 -> P5   (sin respuesta: P5 inactivo)
P2 no recibió respuesta de P5: detecta la falla del coordinador.

Registro de mensajes de la elección:

P2 inicia una elección: envía ELECTION a los procesos de ID mayor
[01] ELECTION     P2 -> P3
[02] OK           P3 -> P2
[03] ELECTION     P2 -> P4
[04] OK           P4 -> P2
[05] ELECTION     P2 -> P5   (sin respuesta: P5 inactivo)
P2 recibió OK: deja la elección a los procesos mayores

P3 inicia una elección: envía ELECTION a los procesos de ID mayor
[06] ELECTION     P3 -> P4
[07] OK           P4 -> P3
[08] ELECTION     P3 -> P5   (sin respuesta: P5 inactivo)
P3 recibió OK: deja la elección a los procesos mayores

P4 inicia una elección: envía ELECTION a los procesos de ID mayor
[09] ELECTION     P4 -> P5   (sin respuesta: P5 inactivo)
P4 no recibió ningún OK: se declara coordinador

P4 anuncia que es el nuevo coordinador:
[10] COORDINATOR  P4 -> P1
[11] COORDINATOR  P4 -> P2
[12] COORDINATOR  P4 -> P3

Nuevo coordinador: P4
Procesos del sistema distribuido:
  P1 (activo)
  P2 (activo)
  P3 (activo)
  P4 (activo) [coordinador]
  P5 (inactivo)

=== Parte 4: Análisis de resultados ===
Mensajes ELECTION:     6
Mensajes OK:           3
Mensajes COORDINATOR:  3
Total de mensajes:     12
Nuevo coordinador:     P4
Tiempo de convergencia: 490 ms
```

Modo `comparar`:

```
Procesos | ELECTION | OK  | COORDINATOR | Total | Coordinador | Tiempo (ms)
       5 |        6 |   3 |           3 |    12 | P4          | 488
      10 |       36 |  28 |           8 |    72 | P9          | 2115
      15 |       91 |  78 |          13 |   182 | P14         | 4743
      20 |      171 | 153 |          18 |   342 | P19         | 8363
```

Los tiempos varían unos milisegundos entre ejecuciones.
