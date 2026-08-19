# Batalla Naval — Android

Una implementación simple del juego 'Batalla Naval' para android, usando Kotlin.

## Overview

- Juego de un jugador
- Logica implementada en Kotlin, UI hecha con Android Views y XML.
- Basado en una grilla, el gameplay consiste en intentar adivinar donde están las naves que la maquina ubica aleatoriamente antes de quedarte sin tiempo.
- Implementa varias pantallas: Menu Principal, Pantalla de Juego, Rankings, y configuración.
- Musica de fondo y audio configurable, opciones de idioma extensas, y graficos customizados.
- Rankings persistentes almacenados localmente.

## How to play

1. Abrir la app y escribir un nombre de usuario.
2. Comenzar un juego nuevo seleccionando el tamaño de la grilla.
3. Presiona las celdas para atacar: tocado/hundido es un peg rojo, y agua un peg blanco.
4. El juego termina cuando todas las naves son hundidas, y los highscores se guardan en el ranking.

## Dependencias & Toolchain

- Kotlin: version referenciada en los catalogos del proyecto
- Plugin Android Gradle y Librerias AndroidX (core-ktx, appcompat, material, constraintlayout).
- Para versiones exactas, ver  `app/build.gradle.kts` y `gradle/libs.versions.toml`.
