package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtQualifiedExpression
import org.jetbrains.kotlin.psi.KtReturnExpression
import org.jetbrains.kotlin.psi.KtSafeQualifiedExpression
import org.jetbrains.kotlin.psi.KtThisExpression

class NoCallProxy(config: Config) : Rule(
    config = config,
    description = "A function whose whole body calls another entity is a proxy layer. " +
        "Inline the call or add behavior.",
) {
    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        val call = function.proxyCall() ?: return
        report(
            Finding(
                entity = Entity.from(function),
                message = "Function '${function.name}' only delegates to '${call.calleeExpression?.text}'. " +
                    "Inline the call or add behavior.",
            ),
        )
    }

    private fun KtNamedFunction.canBeProxy(): Boolean = name != null &&
        !hasModifier(KtTokens.OVERRIDE_KEYWORD) &&
        !hasModifier(KtTokens.OPERATOR_KEYWORD) &&
        !hasModifier(KtTokens.ACTUAL_KEYWORD) &&
        annotationEntries.none { it.shortName?.asString() in ignoredAnnotations }

    private fun KtNamedFunction.proxyCall(): KtCallExpression? = bodyExpression
        ?.singleCall()
        ?.takeIf { canBeProxy() && passesArguments(it) }

    private fun KtExpression.singleCall(): KtCallExpression? = when (this) {
        is KtBlockExpression -> statements.singleOrNull()?.singleCall()
        is KtReturnExpression -> returnedExpression?.singleCall()
        is KtParenthesizedExpression -> expression?.singleCall()
        is KtDotQualifiedExpression -> (selectorExpression as? KtCallExpression)?.takeIf { it.isBodyCall() }
        is KtSafeQualifiedExpression -> (selectorExpression as? KtCallExpression)?.takeIf { it.isBodyCall() }
        is KtCallExpression -> takeIf { it.isBodyCall() }
        else -> null
    }

    private fun KtCallExpression.isBodyCall(): Boolean = calleeExpression?.text?.firstOrNull()?.isUpperCase() != true

    private fun KtExpression.isSimpleReference(): Boolean = when (this) {
        is KtNameReferenceExpression -> true

        is KtThisExpression -> true

        is KtDotQualifiedExpression ->
            selectorExpression is KtNameReferenceExpression &&
                receiverExpression.isSimpleReference()

        is KtParenthesizedExpression -> expression?.isSimpleReference() == true

        else -> false
    }

    private fun KtNamedFunction.passesArguments(call: KtCallExpression): Boolean {
        val receiver = (call.parent as? KtQualifiedExpression)
            ?.takeIf { it.selectorExpression == call }
            ?.receiverExpression
        val calleeName = call.calleeExpression?.text
        val parameterNames = valueParameters.mapNotNull { it.name }.toSet()
        val argumentNames = call.valueArguments.mapNotNull { argument ->
            val expression = argument.getArgumentExpression()
            (expression as? KtNameReferenceExpression)?.getReferencedName()
        }
        val delegatesToSameName = calleeName == name && (receiver == null || receiver.text == "this")
        return call.lambdaArguments.isEmpty() &&
            call.typeArgumentList == null &&
            (receiver == null || receiver.isSimpleReference()) &&
            !delegatesToSameName &&
            argumentNames.size == call.valueArguments.size &&
            argumentNames.toSet() == parameterNames
    }

    private companion object {
        private val ignoredAnnotations = setOf(
            "Composable",
            "Preview",
            "ColumnTypeConverter",
        )
    }
}
