package sk.momosilabs.accessdb.helper.server.persistence

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.entity.*
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

@Service
class GetUserDividers(
        private val jdbcTemplate: JdbcTemplate,
) {

    companion object {
        private val extractDividerMapper: RowMapper<UserShareTo> = RowMapper { rs, _ ->
            return@RowMapper UserShareTo(
                id = rs.getLong("id"),
                userId = rs.getLong("userId"),
                shareToId = rs.getLong("shareToId"),
                sharePercentageLife = rs.getBigDecimal("percentageLife")
                    .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP),
                sharePercentageNonLife = rs.getBigDecimal("percentageNonLife")
                    .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP),
            )
        }
    }

    fun retrieveAll(start: LocalDate, end: LocalDate): Collection<UserShareTo> {
        val validityStart = start.format(msAccessDateFormatter)
        val validityEnd = end.plusDays(1).format(msAccessDateFormatter)

        return jdbcTemplate.query("""
            SELECT Rozdelovace.id_rozdelovac AS id,
              Rozdelovace.${USER_ID.f()} AS userId,
              [Rozdelovace Doklady].${USER_SHARE_TO_ID.f()} AS shareToId,
              [Rozdelovace Doklady].${PERCENTAGE_LIFE.f()} AS percentageLife,
              [Rozdelovace Doklady].${PERCENTAGE_DEATH.f()} AS percentageNonLife
            FROM Rozdelovace
              INNER JOIN [Rozdelovace Doklady] ON Rozdelovace.id_rozdelovac = [Rozdelovace Doklady].id_rozdelovac
            WHERE (Rozdelovace.${VALIDITY_END.f()} IS NULL OR Rozdelovace.${VALIDITY_END.f()} >= $validityStart)
             AND (Rozdelovace.${VALIDITY_START.f()} < $validityEnd);
                    """.trimMargin(), extractDividerMapper)
    }

    fun retrieveSpecific(dividerIds: Set<Long>): Collection<UserShareTo> {
        return jdbcTemplate.query("""
            SELECT Rozdelovace.id_rozdelovac AS id,
              Rozdelovace.${USER_ID.f()} AS userId,
              [Rozdelovace Doklady].${USER_SHARE_TO_ID.f()} AS shareToId,
              [Rozdelovace Doklady].${PERCENTAGE_LIFE.f()} AS percentageLife,
              [Rozdelovace Doklady].${PERCENTAGE_DEATH.f()} AS percentageNonLife
            FROM Rozdelovace
              INNER JOIN [Rozdelovace Doklady] ON Rozdelovace.id_rozdelovac = [Rozdelovace Doklady].id_rozdelovac
            WHERE Rozdelovace.id_rozdelovac IN (${dividerIds.joinToString(",")});
                    """.trimMargin(), extractDividerMapper)
    }

    fun getForUser(userId: Long): Collection<UserShareToDetail> {

        return jdbcTemplate.query("""
            SELECT Rozdelovace.id_rozdelovac AS id,
              Rozdelovace.${USER_ID.f()} AS userId,
              Rozdelovace.${VALIDITY_START.f()} AS validityStart,
              Rozdelovace.${VALIDITY_END.f()} AS validityEnd,
              [Rozdelovace Doklady].${USER_SHARE_TO_ID.f()} AS shareToId,
              Doklady.${UserField.FirstName.original} AS firstName,
              Doklady.${UserField.LastName.original} AS lastName,
              Doklady.${UserField.LevelId.original} AS level,
              [Rozdelovace Doklady].${PERCENTAGE_LIFE.f()} AS percentageLife,
              [Rozdelovace Doklady].${PERCENTAGE_DEATH.f()} AS percentageNonLife
            FROM Rozdelovace
              INNER JOIN [Rozdelovace Doklady] ON Rozdelovace.id_rozdelovac = [Rozdelovace Doklady].id_rozdelovac
              LEFT JOIN Doklady ON Doklady.id_doklad = [Rozdelovace Doklady].${USER_SHARE_TO_ID.f()}
            WHERE Rozdelovace.${USER_ID.f()} = $userId;
                    """.trimMargin(), RowMapper { rs, _ ->
            val firstName = rs.getString("firstName")
            return@RowMapper UserShareToDetail(
                id = rs.getLong("id"),
                userId = rs.getLong("userId"),
                validityStart = rs.getTimestamp("validityStart").toLocalDateTime().toLocalDate(),
                validityEnd = rs.getTimestamp("validityEnd")?.toLocalDateTime()?.toLocalDate(),
                shareTo = UserSimple(
                    id = rs.getLong("shareToId"),
                    firstName = firstName,
                    lastName = rs.getString("lastName"),
                    isCompany = firstName.isFirstNameCompany(),
                    level = UserLevel.instantiate(rs.getLong("level")),
                ),
                sharePercentageLife = rs.getBigDecimal("percentageLife")
                    .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP),
                sharePercentageNonLife = rs.getBigDecimal("percentageNonLife")
                    .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP),
            )
        })

    }

}
