package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtSuperTypeCallEntry

class NamedSupertypeArguments(config: Config) : Rule(
    config = config,
    description = "Supertype constructor calls with more than one argument must use named arguments.",
) {
    override fun visitSuperTypeCallEntry(entry: KtSuperTypeCallEntry) {
        super.visitSuperTypeCallEntry(entry)
        if (entry.valueArguments.size <= 1) return
        if (entry.valueArguments.all { it.getArgumentName() != null }) return
        report(
            Finding(
                entity = Entity.from(entry),
                message = "Supertype constructor arguments must be named.",
            ),
        )
    }
}
