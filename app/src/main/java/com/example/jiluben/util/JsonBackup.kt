package com.example.jiluben.util

import com.example.jiluben.model.Transaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object JsonBackup {
    private val gson = Gson()

    fun toJson(list: List<Transaction>): String {
        return gson.toJson(list)
    }

    fun fromJson(json: String): List<Transaction> {
        val type = object : TypeToken<List<Transaction>>() {}.type
        val raw: List<Transaction> = runCatching {
            gson.fromJson<List<Transaction>>(json, type)
        }.getOrElse { emptyList() }
        // 导入时重置 id=0，让 Room 重新分配，避免与本地已存在 id 冲突
        return raw.map { it.copy(id = 0) }
    }
}