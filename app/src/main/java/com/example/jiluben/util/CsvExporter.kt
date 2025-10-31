package com.example.jiluben.util

import com.example.jiluben.model.Transaction
import java.io.OutputStream
import java.nio.charset.StandardCharsets

object CsvExporter {
    fun export(transactions: List<Transaction>, out: OutputStream) {
        out.bufferedWriter(StandardCharsets.UTF_8).use { w ->
            w.appendLine("类型,分类,名称,金额,时间戳,备注")
            transactions.forEach { t ->
                val note = t.note?.replace(",", "，") ?: ""
                w.appendLine("${t.type},${t.category},${t.name.replace(",", "，")},${t.amount},${t.time},$note")
            }
        }
    }
}