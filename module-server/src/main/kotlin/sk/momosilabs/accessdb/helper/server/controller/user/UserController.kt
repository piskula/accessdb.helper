package sk.momosilabs.accessdb.helper.server.controller.user

import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.UserApi
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO

@RestController
class UserController(
) : UserApi {

    companion object {
        private val logger = LoggerFactory.getLogger(UserController::class.java)
    }

    override fun listAllSimple(): List<UserSimpleDTO> {
        // TODO call real instead of dummy
        return listOf(
            UserSimpleDTO(
                id = 789L,
                firstName = "Michael",
                lastName = "Jackson",
            ),
            UserSimpleDTO(
                id = 31L,
                firstName = "CPM Associates",
                lastName = "s.r.o.",
            ),
            UserSimpleDTO(
                id = 45L,
                firstName = "Michael",
                lastName = "Schumacher",
            ),
            UserSimpleDTO(
                id = 8645L,
                firstName = "Luke",
                lastName = "Skywalker",
            ),
        )
    }

}
