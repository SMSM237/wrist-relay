@file:Suppress("LongMethod", "MagicNumber")

package com.smsm.wristrelay.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import com.smsm.wristrelay.R
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smsm.wristrelay.data.CapturedNotificationRecord
import com.smsm.wristrelay.domain.RuleDraft
import com.smsm.wristrelay.domain.SmartRule
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WristRelayApp(
    state: AppUiState,
    onNavigate: (AppScreen) -> Unit,
    onStartCapture: () -> Unit,
    onCancelCapture: () -> Unit,
    onChooseCaptured: (String) -> Unit,
    onUpdateDraft: ((RuleDraft) -> RuleDraft) -> Unit,
    onSendWatchTest: () -> Unit,
    onConfirmWatchTest: () -> Unit,
    onSaveRule: () -> Unit,
    onSetRuleEnabled: (String, Boolean) -> Unit,
    onEditRule: (String) -> Unit,
    onDeleteRule: (String) -> Unit,
    onRequestListenerReconnect: () -> Unit,
    onOpenListenerSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onShareDiagnostics: () -> Unit,
    onDismissMessage: () -> Unit,
    strongWatch: Boolean = false,
    onStrongWatchChange: (Boolean) -> Unit = {},
    onSendBridgeTest: () -> Unit = {},
) {
    WristRelayTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (state.screen in listOf(AppScreen.HOME, AppScreen.RULES, AppScreen.DIAGNOSTICS)) {
                    AppNavigation(state.screen, onNavigate)
                }
            },
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                when (state.screen) {
                    AppScreen.HOME -> HomeScreen(
                        state,
                        onStartCapture,
                        onOpenListenerSettings,
                        onRequestListenerReconnect,
                        onRequestNotificationPermission,
                        onOpenNotificationSettings,
                        { onNavigate(AppScreen.DIAGNOSTICS) },
                        strongWatch,
                        onStrongWatchChange,
                    )
                    AppScreen.CAPTURE -> CaptureScreen(state, onCancelCapture, onChooseCaptured)
                    AppScreen.EDITOR -> RuleEditorScreen(
                        state,
                        onUpdateDraft,
                        onSendWatchTest,
                        onConfirmWatchTest,
                        onSaveRule,
                        onCancel = {
                            onNavigate(when {
                                state.editingRuleId != null -> AppScreen.RULES
                                state.activeSession != null -> AppScreen.CAPTURE
                                else -> AppScreen.HOME
                            })
                        },
                    )
                    AppScreen.RULES -> RulesScreen(state, onSetRuleEnabled, onEditRule, onDeleteRule, onStartCapture)
                    AppScreen.DIAGNOSTICS -> DiagnosticsScreen(
                        state,
                        onOpenListenerSettings,
                        onOpenNotificationSettings,
                        onRequestListenerReconnect,
                        onShareDiagnostics,
                        onSendWatchTest,
                        onSendBridgeTest,
                    )
                }
                if (state.busy) {
                    Box(
                        Modifier.fillMaxSize().background(Color(0x99262721)),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
                }
                state.message?.let { message ->
                    MessageBar(message, onDismissMessage, Modifier.align(Alignment.BottomCenter))
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    state: AppUiState,
    onStartCapture: () -> Unit,
    onOpenListenerSettings: () -> Unit,
    onRequestListenerReconnect: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    strongWatch: Boolean,
    onStrongWatchChange: (Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().testTag("home_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(19.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(26.dp).background(Mint, RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.size(31.dp))
                }
                Text("Wrist Ping", style = MaterialTheme.typography.labelLarge, color = Muted)
            }
            Spacer(Modifier.height(11.dp))
            PageHeading("알림", "손목으로 받는 알림")
        }
        item {
            SignalPanel(state)
        }
        item {
            PingButton(
                onClick = onStartCapture,
                enabled = state.readyToCapture && !state.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("start_capture"),
            ) {
                Text(if (state.activeSession == null) "＋  새 알림 감지" else "감지 화면 열기")
            }
        }
        item {
            SectionLabel("워치")
            PingGroup {
                Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    PingTile("≋", Color(0xFF6350CD))
                    Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                        Text("강한 워치 진동", style = MaterialTheme.typography.titleMedium)
                        Text("두 번 길게 울림", color = Muted, style = MaterialTheme.typography.labelMedium)
                    }
                    PingSwitch(checked = strongWatch, onCheckedChange = onStrongWatchChange,
                        modifier = Modifier.testTag("strong_watch_toggle").semantics {
                            contentDescription = "강한 워치 진동"
                        })
                }
            }
            Text("켜면 선택한 알림의 제목과 본문을 연결된 워치로 보냅니다. 워치용 Wrist Ping과 알림 권한이 필요합니다. 연결되지 않으면 기본 알림 전달을 사용합니다.",
                color = Muted, style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(start = 15.dp, end = 10.dp, top = 7.dp))
        }
        item {
            SectionLabel("준비 상태")
            PingGroup {
            StatusLine("알림 접근", state.readiness.listenerAccessGranted,
                if (state.readiness.listenerAccessGranted) "이 앱의 알림 접근 권한이 허용됨" else "이 앱의 알림 접근 권한이 허용되지 않음", onOpenListenerSettings)
            StatusLine("알림 게시", state.readiness.postNotificationsGranted,
                if (state.readiness.postNotificationsGranted) "알림 게시 권한이 허용됨" else "알림 게시 권한이 허용되지 않음", onRequestNotificationPermission)
            StatusLine("앱 알림", state.readiness.appNotificationsEnabled,
                if (state.readiness.appNotificationsEnabled) "앱 알림이 허용됨" else "앱 알림이 차단됨", onOpenNotificationSettings)
            StatusLine("감지 서비스", state.readiness.listenerConnected,
                listenerStatusDetail(state),
                if (state.readiness.listenerAccessGranted) onRequestListenerReconnect else onOpenListenerSettings,
                actionLabel = if (state.readiness.listenerAccessGranted) "재연결" else "설정",
                successLabel = "연결")
            if (state.readiness.blockedPresetChannels.isNotEmpty()) {
                StatusLine("알림 채널", false, "알림이 차단되었거나 진동이 꺼져 있습니다", onOpenNotificationSettings)
            }
            StatusLine("로컬 저장소", state.storageHealth?.let { it.databaseReadable && it.cryptoReady } == true,
                when {
                    state.storageHealth == null -> "저장소·암호화 검사 중"
                    state.storageHealth.databaseReadable && state.storageHealth.cryptoReady -> "저장소 읽기와 암호화 왕복 검사 통과"
                    else -> "저장소 또는 암호화 검사 실패"
                }, onOpenDiagnostics, actionLabel = "진단", successLabel = "정상")
            }
        }
        state.lastWatchTestConfirmedAt?.let { epoch ->
            item {
                Text("워치 알림 수신 · 사용자가 직접 확인", color = Mint, fontWeight = FontWeight.SemiBold)
                Text(formatInstant(epoch), color = Muted, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            PrivacyNote()
        }
        item {
            Text("SMSM", Modifier.fillMaxWidth().padding(top = 2.dp),
                color = Muted, style = MaterialTheme.typography.labelMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun SignalPanel(state: AppUiState) {
    val active = state.activeSession != null
    val ready = state.readyToCapture
    val title = when {
        active -> "알림 감지 중"
        ready -> "알림 전달 준비됨"
        state.storageHealth == null -> "저장소 확인 중"
        !state.storageHealth.databaseReadable || !state.storageHealth.cryptoReady -> "저장소 검사 실패"
        else -> "권한을 확인하세요"
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFF8FBFF), Color(0xFFD9E7FF), Color(0xFFD8DAF9))))
            .border(1.dp, Color.White.copy(alpha = .8f), RoundedCornerShape(25.dp))
            .padding(start = 18.dp, end = 14.dp, top = 15.dp, bottom = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(6.dp).background(if (active || ready) Color(0xFF228449) else Color(0xFFA96617), CircleShape))
                Text("알림 전달", color = Color(0xFF405279), style = MaterialTheme.typography.labelMedium)
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = DeepNavy,
                modifier = Modifier.padding(top = 5.dp, bottom = 3.dp))
            Text(if (active) formatRemaining(state.remainingSeconds) else "활성 규칙 ${state.rules.count { it.enabled }}개",
                color = Color(0xFF405279), style = MaterialTheme.typography.bodyMedium)
        }
        Canvas(Modifier.size(94.dp, 79.dp)) {
            val unit = size.width / 100f
            fun pt(x: Float, y: Float) = Offset(x * unit, y * unit)
            fun rect(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color) =
                drawRoundRect(c, pt(x,y), Size(w*unit,h*unit), androidx.compose.ui.geometry.CornerRadius(r*unit))
            drawCircle(Color.White.copy(alpha = .55f), 38 * unit, pt(53f,42f))
            drawCircle(Color.White.copy(alpha = .86f), 32 * unit, pt(53f,42f), style = Stroke(unit))
            rect(42f, 2f, 24f, 80f, 9f, Color(0xFF8DA7E3))
            rect(32f, 19f, 44f, 46f, 13f, Color(0xFF23365E))
            rect(35f, 22f, 38f, 40f, 10f, Color(0xFFF6FBFF))
            rect(75f, 33f, 5f, 12f, 2f, Color(0xFF23365E))
            drawOval(brush = Brush.linearGradient(listOf(Color(0xFF7FAEFF), Color(0xFF005DCD)), pt(47f,32f), pt(62f,53f)),
                topLeft = pt(46f, 31f), size = Size(16*unit,21*unit))
            drawCircle(Color(0xFF4066B8), 2.4f * unit, pt(87f, 19f))
            drawCircle(Color(0xFF6484D0), 1.6f * unit, pt(23f, 60f))
        }
    }
}

