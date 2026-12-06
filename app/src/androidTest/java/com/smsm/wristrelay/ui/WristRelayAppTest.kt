package com.smsm.wristrelay.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsOff
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.smsm.wristrelay.domain.SmartRule
import com.smsm.wristrelay.domain.VibrationPreset
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class WristRelayAppTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeShowsReadinessTruthAndSinglePrimaryCaptureAction() {
        render(
            AppUiState(
                    readiness = Readiness(
                        listenerAccessGranted = true,
                        postNotificationsGranted = true,
                        appNotificationsEnabled = true,
                        listenerConnected = true,
                    ),
                    storageHealth = StorageHealth(true, true),
            ),
        )

        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Wrist Ping").assertIsDisplayed()
        composeRule.onNodeWithText("손목으로 받는 알림").assertIsDisplayed()
        composeRule.onNodeWithTag("start_capture").assertIsDisplayed()
        composeRule.onNodeWithText("알림 전달 준비됨").assertIsDisplayed()
    }

    @Test
    fun savedRuleOffersEditAction() {
        var editedId: String? = null
        val rule = SmartRule(
            id = "saved-rule",
            name = "차량 문 열림",
            packageName = "com.example.wallet",
            channelId = "digital-key",
            useChannel = true,
            titlePhrase = "문 열림",
            useTitle = true,
            bodyPhrase = null,
            useBody = false,
            preset = VibrationPreset.SHORT_TWICE,
            enabled = true,
        )
        render(AppUiState(screen = AppScreen.RULES, rules = listOf(rule))) { editedId = it }

        composeRule.onNodeWithText("수정").performClick()
        composeRule.runOnIdle { assertEquals(rule.id, editedId) }
    }

    @Test
    fun editorExplainsDelayedDeliveryWithoutOfferingUnreliablePatterns() {
        val rule = SmartRule(
            id = "saved-rule",
            name = "차량 문 열림",
            packageName = "com.example.wallet",
            channelId = "digital-key",
            useChannel = true,
            titlePhrase = "문 열림",
            useTitle = true,
            bodyPhrase = null,
            useBody = false,
            preset = VibrationPreset.SHORT_TWICE,
            enabled = true,
        )
        render(AppUiState(screen = AppScreen.EDITOR, editingRuleId = rule.id, draft =
            com.smsm.wristrelay.domain.RuleDraft(
                name = rule.name,
                packageName = rule.packageName,
                channelId = rule.channelId,
                useChannel = rule.useChannel,
                titlePhrase = rule.titlePhrase,
                useTitle = rule.useTitle,
                bodyPhrase = rule.bodyPhrase,
                useBody = rule.useBody,
                preset = rule.preset,
            )))

        composeRule.onNodeWithTag("rule_editor_list")
            .performScrollToNode(hasText("5초 후 테스트 알림 보내기"))
        composeRule.onNodeWithText("5초 후 테스트 알림 보내기").assertIsDisplayed()
        composeRule.onNodeWithText("짧게 1회").assertDoesNotExist()
        composeRule.onNodeWithText("강조 3회").assertDoesNotExist()
    }

    @Test
    fun strongWatchModeIsOffUntilTheUserEnablesIt() {
        render(AppUiState())
        composeRule.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("strong_watch_toggle"))
        composeRule.onNodeWithTag("strong_watch_toggle").assertIsOff()
        composeRule.onNodeWithTag("strong_watch_toggle").performClick().assertIsOn()
    }

    @Test
    fun floatingTabsNavigateBetweenRulesAndSettings() {
        render(AppUiState())
        composeRule.onNodeWithText("규칙").performClick()
        composeRule.onNodeWithText("아직 규칙이 없습니다").assertIsDisplayed()
        composeRule.onNode(hasText("규칙") and androidx.compose.ui.test.isSelectable()).assertIsSelected()
        composeRule.onNode(hasText("설정") and androidx.compose.ui.test.isSelectable()).performClick()
        composeRule.onNodeWithText("알림 접근 설정").assertIsDisplayed()
    }

    private fun render(state: AppUiState, onEditRule: (String) -> Unit = {}) {
        composeRule.setContent {
            var screen by remember { mutableStateOf(state.screen) }
            var strongWatch by remember { mutableStateOf(false) }
            WristRelayApp(
                state = state.copy(screen = screen),
                onNavigate = { screen = it },
                onStartCapture = {},
                onCancelCapture = {},
                onChooseCaptured = {},
                onUpdateDraft = {},
                onSendWatchTest = {},
                onConfirmWatchTest = {},
                onSaveRule = {},
                onSetRuleEnabled = { _, _ -> },
                onEditRule = onEditRule,
                onDeleteRule = {},
                onRequestListenerReconnect = {},
                onOpenListenerSettings = {},
                onRequestNotificationPermission = {},
                onOpenNotificationSettings = {},
                onShareDiagnostics = {},
                onDismissMessage = {},
                strongWatch = strongWatch,
                onStrongWatchChange = { strongWatch = it },
            )
        }
    }
}
