package com.breakdex.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual class DriverFactory {
    actual fun create(): SqlDriver =
        NativeSqliteDriver(com.breakdex.db.BreakdexDb.Schema, "breakdex.db")
}
