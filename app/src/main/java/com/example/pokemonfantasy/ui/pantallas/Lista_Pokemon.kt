package com.example.pokemonfantasy.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon
import com.example.pokemonfantasy.ui.componentes.PokemonItem

@Composable
fun Lista_Pokemon(
    pokemons: List<Pokemon>,
    onNavigateToCrear: () -> Unit,
    onNavigateToDetalle: (Int) -> Unit,
    onDeletePokemons: (List<Pokemon>) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var isDeletionMode by remember { mutableStateOf(false) }
    val selectedForDeletion = remember { mutableStateListOf<Pokemon>() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val filteredList = pokemons.filter {
        it.tipo.startsWith(searchQuery, ignoreCase = true) || searchQuery.isBlank()
    }

    Scaffold(
        topBar = {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Busca pokémon por tipo (ej. fuego, agua)...") },
                singleLine = true
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ExtendedFloatingActionButton(
                    onClick = { if (!isDeletionMode) onNavigateToCrear() },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add") }
                )
                ExtendedFloatingActionButton(
                    onClick = {
                        if (isDeletionMode) {
                            if (selectedForDeletion.isNotEmpty()) {
                                showDeleteDialog = true
                            } else {
                                Toast.makeText(context, "No has seleccionado ningún elemento", Toast.LENGTH_SHORT).show()
                                isDeletionMode = false
                            }
                        } else {
                            isDeletionMode = true
                        }
                    },
                    icon = { Icon(Icons.Default.Delete, contentDescription = null) },
                    text = { Text("Delete") }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            items(filteredList) { pokemon ->
                val isSelected = selectedForDeletion.contains(pokemon)
                PokemonItem(
                    pokemon = pokemon,
                    isDeletionMode = isDeletionMode,
                    isSelected = isSelected,
                    onCheckedChange = { checked ->
                        if (checked) selectedForDeletion.add(pokemon)
                        else selectedForDeletion.remove(pokemon)
                    },
                    onClick = {
                        if (!isDeletionMode) {
                            onNavigateToDetalle(pokemon.id)
                        }
                    }
                )
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Confirmar borrado") },
                text = { Text("¿Deseas eliminar los elementos seleccionados?") },
                confirmButton = {
                    TextButton(onClick = {
                        onDeletePokemons(selectedForDeletion.toList())
                        selectedForDeletion.clear()
                        isDeletionMode = false
                        showDeleteDialog = false
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
