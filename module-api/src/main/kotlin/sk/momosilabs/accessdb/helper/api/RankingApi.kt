package sk.momosilabs.accessdb.helper.api

import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import org.springframework.core.io.ByteArrayResource
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingOutputDTO
import java.time.LocalDate

@Api("User Ranking Calculator")
interface RankingApi {

    companion object {
        private const val ENDPOINT = "/api/ranking"
    }

    @ApiOperation("Perform calculation for given time period and returns result")
    @GetMapping(ENDPOINT)
    fun calculateRanking(
        @RequestParam userId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate,
        @RequestParam(defaultValue = "true") onlyConsistentData: Boolean,
    ): RankingOutputDTO

    @ApiOperation("Perform calculation for given time period and store results in Excel sheet")
    @GetMapping("$ENDPOINT/excel", produces = [MediaType.APPLICATION_OCTET_STREAM_VALUE])
    fun calculateRankingToExcel(
        @RequestParam userId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate,
        @RequestParam(defaultValue = "true") onlyConsistentData: Boolean,
    ): ResponseEntity<ByteArrayResource>

    @ApiOperation("Perform calculation for given time period and store results in Access temporary table")
    @PostMapping("$ENDPOINT/access")
    fun calculateRankingAndSaveToAccess(
        @RequestParam userId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate,
        @RequestParam(defaultValue = "true") onlyConsistentData: Boolean,
    )

}
