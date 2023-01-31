package sk.momosilabs.accessdb.helper.server.controller.ranking

import sk.momosilabs.accessdb.helper.server.entity.Contract
import sk.momosilabs.accessdb.helper.server.entity.UserLevel
import sk.momosilabs.accessdb.helper.server.model.UserNode
import java.math.BigDecimal

fun UserNode.performCalculation() {

    // we sum up personal in all cases
    personalRanking = getScoreSumLife().plus(getScoreSumNonLife())

    if (level.isJunior() && parent != null) {
        // we move their contracts to parent directly
        parent.contractsLife = parent.contractsLife.plus(contractsLife)
        parent.contractsNonLife = parent.contractsNonLife.plus(contractsNonLife)
    } else {
        // we propagate bonuses to parents
        val parentsById = this.getSortedListOfParents().associateBy { it.id }

        contractsLife.propagateTo(parentsById) { parent, contractLife ->
            if (parent.level.position > this.level.position && parent.level.position >= UserLevel.Manager.position)
                parent.propagateLifeBonus(contractLife)
        }
        contractsNonLife.propagateTo(parentsById) { parent, contractNonLife ->
            if (parent.level.position > this.level.position && parent.level.position >= UserLevel.Manager.position)
                parent.propagateNonLifeBonus(contractNonLife)
        }
    }
}

private fun List<Contract>.propagateTo(parentsById: Map<Long, UserNode>, propFunc: (UserNode, Contract) -> Unit) {
    forEach { contract ->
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
