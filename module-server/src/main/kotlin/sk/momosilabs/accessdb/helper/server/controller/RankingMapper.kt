package sk.momosilabs.accessdb.helper.server.controller

import sk.momosilabs.accessdb.helper.api.dto.RankingOutputDTO
import sk.momosilabs.accessdb.helper.api.dto.UserWithRankingDTO
import sk.momosilabs.accessdb.helper.server.model.UserNode

fun List<UserNode>.toDto() = RankingOutputDTO(
    rankingList = map {
        UserWithRankingDTO(
            userId = it.id,
            userFirstName = it.firstName,
            userLastName = it.lastName,
            personalRanking = it.personalRanking,
            bonusFromChildrenLife = it.bonusFromChildrenLife,
            bonusFromChildrenDeath = it.bonusFromChildrenDeath,
        )
    }
)
