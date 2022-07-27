package sk.momosilabs.accessdb.helper.server.controller.ranking

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.RankingApi
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingInputDTO
import sk.momosilabs.accessdb.helper.server.persistence.UpdateRankingList
import java.time.LocalDate

@RestController
class RankingController(
    private val rankingCalculatorService: RankingCalculatorService,
    private val rankingExcelExportService: RankingExcelExportService,
    private val updateRankingList: UpdateRankingList,
) : RankingApi {

    companion object {
        private val logger = LoggerFactory.getLogger(RankingController::class.java)
    }

    override fun calculateRanking(userId: Long, startDate: LocalDate, endDate: LocalDate, onlyConsistentData: Boolean) =
        rankingCalculatorService.calculateRanking(
            RankingInputDTO(userId = userId, startDate = startDate, endDate = endDate, onlyConsistentData = onlyConsistentData)
        ).toDto()

    override fun calculateRankingToExcel(userId: Long, startDate: LocalDate, endDate: LocalDate, onlyConsistentData: Boolean) =
        rankingExcelExportService.createExcelFrom(
            rankingResult = rankingCalculatorService.calculateRanking(
                RankingInputDTO(userId = userId, startDate = startDate, endDate = endDate, onlyConsistentData = onlyConsistentData)
            ),
//            userName = "CPM Associates s.r.o.",
            userName = userId.toString(),
        )

    override fun calculateRankingAndSaveToAccess(userId: Long, startDate: LocalDate, endDate: LocalDate, onlyConsistentData: Boolean) {
        updateRankingList.update(
            rankingCalculatorService.calculateRanking(
                RankingInputDTO(userId = userId, startDate = startDate, endDate = endDate, onlyConsistentData = onlyConsistentData)
            )
        )
    }

}
