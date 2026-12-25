package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

class NoResultAsErrorContract(config: Config) : Rule(
    config = config,
    description = "Do not use kotlin.Result or runCatching as an error contract. " +
        "Throw exceptions and handle them where there is handling.",
) {
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text != "runCatching") return
        report(
            Finding(
                entity = Entity.from(expression),
                message = "runCatching is not allowed: it erases the failure type and turns exceptions into values. " +
                    "Throw and catch a concrete exception where it is handled.",
            ),
        )
    }

    override fun visitTypeReference(typeReference: KtTypeReference) {
        super.visitTypeReference(typeReference)
        if (!typeReference.isResultType()) return
        if (typeReference.belongsToOverride()) return
        report(
            Finding(
                entity = Entity.from(typeReference),
                message = "kotlin.Result is not allowed as an error contract. " +
                    "Use exceptions and unwrap an external Result at the boundary.",
            ),
        )
    }

    private fun KtTypeReference.isResultType(): Boolean {
        val text = text.removePrefix("kotlin.").replace(oldValue = " ", newValue = "").removeSuffix("?")
        return text == "Result" || text.startsWith("Result<") || text.startsWith("Result.")
    }

    private fun KtTypeReference.belongsToOverride(): Boolean = getParentOfType<KtNamedFunction>(strict = true)
        ?.hasModifier(KtTokens.OVERRIDE_KEYWORD)
        ?: getParentOfType<KtProperty>(strict = true)
            ?.hasModifier(KtTokens.OVERRIDE_KEYWORD)
        ?: false
}
