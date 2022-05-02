package sk.momosilabs.accessdb.helper.controller

import sk.momosilabs.accessdb.helper.model.UserNode

fun UserNode.performCalculation() {
    personalRanking = getScoreSumLife().plus(getScoreSumDeath())
    val parentsById = this.getSortedListOfParentsWithMyself().drop(1 /* drop first = ignore myself */)
            .filter { it.level > 4 }
            .associateBy { it.id }

    agreementsLife.forEach { agreement ->
        agreement.shareTo.forEach { userToShare ->
            val user = parentsById[userToShare.shareToUserId]

            if (user != null) {
                user.bonusFromChildren += agreement.score
                user.bonusFromChildrenCounter++
            }
        }
    }

}
