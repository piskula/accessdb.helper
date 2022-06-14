package sk.momosilabs.accessdb.helper.server.entity

import java.math.BigDecimal
import java.time.LocalDate

const val USER_ID = "id_doklad"
const val USER_SHARE_TO_ID = "id_doklad"
const val PERCENTAGE_LIFE = "provizia"
const val PERCENTAGE_DEATH = "auta"
const val VALIDITY_START = "vznik platnosti"
const val VALIDITY_END = "koniec platnosti"

data class UserShareTo(
    val id: Long,
    val userId: Long,
    val shareToId: Long,
    val sharePercentageLife: BigDecimal,
    val sharePercentageNonLife: BigDecimal,
)

data class UserShareToDetail(
    val id: Long,
    val userId: Long,
    val validityStart: LocalDate,
    val validityEnd: LocalDate?,
    val shareTo: UserSimple,
    val sharePercentageLife: BigDecimal,
    val sharePercentageNonLife: BigDecimal,
)
