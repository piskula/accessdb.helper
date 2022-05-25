package sk.momosilabs.accessdb.helper.server.persistence

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.entity.*

@Service
class GetUsers(
        private val jdbcTemplate: JdbcTemplate,
) {

    fun retrieveAll(): Collection<UserSimple> {

        return jdbcTemplate.query("""
            SELECT Doklady.${USER_ID.f()} AS id,
              Doklady.${FIRST_NAME.f()} AS firstName,
              Doklady.${LAST_NAME.f()} AS lastName
            FROM Doklady
            WHERE Doklady.[id_ziskatel] IS NOT NULL
            ORDER BY Doklady.${USER_ID.f()}!=31, Doklady.${LAST_NAME.f()}, Doklady.${FIRST_NAME.f()};
                    """.trimMargin(), RowMapper { rs, _ ->
            val firstName = rs.getString("firstName")
            return@RowMapper UserSimple(
                    id = rs.getLong("id"),
                    firstName = firstName,
                    lastName = rs.getString("lastName"),
                    isCompany = firstName in setOf("s.r.o.", "spol. s r.o.", "a.s.", "Inc."),
            )
        })
    }

}
