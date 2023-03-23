package sk.momosilabs.accessdb.helper.server.entity

enum class ContractField(val fieldName: String, val original: String) {
    Id("id", "id_zmluva"),
    UserId("userId", "id_advisor"),
    ClientId("clientId", "id_client"),
    Score("score", "[Pocet jednotiek]"),
    RegistrationDate("registrationDate", "[Dátum zapísania do DB]"),
    DividerId("dividerId", "id_rozdelovac"),
    IsNonLifeFlag("isNonLife", "Lifeordeath"),
    Name("productName", "Nazov"),
    ProposalNumber("proposalNumber", "[Cislo navrhu zmluvy]"),
    RP("rp", "RP");

    fun formatSelect(tableAlias: String? = null) =
        if (tableAlias == null)
            "$original AS $fieldName"
        else "$original AS $tableAlias${fieldName.replaceFirstChar(Char::titlecase)}"

    fun prefixed(tableAlias: String? = null) =
        if (tableAlias == null) fieldName else "$tableAlias${fieldName.replaceFirstChar(Char::titlecase)}"

}
