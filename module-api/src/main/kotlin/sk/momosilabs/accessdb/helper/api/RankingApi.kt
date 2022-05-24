package sk.momosilabs.accessdb.helper.api

import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingInputDTO
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingOutputDTO

@Api("User Ranking Calculator")
interface RankingApi {

    companion object {
        private const val ENDPOINT = "/api/ranking"
    }

    @ApiOperation("Perform calculation for given time period and returns result")
    @PostMapping(ENDPOINT, consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun calculateRanking(@RequestBody input: RankingInputDTO): RankingOutputDTO

}
