package com.chaozheng.glim.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.model.SkinCatalog
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.form_cat
import com.chaozheng.glim.shared.generated.resources.form_celestial
import com.chaozheng.glim.shared.generated.resources.form_kitten
import com.chaozheng.glim.shared.generated.resources.form_sage
import com.chaozheng.glim.shared.generated.resources.home_cat_placeholder
import com.chaozheng.glim.shared.generated.resources.home_start_focus
import com.chaozheng.glim.shared.generated.resources.home_today_minutes
import com.chaozheng.glim.shared.generated.resources.skin_maine_coon
import com.chaozheng.glim.util.startOfTodayMillis
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen(
    focusRepository: FocusRepository,
    catRepository: CatRepository,
) {
    val cat by catRepository.observeCat().collectAsState(initial = null)
    val todayMinutes by produceState(initialValue = 0L) {
        value = focusRepository.todaySeconds(startOfTodayMillis()) / 60
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // 猫咪占位（Phase 2 接入 artwork 与呼吸光晕）
        Text(
            text = "🐱",
            style = MaterialTheme.typography.displayLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${stringResource(formRes(cat?.formLevel ?: 1))} · ${stringResource(Res.string.skin_maine_coon)}",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(Res.string.home_cat_placeholder),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(Res.string.home_today_minutes, todayMinutes),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = { /* Phase 2：专注引擎接入 */ }) {
            Text(stringResource(Res.string.home_start_focus))
        }
    }
}

private fun formRes(form: Int): StringResource = when (form) {
    4 -> Res.string.form_celestial
    3 -> Res.string.form_sage
    2 -> Res.string.form_cat
    else -> Res.string.form_kitten
}
