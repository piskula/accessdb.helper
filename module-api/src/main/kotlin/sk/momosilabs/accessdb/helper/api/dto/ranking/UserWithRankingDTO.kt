package sk.momosilabs.accessdb.helper.api.dto.ranking

import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import java.math.BigDecimal

data class UserWithRankingDTO(
    val user: UserSimpleDTO,
    val level: Double,
    val levelName: String,
    val personalRanking: BigDecimal,
    val personalLife: BigDecimal,
    val personalDeath: BigDecimal,
    val bonusFromChildrenLife: BigDecimal,
    val bonusFromChildrenDeath: BigDecimal,
    val agreementsLifeAmount: Int,
    val agreementsDeathAmount: Int,
    val bonusAgreementsLifeAmount: Int,
    val bonusAgreementsDeathAmount: Int,
    val newClientsAmount: Int,
)
