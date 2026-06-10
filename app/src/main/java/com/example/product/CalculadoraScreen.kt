package com.example.product

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

// Convierte un numero a texto: sin ".0" si es entero, "Error" si no es valido
private fun formatear(valor: Double): String {
    if (valor.isNaN() || valor.isInfinite()) return "Error"
    return if (valor == valor.toLong().toDouble()) valor.toLong().toString() else valor.toString()
}

// Hace la operacion entre dos numeros
private fun calcular(a: Double, b: Double, op: String): Double = when (op) {
    "+" -> a + b
    "−" -> a - b
    "×" -> a * b
    "÷" -> if (b != 0.0) a / b else Double.NaN
    else -> b
}

@Composable
fun Calcu() {
    // ----- Estado de la calculadora -----
    var display by remember { mutableStateOf("0") }          // lo que se ve
    var operando1 by remember { mutableStateOf<Double?>(null) } // primer numero
    var operacion by remember { mutableStateOf<String?>(null) } // operador pendiente
    var reiniciar by remember { mutableStateOf(false) }      // el proximo digito empieza de cero
    var memoria by remember { mutableStateOf(0.0) }          // memoria (M)

    // ----- Funciones que cambian el estado -----
    fun escribirDigito(d: String) {
        if (reiniciar || display == "Error") {
            display = d
            reiniciar = false
        } else {
            display = if (display == "0") d else display + d
        }
    }

    fun escribirPunto() {
        if (reiniciar || display == "Error") {
            display = "0."
            reiniciar = false
        } else if (!display.contains(".")) {
            display += "."
        }
    }

    fun ponerOperacion(op: String) {
        val actual = display.toDoubleOrNull() ?: 0.0
        if (operando1 == null) {
            operando1 = actual
        } else if (operacion != null && !reiniciar) {
            val r = calcular(operando1!!, actual, operacion!!)
            operando1 = r
            display = formatear(r)
        }
        operacion = op
        reiniciar = true
    }

    fun igual() {
        val a = operando1
        val op = operacion
        if (a != null && op != null) {
            val b = display.toDoubleOrNull() ?: 0.0
            display = formatear(calcular(a, b, op))
            operando1 = null
            operacion = null
            reiniciar = true
        }
    }

    fun limpiarTodo() {
        display = "0"; operando1 = null; operacion = null; reiniciar = false
    }

    fun borrarUltimo() {
        if (reiniciar || display == "Error") { display = "0"; return }
        display = if (display.length > 1) display.dropLast(1) else "0"
    }

    fun negar() {
        val v = display.toDoubleOrNull() ?: 0.0
        if (v != 0.0) display = formatear(-v)
    }

    fun porcentaje() {
        val v = display.toDoubleOrNull() ?: 0.0
        val base = operando1
        display = if (base != null) formatear(base * v / 100.0) else "0"
        reiniciar = true
    }

    fun unaria(tipo: String) {
        val v = display.toDoubleOrNull() ?: 0.0
        val r = when (tipo) {
            "1/x" -> if (v != 0.0) 1.0 / v else Double.NaN
            "x2" -> v * v
            "raiz" -> if (v >= 0.0) sqrt(v) else Double.NaN
            else -> v
        }
        display = formatear(r)
        reiniciar = true
    }

    fun usarMemoria(tipo: String) {
        val v = display.toDoubleOrNull() ?: 0.0
        when (tipo) {
            "MC" -> memoria = 0.0
            "MR" -> { display = formatear(memoria); reiniciar = true }
            "MS" -> memoria = v
            "M+" -> memoria += v
            "M-" -> memoria -= v
        }
    }

    // ----- Interfaz -----
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F3F3))
    ) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "☰", fontSize = 20.sp, color = Color(0xFF1C1C1C))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Estandar", fontSize = 22.sp, modifier = Modifier.weight(1f), color = Color(0xFF1C1C1C))
        }

        // Display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(end = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(text = display, fontSize = 72.sp, fontWeight = FontWeight.Normal, color = Color(0xFF1C1C1C), maxLines = 1)
        }

        // Fila memoria
        Row(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            BotonMemoria("MC") { usarMemoria("MC") }
            BotonMemoria("MR") { usarMemoria("MR") }
            BotonMemoria("M+") { usarMemoria("M+") }
            BotonMemoria("M−") { usarMemoria("M-") }
            BotonMemoria("MS") { usarMemoria("MS") }
        }

        // Fila 1: % CE C ⌫
        Row(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            BotonCalc("%") { porcentaje() }
            BotonCalc("CE") { display = "0" }
            BotonCalc("C") { limpiarTodo() }
            BotonCalc("⌫") { borrarUltimo() }
        }

        // Fila 2: 1/x x² √x ÷
        Row(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            BotonCalc("¹⁄ₓ") { unaria("1/x") }
            BotonCalc("𝓍²") { unaria("x2") }
            BotonCalc("²√𝓍") { unaria("raiz") }
            BotonCalc("÷", tamanoTexto = 22) { ponerOperacion("÷") }
        }

        // Fila 3: 7 8 9 ×
        Row(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            BotonCalc("7", fondo = Color.White) { escribirDigito("7") }
            BotonCalc("8", fondo = Color.White) { escribirDigito("8") }
            BotonCalc("9", fondo = Color.White) { escribirDigito("9") }
            BotonCalc("×", tamanoTexto = 22) { ponerOperacion("×") }
        }

        // Fila 4: 4 5 6 −
        Row(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            BotonCalc("4", fondo = Color.White) { escribirDigito("4") }
            BotonCalc("5", fondo = Color.White) { escribirDigito("5") }
            BotonCalc("6", fondo = Color.White) { escribirDigito("6") }
            BotonCalc("−", tamanoTexto = 22) { ponerOperacion("−") }
        }

        // Fila 5: 1 2 3 +
        Row(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            BotonCalc("1", fondo = Color.White) { escribirDigito("1") }
            BotonCalc("2", fondo = Color.White) { escribirDigito("2") }
            BotonCalc("3", fondo = Color.White) { escribirDigito("3") }
            BotonCalc("+", tamanoTexto = 22) { ponerOperacion("+") }
        }

        // Fila 6: +/− 0 . =
        Row(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            BotonCalc("⁺⁄₋", fondo = Color.White) { negar() }
            BotonCalc("0", fondo = Color.White) { escribirDigito("0") }
            BotonCalc(".", fondo = Color.White) { escribirPunto() }
            BotonCalc("=", fondo = Color(0xFF1F5D6B), colorTexto = Color.White, tamanoTexto = 24) { igual() }
        }
    }
}

// Boton normal de la calculadora (ocupa el mismo ancho en su fila)
@Composable
private fun RowScope.BotonCalc(
    texto: String,
    fondo: Color = Color(0xFFF9F9F9),
    colorTexto: Color = Color(0xFF1C1C1C),
    tamanoTexto: Int = 18,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(1.dp)
            .background(fondo)
            .clickable { onClick() },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = texto, fontSize = tamanoTexto.sp, color = colorTexto)
    }
}

// Boton pequeno de la fila de memoria
@Composable
private fun RowScope.BotonMemoria(texto: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable { onClick() },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = texto, fontSize = 12.sp, color = Color(0xFF1C1C1C), fontWeight = FontWeight.SemiBold)
    }
}