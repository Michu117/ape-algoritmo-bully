# Práctica 10 – Algoritmo de Elección de Coordinador (Bully)

Asignatura: Sistemas Distribuidos – UNL

**Estado:** Parte 1 completada (entorno Docker y programa base)

## Requisitos

- Docker
- Docker Compose

No hace falta Java instalado en el equipo: el JDK viene en la imagen de Docker.

## Cómo ejecutar

```bash
docker compose up --build
```

O sin Compose:

```bash
docker build -t practica-bully .
docker run --rm practica-bully
```
