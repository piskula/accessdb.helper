package sk.momosilabs.accessdb.helper.server.entity

import java.math.BigDecimal
import java.time.LocalDate

const val SCORE = "Pocet jednotiek"
const val REGISTRATION_DATE = "Dátum zapísania do DB"
const val IS_DEATH = "Lifeordeath"
const val PARTNER_ID = "id_advisor"

data class Agreement(
    val id: Long,
    val score: BigDecimal,
    val isLife: Boolean,
    val userId: Long,
    val dividerId: Long,
    val dateOfAgreement: LocalDate,
    var shareTo: Collection<AgreementShare>,
) {
    fun isDeath() = !isLife
}
