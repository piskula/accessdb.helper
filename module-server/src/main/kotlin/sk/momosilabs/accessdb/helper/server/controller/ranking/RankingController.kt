package sk.momosilabs.accessdb.helper.server.controller.ranking

import org.slf4j.LoggerFactory
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.RankingApi
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingInputDTO
import java.time.LocalDate

@RestController
class RankingController(
    private val rankingCalculatorService: RankingCalculatorService,
    private val rankingExcelExportService: RankingExcelExportService,
) : RankingApi {

    companion object {
        private val logger = LoggerFactory.getLogger(RankingController::class.java)
    }

    override fun calculateRanking(input: RankingInputDTO) =
        rankingCalculatorService.calculateRanking(input).toDto()

    override fun calculateRankingToExcel(
        userId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): ResponseEntity<ByteArrayResource> =
        rankingExcelExportService.createExcelFrom(
            rankingResult = rankingCalculatorService.calculateRanking(
                RankingInputDTO(userId = userId, startDate = startDate, endDate = endDate)
            ),
            userName = "CPM Associates s.r.o.",
        )

}
