package sk.momosilabs.accessdb.helper.server.model

import sk.momosilabs.accessdb.helper.server.entity.Contract
import sk.momosilabs.accessdb.helper.server.entity.UserLevel
import java.math.BigDecimal

data class UserNode(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val isCompany: Boolean,
    val level: UserLevel,

        // structure
    val treeDepth: Int,
    val parent: UserNode? = null,
    val children: MutableSet<UserNode> = mutableSetOf(),

        // data for calculation
    var contractsLife: List<Contract> = emptyList(),
    var contractsNonLife: List<Contract> = emptyList(),
    var clientIdsWithZeroPreviousContracts: MutableSet<Long> = mutableSetOf(),

        // ranking fields
    var personalRanking: BigDecimal = BigDecimal.ZERO,
    var bonusFromChildrenLife: BigDecimal = BigDecimal.ZERO,
    val bonusFromChildrenLifeContracts: MutableList<Contract> = mutableListOf(),
    var bonusFromChildrenNonLife: BigDecimal = BigDecimal.ZERO,
    val bonusFromChildrenNonLifeContracts: MutableList<Contract> = mutableListOf(),
) {
    override fun equals(other: Any?) = other is UserNode && id == other.id

    override fun hashCode() = id.hashCode()

    override fun toString() = "ID=$id ($firstName $lastName) lvl=$level"

    fun setContracts(contracts: Collection<Contract>) {
        val byIsLife = contracts.groupBy { it.isLife }
        this.contractsLife = byIsLife.getOrDefault(true, emptyList())
        this.contractsNonLife = byIsLife.getOrDefault(false, emptyList())
        this.clientIdsWithZeroPreviousContracts.addAll(
            contracts.filter { it.contractsCountBeforeThisPeriod == 0 }.mapTo(HashSet()) { it.clientId }
        )
    }

    fun getScoreSumLife() = contractsLife.sumOf { it.score }
    fun getScoreSumNonLife() = contractsNonLife.sumOf { it.score }

    fun isLeaf() = children.isEmpty()

    fun getSortedListOfParents() = getSortedListOfParentsWithMyself().drop(1 /* drop first = ignore myself */)

    private fun getSortedListOfParentsWithMyself(): List<UserNode> =
        if (parent == null)
            listOf(this)
        else
            listOf(this).plus(parent.getSortedListOfParentsWithMyself())

    fun isResultWiseEmpty() = contractsLife.isEmpty() && contractsNonLife.isEmpty()
        && bonusFromChildrenLifeContracts.isEmpty() && bonusFromChildrenNonLifeContracts.isEmpty()

    fun isResultWiseImportant() = !isResultWiseEmpty()

}
