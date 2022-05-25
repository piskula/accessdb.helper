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
            ORDER BY Doklady.${LAST_NAME.f()};
                    """.trimMargin(), RowMapper { rs, _ ->
            return@RowMapper UserSimple(
                    id = rs.getLong("id"),
                    firstName = rs.getString("firstName"),
                    lastName = rs.getString("lastName"),
            )
        })
    }

}
