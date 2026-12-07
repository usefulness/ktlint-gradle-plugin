package io.github.usefulness.support

import io.github.ktlint.core.cli.ruleset.core.api.RuleSetV2Provider
import io.github.ktlint.core.rule.engine.core.api.RuleSetId
import io.github.ktlint.core.rule.engine.core.api.RuleV2Provider
import java.util.ServiceLoader

internal fun resolveRuleProviders(providers: Iterable<RuleSetV2Provider>): Set<RuleV2Provider> = providers
    .asSequence()
    .sortedBy { if (it.id == RuleSetId.STANDARD) 0 else 1 }
    .flatMap(RuleSetV2Provider::getRuleProviders)
    .toSet()

// statically resolve providers from plugin classpath. ServiceLoader#load alone resolves classes lazily which fails when run in parallel
internal val defaultRuleSetProviders: List<RuleSetV2Provider> =
    ServiceLoader.load(RuleSetV2Provider::class.java).toList()

internal fun checkNoKtlint1RuleSets() {
    val legacyRuleSets = RuleSetV2Provider::class.java.classLoader
        .getResources("META-INF/services/com.pinterest.ktlint.cli.ruleset.core.api.RuleSetProviderV3")
        .toList()
    if (legacyRuleSets.isEmpty()) return

    val sources = legacyRuleSets.joinToString { url -> url.path.substringBefore("!/").substringAfterLast('/') }
    throw PluginError.LintingError(
        "Found rule sets built for ktlint 1.x ($sources). Rules compiled against ktlint 1.x never report violations on ktlint 2.x. " +
            "Upgrade them to a version built against ktlint 2.x (RuleSetV2Provider) or remove them from the `ktlintRuleSet` configuration",
    )
}
