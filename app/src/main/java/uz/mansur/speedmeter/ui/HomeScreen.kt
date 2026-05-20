package uz.mansur.speedmeter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.mansur.speedmeter.data.MonthlyUsage
import uz.mansur.speedmeter.data.UsageEntity
import uz.mansur.speedmeter.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: StatsViewModel,
    onOpenNotificationSettings: () -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    val today by viewModel.today.collectAsState()
    val recentDays by viewModel.recentDays.collectAsState()
    val monthly by viewModel.monthly.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Internet Tezligi") },
                actions = {
                    IconButton(onClick = onOpenNotificationSettings) {
                        Icon(
                            Icons.Filled.NotificationsActive,
                            contentDescription = "Bildirishnoma sozlamalari"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Body(
            padding = padding,
            todayRx = today?.rxBytes ?: 0L,
            todayTx = today?.txBytes ?: 0L,
            tab = tab,
            onTabChange = { tab = it },
            recentDays = recentDays,
            monthly = monthly
        )
    }
}

@Composable
private fun Body(
    padding: PaddingValues,
    todayRx: Long,
    todayTx: Long,
    tab: Int,
    onTabChange: (Int) -> Unit,
    recentDays: List<UsageEntity>,
    monthly: List<MonthlyUsage>
) {
    Column(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
    ) {
        TodayCard(todayRx, todayTx)

        TabRow(selectedTabIndex = tab) {
            Tab(
                selected = tab == 0,
                onClick = { onTabChange(0) },
                text = { Text("Kunlik") }
            )
            Tab(
                selected = tab == 1,
                onClick = { onTabChange(1) },
                text = { Text("Oylik") }
            )
        }

        when (tab) {
            0 -> DailyList(recentDays)
            else -> MonthlyList(monthly)
        }
    }
}

@Composable
private fun TodayCard(rx: Long, tx: Long) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Bugun",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatCol("Yuklab olindi ↓", Formatters.bytes(rx))
                StatCol("Yuborildi ↑", Formatters.bytes(tx))
                StatCol("Jami", Formatters.bytes(rx + tx))
            }
        }
    }
}

@Composable
private fun StatCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DailyList(items: List<UsageEntity>) {
    if (items.isEmpty()) {
        EmptyHint("Hozircha kunlik ma'lumot yo'q")
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        items(items, key = { it.date }) { e ->
            UsageRow(e.date, e.rxBytes, e.txBytes)
        }
    }
}

@Composable
private fun MonthlyList(items: List<MonthlyUsage>) {
    if (items.isEmpty()) {
        EmptyHint("Hozircha oylik ma'lumot yo'q")
        return
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        items(items, key = { it.month }) { e ->
            UsageRow(e.month, e.rx, e.tx)
        }
    }
}

@Composable
private fun UsageRow(label: String, rx: Long, tx: Long) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "↓ ${Formatters.bytes(rx)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "↑ ${Formatters.bytes(tx)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Jami: ${Formatters.bytes(rx + tx)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
