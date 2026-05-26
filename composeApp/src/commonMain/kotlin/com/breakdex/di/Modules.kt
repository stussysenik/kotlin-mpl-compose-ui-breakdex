package com.breakdex.di

import com.breakdex.data.BreakdexRepository
import com.breakdex.data.DriverFactory
import com.breakdex.data.dao.*
import com.breakdex.db.BreakdexDb
import com.breakdex.domain.fsrs.FsrsScheduler
import com.breakdex.domain.state.BattleMachine
import com.breakdex.domain.state.LoadingStateMachine
import com.breakdex.domain.state.MoveDetailMachine
import com.breakdex.service.*
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule = module {
    single { FsrsScheduler() }
    single { BreakdexDb(get<DriverFactory>().create()) }
    single { BreakdexDb(get<DriverFactory>().create()).breakdexDbQueries }
    single { MovesDao(get()) }
    single { CombosDao(get()) }
    single { ReviewsDao(get()) }
    single { FsrsCardsDao(get()) }
    single { DecksDao(get()) }
    single { LabsDao(get()) }
    single { AchievementsDao(get()) }
    single { AuraDao(get()) }
    single { SetsDao(get()) }
    single { AssetManifestDao(get()) }
    single { AssetCopiesDao(get()) }
    single { SyncOperationsDao(get()) }
    single { SyncProvidersDao(get()) }
    single { SyncLogDao(get()) }
    single { ProvenanceEventsDao(get()) }
    single { MoveNoteEntriesDao(get()) }
    single { BattleResultsDao(get()) }
    single {
        BreakdexRepository(
            get(), get(), get(), get(), get(), get(), get(), get(),
            get(), get(), get(), get(), get(), get(), get(), get(), get(), get()
        )
    }
    single { SettingsService() }
    single { DeckService(get(), get(), get(), get()) }
    single { AchievementService(get(), get(), get()) }
    single { VideoService(get(), get(), get()) }
    single { ProvenanceService(get(), get()) }
    factory { BattleMachine() }
    factory { MoveDetailMachine() }
    factory { LoadingStateMachine() }
}

fun platformModule(driverFactory: DriverFactory): Module = module {
    single { driverFactory }
}
