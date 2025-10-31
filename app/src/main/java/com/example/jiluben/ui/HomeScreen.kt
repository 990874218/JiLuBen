package com.example.jiluben.ui

import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.AlertDialog
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jiluben.model.Transaction
import com.example.jiluben.viewmodel.TransactionViewModel
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import java.util.Calendar

@Composable
fun homeScreen(transactionViewModel: TransactionViewModel = viewModel()) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val income by transactionViewModel.incomeSum.collectAsState()
    val expense by transactionViewModel.expenseSum.collectAsState()
    val month by transactionViewModel.month.collectAsState()

    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Transaction?>(null) }
    val ctx = LocalContext.current
    var showCharts by remember { mutableStateOf(false) }

    val alipayPicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) transactionViewModel.importFromCsv(ctx, uri, "alipay")
        }
    val wechatPicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) transactionViewModel.importFromCsv(ctx, uri, "wechat")
        }

    val createCsv =
        rememberLauncherForActivityResult(
            contract =
                androidx.activity.result.contract.ActivityResultContracts
                    .CreateDocument("text/csv"),
        ) { uri ->
            if (uri != null) {
                transactionViewModel.getCurrentMonthTransactions { list ->
                    val resolver = ctx.contentResolver
                    resolver.openOutputStream(uri)?.use { out ->
                        com.example.jiluben.util.CsvExporter
                            .export(list, out)
                    }
                }
            }
        }

    val exportJsonLauncher =
        rememberLauncherForActivityResult(
            contract =
                androidx.activity.result.contract.ActivityResultContracts
                    .CreateDocument("application/json"),
        ) { uri ->
            if (uri != null) {
                transactionViewModel.exportAllToJson(ctx, uri)
            }
        }

    val importJsonLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                transactionViewModel.importFromJson(ctx, uri)
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = { Text("账单列表 $month") },
                actions = {
                    var showMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "更多")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            alipayPicker.launch(arrayOf("text/csv", "text/*", "application/*"))
                        }) { Text("导入支付宝") }
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            wechatPicker.launch(arrayOf("text/csv", "text/*", "application/*"))
                        }) { Text("导入微信") }
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                ctx,
                                { _, y, m, _ ->
                                    transactionViewModel.setMonth(
                                        "%04d-%02d".format(
                                            y,
                                            m + 1,
                                        ),
                                    )
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH),
                            ).show()
                        }) { Text("选择月份") }
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            val cal = Calendar.getInstance()
                            transactionViewModel.setMonth(
                                "%04d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1),
                            )
                        }) { Text("本月") }
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            val filename = "账单_$month.csv"
                            createCsv.launch(filename)
                        }) { Text("导出CSV") }
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.CHINA).format(java.util.Date())
                            exportJsonLauncher.launch("backup_$ts.json")
                        }) { Text("备份JSON") }
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            importJsonLauncher.launch(arrayOf("application/json", "text/json", "text/*"))
                        }) { Text("恢复JSON") }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(modifier = Modifier.navigationBarsPadding(), onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        },
    ) { padding ->
        if (!showCharts) {
            LazyColumn(modifier = Modifier.padding(padding)) {
                item {
                    rowStats(income = income, expense = expense)
                    Divider()
                }
                item {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        TextButton(onClick = { showCharts = true }) { Text("查看比例") }
                    }
                    Divider()
                }
                items(transactions) { t ->
                    Row(
                        modifier =
                            Modifier
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .clickable { editing = t },
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.name)
                            val dateText =
                                java.text.SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    java.util.Locale.CHINA,
                                ).format(java.util.Date(t.time))
                            val typeLabel = if (t.type == "收入") "收入" else "支出"
                            Text("${t.category} · $typeLabel · $dateText")
                        }
                        val isIncome = t.type == "收入"
                        val sign = if (isIncome) "+" else "−"
                        val color =
                            if (isIncome) {
                                androidx.compose.ui.graphics.Color(0xFFD32F2F)
                            } else {
                                androidx.compose.ui.graphics.Color(0xFF2E7D32)
                            }
                        Text(
                            text = "$sign${"%.2f".format(t.amount)}",
                            color = color,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                    Divider()
                }
            }
        } else {
            chartsScreen(
                data = transactions,
                onBack = { showCharts = false },
            )
        }
    }

    LaunchedEffect(Unit) { transactionViewModel.loadTransactionsForCurrentMonth() }
    LaunchedEffect(month) { transactionViewModel.loadTransactionsForCurrentMonth() }

    if (showAdd) {
        addTransactionDialog(
            onDismiss = { showAdd = false },
            onSubmit = { type, category, name, amount, note, timeMillis ->
                transactionViewModel.addTransaction(
                    Transaction(
                        type = type,
                        category =
                            category.ifBlank {
                                com.example.jiluben.util
                                    .mapCategoryByName(name)
                            },
                        name = name,
                        amount = amount,
                        time = timeMillis,
                        note = note,
                    ),
                )
                showAdd = false
            },
        )
    }

    editing?.let { current ->
        editTransactionDialog(
            initial = current,
            onDismiss = { editing = null },
            onUpdate = { updated ->
                transactionViewModel.updateTransaction(updated)
                editing = null
            },
            onDelete = {
                transactionViewModel.deleteTransaction(current)
                editing = null
            },
        )
    }
}

