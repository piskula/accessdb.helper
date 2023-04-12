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
                Produkty.${ContractField.IsNonLifeFlag.formatSelect("produkty")},
                Produkty.${ContractField.Name.formatSelect("produkty")},
                ClientData.${UserField.FirstName.formatSelect("clientData")},
                ClientData.${UserField.LastName.formatSelect("clientData")},
                Zmluvy.${ContractField.DividerId.formatSelect("zmluvy")},
                Zmluvy.${ContractField.ProposalNumber.formatSelect("zmluvy")},
                Zmluvy.${ContractField.RP.formatSelect("zmluvy")},
                Zmluvy.${ContractField.RegistrationDate.formatSelect("zmluvy")},
                addition.older_contracts_count AS contractsBeforeAmount
            FROM ((Produkty
              INNER JOIN Zmluvy ON Produkty.id_produkt = Zmluvy.id_produkt)
              LEFT JOIN Doklady AS ClientData ON ClientData.id_doklad = Zmluvy.id_client
              LEFT JOIN (
                SELECT Zmluvy.id_client AS client_id, count(*) AS older_contracts_count
                FROM Doklady
                LEFT JOIN Zmluvy ON Zmluvy.id_client = Doklady.id_doklad
                WHERE Zmluvy.${ContractField.RegistrationDate.original}<$startValue
                GROUP BY Zmluvy.id_client
              ) AS addition ON addition.client_id = Zmluvy.id_client)
            WHERE (((Zmluvy.${ContractField.RegistrationDate.original})>=$startValue And (Zmluvy.${ContractField.RegistrationDate.original})<$endValue));
        """.trimIndent(), RowMapper { rs, _ ->
            return@RowMapper Contract(
                id = rs.getLong(ContractField.Id.fieldName),
                userId = rs.getLong(ContractField.UserId.fieldName),
                clientId = rs.getLong(ContractField.ClientId.fieldName),
                score = rs.getBigDecimal(ContractField.Score.fieldName)?.setScale(6) ?: BigDecimal.ZERO,
                isLife = !rs.getBoolean(ContractField.IsNonLifeFlag.prefixed("produkty")),
                productName = rs.getString(ContractField.Name.prefixed("produkty")),
                clientFirstName = rs.getString(UserField.FirstName.fieldName.a("clientData")) ?: "",
                clientLastName = rs.getString(UserField.LastName.fieldName.a("clientData")) ?: "",
                dividerId = rs.getLong(ContractField.DividerId.prefixed("zmluvy")),
                proposalNumber = rs.getString(ContractField.ProposalNumber.prefixed("zmluvy")),
                rp = rs.getBigDecimal(ContractField.RP.prefixed("zmluvy")) ?: BigDecimal.ZERO,
                dateOfAgreement = rs.getTimestamp(ContractField.RegistrationDate.prefixed("zmluvy")).toLocalDateTime().toLocalDate(),
                contractsCountBeforeThisPeriod = rs.getInt("contractsBeforeAmount"),
                shareTo = emptyList(),
            )
        })
    }

}
