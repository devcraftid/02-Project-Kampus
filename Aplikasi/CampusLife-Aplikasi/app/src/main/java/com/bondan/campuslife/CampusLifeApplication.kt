package com.bondan.campuslife

import android.app.Application
import com.bondan.campuslife.data.local.AppDatabase
import com.bondan.campuslife.data.repository.ReminderRepository

class CampusLifeApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { ReminderRepository(database.reminderDao()) }
}
