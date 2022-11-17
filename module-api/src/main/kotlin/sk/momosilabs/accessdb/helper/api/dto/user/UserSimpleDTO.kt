package sk.momosilabs.accessdb.helper.api.dto.user

data class UserSimpleDTO(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val company: Boolean,
    val level: UserLevelDTO,
)
