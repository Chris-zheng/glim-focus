package com.chaozheng.glim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.chaozheng.glim.util.ActivityHolder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ActivityHolder.current = this
        setContent { App() }
    }

    override fun onDestroy() {
        if (ActivityHolder.current === this) ActivityHolder.current = null
        super.onDestroy()
    }
}
