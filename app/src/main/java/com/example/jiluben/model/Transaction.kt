package com.example.jiluben.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "收入" 或 "支出"
    val category: String, // 分类，如“餐饮”
    val name: String, // 对方名称/备注
    val amount: Double, // 金额
    val time: Long, // 交易时间（用时间戳避免本地化歧义）
    val note: String? = null, // 可选备注
)
