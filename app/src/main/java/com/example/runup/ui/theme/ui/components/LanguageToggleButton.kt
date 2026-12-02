package com.example.runup.ui.theme.ui.components

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import com.example.runup.R

@Composable
fun LanguageToggleButton(modifier: Modifier = Modifier) {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    val fallbackLanguage = LocalConfiguration.current.locales[0].language
    val activeLanguage = if (appLocales.isEmpty()) {
        fallbackLanguage
    } else {
        appLocales[0]?.language ?: fallbackLanguage
    }
    val isEnglish = activeLanguage == "en"
    val activeCode = if (isEnglish) "EN" else "ES"
    val nextLanguage = if (isEnglish) "es" else "en"
    val description = stringResource(R.string.language_toggle_content_description, activeCode)

    Surface(
        onClick = {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(nextLanguage)
            )
        },
        modifier = modifier.semantics { contentDescription = description },
        shape = RoundedCornerShape(50),
        color = Color(0xFF1E293B),
        contentColor = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .clearAndSetSemantics {}
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = activeCode,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
