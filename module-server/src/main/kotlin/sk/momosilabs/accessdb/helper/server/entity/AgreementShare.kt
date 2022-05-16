package sk.momosilabs.accessdb.helper.server.entity

import java.math.BigDecimal

data class AgreementShare(
    val percentageToShare: BigDecimal,
    val shareToUserId: Long
)
