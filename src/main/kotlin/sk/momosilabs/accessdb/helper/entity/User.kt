package sk.momosilabs.accessdb.helper.entity

const val FIRST_NAME = "Meno"
const val LAST_NAME = "Priezvisko"

data class User(
        val id: Long,
        val firstName: String,
        val lastName: String,
        val level: Double,
        val levelName: String,
)
