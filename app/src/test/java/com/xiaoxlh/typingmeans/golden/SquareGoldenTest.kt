package com.xiaoxlh.typingmeans.golden

import androidx.compose.ui.test.junit4.createComposeRule
import com.xiaoxlh.typingmeans.golden.GoldenFixtures.captureScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "zh-rCN-w240dp-h240dp-notround-xhdpi")
class SquareGoldenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val prefix = "square"

    @Test fun s01_home_granted() = captureScreen(composeRule, prefix, "01_home_granted")
    @Test fun s02_home_ungranted() = captureScreen(composeRule, prefix, "02_home_ungranted")
    @Test fun s03_setup_ungranted() = captureScreen(composeRule, prefix, "03_setup_ungranted")
    @Test fun s04_setup_granted() = captureScreen(composeRule, prefix, "04_setup_granted")
    @Test fun s05_about() = captureScreen(composeRule, prefix, "05_about")
    @Test fun s06_licenses() = captureScreen(composeRule, prefix, "06_licenses")
}
