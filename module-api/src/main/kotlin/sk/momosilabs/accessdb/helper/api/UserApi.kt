package sk.momosilabs.accessdb.helper.api

import io.swagger.annotations.Api
import io.swagger.annotations.ApiImplicitParam
import io.swagger.annotations.ApiImplicitParams
import io.swagger.annotations.ApiOperation
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import sk.momosilabs.accessdb.helper.api.dto.user.UserDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserShareDTO
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO

@Api("User Management")
interface UserApi {

    companion object {
        private const val ENDPOINT = "/api/user"
    }

    @ApiOperation("List all users for dropdown")
    @GetMapping("$ENDPOINT/simple")
    fun listAllSimple(): List<UserSimpleDTO>

    @ApiOperation("Retrieve user list (paged)")
    @ApiImplicitParams(
        ApiImplicitParam(paramType = "query", name = "page", dataType = "integer"),
        ApiImplicitParam(paramType = "query", name = "size", dataType = "integer"),
        ApiImplicitParam(paramType = "query", name = "sort", dataType = "string", allowMultiple = true),
    )
    @GetMapping(ENDPOINT)
    fun retrievePage(pageable: Pageable, @RequestParam(required = false) searchKey: String? = null): Page<UserDTO>

    @ApiOperation("Retrieve dividers for user")
    @GetMapping("$ENDPOINT/dividers/forUser/{userId}")
    fun retrieveSharesForUser(@PathVariable userId: Long): List<UserShareDTO>

}
