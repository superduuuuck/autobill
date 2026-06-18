package com.example.autobill

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.autobill.ui.navigation.AppNavGraph
import com.example.autobill.ui.theme.AutobillTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AutobillTheme {
                AppNavGraph()
            }
        }
    }
}
