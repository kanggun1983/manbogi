package com.kanggun.manbogi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kanggun.manbogi.Ads
import com.kanggun.manbogi.R
import com.kanggun.manbogi.UserSettings
import java.time.LocalDate

enum class Tab(val label: String, val icon: Int) {
    HOME("오늘", R.drawable.ic_home),
    HISTORY("기록", R.drawable.ic_chart),
    SETTINGS("설정", R.drawable.ic_settings),
}

@Composable
fun ManbogiApp(
    today: LocalDate,
    history: Map<LocalDate, Int>,
    settings: UserSettings,
    status: StepStatus,
    permissionButtonText: String,
    versionName: String,
    onStart: () -> Unit,
    onRequestPermission: () -> Unit,
    onSpeak: () -> Unit,
    onChangeSettings: ((UserSettings) -> UserSettings) -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAppSettings: () -> Unit,
    showAdPrivacy: Boolean = false,
    onOpenAdPrivacy: () -> Unit = {},
) {
    if (!settings.onboarded) {
        Scaffold(containerColor = MaterialTheme.colorScheme.surface) { pad ->
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Onboarding(Modifier.widthIn(max = 600.dp), onStart)
            }
        }
        return
    }
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // 광고는 화면 맨 위 (아래 메뉴 버튼과 떨어져 있어 잘못 누르기 어려움)
        topBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Ads.Banner()
            }
        },
        bottomBar = { BottomNav(tab) { tab = it } },
    ) { pad ->
        // 폴드를 펼친 넓은 화면·태블릿에서는 내용 폭을 600dp로 제한해 가운데 정렬
        Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
          Box(Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
            when (tab) {
                Tab.HOME -> HomeScreen(
                    today = today,
                    steps = history[today] ?: 0,
                    settings = settings,
                    status = status,
                    permissionButtonText = permissionButtonText,
                    onRequestPermission = onRequestPermission,
                    onSpeak = onSpeak,
                )
                Tab.HISTORY -> HistoryScreen(today, history, settings.goal)
                Tab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    versionName = versionName,
                    onChange = onChangeSettings,
                    onOpenPrivacy = onOpenPrivacy,
                    onOpenAppSettings = onOpenAppSettings,
                    showAdPrivacy = showAdPrivacy,
                    onOpenAdPrivacy = onOpenAdPrivacy,
                )
            }
          }
        }
    }
}

@Composable
private fun BottomNav(selected: Tab, onSelect: (Tab) -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(c.surface)) {
        HorizontalDivider(thickness = 1.dp, color = c.outlineVariant)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().heightIn(min = 68.dp)) {
            Tab.entries.forEach { t ->
                val on = t == selected
                val color = if (on) c.onSurface else c.outline
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .selectable(selected = on, role = Role.Tab, onClick = { onSelect(t) })
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(painterResource(t.icon), contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
                    Text(
                        t.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Medium,
                        color = color,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun Onboarding(modifier: Modifier, onStart: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Spacer(Modifier.height(32.dp))
        Box(
            Modifier.size(88.dp).background(c.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_walk), contentDescription = null, tint = c.primary, modifier = Modifier.size(52.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text("걷기만 하세요\n걸음은 튼튼 만보기가 셀게요", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(12.dp))
        Text(
            "휴대폰을 주머니나 가방에 넣고 다니면 자동으로 걸음 수를 세어 드려요.",
            style = MaterialTheme.typography.bodyLarge,
            color = c.onSurfaceVariant,
        )
        Spacer(Modifier.height(28.dp))
        Feature("큰 글씨", "글자 크기를 3단계로 바꿀 수 있어요")
        Feature("소리로 듣기", "오늘 걸음 수를 읽어 드려요")
        Feature("바탕화면 위젯", "앱을 열지 않아도 바로 보여요")
        Feature("내 휴대폰에만 저장", "회원가입 없이 바로 써요")
        Spacer(Modifier.height(28.dp))
        Text(
            "다음 화면에서 '신체 활동'과 '알림'을 허용해 주세요",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            shape = RoundedCornerShape(16.dp),
        ) { Text("시작하기", style = MaterialTheme.typography.titleLarge) }
    }
}

@Composable
private fun Feature(title: String, desc: String) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 9.dp).size(8.dp).background(c.primary, CircleShape))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(desc, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
    }
}
