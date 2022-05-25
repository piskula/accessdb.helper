package sk.momosilabs.accessdb.helper.server.controller.user

import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import sk.momosilabs.accessdb.helper.server.entity.UserSimple

fun Collection<UserSimple>.toDto() = map {
    UserSimpleDTO(
        id = it.id,
        firstName = it.firstName,
        lastName = it.lastName,
        company = it.isCompany,
    )
}
