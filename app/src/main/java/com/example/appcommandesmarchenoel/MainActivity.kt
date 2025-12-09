package com.example.appcommandesmarchenoel

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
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
import kotlin.math.absoluteValue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
            val context = LocalContext.current
            var showNameDialog by remember { mutableStateOf(false) }
            var savedName by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                savedName = UserPreferences.getUserName(context).first()
                showNameDialog = savedName == null
            }

            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = 2.5f,
                    fontScale = 1f
                )
            ) {
                AppCommandesMarcheNoelTheme {
                    if (showNameDialog) {
                        AskUserNameDialog { name ->
                            lifecycleScope.launch {
                                UserPreferences.saveUserName(context, name)
                                savedName = name
                                showNameDialog = false
                            }
                        }
                    }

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
}

@Composable
fun AskUserNameDialog(
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {},
        title = { Text("Bienvenue !") },
        text = {
            Column {
                Text("Veuillez entrer votre nom :")
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (text.isNotBlank()) onConfirm(text)
                }
            ) { Text("OK") }
        }
    )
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
    2.0 to Color(0xFFFFE066),
    2.5 to Color(0xFFFFA726),
    3.0 to Color(0xFFB0BEC5),
    3.5 to Color(0xFF3949AB),
    4.0 to Color(0xFF8E24AA),
    4.5 to Color(0xFF388E3C),
    5.0 to Color(0xFFD32F2F),
    8.0 to Color(0xFFD32F2F),
    9.0 to Color(0xFF64B5F6),
    11.0 to Color(0xFFF48FB1),
    17.0 to Color(0xFF616161)
)

fun colorForPrice(price: Double) = priceColors[price.absoluteValue] ?: Color.LightGray

fun categoryForDrink(drink: Drink): Double {
    return when (drink.name) {
        "Caution planche" -> 8.0 // On force la catégorie de la planche apéro
        "Caution rendue" -> 8.0
        else -> drink.price.absoluteValue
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
        Drink("Ticket rendu 2€", -2.0),
        Drink("Pils", 2.50),
        Drink("Vin rouge", 2.50),
        Drink("Vin blanc", 2.50),
        Drink("Rosé", 2.50),
        Drink("Ticket rendu 2.50€", -2.50),
        Drink("Diôle rosée", 3.0),
        Drink("Blanche", 3.0),
        Drink("Vin chaud", 3.0),
        Drink("Soupe à l'oignon", 3.0),
        Drink("Hot-dog", 3.0),
        Drink("Gaufre", 3.0),
        Drink("Croque-monsieur", 3.0),
        Drink("Ticket rendu 3€", -3.0),
        Drink("Troll", 3.50),
        Drink("Martini rouge", 3.50),
        Drink("Martini blanc", 3.50),
        Drink("Porto rouge", 3.50),
        Drink("Porto blanc", 3.50),
        Drink("Ricard", 3.50),
        Drink("Carlsberg 0°", 3.50),
        Drink("La Corne 0.4°", 3.50),
        Drink("Ticket rendu 3.50€", -3.50),
        Drink("Pêche Mel' Bush", 4.0),
        Drink("Moinette", 4.0),
        Drink("Bush de Noël", 4.0),
        Drink("Quintine de Noël", 4.0),
        Drink("Bon Secours de Noël", 4.0),
        Drink("Bon Secours Emérite", 4.0),
        Drink("Cava (verre)", 4.0),
        Drink("Ticket rendu 4€", -4.0),
        Drink("Paix Dieu (verre)", 4.50),
        Drink("Ticket rendu 4.50€", -4.50),
        Drink("Tartiflette", 8.0),
        Drink("Planche apéro", 8.0),
        Drink("Caution planche", 5.0),
        Drink("Caution rendue", -5.0),
        Drink("Ticket rendu 8€", -8.0),
        Drink("Moinette (bouteille)", 9.0),
        Drink("Ticket rendu 9€", -9.0),
        Drink("Paix Dieu (bouteille)", 11.0),
        Drink("Ticket rendu 11€", -11.0),
        Drink("Cava (bouteille)", 17.0),
        Drink("Ticket rendu 17€", -17.0)
    )
}

