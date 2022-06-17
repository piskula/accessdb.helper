package sk.momosilabs.accessdb.helper.server.controller.ranking

import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.api.dto.ranking.RankingOutputDTO
import java.io.ByteArrayOutputStream

@Service
class RankingExcelExportService(
) {

    fun createExcelFrom(rankingResult: RankingOutputDTO): ResponseEntity<ByteArrayResource> {

        val fileName = "first_file.xlsx"

        val content = with(ByteArrayOutputStream()) {
            val workbook = SXSSFWorkbook()
            val colIndexes = mutableSetOf<Int>()

            workbook.createSheet("sheet1").let { sheet ->
                sheet.createRow(0).let { row ->
                    colIndexes.add(0)
                    row.createCell(0).let { cell ->
                        cell.setCellValue("first value")
                    }
                }
                sheet.trackAllColumnsForAutoSizing()
                colIndexes.forEach { index -> sheet.autoSizeColumn(index) }
            }

            workbook.write(this)
            this.toByteArray()
        }

        return ResponseEntity.ok()
            .contentLength(content.size.toLong())
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fileName\"")
            .body(ByteArrayResource(content))
    }


}
