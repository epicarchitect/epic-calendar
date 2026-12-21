package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoCallProxyTest {
    private val rule = NoCallProxy(Config.empty)

    @Test
    fun `reports expression body proxy`() {
        assertEquals(
            1,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabits() = dao.loadHabits()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports argument pass through proxy`() {
        assertEquals(
            1,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabit(id: String) = dao.loadHabit(id)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports block body proxy`() {
        assertEquals(
            1,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabits() {
                        dao.loadHabits()
                    }
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports return proxy`() {
        assertEquals(
            1,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabits(): List<String> {
                        return dao.loadHabits()
                    }
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report transformed receiver`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Habits(private val records: List<Int>) {
                    fun failedRanges() = records.map { it }.merge()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report transformed argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabit(id: String) = dao.loadHabit(id.trim())
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report dropped argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabit(id: String, second: String) = dao.loadHabit(id)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report override`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) : Loader {
                    override fun loadHabits() = dao.loadHabits()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report composable`() {
        assertEquals(
            0,
            rule.lint(
                """
                @Composable
                fun Screen() = Content()
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report constructor factory`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun createItem() = Item()
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report recursion`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun loop() = loop()
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report this recursion`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Node {
                    fun next() = this.next()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report lambda argument`() {
        assertEquals(
            0,
            rule.lint(
                """
                fun load(scope: Scope) = scope.launch { println("work") }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report type converter`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Converter {
                    @ColumnTypeConverter
                    fun toString(value: Uuid) = value.toString()
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report operator`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Wrapper(private val values: List<Int>) {
                    operator fun get(index: Int) = values.get(index)
                }
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report actual`() {
        assertEquals(
            0,
            rule.lint(
                """
                actual fun formatted(value: Int) = formatPlatform(value)
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report additional statements`() {
        assertEquals(
            0,
            rule.lint(
                """
                class Habits(private val dao: HabitsDao) {
                    fun loadHabits() {
                        println("loading")
                        dao.loadHabits()
                    }
                }
                """.trimIndent(),
            ).size,
        )
    }
}