@Composable
private fun StatusLine(label: String, ok: Boolean, detail: String, onAction: () -> Unit,
                       actionLabel: String = "설정", successLabel: String = "허용") {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = !ok, role = Role.Button,
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onAction)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = Muted, style = MaterialTheme.typography.labelMedium)
        }
        Text(if (ok) successLabel else actionLabel, color = if (ok) Color(0xFF20683B) else Mint,
            style = MaterialTheme.typography.labelLarge)
        if (!ok) {
            Spacer(Modifier.width(5.dp))
            PingChevron()
        }
    }
    Hairline()
}

private fun listenerStatusDetail(state: AppUiState): String = when {
    state.readiness.listenerConnected -> "Android 리스너 연결 콜백을 받음"
    !state.readiness.listenerAccessGranted -> "알림 접근 권한이 없어 연결할 수 없음"
    state.listenerEvent == ListenerEvent.DISCONNECTED -> "연결 해제 또는 서비스 종료 · 재연결 필요"
    state.listenerRebindRequestedAt != null -> "재연결 요청함 · 실제 연결 콜백 대기 중"
    else -> "권한은 허용됐지만 연결 콜백이 아직 없음"
}

@Composable
private fun CaptureScreen(
    state: AppUiState,
    onCancelCapture: () -> Unit,
    onChooseCaptured: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                PageHeading("알림 감지", formatRemaining(state.remainingSeconds))
            }
            PingLink(onClick = onCancelCapture) { Text("취소·삭제", color = Danger) }
        }
        Text(
            "이 버튼을 누른 뒤 생긴 알림만 표시합니다. 같은 상시 알림의 반복 갱신은 한 번만 기록합니다.",
            color = Muted,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        Hairline(0)
        if (state.captured.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SignalDots()
                    Text("알림을 기다리고 있습니다", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 18.dp))
                    Text("자동차 문을 열거나 닫아 디지털키 알림을 발생시켜 보세요.", color = Muted, modifier = Modifier.padding(top = 6.dp))
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.captured, key = { it.id }) { record -> CapturedRow(record) { onChooseCaptured(record.id) } }
            }
        }
    }
}

