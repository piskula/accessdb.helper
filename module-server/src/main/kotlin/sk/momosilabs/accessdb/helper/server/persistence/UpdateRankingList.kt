package sk.momosilabs.accessdb.helper.server.persistence

import org.springframework.jdbc.core.BatchPreparedStatementSetter
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.model.UserNode
import java.sql.PreparedStatement

@Service
class UpdateRankingList(
        private val jdbcTemplate: JdbcTemplate,
) {

    fun update(users: List<UserNode>) {
        jdbcTemplate.update("DELETE FROM Ranking;")
        jdbcTemplate.batchUpdate(
            """INSERT INTO Ranking(
                    id_poradca,
                    PerLifeU,
                    PerNonLifeU,
                    PerLifeCon,
                    PerNonLifeCon,
                    GroupLifeU,
                    GroupNonLifeU,
                    GroupLifeCon,
                    GroupNonLifeCon
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""".trimMargin(),
            object : BatchPreparedStatementSetter {
                override fun setValues(ps: PreparedStatement, i: Int) {
                    ps.setLong(1, users[i].id)
                    ps.setBigDecimal(2, users[i].getScoreSumLife())
                    ps.setInt(3, users[i].contractsLife.size)
                    ps.setBigDecimal(4, users[i].getScoreSumNonLife())
                    ps.setInt(5, users[i].contractsNonLife.size)
                    ps.setBigDecimal(6, users[i].bonusFromChildrenLife)
                    ps.setBigDecimal(7, users[i].bonusFromChildrenNonLife)
                    ps.setInt(8, users[i].bonusFromChildrenLifeContracts.size)
                    ps.setInt(9, users[i].bonusFromChildrenNonLifeContracts.size)
                }

                override fun getBatchSize(): Int = users.size
            }
        )
    }
}
