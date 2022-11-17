package sk.momosilabs.accessdb.helper.server.controller.user

import org.springframework.data.domain.Page
import sk.momosilabs.accessdb.helper.api.dto.user.UserDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserLevelDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserSexDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import sk.momosilabs.accessdb.helper.server.entity.UserDetail
import sk.momosilabs.accessdb.helper.server.entity.UserSimple

fun Collection<UserSimple>.toDto() = map { it.toDto() }

fun UserSimple.toDto() = UserSimpleDTO(
    id = id,
    firstName = firstName,
    lastName = lastName,
    company = isCompany,
    level = UserLevelDTO.valueOf(level.name),
)

fun Page<UserDetail>.toDto() = map {
    UserDTO(
        id = it.id,
        firstName = it.firstName,
        lastName = it.lastName,
        birthLastName = it.birthLastName,
        birthday = it.birthday,
        sex = it.sex?.let { UserSexDTO.valueOf(it.name) },
        company = it.isCompany,
        level = UserLevelDTO.valueOf(it.level.name),
    )
}
