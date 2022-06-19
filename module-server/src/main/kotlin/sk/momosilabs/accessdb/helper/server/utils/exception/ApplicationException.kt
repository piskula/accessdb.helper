package sk.momosilabs.accessdb.helper.server.utils.exception

open class ApplicationException(
    val type: ApplicationExceptionEnum,
    override val message: String = "",
    override val cause: Throwable?,
    val detailMessages: Collection<String> = emptySet(),
) : RuntimeException()
