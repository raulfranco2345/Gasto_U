package com.example.gastou.domain.model

fun catalogNameError(name: String, existing: Collection<String>): String? = when {
    name.isBlank() -> "Escribe un nombre."
    name.length > 60 -> "Usa hasta 60 caracteres."
    existing.any { it.equals(name.trim(), ignoreCase = true) } -> "Ese nombre ya existe."
    else -> null
}
