package sk.momosilabs.accessdb.helper.api

import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import org.springframework.web.bind.annotation.GetMapping

@Api("User Ranking Calculator")
interface RankingApi {

    companion object {
        private const val ENDPOINT = "/api/ranking"
    }

    @ApiOperation("Perform calculation for given time period and returns result")
    @GetMapping(ENDPOINT)
    fun calculateRanking()

}
