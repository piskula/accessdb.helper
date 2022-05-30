package sk.momosilabs.accessdb.helper.server.controller.user

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.UserApi
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import sk.momosilabs.accessdb.helper.server.persistence.GetUsers

@RestController
class UserController(
    private val getUsers: GetUsers,
) : UserApi {

    companion object {
        private val logger = LoggerFactory.getLogger(UserController::class.java)
    }

    override fun listAllSimple(): List<UserSimpleDTO> =
        getUsers.retrieveAll().toDto()

}
