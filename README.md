# Aplikacja treningowa

Aplikacja na Androida do używania na siłowni: plany treningowe, realizacja ćwiczeń
(ciężar, powtórzenia, trudność, wyniki z poprzedniego treningu), stoper, kalkulator 1RM i śledzenie progresu.

## Technologie
- Kotlin 2.2.10, Jetpack Compose (Material 3)
- Room 2.8.5 (baza SQLite) + KSP
- Android Gradle Plugin 9.4.1, Gradle 9.6.0 (przez wrapper `gradlew`)
- minSdk 24, compileSdk/targetSdk 37, package `com.example.pazig`

## Wymagania
zależności biblioteczne są w `app/build.gradle.kts` i `gradle/libs.versions.toml` i pobierają się **automatycznie** przy pierwszej synchronizacji Gradle.
Na komputerze trzeba mieć:

1. **Android Studio** w wersji obsługującej AGP 9.4 (najnowsza stabilna – Panda lub nowsza).
2. **Android SDK Platform 37** (Android Studio: *Settings → Languages & Frameworks → Android SDK*).
3. **JDK 17 lub nowszy** – domyślnie dołączony do Android Studio (*Gradle JDK = jbr*), nic nie instalujesz osobno.
4. **Telefon z Androidem 7.0+ (API 24)** z włączonym debugowaniem USB albo emulator (*Device Manager*).
5. Dostęp do internetu przy pierwszym buildzie.

## Struktura
```
app/src/main/java/com/example/pazig/
├── MainActivity.kt          # nawigacja między ekranami
├── data/                    # Room: encje, DAO, baza
├── viewmodel/               # WorkoutViewModel
└── ui/
    ├── screens/             # ekrany aplikacji
    ├── components/          # komponenty wielokrotnego użytku (np. Stopwatch)
    └── theme/
```

