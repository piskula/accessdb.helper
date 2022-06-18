package sk.momosilabs.accessdb.helper.server.utils.excel.model

class ExcelRow(val cells: List<ExcelCell>) {

    fun borderBottom(borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also { cells.forEach { it.borderBottom(borderStyle, color) } }

    fun borderTop(borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also { cells.forEach { it.borderTop(borderStyle, color) } }

    fun borderLeft(borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also { cells.forEach { it.borderLeft(borderStyle, color) } }

    fun borderRight(borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also {
            cells.forEach { it.borderRight(borderStyle, color) }
        }

    fun border(borderStyle: BorderStyle = BorderStyle.THIN, color: ExcelColor = ExcelColor.BLACK) =
        this.also {
            borderBottom(borderStyle, color)
            borderTop(borderStyle, color)
            borderRight(borderStyle, color)
            borderLeft(borderStyle, color)
        }
}
