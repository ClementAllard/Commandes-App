package com.example.appcommandesmarchenoel.data.model

data class OptionGroup(val title: String, val choices: List<String>)

object DrinkOptions {
    val groups: Map<String, List<OptionGroup>> = mapOf(
        "Hot-dog" to listOf(
            OptionGroup("Choucroute", listOf("Choucroute", "Sans choucroute")),
            OptionGroup("Sauce", listOf("Ketchup", "Moutarde", "Ketchup + moutarde", "Sans sauce"))
        ),
        "Gaufre" to listOf(
            OptionGroup("Garniture", listOf("Sucre", "Cassonade", "Crème", "Nature"))
        )
    )
}