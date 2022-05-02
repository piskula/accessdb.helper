package sk.momosilabs.accessdb.helper.entity

import java.math.BigDecimal

data class Divider(
        val id: Long,
        val userId: Long,
        val shareToId: Long,
        val sharePercentageLife: BigDecimal,
        val sharePercentageDeath: BigDecimal,
)
