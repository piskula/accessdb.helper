package sk.momosilabs.accessdb.helper.server.controller

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.RankingApi
import sk.momosilabs.accessdb.helper.api.dto.RankingInputDTO
import sk.momosilabs.accessdb.helper.api.dto.RankingOutputDTO
import sk.momosilabs.accessdb.helper.api.dto.UserWithRankingDTO
import sk.momosilabs.accessdb.helper.server.entity.*
import sk.momosilabs.accessdb.helper.server.model.UserNode
import sk.momosilabs.accessdb.helper.server.persistence.GetAgreements
import sk.momosilabs.accessdb.helper.server.persistence.GetUserDividers
import sk.momosilabs.accessdb.helper.server.persistence.GetUserRelations
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.firstDayOfMonth
import java.time.temporal.TemporalAdjusters.lastDayOfMonth

@RestController
class RankingController(
        private val getUserRelations: GetUserRelations,
        private val getUserDividers: GetUserDividers,
        private val getAgreements: GetAgreements,
) : RankingApi {

    companion object {
        private val logger = LoggerFactory.getLogger(RankingController::class.java)

        private const val ROOT_ID = 31L
        private const val YEAR = 2022
        private const val MONTH_START = 3
        private const val MONTH_END = 3

        private fun atStartOf(year: Int, month: Int): LocalDate {
            return LocalDate.of(year, month, 1).with(firstDayOfMonth())
        }
        private fun atEndOf(year: Int, month: Int): LocalDate {
            return LocalDate.of(year, month, 1).with(lastDayOfMonth())
        }
    }

    override fun calculateRanking(input: RankingInputDTO): RankingOutputDTO {
        logger.info("calculateRanking triggered")
        val start = atStartOf(YEAR, MONTH_START)
        val end = atEndOf(YEAR, MONTH_END)

        val relationsByUserId = getUserRelations.retrieveAll().groupBy { it.adopter.id }
        val rootUser = buildTree(relationsByUserId, rootId = ROOT_ID)

        val agreements = getAgreements.getBetween(start = start, end = end)
        fillDividersIntoAgreements(
                agreements = agreements,
                dividers = getUserDividers.retrieveAll(start, end),
        )
        val agreementsByUserId = agreements.groupBy { it.userId }

        val allUsersCollection = getAllUserNodesRecursively(rootUser).toMutableList()
        allUsersCollection.forEach {
            it.setAgreements(agreements = agreementsByUserId[it.id] ?: emptyList())
        }

        // remove empty leaves (empty s.r.o. companies)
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
        allUsersCollection.printTopN(25)

        return RankingOutputDTO(
            rankingList = allUsersCollection.sortedBy { it.personalRanking }.asReversed().map {
                UserWithRankingDTO(
                    userId = it.id,
                    userFirstName = it.firstName,
                    userLastName = it.lastName,
                    personalRanking = it.personalRanking,
                    bonusFromChildrenLife = it.bonusFromChildrenLife,
                    bonusFromChildrenDeath = it.bonusFromChildrenDeath,
                )
            },
        )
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
            treeDepth = parent?.treeDepth?.plus(1) ?: 0,
            parent = parent,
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
            agr.shareTo = dividersById[agr.dividerId]!!.map {
                AgreementShare(
                        percentageToShare = if (agr.isLife) it.sharePercentageLife else it.sharePercentageDeath,
                        shareToUserId = it.shareToId,
                )
            }
        }

    }

    private fun UserNode.deleteFromParent() {
        parent?.children?.removeIf { it.id == this.id }
    }

    private fun UserNode.isEmpty() =
            children.isEmpty() && agreementsLife.isEmpty() && agreementsDeath.isEmpty() && parent != null

    private fun List<UserNode>.printTopN(topN: Int) = sortedBy { it.personalRanking }.asReversed()
        .take(topN)
        .forEachIndexed { index, it -> System.out.println(
            "${index + 1} ${it.lastName} ${it.firstName} (ID ${it.id}),\n" +
                    "    OV=${it.personalRanking}, " +
                    "life=${it.getScoreSumLife()} (${it.agreementsLife.size}), " +
                    "death=${it.getScoreSumDeath()} (${it.agreementsDeath.size}),\n" +
                    "      GroupLife=${it.bonusFromChildrenLife} (${it.bonusFromChildrenLifeAgreementIds.size}), " +
                    "GroupDeath=${it.bonusFromChildrenDeath} (${it.bonusFromChildrenDeathAgreementIds.size}),"
        ) }

}
