package com.breakdex.di

import com.breakdex.data.BreakdexRepository
import com.breakdex.data.DriverFactory
import com.breakdex.db.BreakdexDb
import com.breakdex.domain.fsrs.FsrsScheduler
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule = module {
    single { FsrsScheduler() }
    single { BreakdexDb(get<DriverFactory>().create()) }
    single { BreakdexRepository(get(), get()) }
}

fun platformModule(driverFactory: DriverFactory): Module = module {
    single { driverFactory }
}
