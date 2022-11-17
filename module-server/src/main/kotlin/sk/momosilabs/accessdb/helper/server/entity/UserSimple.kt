package sk.momosilabs.accessdb.helper.server.entity

data class UserSimple(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val isCompany: Boolean,
    val level: UserLevel,
)
