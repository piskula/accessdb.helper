package sk.momosilabs.accessdb.helper.server.controller.ranking

import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingOutputDTO
import sk.momosilabs.accessdb.helper.api.dto.ranking.UserWithRankingDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserLevelDTO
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
                level = UserLevelDTO.valueOf(it.level.name),
            ),
            personalRanking = it.personalRanking,
            personalLife = it.getScoreSumLife(),
            personalDeath = it.getScoreSumNonLife(),
            bonusFromChildrenLife = it.bonusFromChildrenLife,
            bonusFromChildrenDeath = it.bonusFromChildrenNonLife,
            agreementsLifeAmount = it.contractsLife.size,
            agreementsDeathAmount = it.contractsNonLife.size,
            bonusAgreementsLifeAmount = it.bonusFromChildrenLifeContracts.size,
            bonusAgreementsDeathAmount = it.bonusFromChildrenNonLifeContracts.size,
            newClientsAmount = it.clientIdsWithZeroPreviousContracts.size,
        )
    }
)
