package epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotated
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtConstructor
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

class NoDefaultArguments(config: Config) : Rule(
    config = config,
    description = "Default arguments hide dependencies and behavior. Pass values explicitly; " +
        "Compose UI components and serialization models keep their contract defaults.",
) {
    override fun visitParameter(parameter: KtParameter) {
        super.visitParameter(parameter)
        if (!parameter.hasDefaultValue()) return
        if (parameter.isContractDefault()) return
        report(
            Finding(
                entity = Entity.from(parameter),
                message = "Default argument is not allowed. Pass the value explicitly from the caller.",
            ),
        )
    }

    private fun KtParameter.isContractDefault(): Boolean = when (val owner = parent?.parent) {
        is KtNamedFunction ->
            owner.hasModifier(KtTokens.OVERRIDE_KEYWORD) ||
                owner.hasAnnotation("Composable")

        is KtConstructor<*> -> owner.isContractConstructor()

        else -> false
    }

    private fun KtConstructor<*>.isContractConstructor(): Boolean {
        val owner = getParentOfType<KtClassOrObject>(strict = true) as? KtClass ?: return false
        return owner.isAnnotation() || owner.hasAnnotation("Serializable")
    }

    private fun KtAnnotated.hasAnnotation(name: String): Boolean =
        annotationEntries.any { it.shortName?.asString() == name }
}
