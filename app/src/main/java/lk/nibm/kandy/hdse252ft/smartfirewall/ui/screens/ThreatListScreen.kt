package lk.nibm.kandy.hdse252ft.smartfirewall.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import lk.nibm.kandy.hdse252ft.smartfirewall.data.api.ApiClient
import lk.nibm.kandy.hdse252ft.smartfirewall.data.api.ThreatResponse

@Composable
fun ThreatListScreen(onBack: () -> Unit) {
    var threats   by remember { mutableStateOf<List<ThreatResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var apiError  by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            threats   = ApiClient.api.getThreats()
            isLoading = false
            apiError  = false
        } catch (e: Exception) {
            isLoading = false
            apiError  = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A1628))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("← Back", color = Color(0xFF00C2FF))
            }
            Text(
                text = "Threat Log",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Blockchain-verified threat events",
            color = Color(0xFF8899AA),
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
        )

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF00C2FF))
                }
            }
            apiError -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A0808), RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            "⚠ Cannot reach firewall API",
                            color = Color(0xFFE63946),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Make sure python src/api.py is running on your PC",
                            color = Color(0xFF8899AA),
                            fontSize = 12.sp
                        )
                    }
                }
            }
            threats.isEmpty() -> {
                Text(
                    "No threats detected yet.",
                    color = Color(0xFF8899AA),
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                Text(
                    "${threats.size} threats found",
                    color = Color(0xFF8899AA),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(threats) { threat ->
                        LiveThreatCard(threat)
                    }
                }
            }
        }
    }
}

@Composable
fun LiveThreatCard(threat: ThreatResponse) {
    val severityColor = when (threat.severity) {
        "High"   -> Color(0xFFE63946)
        "Medium" -> Color(0xFFF4A261)
        else     -> Color(0xFF2DC653)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF132040)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = threat.attack_type,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Box(
                    modifier = Modifier
                        .background(severityColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = threat.severity,
                        color = severityColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Source IP: ${threat.source_ip}", color = Color(0xFF8899AA), fontSize = 12.sp)
            Text("Node: ${threat.node_id}",        color = Color(0xFF8899AA), fontSize = 12.sp)
            Text(threat.timestamp,                 color = Color(0xFF8899AA), fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (threat.on_chain) "✓ Logged on Blockchain" else "⏳ Pending blockchain log",
                color = if (threat.on_chain) Color(0xFF2DC653) else Color(0xFFF4A261),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}