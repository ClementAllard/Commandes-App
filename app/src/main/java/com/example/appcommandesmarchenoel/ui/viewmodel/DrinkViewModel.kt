package com.example.appcommandesmarchenoel.ui.viewmodel

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcommandesmarchenoel.data.dao.CommandeDao
import com.example.appcommandesmarchenoel.data.entity.Commande
import com.example.appcommandesmarchenoel.data.model.Drink
import com.example.appcommandesmarchenoel.data.preferences.UserPreferences
import com.example.appcommandesmarchenoel.data.repository.DrinkRepository
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.commons.io.output.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class DrinkViewModel(private val dao: CommandeDao) : ViewModel() {
    val selections: SnapshotStateMap<Drink, Int> = mutableStateMapOf()
    var tableNumber: Int = 0
    var tableInput by mutableStateOf("")
    var userName by mutableStateOf("")
    var tablesEnabled by mutableStateOf(true)
    var cashierMode by mutableStateOf(false)
    val tablesActive: Boolean
        get() = tablesEnabled && !cashierMode
    var editingCommand: List<Commande>? by mutableStateOf(null)
    private val _allCommandes = MutableStateFlow<List<Commande>>(emptyList())
    val allCommandes: StateFlow<List<Commande>> = _allCommandes
    private val _commandesByDay = MutableStateFlow<List<Commande>>(emptyList())
    val commandesByDay: StateFlow<List<Commande>> = _commandesByDay
    private val _currentDay = MutableStateFlow<LocalDate?>(null)
    val currentDay: StateFlow<LocalDate?> = _currentDay
    private val _availableDays = MutableStateFlow<List<LocalDate>>(emptyList())
    val availableDays: StateFlow<List<LocalDate>> = _availableDays
    private var lastViewedDay: LocalDate? = null
    private var dayJob: Job? = null
    private var showingAll: Boolean = false

    init {
        viewModelScope.launch {
            dao.getAll().collect { commandes ->
                _allCommandes.value = commandes
                if (showingAll) _commandesByDay.value = commandes
                _availableDays.value = commandes
                    .map { commande ->
                        Instant.ofEpochMilli(commande.timestamp)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    .distinct()
                    .sorted()
            }
        }
        // --- Commandes de test - DEV only ---
        //insertDummyCommandes()
    }

    private fun getDayRange(date: LocalDate): Pair<Long, Long> {
        val start = date.atTime(0, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val end = start + 24L * 60 * 60 * 1000
        return start to end
    }

    private fun getNonEmptyDays(): List<LocalDate> {
        // Retourne uniquement les jours qui ont au moins une commande
        return _allCommandes.value
            .map { Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate() }
            .distinct()
            .sorted()
    }

    fun loadDay(date: LocalDate?) {
        lastViewedDay = date
        dayJob?.cancel()
        showingAll = date == null

        if (date == null) {
            // Toutes les commandes
            _commandesByDay.value = _allCommandes.value
            _currentDay.value = null
            return
        }

        // Cas d'un jour spécifique
        dayJob = viewModelScope.launch {
            val (start, end) = getDayRange(date)
            dao.getByDay(start, end).collect { list ->
                _commandesByDay.value = list
            }
        }
        _currentDay.value = date
    }

    fun showPreviousDay() {
        val nonEmptyDays = getNonEmptyDays()
        val current = _currentDay.value
        if (current != null) {
            val index = nonEmptyDays.indexOf(current)
            if (index > 0) loadDay(nonEmptyDays[index - 1])
            else loadDay(null) // revenir à "Toutes"
        }
    }

    fun showNextDay() {
        val nonEmptyDays = getNonEmptyDays()
        val current = _currentDay.value
        if (current != null) {
            val index = nonEmptyDays.indexOf(current)
            if (index != -1 && index < nonEmptyDays.lastIndex) {
                loadDay(nonEmptyDays[index + 1])
            }
        } else if (nonEmptyDays.isNotEmpty()) {
            // Passer au premier jour seulement si on n’est pas déjà à "Toutes"
            loadDay(nonEmptyDays.first())
        }
    }

    fun restoreLastViewedDayOrAll() {
        val sortedDays = availableDays.value.sorted()
        when {
            showingAll -> showAllCommandes() // rester sur Toutes
            lastViewedDay != null && lastViewedDay in sortedDays -> loadDay(lastViewedDay)
            sortedDays.isNotEmpty() -> loadDay(sortedDays.last())
            else -> showAllCommandes()
        }
    }


    fun showAllCommandes() {
        showingAll = true
        _currentDay.value = null
        _commandesByDay.value = _allCommandes.value
    }

    fun addDrink(drink: Drink) {
        selections[drink] = (selections[drink] ?: 0) + 1
    }

    fun removeDrink(drink: Drink) {
        val current = selections[drink] ?: return
        if (current > 1) selections[drink] = current - 1
        else selections.remove(drink)

        if (selections.isEmpty()) {
            editingCommand = null
        }
    }

    fun reset() {
        tableInput = ""
        selections.clear()
        editingCommand = null
    }

    fun saveCommande() {
        viewModelScope.launch {
            val currentEditing = editingCommand

            if (currentEditing != null) {
                currentEditing.forEach { dao.delete(it) }
                editingCommand = null
            }

            val timestamp = System.currentTimeMillis()

            selections.forEach { (drink, qty) ->
                dao.insert(
                    Commande(
                        drinkName = drink.name,
                        price = drink.price,
                        quantity = qty,
                        timestamp = timestamp,
                        tableNumber = tableNumber
                    )
                )
            }
            reset()
        }
    }

    fun deleteCommande(commande: Commande) {
        viewModelScope.launch {
            // Supprimer la commande
            dao.delete(commande)

            // Récupérer toutes les commandes
            val all = dao.getAll().first()
            _allCommandes.value = all

            // Recalculer les jours non vides
            val nonEmptyDays = all
                .map { Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate() }
                .distinct()
                .sorted()
            _availableDays.value = nonEmptyDays

            val current = _currentDay.value

            if (current != null) {
                if (current in nonEmptyDays) {
                    // Jour courant encore non vide → recharger normalement
                    loadDay(current)
                } else {
                    // Jour courant vide → trouver le jour le plus proche
                    val futureDay = nonEmptyDays.firstOrNull { it > current }
                    val pastDay = nonEmptyDays.lastOrNull { it < current }

                    when {
                        futureDay != null -> loadDay(futureDay)
                        pastDay != null -> loadDay(pastDay)
                        else -> showAllCommandes()
                    }
                }
            } else {
                // Mode "Toutes" → recharger toutes les commandes
                showAllCommandes()
            }
        }
    }

    fun startEditCommande(commandes: List<Commande>) {
        editingCommand = commandes
        tableNumber = commandes.firstOrNull()?.tableNumber ?: 0
        tableInput = if (tableNumber != 0) tableNumber.toString() else ""
        selections.clear()
        commandes.forEach { cmd ->
            val base = DrinkRepository.baseDrinkOf(cmd.drinkName)
            if (base != null) {
                val drink = if (base.name == cmd.drinkName) base else base.copy(name = cmd.drinkName)
                selections[drink] = cmd.quantity
            }
        }
    }

    fun trySaveWithInputTable(): Boolean {
        val num = tableInput.toIntOrNull()
        if (num != null) {
            tableNumber = num
        } else if (tablesActive) {
            return false
        } else if (editingCommand == null) {
            tableNumber = 0
        }
        saveCommande()
        return true
    }

    suspend fun loadPreferences(context: Context) {
        tablesEnabled = UserPreferences.getTablesEnabled(context).first()
        cashierMode = UserPreferences.getCashierMode(context).first()
        userName = UserPreferences.getUserName(context).first() ?: ""
    }

    fun saveUserName(context: Context, name: String) {
        userName = name
        viewModelScope.launch {
            UserPreferences.saveUserName(context, name)
        }
    }

    fun setTablesEnabled(context: Context, enabled: Boolean) {
        tablesEnabled = enabled
        viewModelScope.launch {
            UserPreferences.saveTablesEnabled(context, enabled)
        }
    }

    val visibleDrinks: List<Drink>
        get() = DrinkRepository.drinks.filter {
            val isTicketRecu = it.name.startsWith("Ticket Reçu")
            val isTicketVente = it.name.startsWith("Ticket ") && !isTicketRecu
            if (cashierMode) !isTicketRecu else !isTicketVente
        }

    fun setCashierMode(context: Context, enabled: Boolean) {
        cashierMode = enabled
        viewModelScope.launch {
            UserPreferences.saveCashierMode(context, enabled)
        }
    }

    fun exportSalesAsZIP(context: Context) {
        viewModelScope.launch {
            try {
                val list = allCommandes.first()
                if (list.isEmpty()) return@launch

                val userName = UserPreferences.getUserName(context).first() ?: "inconnu"
                val safeName = userName.replace(" ", "_")
                val year = LocalDate.now().year

                // ---------- CSV 1 : Détail des ventes ----------
                val ventesCsv = StringBuilder()
                ventesCsv.append("Boisson;Prix;Quantité;Total;Date;Table;Vendeur\n")

                list.forEach { c ->
                    val total = c.price * c.quantity
                    val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        .format(c.timestamp)

                    ventesCsv.append(
                        "${c.drinkName};${c.price};${c.quantity};" +
                                "${"%.2f".format(total)};$date;${c.tableNumber};$safeName\n"
                    )
                }

                // ---------- CSV 2 : Résumé ----------
                val resumeCsv = StringBuilder()
                resumeCsv.append("Boisson;Quantité Totale;Prix Total;Vendeur\n")

                val totalsParBoisson = list.groupBy { DrinkRepository.baseName(it.drinkName) }
                    .mapValues { entry ->
                        val quantity = entry.value.sumOf { it.quantity }
                        val total = entry.value.sumOf { it.quantity * it.price }
                        quantity to total
                    }

                totalsParBoisson.forEach { (drinkName, pair) ->
                    val (quantity, total) = pair
                    resumeCsv.append(
                        "$drinkName;$quantity;${"%.2f".format(total)};$safeName\n"
                    )
                }

                val totalGlobal = list.sumOf { it.price * it.quantity }
                resumeCsv.append("\nTOTAL GLOBAL;;${"%.2f".format(totalGlobal)}\n")

                // ---------- Création du ZIP ----------
                saveZip(
                    context = context,
                    ventesCsv = ventesCsv.toString(),
                    resumeCsv = resumeCsv.toString(),
                    year = year,
                    safeName = safeName
                )

            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Erreur export : ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                e.printStackTrace()
            }
        }
    }

    private fun saveZip(
        context: Context,
        ventesCsv: String,
        resumeCsv: String,
        year: Int,
        safeName: String
    ) {
        viewModelScope.launch {
            try {
                val zipFileName = "export_${year}_${safeName}.zip"

                val location = withContext(Dispatchers.IO) {
                    val zipBytes = ByteArrayOutputStream().use { bos ->
                        ZipOutputStream(bos).use { zip ->
                            zip.putNextEntry(ZipEntry("ventes_${year}_${safeName}.csv"))
                            zip.write(ventesCsv.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()

                            zip.putNextEntry(ZipEntry("resume_${year}_${safeName}.csv"))
                            zip.write(resumeCsv.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()
                        }
                        bos.toByteArray()
                    }
                    writeToDownloads(context, zipFileName, zipBytes)
                }

                Toast.makeText(context, "Export ZIP créé : $location", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur création ZIP : ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    private fun writeToDownloads(context: Context, fileName: String, bytes: ByteArray): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI

            resolver.delete(
                collection,
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
                arrayOf(fileName, "Download/")
            )

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(collection, values) ?: error("Création du fichier impossible")
            resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Écriture impossible")
            return "Téléchargements/$fileName"
        } else {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            file.writeBytes(bytes)
            return file.absolutePath
        }
    }

    fun insertDummyCommandes() {
        val now = System.currentTimeMillis()
        val dummyList = listOf(
            Commande(
                id = 0,
                drinkName = "Dummy Coca",
                quantity = 2,
                price = 2.5,
                tableNumber = 1,
                timestamp = now - 8 * 60 * 60 * 1000 // 8 heures avant
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Coca",
                quantity = 2,
                price = 2.5,
                tableNumber = 1,
                timestamp = now + 8 * 60 * 60 * 1000 // 8 heures après
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Pepsi",
                quantity = 2,
                price = 2.75,
                tableNumber = 1,
                timestamp = now - 12 * 60 * 60 * 1000 // 12 heures avant
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Pepsi",
                quantity = 2,
                price = 2.75,
                tableNumber = 1,
                timestamp = now + 12 * 60 * 60 * 1000 // 12 heures après
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Fanta",
                quantity = 1,
                price = 2.0,
                tableNumber = 2,
                timestamp = now - 24 * 60 * 60 * 1000 // hier
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Fanta",
                quantity = 1,
                price = 2.0,
                tableNumber = 2,
                timestamp = now + 24 * 60 * 60 * 1000 // demain
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Sprite",
                quantity = 1,
                price = 5.0,
                tableNumber = 4,
                timestamp = now - 3 * 24 * 60 * 60 * 1000 // Il y a 3 jours
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Sprite",
                quantity = 1,
                price = 5.0,
                tableNumber = 4,
                timestamp = now + 3 * 24 * 60 * 60 * 1000 // Dans 3 jours
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Eau plate",
                quantity = 3,
                price = 1.5,
                tableNumber = 3,
                timestamp = now // aujourd'hui
            )
        )

        dummyList.forEach {
            viewModelScope.launch {
                dao.insert(it)
            }
        }
    }
}