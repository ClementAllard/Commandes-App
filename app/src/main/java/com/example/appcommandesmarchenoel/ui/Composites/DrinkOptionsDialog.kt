package com.example.appcommandesmarchenoel.ui.Composites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcommandesmarchenoel.data.model.OptionGroup

@Composable
fun DrinkOptionsDialog(
    drinkName: String,
    groups: List<OptionGroup>,
    onConfirm: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val selected = remember {
        mutableStateListOf<String?>().apply { repeat(groups.size) { add(null) } }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(drinkName) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groups.forEachIndexed { index, group ->
                    Text(group.title, style = MaterialTheme.typography.titleSmall)
                    group.choices.forEach { choice ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected[index] = choice },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected[index] == choice,
                                onClick = { selected[index] = choice }
                            )
                            Text(choice)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected.all { it != null },
                onClick = { onConfirm(selected.filterNotNull()) }
            ) { Text("Ajouter") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}