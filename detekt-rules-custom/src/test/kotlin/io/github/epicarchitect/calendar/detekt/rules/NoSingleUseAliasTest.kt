package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoSingleUseAliasTest {
    private val rule = NoSingleUseAlias(Config.empty)

    @Test
    fun `reports parameter alias used once`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun printValue(value: Int) {
                    val alias = value
                    println(alias)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports property read alias used once`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun printTitle(state: State) {
                    val title = state.title
                    println(title)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports alias used once inside lambda`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun printValue(value: Int) {
                    val alias = value
                    listOf(1).forEach { println(alias) }
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report alias used twice`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun printValue(value: Int) {
                    val alias = value
                    println(alias)
                    println(alias)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report call initializer`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun printTitle(state: State) {
                    val title = state.title.uppercase()
                    println(title)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report non parameter root`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Holder(val state: State) {
                    fun printTitle() {
                        val title = state.title
                        println(title)
                    }
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report var`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun printValue(value: Int) {
                    var alias = value
                    println(alias)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report delegated property`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun printValue(value: Int) {
                    val alias by lazy { value }
                    println(alias)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report unused alias`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun printValue(value: Int) {
                    val alias = value
                    println(value)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report top level property`() {
        assertEquals(
            0,
            rule.lint(
                """
                val alias = 1
                """.trimIndent(),
            ).size,
        )
    }
}
