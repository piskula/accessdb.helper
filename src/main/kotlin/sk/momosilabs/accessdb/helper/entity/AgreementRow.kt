package sk.momosilabs.accessdb.helper.entity

import java.math.BigDecimal

data class AgreementRow(
        val id: Long,
        val score: BigDecimal,
        val isLife: Boolean,
        val userId: Long,
        val shareToUserId: Long,
        val sharePercentage: BigDecimal,
)
