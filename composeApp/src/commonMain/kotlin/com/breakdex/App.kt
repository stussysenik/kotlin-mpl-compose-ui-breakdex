package com.breakdex

import androidx.compose.runtime.Composable
import com.breakdex.data.BreakdexRepository
import com.breakdex.data.DriverFactory
import com.breakdex.db.BreakdexDb
import com.breakdex.design.BreakdexTheme
import com.breakdex.di.appModule
import com.breakdex.di.platformModule
import com.breakdex.domain.fsrs.FsrsScheduler
import com.breakdex.ui.navigation.AppNavigation
import org.koin.compose.KoinApplication
import org.koin.core.context.startKoin

@Composable
fun App(driverFactory: DriverFactory) {
    KoinApplication(application = {
        modules(platformModule(driverFactory), appModule)
    }) {
        BreakdexTheme {
            AppNavigation()
        }
    }
}
