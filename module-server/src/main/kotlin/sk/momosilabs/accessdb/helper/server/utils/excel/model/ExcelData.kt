package sk.momosilabs.accessdb.helper.server.utils.excel.model

class ExcelData(
    val sheets: MutableList<ExcelSheet> = mutableListOf(),
) {

    fun addSheet(name: String, freezeFirstXColumns: Int = 0) =
        ExcelSheet(name = name, data = mutableListOf(), freezeFirstXColumns = freezeFirstXColumns).also { sheets.add(it) }

}
