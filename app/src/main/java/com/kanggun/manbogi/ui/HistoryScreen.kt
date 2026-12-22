package com.kanggun.manbogi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kanggun.manbogi.Fmt
import java.time.LocalDate

@Composable
fun HistoryScreen(today: LocalDate, history: Map<LocalDate, Int>, goal: Int) {
    val week = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val weekSteps = week.map { history[it] ?: 0 }
    val weekAvg = weekSteps.sum() / 7
    val weekMet = weekSteps.count { it >= goal }
    val streak = run {
        // 오늘이 아직 미달이면 어제부터 셈
        var d = if ((history[today] ?: 0) >= goal) today else today.minusDays(1)
        var n = 0
        while ((history[d] ?: 0) >= goal) { n++; d = d.minusDays(1) }
        n
    }
    val month = (0L until 30L).map { today.minusDays(it) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("기록", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp))
        }
        item {
            AppCard {
                CardTitle("최근 7일")
                WeekChart(week, weekSteps, goal, today)
            }
        }
        item {
            AppCard(contentPadding = PaddingValues(vertical = 18.dp)) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Summary("하루 평균", Fmt.num(weekAvg), Modifier.weight(1f))
                    VDivider()
                    Summary("목표 달성", "${weekMet}일", Modifier.weight(1f))
                    VDivider()
                    Summary("연속 달성", "${streak}일", Modifier.weight(1f))
                }
            }
        }
        item {
            AppCard(contentPadding = PaddingValues(vertical = 8.dp), spacing = 0.dp) {
                CardTitle("지난 30일", Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp))
                month.forEachIndexed { i, d ->
                    val s = history[d] ?: 0
                    DayRow(
                        if (d == today) "오늘" else "${Fmt.shortDate(d)} (${Fmt.dayOfWeek(d)})",
                        s, s >= goal,
                    )
                    if (i < month.lastIndex) RowDivider()
                }
            }
        }
    }
}

@Composable
private fun DayRow(date: String, steps: Int, met: Boolean) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(date, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (met) {
            Surface(shape = RoundedCornerShape(8.dp), color = c.primaryContainer) {
                Text(
                    "달성", style = MaterialTheme.typography.labelMedium, color = c.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
        }
        Text("${Fmt.num(steps)}걸음", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
    }
}

@Composable
private fun WeekChart(days: List<LocalDate>, steps: List<Int>, goal: Int, today: LocalDate) {
    val c = MaterialTheme.colorScheme
    val max = maxOf(goal, steps.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().height(180.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        days.zip(steps).forEach { (d, s) ->
            val met = s >= goal
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clearAndSetSemantics {
                        contentDescription = "${d.monthValue}월 ${d.dayOfMonth}일 ${s}걸음" + if (met) ", 목표 달성" else ""
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight((s.toFloat() / max).coerceIn(0.03f, 1f))
                            .background(
                                if (met) c.primary else c.surfaceVariant,
                                RoundedCornerShape(8.dp),
                            )
                    )
                }
                Text(
                    if (d == today) "오늘" else Fmt.dayOfWeek(d),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (d == today) c.onSurface else c.onSurfaceVariant,
                    fontWeight = if (d == today) FontWeight.ExtraBold else FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
    Text(
        "초록 막대는 목표를 채운 날이에요",
        style = MaterialTheme.typography.bodyMedium,
        color = c.onSurfaceVariant,
    )
}

@Composable
private fun Summary(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun VDivider() {
    Box(Modifier.width(1.dp).fillMaxHeight().padding(vertical = 6.dp).background(MaterialTheme.colorScheme.outlineVariant))
}
