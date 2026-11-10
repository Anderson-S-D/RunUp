package com.example.runup.ui.theme.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(onStartActivity: () -> Unit) {
    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Text("¡Hola, Anderson!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Listo para superar tus límites hoy \uD83D\uDCAA", color = Color.LightGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF43F5E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(140.dp)
            ) {
                Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Racha actual \uD83D\uDD25", color = Color.White)
                        Text("12", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                        Text("días", color = Color.White)
                        Text("¡Sigue así, imparable!", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F766E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recomendación de hoy", color = Color.LightGray, fontSize = 12.sp)
                    Text("Recuperación Activa", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Tu cuerpo necesita moverse suave. 45-60 min de actividad ligera.", color = Color.White, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Resumen rápido", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item { MetricCard("Distancia", "5.24", "km") }
                item { MetricCard("Tiempo", "00:48:21", "h:m:s") }
                item { MetricCard("Calorías", "412", "kcal") }
                item { MetricCard("Carga (MET)", "320", "uMET") }
            }

            Button(
                onClick = onStartActivity,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Iniciar actividad", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, unit: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray, fontSize = 12.sp)
            Text(value, color = Color.Black, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = Color.Gray, fontSize = 12.sp)
        }
    }
}