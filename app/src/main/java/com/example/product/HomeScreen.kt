package com.example.product

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Modelo de cada app. "accion" es lo que pasa al tocarla (por defecto no hace nada)
data class AppInfo(
    val nombre: String,
    val icono: ImageVector,
    val color: Color,
    val accion: () -> Unit = {}
)

// Abre una app nativa por su paquete. Si no esta instalada, usa el respaldo (si lo hay)
private fun abrirPaquete(context: Context, paquete: String, respaldo: Intent? = null) {
    val intent = context.packageManager.getLaunchIntentForPackage(paquete)
    if (intent != null) {
        context.startActivity(intent)
    } else if (respaldo != null) {
        context.startActivity(respaldo)
    }
}

// ===== Pantalla de inicio: 3 paginas con scroll horizontal =====
@Composable
fun HomeScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    val ancho = LocalConfiguration.current.screenWidthDp.dp

    // Calcula el ancho de una pagina en pixeles para arrancar centrado
    val anchoPx = with(LocalDensity.current) { ancho.toPx() }
    LaunchedEffect(Unit) {
        // Empieza en la pagina del centro (la principal)
        scrollState.scrollTo(anchoPx.toInt())
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(scrollState)
    ) {
        PaginaIzquierda(modifier = Modifier.width(ancho))                 // apps de la captura
        PaginaPrincipal(modifier = Modifier.width(ancho))                 // pantalla principal
        PaginaDerecha(navController, modifier = Modifier.width(ancho))    // Camara, YouTube, Calculadora
    }
}

// ===== Pagina izquierda (apps de pantalla2.jpeg) =====
@Composable
fun PaginaIzquierda(modifier: Modifier = Modifier) {
    val apps = listOf(
        AppInfo("App vault", Icons.Filled.Layers, Color(0xFF34C759)),
        AppInfo("Claude", Icons.Filled.AutoAwesome, Color(0xFFDA7756)),
        AppInfo("GBM", Icons.Filled.TrendingUp, Color(0xFF1C1C1C)),
        AppInfo("Up Si Vale", Icons.Filled.CardGiftcard, Color(0xFFFF7A00)),
        AppInfo("Cinepolis Go", Icons.Filled.Movie, Color(0xFF0A4DA2))
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .paint(
                painter = painterResource(id = R.drawable.fondo),
                contentScale = ContentScale.Crop
            )
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        CuadriculaApps(apps = apps, modifier = Modifier.weight(1f))

        BarraInferior()
    }
}

// ===== Pagina principal =====
@Composable
fun PaginaPrincipal(modifier: Modifier = Modifier) {
    // Contexto para abrir apps nativas
    val context = LocalContext.current

    // Estados para la hora y fecha en vivo
    var horaActual by remember { mutableStateOf("") }
    var fechaActual by remember { mutableStateOf("") }

    // Se actualiza cada segundo con la hora del dispositivo/PC
    LaunchedEffect(Unit) {
        while (true) {
            val ahora = Date()
            horaActual = SimpleDateFormat("H:mm", Locale.getDefault()).format(ahora)
            fechaActual = SimpleDateFormat("EEE, MMMM dd", Locale.getDefault()).format(ahora)
            delay(1000)
        }
    }

    val apps = listOf(
        AppInfo("Proton VPN", Icons.Filled.VpnKey, Color(0xFF6D4AFF)),
        AppInfo("Translate", Icons.Filled.Translate, Color(0xFF4285F4)),
        AppInfo("WhatsApp", Icons.Filled.Chat, Color(0xFF25D366)),
        AppInfo("DeepSeek", Icons.Filled.Search, Color(0xFF4D6BFE)),
        AppInfo("Canon PRINT", Icons.Filled.Print, Color(0xFF9E9E9E)),
        // Play Store: abre la app nativa
        AppInfo("Play Store", Icons.Filled.Shop, Color(0xFF00C4B4), accion = {
            abrirPaquete(
                context, "com.android.vending",
                Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store"))
            )
        }),
        AppInfo("Da Fit", Icons.Filled.FitnessCenter, Color(0xFF1DE9B6)),
        AppInfo("X", Icons.Filled.Close, Color(0xFF000000)),
        AppInfo("Nu", Icons.Filled.AccountBalance, Color(0xFF820AD1)),
        AppInfo("Amazon Shopping", Icons.Filled.ShoppingCart, Color(0xFFFF9900)),
        AppInfo("Easy-PhotoPrint Editor", Icons.Filled.Photo, Color(0xFFE53935)),
        AppInfo("ChatGPT", Icons.Filled.SmartToy, Color(0xFF10A37F)),
        AppInfo("Banco Azteca", Icons.Filled.AccountBalance, Color(0xFF00843D)),
        // Gmail: abre la app de Gmail (respaldo: app de correo por defecto)
        AppInfo("Gmail", Icons.Filled.Email, Color(0xFFD93025), accion = {
            abrirPaquete(
                context, "com.google.android.gm",
                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
            )
        }),
        // Fotos: abre Google Fotos
        AppInfo("Fotos", Icons.Filled.PhotoLibrary, Color(0xFF4285F4), accion = {
            abrirPaquete(context, "com.google.android.apps.photos")
        }),
        // Chrome: abre Chrome (respaldo: cualquier navegador)
        AppInfo("Chrome", Icons.Filled.Public, Color(0xFF1A73E8), accion = {
            abrirPaquete(
                context, "com.android.chrome",
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            )
        }),
        // Reloj: abre la app de reloj/alarmas nativa
        AppInfo("Reloj", Icons.Filled.Schedule, Color(0xFF202124), accion = {
            context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS))
        }),
        // Ajustes: abre la configuracion de Android
        AppInfo("Ajustes", Icons.Filled.Settings, Color(0xFF5F6368), accion = {
            context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
        })
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .paint(
                painter = painterResource(id = R.drawable.fondo),
                contentScale = ContentScale.Crop
            )
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Encabezado: hora/fecha a la izquierda, clima a la derecha
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = horaActual,
                    color = Color.White,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = fechaActual,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Cloud,
                    contentDescription = "Clima",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "No data",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        CuadriculaApps(apps = apps, modifier = Modifier.weight(1f))

        BarraInferior()
    }
}

