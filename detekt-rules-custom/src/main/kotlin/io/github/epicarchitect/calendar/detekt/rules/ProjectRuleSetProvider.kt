package io.github.epicarchitect.calendar.detekt.rules

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

class ProjectRuleSetProvider : RuleSetProvider {
    override val ruleSetId = RuleSetId("Custom")

    override fun instance(): RuleSet = RuleSet(
        id = ruleSetId,
        rules = listOf(
            ::NoComposableModifier,
            ::NoResultAsErrorContract,
            ::NoCallProxy,
            ::NoSingleUseAlias,
            ::NoDeviceChecks,
            ::NamedSupertypeArguments,
        ),
    )
}
