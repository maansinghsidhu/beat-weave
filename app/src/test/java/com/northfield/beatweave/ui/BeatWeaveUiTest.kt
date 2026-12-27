package com.northfield.beatweave.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.beatweave.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BeatWeaveUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartLandsOnCorkboardAndCreatesNewBeat() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule
                .onAllNodesWithText("The Brass Cartridge", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNodeWithTag("top_novel_title", useUnmergedTree = true)
            .assertTextContains("The Brass Cartridge")
        composeRule.onNodeWithTag("corkboard_add_beat_button").performClick()

        composeRule.onNodeWithTag("beat_title_input").performScrollTo().performTextInput("Signal Flare on the Pier")
        composeRule.onNodeWithTag("beat_synopsis_input")
            .performScrollTo()
            .performTextInput("Clara spots Vance's cutter in the fog.")
        composeRule.onNodeWithTag("beat_save_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("beat_title_input").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("corkboard_toggle_list_mode").performClick()
        composeRule.onNodeWithTag("corkboard_list_view")
            .performScrollToNode(hasText("Signal Flare on the Pier"))
        composeRule.onNodeWithText("Signal Flare on the Pier").assertIsDisplayed()
    }

    @Test
    fun characterWebAndWordSprintAndProAuditWorkEndToEnd() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule
                .onAllNodesWithText("The Brass Cartridge", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Character Web
        composeRule.onNodeWithTag("lens_character_web").performClick()
        composeRule.onNodeWithTag("character_add_button").performClick()
        composeRule.onNodeWithTag("character_name_input").performTextInput("Bramwell")
        composeRule.onNodeWithTag("character_arc_input").performTextInput("Harbor telegraph operator.")
        composeRule.onNodeWithTag("character_save_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Bramwell").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Bramwell").assertIsDisplayed()

        // Word Sprint
        composeRule.onNodeWithTag("lens_word_sprint").performClick()
        composeRule.onNodeWithTag("sprint_start_pause_button").performScrollTo()
        composeRule.onNodeWithTag("sprint_duration_30").performClick()
        composeRule.onNodeWithTag("sprint_timer_display").assertTextContains("30:00")
        composeRule.onNodeWithTag("sprint_words_input").performScrollTo().performTextInput("350")
        composeRule.onNodeWithTag("export_markdown_button").performScrollTo()
        composeRule.onNodeWithTag("sprint_log_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule
                .onAllNodesWithTag("top_pacing_summary", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("top_pacing_summary", useUnmergedTree = true)
            .assertTextContains("streak", substring = true)

        // Studio Vault -> Pro Preview -> Continuity Audit -> Paywall
        composeRule.onNodeWithTag("lens_studio_vault").performClick()
        composeRule.onNodeWithTag("vault_upgrade_pro_button").performScrollTo()
        composeRule.onNodeWithTag("vault_pro_preview_switch").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("PRO STUDIO", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("vault_run_audit_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("vault_audit_score").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("vault_audit_score").performScrollTo().assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(4_500)

        composeRule.onNodeWithTag("vault_upgrade_pro_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("paywall_plan_yearly").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("paywall_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("paywall_plan_yearly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("paywall_plan_monthly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("paywall_plan_lifetime").performScrollTo().assertIsDisplayed()
    }
}