@Composable
private fun addTransactionDialog(
    onDismiss: () -> Unit,
    onSubmit: (type: String, category: String, name: String, amount: Double, note: String?, timeMillis: Long) -> Unit,
) {
    var type by remember { mutableStateOf("支出") }
    var category by remember { mutableStateOf("餐饮") }
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val ctx = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加账单") },
        text = {
            Column {
                Row {
                    TextButton(onClick = {
                        type = "支出"
                    }) { Text(if (type == "支出") "【支出】" else "支出") }
                    TextButton(onClick = {
                        type = "收入"
                    }) { Text(if (type == "收入") "【收入】" else "收入") }
                }
                categoryDropdown(value = category, onValueChange = { category = it })
                val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.CHINA).format(java.util.Date(dateMillis))
                Row {
                    TextButton(onClick = {
                        val cal = java.util.Calendar.getInstance().apply { timeInMillis = dateMillis }
                        android.app.DatePickerDialog(
                            ctx,
                            { _, y, m, d ->
                                val c = java.util.Calendar.getInstance()
                                c.set(y, m, d, 0, 0, 0)
                                c.set(java.util.Calendar.MILLISECOND, 0)
                                dateMillis = c.timeInMillis
                            },
                            cal.get(java.util.Calendar.YEAR),
                            cal.get(java.util.Calendar.MONTH),
                            cal.get(java.util.Calendar.DAY_OF_MONTH),
                        ).show()
                    }) { Text("日期：$dateStr") }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名称/对方") },
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("金额") },
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注(可选)") },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toDoubleOrNull() ?: return@TextButton
                val finalCategory =
                    if (category.isBlank()) {
                        com.example.jiluben.util
                            .mapCategoryByName(name)
                    } else {
                        category
                    }
                onSubmit(type, finalCategory, name, amount, note.ifBlank { null }, dateMillis)
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
private fun rowStats(
    income: Double,
    expense: Double,
) {
    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        statCard(title = "本月收入", value = income)
        Spacer(modifier = Modifier.padding(8.dp))
        statCard(title = "本月支出", value = expense)
    }
}

@Composable
private fun statCard(
    title: String,
    value: Double,
) {
    Card(elevation = 2.dp) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title)
            Text("￥${"%.2f".format(value)}")
        }
    }
}

@Composable
private fun pieChartSection(data: List<com.example.jiluben.model.CategorySum>) {
    if (data.isEmpty()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("按分类支出")
            Text("暂无数据")
        }
        return
    }
    Box(modifier = Modifier
        .padding(16.dp)
        .height(350.dp)) {
        AndroidView(
            factory = { context ->
                PieChart(context).apply {
                    description.isEnabled = false
                    isRotationEnabled = false
                    setUsePercentValues(true)  // 使用百分比显示
                    legend.isEnabled = true
                    setDrawEntryLabels(true)  // 启用标签显示
                    
                    // 设置图例位置，避免与饼图重叠
                    legend.verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM
                    legend.horizontalAlignment = com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER
                    legend.orientation = com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL
                    legend.setDrawInside(false)
                    legend.yOffset = 10f
                    
                    // 设置饼图中心文本
                    setCenterText("分类比例")
                    setCenterTextSize(14f)
                    isDrawHoleEnabled = true
                    setHoleColor(android.graphics.Color.TRANSPARENT)
                    
                    // 设置动画
                    animateY(1000)
                }
            },
            update = { chart ->
                val entries = data.map { PieEntry(it.total.toFloat(), it.category) }
                val dataSet =
                    PieDataSet(entries, "分类支出").apply {
                        colors = ColorTemplate.MATERIAL_COLORS.toList()
                        valueTextSize = 14f
                        valueTextColor = android.graphics.Color.BLACK
                        sliceSpace = 3f  // 切片之间的间距
                        setValueFormatter(object : ValueFormatter() {
                            override fun getFormattedValue(value: Float): String {
                                return String.format("%.1f%%", value)
                            }
                        })
                        // 设置标签显示位置
                        yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
                        xValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
                        valueLinePart1Length = 0.5f
                        valueLinePart2Length = 0.4f
                        valueLineColor = android.graphics.Color.BLACK
                        valueLineWidth = 1f
                    }
                chart.data = PieData(dataSet)
                chart.highlightValues(null)
                chart.invalidate()
            },
        )
    }
}

