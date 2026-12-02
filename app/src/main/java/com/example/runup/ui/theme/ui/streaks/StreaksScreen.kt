package com.example.runup.ui.theme.ui.streaks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.R
import com.example.runup.ui.theme.ui.viewmodels.StreaksViewModel

@Composable
fun StreaksScreen(viewModel: StreaksViewModel = viewModel(factory = StreaksViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Text(stringResource(R.string.streaks_title), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = MaterialTheme.colorScheme.primary)
            }
            uiState.errorMessage?.let { message ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(message), color = MaterialTheme.colorScheme.error, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = viewModel::refresh) {
                        Text(stringResource(R.string.profile_retry), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F766E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(uiState.headlineRes), color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        text = pluralStringResource(R.plurals.streak_days_count, uiState.streakDays, uiState.streakDays),
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(uiState.recoveryTitleRes), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(uiState.recoveryDescriptionRes), color = Color.LightGray)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text(stringResource(R.string.streaks_accumulated_load), color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { uiState.loadProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color(0xFFF59E0B),
                trackColor = Color(0xFF1E293B)
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.streaks_load_low), color = Color.Gray, fontSize = 12.sp)
                Text(stringResource(R.string.streaks_load_optimal), color = Color.Gray, fontSize = 12.sp)
                Text(stringResource(R.string.streaks_load_high), color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
