package sk.momosilabs.accessdb.helper.entity

import java.math.BigDecimal

data class AgreementShare(
        val percentageToShare: BigDecimal,
        val shareToUserId: Long
)
