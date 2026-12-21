package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoDefaultArgumentsTest {
    private val rule = NoDefaultArguments(Config.empty)

    @Test
    fun `reports function default argument`() {
        assertEquals(
            1,
            rule.lint(
                """
                fun load(limit: Int = 10) = limit
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports constructor default argument`() {
        assertEquals(
            1,
            rule.lint(
                """
                class Item(val count: Int = 0)
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports interface default argument`() {
        assertEquals(
            1,
            rule.lint(
                """
                interface Analytics {
                    fun log(name: String, parameters: Map<String, Any> = emptyMap())
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report composable default argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun Screen(modifier: Modifier = Modifier) {
                    println(modifier)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report serializable constructor default argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Serializable
                data class Backup(val version: Int = 1)
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report annotation class default argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                annotation class Marker(val value: String = "")
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report override default argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Impl : Base() {
                    override fun load(limit: Int = 10) = limit
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report parameter without default`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun load(limit: Int) = limit
                """.trimIndent(),
            ).size,
        )
    }
}
