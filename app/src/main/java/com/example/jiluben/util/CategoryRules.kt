package com.example.jiluben.util

fun mapCategoryByName(name: String): String {
    val n = name.lowercase()

    // 餐饮
    if (listOf("麦当劳", "肯德基", "美团外卖", "饿了么", "星巴克", "奶茶", "咖啡", "餐饮", "外卖").any { n.contains(it.lowercase()) }) return "餐饮"
    // 购物
    if (listOf("淘宝", "天猫", "京东", "拼多多", "唯品会", "购物", "数码", "家居").any { n.contains(it.lowercase()) }) return "购物"
    // 交通
    if (listOf("滴滴", "高德打车", "地铁", "公交", "哈啰", "青桔", "美团单车", "出行", "加油").any { n.contains(it.lowercase()) }) return "交通"
    // 娱乐
    if (listOf("爱奇艺", "腾讯视频", "优酷", "B站", "游戏", "会员", "娱乐").any { n.contains(it.lowercase()) }) return "娱乐"
    // 通讯
    if (listOf("话费", "流量", "电信", "移动", "联通", "宽带").any { n.contains(it.lowercase()) }) return "通讯"
    // 医疗
    if (listOf("医院", "药店", "体检", "医保", "医疗").any { n.contains(it.lowercase()) }) return "医疗"
    // 超市
    if (listOf("沃尔玛", "盒马", "永辉", "家乐福", "山姆", "超市", "便利店", "全家", "711").any { n.contains(it.lowercase()) }) return "超市"
    // 居住
    if (listOf("房租", "水费", "电费", "燃气", "物业", "维修").any { n.contains(it.lowercase()) }) return "居住"

    return "其他"
}
