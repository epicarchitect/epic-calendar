package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PreviewRequiredTest {
    private val rule = PreviewRequired(Config.empty)

    @Test
    fun `reports public ui component without preview`() {
        assertEquals(
            1,
            rule.lint(
                """
                @Composable
                fun ProfileCard() {
                    Text("Hello")
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report component with preview`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun ProfileCard() {
                    Text("Hello")
                }

                @Preview
                @Composable
                private fun ProfileCardPreview() {
                    ProfileCard()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report private component`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                private fun ProfileCard() {
                    Text("Hello")
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report internal component`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                internal fun ProfileCard() {
                    Text("Hello")
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report screen wrapper`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun ProfileScreen() {
                    Text("Hello")
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report theme`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun AppTheme(content: @Composable () -> Unit) {
                    MaterialTheme {
                        content()
                    }
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report value returning helper`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun Title(): String = "Title"
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report non ui body`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun Apply() {
                    println("work")
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report local composable`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun host() {
                    @Composable
                    fun Card() {
                        Text("Hello")
                    }
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report published library component without preview`() {
        assertEquals(
            0,
            rule.lint(
                """
                package epicarchitect.calendar.base

                @Composable
                fun ProfileCard() {
                    Text("Hello")
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report non composable function`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun ProfileCard() {
                    Text("Hello")
                }
                """.trimIndent(),
            ).size,
        )
    }
}
