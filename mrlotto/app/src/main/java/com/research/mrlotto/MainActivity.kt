package com.example.mrlotto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.math.BigDecimal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CryptoScreenTheme {
                CryptoMinerApp()
            }
        }
    }
}

@Composable
fun CryptoScreenTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}

@Composable
fun CryptoMinerApp(viewModel: MainViewModel = viewModel()) {
    val coins by viewModel.coins.collectAsState()
    val miningState by viewModel.miningState.collectAsState()
    val balance by viewModel.balance.collectAsState()
    val temperature by viewModel.temperature.collectAsState()

    val scaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(title = { Text("MrLotto Miner") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Статистика майнинга
            MiningStatsCard(
                balance = balance,
                hashRate = miningState.hashRate,
                temperature = temperature,
                isMining = miningState.isActive
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Список монет
            Text("Доступные монеты (${coins.size})", style = MaterialTheme.typography.titleMedium)
            LazyColumn {
                items(coins) { coin ->
                    CryptoCoinCard(
                        coin = coin,
                        isMining = miningState.activeCoin == coin.id,
                        onStartMining = {
                            scope.launch { viewModel.startMining(coin) }
                        },
                        onStopMining = { viewModel.stopMining() }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Кнопка параллельного майнинга
            Button(
                onClick = { scope.launch { viewModel.startParallelMining() } },
                modifier = Modifier.fillMaxWidth(),
                enabled = !miningState.isActive
            ) {
                Text("Параллельный майнинг Kaspa + ETC")
            }
        }
    }
}

@Composable
fun MiningStatsCard(
    balance: BigDecimal,
    hashRate: Double,
    temperature: Int,
    isMining: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Баланс", style = MaterialTheme.typography.labelMedium)
                    Text("$${balance.setScale(2)}", style = MaterialTheme.typography.headlineMedium)
                }
                Chip(
                    label = { Text(if (isMining) "МАЙНИТ" else "ОЖИДАНИЕ") },
                    colors = ChipDefaults.chipColors(
                        containerColor = if (isMining)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary
                    )
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                StatItem("Хешрейт", "${hashRate.toInt()} H/s")
                StatItem("Температура", "$temperature°C", temperature > 60)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, isWarning: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CryptoCoinCard(
    coin: CryptoCoin,
    isMining: Boolean,
    onStartMining: () -> Unit,
    onStopMining: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isMining)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        onClick = { if (!isMining) onStartMining() else onStopMining() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(coin.name, style = MaterialTheme.typography.titleMedium)
                Text(coin.symbol, style = MaterialTheme.typography.bodySmall)
                if (coin.isMineable) {
                    Text("Майнится • ${coin.algorithm}", style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$${coin.currentPrice.setScale(2)}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${coin.priceChange24h.setScale(2)}%",
                    color = if (coin.priceChange24h >= BigDecimal.ZERO)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

data class MiningState(
    val isActive: Boolean = false,
    val activeCoin: String? = null,
    val hashRate: Double = 0.0
)

data class CryptoCoin(
    val id: String,
    val name: String,
    val symbol: String,
    val currentPrice: BigDecimal,
    val priceChange24h: BigDecimal,
    val isMineable: Boolean,
    val algorithm: String = ""
)

// Заглушка для MainViewModel (нужно реализовать)
class MainViewModel : androidx.lifecycle.ViewModel() {
    val coins = mutableStateOf(emptyList<CryptoCoin>())
    val miningState = mutableStateOf(MiningState())
    val balance = mutableStateOf(BigDecimal.ZERO)
    val temperature = mutableStateOf(0)

    fun startMining(coin: CryptoCoin) {}
    fun stopMining() {}
    suspend fun startParallelMining() {}
}