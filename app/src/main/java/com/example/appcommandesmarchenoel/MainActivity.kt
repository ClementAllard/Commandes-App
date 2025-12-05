package com.example.appcommandesmarchenoel

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.appcommandesmarchenoel.DrinkRepository.drinks
import com.example.appcommandesmarchenoel.ui.theme.AppCommandesMarcheNoelTheme
import kotlinx.coroutines.flow.Flow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "commandes.db"
        )
            .fallbackToDestructiveMigration()
            .build()

        val viewModelFactory = DrinkViewModelFactory(db.commandeDao())
        val viewModel: DrinkViewModel = ViewModelProvider(this, viewModelFactory)[DrinkViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            AppCommandesMarcheNoelTheme {
                val navController = rememberNavController()
                Scaffold { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "selection",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("selection") {
                            DrinkSelectionScreen(
                                viewModel = viewModel,
                                navController = navController
                            )
                        }

                        composable("commandes") {
                            CommandeListScreen(
                                viewModel = viewModel,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    }
}

data class Drink(
    val name: String,
    val price: Double
)

@Entity
data class Commande(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drinkName: String,
    val price: Double,
    val quantity: Int,
    val timestamp: Long,
    val tableNumber: Int
    )

val priceColors = mapOf(
    2.0 to Color(0xFFFFEB3B),
    2.5 to Color(0xFFFFA500),
    3.0 to Color(0xFFC8C8C8),
    3.5 to Color(0xFF00008B),
    4.0 to Color(0xFF800080),
    4.5 to Color(0xFF006400),
    5.0 to Color(0xFFFF0000),
    8.0 to Color(0xFFFF0000),
    9.0 to Color(0xFFADD8E6),
    11.0 to Color(0xFFFFC0CB),
    17.0 to Color(0xFF000000)
)

fun colorForPrice(price: Double) = priceColors[price] ?: Color.LightGray

fun categoryForDrink(drink: Drink): Double {
    return when (drink.name) {
        "Caution planche" -> 8.0 // On force la catégorie de la planche apéro
        else -> drink.price
    }
}

object DrinkRepository {
    val drinks = listOf<Drink>(
        Drink("Eau plate", 2.0),
        Drink("Eau pétillante", 2.0),
        Drink("Coca", 2.0),
        Drink("Coca zéro", 2.0),
        Drink("Limonade", 2.0),
        Drink("Café", 2.0),
        Drink("Chocolat Chaud", 2.0),
        Drink("Jus de pommes", 2.0),
        Drink("Jus pommes et poires", 2.0),
        Drink("Pils", 2.50),
        Drink("Vin rouge", 2.50),
        Drink("Vin blanc", 2.50),
        Drink("Rosé", 2.50),
        Drink("Diôle rosée", 3.0),
        Drink("Blanche", 3.0),
        Drink("Vin chaud", 3.0),
        Drink("Soupe à l'oignon", 3.0),
        Drink("Hot-dog", 3.0),
        Drink("Gaufre", 3.0),
        Drink("Croque-monsieur", 3.0),
        Drink("Troll", 3.50),
        Drink("Martini rouge", 3.50),
        Drink("Martini blanc", 3.50),
        Drink("Porto rouge", 3.50),
        Drink("Porto blanc", 3.50),
        Drink("Ricard", 3.50),
        Drink("Carlsberg 0°", 3.50),
        Drink("La Corne 0.4°", 3.50),
        Drink("Pêche Mel' Bush", 4.0),
        Drink("Moinette", 4.0),
        Drink("Bush de Noël", 4.0),
        Drink("Quintine de Noël", 4.0),
        Drink("Bon Secours de Noël", 4.0),
        Drink("Bon Secours Emérite", 4.0),
        Drink("Cava (verre)", 4.0),
        Drink("Paix Dieu (verre)", 4.50),
        Drink("Tartiflette", 8.0),
        Drink("Planche apéro", 8.0),
        Drink("Caution planche", 5.0),
        Drink("Moinette (bouteille)", 9.0),
        Drink("Paix Dieu (bouteille)", 11.0),
        Drink("Cava (bouteille)", 17.0)
    )
}

@Composable
fun DrinkSelectionScreen(viewModel: DrinkViewModel, navController: NavController, modifier: Modifier = Modifier) {

    var navigateToCommandes by remember { mutableStateOf(false) }
    var askTableNumber by remember { mutableStateOf(false) }
    var tableInput by remember { mutableStateOf("") }
    val selections = viewModel.selections

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {

        Text("Sélectionnez une boisson :", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        val drinksByPrice = drinks.groupBy { categoryForDrink(it) }.toSortedMap()

        // --- Liste des boissons ---

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            drinksByPrice.forEach { (price, drinkList) ->

                // Affichage du prix de la catégorie
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "Prix : ${"%.2f".format(price)}€",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // Affichage des boissons de cette catégorie
                items(drinkList) { drink ->
                    Button(
                        onClick = { selections[drink] = (selections[drink] ?: 0) + 1 },
                        modifier = Modifier.aspectRatio(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = colorForPrice(drink.price))
                    ) {
                        Text(drink.name, maxLines = 3)
                    }
                }
            }
        }

        // --- Liste des commandes ---
        Spacer(modifier = Modifier.height(16.dp))

        Text("Liste des commandes :", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(8.dp))

        val sortedSelections = selections.entries
            .sortedWith(compareBy(
                { categoryForDrink(it.key) },
                { drinks.indexOf(it.key) }
            ))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 150.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sortedSelections.forEach { (drink, count) ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Nom et total pour cette boisson
                        Text("${drink.name} x$count = ${"%.2f".format(drink.price * count)}€",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )

                        // Boutons -
                        Row (
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val current = selections[drink] ?: 0
                                    if (current > 1) {
                                        selections[drink] = current - 1
                                    } else {
                                        selections.remove(drink)
                                    }
                                },
                                modifier = Modifier.size(25.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) {
                                Text("-", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Boutons +
                            Button(
                                onClick = {
                                    selections[drink] = (selections[drink] ?: 0) + 1
                                },
                                modifier = Modifier.size(25.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
                            ) {
                                Text("+", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // --- TOTAL ---
        Divider()
        val total = selections.entries.sumOf { (drink, count) ->
            drink.price * count
        }

        Text(
            "TOTAL = ${"%.2f".format(total)}€",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (selections.isNotEmpty()) {
                    askTableNumber = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sauvegarder la commande")
        }

        Button(
            onClick = { selections.clear() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Remettre à zéro")
        }

        // Bouton Voir les commandes enregistrées
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { navigateToCommandes = true }) {
            Text("Voir toutes les commandes")
        }

        if (navigateToCommandes) {
            LaunchedEffect(Unit) {
                navController.navigate("commandes") {
                    launchSingleTop = true
                }
                navigateToCommandes = false
            }
        }

        if (askTableNumber) {
            AlertDialog(
                onDismissRequest = { askTableNumber = false },
                title = { Text("Numéro de table") },
                text = {
                    OutlinedTextField(
                        value = tableInput,
                        onValueChange = { tableInput = it },
                        label = { Text("Entrez le numéro de la table") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val num = tableInput.toIntOrNull()
                        if (num != null) {
                            viewModel.tableNumber = num
                            viewModel.saveCommande()
                            tableInput = ""
                            askTableNumber = false
                        }
                    }) {
                        Text("Valider")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { askTableNumber = false }) {
                        Text("Annuler")
                    }
                }
            )
        }
    }
}

@Composable
fun CommandeListScreen(
    viewModel: DrinkViewModel,
    navController: NavController
) {
    var isNavigatingBack by remember { mutableStateOf(false) }
    val commandes by viewModel.allCommandes.collectAsState(initial = emptyList())

    var commandesToDelete by remember { mutableStateOf<List<Commande>?>(null) }

    // Grouper les commandes par timestamp pour l'historique
    val commandesParDate = commandes.groupBy { it.timestamp }.toSortedMap(reverseOrder())

    // Total global
    val totalGlobal = commandes.sumOf { it.price * it.quantity }

    // Calculer quantité et sous-total par boisson
    data class BoissonTotal(val name: String, val quantity: Int, val sousTotal: Double)

    val totalParBoisson: List<BoissonTotal> = commandes
        .groupBy { it.drinkName }
        .map { (name, liste) ->
            val quantity = liste.sumOf { it.quantity }
            val sousTotal = liste.sumOf { it.quantity * it.price }
            BoissonTotal(name, quantity, sousTotal)
        }
        .sortedWith(compareBy { boisson ->
            DrinkRepository.drinks.indexOfFirst { it.name == boisson.name }
        })

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("Historique des commandes", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            commandesParDate.forEach { (timestamp, listeCommandes) ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Table ${listeCommandes.first().tableNumber} - " +
                                    java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(timestamp),
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Bouton pour supprimer la commande entière
                        Button(
                            onClick = { commandesToDelete = listeCommandes },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Supprimer", color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Tri des commandes selon l'ordre de sélection
                    val sortedCommandes = listeCommandes.sortedWith(
                        compareBy { drink ->
                            DrinkRepository.drinks.indexOfFirst { it.name == drink.drinkName }
                        }
                    )

                    sortedCommandes.forEach { commande ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${commande.drinkName} x${commande.quantity}")
                            Text("${"%.2f".format(commande.price * commande.quantity)}€")
                        }
                    }

                    val totalCommande = listeCommandes.sumOf { it.price * it.quantity }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text("Total = ${"%.2f".format(totalCommande)}€", style = MaterialTheme.typography.bodyMedium)
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }

        // --- Dialog de confirmation ---
        if (commandesToDelete != null) {
            AlertDialog(
                onDismissRequest = { commandesToDelete = null },
                title = { Text("Supprimer la commande") },
                text = { Text("Voulez-vous vraiment supprimer cette commande entière ?") },
                confirmButton = {
                    TextButton(onClick = {
                        commandesToDelete?.forEach { viewModel.deleteCommande(it) }
                        commandesToDelete = null
                    }) {
                        Text("Oui")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { commandesToDelete = null }) {
                        Text("Non")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Quantités vendues par boisson ---
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),   // ← Taille réduite et fixe
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    "Quantités vendues par boisson",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    totalParBoisson.forEach { boisson ->
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(boisson.name)
                                Text("x${boisson.quantity} = ${"%.2f".format(boisson.sousTotal)}€")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Total global ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "TOTAL GLOBAL = ${"%.2f".format(totalGlobal)}€",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (!isNavigatingBack) {
                    isNavigatingBack = true
                    navController.popBackStack()
                }
            },
            enabled = !isNavigatingBack
        ) {
            Text("Retour")
        }

        val context = LocalContext.current

        Button(
            onClick = {
                viewModel.exportAllSalesLegacy(context)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Télécharger l'historique complet")
        }
    }
}

@Dao
interface CommandeDao {
    @Query("SELECT * FROM Commande ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Commande>>

    @Insert
    suspend fun insert(commande: Commande)

    @Delete
    suspend fun delete(commande: Commande)
}

@Database(entities = [Commande::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun commandeDao(): CommandeDao
}