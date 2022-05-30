package sk.momosilabs.accessdb.helper.server.controller.user

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.UserApi
import sk.momosilabs.accessdb.helper.api.dto.user.UserDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import sk.momosilabs.accessdb.helper.server.persistence.GetUsers

@RestController
class UserController(
    private val getUsers: GetUsers,
) : UserApi {

    override fun listAllSimple(): List<UserSimpleDTO> =
        getUsers.retrieveAll().toDto()

    override fun retrievePage(pageable: Pageable): Page<UserDTO> =
        getUsers.retrievePage(pageable).toDto()

}
