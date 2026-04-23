package com.example.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.random.Random


val NeonBackground = Color(0xFF101015)
val NeonCyan = Color(0xFF00FFFF)
val NeonMagenta = Color(0xFFFF00FF)
val NeonGreen = Color(0xFF39FF14)
val NeonRed = Color(0xFFFF3131)
val DarkSlate = Color(0xFF2C3E50)
val DarkCyan = Color(0xFF008080)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Minesweeper(modifier: Modifier, navController: NavController) {
    val rows = 11
    val columns = 7
    val totalMines = 10
    // Total de celdas seguras que deben revelarse para ganar
    val winningThreshold = (rows * columns) - totalMines

    var gameState by remember { mutableStateOf(GameState.PLAYING) }
    var cells by remember { mutableStateOf(initializeBoard(rows, columns, totalMines)) }
    var revealedCount by remember { mutableStateOf(0) }

    fun resetGame() {
        cells = initializeBoard(rows, columns, totalMines)
        gameState = GameState.PLAYING
        revealedCount = 0
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // Fondo principal neón
        containerColor = NeonBackground,
        topBar = {
            TopAppBar(
                title = { Text("BUSCAMINAS NEÓN", color = NeonCyan, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NeonBackground.copy(alpha = 0.8f) // Semitransparente
                ),
                actions = {
                    Button(
                        onClick = { resetGame() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta, contentColor = Color.Black),
                        shape = RectangleShape
                    ) {
                        Text("REINICIAR")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    // Añadimos borde neón
                    .border(2.dp, when (gameState) {
                        GameState.WON -> NeonGreen
                        GameState.LOST -> NeonRed
                        GameState.PLAYING -> NeonCyan
                    }, RectangleShape),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent,
                    contentColor = when (gameState) {
                        GameState.WON -> NeonGreen
                        GameState.LOST -> NeonRed
                        GameState.PLAYING -> NeonCyan
                    }
                ),
                shape = RectangleShape
            ) {
                Text(
                    text = when (gameState) {
                        GameState.WON -> "¡SISTEMA DESPEJADO! GANASTE"
                        GameState.LOST -> "ERROR CRÍTICO: DETONACIÓN DETECTADA"
                        GameState.PLAYING -> "LOCALIZA LAS 10 MINAS"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // grid del juego
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp), // Espaciado mínimo para un grid 'cortado'
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                items(cells) { cell ->
                    CellButton(
                        cell = cell,
                        onClick = {
                            if (gameState == GameState.PLAYING && !cell.isRevealed) {
                                val updatedCells = cells.toMutableList()
                                val index = updatedCells.indexOf(cell)

                                if (cell.isMine) {

                                    updatedCells.forEachIndexed { i, c ->
                                        if (c.isMine) {
                                            updatedCells[i] = c.copy(
                                                isRevealed = true,
                                                buttonColor = NeonRed
                                            )
                                        }
                                    }
                                    cells = updatedCells
                                    gameState = GameState.LOST
                                    revealedCount = 0

                                } else {
                                    updatedCells[index] = cell.copy(
                                        isRevealed = true,
                                        buttonColor = NeonBackground
                                    )
                                    cells = updatedCells

                                    val newRevealedCount = revealedCount + 1
                                    revealedCount = newRevealedCount

                                    if (newRevealedCount >= winningThreshold) {
                                        gameState = GameState.WON
                                    }
                                }
                            }
                        },
                        enabled = gameState == GameState.PLAYING && !cell.isRevealed
                    )
                }
            }
        }
    }
}

@Composable
fun CellButton(
    cell: Cell,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Button(
        onClick = onClick,
        shape = RectangleShape,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            // Bordes oscuros para el grid general
            .border(1.dp, DarkCyan.copy(alpha = 0.2f), RectangleShape),
        colors = ButtonDefaults.buttonColors(

            containerColor = if (cell.isRevealed) cell.buttonColor else DarkSlate,
            disabledContainerColor = if (cell.isRevealed) cell.buttonColor else DarkSlate.copy(alpha = 0.5f),
        ),
        enabled = enabled
    ) {

        Text(
            text = if (cell.isRevealed) {
                if (cell.isMine) "☢"
                else if (cell.minesAround > 0) cell.minesAround.toString()
                else ""
            } else "?",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (cell.isRevealed) {
                if (cell.isMine) Color.Black
                else getNeonTextColor(cell.minesAround)
            } else NeonCyan
        )
    }
}


val NeonNumberBlue = Color(0xFF00BFFF) // Bright Blue
val NeonNumberYellow = Color(0xFFFFFF00) // Neon Yellow

fun getNeonTextColor(minesAround: Int): Color {
    return when (minesAround) {
        1 -> NeonNumberBlue
        2 -> NeonGreen
        3 -> NeonMagenta
        4 -> NeonNumberYellow
        5 -> NeonRed
        else -> NeonCyan // Fallback para 6+
    }
}

fun initializeBoard(rows: Int, columns: Int, totalMines: Int): List<Cell> {
    val totalCells = rows * columns
    val cells = MutableList(totalCells) { index ->
        Cell(
            isMine = false,
            isRevealed = false,
            minesAround = 0,
            buttonColor = Color.Black,
            row = index / columns,
            col = index % columns
        )
    }

    var minesPlaced = 0
    while (minesPlaced < totalMines) {
        val randomIndex = Random.nextInt(totalCells)
        if (!cells[randomIndex].isMine) {
            cells[randomIndex] = cells[randomIndex].copy(isMine = true)
            minesPlaced++
        }
    }

    for (i in 0 until rows) {
        for (j in 0 until columns) {
            val index = i * columns + j
            if (!cells[index].isMine) {
                var mineCount = 0
                // revisar las 8 casillas alrededor
                for (di in -1..1) {
                    for (dj in -1..1) {
                        if (di == 0 && dj == 0) continue
                        val newRow = i + di
                        val newCol = j + dj
                        if (newRow in 0 until rows && newCol in 0 until columns) {
                            val neighborIndex = newRow * columns + newCol
                            if (cells[neighborIndex].isMine) {
                                mineCount++
                            }
                        }
                    }
                }
                cells[index] = cells[index].copy(minesAround = mineCount)
            }
        }
    }

    return cells
}

data class Cell(
    val isMine: Boolean,
    val isRevealed: Boolean,
    val minesAround: Int,
    val buttonColor: Color,
    val row: Int,
    val col: Int
)

enum class GameState {
    PLAYING,
    WON,
    LOST
}