package com.breakdex.data.dao

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

abstract class BreakdexDao {
    val io = Dispatchers.Default

    companion object {
        const val TAG = "BreakdexDao"
    }
}
