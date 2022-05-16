package sk.momosilabs.accessdb.helper.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
open class AccessDbHelperApplication

fun main(args: Array<String>) {
	runApplication<AccessDbHelperApplication>(*args)
}
