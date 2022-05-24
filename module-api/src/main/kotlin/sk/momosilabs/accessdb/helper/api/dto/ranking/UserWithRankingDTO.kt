package sk.momosilabs.accessdb.helper.api.dto.ranking

import java.math.BigDecimal

data class UserWithRankingDTO(
    val userId: Long,
    val userFirstName: String,
    val userLastName: String,
    val personalRanking: BigDecimal,
    val bonusFromChildrenLife: BigDecimal,
    val bonusFromChildrenDeath: BigDecimal,
)
