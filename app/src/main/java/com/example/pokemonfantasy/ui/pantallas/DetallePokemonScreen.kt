package com.example.pokemonfantasy.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.data.Pokemon
import coil.compose.AsyncImage

@Composable
fun DetallePokemonScreen(
    pokemon: Pokemon,
    listaPokemons: List<Pokemon>,
    onBack: () -> Unit,
    onModificarClick: () -> Unit
) {
    val totalCombates = listaPokemons.count { it.nombre == pokemon.nombre }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${pokemon.nombre} que juega en tipo ${pokemon.tipo}",
            style = MaterialTheme.typography.titleLarge
        )

        AsyncImage(
            model = pokemon.urlImagen,
            contentDescription = "Imagen de ${pokemon.nombre}",
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(vertical = 8.dp)
        )

        Text(
            text = "Estadísticas ($totalCombates partido(s) jugados):",
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = "PS: ${pokemon.ps}")
        Text(text = "Ataque: ${pokemon.ataque}")
        Text(text = "Defensa: ${pokemon.defensa}")
        Text(text = "Ataq. Esp: ${pokemon.atEsp}")
        Text(text = "Def. Esp: ${pokemon.defEsp}")
        Text(text = "Velocidad: ${pokemon.velocidad}")

        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "${pokemon.nombre} es un Pokémon de categoría ${pokemon.posicion}")
        Text(text = "Enfrentamiento histórico contra ${pokemon.rival} el día ${pokemon.fecha}")

        Text(
            text = "Creado por: ${pokemon.creadoPor.ifBlank { "Sistema (Local)" }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { onBack() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Volver")
            }

            Button(
                onClick = { onModificarClick() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("Modificar")
            }
        }
    }
}