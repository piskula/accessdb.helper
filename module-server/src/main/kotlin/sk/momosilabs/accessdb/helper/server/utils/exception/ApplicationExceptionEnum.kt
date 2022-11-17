package sk.momosilabs.accessdb.helper.server.utils.exception

enum class ApplicationExceptionEnum(val defaultMessage: String = "") {
    CannotFetchRoleOfUser(defaultMessage = "When fetching user, we were not able to find his position."),

    DividerNotFound(defaultMessage = "There is no divider information for contract"),
    NoRootRelations(defaultMessage = "User structure cannot be built"),
    CircularDependencyWithinStructure(defaultMessage = "There is an infinite loop within the structure.");

    fun build(
        message: String? = null,
        cause: Throwable? = null,
        detailMessages: Collection<String> = emptySet(),
    ) = ApplicationException(
        type = this,
        message = if (message.isNullOrBlank()) defaultMessage else message,
        cause = cause,
        detailMessages = detailMessages,
    )

    fun build(
        message: String? = null,
        cause: Throwable? = null,
        detailMessage: String,
    ) = build(
        message = message,
        cause = cause,
        detailMessages = setOf(detailMessage),
    )
}
