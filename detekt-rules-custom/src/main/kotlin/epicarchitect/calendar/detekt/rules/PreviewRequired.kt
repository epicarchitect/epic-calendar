package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtTreeVisitorVoid
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType

class PreviewRequired(config: Config) : Rule(
    config = config,
    description = "A file with a public UI component outside published libraries must contain a @Preview. " +
        "Wrappers, themes and private subcomponents are exempt.",
) {
    private var fileHasPreview = false

    override fun preVisit(root: KtFile) {
        super.preVisit(root)
        fileHasPreview = root.packageFqName.asString().startsWith(LibraryPackagePrefix) || root
            .collectDescendantsOfType<KtNamedFunction>()
            .any { it.isAnnotated("Preview") }
    }

    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        if (fileHasPreview) return
        if (!function.requiresPreview()) return
        report(
            Finding(
                entity = Entity.from(function),
                message = "Public UI component '${function.name}' has no @Preview in this file. " +
                    "Add a preview with fake data.",
            ),
        )
    }

    private fun KtNamedFunction.requiresPreview(): Boolean = isAnnotated("Composable") &&
        isPublic() &&
        parent !is KtBlockExpression &&
        returnsUnit() &&
        name?.firstOrNull()?.isUpperCase() == true &&
        name?.let { wrapperSuffixes.none(it::endsWith) } == true &&
        hasUiContent()

    private fun KtNamedFunction.isPublic(): Boolean = !hasModifier(KtTokens.PRIVATE_KEYWORD) &&
        !hasModifier(KtTokens.INTERNAL_KEYWORD) &&
        !hasModifier(KtTokens.PROTECTED_KEYWORD)

    private fun KtNamedFunction.returnsUnit(): Boolean =
        typeReference?.text?.let { it == "Unit" || it == "kotlin.Unit" } ?: true

    private fun KtNamedFunction.hasUiContent(): Boolean {
        var found = false
        bodyExpression?.accept(
            object : KtTreeVisitorVoid() {
                override fun visitCallExpression(expression: KtCallExpression) {
                    if (found) return
                    val callName = expression.calleeExpression?.text
                    if (callName != null &&
                        callName.firstOrNull()?.isUpperCase() == true &&
                        !callName.isNonContentCall()
                    ) {
                        found = true
                        return
                    }
                    super.visitCallExpression(expression)
                }
            },
        )
        return found
    }

    private fun String.isNonContentCall(): Boolean = this in nonContentCalls ||
        startsWith("remember") ||
        startsWith("animate") ||
        startsWith("collectAsState")

    private fun KtNamedFunction.isAnnotated(name: String): Boolean =
        annotationEntries.any { it.shortName?.asString() == name }

    private companion object {
        private const val LibraryPackagePrefix = "epicarchitect.calendar"

        private val wrapperSuffixes = listOf(
            "Screen",
            "Root",
            "Route",
            "Theme",
        )

        private val nonContentCalls = setOf(
            "LaunchedEffect",
            "DisposableEffect",
            "SideEffect",
            "produceState",
            "derivedStateOf",
            "snapshotFlow",
            "movableContentOf",
        )
    }
}
