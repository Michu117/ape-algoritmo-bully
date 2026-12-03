# Práctica 10 – Algoritmo de Elección de Coordinador (Bully)

Asignatura: Sistemas Distribuidos – UNL

**Estado:** Partes 1 a 4 completadas.

## Requisitos

- Docker
- Docker Compose

No hace falta Java instalado en el equipo: el JDK viene en la imagen de Docker.

## Estructura

```
src/
├── Main.java         # Modos de ejecución (parte2, simulacion, comparar)
├── Proceso.java      # Proceso: ID, estado, coordinador conocido y envío de mensajes
├── TipoMensaje.java  # ELECTION, OK, COORDINATOR y PING
├── Red.java          # Envía y registra mensajes, contadores, latencia y timeout
└── Bully.java        # Algoritmo de elección
```

## Cómo ejecutar

Compilar la imagen:

```bash
docker compose build
```

Ejecutar cada modo:

```bash
docker compose run --rm bully parte2      # Parte 2: procesos, P5 coordinador y prueba de envío
docker compose run --rm bully simulacion  # Partes 2, 3 y 4: falla de P5, elección y resumen
docker compose run --rm bully comparar    # Parte 4: comparación con 5, 10, 15 y 20 procesos
```

`docker compose up --build` ejecuta el modo por defecto (`simulacion`). Al terminar, limpiar con:

```bash
docker compose down
```

Sin Compose:

```bash
docker build -t practica-bully .
docker run --rm practica-bully comparar
```

## Cómo funciona la elección

1. Al inicio hay 5 procesos activos (P1 a P5) y P5 es el coordinador.
2. P5 falla. P2 le envía un `PING`, no recibe respuesta y detecta la falla.
3. P2 envía `ELECTION` a todos los procesos con ID mayor (P3, P4 y P5).
4. Cada proceso activo que recibe un `ELECTION` responde `OK`: le dice a P2 "yo sigo vivo y tengo más prioridad, déjamelo a mí".
5. Cada proceso que respondió `OK` hace su propia elección una sola vez, en orden de ID, con los procesos mayores que él.
6. El proceso activo de mayor ID (P4) no recibe ningún `OK`, así que gana: envía `COORDINATOR` a todos los procesos activos y todos lo anotan como su nuevo coordinador.

El `PING` de detección se muestra en el registro, pero no se cuenta entre los mensajes de la elección.

## Latencia y timeout simulados

Todo corre en un solo programa, así que la red se simula con pausas (constantes al inicio de `Red.java`):

- **Latencia (20 ms):** lo que tarda un mensaje en llegar a un proceso activo.
- **Timeout (100 ms):** lo que espera quien envía un mensaje a un proceso caído antes de darse por vencido, porque nadie responde.

El **tiempo de convergencia** se mide desde que P2 detecta la falla hasta que se envía el último `COORDINATOR`, así que incluye esas pausas.

## Resultados

Con N procesos, cuando falla el de mayor ID y P2 detecta la falla:

- ELECTION = (N−2)(N−1)/2
- OK = (N−3)(N−2)/2
- COORDINATOR = N−2

| Procesos | ELECTION | OK | COORDINATOR | Total | Coordinador |
|---:|---:|---:|---:|---:|---|
| 5 | 6 | 3 | 3 | 12 | P4 |
| 10 | 36 | 28 | 8 | 72 | P9 |
| 15 | 91 | 78 | 13 | 182 | P14 |
| 20 | 171 | 153 | 18 | 342 | P19 |

Los mensajes crecen de forma cuadrática con el número de procesos, y el tiempo de convergencia crece con ellos (unos 0,5 s con 5 procesos y unos 8,4 s con 20).
