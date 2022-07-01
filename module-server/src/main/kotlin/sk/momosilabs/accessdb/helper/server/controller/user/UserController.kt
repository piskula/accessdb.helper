package sk.momosilabs.accessdb.helper.server.controller.user

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.RestController
import sk.momosilabs.accessdb.helper.api.UserApi
import sk.momosilabs.accessdb.helper.api.dto.user.UserDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserShareDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserShareRelationDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO
import sk.momosilabs.accessdb.helper.server.persistence.GetUserDividers
import sk.momosilabs.accessdb.helper.server.persistence.GetUsers
import java.math.BigDecimal

@RestController
class UserController(
    private val getUsers: GetUsers,
    private val getUserDividers: GetUserDividers,
) : UserApi {

    override fun listAllSimple(): List<UserSimpleDTO> =
        getUsers.retrieveAll().toDto()

    override fun retrievePage(pageable: Pageable, searchKey: String?): Page<UserDTO> =
        getUsers.retrievePage(pageable, searchKey).toDto()

    override fun retrieveSharesForUser(userId: Long): List<UserShareDTO> =
        getUserDividers.getForUser(userId)
            .groupBy { it.id }
            .map { UserShareDTO(
                id = it.key,
                validityStart = it.value.first().validityStart,
                validityEnd = it.value.first().validityEnd,
                shares = it.value.map { UserShareRelationDTO(
                    user = it.shareTo.toDto(),
                    shareLife = it.sharePercentageLife.multiply(BigDecimal.valueOf(100)).toInt(),
                    shareDeath = it.sharePercentageNonLife.multiply(BigDecimal.valueOf(100)).toInt(),
                ) }
            ) }
            .sortedByDescending { it.validityStart }

}
