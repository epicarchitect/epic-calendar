package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NoCleanArchitectureTest {
    private val rule = NoCleanArchitecture(Config.empty)

    @Test
    fun `reports repository class`() {
        assertEquals(
            1,
            rule.lint(
                """
                class ItemRepository
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports use case interface`() {
        assertEquals(
            1,
            rule.lint(
                """
                interface LoadItemsUseCase
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports interactor object`() {
        assertEquals(
            1,
            rule.lint(
                """
                object ItemInteractor
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports mapper type alias`() {
        assertEquals(
            1,
            rule.lint(
                """
                typealias ItemMapper = (String) -> String
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports data source class`() {
        assertEquals(
            1,
            rule.lint(
                """
                class ItemsDataSource
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports domain segment`() {
        assertEquals(
            1,
            rule.lint(
                """
                package epicarchitect.calendar.domain
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports repository segment`() {
        assertEquals(
            1,
            rule.lint(
                """
                package epicarchitect.calendar.data.repository
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports use case segment`() {
        assertEquals(
            1,
            rule.lint(
                """
                package epicarchitect.calendar.usecases
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `reports suffix and package in one file`() {
        assertEquals(
            2,
            rule.lint(
                """
                package epicarchitect.calendar.domain

                class ItemRepository
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report converter`() {
        assertEquals(
            0,
            rule.lint(
                """
                class ItemOrderConverter
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report result model`() {
        assertEquals(
            0,
            rule.lint(
                """
                class BackupResult
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report database package`() {
        assertEquals(
            0,
            rule.lint(
                """
                package epicarchitect.calendar.database
                """.trimIndent(),
            ).size,
        )
    }

    @Test
    fun `does not report feature package`() {
        assertEquals(
            0,
            rule.lint(
                """
                package epicarchitect.calendar.screens.items.details
                """.trimIndent(),
            ).size,
        )
    }
}
