package sk.momosilabs.accessdb.helper.api

import org.springframework.web.bind.annotation.GetMapping

interface RankingApi {

    @GetMapping("/api/ranking/calculate")
    fun calculateRanking()

}
