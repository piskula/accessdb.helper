package sk.momosilabs.accessdb.helper.server.entity

enum class UserField(val fieldName: String, val original: String) {
    Id("id", "id_doklad"),
    FirstName("firstName", "Meno"),
    LastName("lastName", "Priezvisko"),
    BirthLastName("birthLastName", "[Rodená]"),
    Birthday("birthday", "[Dátum narodenia]"),
    Sex("sex", "id_pohlavia"),
    Level("level", "Units"),
    LevelName("levelName", "Pozicia");

    fun formatSelect(tableAlias: String? = null) =
        if (tableAlias == null)
            "$original AS $fieldName"
        else "$original AS $tableAlias.$fieldName"
}
