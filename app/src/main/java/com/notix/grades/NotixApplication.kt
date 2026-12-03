package com.notix.grades

import android.app.Application
import com.notix.grades.data.NotixRepository
import com.notix.grades.data.local.NotixDatabase

class NotixApplication : Application() {
    val repository by lazy { NotixRepository(NotixDatabase.create(this).dao()) }
}
