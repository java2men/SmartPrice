package ru.embtlab.smartprice.domain.model.settings

enum class AppThemeMode(val title: String, val description: String) {
    SYSTEM(
        title = "Системная",
        description = "Автоматически подстраивается под тему устройства"
    ),
    LIGHT(
        title = "Светлая",
        description = "Яркое оформление для хорошо освещённых помещений"
    ),
    DARK(
        title = "Тёмная",
        description = "Комфортная тёмная палитра с пониженной яркостью"
    )
}