@Composable
private fun chartsScreen(
    data: List<com.example.jiluben.model.Transaction>,
    onBack: () -> Unit,
) {
    val expenseData = data.filter { it.type == "支出" }
        .groupBy { it.category }
        .map { (k, v) -> com.example.jiluben.model.CategorySum(category = k, total = v.sumOf { it.amount }) }
        .sortedByDescending { it.total }

    val incomeData = data.filter { it.type == "收入" }
        .groupBy { it.category }
        .map { (k, v) -> com.example.jiluben.model.CategorySum(category = k, total = v.sumOf { it.amount }) }
        .sortedByDescending { it.total }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("分类比例") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { inner ->
        LazyColumn(modifier = Modifier.padding(inner)) {
            item {
                Column {
                    Text("支出", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), 
                        style = androidx.compose.material.MaterialTheme.typography.h6)
                    val totalExpense = expenseData.sumOf { it.total }
                    if (totalExpense > 0) {
                        Text("总计: ￥${"%.2f".format(totalExpense)}", 
                            modifier = Modifier.padding(horizontal = 16.dp),
                            style = androidx.compose.material.MaterialTheme.typography.body2)
                    }
                    pieChartSection(data = expenseData)
                }
                Divider()
            }
            item {
                Column {
                    Text("收入", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = androidx.compose.material.MaterialTheme.typography.h6)
                    val totalIncome = incomeData.sumOf { it.total }
                    if (totalIncome > 0) {
                        Text("总计: ￥${"%.2f".format(totalIncome)}", 
                            modifier = Modifier.padding(horizontal = 16.dp),
                            style = androidx.compose.material.MaterialTheme.typography.body2)
                    }
                    pieChartSection(data = incomeData)
                }
                Divider()
            }
        }
    }
}

@Composable
private fun editTransactionDialog(
    initial: Transaction,
    onDismiss: () -> Unit,
    onUpdate: (Transaction) -> Unit,
    onDelete: () -> Unit,
) {
    var type by remember { mutableStateOf(initial.type) }
    var category by remember { mutableStateOf(initial.category) }
    var name by remember { mutableStateOf(initial.name) }
    var amountText by remember { mutableStateOf(initial.amount.toString()) }
    var note by remember { mutableStateOf(initial.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑账单") },
        text = {
            Column {
                Row {
                    TextButton(onClick = {
                        type = "支出"
                    }) { Text(if (type == "支出") "【支出】" else "支出") }
                    TextButton(onClick = {
                        type = "收入"
                    }) { Text(if (type == "收入") "【收入】" else "收入") }
                }
                categoryDropdown(value = category, onValueChange = { category = it })
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名称/对方") },
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("金额") },
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注(可选)") },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toDoubleOrNull() ?: return@TextButton
                val finalCategory =
                    if (category.isBlank()) {
                        com.example.jiluben.util
                            .mapCategoryByName(name)
                    } else {
                        category
                    }
                onUpdate(
                    initial.copy(
                        type = type,
                        category = finalCategory,
                        name = name,
                        amount = amount,
                        note = note.ifBlank { null },
                    ),
                )
            }) { Text("保存") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text("删除") }
                TextButton(onClick = onDismiss) { Text("取消") }
            }
        },
    )
}

@Composable
private fun categoryDropdown(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "分类",
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it) },
            label = { Text(label) },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                }
            },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            com.example.jiluben.util.Categories.presets.forEach { c ->
                DropdownMenuItem(onClick = {
                    onValueChange(c)
                    expanded = false
                }) { Text(c) }
            }
        }
    }
}
