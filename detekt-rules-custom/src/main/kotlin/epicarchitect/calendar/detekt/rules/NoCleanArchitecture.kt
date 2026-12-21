package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtPackageDirective
import org.jetbrains.kotlin.psi.KtTypeAlias

class NoCleanArchitecture(config: Config) : Rule(
    config = config,
    description = "Repositories, use cases, interactors, mappers, data sources and their packages add proxy layers. " +
        "Use the database or DAO directly and keep scenarios next to their usage.",
) {
    override fun visitClassOrObject(classOrObject: KtClassOrObject) {
        super.visitClassOrObject(classOrObject)
        val name = classOrObject.name ?: return
        if (!name.hasForbiddenSuffix()) return
        report(
            Finding(
                entity = Entity.from(classOrObject),
                message = "Name '$name' marks a Clean Architecture proxy layer. " +
                    "Use the database or DAO directly and keep scenarios next to their usage.",
            ),
        )
    }

    override fun visitTypeAlias(typeAlias: KtTypeAlias) {
        super.visitTypeAlias(typeAlias)
        val name = typeAlias.name ?: return
        if (!name.hasForbiddenSuffix()) return
        report(
            Finding(
                entity = Entity.from(typeAlias),
                message = "Name '$name' marks a Clean Architecture proxy layer. " +
                    "Use the database or DAO directly and keep scenarios next to their usage.",
            ),
        )
    }

    override fun visitPackageDirective(directive: KtPackageDirective) {
        super.visitPackageDirective(directive)
        val forbidden = directive.qualifiedName
            .split('.')
            .filter { it in forbiddenPackageSegments }
        if (forbidden.isEmpty()) return
        report(
            Finding(
                entity = Entity.from(directive),
                message = "Package segment ${forbidden.joinToString { "'$it'" }} is not allowed. " +
                    "Keep scenarios next to their usage instead of a dedicated layer.",
            ),
        )
    }

    private fun String.hasForbiddenSuffix(): Boolean = forbiddenSuffixes.any(::endsWith)

    private companion object {
        private val forbiddenSuffixes = listOf(
            "Repository",
            "UseCase",
            "Interactor",
            "Mapper",
            "DataSource",
        )

        private val forbiddenPackageSegments = setOf(
            "domain",
            "repository",
            "repositories",
            "usecase",
            "usecases",
            "interactor",
            "interactors",
            "mapper",
            "mappers",
        )
    }
}
