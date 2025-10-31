package com.example.jiluben.util

import com.example.jiluben.model.Transaction
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 微信 Excel (.xlsx) 解析（官方导出格式）
 */
fun parseWeChatXlsx(input: InputStream): List<Transaction> {
    input.use { ins ->
        XSSFWorkbook(ins).use { workbook ->
            val sheet = workbook.getSheetAt(0) ?: return emptyList()
            val formatter = DataFormatter(Locale.CHINA)

            // 查找表头行
            var headerRowIdx = -1
            for (r in 0..sheet.lastRowNum) {
                val row = sheet.getRow(r) ?: continue
                val anyTimeHeader = (0 until row.lastCellNum).any { c ->
                    val v = formatter.formatCellValue(row.getCell(c)).trim()
                    v.contains("交易时间") || v.contains("记录时间")
                }
                if (anyTimeHeader) {
                    headerRowIdx = r
                    break
                }
            }
            if (headerRowIdx == -1) return emptyList()

            // 构建表头索引
            val headerRow = sheet.getRow(headerRowIdx) ?: return emptyList()
            val headerMap = mutableMapOf<String, Int>()
            for (c in 0 until headerRow.lastCellNum) {
                val name = formatter.formatCellValue(headerRow.getCell(c)).trim()
                if (name.isNotEmpty()) headerMap[name] = c
            }

            fun get(rowIdx: Int, field: String): String? {
                val idx = headerMap[field] ?: return null
                val row = sheet.getRow(rowIdx) ?: return null
                return formatter.formatCellValue(row.getCell(idx)).trim().ifBlank { null }
            }

            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
            val result = mutableListOf<Transaction>()

            for (r in (headerRowIdx + 1)..sheet.lastRowNum) {
                val row = sheet.getRow(r) ?: continue
                // 跳过空行
                val firstCell = formatter.formatCellValue(row.getCell(0)).trim()
                if (firstCell.isEmpty()) continue

                try {
                    val timeStr = get(r, "交易时间")
                        ?: get(r, "记录时间")
                        ?: continue

                    val inOut = get(r, "收/支")
                        ?: get(r, "收支类型")
                        ?: get(r, "类型")
                        ?: ""

                    val amountStr = get(r, "金额(元)")
                        ?: get(r, "金额")
                        ?: "0"

                    val name = get(r, "交易对方")
                        ?: get(r, "对方名称")
                        ?: get(r, "商品")
                        ?: get(r, "备注")
                        ?: ""
                    if (name.isBlank()) continue

                    val note = get(r, "备注")
                        ?: get(r, "商品")
                        ?: get(r, "商品说明")

                    val rawCategory = get(r, "交易分类") ?: get(r, "分类")
                    val category = rawCategory ?: mapCategoryByName(name)

                    val type = when {
                        inOut.contains("收入") || inOut.contains("转入") -> "收入"
                        inOut.contains("不计收支") -> continue
                        else -> "支出"
                    }

                    val amount = amountStr
                        .replace("，", "")
                        .replace(",", "")
                        .replace("+", "")
                        .replace("¥", "")
                        .toDoubleOrNull() ?: 0.0
                    if (amount == 0.0) continue

                    val ts = runCatching { sdf.parse(timeStr)?.time }.getOrNull() ?: System.currentTimeMillis()

                    result += Transaction(
                        type = type,
                        category = mapAlipayCategory(category),
                        name = name,
                        amount = kotlin.math.abs(amount),
                        time = ts,
                        note = note?.ifBlank { null },
                    )
                } catch (_: Exception) {
                    continue
                }
            }

            return result
        }
    }
}


