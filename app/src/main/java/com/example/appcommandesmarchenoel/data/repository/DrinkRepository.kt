package com.example.appcommandesmarchenoel.data.repository

import com.example.appcommandesmarchenoel.R
import com.example.appcommandesmarchenoel.data.model.Drink

object DrinkRepository {
    val drinks = listOf<Drink>(
        Drink("Ticket 2€", 2.0, R.drawable.ticket_jaune),
        Drink("Eau plate", 2.0, R.drawable.eau_plate),
        Drink("Eau pétillante", 2.0, R.drawable.eau_gazeuze),
        Drink("Coca", 2.0, R.drawable.coca_cola),
        Drink("Coca zéro", 2.0, R.drawable.coca_zero),
        Drink("Limonade", 2.0, R.drawable.limonade_villers_verre),
        Drink("Café", 2.0, R.drawable.coffee),
        Drink("Chocolat Chaud", 2.0, R.drawable.hot_chocolate),
        Drink("Jus de pommes", 2.0, R.drawable.jus_pomme),
        Drink("Jus pommes et poires", 2.0, R.drawable.jus_pomme_poire),
        Drink("Ticket Reçu 2€", -2.0, R.drawable.ticket_jaune),

        Drink("Ticket 2.50€", 2.50, R.drawable.ticket_orange),
        Drink("Pils", 2.50, R.drawable.legendaire_verre),
        Drink("Vin rouge", 2.50, R.drawable.vin_rouge_verre),
        Drink("Vin blanc", 2.50, R.drawable.vin_blanc_verre),
        Drink("Vin rosé", 2.50, R.drawable.vin_rose_verre),
        Drink("Ticket Reçu 2.50€", -2.50, R.drawable.ticket_orange),

        Drink("Ticket 3€", 3.0, R.drawable.ticket_blanc),
        Drink("Blanche", 3.0, R.drawable.blanche_verre),
        Drink("Silly Kriek", 3.0, R.drawable.silly_kriek),
        Drink("Vin chaud", 3.0, R.drawable.vin_chaud),
        Drink("Soupe à l'oignon", 3.0, R.drawable.soupe_oignon),
        Drink("Hot-dog", 3.0, R.drawable.hot_dog),
        Drink("Gaufre", 3.0, R.drawable.gaufre),
        Drink("Croque-monsieur", 3.0, R.drawable.croque_monsieur),
        Drink("Ticket Reçu 3€", -3.0, R.drawable.ticket_blanc),

        Drink("Ticket 3.50€", 3.50, R.drawable.ticket_bleu),
        Drink("Troll", 3.50, R.drawable.troll_verre),
        Drink("Martini rouge", 3.50, R.drawable.martini_rouge_verre),
        Drink("Martini blanc", 3.50, R.drawable.martini_blanc_verre),
        Drink("Porto rouge", 3.50, R.drawable.porto_rouge),
        Drink("Porto blanc", 3.50, R.drawable.porto_blanc),
        Drink("Ricard", 3.50, R.drawable.ricard),
        Drink("Carlsberg 0°", 3.50, R.drawable.carlsberg_0_verre),
        Drink("Chouffe Cherry 0°", 3.50, R.drawable.chouffe_cherry_verre),
        Drink("La Corne 0.4°", 3.50, R.drawable.la_corne_04_verre),
        Drink("Ticket Reçu 3.50€", -3.50, R.drawable.ticket_bleu),

        Drink("Ticket 4€", 4.0, R.drawable.ticket_mauve),
        Drink("Pêche Mel' Bush", 4.0, R.drawable.peche_mel_bush_verre),
        Drink("Moinette", 4.0, R.drawable.moinette_verre),
        Drink("Bush de Noël", 4.0, R.drawable.bush_noel_verre),
        Drink("Quintine Ambrée", 4.0, R.drawable.quintine_ambree_verre),
        Drink("Quintine de Noël", 4.0, R.drawable.quintine_de_noel_verre),
        Drink("Bon Secours de Noël", 4.0, R.drawable.bon_secours_noel_verre),
        Drink("Cava (verre)", 4.0, R.drawable.cava_verre),
        Drink("Ticket Reçu 4€", -4.0, R.drawable.ticket_mauve),

        Drink("Ticket 4.50€", 4.50, R.drawable.ticket_vert),
        Drink("Paix Dieu (verre)", 4.50, R.drawable.paix_dieu_verre),
        Drink("Ticket Reçu 4.50€", -4.50, R.drawable.ticket_vert),

        Drink("Ticket 8€", 8.0, R.drawable.ticket_rouge),
        Drink("Tartiflette", 8.0, R.drawable.tartiflette),
        Drink("Planche apéro", 8.0, R.drawable.planche_apero),
        Drink("Caution planche", 5.0, R.drawable.planche),
        Drink("Caution rendue", -5.0, R.drawable.planche),
        Drink("Ticket Reçu 8€", -8.0, R.drawable.ticket_rouge),

        Drink("Ticket 9€", 9.0, R.drawable.ticket_bleu_clair),
        Drink("Moinette (bouteille)", 9.0, R.drawable.moinette_bouteille),
        Drink("Ticket Reçu 9€", -9.0, R.drawable.ticket_bleu_clair),

        Drink("Ticket 11€", 11.0, R.drawable.ticket_rose),
        Drink("Paix Dieu (bouteille)", 11.0, R.drawable.paix_dieu_bouteille),
        Drink("Ticket Reçu 11€", -11.0, R.drawable.ticket_rose),

        Drink("Ticket 17€", 17.0, R.drawable.ticket_noir),
        Drink("Cava (bouteille)", 17.0, R.drawable.cava_bouteille),
        Drink("Ticket Reçu 17€", -17.0, R.drawable.ticket_noir)
    )

    fun isTicket(name: String): Boolean = name.startsWith("Ticket ")

    fun sortIndex(name: String): Int {
        val idx = drinks.indexOf(baseDrinkOf(name))
        val base = if (idx < 0) drinks.size else idx
        return if (isTicket(name)) base + drinks.size + 1 else base
    }
    fun baseDrinkOf(name: String): Drink? =
        drinks.firstOrNull { it.name == name }
            ?: drinks.firstOrNull { name.startsWith(it.name + " (") }

    fun baseName(name: String): String = baseDrinkOf(name)?.name ?: name
}