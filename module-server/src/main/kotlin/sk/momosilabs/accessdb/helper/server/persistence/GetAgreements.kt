package sk.momosilabs.accessdb.helper.server.persistence

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.entity.*
import java.math.BigDecimal
import java.time.LocalDate

@Service
class GetAgreements(
        private val jdbcTemplate: JdbcTemplate,
) {

    fun getBetween(start: LocalDate, end: LocalDate): Collection<Agreement> {
        val startValue = start.format(msAccessDateFormatter)
        val endValue = end.plusDays(1).format(msAccessDateFormatter)

        return jdbcTemplate.query("""
            SELECT Zmluvy.id_zmluva AS id,
              Zmluvy.${PARTNER_ID.f()} AS userId,
              Zmluvy.${SCORE.f()} AS score,
              Zmluvy.${REGISTRATION_DATE.f()} AS timestamp,
              Zmluvy.id_rozdelovac AS dividerId,
              Zmluvy.${REGISTRATION_DATE.f()} AS dateOfAgreement,
              Produkty.${IS_DEATH.f()} AS isDeath
            FROM Produkty
              INNER JOIN Zmluvy ON Produkty.id_produkt = Zmluvy.id_produkt
            WHERE (((Zmluvy.${REGISTRATION_DATE.f()})>=$startValue And (Zmluvy.${REGISTRATION_DATE.f()})<$endValue));
        """.trimMargin(), RowMapper { rs, _ ->
            return@RowMapper Agreement(
                    id = rs.getLong("id"),
                    score = rs.getBigDecimal("score")?.setScale(6) ?: BigDecimal.ZERO,
                    isLife = !rs.getBoolean("isDeath"),
                    userId = rs.getLong("userId"),
                    dividerId = rs.getLong("dividerId"),
                    dateOfAgreement = rs.getTimestamp("dateOfAgreement").toLocalDateTime().toLocalDate(),
                    shareTo = emptyList(),
            )
        })
    }

}
