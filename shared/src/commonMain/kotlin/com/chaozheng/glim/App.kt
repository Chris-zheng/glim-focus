package com.chaozheng.glim

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.createGlimDatabase
import com.chaozheng.glim.design.GlimTheme
import com.chaozheng.glim.ui.home.HomeScreen

@Composable
fun App() {
    GlimTheme(darkTheme = isSystemInDarkTheme()) {
        Surface {
            val db = remember { createGlimDatabase() }
            HomeScreen(
                focusRepository = remember { FocusRepository(db.focusSessionDao()) },
                catRepository = remember { CatRepository(db.catProfileDao()) },
            )
        }
    }
}
