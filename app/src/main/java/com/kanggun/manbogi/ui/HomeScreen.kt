package com.kanggun.manbogi.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.kanggun.manbogi.Calc
import com.kanggun.manbogi.Fmt
import com.kanggun.manbogi.R
import com.kanggun.manbogi.UserSettings
import java.time.LocalDate

enum class StepStatus { OK, NEED_PERMISSION, NO_SENSOR }

@Composable
fun HomeScreen(
    today: LocalDate,
    steps: Int,
    settings: UserSettings,
    status: StepStatus,
    permissionButtonText: String,
    onRequestPermission: () -> Unit,
    onSpeak: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val goal = settings.goal
    val progress = (steps.toFloat() / goal).coerceIn(0f, 1f)
    val percent = (steps * 100L / goal).toInt()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            Fmt.fullDate(today),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp),
        )

        when (status) {
            StepStatus.NEED_PERMISSION -> NoticeCard(
                "걸음 수를 세려면 '신체 활동' 권한이 필요해요.",
                permissionButtonText,
                onRequestPermission,
            )
            StepStatus.NO_SENSOR -> NoticeCard(
                "이 휴대폰에는 걸음 센서가 없어서 걸음 수를 셀 수 없어요.",
                null,
                null,
            )
            StepStatus.OK -> Unit
        }

        AppCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 24.dp, horizontal = 20.dp)) {
            StepRing(steps = steps, goal = goal, progress = progress, percent = percent)
            Text(
                buildAnnotatedString {
                    if (steps >= goal) {
                        withStyle(SpanStyle(color = c.primary)) { append("목표 달성!") }
                        append(" 오늘도 잘 걸으셨어요")
                    } else {
                        append("목표까지 ")
                        withStyle(SpanStyle(color = c.primary, fontWeight = FontWeight.ExtraBold)) {
                            append("${Fmt.num(goal - steps)}걸음")
                        }
                        append(" 남았어요")
                    }
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 거리 · 칼로리 · 시간을 한 줄에
        AppCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 18.dp)) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                StatTile("거리", Fmt.km(Calc.km(steps, settings)), "km", Modifier.weight(1f))
                VLine()
                StatTile("칼로리", Fmt.num(Calc.kcal(steps, settings)), "kcal", Modifier.weight(1f))
                VLine()
                StatTile("걸은 시간", Fmt.num(Calc.minutes(steps)), "분", Modifier.weight(1f))
            }
        }

        Button(
            onClick = onSpeak,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(painterResource(R.drawable.ic_speaker), contentDescription = null, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Text("걸음 수 소리로 듣기", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun StepRing(steps: Int, goal: Int, progress: Float, percent: Int) {
    val c = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // 화면 폭의 60% 정도, 최대 230dp: 아래 내용까지 한 화면에 들어오게
        val size = min(maxWidth * 0.62f, 230.dp)
        Box(
            Modifier
                .size(size)
                .clearAndSetSemantics {
                    contentDescription = "오늘 ${steps}걸음. 목표 ${goal}걸음의 ${percent}퍼센트"
                },
            contentAlignment = Alignment.Center,
        ) {
            val stroke = size * 0.08f
            Canvas(Modifier.fillMaxSize().padding(stroke / 2)) {
                val s = Stroke(width = stroke.toPx(), cap = StrokeCap.Round)
                drawArc(c.primaryContainer, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = s)
                if (progress > 0f) {
                    drawArc(c.primary, startAngle = -90f, sweepAngle = 360f * progress, useCenter = false, style = s)
                }
            }
            // 링 안쪽 폭에 맞춰 숫자 크기를 정함 (글자 크기 설정과 무관하게 넘치지 않게)
            val stepsText = Fmt.num(steps)
            val inner = size * 0.7f
            val numberDp = (inner.value / (stepsText.length * 0.58f)).coerceAtMost(inner.value * 0.34f)
            val density = LocalDensity.current
            val numberSp = with(density) { numberDp.dp.toSp() }
            val labelSp = with(density) { (inner.value * 0.09f).dp.toSp() }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("오늘 걸음", fontSize = labelSp, color = c.onSurfaceVariant, fontWeight = FontWeight.Medium)
                Text(stepsText, fontSize = numberSp, fontWeight = FontWeight.ExtraBold, maxLines = 1, color = c.onSurface)
                Text(
                    "/ ${Fmt.num(goal)}걸음 · ${percent}%",
                    fontSize = labelSp, color = c.onSurfaceVariant, maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        BasicText(
            text = buildAnnotatedString {
                append(value)
                withStyle(SpanStyle(fontSize = 0.6.em, fontWeight = FontWeight.SemiBold)) { append(unit) }
            },
            style = TextStyle(color = c.onSurface, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 26.sp),
        )
    }
}

@Composable
private fun VLine() {
    Box(Modifier.width(1.dp).fillMaxHeight().padding(vertical = 6.dp).background(MaterialTheme.colorScheme.outlineVariant))
}

@Composable
private fun NoticeCard(message: String, buttonText: String?, onClick: (() -> Unit)?) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(message, style = MaterialTheme.typography.bodyLarge)
            if (buttonText != null && onClick != null) {
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(14.dp),
                ) { Text(buttonText, style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}
