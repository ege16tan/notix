package com.notix.grades

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.notix.grades.ui.NotixViewModel
import com.notix.grades.ui.NotixApp
import com.notix.grades.ui.theme.NotixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotixTheme {
                val app = application as NotixApplication
                val vm: NotixViewModel = viewModel(factory = NotixViewModel.factory(app))
                NotixApp(vm)
            }
        }
    }
}
