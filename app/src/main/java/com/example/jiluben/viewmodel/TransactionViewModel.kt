package com.example.jiluben.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jiluben.db.DatabaseProvider
import com.example.jiluben.model.Transaction
import com.example.jiluben.util.parseAlipayCsv
import com.example.jiluben.util.parseWeChatCsv
import com.example.jiluben.util.parseWeChatXlsx
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.InputStreamReader

class TransactionViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val transactionDao = DatabaseProvider.getDatabase(application).transactionDao()

    // 列表
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    // 当前月份（yyyy-MM）
    private val _month = MutableStateFlow(currentMonth())
    val month: StateFlow<String> = _month

    // 本月统计
    private val _incomeSum = MutableStateFlow(0.0)
    val incomeSum: StateFlow<Double> = _incomeSum
    private val _expenseSum = MutableStateFlow(0.0)
    val expenseSum: StateFlow<Double> = _expenseSum

    // 饼图数据（分类汇总）
    private val _categoryExpense =
        MutableStateFlow<List<com.example.jiluben.model.CategorySum>>(emptyList())
    val categoryExpense: StateFlow<List<com.example.jiluben.model.CategorySum>> = _categoryExpense

    // 列表按月加载
    fun loadTransactionsForCurrentMonth() {
        viewModelScope.launch {
            _transactions.value = transactionDao.getTransactionsByMonth(_month.value)
        }
    }

    fun loadAllTransactions() {
        loadTransactionsForCurrentMonth()
        refreshMonthlySums()
        refreshCategoryExpense()
    }

    fun setMonth(month: String) {
        _month.value = month
        loadTransactionsForCurrentMonth()
        refreshMonthlySums()
        refreshCategoryExpense()
    }

    fun addTransaction(t: Transaction) {
        viewModelScope.launch {
            transactionDao.insertTransaction(t)
            loadTransactionsForCurrentMonth()
            refreshMonthlySums()
            refreshCategoryExpense()
        }
    }

    fun updateTransaction(t: Transaction) {
        viewModelScope.launch {
            transactionDao.updateTransaction(t)
            loadTransactionsForCurrentMonth()
            refreshMonthlySums()
            refreshCategoryExpense()
        }
    }

    fun deleteTransaction(t: Transaction) {
        viewModelScope.launch {
            transactionDao.deleteTransaction(t)
            loadTransactionsForCurrentMonth()
            refreshMonthlySums()
            refreshCategoryExpense()
        }
    }

    // source: "alipay" | "wechat"
    fun importFromCsv(
        context: Context,
        uri: Uri,
        source: String,
    ) {
        viewModelScope.launch {
            runCatching {
                context.contentResolver.takePersistableUriPermissionSafely(uri)

                val list =
                    context.contentResolver.openInputStream(uri)?.use { ins ->
                        val mime = context.contentResolver.getType(uri) ?: ""
                        if (source == "wechat" && (mime.contains("spreadsheetml") || uri.toString().endsWith(".xlsx", true))) {
                            // 微信 Excel (.xlsx) 优先
                            runCatching { parseWeChatXlsx(ins) }
                                .getOrElse {
                                    // Excel 失败则尝试 CSV 再解析
                                    context.contentResolver.openInputStream(uri)?.use { ins2 ->
                                        InputStreamReader(ins2, Charsets.UTF_8).use { reader ->
                                            parseWeChatCsv(reader)
                                        }
                                    } ?: emptyList()
                                }
                        } else {
                            // CSV：支付宝常为GBK，微信为UTF-8
                            val charset = if (source == "alipay") java.nio.charset.Charset.forName("GBK") else Charsets.UTF_8
                            InputStreamReader(ins, charset).use { reader ->
                                when (source) {
                                    "alipay" -> parseAlipayCsv(reader)
                                    "wechat" -> parseWeChatCsv(reader)
                                    else -> emptyList()
                                }
                            }
                        }
                    } ?: emptyList()

                if (list.isNotEmpty()) {
                    transactionDao.insertAll(list)
                    loadTransactionsForCurrentMonth()
                    refreshMonthlySums()
                    refreshCategoryExpense()
                } else {
                    android.widget.Toast.makeText(context, "未解析到有效记录", android.widget.Toast.LENGTH_SHORT).show()
                }
            }.onFailure { e ->
                android.widget.Toast.makeText(context, "导入失败：${e.javaClass.simpleName}", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    fun refreshMonthlySums() {
        viewModelScope.launch {
            _incomeSum.value = transactionDao.getMonthlySum("收入", _month.value) ?: 0.0
            _expenseSum.value = transactionDao.getMonthlySum("支出", _month.value) ?: 0.0
        }
    }

    fun refreshCategoryExpense() {
        viewModelScope.launch {
            _categoryExpense.value = transactionDao.getMonthlyExpenseByCategory(_month.value)
        }
    }

    fun getCurrentMonthTransactions(onReady: (List<Transaction>) -> Unit) {
        viewModelScope.launch {
            onReady(transactionDao.getTransactionsByMonth(_month.value))
        }
    }

    fun exportAllToJson(
        context: Context,
        uri: Uri,
    ) {
        viewModelScope.launch {
            val all = transactionDao.getAllTransactions()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                val json =
                    com.example.jiluben.util.JsonBackup
                        .toJson(all)
                out.write(json.toByteArray(Charsets.UTF_8))
            }
        }
    }

    fun importFromJson(
        context: Context,
        uri: Uri,
    ) {
        viewModelScope.launch {
            context.contentResolver.takePersistableUriPermissionSafely(uri)
            val json =
                context.contentResolver
                    .openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() } ?: return@launch
            val list =
                com.example.jiluben.util.JsonBackup
                    .fromJson(json)
            if (list.isNotEmpty()) {
                transactionDao.insertAll(list)
                loadTransactionsForCurrentMonth()
                refreshMonthlySums()
                refreshCategoryExpense()
            }
        }
    }

    private fun currentMonth(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        return "%04d-%02d".format(y, m)
    }

    private fun android.content.ContentResolver.takePersistableUriPermissionSafely(uri: Uri) {
        runCatching {
            takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }
}
