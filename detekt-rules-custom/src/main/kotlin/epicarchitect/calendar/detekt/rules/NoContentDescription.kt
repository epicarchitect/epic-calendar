package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtProperty

class NoContentDescription(config: Config) : Rule(
    config = config,
    description = "TalkBack is not supported: controls are labeled by visible text. " +
        "Do not add contentDescription to own APIs and pass null to standard icons.",
) {
    override fun visitParameter(parameter: KtParameter) {
        super.visitParameter(parameter)
        if (parameter.name != "contentDescription") return
        report(Finding(entity = Entity.from(parameter), message = Message))
    }

    override fun visitProperty(property: KtProperty) {
        super.visitProperty(property)
        if (property.name != "contentDescription") return
        if (property.parent is KtBlockExpression) return
        report(Finding(entity = Entity.from(property), message = Message))
    }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        expression.valueArguments.forEach { argument ->
            if (argument.getArgumentName()?.asName?.asString() != "contentDescription") {
                return@forEach
            }
            if (argument.getArgumentExpression()?.text == "null") return@forEach
            report(Finding(entity = Entity.from(argument), message = Message))
        }
    }

    private companion object {
        private const val Message =
            "contentDescription is not allowed: use visible text instead and pass null to standard icons."
    }
}
