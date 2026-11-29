package com.example.pokemonfantasy.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon
import com.example.pokemonfantasy.shared.PokemonViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearPokemonScreen(
    pokemonViewModel: PokemonViewModel,
    onPokemonCreated: (Pokemon) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pokemonAEditar = pokemonViewModel.pokemonAEditar
    val esEdicion = pokemonAEditar != null

    var nombre by remember { mutableStateOf("") }
    var tipoPokemon by remember { mutableStateOf("Selecciona Tipo") }
    var urlImagenText by remember { mutableStateOf("") }
    var rivalLucha by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())) }

    var menuDesplegado by remember { mutableStateOf(false) }
    val listadoTipos = listOf(
        "Fuego", "Agua", "Planta", "Eléctrico", "Acero", "Bicho",
        "Dragón", "Fantasma", "Hada", "Hielo", "Lucha", "Normal",
        "Oscuro", "Psíquico", "Roca", "Tierra", "Veneno", "Volador"
    )

    val rolesDisponibles = listOf("Atacante", "Defensor", "Apoyo", "Velocista", "Equilibrado")
    val rolesSeleccionados = remember { mutableStateListOf("Atacante") }

    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    var ps by remember { mutableFloatStateOf(50f) }
    var ataque by remember { mutableFloatStateOf(50f) }
    var defensa by remember { mutableFloatStateOf(50f) }
    var atEsp by remember { mutableFloatStateOf(50f) }
    var defEsp by remember { mutableFloatStateOf(50f) }
    var velocidad by remember { mutableFloatStateOf(50f) }

    // NUEVO: LaunchedEffect rellena el formulario de forma segura solo si venimos de Edición
    LaunchedEffect(pokemonAEditar) {
        if (pokemonAEditar != null) {
            nombre = pokemonAEditar.nombre
            tipoPokemon = pokemonAEditar.tipo
            urlImagenText = pokemonAEditar.urlImagen
            rivalLucha = pokemonAEditar.rival
            fecha = pokemonAEditar.fecha
            ps = pokemonAEditar.ps.toFloat()
            ataque = pokemonAEditar.ataque.toFloat()
            defensa = pokemonAEditar.defensa.toFloat()
            atEsp = pokemonAEditar.atEsp.toFloat()
            defEsp = pokemonAEditar.defEsp.toFloat()
            velocidad = pokemonAEditar.velocidad.toFloat()
            rolesSeleccionados.clear()
            rolesSeleccionados.addAll(pokemonAEditar.posicion.split(", "))
        }
    }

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
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esEdicion) "Modificar Pokémon" else "Crear Nuevo Pokémon") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Atrás") } }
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
                singleLine = true,
            )

            Text("Selecciona el Tipo / Elemento *", style = MaterialTheme.typography.titleSmall)
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { menuDesplegado = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = tipoPokemon)
                }
                DropdownMenu(
                    expanded = menuDesplegado,
                    onDismissRequest = { menuDesplegado = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listadoTipos.forEach { tipoItem ->
                        DropdownMenuItem(
                            text = { Text(text = tipoItem) },
                            onClick = {
                                tipoPokemon = tipoItem
                                menuDesplegado = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = urlImagenText,
                onValueChange = { urlImagenText = it },
                label = { Text("URL de la imagen (Opcional, se autogenera si se deja vacío)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Selecciona Posiciones (al menos una):", style = MaterialTheme.typography.titleSmall)
            rolesDisponibles.forEach { rol ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (rolesSeleccionados.contains(rol)) {
                                if (rolesSeleccionados.size > 1) rolesSeleccionados.remove(rol)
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
                    } else if (tipoPokemon == "Selecciona Tipo") {
                        Toast.makeText(context, "Por favor, selecciona un tipo", Toast.LENGTH_SHORT).show()
                    } else if (rivalLucha.isBlank()) {
                        Toast.makeText(context, "El campo rival no puede estar vacío", Toast.LENGTH_SHORT).show()
                    } else {
                        val posicionesStr = rolesSeleccionados.joinToString(", ")
                        val nombreLimpio = nombre.trim()
                        val urlFinal = if (urlImagenText.isBlank()) {
                            "https://img.pokemondb.net/sprites/home/normal/${nombre.lowercase()}.png"
                        } else {
                            urlImagenText.trim()
                        }
                        val idFinal = if (pokemonAEditar != null) pokemonAEditar.id else (0..100000).random()
                        val pokemonSalvado = Pokemon(
                            id = idFinal,
                            nombre = nombreLimpio,
                            tipo = tipoPokemon.lowercase(),
                            ps = ps.toInt(),
                            ataque = ataque.toInt(),
                            defensa = defensa.toInt(),
                            atEsp = atEsp.toInt(),
                            defEsp = defEsp.toInt(),
                            velocidad = velocidad.toInt(),
                            posicion = posicionesStr,
                            rival = rivalLucha.trim(),
                            fecha = fecha,
                            urlImagen = urlFinal
                        )
                        onPokemonCreated(pokemonSalvado)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (esEdicion) "Guardar Cambios" else "Guardar Pokémon")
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