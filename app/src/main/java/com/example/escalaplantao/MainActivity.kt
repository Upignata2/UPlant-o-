package com.example.escalaplantao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ShiftPlannerScreen()
            }
        }
    }
}

@Composable
fun ShiftPlannerScreen() {
    val presets = listOf(
        "12x24" to ShiftSchedule(12, 24),
        "12x72" to ShiftSchedule(12, 72),
        "24x72" to ShiftSchedule(24, 72),
        "24x96" to ShiftSchedule(24, 96),
    )

    var yearText by remember { mutableStateOf("2026") }
    var startText by remember { mutableStateOf("01/01/2026 07:00") }
    var workHours by remember { mutableIntStateOf(12) }
    var restHours by remember { mutableIntStateOf(24) }
    var error by remember { mutableStateOf<String?>(null) }
    val entries = remember { mutableStateListOf<String>() }
    val parser = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale("pt", "BR")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Gerador de Escala Anual", style = MaterialTheme.typography.headlineSmall)
        Text("Preencha a escala e gere todos os plantões do ano.")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            presets.forEach { (label, value) ->
                Button(onClick = {
                    workHours = value.workHours
                    restHours = value.restHours
                }) { Text(label) }
            }
        }

        OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it.filter { c -> c.isDigit() } },
            label = { Text("Ano") },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = startText,
            onValueChange = { startText = it },
            label = { Text("Início do 1º plantão (dd/MM/yyyy HH:mm)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = workHours.toString(),
                onValueChange = { workHours = it.toIntOrNull() ?: 0 },
                label = { Text("Horas de trabalho") },
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = restHours.toString(),
                onValueChange = { restHours = it.toIntOrNull() ?: 0 },
                label = { Text("Horas de descanso") },
                modifier = Modifier.weight(1f),
            )
        }

        Button(onClick = {
            try {
                error = null
                val year = yearText.toInt()
                val start = LocalDateTime.parse(startText, parser)
                val plan = ShiftEngine.buildYearPlan(ShiftSchedule(workHours, restHours), start, year)
                entries.clear()
                entries += plan.map { ShiftEngine.label(it) }
            } catch (e: Exception) {
                entries.clear()
                error = "Dados inválidos. Exemplo de início: 01/01/2026 07:00"
            }
        }) {
            Text("Gerar escala do ano")
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }

        Text("Plantões gerados: ${entries.size}")

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(entries) { text ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(text, modifier = Modifier.padding(10.dp))
                }
            }
        }
    }
}
