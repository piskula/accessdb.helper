package sk.momosilabs.accessdb.helper.server.controller.ranking

import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingOutputDTO
import sk.momosilabs.accessdb.helper.api.dto.ranking.UserWithRankingDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import sk.momosilabs.accessdb.helper.server.model.UserNode

fun List<UserNode>.toDto() = RankingOutputDTO(
    rankingList = map {
        UserWithRankingDTO(
            user = UserSimpleDTO(
                id = it.id,
                firstName = it.firstName,
                lastName = it.lastName,
                company = it.isCompany,
            ),
            level = it.level,
            levelName = it.levelName,
            personalRanking = it.personalRanking,
            personalLife = it.getScoreSumLife(),
            personalDeath = it.getScoreSumDeath(),
            bonusFromChildrenLife = it.bonusFromChildrenLife,
            bonusFromChildrenDeath = it.bonusFromChildrenDeath,
            agreementsLifeAmount = it.agreementsLife.size,
            agreementsDeathAmount = it.agreementsDeath.size,
            bonusAgreementsLifeAmount = it.bonusFromChildrenLifeAgreements.size,
            bonusAgreementsDeathAmount = it.bonusFromChildrenDeathAgreements.size,
        )
    }
)
