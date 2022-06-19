package sk.momosilabs.accessdb.helper.api.dto

// TODO check if can be added to swagger
data class ErrorDTO(
    val type: String,
    val message: String,
    val detailMessages: Collection<String> = emptyList(),
)
