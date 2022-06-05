package sk.momosilabs.accessdb.helper.api.dto.user

import java.time.LocalDate

data class UserShareDTO(
    val id: Long,
    val validityStart: LocalDate,
    val validityEnd: LocalDate?,
    val shares: List<UserShareRelationDTO>,
)
