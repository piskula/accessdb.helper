package sk.momosilabs.accessdb.helper.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

interface RankingApi {

    @GetMapping("/api/ranking/calculate")
    fun calculateRanking()

}
