package sk.momosilabs.accessdb.helper.server.controller.ranking

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.RankingApi
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingInputDTO
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingOutputDTO
import sk.momosilabs.accessdb.helper.server.entity.*
import sk.momosilabs.accessdb.helper.server.model.UserNode
import sk.momosilabs.accessdb.helper.server.persistence.GetAgreements
import sk.momosilabs.accessdb.helper.server.persistence.GetUserDividers
import sk.momosilabs.accessdb.helper.server.persistence.GetUserRelations

@RestController
class RankingController(
        private val getUserRelations: GetUserRelations,
        private val getUserDividers: GetUserDividers,
        private val getAgreements: GetAgreements,
) : RankingApi {

    companion object {
        private val logger = LoggerFactory.getLogger(RankingController::class.java)
    }

    override fun calculateRanking(input: RankingInputDTO): RankingOutputDTO {
        logger.info("calculateRanking triggered")

        val relationsByUserId = getUserRelations.retrieveAll().groupBy { it.adopter.id }
        val rootUser = buildTree(relationsByUserId, rootId = input.userId)

        val agreements = getAgreements.getBetween(start = input.startDate, end = input.endDate)
        fillDividersIntoAgreements(
                agreements = agreements,
                dividers = getUserDividers.retrieveAll(input.startDate, input.endDate),
        )
        val agreementsByUserId = agreements.groupBy { it.userId }

        val allUsersCollection = getAllUserNodesRecursively(rootUser).toMutableList()
        allUsersCollection.forEach {
            it.setAgreements(agreements = agreementsByUserId[it.id] ?: emptyList())
        }

        // remove empty leaves (empty s.r.o. companies, at least 1 iteration over leaves)
        allUsersCollection.filter { it.isLeaf() }.forEach { node ->
            if (node.isEmpty()) {
                node.deleteFromParent()
                allUsersCollection.removeIf { it.id == node.id }
            }
        }

        val byDepthSorted = allUsersCollection.groupBy { it.treeDepth }
                .toSortedMap(compareByDescending { it })

        // perform calculation from bottom
        byDepthSorted.forEach { (_, usersWithinThisLevel) ->
            usersWithinThisLevel.forEach { user -> user.performCalculation() }
        }

        logger.info("calculateRanking finished")
        return allUsersCollection.filter { !it.isResultWiseEmpty() }.sortedByDescending { it.personalRanking }.toDto()
    }


    private fun buildTree(relationsByUserId: Map<Long, List<UserRelation>>, rootId: Long) =
        buildTreeRecursively(
                allRelations = relationsByUserId,
                currentNode = relationsByUserId[rootId]!!.first().adopter.generateNode(null),
                processedIds = mutableSetOf(),
        )

    private fun buildTreeRecursively(
            allRelations: Map<Long, List<UserRelation>>,
            currentNode: UserNode,
            processedIds: MutableSet<Long>,
    ): UserNode {
        // detect circular dependency, so that will cause infinite loop
        if (processedIds.contains(currentNode.id)) {
            logger.error("duplication for ${currentNode.id}")
            throw Exception("There is an infinite loop within the structure.")
        } else {
            processedIds.add(currentNode.id)
        }

        // process all children
        val children = allRelations.getOrDefault(currentNode.id, emptyList())
                .filter { it.userAdopted.id != currentNode.id } // ignore situations where company has itself as children (infinite loop)
                .map {
                    buildTreeRecursively(
                            allRelations,
                            it.userAdopted.generateNode(parent = currentNode),
                            processedIds,
                    )
                }

        // add processed children to User (their parent)
        currentNode.children.addAll(children)
        return currentNode
    }

    private fun getAllUserNodesRecursively(rootNode: UserNode): List<UserNode> {
        return listOf(rootNode).plus(
                rootNode.children.map { getAllUserNodesRecursively(it) }.flatten()
        )
    }

    private fun User.generateNode(parent: UserNode?) = UserNode(
            id = id,
            firstName = firstName,
            lastName = lastName,
            level = level,
            levelName = levelName,
            treeDepth = parent?.treeDepth?.plus(1) ?: 0,
            parent = parent,
            isCompany = isCompany,
    )

    private fun fillDividersIntoAgreements(
            agreements: Collection<Agreement>,
            dividers: Collection<UserShareTo>,
    ) {
        val dividersById = dividers.groupBy { it.id }

        val missingDividersIds = agreements.mapTo(HashSet()) { it.dividerId }
                .minus(dividers.mapTo(HashSet()) { it.id })
        if (missingDividersIds.isNotEmpty())
            logger.error("There are dividers, that were not found within this time scope: $missingDividersIds")

        // fill dividers info into every agreement
        agreements.forEach { agr ->
            agr.shareTo = dividersById[agr.dividerId]?.map {
                AgreementShare(
                        percentageToShare = if (agr.isLife) it.sharePercentageLife else it.sharePercentageDeath,
                        shareToUserId = it.shareToId,
                )
            } ?: throw Exception("There is no valid divider [divider id = ${agr.dividerId}] in time for agreement [agreement id = ${agr.id} from ${agr.dateOfAgreement}]")
        }

    }

    private fun UserNode.deleteFromParent() {
        parent?.children?.removeIf { it.id == this.id }
    }

    private fun UserNode.isEmpty() =
            children.isEmpty() && agreementsLife.isEmpty() && agreementsDeath.isEmpty() && parent != null

}
