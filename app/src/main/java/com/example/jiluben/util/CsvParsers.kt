package com.example.jiluben.util

import com.example.jiluben.model.Transaction
import com.example.jiluben.util.mapCategoryByName
import com.example.jiluben.util.mapAlipayCategory
import com.opencsv.CSVReader
import java.io.Reader
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 动态CSV解析器 - 根据表头自动映射字段
 */
private class CsvFieldMapper(headers: Array<String>) {
    private val headerMap = headers.mapIndexed { index, header -> header.trim() to index }.toMap()
    
    fun getIndex(fieldName: String): Int? = headerMap[fieldName]
    fun getValue(row: Array<String>, fieldName: String): String? {
        val index = getIndex(fieldName)
        return if (index != null && index < row.size) row[index].trim() else null
    }
}

// 分类映射已提取到 CategoryMapper.kt 并在此引入

/**
 * 通用CSV解析 - 自动识别支付宝和微信账单格式
 */
fun parseAlipayCsv(reader: Reader): List<Transaction> {
    return parseGenericCsv(reader, "alipay")
}

fun parseWeChatCsv(reader: Reader): List<Transaction> {
    return parseGenericCsv(reader, "wechat")
}

private fun parseGenericCsv(reader: Reader, source: String): List<Transaction> {
    // 宽松逐行解析，跳过坏行，兼容微信导出中包含换行/引号不规则的情况
    val parser = com.opencsv.CSVParserBuilder()
        .withSeparator(',')
        .withQuoteChar('"')
        .withEscapeChar('\\')
        .withStrictQuotes(false)
        .withIgnoreLeadingWhiteSpace(true)
        .build()

    val csvReader = com.opencsv.CSVReaderBuilder(reader)
        .withCSVParser(parser)
        .build()

    val rows = mutableListOf<Array<String>>()
    while (true) {
        try {
            val row = csvReader.readNext() ?: break
            rows += row
        } catch (_: Exception) {
            // 跳过当前坏行
            continue
        }
    }
    if (rows.isEmpty()) return emptyList()

    // 查找标题行
    var headerRowIndex = -1
    for (i in rows.indices) {
        val row = rows[i]
        // 查找可能的时间字段列
        if (row.any { 
            it.contains("交易时间") || it.contains("记录时间") || 
            it.contains("交易创建时间") || it.contains("创建时间") 
        }) {
            headerRowIndex = i
            break
        }
    }
    
    if (headerRowIndex == -1 || headerRowIndex >= rows.size) return emptyList()

    val mapper = CsvFieldMapper(rows[headerRowIndex])
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
    val result = mutableListOf<Transaction>()

    // 从标题行之后开始解析数据
    for (i in (headerRowIndex + 1) until rows.size) {
        val row = rows[i]
        if (row.isEmpty()) continue

        try {
            // 尝试多种可能的时间字段名
            val timeStr = mapper.getValue(row, "交易时间") 
                ?: mapper.getValue(row, "记录时间")
                ?: mapper.getValue(row, "交易创建时间")
                ?: mapper.getValue(row, "创建时间")
                ?: continue

            if (timeStr.isBlank()) continue

            // 解析金额
            val amountStr = mapper.getValue(row, "金额")
                ?: mapper.getValue(row, "金额（元）")
                ?: "0"
            
            // 处理中文逗号和货币符号
            val amount = amountStr
                .replace("，", "")
                .replace(",", "")
                .replace("+", "")
                .replace("¥", "")
                .toDoubleOrNull() ?: 0.0
            
            if (amount == 0.0) continue

            // 解析收支类型
            val typeRaw = mapper.getValue(row, "收/支")
                ?: mapper.getValue(row, "收支类型")
                ?: mapper.getValue(row, "类型")
                ?: ""
            
            val type = when {
                typeRaw.contains("收入") || typeRaw.contains("转入") -> "收入"
                typeRaw.contains("不计收支") -> continue // 跳过不计收支的记录
                else -> "支出"
            }

            // 解析对方名称 - 优先使用"交易对方"/"对方名称"，如果没有则使用"备注"作为名称
            var name = mapper.getValue(row, "交易对方")
                ?: mapper.getValue(row, "对方名称")
            
            var note: String? = null
            
            if (name.isNullOrBlank()) {
                // 如果没有对方名称，尝试使用备注字段作为名称
                name = mapper.getValue(row, "备注")
                    ?: mapper.getValue(row, "商品说明")
                    ?: mapper.getValue(row, "商品")
                    ?: ""
            } else {
                // 如果有对方名称，则解析备注
                note = mapper.getValue(row, "备注")
                    ?: mapper.getValue(row, "商品说明")
                    ?: mapper.getValue(row, "商品")
                    ?: null
            }
            
            if (name.isBlank()) continue

            // 如果有交易分类字段，优先使用并映射到本地分类
            val categoryRaw = mapper.getValue(row, "交易分类") 
                ?: mapper.getValue(row, "分类")
            
            val category = if (!categoryRaw.isNullOrBlank()) {
                mapAlipayCategory(categoryRaw)
            } else {
                mapCategoryByName(name)
            }

            // 解析时间
            val timestamp = try {
                sdf.parse(timeStr)?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }

            result += Transaction(
                type = type,
                category = category,
                name = name,
                amount = kotlin.math.abs(amount),
                time = timestamp,
                note = note?.ifBlank { null },
            )
        } catch (e: Exception) {
            // 跳过解析失败的行
            continue
        }
    }
    
    return result
}
