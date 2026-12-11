package com.sergiocv.mygymapp.ui.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sergiocv.mygymapp.model.CatalogTag

/**
 * Chip de filtro con menú desplegable. Sirve para músculos y para material
 * porque los dos son [CatalogTag] (genérico <T>).
 * Sin elegir: muestra [label] y "▾". Con un valor: muestra su nombre y "✕" para quitarlo.
 */
@Composable
fun <T : CatalogTag> TagFilterChip(
    label: String,
    selected: T?,
    options: List<T>,
    onSelect: (T?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = { Text(selected?.label ?: label) },
            trailingIcon = {
                if (selected != null) {
                    Text("✕", modifier = Modifier.clickable { onSelect(null) })
                } else {
                    Text("▾")
                }
            },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}
