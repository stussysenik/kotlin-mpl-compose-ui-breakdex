package com.breakdex

import androidx.compose.ui.window.ComposeUIViewController
import com.breakdex.data.DriverFactory

fun MainViewController() = ComposeUIViewController(
    configure = { enforceStrictPlistSanityCheck = false }
) {
    App(DriverFactory())
}
