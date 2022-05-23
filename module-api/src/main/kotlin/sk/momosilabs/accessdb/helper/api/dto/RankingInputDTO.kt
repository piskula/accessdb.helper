package sk.momosilabs.accessdb.helper.api.dto

import java.time.LocalDate

data class RankingInputDTO(
    val userId: Long,
    val startDate: LocalDate,
    val endDate: LocalDate,
)
