package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtSimpleNameExpression

class NoDeviceChecks(config: Config) : Rule(
    config = config,
    description = "Adapt to the app window, not the device: no isTablet/isLandscape, orientation constants, " +
        "LocalConfiguration, raw screen sizes or Build model checks. Use WindowSizeClass.",
) {
    override fun visitNamedDeclaration(declaration: KtNamedDeclaration) {
        super.visitNamedDeclaration(declaration)
        val name = declaration.name ?: return
        if (name !in forbiddenNames) return
        report(Finding(entity = Entity.from(declaration), message = message(name)))
    }

    override fun visitSimpleNameExpression(expression: KtSimpleNameExpression) {
        super.visitSimpleNameExpression(expression)
        val name = expression.getReferencedName()
        if (name !in forbiddenNames) return
        report(Finding(entity = Entity.from(expression), message = message(name)))
    }

    override fun visitDotQualifiedExpression(expression: KtDotQualifiedExpression) {
        super.visitDotQualifiedExpression(expression)
        val field = (expression.selectorExpression as? KtNameReferenceExpression)
            ?.getReferencedName()
        val receiver = expression.receiverExpression.text
        if (field !in buildFields || (receiver != "Build" && !receiver.endsWith(".Build"))) return
        report(Finding(entity = Entity.from(expression), message = message("Build.$field")))
    }

    private fun message(name: String): String =
        "Device-specific check '$name' is not allowed. Use WindowSizeClass or Material 3 Adaptive."

    private companion object {
        private val forbiddenNames = setOf(
            "isTablet",
            "isLandscape",
            "isPortrait",
            "LocalConfiguration",
            "screenWidthDp",
            "screenHeightDp",
            "smallestScreenWidthDp",
            "ORIENTATION_LANDSCAPE",
            "ORIENTATION_PORTRAIT",
        )

        private val buildFields = setOf(
            "MODEL",
            "DEVICE",
            "MANUFACTURER",
            "BRAND",
            "PRODUCT",
            "HARDWARE",
        )
    }
}