@Composable
fun DrinkSelectionScreen(viewModel: DrinkViewModel, navController: NavController) {
    val configuration = LocalConfiguration.current

    if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        DrinkSelectionPortrait(viewModel, navController)
    } else {
        DrinkSelectionLandscape(viewModel, navController)
    }
}

@Composable
fun DrinkSelectionPortrait(viewModel: DrinkViewModel, navController: NavController, modifier: Modifier = Modifier) {

    var navigateToCommandes by remember { mutableStateOf(false) }
    var askTableNumber by remember { mutableStateOf(false) }
    var tableInput by remember { mutableStateOf("") }
    val selections = viewModel.selections

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {

        val drinksByPrice = drinks.groupBy { categoryForDrink(it) }.toSortedMap()

        // --- Liste des boissons ---

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 110.dp),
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
                        onClick = { viewModel.addDrink(drink) },
                        modifier = Modifier.aspectRatio(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = colorForPrice(drink.price))
                    ) {
                        Text(drink.name, maxLines = 4)
                    }
                }
            }
        }

        // --- Commande en cours ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .heightIn(min = 150.dp), // Hauteur minimum pour contenir les items
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Commande :", style = MaterialTheme.typography.titleLarge)

                    if (viewModel.editingCommand != null) {
                        Text(
                            text = "Modification de la commande de la table ${viewModel.tableNumber}",
                            color = Color(0xFFD32F2F),
                            fontSize = 20.sp,
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Divider(modifier = Modifier.padding(vertical = 4.dp))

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
                                Text(
                                    "${drink.name} x$count = ${"%.2f".format(drink.price * count)}€",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.removeDrink(drink) },
                                        modifier = Modifier.size(25.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                    ) {
                                        Text("-", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    }

                                    Button(
                                        onClick = { viewModel.addDrink(drink) },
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
            }
        }

        // --- TOTAL ---
        val total = selections.entries.sumOf { (drink, count) ->
            drink.price * count
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .padding(vertical = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Text(
                "TOTAL = ${"%.2f".format(total)}€",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(12.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.reset() },
                modifier = Modifier.weight(1f)
                    .height(55.dp)
            ) {
                Text("Effacer la commande")
            }

            Button(
                onClick = {
                    if (selections.isNotEmpty()) {
                        if (viewModel.editingCommand != null) {
                            viewModel.saveCommande()
                        } else {
                            askTableNumber = true
                        }
                    }
                },
                modifier = Modifier.weight(1f)
                    .height(55.dp)
            ) {
                if (viewModel.editingCommand != null) {
                    Text("Modifier la commande")
                } else {
                    Text("Sauvegarder la commande")
                }
            }
        }

        Button(
            onClick = { navigateToCommandes = true },
            modifier = Modifier.fillMaxWidth()
        ) {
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
            val focusRequester = remember { FocusRequester() }

            AlertDialog(
                onDismissRequest = { askTableNumber = false },
                title = { Text("Numéro de table") },
                text = {
                    OutlinedTextField(
                        value = tableInput,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) {
                                tableInput = input
                            }
                        },
                        label = { Text("Entrez le numéro de la table") },
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .onGloballyPositioned {
                                // On demande le focus une fois que le TextField est positionné
                                focusRequester.requestFocus()
                            }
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
fun DrinkSelectionLandscape(
    viewModel: DrinkViewModel,
    navController: NavController
) {
    val selections = viewModel.selections
    var askTableNumber by remember { mutableStateOf(false) }
    var tableInput by remember { mutableStateOf("") }

    val drinksByPrice = drinks.groupBy { categoryForDrink(it) }.toSortedMap()

    Row(
        Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        // --- COLONNE GAUCHE : Grille de boissons ---
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 110.dp),
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            drinksByPrice.forEach { (price, drinkList) ->

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "Prix : ${"%.2f".format(price)}€",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(4.dp)
                    )
                }

                items(drinkList) { drink ->
                    Button(
                        onClick = { viewModel.addDrink(drink) },
                        modifier = Modifier.height(80.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorForPrice(drink.price))
                    ) {
                        Text(drink.name, maxLines = 4)
                    }
                }
            }
        }


        Spacer(Modifier.width(12.dp))

        // --- COLONNE DROITE : Commande en cours + actions ---
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {

            // Carte commande
            Card(
                Modifier.fillMaxWidth().weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(Modifier.padding(8.dp)) {

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Commande :", style = MaterialTheme.typography.titleLarge)

                        if (viewModel.editingCommand != null) {
                            Text(
                                text = "Modification de la commande de la table ${viewModel.tableNumber}",
                                color = Color(0xFFD32F2F),
                                fontSize = 20.sp,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Divider(Modifier.padding(vertical = 4.dp))

                    val sortedSelections = selections.entries
                        .sortedWith(compareBy(
                            { categoryForDrink(it.key) },
                            { drinks.indexOf(it.key) }
                        ))

                    LazyColumn(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        sortedSelections.forEach { (drink, count) ->
                            item {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${drink.name} x$count = ${"%.2f".format(drink.price * count)}€")

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Button(
                                            onClick = { viewModel.removeDrink(drink) },
                                            modifier = Modifier.size(28.dp),
                                            contentPadding = PaddingValues(0.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                        ) {
                                            Text("-", color = Color.White)
                                        }

                                        Button(
                                            onClick = { viewModel.addDrink(drink) },
                                            modifier = Modifier.size(28.dp),
                                            contentPadding = PaddingValues(0.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
                                        ) {
                                            Text("+", color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Total
            val total = selections.entries.sumOf { (drink, count) -> drink.price * count }

            Card(
                Modifier.fillMaxWidth().heightIn(min = 55.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    "TOTAL = ${"%.2f".format(total)}€",
                    Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.reset() },
                    modifier = Modifier.weight(1f).height(55.dp)
                ) {
                    Text("Effacer la commande")
                }

                Button(
                    onClick = {
                        if (selections.isNotEmpty()) {
                            if (viewModel.editingCommand != null) {
                                viewModel.saveCommande()
                            } else {
                                askTableNumber = true
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(55.dp)
                ) {
                    if (viewModel.editingCommand != null) {
                        Text("Modifier la commande")
                    } else {
                        Text("Sauvegarder la commande")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { navController.navigate("commandes") },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Voir les commandes")
            }
        }
    }


    // --- Dialog numéro de table (identique à ton code)
    if (askTableNumber) {
        AlertDialog(
            onDismissRequest = { askTableNumber = false },
            title = { Text("Numéro de table") },
            text = {
                OutlinedTextField(
                    value = tableInput,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) tableInput = input
                    },
                    label = { Text("Entrez le numéro de la table") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val num = tableInput.toIntOrNull()
                    if (num != null) {
                        viewModel.tableNumber = num
                        viewModel.saveCommande()
                        askTableNumber = false
                        tableInput = ""
                    }
                }) { Text("Valider") }
            },
            dismissButton = {
                TextButton(onClick = { askTableNumber = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun CommandeListScreen(viewModel: DrinkViewModel, navController: NavController) {
    val configuration = LocalConfiguration.current

    if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        CommandeListScreenPortrait(viewModel, navController)
    } else {
        CommandeListScreenLandscape(viewModel, navController)
    }
}

@Composable
fun CommandeListScreenPortrait(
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

        Text("Historique des commandes :", style = MaterialTheme.typography.titleLarge)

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

                        Button(
                            onClick = {
                                viewModel.startEditCommande(listeCommandes)
                                navController.navigate("selection")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                            contentPadding = PaddingValues(4.dp),
                            modifier = Modifier
                                .height(30.dp)
                                .padding(start = 8.dp)
                        ) {
                            Text("Modifier", color = Color.White)
                        }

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
                text = { Text("Voulez-vous vraiment supprimer cette commande ?") },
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

        // --- Quantités vendues par boisson ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(2.dp)) {
                Text(
                    "Quantités vendues",
                    style = MaterialTheme.typography.titleMedium
                )
                Divider()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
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

        Spacer(modifier = Modifier.height(6.dp))

        // --- Total global ---
        Card(
            modifier = Modifier.fillMaxWidth()
                .height(55.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "TOTAL GLOBAL = ${"%.2f".format(totalGlobal)}€",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Button(
            onClick = {
                if (!isNavigatingBack) {
                    isNavigatingBack = true
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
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

@Composable
fun CommandeListScreenLandscape(
    viewModel: DrinkViewModel,
    navController: NavController
) {
    var isNavigatingBack by remember { mutableStateOf(false) }
    val commandes by viewModel.allCommandes.collectAsState(initial = emptyList())

    var commandesToDelete by remember { mutableStateOf<List<Commande>?>(null) }

    // Grouper les commandes par timestamp
    val commandesParDate = commandes.groupBy { it.timestamp }.toSortedMap(reverseOrder())

    // Total global
    val totalGlobal = commandes.sumOf { it.price * it.quantity }

    // Totaux par boisson
    data class BoissonTotal(val name: String, val quantity: Int, val sousTotal: Double)

    val totalParBoisson: List<BoissonTotal> = commandes
        .groupBy { it.drinkName }
        .map { (name, liste) ->
            BoissonTotal(
                name = name,
                quantity = liste.sumOf { it.quantity },
                sousTotal = liste.sumOf { it.price * it.quantity }
            )
        }
        .sortedWith(compareBy { boisson ->
            DrinkRepository.drinks.indexOfFirst { it.name == boisson.name }
        })

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // -------------------------------------------------------
        //                 COLONNE GAUCHE
        //           Historique des commandes
        // -------------------------------------------------------
        Column(
            modifier = Modifier
                .weight(1.5f)
                .fillMaxHeight()
        ) {

            Text("Historique des commandes :", style = MaterialTheme.typography.titleLarge)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 8.dp),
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

                            Button(
                                onClick = {
                                    viewModel.startEditCommande(listeCommandes)
                                    navController.navigate("selection")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Modifier", color = Color.White)
                            }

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

                        val sortedCommandes = listeCommandes.sortedWith(
                            compareBy {
                                DrinkRepository.drinks.indexOfFirst { d -> d.name == it.drinkName }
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
                            Text(
                                "Total = ${"%.2f".format(totalCommande)}€",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }


        Spacer(modifier = Modifier.width(12.dp))


        // -------------------------------------------------------
        //                 COLONNE DROITE
        //      Quantités vendues / Totaux / Boutons
        // -------------------------------------------------------
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {

            // Quantités vendues par boisson
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(modifier = Modifier.padding(8.dp)) {

                    Text(
                        "Quantités vendues",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Divider()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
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

            Spacer(modifier = Modifier.height(12.dp))

            // Total global
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "TOTAL GLOBAL = ${"%.2f".format(totalGlobal)}€",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bouton retour
            Button(
                onClick = {
                    if (!isNavigatingBack) {
                        isNavigatingBack = true
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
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

    // -------------------------------------------------------
    //                 DIALOG DE CONFIRMATION
    // -------------------------------------------------------
    if (commandesToDelete != null) {
        AlertDialog(
            onDismissRequest = { commandesToDelete = null },
            title = { Text("Supprimer la commande") },
            text = { Text("Voulez-vous vraiment supprimer cette commande ?") },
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