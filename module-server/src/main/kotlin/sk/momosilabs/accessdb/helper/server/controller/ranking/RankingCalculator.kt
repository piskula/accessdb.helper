package sk.momosilabs.accessdb.helper.server.controller.ranking

import sk.momosilabs.accessdb.helper.server.entity.Agreement
import sk.momosilabs.accessdb.helper.server.model.UserNode

fun UserNode.performCalculation() {
    val parentsById = this.getSortedListOfParents().associateBy { it.id }

    // ranking calculation process
    personalRanking = getScoreSumLife().plus(getScoreSumDeath())

    agreementsLife.propagateTo(parentsById) { parent, agreementLife ->
        parent.propagateLifeBonus(agreementLife)
    }
    agreementsDeath.propagateTo(parentsById) { parent, agreementDeath ->
        parent.propagateDeathBonus(agreementDeath)
    }
}

private fun List<Agreement>.propagateTo(parentsById: Map<Long, UserNode>, propFunc: (UserNode, Agreement) -> Unit) {
    forEach { agreement ->
        agreement.shareTo.forEach { shareTo ->
            // if user to share is located in parents, then perform propagation function
            parentsById[shareTo.shareToUserId]?.let { propFunc.invoke(it, agreement) }
        }
    }
}

private fun UserNode.propagateLifeBonus(agreement: Agreement) {
    bonusFromChildrenLife += agreement.score
    bonusFromChildrenLifeAgreementIds.add(agreement.id)
}

private fun UserNode.propagateDeathBonus(agreement: Agreement) {
    bonusFromChildrenDeath += agreement.score
    bonusFromChildrenDeathAgreementIds.add(agreement.id)
}
