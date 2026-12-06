package com.smsm.wristrelay.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private val ActionBlue = Color(0xFF005CCC)
private val GroupShape = RoundedCornerShape(18.dp)

@Composable
internal fun PingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier.heightIn(min = 48.dp).clip(shape)
            .background(if (!enabled) Color(0xFFE5E5EB) else if (filled) ActionBlue else Color(0xFFE4EEFF))
            .clickable(enabled = enabled, role = Role.Button, interactionSource = remember { MutableInteractionSource() },
                indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides
                (if (!enabled) Muted else if (filled) Color.White else ActionBlue),
            androidx.compose.material3.LocalTextStyle provides MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
            content = content,
        )
    }
}

@Composable
internal fun PingLink(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp),
    content: @Composable () -> Unit,
) {
    Box(modifier.heightIn(min = 48.dp).clickable(role = Role.Button, interactionSource = remember { MutableInteractionSource() },
        indication = null, onClick = onClick).padding(contentPadding), contentAlignment = Alignment.Center) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides ActionBlue,
            androidx.compose.material3.LocalTextStyle provides MaterialTheme.typography.titleMedium,
            content = content,
        )
    }
}

@Composable
internal fun PingSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(57.dp, 48.dp).toggleable(value = checked, role = Role.Switch,
            interactionSource = remember { MutableInteractionSource() }, indication = null, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(49.dp, 29.dp).background(if (checked) Color(0xFF228449) else Color(0xFFDADBE2), CircleShape)
                .padding(horizontal = 2.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(25.dp).shadow(2.dp, CircleShape).background(Color.White, CircleShape))
        }
    }
}

@Composable
internal fun PingField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
                       enabled: Boolean = true, label: String? = null, hint: String = "조건 입력") {
    BasicTextField(
        value = value, onValueChange = onValueChange, enabled = enabled, singleLine = true,
        modifier = modifier.semantics { label?.let { contentDescription = it } },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = if (enabled) DeepNavy else Muted),
        cursorBrush = SolidColor(Mint),
        decorationBox = { inner ->
            Column(Modifier.fillMaxWidth().background(Color(0xFFF0F1F6), RoundedCornerShape(12.dp))
                .padding(horizontal = 13.dp, vertical = 10.dp)) {
                if (label != null) Text(label, color = Muted, style = MaterialTheme.typography.labelMedium)
                Box(Modifier.heightIn(min = 28.dp), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(hint, color = Muted, style = MaterialTheme.typography.bodyLarge)
                    inner()
                }
            }
        },
    )
}

@Composable
internal fun SectionLabel(text: String) {
    Text(text, color = Muted, style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(start = 15.dp, bottom = 7.dp))
}

@Composable
internal fun PingGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(GroupShape).background(NavySurface), content = content)
}

@Composable
internal fun Hairline(start: Int = 16) {
    Box(Modifier.fillMaxWidth().padding(start = start.dp).height(0.5.dp).background(NavyRaised))
}

@Composable
internal fun PageHeading(title: String, detail: String? = null) {
    Text(title, style = MaterialTheme.typography.headlineLarge, color = DeepNavy)
    if (detail != null) Text(detail, color = Muted, style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(top = 4.dp))
}

@Composable
internal fun PingTile(symbol: String, color: Color = Mint) {
    Box(Modifier.size(33.dp).background(color, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
        Text(symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
internal fun PingChevron(color: Color = Muted) {
    Canvas(Modifier.size(12.dp)) {
        val stroke = 1.8.dp.toPx()
        drawLine(color, Offset(size.width * .38f, size.height * .2f), Offset(size.width * .67f, size.height * .5f), stroke, StrokeCap.Round)
        drawLine(color, Offset(size.width * .67f, size.height * .5f), Offset(size.width * .38f, size.height * .8f), stroke, StrokeCap.Round)
    }
}

@Composable
internal fun PingDeleteDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.clip(RoundedCornerShape(24.dp)).background(Color(0xFFF7F7FB)),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("규칙을 삭제할까요?", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 23.dp))
            Text("이 알림은 더 이상 워치로 전달되지 않습니다.", style = MaterialTheme.typography.bodyMedium,
                color = Muted, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
            Hairline(0)
            Row(Modifier.height(IntrinsicSize.Min)) {
                PingLink(onDismiss, Modifier.weight(1f)) { Text("취소") }
                Box(Modifier.fillMaxHeight().width(0.5.dp).background(NavyRaised))
                PingLink(onConfirm, Modifier.weight(1f)) { Text("삭제", color = Danger) }
            }
        }
    }
}