@Composable
private fun CapturedRow(record: CapturedNotificationRecord, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(NavySurface, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(16.dp),
    ) {
        Text(record.notification.title.ifBlank { "제목 없는 알림" }, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(record.notification.body.ifBlank { "본문 없음" }, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
        Text("이 알림으로 스마트 조건 만들기", color = Mint, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun RuleEditorScreen(
    state: AppUiState,
    onUpdateDraft: ((RuleDraft) -> RuleDraft) -> Unit,
    onSendWatchTest: () -> Unit,
    onConfirmWatchTest: () -> Unit,
    onSaveRule: () -> Unit,
    onCancel: () -> Unit,
) {
    val draft = state.draft ?: return
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding().testTag("rule_editor_list"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            PingLink(onClick = onCancel, contentPadding = PaddingValues(0.dp)) {
                Text(if (state.editingRuleId == null) "‹ 감지 목록" else "‹ 규칙")
            }
            PageHeading(if (state.editingRuleId == null) "새 규칙" else "규칙 수정")
            Text("기기 코드가 달라도 제목·본문·채널을 조합해 찾습니다.", color = Muted, modifier = Modifier.padding(top = 6.dp))
        }
        item {
            PingField(
                value = draft.name,
                onValueChange = { value -> onUpdateDraft { it.copy(name = value.take(80)) } },
                label = "규칙 이름",
                modifier = Modifier.fillMaxWidth(),

            )
        }
        item {
            ConditionField(
                label = "알림 채널",
                value = draft.channelId.orEmpty(),
                enabled = draft.useChannel,
                onEnabled = { enabled -> onUpdateDraft { it.copy(useChannel = enabled) } },
                onValue = { value -> onUpdateDraft { it.copy(channelId = value) } },
            )
        }
        item {
            ConditionField(
                label = "제목 포함",
                value = draft.titlePhrase.orEmpty(),
                enabled = draft.useTitle,
                onEnabled = { enabled -> onUpdateDraft { it.copy(useTitle = enabled) } },
                onValue = { value -> onUpdateDraft { it.copy(titlePhrase = value) } },
            )
        }
        item {
            ConditionField(
                label = "본문 포함",
                value = draft.bodyPhrase.orEmpty(),
                enabled = draft.useBody,
                onEnabled = { enabled -> onUpdateDraft { it.copy(useBody = enabled) } },
                onValue = { value -> onUpdateDraft { it.copy(bodyPhrase = value) } },
            )
        }
        item {
            Text("워치 전달 테스트", style = MaterialTheme.typography.titleLarge)
            Text("${WATCH_TEST_DELAY_SECONDS}초 후 테스트 알림을 보냅니다. Galaxy Wearable에서 휴대폰 사용 중 워치 알림을 보내지 않도록 설정했다면, 버튼을 누른 뒤 휴대폰을 잠그세요.", color = Muted, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
        }
        item {
            WatchTestButton(state, onSendWatchTest)
        }
        if (state.watchTestSent && !state.watchTestConfirmed) {
            item {
                Column(Modifier.fillMaxWidth().border(1.dp, Mint, RoundedCornerShape(18.dp)).padding(16.dp)) {
                    Text("워치에서 알림을 받으셨나요?", style = MaterialTheme.typography.titleMedium)
                    PingButton(onClick = onConfirmWatchTest, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("네, 워치에서 받았습니다") }
                }
            }
        }
        if (state.watchTestConfirmed) {
            item { Text("워치 알림 수신 · 사용자가 직접 확인", color = Mint, fontWeight = FontWeight.SemiBold) }
        }
        item {
            PingButton(
                onClick = onSaveRule,
                enabled = state.watchTestConfirmed && draft.name.isNotBlank() && draft.hasUsableCondition(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            ) { Text(if (state.editingRuleId == null) "규칙 저장" else "수정 내용 저장") }
        }
        item { PrivacyNote() }
    }
}

@Composable
private fun WatchTestButton(state: AppUiState, onSend: () -> Unit) {
    PingButton(filled = false, onClick = onSend,
        enabled = !state.watchTestSending && state.watchTestCountdownSeconds == 0,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("watch_test_button")) {
        Text(when {
            state.watchTestSending -> "알림 전송 확인 중"
            state.watchTestCountdownSeconds > 0 -> "${state.watchTestCountdownSeconds}초 후 전송"
            else -> "${WATCH_TEST_DELAY_SECONDS}초 후 테스트 알림 보내기"
        })
    }
}

@Composable
private fun ConditionField(
    label: String,
    value: String,
    enabled: Boolean,
    onEnabled: (Boolean) -> Unit,
    onValue: ((String) -> Unit)?,
) {
    Column(Modifier.fillMaxWidth().background(NavySurface, RoundedCornerShape(18.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            PingSwitch(
                checked = enabled,
                onCheckedChange = onEnabled,
                modifier = Modifier.semantics {
                    contentDescription = "$label 조건 사용"
                    stateDescription = if (enabled) "사용 중" else "사용 안 함"
                },
            )
        }
        if (onValue != null) {
            PingField(value = value, onValueChange = { onValue(it.take(200)) }, enabled = enabled, modifier = Modifier.fillMaxWidth())
        } else {
            Text(value.ifBlank { "채널 정보 없음" }, color = Muted, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun RulesScreen(
    state: AppUiState,
    onSetEnabled: (String, Boolean) -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    onStartCapture: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 30.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { PageHeading("규칙") }
            if (state.readyToCapture || state.activeSession != null) {
                PingLink(onStartCapture, contentPadding = PaddingValues(8.dp)) { Text("＋ 추가") }
            }
        }
        Text("워치로 보낼 알림을 골라 두세요.", color = Muted,
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 21.dp))
        if (state.rules.isEmpty()) {
            SectionLabel("전달 규칙")
            PingGroup {
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(54.dp).background(Color(0xFFE6EEFF), CircleShape),
                        contentAlignment = Alignment.Center) { NavGlyph(AppScreen.RULES, true) }
                    Text("아직 규칙이 없습니다", style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 13.dp))
                    Text("알림 하나를 감지해 첫 규칙을 만들 수 있습니다.", color = Muted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 5.dp, bottom = 8.dp))
                    if (state.readyToCapture || state.activeSession != null) {
                        PingLink(onClick = onStartCapture) { Text("첫 알림 감지") }
                    } else {
                        Text("먼저 홈에서 알림 권한을 설정하세요.", color = Mint,
                            style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        } else {
            SectionLabel("저장된 규칙  ·  ${state.rules.size}")
            LazyColumn(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)),
                contentPadding = PaddingValues(bottom = 24.dp)) {
                items(state.rules, key = { it.id }) { rule -> RuleRow(rule, onSetEnabled, onEdit, onDelete) }
            }
        }
    }
}

@Composable
private fun RuleRow(rule: SmartRule, onSetEnabled: (String, Boolean) -> Unit, onEdit: (String) -> Unit, onDelete: (String) -> Unit) {
    var confirmDelete by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(NavySurface)) {
        Row(Modifier.padding(start = 14.dp, end = 9.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            PingTile("≡")
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(rule.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(smartConditionSummary(rule), color = Muted, style = MaterialTheme.typography.labelMedium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            PingSwitch(checked = rule.enabled, onCheckedChange = { onSetEnabled(rule.id, it) },
                modifier = Modifier.semantics { contentDescription = "${rule.name} 규칙 사용" })
        }
        Row(Modifier.padding(start = 51.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PingLink(onClick = { onEdit(rule.id) }) { Text("수정") }
            PingLink(onClick = { confirmDelete = true }) { Text("삭제", color = Danger) }
        }
        Hairline(55)
    }
    if (confirmDelete) {
        PingDeleteDialog(onDismiss = { confirmDelete = false },
            onConfirm = { confirmDelete = false; onDelete(rule.id) })
    }
}

@Composable
private fun DiagnosticsScreen(
    state: AppUiState,
    onOpenListenerSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onRequestListenerReconnect: () -> Unit,
    onShareDiagnostics: () -> Unit,
    onSendWatchTest: () -> Unit,
    onSendBridgeTest: () -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            PageHeading("설정", "권한과 워치 알림 연결을 관리합니다.")
        }
        item {
            SectionLabel("워치 수신 테스트")
            WatchTestButton(state, onSendWatchTest)
            PingButton(filled = false, onClick = onSendBridgeTest,
                enabled = !state.watchTestSending && state.watchTestCountdownSeconds == 0,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("기본 전달만 테스트")
            }
            Text("현재 전달 방식과 Galaxy Wearable 기본 전달을 비교할 수 있습니다. 두 테스트 모두 ${WATCH_TEST_DELAY_SECONDS}초 후 시작합니다.",
                color = Muted, style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
        }
        item {
            SectionLabel("시스템")
            PingGroup {
                SettingsAction("알림 접근 설정", "✓", onOpenListenerSettings)
                Hairline(56)
                SettingsAction("앱 알림·채널 설정", "•", onOpenNotificationSettings)
                Hairline(56)
                SettingsAction("감지 서비스 재연결", "↻", onRequestListenerReconnect,
                    enabled = state.readiness.listenerAccessGranted && !state.readiness.listenerConnected)
            }
        }
        item {
            SectionLabel("연결 상태")
            PingGroup {
            DiagnosticLine("알림 접근", if (state.readiness.listenerAccessGranted) "허용" else "차단", state.readiness.listenerAccessGranted)
            DiagnosticLine("알림 게시", if (state.readiness.postNotificationsGranted) "허용" else "차단", state.readiness.postNotificationsGranted)
            DiagnosticLine("앱 알림", if (state.readiness.appNotificationsEnabled) "허용" else "차단", state.readiness.appNotificationsEnabled)
            DiagnosticLine("리스너 연결", if (state.readiness.listenerConnected) "연결됨" else "연결 안 됨", state.readiness.listenerConnected)
            Text(listenerStatusDetail(state), color = Muted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 15.dp, vertical = 5.dp))
            Text("마지막 이벤트: ${when (state.listenerEvent) {
                ListenerEvent.NEVER -> "이 실행 중 콜백 없음"
                ListenerEvent.CONNECTED -> "연결 콜백"
                ListenerEvent.DISCONNECTED -> "연결 해제 또는 서비스 종료"
            }}", color = Muted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 15.dp, vertical = 5.dp))
            DiagnosticLine("알림 채널", if (state.readiness.blockedPresetChannels.isEmpty()) "사용 가능" else "차단 또는 진동 꺼짐", state.readiness.blockedPresetChannels.isEmpty())
            DiagnosticLine("저장소 읽기", state.storageHealth?.databaseReadable?.let { if (it) "검사 통과" else "검사 실패" } ?: "확인 중", state.storageHealth?.databaseReadable)
            DiagnosticLine("암호화 왕복", state.storageHealth?.cryptoReady?.let { if (it) "검사 통과" else "검사 실패" } ?: "확인 중", state.storageHealth?.cryptoReady)
            state.storageHealth?.databaseFailureType?.let { Text("저장소 읽기 오류: $it", color = Danger) }
            state.storageHealth?.cryptoFailureType?.let { Text("암호화 오류: $it", color = Danger) }
            state.listenerFailureType?.let { Text("리스너 오류: $it", color = Danger) }
            DiagnosticLine("저장된 규칙", "${state.rules.size}개", null)
            DiagnosticLine("임시 기록", "${state.captured.size}개", null)
            }
        }
        item {
            SectionLabel("지원")
            PingGroup { SettingsAction("개인정보 제외 진단 공유", "↑", onShareDiagnostics) }
        }
        item { PrivacyNote(); PhoneSilentNote() }
        item { Text("SMSM", color = Muted, style = MaterialTheme.typography.labelMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun SettingsAction(label: String, glyph: String, action: () -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button,
        indication = null, interactionSource = remember { MutableInteractionSource() }, onClick = action)
        .padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        PingTile(glyph, if (enabled) Mint else Color(0xFF757580))
        Text(label, Modifier.weight(1f).padding(horizontal = 11.dp), color = if (enabled) DeepNavy else Muted,
            style = MaterialTheme.typography.titleMedium)
        if (enabled) PingChevron()
    }
}

@Composable
private fun DiagnosticLine(label: String, value: String, ok: Boolean?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f).padding(end = 8.dp), style = MaterialTheme.typography.titleMedium)
        Text(value, color = when (ok) { true -> Color(0xFF36563E); false -> Danger; null -> Muted }, fontWeight = FontWeight.SemiBold)
    }
    Hairline()
}

@Composable
private fun AppNavigation(selected: AppScreen, onNavigate: (AppScreen) -> Unit) {
    val shape = RoundedCornerShape(34.dp)
    Box(Modifier.fillMaxWidth().background(Mist).navigationBarsPadding().padding(horizontal = 27.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center) {
        Row(
            Modifier.fillMaxWidth().shadow(7.dp, shape, ambientColor = Color(0xFF727287), spotColor = Color(0xFF727287))
                .clip(shape).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF9F9FD))))
                .border(1.dp, Color.White, shape).padding(5.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(AppScreen.HOME to "홈", AppScreen.RULES to "규칙", AppScreen.DIAGNOSTICS to "설정").forEach { (screen, label) ->
                val active = selected == screen
                Column(
                    Modifier.weight(1f).clip(CircleShape)
                        .background(if (active) Color(0xFFE6EEFD) else Color.Transparent)
                        .selectable(selected = active, role = Role.Tab, indication = null,
                            interactionSource = remember { MutableInteractionSource() }, onClick = { onNavigate(screen) })
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    NavGlyph(screen, active)
                    Text(label, color = if (active) Mint else DeepNavy, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun NavGlyph(screen: AppScreen, active: Boolean) {
    Canvas(Modifier.size(22.dp)) {
        val color = if (active) Mint else Muted
        val u = size.width / 24
        val w = 1.9f * u
        fun line(x: Int, y: Int, x2: Int, y2: Int) =
            drawLine(color, Offset(x*u, y*u), Offset(x2*u, y2*u), w, StrokeCap.Round)
        when (screen) {
            AppScreen.HOME -> {
                val house = Path().apply {
                    moveTo(3*u, 11*u); lineTo(12*u, 3*u); lineTo(21*u, 11*u)
                    lineTo(18*u, 11*u); lineTo(18*u, 21*u); lineTo(6*u, 21*u)
                    lineTo(6*u, 11*u); close()
                }
                drawPath(house, color, style = Stroke(w))
            }
            AppScreen.RULES -> {
                for (y in listOf(6, 12, 18)) {
                    drawCircle(color, u, Offset(4*u, y*u))
                    line(8, y, 20, y)
                }
            }
            else -> {
                drawCircle(color, 7f*u, Offset(12*u,12*u), style = Stroke(w))
                drawCircle(color, 2.6f*u, Offset(12*u,12*u), style = Stroke(w))
                for (i in 0..7) {
                    val angle = i * Math.PI / 4
                    val x = kotlin.math.cos(angle).toFloat()
                    val y = kotlin.math.sin(angle).toFloat()
                    drawLine(color, Offset((12 + 7*x)*u, (12 + 7*y)*u),
                        Offset((12 + 10*x)*u, (12 + 10*y)*u), w, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun SignalDots() {
    Canvas(Modifier.size(68.dp)) {
        drawCircle(Mint.copy(alpha = 0.10f), radius = 34.dp.toPx())
        drawCircle(Mint.copy(alpha = 0.25f), radius = 22.dp.toPx())
        drawCircle(Mint, radius = 8.dp.toPx())
    }
}

@Composable
private fun PrivacyNote() {
    Column(Modifier.fillMaxWidth().background(NavySurface, RoundedCornerShape(18.dp)).padding(16.dp)) {
        Text("최소 기록", color = Mint, fontWeight = FontWeight.SemiBold)
        Text("감지 중에만 로컬 암호화 저장합니다. 규칙 설정 뒤 선택 기록은 30분 후, 나머지는 즉시 삭제됩니다.", color = Muted, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun PhoneSilentNote() {
    Column(Modifier.fillMaxWidth().background(NavySurface, RoundedCornerShape(18.dp)).padding(16.dp)) {
        Text("휴대폰은 조용히", color = Mint, fontWeight = FontWeight.SemiBold)
        Text(
            "기본 전달에서는 Galaxy Wearable의 ‘휴대전화 알림 무음’을 사용할 수 있습니다. 강한 모드로 전달하면 휴대전화에는 무음으로 남습니다.",
            color = Muted,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun MessageBar(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.padding(16.dp).background(Mist, RoundedCornerShape(16.dp)).clickable(onClick = onDismiss).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message, color = DeepNavy, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text("닫기", color = MintDark, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
    }
}

private fun formatRemaining(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d:%02d 남음".format(hours, minutes, seconds)
}

private fun formatInstant(epochMillis: Long): String = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")
    .withZone(ZoneId.systemDefault())
    .format(Instant.ofEpochMilli(epochMillis))

private fun smartConditionSummary(rule: SmartRule): String = buildList {
    if (rule.useChannel) add("채널 일치")
    if (rule.useTitle) add("제목 ‘${rule.titlePhrase.orEmpty()}’")
    if (rule.useBody) add("본문 ‘${rule.bodyPhrase.orEmpty()}’")
}.joinToString(" · ")
