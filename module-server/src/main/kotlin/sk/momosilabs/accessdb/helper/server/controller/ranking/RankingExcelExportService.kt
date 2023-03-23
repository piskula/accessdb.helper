package sk.momosilabs.accessdb.helper.server.controller.ranking

import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import sk.momosilabs.accessdb.helper.server.model.UserNode
import sk.momosilabs.accessdb.helper.server.utils.excel.ExcelService
import sk.momosilabs.accessdb.helper.server.utils.excel.model.ExcelCell
import sk.momosilabs.accessdb.helper.server.utils.excel.model.ExcelData
import sk.momosilabs.accessdb.helper.server.utils.excel.model.ExcelSheet
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Service
class RankingExcelExportService(
    private val excelService: ExcelService,
) {

    fun createExcelFrom(rankingResult: List<UserNode>, userName: String): ResponseEntity<ByteArrayResource> {
        val content = excelService.generateExcel(
            data = rankingResult.toExcel()
        )

        val fileName = "ranking_${ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"))}_for_" +
            "${userName.replace("\\s".toRegex(), "_")}.xlsx"

        return ResponseEntity.ok()
            .contentLength(content.size.toLong())
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$fileName\"")
            .body(ByteArrayResource(content))
    }

    private fun List<UserNode>.toExcel(): ExcelData {
        val data = ExcelData()

        val sheet1 = data.addSheet("Ranking List")
        sheet1.fillInOverview(this)

        val sheet2 = data.addSheet("User Details", 1)
        sheet2.fillInDetail(this)

        return data
    }

    private fun ExcelSheet.fillInOverview(rankingList: List<UserNode>) {
        addRow(
            ExcelCell("First name"),
            ExcelCell("Last name"),
            ExcelCell("Ranking"),
            ExcelCell("Osobne Zivot"),
            ExcelCell("(Pocet)"),
            ExcelCell("Osobne Nezivot"),
            ExcelCell("(Pocet)"),
            ExcelCell("Novy klienti"),
            ExcelCell("Struktura zivot"),
            ExcelCell("(Pocet)"),
            ExcelCell("Struktura nezivot"),
            ExcelCell("(Pocet)"),
        ).also { it.borderBottom() }

        addRows(
            rankingList.map { listOf(
                ExcelCell(it.firstName),
                ExcelCell(it.lastName),
                ExcelCell(it.personalRanking),
                ExcelCell(it.getScoreSumLife()),
                ExcelCell(it.contractsLife.size),
                ExcelCell(it.getScoreSumNonLife()),
                ExcelCell(it.contractsNonLife.size),
                ExcelCell(it.clientIdsWithZeroPreviousContracts.size),
                ExcelCell(it.bonusFromChildrenLife),
                ExcelCell(it.bonusFromChildrenLifeContracts.size),
                ExcelCell(it.bonusFromChildrenNonLife),
                ExcelCell(it.bonusFromChildrenNonLifeContracts.size),
            ).toTypedArray() }
        )

        borderBeforeIndex(0)
        borderAfterIndex(data.firstOrNull()?.cells?.size?.minus(1) ?: 0)
    }

    private fun ExcelSheet.fillInDetail(rankingList: List<UserNode>) {
        addRow(
            ExcelCell("ID"),
            ExcelCell("First name"),
            ExcelCell("Last name"),
            ExcelCell("Level"),
            ExcelCell("isLife"),
            ExcelCell("Contract"),
            ExcelCell("Proposal number"),
            ExcelCell("Product name"),
            ExcelCell("RP"),
            ExcelCell("Score Life"),
            ExcelCell("Score Non-Life"),
            ExcelCell("Date"),
            ExcelCell("Client ID"),
            ExcelCell("Client name"),
            ExcelCell("New client"),
            ExcelCell("Sharing to"),
        ).also { it.borderBottom() }

        rankingList.forEach { user ->
            user.contractsLife.sortedBy { it.dateOfAgreement }
                .plus(user.contractsNonLife.sortedBy { it.dateOfAgreement })
                .forEach { contract ->
                    addRow(
                        ExcelCell(user.id),
                        ExcelCell(user.firstName),
                        ExcelCell(user.lastName),
                        ExcelCell(user.level),
                        ExcelCell(if (contract.isLife) "LIFE" else "NON_LIFE"),
                        ExcelCell(contract.id),
                        ExcelCell(contract.proposalNumber),
                        ExcelCell(contract.productName),
                        ExcelCell(contract.rp),
                        ExcelCell(if (contract.isLife) contract.score else null),
                        ExcelCell(if (!contract.isLife) contract.score else null),
                        ExcelCell(contract.dateOfAgreement),
                        ExcelCell(contract.clientId),
                        ExcelCell("${contract.clientLastName} ${contract.clientFirstName}"),
                        ExcelCell(if (user.clientIdsWithZeroPreviousContracts.contains(contract.clientId)) "Yes" else "No"),
                        ExcelCell(contract.shareTo.map { "${it.percentageToShare}% to ${it.shareToUserId}" }
                            .joinToString(", ")),
                    )
                }
            user.bonusFromChildrenLifeContracts.sortedBy { it.dateOfAgreement }
                .plus(user.bonusFromChildrenNonLifeContracts.sortedBy { it.dateOfAgreement })
                .forEach { contract ->
                    addRow(
                        ExcelCell(user.id),
                        ExcelCell(user.firstName),
                        ExcelCell(user.lastName),
                        ExcelCell(user.level),
                        ExcelCell(if (contract.isLife) "LIFE" else "NON_LIFE"),
                        ExcelCell(contract.id),
                        ExcelCell(contract.proposalNumber),
                        ExcelCell(contract.productName),
                        ExcelCell(contract.rp),
                        ExcelCell(if (contract.isLife) contract.score else null),
                        ExcelCell(if (!contract.isLife) contract.score else null),
                        ExcelCell(contract.dateOfAgreement),
                        ExcelCell(contract.clientId),
                        ExcelCell("${contract.clientLastName} ${contract.clientFirstName}"),
                        ExcelCell("-"),
                        ExcelCell("Bonus from contract ${contract.id} of ${rankingList.firstOrNull { it.id == contract.userId }?.toIdentifyString()}"),
                    )
                }
            data.lastOrNull()?.borderBottom()
            addRow(
                ExcelCell(user.id),
                ExcelCell(user.firstName),
                ExcelCell(user.lastName),
                ExcelCell(user.level),
                ExcelCell(null),
                ExcelCell(null),
                ExcelCell(null),
                ExcelCell(null),
                ExcelCell(null),
                ExcelCell(user.getScoreSumLife()),
                ExcelCell(user.getScoreSumNonLife()),
                ExcelCell(null),
                ExcelCell(null),
                ExcelCell(null),
                ExcelCell(user.clientIdsWithZeroPreviousContracts.size),
                ExcelCell(null),
            )
            data.lastOrNull()?.borderBottom()
            addRow(ExcelCell(""))
        }
    }

    private fun UserNode.toIdentifyString() = "$firstName $lastName (ID $id)"

}
