package com.example.pazig.data

// Gotowa biblioteka ćwiczeń do wyboru w kreatorze planu (kategoria -> lista ćwiczeń)
object ExerciseLibrary {
    val categories: Map<String, List<String>> = linkedMapOf(
        "Klatka piersiowa" to listOf(
            "Wyciskanie sztangi leżąc",
            "Wyciskanie hantli leżąc",
            "Wyciskanie sztangi na ławce skośnej",
            "Wyciskanie hantli na ławce skośnej",
            "Rozpiętki z hantlami",
            "Rozpiętki na maszynie (pec deck)",
            "Pompki",
            "Dipy (pompki na poręczach)"
        ),
        "Plecy" to listOf(
            "Martwy ciąg",
            "Podciąganie na drążku",
            "Wiosłowanie sztangą",
            "Wiosłowanie hantlą",
            "Ściąganie drążka wyciągu górnego",
            "Wiosłowanie na wyciągu dolnym"
        ),
        "Nogi i pośladki" to listOf(
            "Przysiad ze sztangą",
            "Przysiad przedni",
            "Przysiad bułgarski",
            "Wykroki z hantlami",
            "Wypychanie nóg na suwnicy",
            "Prostowanie nóg na maszynie",
            "Uginanie nóg na maszynie",
            "Rumuński martwy ciąg",
            "Hip thrust",
            "Wspięcia na palce"
        ),
        "Barki" to listOf(
            "Wyciskanie żołnierskie (OHP)",
            "Wyciskanie hantli siedząc",
            "Unoszenie hantli bokiem",
            "Unoszenie hantli w opadzie tułowia",
            "Face pull",
            "Szrugsy"
        ),
        "Biceps" to listOf(
            "Uginanie ramion ze sztangą",
            "Uginanie ramion z hantlami",
            "Uginanie młotkowe"
        ),
        "Triceps" to listOf(
            "Wyciskanie francuskie",
            "Prostowanie ramion na wyciągu",
            "Wyciskanie sztangi wąskim chwytem"
        ),
        "Brzuch" to listOf(
            "Plank",
            "Unoszenie nóg w zwisie",
            "Spięcia brzucha",
            "Allahy (brzuszki na wyciągu)"
        )
    )
}
