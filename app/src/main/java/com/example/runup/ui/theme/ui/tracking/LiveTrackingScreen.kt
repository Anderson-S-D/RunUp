package com.example.runup.ui.theme.ui.tracking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LiveTrackingScreen(onStop: () -> Unit) {
    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Fondo de Mapa Simulado
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFFE5E7EB))) {
                Text("Mapa de Google renderizado aquí", Modifier.align(Alignment.Center), color = Color.DarkGray)
            }

            // Top Bar Overlay
            Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF0D1321).copy(alpha = 0.9f)).padding(16.dp)) {
                Text("Actividad en curso", color = Color(0xFF10B981), fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("00:28:16", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    Text("GPS \uD83D\uDFE2", color = Color.White)
                }
            }

            // Bottom Panel Overlay
            Card(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("Distancia", color = Color.Gray); Text("3.72", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E)); Text("km", color = Color.Gray) }
                        Column { Text("Ritmo", color = Color.Gray); Text("6:32", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981)); Text("min/km", color = Color.Gray) }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("Calorías", color = Color.Gray); Text("298", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B)); Text("kcal", color = Color.Gray) }
                        Column { Text("MET", color = Color.Gray); Text("8.6", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF43F5E)); Text("METs", color = Color.Gray) }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onStop,
                        modifier = Modifier.size(64.dp).align(Alignment.CenterHorizontally),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E))
                    ) {
                        Text("||", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}