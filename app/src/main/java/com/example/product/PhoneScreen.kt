package com.example.product

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// ===== Pantalla de telefono (abre la app real de llamadas) =====
@Composable
fun PhoneScreen(navController: NavController) {
    // Numero que se va escribiendo
    var numero by remember { mutableStateOf("") }
    // Necesario para lanzar el Intent que abre la app de telefono
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Muestra el numero escrito
        Text(
            text = if (numero.isEmpty()) "Marca un numero" else numero,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Light
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Filas de numeros del teclado
        val filas = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("0")
        )
        filas.forEach { fila ->
            Row(horizontalArrangement = Arrangement.Center) {
                fila.forEach { digito ->
                    Button(
                        onClick = {
                            // Solo agrega si todavia no llega a 10 digitos
                            if (numero.length < 10) numero += digito
                        },
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(text = digito, fontSize = 24.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Boton para borrar el ultimo numero
        Button(onClick = {
            if (numero.isNotEmpty()) numero = numero.dropLast(1)
        }) {
            Text(text = "Borrar")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Boton marcar: abre la app de telefono real con el numero escrito
        Button(onClick = {
            if (numero.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero"))
                context.startActivity(intent)
            }
        }) {
            Text(text = "Marcar")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Boton para volver al inicio
        Button(onClick = { navController.popBackStack() }) {
            Text(text = "Regresar")
        }
    }
}