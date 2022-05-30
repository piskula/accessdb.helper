package sk.momosilabs.accessdb.helper.server.persistence

import java.time.format.DateTimeFormatter

fun String.f() = "[$this]"
fun String.a(prefix: String? = null) =
        if (prefix == null)
            this.replace("\\s".toRegex(), "_")
        else
            "$prefix${this.replace("\\s".toRegex(), "_")}"

val msAccessDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("'#'MM/dd/yyyy'#'")

fun String.isFirstNameCompany() = this in setOf("s.r.o.", "spol. s r.o.", "a.s.", "Inc.")
