package sk.momosilabs.accessdb.helper.server.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.domain.Sort.Direction
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.entity.*
import java.util.stream.Collectors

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
                    isCompany = firstName.isFirstNameCompany(),
            )
        })
    }

    fun retrievePage(pageable: Pageable): Page<UserDetail> {
        var whereClause = "Doklady.[id_ziskatel] IS NOT NULL"
        // MS Access sorting is broken when empty fields are considered
        for (field in pageable.sort.get().map { UserField.valueOf(it.property) }.filter { it.filterEmptyOnOrder }) {
            whereClause += " AND ${field.original} IS NOT NULL"
        }

        val count = jdbcTemplate.query("""
            SELECT COUNT(*) AS count
            FROM Doklady
            WHERE $whereClause;
        """.trimMargin(), { rs, _ -> rs.getLong("count")}).first()

        // calculate size of page differently if last page is smaller
        val pageSize = if (pageable.offset + pageable.pageSize > count)
            count.rem(pageable.pageSize).toInt()
        else
            pageable.pageSize

        val result: List<UserDetail> = jdbcTemplate.query("""
            SELECT ${UserField.Id.formatSelect()},
                ${UserField.FirstName.formatSelect()},
                ${UserField.LastName.formatSelect()},
                ${UserField.BirthLastName.formatSelect()},
                ${UserField.Birthday.formatSelect()},
                ${UserField.Sex.formatSelect()},
                ${UserField.Level.formatSelect()},
                ${UserField.LevelName.formatSelect()}
            FROM (
                SELECT TOP $pageSize * FROM (
                    SELECT TOP ${pageable.offset + pageSize} * FROM Doklady
                        LEFT JOIN Pozicie ON Doklady.id_pozicia = Pozicie.id_pozicia
                    WHERE $whereClause
                    ORDER BY ${pageable.sortString()}
                ) ORDER BY ${pageable.sortStringInverted()}
            )
            ORDER BY ${pageable.sortString()};
                    """.trimMargin(), RowMapper { rs, _ ->
            val firstName = rs.getString(UserField.FirstName.fieldName)
            return@RowMapper UserDetail(
                id = rs.getLong(UserField.Id.fieldName),
                firstName = firstName,
                lastName = rs.getString(UserField.LastName.fieldName),
                birthLastName = rs.getString(UserField.BirthLastName.fieldName),
                birthday = rs.getTimestamp(UserField.Birthday.fieldName)?.toLocalDateTime()?.toLocalDate(),
                sex = when (rs.getInt(UserField.Sex.fieldName)) {
                    1 -> UserSex.Male
                    2 -> UserSex.Female
                    else -> null
                },
                isCompany = firstName.isFirstNameCompany(),
                level = rs.getDouble(UserField.Level.fieldName),
                levelName = rs.getString(UserField.LevelName.fieldName),
            )
        })

        return PageImpl(result, pageable, count)
    }

    private fun Pageable.getSortOrders() = sort.get().toList().plus(object : Sort.Order(Direction.ASC, UserField.Id.name) { })
    private fun Pageable.sortString() =
        getSortOrders().joinToString(", ") { "${it.extractAttribute()} ${it.direction}" }

    private fun Pageable.sortStringInverted() =
        getSortOrders().joinToString(", ") { "${it.extractAttribute()} ${it.direction.invert()}" }

    private fun Direction.invert() = if (isAscending) Direction.DESC else Direction.ASC

    private fun Sort.Order.extractAttribute() = UserField.valueOf(property).original

}
