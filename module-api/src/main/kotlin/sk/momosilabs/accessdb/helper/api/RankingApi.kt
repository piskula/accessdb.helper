package sk.momosilabs.accessdb.helper.api

import org.springframework.web.bind.annotation.GetMapping

interface RankingApi {

    companion object {
        private const val ENDPOINT = "/ranking"
    }

    @GetMapping(ENDPOINT)
    fun calculateRanking()

}
