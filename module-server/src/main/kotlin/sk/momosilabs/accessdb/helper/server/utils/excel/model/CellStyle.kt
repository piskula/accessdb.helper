package sk.momosilabs.accessdb.helper.server.utils.excel.model

class CellStyle constructor(
    var backgroundColor: ExcelColor = ExcelColor.WHITE,
    var borderBottomStyle: BorderStyle = BorderStyle.THIN,
    var borderBottomColor: ExcelColor = ExcelColor.GREY,
    var borderTopStyle: BorderStyle = BorderStyle.THIN,
    var borderTopColor: ExcelColor = ExcelColor.GREY,
    var borderLeftStyle: BorderStyle = BorderStyle.THIN,
    var borderLeftColor: ExcelColor = ExcelColor.GREY,
    var borderRightStyle: BorderStyle = BorderStyle.THIN,
    var borderRightColor: ExcelColor = ExcelColor.GREY
)
