package sk.momosilabs.accessdb.helper.server.entity

data class User(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val level: UserLevel,
    val isCompany: Boolean,
)
