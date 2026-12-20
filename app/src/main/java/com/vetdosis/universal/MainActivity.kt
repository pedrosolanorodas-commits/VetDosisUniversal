
package com.vetdosis.universal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = androidx.compose.ui.graphics.Color(0xFF176B45),
                    secondary = androidx.compose.ui.graphics.Color(0xFF70B98A)
                )
            ) {
                VetDosisApp()
            }
        }
    }
}

@Composable
fun VetDosisApp() {
    var screen by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    "VetDosis",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Calculadoras veterinarias")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = screen == 0,
                    onClick = { screen = 0 },
                    icon = { Text("💊") },
                    label = { Text("Fármacos") }
                )
                NavigationBarItem(
                    selected = screen == 1,
                    onClick = { screen = 1 },
                    icon = { Text("💧") },
                    label = { Text("Fluidoterapia") }
                )
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (screen == 0) {
                Farmacologia()
            } else {
                Fluidoterapia()
            }
        }
    }
}

@Composable
fun Campo(
    titulo: String,
    valor: String,
    cambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = cambio,
        label = { Text(titulo) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        singleLine = true
    )
}

fun numero(valor: String): Double =
    valor.replace(",", ".").toDoubleOrNull() ?: 0.0

fun formato(valor: Double): String =
    String.format(Locale.US, "%.2f", valor)

