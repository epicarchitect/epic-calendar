package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoComposableModifierTest {
    private val rule = NoComposableModifier(Config.empty)

    @Test
    fun `reports composable modifier extension`() {
        assertEquals(
            1,
            rule.lint(
                """
                @Composable
                fun Modifier.foo() = this
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports composable qualified modifier extension`() {
        assertEquals(
            1,
            rule.lint(
                """
                @Composable
                fun androidx.compose.ui.Modifier.foo() = this
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports composable nullable modifier extension`() {
        assertEquals(
            1,
            rule.lint(
                """
                @Composable
                fun Modifier?.foo() = this
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report non composable modifier extension`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun Modifier.foo() = this
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report composable function returning modifier`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun foo(): Modifier = Modifier
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report composable extension on another type`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun String.foo() = this
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report modifier parameter`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun foo(modifier: Modifier) {
                    println(modifier)
                }
                """.trimIndent(),
            ).size,
        )
    }
}
