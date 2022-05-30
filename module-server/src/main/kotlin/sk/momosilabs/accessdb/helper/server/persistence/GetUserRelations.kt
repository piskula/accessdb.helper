package sk.momosilabs.accessdb.helper.server.persistence

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.entity.*

@Service
class GetUserRelations(
        private val jdbcTemplate: JdbcTemplate,
) {

    fun retrieveAll(): Collection<UserRelation> {
        return jdbcTemplate.query("""SELECT Ziskatelia.${ADOPTER.f()} AS ${ADOPTER.a("rua")},
                       DokladyDoklady.${FIRST_NAME.f()} AS ${FIRST_NAME.a("rua")},
                       DokladyDoklady.${LAST_NAME.f()} AS ${LAST_NAME.a("rua")},
                       DokladPozicia.Pozicia AS userAdoptedLevelName,
                       DokladPozicia.Units AS userAdoptedLevel,
                       Ziskatelia.${USER_ADOPTED.f()} AS ${USER_ADOPTED.a("ra")},
                       ZiskatelDoklady.${FIRST_NAME.f()} AS ${FIRST_NAME.a("ra")},
                       ZiskatelDoklady.${LAST_NAME.f()} AS ${LAST_NAME.a("ra")},
                       ZiskatelPozicia.Pozicia AS adopterLevelName,
                       ZiskatelPozicia.Units AS adopterLevel
                     FROM (((Ziskatelia LEFT JOIN Doklady AS ZiskatelDoklady ON ZiskatelDoklady.id_doklad = Ziskatelia.${USER_ADOPTED.f()})
                       LEFT JOIN Pozicie AS ZiskatelPozicia ON ZiskatelDoklady.id_pozicia=ZiskatelPozicia.id_pozicia)
                       LEFT JOIN Doklady AS DokladyDoklady ON DokladyDoklady.id_doklad = Ziskatelia.${ADOPTER.f()})
                       LEFT JOIN Pozicie AS DokladPozicia ON DokladyDoklady.id_pozicia=DokladPozicia.id_pozicia
                     WHERE Ziskatelia.Koniec IS NULL;
                    """.trimMargin(), RowMapper { rs, _ ->
            val firstNameAdopter = rs.getString(FIRST_NAME.a("rua")) ?: ""
            val firstNameAdopted = rs.getString(FIRST_NAME.a("ra")) ?: ""
            return@RowMapper UserRelation(
                    adopter = User(
                            id = rs.getLong(ADOPTER.a("rua")),
                            firstName = firstNameAdopter,
                            lastName = rs.getString(LAST_NAME.a("rua")) ?: "",
                            level = rs.getDouble("adopterLevel"),
                            levelName = rs.getString("adopterLevelName") ?: "",
                            isCompany = firstNameAdopter.isFirstNameCompany(),
                    ),
                    userAdopted = User(
                            id = rs.getLong(USER_ADOPTED.a("ra")),
                            firstName = firstNameAdopted,
                            lastName = rs.getString(LAST_NAME.a("ra")) ?: "",
                            level = rs.getDouble("userAdoptedLevel"),
                            levelName = rs.getString("userAdoptedLevelName") ?: "",
                            isCompany = firstNameAdopted.isFirstNameCompany(),
                    ),
            )
        })
    }

}
