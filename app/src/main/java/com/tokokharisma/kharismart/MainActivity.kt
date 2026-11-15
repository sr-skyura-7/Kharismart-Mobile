package com.tokokharisma.kharismart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tokokharisma.kharismart.ui.navigation.KharismartNavGraph
import com.tokokharisma.kharismart.ui.screens.lock.LockViewModel
import com.tokokharisma.kharismart.ui.theme.KharismartTheme

class MainActivity : ComponentActivity() {

    private val lockViewModel: LockViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = application as KharismartApp
                return LockViewModel(app.userRepository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KharismartTheme {
                KharismartNavGraph(lockViewModel = lockViewModel)
            }
        }
    }
}
