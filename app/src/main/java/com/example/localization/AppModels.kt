package com.example.localization

enum class AppLanguage(val code: String, val nativeName: String) {
    PERSIAN("fa", "فارسی"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: PERSIAN
    }
}

enum class AppThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class MeasurementUnitSystem(val id: String) {
    METRIC("metric"),
    IMPERIAL("imperial");

    companion object {
        fun fromId(id: String?): MeasurementUnitSystem =
            entries.firstOrNull { it.id == id } ?: METRIC
    }
}

enum class AppCurrency(
    val code: String,
    val symbolFa: String,
    val symbolEn: String
) {
    IRT("IRT", "تومان", "Toman"),
    IRR("IRR", "ریال", "IRR"),
    USD("USD", "دلار", "$"),
    EUR("EUR", "یورو", "€");

    companion object {
        fun fromCode(code: String?): AppCurrency =
            entries.firstOrNull { it.code == code } ?: IRT
    }
}
