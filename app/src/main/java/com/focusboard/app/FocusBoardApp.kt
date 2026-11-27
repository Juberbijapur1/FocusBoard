package com.focusboard.app

import android.app.Application
import com.focusboard.app.data.FocusBoardDatabase

class FocusBoardApp : Application() {

    val database: FocusBoardDatabase by lazy { FocusBoardDatabase.build(this) }
}
