package sk.momosilabs.accessdb.helper.api.dto.user

data class UserShareRelationDTO(
    val userToId: Long,
    val shareLife: Int,
    val shareDeath: Int,
)
