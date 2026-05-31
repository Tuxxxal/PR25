package com.example.pr25

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Rule

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun launchActivity() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        composeRule.waitForIdle()
    }

    @After
    fun closeActivity() {
        scenario.close()
    }

    @Test
    fun screenOpens() {
        composeRule.waitForIdle()
    }

    @Test
    fun canvasExists() {
        composeRule.onNodeWithTag("paint_canvas")
            .assertExists()
    }

    @Test
    fun appStartsAndCanvasIsDisplayed() {
        composeRule.onNodeWithTag("paint_canvas")
            .assertIsDisplayed()
    }
}
