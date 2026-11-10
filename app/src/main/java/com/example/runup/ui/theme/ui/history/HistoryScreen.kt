package com.example.runup.ui.theme.ui.history


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HistoryScreen() {
    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Text("Historial", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))) { Text("Semana") }
                TextButton(onClick = {}) { Text("Mes", color = Color.Gray) }
                TextButton(onClick = {}) { Text("Año", color = Color.Gray) }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text("Resumen semanal", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Distancia", color = Color(0xFF10B981), fontSize = 12.sp)
                        Text("32.45", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("km", color = Color.Gray)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Tiempo", color = Color.Gray, fontSize = 12.sp)
                        Text("04:21:15", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("h:m:s", color = Color.Gray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text("Actividades recientes", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Hoy", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("5.24 km • 00:48:21 • 412 kcal", color = Color.Gray, fontSize = 12.sp)
                    }
                    Text(">", color = Color.Gray)
                }
            }
        }
    }
}