// ===== Pagina derecha (Camara, YouTube y Calculadora) =====
@Composable
fun PaginaDerecha(navController: NavController, modifier: Modifier = Modifier) {
    // Contexto para abrir las apps nativas
    val context = LocalContext.current

    val apps = listOf(
        // Camara: abre la app de camara NATIVA
        AppInfo("Camara", Icons.Filled.PhotoCamera, Color(0xFF607D8B), accion = {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            context.startActivity(intent)
        }),
        // YouTube: abre la app nativa de YouTube (o el navegador si no esta instalada)
        AppInfo("YouTube", Icons.Filled.SmartDisplay, Color(0xFFFF0000), accion = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
            context.startActivity(intent)
        }),
        // Calculadora: abre tu pantalla Calcu() (esta en CalculadoraScreen.kt)
        AppInfo("Calculadora", Icons.Filled.Calculate, Color(0xFF1F5D6B), accion = {
            navController.navigate("calculadora")
        }),
        // Suburban: abre tu app en desarrollo por su applicationId
        AppInfo("Suburban", Icons.Filled.Home, Color(0xFF2E7D32), accion = {
            abrirPaquete(context, "com.example.suburban")  // ⬅️ el applicationId de tu otra app
        })
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .paint(
                painter = painterResource(id = R.drawable.fondo),
                contentScale = ContentScale.Crop
            )
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        CuadriculaApps(apps = apps, modifier = Modifier.weight(1f))

        BarraInferior()
    }
}

// ===== Cuadricula reutilizable: LazyColumn con filas (Row) de 4 apps =====
@Composable
fun CuadriculaApps(apps: List<AppInfo>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        apps.chunked(4).forEach { fila ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    fila.forEach { app ->
                        AppItem(app = app, modifier = Modifier.weight(1f))
                    }
                    // Rellena los huecos de la ultima fila para alinear las columnas
                    repeat(4 - fila.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ===== Flecha + dock inferior (igual en todas las paginas) =====
@Composable
fun ColumnScope.BarraInferior() {
    // Contexto para abrir la app de telefono nativa
    val context = LocalContext.current

    // Flecha hacia arriba (centrada)
    Icon(
        imageVector = Icons.Filled.KeyboardArrowUp,
        contentDescription = "Mas apps",
        tint = Color.White,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .size(28.dp)
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Dock con 2 apps
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Mensajes abre la app de SMS NATIVA
        AppItem(app = AppInfo("Mensajes", Icons.Filled.Message, Color(0xFF4285F4), accion = {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")))
        }))
        // Telefono abre la app de llamadas NATIVA
        AppItem(
            app = AppInfo("Telefono", Icons.Filled.Phone, Color(0xFF1A73E8), accion = {
                val intent = Intent(Intent.ACTION_DIAL)
                context.startActivity(intent)
            })
        )
    }

    Spacer(modifier = Modifier.height(24.dp))
}

// ===== Un icono de app + su nombre (sin Surface) =====
@Composable
fun AppItem(app: AppInfo, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clickable { app.accion() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // El icono sobre un cuadro de color redondeado (hecho con background)
        Icon(
            imageVector = app.icono,
            contentDescription = app.nombre,
            tint = Color.White,
            modifier = Modifier
                .size(58.dp)
                .background(color = app.color, shape = RoundedCornerShape(16.dp))
                .padding(12.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // El nombre debajo del icono
        Text(
            text = app.nombre,
            color = Color.White,
            fontSize = 12.sp,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}