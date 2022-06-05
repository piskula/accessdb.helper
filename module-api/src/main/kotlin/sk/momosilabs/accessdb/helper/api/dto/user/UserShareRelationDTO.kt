package sk.momosilabs.accessdb.helper.api.dto.user

data class UserShareRelationDTO(
    val user: UserSimpleDTO,
    val shareLife: Int,
    val shareDeath: Int,
)
