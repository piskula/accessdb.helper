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
                       DokladyDoklady.${UserField.FirstName.formatSelect("rua")},
                       DokladyDoklady.${UserField.LastName.formatSelect("rua")},
                       DokladPozicia.${UserField.Level.formatSelect("rua")},
                       DokladPozicia.${UserField.LevelName.formatSelect("rua")},
                       Ziskatelia.${USER_ADOPTED.f()} AS ${USER_ADOPTED.a("ra")},
                       ZiskatelDoklady.${UserField.FirstName.formatSelect("ra")},
                       ZiskatelDoklady.${UserField.LastName.formatSelect("ra")},
                       ZiskatelPozicia.${UserField.Level.formatSelect("ra")},
                       ZiskatelPozicia.${UserField.LevelName.formatSelect("ra")}
                     FROM (((Ziskatelia LEFT JOIN Doklady AS ZiskatelDoklady ON ZiskatelDoklady.id_doklad = Ziskatelia.${USER_ADOPTED.f()})
                       LEFT JOIN Pozicie AS ZiskatelPozicia ON ZiskatelDoklady.id_pozicia=ZiskatelPozicia.id_pozicia)
                       LEFT JOIN Doklady AS DokladyDoklady ON DokladyDoklady.id_doklad = Ziskatelia.${ADOPTER.f()})
                       LEFT JOIN Pozicie AS DokladPozicia ON DokladyDoklady.id_pozicia=DokladPozicia.id_pozicia
                     WHERE Ziskatelia.Koniec IS NULL;
        """.trimMargin(), RowMapper { rs, _ ->
            val firstNameAdopter = rs.getString("rua${UserField.FirstName.fieldName}") ?: ""
            val firstNameAdopted = rs.getString("ra${UserField.FirstName.fieldName}") ?: ""
            return@RowMapper UserRelation(
                    adopter = User(
                            id = rs.getLong(ADOPTER.a("rua")),
                            firstName = firstNameAdopter,
                            lastName = rs.getString("rua${UserField.LastName.fieldName}") ?: "",
                            level = rs.getDouble("rua${UserField.Level.fieldName}"),
                            levelName = rs.getString("rua${UserField.LevelName.fieldName}") ?: "",
                            isCompany = firstNameAdopter.isFirstNameCompany(),
                    ),
                    userAdopted = User(
                            id = rs.getLong(USER_ADOPTED.a("ra")),
                            firstName = firstNameAdopted,
                            lastName = rs.getString("ra${UserField.LastName.fieldName}") ?: "",
                            level = rs.getDouble("ra${UserField.Level.fieldName}"),
                            levelName = rs.getString("ra${UserField.LevelName.fieldName}") ?: "",
                            isCompany = firstNameAdopted.isFirstNameCompany(),
                    ),
            )
        })
    }

}
