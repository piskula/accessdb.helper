package sk.momosilabs.accessdb.helper.server.controller

import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import sk.momosilabs.accessdb.helper.api.dto.ErrorDTO
import sk.momosilabs.accessdb.helper.server.utils.exception.ApplicationException

@ControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    companion object {
        private val exceptionLogger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    }

    @ExceptionHandler(ApplicationException::class)
    fun handleApplicationException(exception: ApplicationException, /* request: WebRequest */): ResponseEntity<ErrorDTO> {
        val error = exception.toDto()
        exceptionLogger.error(error.toString(), exception)

        return ResponseEntity(error, HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY)
    }

    private fun ApplicationException.toDto() = ErrorDTO(
        type = type.name,
        message = message,
        detailMessages = detailMessages,
    )

}
