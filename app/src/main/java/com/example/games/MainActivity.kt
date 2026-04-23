package com.example.games

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.games.ui.theme.GamesTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GamesTheme {
                val navController = rememberNavController()
                //val navBackStackEntry by navController.currentBackStackEntryAsState()
                //val canNavigateBack = navBackStackEntry?.destination?.route != Screen

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(navController = navController, startDestination = Screen.Home.route, modifier = Modifier.padding(innerPadding).fillMaxSize()) {

                        composable(Screen.Home.route){
                            Home(modifier = Modifier.padding(innerPadding), navController)
                        }

                        composable(Screen.Minesweeper.route){
                            MinesweeperGame(modifier = Modifier.padding(innerPadding), navController)
                        }

                        composable(Screen.FindMole.route){
                            FindMoleGame(modifier = Modifier.padding(innerPadding), navController)
                        }

                    }
                }
            }
        }
    }
}



@Composable
fun MinesweeperGame(modifier: Modifier, navController: NavController) {
    Minesweeper(modifier, navController)
}

@Composable
fun FindMoleGame(modifier: Modifier, navController: NavController) {
    FindMole(modifier, navController)
}

@Composable
fun Home( modifier: Modifier = Modifier, navController: NavController) {
    Column(modifier = modifier, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = {navController.navigate(Screen.Minesweeper.route)}) {
            Text("Jugar Buscaminas")
        }

        Button(onClick = {navController.navigate(Screen.FindMole.route)}) {
            Text("Jugar encuentra el topo")
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GamesTheme {
        Home(modifier = Modifier, rememberNavController())
    }
}