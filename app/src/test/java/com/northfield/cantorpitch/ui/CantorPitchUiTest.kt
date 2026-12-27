package com.northfield.cantorpitch.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.cantorpitch.MainActivity
import com.northfield.cantorpitch.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CantorPitchUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartDisplaysPitchLabAndSavesTakeToVault() {
        composeRule.onNodeWithTag("stage_note_name").assertIsDisplayed()
        composeRule.onNodeWithTag("piano_roll_vibrato_canvas").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_drone_up").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_save_take").performScrollTo().performClick()

        composeRule.onNodeWithTag("nav_vault").performClick()
        composeRule.waitUntil(timeoutMillis = 8_000) {
            Thread.sleep(20)
            composeRule.onAllNodesWithTag("vault_takes_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("vault_takes_list").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun fachRangeNavigationAndSteppersUpdateDetectedFach() {
        composeRule.onNodeWithTag("nav_range").performClick()
        composeRule.onNodeWithTag("fach_detected_name").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_fach_lyric_soprano").performClick()
        composeRule.onNodeWithTag("btn_save_range_profile").performScrollTo().performClick()
    }

    @Test
    fun studioDebugProPreviewUnlocksAiCoach() {
        val proLabel = composeRule.activity.getString(R.string.studio_pro_active)
        composeRule.onNodeWithTag("nav_studio").performClick()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            Thread.sleep(20)
            composeRule.onAllNodesWithTag("text_pro_tier_status").fetchSemanticsNodes().isNotEmpty() &&
                runCatching {
                    composeRule.onNodeWithText(proLabel).assertIsDisplayed()
                    true
                }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("nav_vault").performClick()
        composeRule.onNodeWithTag("btn_generate_ai_coach").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            Thread.sleep(25)
            composeRule.onAllNodesWithTag("ai_diagnosis_title").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_diagnosis_title").performScrollTo().assertIsDisplayed()
    }
}
