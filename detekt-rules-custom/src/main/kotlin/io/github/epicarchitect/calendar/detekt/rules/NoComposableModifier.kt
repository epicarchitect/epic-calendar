package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtNamedFunction

class NoComposableModifier(config: Config) : Rule(
    config = config,
    description = "Composable Modifier extension functions cause unnecessary recomposition. " +
        "Use Modifier.Node or a standard modifier instead.",
) {
    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)
        val isModifierExtension = function.annotationEntries.any { it.shortName?.asString() == "Composable" } &&
            function.receiverTypeReference
                ?.text
                ?.removeSuffix("?")
                ?.substringAfterLast('.') == "Modifier"
        if (!isModifierExtension) return
        report(
            Finding(
                entity = Entity.from(function),
                message = "Composable Modifier extension functions are not allowed. " +
                    "Use Modifier.Node or a standard modifier instead.",
            ),
        )
    }
}