@Composable
fun Farmacologia() {
    var especie by remember { mutableStateOf("Perro") }
    var peso by remember { mutableStateOf("") }
    var farmaco by remember { mutableStateOf("") }
    var dosis by remember { mutableStateOf("") }
    var concentracion by remember { mutableStateOf("") }
    var unidadDosis by remember { mutableStateOf("mg/kg") }
    var unidadConcentracion by remember { mutableStateOf("mg/mL") }
    var modo by remember { mutableStateOf("Dosis en mg/kg") }
    var resultado by remember { mutableStateOf("") }

    val especies = listOf(
        "Perro", "Gato", "Bovino", "Equino", "Ovino",
        "Caprino", "Porcino", "Ave", "Cuy", "Conejo", "Otra"
    )

    Text("Calculadora farmacológica", style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold)
    Text("Introduce la dosis indicada por el profesional.")

    Spacer(Modifier.height(12.dp))

    Text("Especie")
    var expandEspecie by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expandEspecie,
        onExpandedChange = { expandEspecie = !expandEspecie }
    ) {
        OutlinedTextField(
            value = especie,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            label = { Text("Seleccionar especie") }
        )
        ExposedDropdownMenu(
            expanded = expandEspecie,
            onDismissRequest = { expandEspecie = false }
        ) {
            especies.forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        especie = it
                        expandEspecie = false
                    }
                )
            }
        }
    }

    Campo("Peso del animal (kg)", peso) { peso = it }
    Campo("Nombre del fármaco (opcional)", farmaco) { farmaco = it }

    Spacer(Modifier.height(10.dp))
    Text("Tipo de cálculo", fontWeight = FontWeight.Bold)

    Row {
        RadioButton(
            selected = modo == "Dosis en mg/kg",
            onClick = { modo = "Dosis en mg/kg"; resultado = "" }
        )
        Text("mg/kg", modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.width(16.dp))
        RadioButton(
            selected = modo == "Volumen mL/kg",
            onClick = { modo = "Volumen mL/kg"; resultado = "" }
        )
        Text("mL/kg", modifier = Modifier.padding(top = 12.dp))
    }

    Campo(
        if (modo == "Dosis en mg/kg") "Dosis" else "Dosis volumétrica (mL/kg)",
        dosis
    ) { dosis = it }

    if (modo == "Dosis en mg/kg") {
        var expandDosis by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandDosis,
            onExpandedChange = { expandDosis = !expandDosis }
        ) {
            OutlinedTextField(
                value = unidadDosis,
                onValueChange = {},
                readOnly = true,
                label = { Text("Unidad de dosis") },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandDosis,
                onDismissRequest = { expandDosis = false }
            ) {
                listOf("mg/kg", "µg/kg").forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = { unidadDosis = it; expandDosis = false }
                    )
                }
            }
        }

        Campo("Concentración del medicamento", concentracion) {
            concentracion = it
        }

        var expandConc by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandConc,
            onExpandedChange = { expandConc = !expandConc }
        ) {
            OutlinedTextField(
                value = unidadConcentracion,
                onValueChange = {},
                readOnly = true,
                label = { Text("Unidad de concentración") },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandConc,
                onDismissRequest = { expandConc = false }
            ) {
                listOf("mg/mL", "µg/mL", "g/mL").forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = { unidadConcentracion = it; expandConc = false }
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    Button(
        onClick = {
            val p = numero(peso)
            val d = numero(dosis)

            if (p <= 0 || d <= 0) {
                resultado = "Revisa el peso y la dosis."
            } else if (modo == "Volumen mL/kg") {
                resultado = "Volumen: ${formato(p * d)} mL"
            } else {
                val c = numero(concentracion)
                if (c <= 0) {
                    resultado = "Ingresa una concentración válida."
                } else {
                    val dosisMg = if (unidadDosis == "µg/kg") d / 1000.0 else d
                    val concentracionMg = when (unidadConcentracion) {
                        "µg/mL" -> c / 1000.0
                        "g/mL" -> c * 1000.0
                        else -> c
                    }
                    val ml = (p * dosisMg) / concentracionMg
                    resultado = "Cantidad: ${formato(p * dosisMg)} mg\nVolumen: ${formato(ml)} mL"
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("CALCULAR DOSIS")
    }

    if (resultado.isNotEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Text(
                resultado,
                modifier = Modifier.padding(18.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }

    Aviso()
}

@Composable
fun Fluidoterapia() {
    var especie by remember { mutableStateOf("Perro grande") }
    var peso by remember { mutableStateOf("") }
    var deshidratacion by remember { mutableStateOf("") }
    var perdidas by remember { mutableStateOf("0") }
    var horas by remember { mutableStateOf("24") }
    var factor by remember { mutableStateOf("20") }
    var resultado by remember { mutableStateOf("") }

    Text("Calculadora de fluidoterapia",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold)
    Text("Método de mantenimiento + déficit + pérdidas.")

    var expand by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expand,
        onExpandedChange = { expand = !expand }
    ) {
        OutlinedTextField(
            value = especie,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tipo de paciente") },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expand,
            onDismissRequest = { expand = false }
        ) {
            listOf("Perro grande", "Perro mediano", "Perro pequeño", "Gato").forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = { especie = it; expand = false }
                )
            }
        }
    }

    Campo("Peso (kg)", peso) { peso = it }
    Campo("Deshidratación (%)", deshidratacion) { deshidratacion = it }
    Campo("Pérdidas adicionales (mL)", perdidas) { perdidas = it }
    Campo("Tiempo de administración (horas)", horas) { horas = it }

    var expandFactor by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expandFactor,
        onExpandedChange = { expandFactor = !expandFactor }
    ) {
        OutlinedTextField(
            value = "$factor gotas/mL",
            onValueChange = {},
            readOnly = true,
            label = { Text("Equipo de venoclisis") },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandFactor,
            onDismissRequest = { expandFactor = false }
        ) {
            listOf("10", "15", "20", "60").forEach {
                DropdownMenuItem(
                    text = { Text("$it gotas/mL") },
                    onClick = { factor = it; expandFactor = false }
                )
            }
        }
    }

    Button(
        onClick = {
            val p = numero(peso)
            val des = numero(deshidratacion)
            val per = numero(perdidas)
            val h = numero(horas)
            val f = numero(factor)

            if (p <= 0 || h <= 0 || f <= 0 || des < 0 || per < 0) {
                resultado = "Revisa los datos ingresados."
            } else {
                val mantenimiento = when (especie) {
                    "Perro grande" -> 40.0
                    "Perro mediano" -> 50.0
                    else -> 60.0
                } * p
                val deficit = des * p * 10.0
                val total = mantenimiento + deficit + per
                val mlHora = total / h
                val gotas = mlHora * f / 60.0

                resultado = "Mantenimiento: ${formato(mantenimiento)} mL/día\n" +
                    "Déficit: ${formato(deficit)} mL\n" +
                    "Pérdidas: ${formato(per)} mL\n" +
                    "Volumen total: ${formato(total)} mL\n" +
                    "Velocidad: ${formato(mlHora)} mL/h\n" +
                    "Goteo: ${formato(gotas)} gotas/min"
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("CALCULAR FLUIDOTERAPIA")
    }

    if (resultado.isNotEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Text(
                resultado,
                modifier = Modifier.padding(18.dp),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }

    Aviso()
}

@Composable
fun Aviso() {
    Spacer(Modifier.height(18.dp))
    Text(
        "IMPORTANTE: herramienta educativa. Verifica la dosis, concentración, especie, vía y velocidad con el médico veterinario. La fluidoterapia requiere evaluación y reevaluación para evitar sobrecarga.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error
    )
}
