package sk.momosilabs.accessdb.helper.api.dto.user

import java.time.LocalDate

data class UserDTO(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val birthLastName: String?,
    val birthday: LocalDate?,
    val sex: UserSexDTO?,
    val company: Boolean,
    val level: Double,
    val levelName: String,
)
