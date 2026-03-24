package com.example.cacaaotesouro

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cacaaotesouro.ui.theme.CacaAoTesouroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CacaAoTesouroTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TreasureHuntApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

object Routes {
    const val HOME = "home"
    const val PISTA_1 = "pista_1"
    const val PISTA_2 = "pista_2"
    const val PISTA_3 = "pista_3"
    const val TESOURO = "tesouro"
}

@Composable
fun TreasureHuntApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var startTime by rememberSaveable { mutableLongStateOf(0L) }
    var totalTime by rememberSaveable { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onStartClick = {
                    startTime = SystemClock.elapsedRealtime()
                    totalTime = 0L
                    navController.navigate(Routes.PISTA_1)
                }
            )
        }

        composable(Routes.PISTA_1) {
            PistaScreen(
                titulo = "Pista 1",
                pista = "Sou cheio de páginas, mas não sou árvore. Posso guardar histórias e conhecimento. Quem sou eu?",
                respostaCorreta = "livro",
                onNext = {
                    soundManager.playCorreto()
                    navController.navigate(Routes.PISTA_2)
                },
                onBack = {
                    navController.popBackStack()
                },
                onWrong = {
                    soundManager.playIncorreto()
                }
            )
        }

        composable(Routes.PISTA_2) {
            PistaScreen(
                titulo = "Pista 2",
                pista = "Tenho teclas, mas não abro portas. Tenho espaço, mas não sou estacionamento. Quem sou eu?",
                respostaCorreta = "teclado",
                onNext = {
                    soundManager.playCorreto()
                    navController.navigate(Routes.PISTA_3)
                },
                onBack = {
                    navController.popBackStack()
                },
                onWrong = {
                    soundManager.playIncorreto()
                }
            )
        }

        composable(Routes.PISTA_3) {
            PistaScreen(
                titulo = "Pista 3",
                pista = "Fico no céu à noite, brilho bastante e às vezes me confundem com planetas. O que sou?",
                respostaCorreta = "estrela",
                onNext = {
                    totalTime = SystemClock.elapsedRealtime() - startTime
                    soundManager.playGanhou()
                    navController.navigate(Routes.TESOURO)
                },
                onBack = {
                    navController.popBackStack()
                },
                onWrong = {
                    soundManager.playIncorreto()
                }
            )
        }

        composable(Routes.TESOURO) {
            TreasureScreen(
                totalTimeMillis = totalTime,
                onRestart = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
fun HomeScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Caça ao Tesouro",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Prepare-se para encontrar o tesouro passando pelas pistas.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onStartClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Iniciar caça ao tesouro")
        }
    }
}

@Composable
fun PistaScreen(
    titulo: String,
    pista: String,
    respostaCorreta: String,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onWrong: () -> Unit
) {
    var respostaUsuario by rememberSaveable { mutableStateOf("") }
    var mensagemErro by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = pista,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = respostaUsuario,
            onValueChange = {
                respostaUsuario = it
                mensagemErro = ""
            },
            label = { Text("Digite sua resposta") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words
            )
        )

        if (mensagemErro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensagemErro,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val respostaNormalizada = respostaUsuario.trim().lowercase()

                if (respostaNormalizada == respostaCorreta.lowercase()) {
                    onNext()
                } else {
                    mensagemErro = "Resposta incorreta. Tente novamente."
                    onWrong()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Próxima pista")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onBack) {
            Text("Voltar")
        }
    }
}

@Composable
fun TreasureScreen(
    totalTimeMillis: Long,
    onRestart: () -> Unit
) {
    BackHandler {
        onRestart()
    }

    val tempoFormatado = formatarTempo(totalTimeMillis)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Parabéns! Você encontrou o tesouro!",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tempo total: $tempoFormatado",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voltar à tela inicial")
        }
    }
}

fun formatarTempo(tempoMillis: Long): String {
    val totalSegundos = tempoMillis / 1000
    val minutos = totalSegundos / 60
    val segundos = totalSegundos % 60

    return String.format("%02d:%02d", minutos, segundos)
}