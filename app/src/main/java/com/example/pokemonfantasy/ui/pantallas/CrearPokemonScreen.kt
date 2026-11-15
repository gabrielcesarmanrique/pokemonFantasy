package com.example.pokemonfantasy.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon
import com.example.pokemonfantasy.data.Tipos
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearPokemonScreen(
    onPokemonCreated: (Pokemon) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var imagenTipoSeleccionada by remember { mutableIntStateOf(Tipos[6]) }
    var rivalLucha by remember { mutableStateOf("") }

    // Checkboxes para múltiples posiciones
    val rolesDisponibles = listOf("Atacante", "Defensor", "Apoyo", "Velocista", "Equilibrado")
    val rolesSeleccionados = remember { mutableStateListOf("Atacante") }

    // Fecha y DatePickerDialog de Material 3
    var fecha by remember {
        mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()))
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    var ps by remember { mutableFloatStateOf(50f) }
    var ataque by remember { mutableFloatStateOf(50f) }
    var defensa by remember { mutableFloatStateOf(50f) }
    var atEsp by remember { mutableFloatStateOf(50f) }
    var defEsp by remember { mutableFloatStateOf(50f) }
    var velocidad by remember { mutableFloatStateOf(50f) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            fecha = dateFormatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Nuevo Pokémon") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Atrás") }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Pokémon *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Selecciona el Tipo / Elemento:", style = MaterialTheme.typography.titleSmall)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(Tipos) { recursoId ->
                    val nombreTipoStr = try {
                        context.resources.getResourceEntryName(recursoId)
                    } catch (e: Exception) {
                        "desconocido"
                    }

                    val isSelected = imagenTipoSeleccionada == recursoId
                    Surface(
                        tonalElevation = if (isSelected) 8.dp else 2.dp,
                        shape = MaterialTheme.shapes.small,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable {
                            imagenTipoSeleccionada = recursoId
                        }
                    ) {
                        Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = recursoId),
                                contentDescription = nombreTipoStr,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }

            Text("Selecciona Posiciones (al menos una):", style = MaterialTheme.typography.titleSmall)
            rolesDisponibles.forEach { rol ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (rolesSeleccionados.contains(rol)) {
                                if (rolesSeleccionados.size > 1) {
                                    rolesSeleccionados.remove(rol)
                                } else {
                                    Toast.makeText(context, "Debes seleccionar al menos una posición", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                rolesSeleccionados.add(rol)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = rolesSeleccionados.contains(rol),
                        onCheckedChange = { checked ->
                            if (checked) {
                                rolesSeleccionados.add(rol)
                            } else {
                                if (rolesSeleccionados.size > 1) {
                                    rolesSeleccionados.remove(rol)
                                } else {
                                    Toast.makeText(context, "Debes seleccionar al menos una posición", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Text(text = rol)
                }
            }

            Text("Estadísticas Base:", style = MaterialTheme.typography.titleMedium)

            StatSlider(label = "PS: ${ps.toInt()}", value = ps) { ps = it }
            StatSlider(label = "Ataque: ${ataque.toInt()}", value = ataque) { ataque = it }
            StatSlider(label = "Defensa: ${defensa.toInt()}", value = defensa) { defensa = it }
            StatSlider(label = "Ataq. Esp: ${atEsp.toInt()}", value = atEsp) { atEsp = it }
            StatSlider(label = "Def. Esp: ${defEsp.toInt()}", value = defEsp) { defEsp = it }
            StatSlider(label = "Velocidad: ${velocidad.toInt()}", value = velocidad) { velocidad = it }

            OutlinedTextField(
                value = fecha,
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha del combate (DD/MM/YYYY)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Seleccionar fecha")
                    }
                },
                singleLine = true
            )

            OutlinedTextField(
                value = rivalLucha,
                onValueChange = { rivalLucha = it },
                label = { Text("¿Contra quién luchó? *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (nombre.isBlank()) {
                        Toast.makeText(context, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                    } else if (rolesSeleccionados.isEmpty()) {
                        Toast.makeText(context, "Debes seleccionar al menos una posición", Toast.LENGTH_SHORT).show()
                    } else if (rivalLucha.isBlank()) {
                        Toast.makeText(context, "El campo contra quién luchó no puede estar vacío", Toast.LENGTH_SHORT).show()
                    } else {
                        val tipoFinal = try {
                            context.resources.getResourceEntryName(imagenTipoSeleccionada)
                        } catch (e: Exception) {
                            "normal"
                        }

                        val posicionesStr = rolesSeleccionados.joinToString(", ")

                        val nuevoPokemon = Pokemon(
                            id = (0..100000).random(),
                            nombre = nombre.trim(),
                            tipo = tipoFinal,
                            ps = ps.toInt(),
                            ataque = ataque.toInt(),
                            defensa = defensa.toInt(),
                            atEsp = atEsp.toInt(),
                            defEsp = defEsp.toInt(),
                            velocidad = velocidad.toInt(),
                            posicion = posicionesStr,
                            rival = rivalLucha.trim(),
                            fecha = fecha,
                            imagenTipoRes = imagenTipoSeleccionada
                        )
                        onPokemonCreated(nuevoPokemon)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Pokémon")
            }
        }
    }
}

@Composable
fun StatSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 1f..255f,
            steps = 254
        )
    }
}
