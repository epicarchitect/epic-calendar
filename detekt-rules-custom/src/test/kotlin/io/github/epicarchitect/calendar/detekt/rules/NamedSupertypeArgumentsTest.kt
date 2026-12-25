package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NamedSupertypeArgumentsTest {
    private val rule = NamedSupertypeArguments(Config.empty)

    @Test
    fun `reports positional supertype arguments`() {
        assertEquals(
            1,
            rule.lint(
                """
                class Foo : Bar(1, 2)
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `ignores named supertype arguments`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Foo : Bar(first = 1, second = 2)
                """.trimIndent(),
            ).size,
        )
    }
}
