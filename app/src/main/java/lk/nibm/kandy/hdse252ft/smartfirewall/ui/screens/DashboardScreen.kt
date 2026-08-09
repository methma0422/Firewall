package lk.nibm.kandy.hdse252ft.smartfirewall.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import lk.nibm.kandy.hdse252ft.smartfirewall.data.api.ApiClient
import lk.nibm.kandy.hdse252ft.smartfirewall.data.api.NodeResponse
import lk.nibm.kandy.hdse252ft.smartfirewall.data.api.StatsResponse

@Composable
fun DashboardScreen(
    onViewThreats: () -> Unit,
    onViewAR: () -> Unit,
    onLogout: () -> Unit
) {
    var stats     by remember { mutableStateOf<StatsResponse?>(null) }
    var nodes     by remember { mutableStateOf<List<NodeResponse>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var isLoading  by remember { mutableStateOf(true) }
    var apiError   by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Fetch live data every 5 seconds
    LaunchedEffect(Unit) {
        while (true) {
            try {
                stats    = ApiClient.api.getStats()
                nodes    = ApiClient.api.getNodes()
                isLoading = false
                apiError  = false
            } catch (e: Exception) {
                isLoading = false
                apiError  = true
            }
            delay(5000)
        }
    }

    val highCount   = stats?.High   ?: 0
    val mediumCount = stats?.Medium ?: 0
    val lowCount    = stats?.Low    ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1628))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Smart Home Firewall",
                    color = Color(0xFF00C2FF),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Decentralized Network Monitor",
                    color = Color(0xFF8899AA),
                    fontSize = 14.sp
                )
            }
            TextButton(
                onClick = onLogout,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFE63946)
                )
            ) {
                Text("Logout", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF132040)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                when {
                                    apiError   -> Color(0xFFE63946)
                                    isScanning -> Color(0xFF2DC653)
                                    else       -> Color(0xFFF4A261)
                                },
                                RoundedCornerShape(6.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            apiError   -> "API Disconnected"
                            isScanning -> "Scanning Network..."
                            else       -> "System Active"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Federated Learning: Active  •  Blockchain: Connected",
                    color = Color(0xFF8899AA),
                    fontSize = 12.sp
                )
                Text(
                    text = "Nodes online: ${nodes.size}  •  FL Rounds: 3",
                    color = Color(0xFF8899AA),
                    fontSize = 12.sp
                )
                if (apiError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⚠ Cannot reach firewall API — showing cached data",
                        color = Color(0xFFF4A261),
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Threat Stats
        Text(
            text = "Threat Summary",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Text("Loading live data...", color = Color(0xFF8899AA), fontSize = 12.sp)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard("High",   highCount.toString(),   Color(0xFFE63946), Modifier.weight(1f))
                StatCard("Medium", mediumCount.toString(), Color(0xFFF4A261), Modifier.weight(1f))
                StatCard("Low",    lowCount.toString(),    Color(0xFF2DC653), Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Node Status
        Text(
            text = "Network Nodes",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Text("Loading nodes...", color = Color(0xFF8899AA), fontSize = 12.sp)
        } else if (nodes.isEmpty()) {
            Text("No nodes found", color = Color(0xFF8899AA), fontSize = 12.sp)
        } else {
            nodes.forEach { node ->
                NodeCard(node.id, node.ip, node.status)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Buttons
        Button(
            onClick = {
                isScanning = true
                scope.launch {
                    try {
                        stats = ApiClient.api.getStats()
                        nodes = ApiClient.api.getNodes()
                    } catch (e: Exception) {
                        apiError = true
                    }
                    delay(2000)
                    isScanning = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E5FA8)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Scan Network", color = Color.White)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onViewThreats,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF132040)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("View Threat Log", color = Color(0xFF00C2FF))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onViewAR,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C2FF)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("View AR Network", color = Color(0xFF0A1628), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF132040)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = color, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = Color(0xFF8899AA), fontSize = 12.sp)
        }
    }
}

@Composable
fun NodeCard(name: String, ip: String, status: String) {
    val statusColor = when (status) {
        "High"   -> Color(0xFFE63946)
        "Medium" -> Color(0xFFF4A261)
        else     -> Color(0xFF2DC653)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF132040)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF1E5FA8), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.first().toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = ip,   color = Color(0xFF8899AA), fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .background(statusColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = status,
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}