package sk.momosilabs.accessdb.helper.server.controller.ranking

import sk.momosilabs.accessdb.helper.server.entity.Contract
import sk.momosilabs.accessdb.helper.server.model.UserNode
import java.math.BigDecimal

fun UserNode.performCalculation() {
    val parentsById = this.getSortedListOfParents().associateBy { it.id }

    // ranking calculation process
    personalRanking = getScoreSumLife().plus(getScoreSumNonLife())

    contractsLife.propagateTo(parentsById) { parent, contractLife ->
        parent.propagateLifeBonus(contractLife)
    }
    contractsNonLife.propagateTo(parentsById) { parent, contractNonLife ->
        parent.propagateNonLifeBonus(contractNonLife)
    }
}

private fun List<Contract>.propagateTo(parentsById: Map<Long, UserNode>, propFunc: (UserNode, Contract) -> Unit) {
    forEach { contract ->
        // TODO discuss this filter if correct
        // propagate to parent only if share is a non-zero value
        contract.shareTo.filter { it.percentageToShare.compareTo(BigDecimal.ZERO) != 0 }.forEach { shareTo ->
            // if user to share is located in parents, then perform propagation function
            parentsById[shareTo.shareToUserId]?.let { propFunc.invoke(it, contract) }
        }
    }
}

private fun UserNode.propagateLifeBonus(contract: Contract) {
    bonusFromChildrenLife += contract.score
    bonusFromChildrenLifeContracts.add(contract)
}

private fun UserNode.propagateNonLifeBonus(contract: Contract) {
    bonusFromChildrenNonLife += contract.score
    bonusFromChildrenNonLifeContracts.add(contract)
}
