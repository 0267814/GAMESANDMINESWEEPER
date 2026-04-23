package com.example.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlin.random.Random

// --- Nueva Paleta de Colores Arcade Retro ---
val ArcadeBackground = Color(0xFF12121A)
val PanelBackground = Color(0xFF1E1E36)
val NeoCyan = Color(0xFF00E5FF)
val NeonPink = Color(0xFFFF007F)
val TimerGreen = Color(0xFF00E676)
val TimerRed = Color(0xFFFF3366)

@Composable
fun FindMole(modifier: Modifier, navController: NavController) {
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var isPlaying by remember { mutableStateOf(true) }
    var molePosition by remember { mutableStateOf(Pair(0f, 0f)) }

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    // area para el topo, se restan estos valores para no sacar al topo de la pantalla
    val maxX = screenWidth.value - 100
    val maxY = screenHeight.value - 300

    // timer del juego
    LaunchedEffect(isPlaying) {
        while (isPlaying && timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        if (timeLeft <= 0) {
            isPlaying = false
        }
    }

    // mover el topo automáticamente
    LaunchedEffect(isPlaying) {
        while (isPlaying && timeLeft > 0) {
            delay(1200)
            val newX = Random.nextInt(0, maxX.toInt()).toFloat()
            val newY = Random.nextInt(0, maxY.toInt()).toFloat()
            molePosition = Pair(newX, newY)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArcadeBackground)
            .padding(16.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, NeonCyan, RoundedCornerShape(12.dp)), // Borde neón a la tarjeta
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PanelBackground
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "Puntaje: $score",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Tiempo: $timeLeft",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (timeLeft <= 10) TimerRed else TimerGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // fin de juego
            if (!isPlaying) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .border(3.dp, NeonPink, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PanelBackground
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡TIEMPO AGOTADO!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonCyan
                        )
                        Text(
                            text = "Puntaje final: $score",
                            fontSize = 24.sp,
                            color = Color.White,
                            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
                        )
                        Button(
                            onClick = {
                                score = 0
                                timeLeft = 30
                                isPlaying = true

                                molePosition = Pair(
                                    Random.nextInt(0, maxX.toInt()).toFloat(),
                                    Random.nextInt(0, maxY.toInt()).toFloat()
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("VOLVER A JUGAR", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (isPlaying) {
            Button(
                onClick = {
                    score++
                    val newX = Random.nextInt(0, maxX.toInt()).toFloat()
                    val newY = Random.nextInt(0, maxY.toInt()).toFloat()
                    molePosition = Pair(newX, newY)
                },
                modifier = Modifier
                    .offset(x = molePosition.first.dp, y = molePosition.second.dp)
                    .size(85.dp)
                    .shadow(12.dp, CircleShape, spotColor = NeonPink)
                    .border(2.dp, NeonCyan, CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPink,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("👾", fontSize = 40.sp)
                }
            }
        }
    }
}