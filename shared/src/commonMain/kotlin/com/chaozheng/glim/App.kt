package com.chaozheng.glim

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.data.FocusRepository
import com.chaozheng.glim.data.SkinRepository
import com.chaozheng.glim.data.createGlimDatabase
import com.chaozheng.glim.design.GlimTheme
import com.chaozheng.glim.ui.focus.FocusScreen
import com.chaozheng.glim.ui.home.HomeScreen

@Composable
fun App() {
    GlimTheme(darkTheme = isSystemInDarkTheme()) {
        Surface {
            val db = remember { createGlimDatabase() }
            val focusRepository = remember { FocusRepository(db.focusSessionDao()) }
            val catRepository = remember { CatRepository(db.catProfileDao()) }
            val skinRepository = remember { SkinRepository(db.skinOwnershipDao()) }
            var showFocus by remember { mutableStateOf(false) }

            if (showFocus) {
                FocusScreen(
                    focusRepository = focusRepository,
                    catRepository = catRepository,
                    skinRepository = skinRepository,
                    onFinish = { showFocus = false },
                )
            } else {
                HomeScreen(
                    focusRepository = focusRepository,
                    catRepository = catRepository,
                    onStartFocus = { showFocus = true },
                )
            }
        }
    }
}
