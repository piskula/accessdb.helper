package sk.momosilabs.accessdb.helper.entity

const val USER_ADOPTED = "ID Doklad"
const val ADOPTER = "ID Ziskatel"

data class UserRelation(
        val userAdopted: User,
        val adopter: User,
)
