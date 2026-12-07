package io.github.usefulness.customrules

import com.intellij.lang.ASTNode
import com.intellij.psi.impl.source.tree.LeafPsiElement
import io.github.ktlint.core.rule.engine.core.api.RuleId
import io.github.ktlint.core.rule.engine.core.api.RuleV2
import io.github.ktlint.core.rule.engine.core.api.isPartOfComment
import io.github.ktlint.core.rule.engine.core.api.isPartOfString
import io.github.ktlint.core.rule.engine.core.api.nextLeaf
import org.jetbrains.kotlin.psi.KtFunction
import org.jetbrains.kotlin.psi.KtPrimaryConstructor
import org.jetbrains.kotlin.psi.KtSecondaryConstructor

class NoNewLineBeforeReturnTypeRule : RuleV2(
    ruleId = RuleId("custom-ktlint-rules:no-newline-before-return-type"),
    about = About(),
) {

    override fun beforeVisitChildNodes(node: ASTNode) {
        if (
            node !is LeafPsiElement
            || !node.textMatches(":")
            || node.isPartOfComment
            || node.isPartOfString
        ) return

        if (
            node.parent !is KtFunction
            || node.parent is KtSecondaryConstructor
            || node.parent is KtPrimaryConstructor
        ) return

        val nextLeaf = node.nextLeaf
        if (nextLeaf?.textContains('\n') != true) return

        emit(nextLeaf.startOffset, "Unexpected new-line before return type definition.") {
            (nextLeaf as LeafPsiElement).rawReplaceWithText(" ")
        }
    }
}
