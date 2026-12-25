package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoResultAsErrorContractTest {
    private val rule = NoResultAsErrorContract(Config.empty)

    @Test
    fun `reports runCatching call`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun load() = runCatching { 1 }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports qualified runCatching call`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun load() = kotlin.runCatching { 1 }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports result return type`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun load(): Result<Int> = TODO()
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports qualified result return type`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun load(): kotlin.Result<Int> = TODO()
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports nullable bare result return type`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun load(): Result? = null
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports nullable result property`() {
        assertEquals(
            1,
            rule.lint(
                """
                val load: Result<Int>? = null
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report overridden result return type`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Loader : BaseLoader() {
                    override fun load(): Result<Int> = TODO()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report custom result type`() {
        assertEquals(
            0,
            rule.lint(
                """
                class BackupResult
                fun load(): BackupResult = BackupResult()
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report similar function name`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun runCatchingSomething() = 1
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report getOrThrow on external result`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun load(): Int = externalCall().getOrThrow()
                """.trimIndent(),
            ).size,
        )
    }
}
