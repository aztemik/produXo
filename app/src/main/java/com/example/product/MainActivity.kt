package com.example.product

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavegacion()
        }
    }
}

@Composable
fun AppNavegacion() {
    val navController = rememberNavController()
    NavHost(
        navController = navController, startDestination = "bloqueo") {
        composable("bloqueo") { PantallaBloqueo(navController) }
        composable("inicio") { PantallaInicio() }
        composable("desbloqueo") { HomeScreen(navController) }
        // HomeScreen() esta en HomeScreen.kt (mismo paquete, no necesita import)
        composable("home") { HomeScreen(navController) }
        // Calcu() esta en CalculadoraScreen.kt (mismo paquete)
        composable("calculadora") { Calcu() }
    }
}

// ===== Pantalla de bloqueo (sin Box, el fondo va con paint) =====
@Composable
fun PantallaBloqueo(navController: NavController) {
    // Contexto para abrir la camara nativa
    val context = LocalContext.current

    // Estados para la hora y fecha en vivo
    var horaActual by remember { mutableStateOf("") }
    var fechaActual by remember { mutableStateOf("") }

    // Se actualiza cada segundo con la hora del dispositivo/PC
    LaunchedEffect(Unit) {
        while (true) {
            val ahora = Date()
            horaActual = SimpleDateFormat("H:mm", Locale.getDefault()).format(ahora)
            fechaActual = SimpleDateFormat("EEEE dd/MM", Locale("es", "MX"))
                .format(ahora)
                .replaceFirstChar { it.uppercase() } // primera letra en mayuscula
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Imagen de fondo directamente sobre el Column
            .paint(
                painter = painterResource(id = R.drawable.fondo),
                contentScale = ContentScale.Crop
            )
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(90.dp))

        // Hora
        Text(
            text = horaActual,
            color = Color.White,
            fontSize = 90.sp,
            fontWeight = FontWeight.Light
        )

        // Fecha
        Text(
            text = fechaActual,
            color = Color.White,
            fontSize = 20.sp
        )

        // Operador
        Text(
            text = "TELCEL | No service",
            color = Color.White,
            fontSize = 18.sp
        )

        // Empuja el boton hacia el centro
        Spacer(modifier = Modifier.weight(1f))

        // Boton con icono de huella, navega al inicio (HomeScreen)
        IconButton(
            onClick = { navController.navigate("desbloqueo") },
            modifier = Modifier.size(80.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Fingerprint,
                contentDescription = "Huella",
                tint = Color.White,
                modifier = Modifier.size(60.dp)
            )
        }

        // Empuja la fila de abajo hasta el fondo
        Spacer(modifier = Modifier.weight(1f))

        // Fila inferior con iconos y el texto para desbloquear
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Bloqueo",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )

            // Al tocar este texto, navega a la pantalla de inicio (HomeScreen)
            Text(
                text = "Swipe up to unlock",
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.clickable {
                    navController.navigate("home")
                }
            )

            Icon(
                imageVector = Icons.Filled.PhotoCamera,
                contentDescription = "Camara",
                tint = Color.White,
                modifier = Modifier
                    .size(28.dp)
                    .clickable {
                        // Abre la app de camara NATIVA de Android
                        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                        context.startActivity(intent)
                    }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ===== Pantalla de inicio simple (lista de ejemplo con LazyColumn) =====
@Composable
fun PantallaInicio() {
    val apps = listOf("Telefono", "Mensajes", "Camara", "Galeria", "Ajustes", "Reloj")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp)
    ) {
        item {
            Text(
                text = "Inicio",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        apps.forEach { app ->
            item {
                Text(
                    text = app,
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}