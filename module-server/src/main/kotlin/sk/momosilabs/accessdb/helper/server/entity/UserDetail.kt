package sk.momosilabs.accessdb.helper.server.entity

import java.time.LocalDate

const val FIRST_NAME = "Meno"
const val LAST_NAME = "Priezvisko"

data class UserDetail(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val birthLastName: String?,
    val birthday: LocalDate?,
    val sex: UserSex?,
    val isCompany: Boolean,
    val level: Double,
    val levelName: String,
)
