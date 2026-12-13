package com.eatme.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.util.UUID

@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
@org.robolectric.annotation.Config(sdk = [35])
class AddFoodLocalTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun addFoodValidatesAndSurvivesActivityRecreation() {
        val name = "Milk ${UUID.randomUUID()}"
        compose.onNodeWithText("Add food").performClick()
        compose.onNodeWithText("Save food").performScrollTo().performClick()
        compose.onNodeWithText("Enter a food name.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Choose an expiry date.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Food name").performScrollTo().performTextInput(name)
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(name).assertIsDisplayed()
        compose.onNodeWithText("Choose expiry date").performScrollTo().performClick()
        compose.runOnUiThread {
            val dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog() as android.app.DatePickerDialog
            val date = LocalDate.now().plusDays(1)
            dialog.datePicker.updateDate(date.year, date.monthValue - 1, date.dayOfMonth)
            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).performClick()
        }
        compose.onNodeWithText("Save food").performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodes(androidx.compose.ui.test.hasText(name)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(name).assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10_000) {
            compose.onAllNodes(androidx.compose.ui.test.hasText(name)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(name).assertIsDisplayed()
    }
}
