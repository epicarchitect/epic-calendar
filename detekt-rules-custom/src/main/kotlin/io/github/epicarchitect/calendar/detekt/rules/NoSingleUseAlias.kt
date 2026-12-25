package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtSimpleNameExpression
import org.jetbrains.kotlin.psi.KtTreeVisitorVoid
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

class NoSingleUseAlias(config: Config) : Rule(
    config = config,
    description = "A local val that only renames a parameter and is used once adds a name without behavior. " +
        "Inline the expression at its usage.",
) {
    override fun visitProperty(property: KtProperty) {
        super.visitProperty(property)
        val rootName = property.renamedParameter() ?: return
        report(
            Finding(
                entity = Entity.from(property),
                message = "Local '${property.name}' only renames '$rootName' and is used once. " +
                    "Inline '$rootName' at the usage.",
            ),
        )
    }

    private fun KtProperty.renamedParameter(): String? {
        val property = this
        return takeIf { parent is KtBlockExpression && !isVar && !hasDelegate() && usageCount() == 1 }
            ?.initializer
            ?.takeIf { it.isReferenceChain() }
            ?.rootName()
            ?.takeIf { root ->
                property.getParentOfType<KtNamedFunction>(strict = true)
                    ?.valueParameters
                    ?.any { it.name == root } == true
            }
    }

    private fun KtExpression.isReferenceChain(): Boolean = when (this) {
        is KtNameReferenceExpression -> true

        is KtDotQualifiedExpression ->
            selectorExpression is KtNameReferenceExpression &&
                receiverExpression.isReferenceChain()

        is KtParenthesizedExpression -> expression?.isReferenceChain() == true

        else -> false
    }

    private fun KtExpression.rootName(): String? = when (this) {
        is KtNameReferenceExpression -> getReferencedName()
        is KtDotQualifiedExpression -> receiverExpression.rootName()
        is KtParenthesizedExpression -> expression?.rootName()
        else -> null
    }

    private fun KtProperty.usageCount(): Int {
        val scope = getParentOfType<KtBlockExpression>(strict = true)
        val propertyName = name
        if (scope == null || propertyName == null) return -1
        val declaration = this
        var count = 0
        scope.accept(
            object : KtTreeVisitorVoid() {
                override fun visitSimpleNameExpression(expression: KtSimpleNameExpression) {
                    super.visitSimpleNameExpression(expression)
                    val isOwnInitializer =
                        expression.getParentOfType<KtProperty>(strict = true) == declaration
                    if (!isOwnInitializer &&
                        expression.getReferencedName() == propertyName &&
                        expression.textOffset > declaration.textOffset
                    ) {
                        count++
                    }
                }
            },
        )
        return count
    }
}
