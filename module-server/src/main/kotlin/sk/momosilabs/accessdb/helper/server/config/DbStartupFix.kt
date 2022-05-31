package sk.momosilabs.accessdb.helper.server.config

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.persistence.GetUsers
import javax.annotation.PostConstruct

@Service
@ConditionalOnProperty(
    prefix = "access-db",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = false // default when properties not specified
)
class DbStartupFix(
    private val getUsers: GetUsers,
) {

    companion object {
        private val logger = LoggerFactory.getLogger(DbStartupFix::class.java)
    }

    @PostConstruct
    private fun callSimpleEndpointToTriggerFirstDbCall() {
        logger.info("Making first call to DB...")
        getUsers.retrieveAll()
        logger.info("First call done successfully.")
    }

}
