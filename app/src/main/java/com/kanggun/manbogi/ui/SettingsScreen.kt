package com.kanggun.manbogi.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kanggun.manbogi.Fmt
import com.kanggun.manbogi.TextSize
import com.kanggun.manbogi.ThemeMode
import com.kanggun.manbogi.UserSettings

private val GoalPresets = listOf(3000, 5000, 7000, 10000)

@Composable
fun SettingsScreen(
    settings: UserSettings,
    versionName: String,
    onChange: ((UserSettings) -> UserSettings) -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAppSettings: () -> Unit,
    showAdPrivacy: Boolean = false,
    onOpenAdPrivacy: () -> Unit = {},
) {
    val c = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("설정", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp))

        AppCard {
            CardTitle("하루 목표")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("−", "목표 500걸음 줄이기", { onChange { it.copy(goal = it.goal - 500) } }, size = 56.dp)
                Text(
                    "${Fmt.num(settings.goal)}걸음",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.primary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                RoundButton("+", "목표 500걸음 늘리기", { onChange { it.copy(goal = it.goal + 500) } }, size = 56.dp)
            }
            Segmented(
                options = listOf("3천", "5천", "7천", "1만"),
                selectedIndex = GoalPresets.indexOf(settings.goal),
                onSelect = { i -> onChange { it.copy(goal = GoalPresets[i]) } },
            )
            Text(
                "처음에는 3천~5천 걸음부터 시작해 보세요",
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
            )
        }

        AppCard {
            CardTitle("글자 크기")
            Segmented(
                options = TextSize.entries.map { it.label },
                selectedIndex = settings.textSize.ordinal,
                onSelect = { i -> onChange { it.copy(textSize = TextSize.entries[i]) } },
            )
        }

        AppCard {
            CardTitle("화면 색")
            Segmented(
                options = listOf("자동", "밝게", "어둡게"),
                selectedIndex = settings.themeMode.ordinal,
                onSelect = { i -> onChange { it.copy(themeMode = ThemeMode.entries[i]) } },
            )
            Text(
                "자동은 휴대폰 설정을 따라가요",
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
            )
        }

        AppCard(spacing = 16.dp) {
            Column {
                CardTitle("내 정보")
                Text(
                    "거리와 칼로리 계산에만 쓰여요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant,
                )
            }
            StepperRow(
                "키", "${settings.heightCm}cm",
                onMinus = { onChange { it.copy(heightCm = it.heightCm - 1) } },
                onPlus = { onChange { it.copy(heightCm = it.heightCm + 1) } },
                minusLabel = "키 1센티미터 줄이기", plusLabel = "키 1센티미터 늘리기",
            )
            StepperRow(
                "몸무게", "${settings.weightKg}kg",
                onMinus = { onChange { it.copy(weightKg = it.weightKg - 1) } },
                onPlus = { onChange { it.copy(weightKg = it.weightKg + 1) } },
                minusLabel = "몸무게 1킬로그램 줄이기", plusLabel = "몸무게 1킬로그램 늘리기",
            )
        }

        AppCard(contentPadding = PaddingValues(vertical = 6.dp), spacing = 0.dp) {
            ListRow("알림·권한 설정", onClick = onOpenAppSettings)
            RowDivider()
            ListRow("개인정보처리방침", onClick = onOpenPrivacy)
            if (showAdPrivacy) {
                RowDivider()
                ListRow("광고 개인정보 설정", onClick = onOpenAdPrivacy)
            }
            RowDivider()
            ListRow("버전", value = versionName)
        }

        Text(
            "걸음 기록은 이 휴대폰에만 저장되고, 어디로도 보내지 않아요",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )
    }
}
