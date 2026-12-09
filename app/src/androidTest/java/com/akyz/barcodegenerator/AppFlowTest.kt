package com.akyz.barcodegenerator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun captureGenerateNavigateAndEditWithoutLosingData() {
        rule.onNodeWithContentDescription("Aumentar cantidad").performClick()
        rule.onNodeWithText("Comenzar").performClick()

        rule.onNodeWithText("Generar códigos").performClick()
        rule.onNodeWithText("Barcode 1").assertIsDisplayed()

        rule.onNodeWithTag("serial0").performTextInput("SN-001")
        rule.onNodeWithTag("serial1").performTextInput("SN-002")
        rule.onNodeWithText("Generar códigos").performClick()

        rule.onNodeWithText("1 de 2").assertIsDisplayed()
        rule.onNodeWithContentDescription("Código de barras SN-001").assertExists()
        rule.onNodeWithText("Siguiente").performScrollTo().performClick()
        rule.onNodeWithText("2 de 2").assertExists()
        rule.onNodeWithContentDescription("Código de barras SN-002").assertExists()

        rule.onNodeWithContentDescription("Regresar").performClick()
        rule.onNodeWithText("SN-001").assertExists()
        rule.onNodeWithText("SN-002").assertExists()
    }

    @Test
    fun ninetyNineFieldsAreCreated() {
        rule.onNodeWithTag("quantity").performTextReplacement("99")
        rule.onNodeWithText("Comenzar").performClick()
        rule.onNodeWithTag("serialList").performScrollToIndex(98)
        rule.onNodeWithText("Barcode 99").assertIsDisplayed()
    }
}
