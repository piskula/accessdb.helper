package sk.momosilabs.accessdb.helper.server.entity

import java.math.BigDecimal
import java.time.LocalDate

data class Contract(
    val id: Long,
    val score: BigDecimal,
    val isLife: Boolean,
    val proposalNumber: String?,
    val productName: String,
    val rp: BigDecimal,
    val userId: Long,
    val dividerId: Long,
    val dateOfAgreement: LocalDate,
    val clientId: Long,
    val clientFirstName: String,
    val clientLastName: String,
    val contractsCountBeforeThisPeriod: Int,
    var shareTo: Collection<AgreementShare>,
)
