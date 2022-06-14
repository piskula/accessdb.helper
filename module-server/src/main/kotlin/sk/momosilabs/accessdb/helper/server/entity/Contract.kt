package sk.momosilabs.accessdb.helper.server.entity

import java.math.BigDecimal
import java.time.LocalDate

data class Contract(
    val id: Long,
    val score: BigDecimal,
    val isLife: Boolean,
    val userId: Long,
    val dividerId: Long,
    val dateOfAgreement: LocalDate,
    var shareTo: Collection<AgreementShare>,
)
