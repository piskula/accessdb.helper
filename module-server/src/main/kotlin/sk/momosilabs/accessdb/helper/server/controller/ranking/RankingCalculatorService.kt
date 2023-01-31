package sk.momosilabs.accessdb.helper.server.controller.ranking

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingInputDTO
import sk.momosilabs.accessdb.helper.server.entity.*
import sk.momosilabs.accessdb.helper.server.model.UserNode
import sk.momosilabs.accessdb.helper.server.persistence.GetAgreements
import sk.momosilabs.accessdb.helper.server.persistence.GetUserDividers
import sk.momosilabs.accessdb.helper.server.persistence.GetUserRelations
import sk.momosilabs.accessdb.helper.server.utils.exception.ApplicationExceptionEnum.CircularDependencyWithinStructure
import sk.momosilabs.accessdb.helper.server.utils.exception.ApplicationExceptionEnum.DividerNotFound
import sk.momosilabs.accessdb.helper.server.utils.exception.ApplicationExceptionEnum.NoRootRelations

@Service
class RankingCalculatorService(
        private val getUserRelations: GetUserRelations,
        private val getUserDividers: GetUserDividers,
        private val getContracts: GetAgreements,
) {

    companion object {
        private val logger = LoggerFactory.getLogger(RankingCalculatorService::class.java)
    }

    fun calculateRanking(input: RankingInputDTO): List<UserNode> {
        logger.info("calculateRanking triggered")

        val relationsByUserId = getUserRelations.retrieveAll().groupBy { it.adopter.id }
        val rootUser = buildTree(relationsByUserId, rootId = input.userId)

        val contracts = getContracts.getBetween(start = input.startDate, end = input.endDate)
        fillDividersIntoContracts(
            contracts = contracts,
            dividers = getUserDividers.retrieveAll(input.startDate, input.endDate),
            onlyConsistentData = input.onlyConsistentData,
        )
        val contractsByUserId = contracts.groupBy { it.userId }

        val allUsersCollection = getAllUserNodesRecursively(rootUser).toMutableList()
        allUsersCollection.forEach {
            it.setContracts(contracts = contractsByUserId[it.id] ?: emptyList())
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
        return allUsersCollection
            .filter { it.isResultWiseImportant() }
            .filter { it.level.isNotJunior() }
            .sortedByDescending { it.personalRanking }
    }


    private fun buildTree(relationsByUserId: Map<Long, List<UserRelation>>, rootId: Long): UserNode {
        val rootRelations = relationsByUserId[rootId] ?: throw NoRootRelations.build(
            detailMessage = "For selected root User ID $rootId there are no relations about him adopting someone. Does he have a structure really? \uD83E\uDD14"
        )
        return buildTreeRecursively(
            allRelations = relationsByUserId,
            currentNode = rootRelations.first().adopter.generateNode(null),
            processedIds = mutableSetOf(),
        )
    }

    private fun buildTreeRecursively(
            allRelations: Map<Long, List<UserRelation>>,
            currentNode: UserNode,
            processedIds: MutableSet<Long>,
    ): UserNode {
        // detect circular dependency, so that will cause infinite loop
        if (processedIds.contains(currentNode.id)) {
            throw CircularDependencyWithinStructure.build()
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
        treeDepth = parent?.treeDepth?.plus(1) ?: 0,
        parent = parent,
        isCompany = isCompany,
    )

    private fun fillDividersIntoContracts(
        contracts: Collection<Contract>,
        dividers: Collection<UserShareTo>,
        onlyConsistentData: Boolean,
    ) {
        val dividersById = dividers.groupBy { it.id }.toMutableMap()

        val missingDividersIds = contracts.mapTo(HashSet()) { it.dividerId }
                .minus(dividersById.keys)

        if (missingDividersIds.isNotEmpty()) {
            logger.error("There are dividers, that were not found: $missingDividersIds")
            if (!onlyConsistentData) {
                dividersById.putAll(
                    getUserDividers.retrieveSpecific(missingDividersIds).groupBy { it.id }
                )
            }
        }

        // fill dividers info into every contract
        contracts.forEach { ctr ->
            ctr.shareTo = dividersById[ctr.dividerId]?.map {
                AgreementShare(
                        percentageToShare = if (ctr.isLife) it.sharePercentageLife else it.sharePercentageNonLife,
                        shareToUserId = it.shareToId,
                )
            } ?: throw DividerNotFound.build(
                detailMessages = listOf(
                    "Divider ID ${ctr.dividerId} has not been found (in specified timespan) for Contract ID ${ctr.id}.",
                    "Maybe data are inconsistent and bonus dividers for user changed? \uD83E\uDD14",
                )
            )
        }

    }

    private fun UserNode.deleteFromParent() {
        parent?.children?.removeIf { it.id == this.id }
    }

    private fun UserNode.isEmpty() =
            children.isEmpty() && contractsLife.isEmpty() && contractsNonLife.isEmpty() && parent != null

}
