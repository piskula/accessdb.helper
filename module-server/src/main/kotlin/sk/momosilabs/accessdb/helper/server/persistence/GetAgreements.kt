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

    fun getBetween(start: LocalDate, end: LocalDate): Collection<Contract> {
        val startValue = start.format(msAccessDateFormatter)
        val endValue = end.plusDays(1).format(msAccessDateFormatter)

        return jdbcTemplate.query("""
            SELECT ${ContractField.Id.formatSelect()},
                ${ContractField.UserId.formatSelect()},
                ${ContractField.ClientId.formatSelect()},
                ${ContractField.Score.formatSelect()},
                ${ContractField.RegistrationDate.formatSelect()},
                ${ContractField.DividerId.formatSelect()},
                ${ContractField.IsNonLifeFlag.formatSelect()},
                addition.older_contracts_count AS contractsBeforeAmount
            FROM ((Produkty
              INNER JOIN Zmluvy ON Produkty.id_produkt = Zmluvy.id_produkt)
              LEFT JOIN (
                SELECT Zmluvy.id_client AS client_id, count(*) AS older_contracts_count
                FROM Doklady
                LEFT JOIN Zmluvy ON Zmluvy.id_client = Doklady.id_doklad
                WHERE Zmluvy.${ContractField.RegistrationDate.original}<$startValue
                GROUP BY Zmluvy.id_client
              ) AS addition ON addition.client_id = Zmluvy.id_client)
            WHERE (((Zmluvy.${ContractField.RegistrationDate.original})>=$startValue And (Zmluvy.${ContractField.RegistrationDate.original})<$endValue));
        """.trimMargin(), RowMapper { rs, _ ->
            return@RowMapper Contract(
                    id = rs.getLong(ContractField.Id.fieldName),
                    score = rs.getBigDecimal(ContractField.Score.fieldName)?.setScale(6) ?: BigDecimal.ZERO,
                    isLife = !rs.getBoolean(ContractField.IsNonLifeFlag.fieldName),
                    userId = rs.getLong(ContractField.UserId.fieldName),
                    dividerId = rs.getLong(ContractField.DividerId.fieldName),
                    clientId = rs.getLong(ContractField.ClientId.fieldName),
                    contractsCountBeforeThisPeriod = rs.getInt("contractsBeforeAmount"),
                    dateOfAgreement = rs.getTimestamp(ContractField.RegistrationDate.fieldName).toLocalDateTime().toLocalDate(),
                    shareTo = emptyList(),
            )
        })
    }

}
