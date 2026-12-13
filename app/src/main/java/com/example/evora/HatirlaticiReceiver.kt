
package com.example.evora

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.evora.data.AppDatabase

class HatirlaticiReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("reminderId", -1)
        if (id == -1) return

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getDatabase(context).reminderDao()
                val reminder = dao.getReminderById(id)

                if (reminder != null && reminder.isActive) {
                    EvoraNotificationHelper.kanalOlustur(context)
                    EvoraNotificationHelper.bildirimGoster(
                        context,
                        reminder.id,
                        reminder.title,
                        reminder.description.ifBlank { "Hatırlatma zamanın geldi!" }
                    )

                    dao.updateReminder(reminder.copy(isActive = false))
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
