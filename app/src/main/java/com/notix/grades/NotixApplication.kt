package com.notix.grades

import android.app.Application

class NotixApplication : Application() {
    val repository by lazy { com.notix.grades.data.NotixRepository(com.notix.grades.data.local.NotixDatabase.create(this).dao()) }
    val settings by lazy { com.notix.grades.data.SettingsRepository(this) }
}
