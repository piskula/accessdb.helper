package sk.momosilabs.accessdb.helper.api

import io.swagger.annotations.Api
import io.swagger.annotations.ApiOperation
import org.springframework.web.bind.annotation.GetMapping
import sk.momosilabs.accessdb.helper.api.dto.user.UserSimpleDTO

@Api("User Management")
interface UserApi {

    companion object {
        private const val ENDPOINT = "/api/user"
    }

    @ApiOperation("List all users for dropdown")
    @GetMapping("$ENDPOINT/simple")
    fun listAllSimple(): List<UserSimpleDTO>

}
