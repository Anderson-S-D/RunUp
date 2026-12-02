package com.example.runup.ui.theme.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.R
import com.example.runup.ui.theme.ui.viewmodels.ProfileViewModel

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val weightError = uiState.weightError
    val controlsEnabled = uiState.isLoaded && !uiState.isSaving

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) onLogout()
    }

    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.profile_title),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFF0F766E), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text(uiState.initial, color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(uiState.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            uiState.levelLabel?.let { level ->
                Text(stringResource(R.string.profile_level, level), color = Color(0xFF10B981), fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.profile_physical_settings), color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = uiState.weightText,
                        onValueChange = viewModel::onWeightChange,
                        isError = weightError != null,
                        enabled = controlsEnabled,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        label = { Text(stringResource(R.string.profile_weight_label), color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFF43F5E),
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        weightError?.let { stringResource(it) }
                            ?: stringResource(R.string.profile_weight_hint),
                        color = if (weightError != null) Color(0xFFF43F5E) else Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.profile_active_recovery_title), color = Color.White, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.profile_active_recovery_description), color = Color.Gray, fontSize = 12.sp)
                        }
                        Switch(
                            checked = uiState.activeRecoveryEnabled,
                            onCheckedChange = viewModel::onActiveRecoveryChange,
                            enabled = controlsEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF10B981)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = viewModel::save,
                        enabled = controlsEnabled,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text(stringResource(R.string.profile_save), color = Color.White)
                        }
                    }
                }
            }

            uiState.message?.let { message ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    stringResource(message),
                    color = if (uiState.isErrorMessage) Color(0xFFF43F5E) else Color(0xFF10B981),
                    fontSize = 14.sp
                )
            }

            if (!uiState.isLoaded && !uiState.isLoading) {
                TextButton(onClick = viewModel::load) {
                    Text(stringResource(R.string.profile_retry), color = Color(0xFF10B981))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = viewModel::logout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, Color(0xFFF43F5E)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(stringResource(R.string.profile_logout), fontSize = 18.sp, color = Color(0xFFF43F5E))
            }
        }
    }
}
