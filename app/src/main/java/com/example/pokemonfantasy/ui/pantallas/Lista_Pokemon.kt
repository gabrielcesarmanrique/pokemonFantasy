package com.example.pokemonfantasy.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon
import com.example.pokemonfantasy.ui.componentes.PokemonItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lista_Pokemon(
    pokemons: List<Pokemon>,
    onNavigateToCrear: () -> Unit,
    onNavigateToDetalle: (Int) -> Unit,
    onDeletePokemons: (List<Pokemon>) -> Unit,
    onEnviarSmsClick: () -> Unit,
    onCerrarSesionClick: () -> Unit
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
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) { //Botón Add
                Button(
                    onClick = { if (!isDeletionMode) onNavigateToCrear() },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Add", style = MaterialTheme.typography.bodyMedium)
                }

                //Botón SMS
                Button(
                    onClick = { onEnviarSmsClick() },
                    modifier = Modifier.weight(1.2f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("SMS", style = MaterialTheme.typography.bodyMedium)
                }

                //Botón SALIR
                Button(
                    onClick = { onCerrarSesionClick() },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Salir", style = MaterialTheme.typography.bodyMedium)
                }

                //Botón DELETE
                Button(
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
                    modifier = Modifier.weight(1.1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Delete", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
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
