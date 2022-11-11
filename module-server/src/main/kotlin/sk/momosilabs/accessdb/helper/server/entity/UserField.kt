package sk.momosilabs.accessdb.helper.server.entity

enum class UserField(val fieldName: String, val original: String, val filterEmptyOnOrder: Boolean = false) {
    Id("id", "id_doklad"),
    FirstName("firstName", "Meno"),
    LastName("lastName", "Priezvisko"),
    BirthLastName("birthLastName", "[Rodená]"),
    Birthday("birthday", "[Dátum narodenia]", filterEmptyOnOrder = true),
    Sex("sex", "id_pohlavia"),
    Level("lvl", "Units"),
    LevelId("lvlId", "id_pozicia"),
    LevelName("lvlName", "Pozicia");

    fun formatSelect(tableAlias: String? = null) =
        if (tableAlias == null)
            "$original AS $fieldName"
        else "$original AS $tableAlias$fieldName"
}
