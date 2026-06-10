package com.adm.perros2026.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.adm.perros2026.ui.theme.ADMPerros2026Theme
import org.junit.Rule
import org.junit.Test

class BreedsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun breedsScreen_displaysTitle() {
        composeTestRule.setContent {
            ADMPerros2026Theme {
                BreedsScreen()
            }
        }

        composeTestRule.onNodeWithText("Ver razas").assertIsDisplayed()
        composeTestRule.onNodeWithText("Elegí una raza y navegá entre fotos con el botón siguiente.").assertIsDisplayed()
    }
}
