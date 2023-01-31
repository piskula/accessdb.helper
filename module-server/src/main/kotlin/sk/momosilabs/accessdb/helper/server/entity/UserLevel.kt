package sk.momosilabs.accessdb.helper.server.entity

import sk.momosilabs.accessdb.helper.server.utils.exception.ApplicationExceptionEnum.CannotFetchRoleOfUser

enum class UserLevel(val id: Long, val position: Double) {
    Central(8L, 10.0),
    Associate(7L, 8.0),
    SeniorDirector(6L, 8.0),
    Director(5L, 7.5),
    SeniorManager(4L, 7.0),
    Manager(3L, 6.0),
    PersonalConsultant(9L, 5.5),
    SeniorConsultant(2L, 5.0),
    ManagingConsultant(18L, 4.5),
    Consultant(1L, 4.0),
    JuniorLvl2(19L, 2.0),
    JuniorLvl1(23L, 1.0),

    ExternalPartner(22L, 6.0),

    CpmPfa(21L, 10.0),
    Michael(13L, 10.0),
    ZR(12L, 7.5),
    Twins(17L, 6.0),
    Client(11L, 0.0),
    OnlyLicense(14L, 0.0),
    FinancialInstitution(15L, 0.0),
    Supplier(16L, 0.0);

    fun isJunior() = this == JuniorLvl1 || this == JuniorLvl2

    fun isNotJunior() = !isJunior()

    companion object {

        private val byId = UserLevel.values().associateBy { it.id }

        fun instantiate(id: Long) = byId[id]
            ?: throw CannotFetchRoleOfUser.build(detailMessage = "Position id=$id")

    }

}
