package sk.momosilabs.accessdb.helper.server.model

import sk.momosilabs.accessdb.helper.server.entity.Agreement
import java.math.BigDecimal

data class UserNode(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val isCompany: Boolean,
    val level: Double,
    val levelName: String,

        // structure
    val treeDepth: Int,
    val parent: UserNode? = null,
    val children: MutableSet<UserNode> = mutableSetOf(),

        // data for calculation
    var agreementsLife: List<Agreement> = emptyList(),
    var agreementsDeath: List<Agreement> = emptyList(),

        // ranking fields
    var personalRanking: BigDecimal = BigDecimal.ZERO,
    var bonusFromChildrenLife: BigDecimal = BigDecimal.ZERO,
    val bonusFromChildrenLifeAgreements: MutableList<Agreement> = mutableListOf(),
    var bonusFromChildrenDeath: BigDecimal = BigDecimal.ZERO,
    val bonusFromChildrenDeathAgreements: MutableList<Agreement> = mutableListOf(),
) {
    override fun equals(other: Any?) = other is UserNode && id == other.id

    override fun hashCode() = id.hashCode()

    override fun toString() = "ID=$id ($firstName $lastName) lvl=$level"

    fun setAgreements(agreements: Collection<Agreement>) {
        val byIsLife = agreements.groupBy { it.isLife }
        this.agreementsLife = byIsLife.getOrDefault(true, emptyList())
        this.agreementsDeath = byIsLife.getOrDefault(false, emptyList())
    }

    fun getScoreSumLife() = agreementsLife.sumOf { it.score }
    fun getScoreSumDeath() = agreementsDeath.sumOf { it.score }

    fun isLeaf() = children.isEmpty()

    fun getSortedListOfParents() = getSortedListOfParentsWithMyself().drop(1 /* drop first = ignore myself */)

    private fun getSortedListOfParentsWithMyself(): List<UserNode> =
        if (parent == null)
            listOf(this)
        else
            listOf(this).plus(parent.getSortedListOfParentsWithMyself())

    fun isResultWiseEmpty() = agreementsLife.isEmpty() && agreementsDeath.isEmpty()
        && bonusFromChildrenLifeAgreements.isEmpty() && bonusFromChildrenDeathAgreements.isEmpty()

}
