package sk.momosilabs.accessdb.helper.server.utils.excel.model

class ExcelSheet(
    val name: String,
    val data: MutableList<ExcelRow> = mutableListOf(),
    val freezeFirstXColumns: Int = 0,
) {

    fun addRow(vararg cellData: ExcelCell) =
        ExcelRow(cellData.toList()).also { data.add(it) }

    fun addRows(cellDataList: List<Array<ExcelCell>>) =
        cellDataList.forEach { addRow(*it) }

    fun borderBeforeIndex(index: Int, borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also {
            data.forEach {
                it.cells.getOrNull(index)?.borderLeft(borderStyle, color)
            }
        }

    fun borderAfterIndex(index: Int, borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also {
            data.forEach {
                it.cells.getOrNull(index)?.borderRight(borderStyle, color)
            }
        }

}
