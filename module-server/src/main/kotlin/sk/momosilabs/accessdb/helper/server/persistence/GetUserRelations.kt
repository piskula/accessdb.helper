package sk.momosilabs.accessdb.helper.server.persistence

import org.slf4j.LoggerFactory
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.entity.*

@Service
class GetUserRelations(
        private val jdbcTemplate: JdbcTemplate,
) {

    companion object {
        private val logger = LoggerFactory.getLogger(GetUserRelations::class.java)
    }

    fun retrieveAll(): Collection<UserRelation> {
        return jdbcTemplate.query<UserRelation?>("""SELECT Ziskatelia.${ADOPTER.f()} AS ${ADOPTER.a("rua")},
                       DokladyDoklady.${UserField.FirstName.formatSelect("rua")},
                       DokladyDoklady.${UserField.LastName.formatSelect("rua")},
                       DokladyDoklady.${UserField.LevelId.formatSelect("rua")},
                       Ziskatelia.${USER_ADOPTED.f()} AS ${USER_ADOPTED.a("ra")},
                       ZiskatelDoklady.${UserField.FirstName.formatSelect("ra")},
                       ZiskatelDoklady.${UserField.LastName.formatSelect("ra")},
                       ZiskatelDoklady.${UserField.LevelId.formatSelect("ra")}
                     FROM (Ziskatelia LEFT JOIN Doklady AS ZiskatelDoklady ON ZiskatelDoklady.id_doklad = Ziskatelia.${USER_ADOPTED.f()})
                       LEFT JOIN Doklady AS DokladyDoklady ON DokladyDoklady.id_doklad = Ziskatelia.${ADOPTER.f()}
                     WHERE Ziskatelia.Koniec IS NULL;
        """.trimMargin(), RowMapper { rs, _ ->
            val adopterId = rs.getLong(ADOPTER.a("rua"))
            val userAdoptedId = rs.getLong(USER_ADOPTED.a("ra"))

            if (adopterId == 0L) {
                logger.warn("For user id=$userAdoptedId there is no adopter. Skipping this user for now.")
                return@RowMapper null
            }

            val firstNameAdopter = rs.getString("rua${UserField.FirstName.fieldName}") ?: ""
            val firstNameAdopted = rs.getString("ra${UserField.FirstName.fieldName}") ?: ""
            return@RowMapper UserRelation(
                adopter = User(
                    id = adopterId,
                    firstName = firstNameAdopter,
                    lastName = rs.getString("rua${UserField.LastName.fieldName}") ?: "",
                    level = UserLevel.instantiate(rs.getLong("rua${UserField.LevelId.fieldName}")),
                    isCompany = firstNameAdopter.isFirstNameCompany(),
                ),
                userAdopted = User(
                    id = userAdoptedId,
                    firstName = firstNameAdopted,
                    lastName = rs.getString("ra${UserField.LastName.fieldName}") ?: "",
                    level = UserLevel.instantiate(rs.getLong("ra${UserField.LevelId.fieldName}")),
                    isCompany = firstNameAdopted.isFirstNameCompany(),
                ),
            )
        }).filterNotNull()
    }

}
