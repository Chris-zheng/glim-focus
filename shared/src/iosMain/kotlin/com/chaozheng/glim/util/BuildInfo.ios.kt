package com.chaozheng.glim.util

import kotlin.native.Platform

actual val isDebugBuild: Boolean
    get() = Platform.isDebugBinary
