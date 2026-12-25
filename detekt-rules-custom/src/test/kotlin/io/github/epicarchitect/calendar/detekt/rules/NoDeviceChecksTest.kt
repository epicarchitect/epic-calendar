package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoDeviceChecksTest {
    private val rule = NoDeviceChecks(Config.empty)

    @Test
    fun `reports is tablet declaration`() {
        assertEquals(
            1,
            rule.lint(
                """
                val isTablet = true
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports is landscape function`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun isLandscape() = true
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports raw screen size`() {
        assertEquals(
            1,
            rule.lint(
                """
                val screenWidthDp = 100
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports local configuration`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun configuration() = LocalConfiguration.current
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports orientation constant`() {
        assertEquals(
            1,
            rule.lint(
                """
                val orientation = ORIENTATION_LANDSCAPE
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports build model`() {
        assertEquals(
            1,
            rule.lint(
                """
                val model = Build.MODEL
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report window size class`() {
        assertEquals(
            0,
            rule.lint(
                """
                val widthSizeClass = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report similar name`() {
        assertEquals(
            0,
            rule.lint(
                """
                val isPortraitMode = true
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report generic configuration`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Holder(val configuration: String)
                """.trimIndent(),
            ).size,
        )
    }
}
