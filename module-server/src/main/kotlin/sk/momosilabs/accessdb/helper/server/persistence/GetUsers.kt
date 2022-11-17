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

@Service
class GetUsers(
    private val jdbcTemplate: JdbcTemplate,
) {

    fun retrieveAll(): Collection<UserSimple> =
        jdbcTemplate.query("""
            SELECT ${UserField.Id.formatSelect()},
                ${UserField.FirstName.formatSelect()},
                ${UserField.LastName.formatSelect()},
                ${UserField.LevelId.formatSelect()}
            FROM Doklady
            WHERE [id_pozicia] != ${UserLevel.Client.id}
            ORDER BY ${UserField.Id.original} != 31, ${UserField.LastName.original}, ${UserField.FirstName.original};
        """.trimMargin(), RowMapper { rs, _ ->
            val firstName = rs.getString(UserField.FirstName.fieldName)
            return@RowMapper UserSimple(
                id = rs.getLong("id"),
                firstName = firstName,
                lastName = rs.getString(UserField.LastName.fieldName),
                isCompany = firstName.isFirstNameCompany(),
                level =UserLevel.instantiate(rs.getLong(UserField.LevelId.fieldName)),
            )
        })

    fun retrievePage(pageable: Pageable, searchKey: String?): Page<UserDetail> {
        var whereClause = "[id_pozicia] != ${UserLevel.Client.id}"
        // MS Access sorting is broken when empty fields are considered
        for (field in pageable.sort.get().map { UserField.valueOf(it.property) }.filter { it.filterEmptyOnOrder }) {
            whereClause += " AND ${field.original} IS NOT NULL"
        }
        if (!searchKey.isNullOrBlank()) {
            whereClause += " AND (" +
                "${UserField.LastName.original} LIKE \"$searchKey%\" OR " +
                "${UserField.FirstName.original} LIKE \"$searchKey%\"" +
                ")"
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
                ${UserField.LevelId.formatSelect()}
            FROM (
                SELECT TOP $pageSize * FROM (
                    SELECT TOP ${pageable.offset + pageSize} Doklady.*, Pozicie.${UserField.Level.original}, Pozicie.${UserField.LevelName.original}
                    FROM Doklady LEFT JOIN Pozicie
                      ON Doklady.id_pozicia = Pozicie.id_pozicia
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
                level = UserLevel.instantiate(rs.getLong(UserField.LevelId.fieldName)),
            )
        })

        return PageImpl(result, pageable, count)
    }

    private fun Pageable.getSortOrders(): List<Sort.Order> {
        val sorts = sort.get().toList().toMutableList()

        // group levels by ID even when value is same
        val levelIndex = sorts.indexOfFirst { it.property == UserField.Level.name }
        if (levelIndex >= 0) {
            sorts.add(levelIndex + 1, object : Sort.Order(Direction.ASC, UserField.LevelId.name) { })
        }

        return sorts.plus(object : Sort.Order(Direction.ASC, UserField.Id.name) { })
    }

    private fun Pageable.sortString() =
        getSortOrders().joinToString(", ") { "${it.extractAttribute()} ${it.direction}" }

    private fun Pageable.sortStringInverted() =
        getSortOrders().joinToString(", ") { "${it.extractAttribute()} ${it.direction.invert()}" }

    private fun Direction.invert() = if (isAscending) Direction.DESC else Direction.ASC

    private fun Sort.Order.extractAttribute() = UserField.valueOf(property).original

}
