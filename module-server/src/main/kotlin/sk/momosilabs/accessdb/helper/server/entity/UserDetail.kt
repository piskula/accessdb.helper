package sk.momosilabs.accessdb.helper.server.entity

import java.time.LocalDate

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
