package com.focusboard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.focusboard.app.ui.FocusBoardApp
import com.focusboard.app.ui.theme.FocusBoardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusBoardTheme {
                FocusBoardApp()
            }
        }
    }
}
