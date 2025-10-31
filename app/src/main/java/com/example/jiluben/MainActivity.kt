package com.example.jiluben

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.jiluben.ui.homeScreen
import com.example.jiluben.ui.theme.记鹿本Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            记鹿本Theme {
                homeScreen()
            }
        }
    }
}
