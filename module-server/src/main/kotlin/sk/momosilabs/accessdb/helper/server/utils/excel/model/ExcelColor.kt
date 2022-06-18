package sk.momosilabs.accessdb.helper.server.utils.excel.model

class ExcelColor(val red: Short, val green: Short, val blue: Short) {
    companion object {
        val WHITE = ExcelColor(255,255,255)
        val BLACK = ExcelColor(0,0,0)
        val GREY = ExcelColor(222,222,222)
        val LIGHT_BLUE = ExcelColor(220,240,255)
        val LIGHT_GREEN = ExcelColor(230,240,220)
        val LIGHT_RED = ExcelColor(250,230,220)
        val LIGHT_ORANGE = ExcelColor(255,240,200)
    }
}
