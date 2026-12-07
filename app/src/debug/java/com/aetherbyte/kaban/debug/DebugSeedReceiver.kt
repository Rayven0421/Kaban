package com.aetherbyte.kaban.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aetherbyte.kaban.data.local.KabanDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DebugSeedReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface DebugSeedEntryPoint {
        fun database(): KabanDatabase
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != "com.aetherbyte.kaban.debug.SEED") return

        val count = intent.getIntExtra("count", 10000)
        val seed = intent.getLongExtra("seed", 42L)
        val pendingResult = goAsync()

        val appContext = context.applicationContext
        val entryPoint = EntryPointAccessors.fromApplication(appContext, DebugSeedEntryPoint::class.java)
        val db = entryPoint.database()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("DebugSeedReceiver", "Starting seed with count=$count, seed=$seed")
                DebugDataSeeder.seed(count, seed, db)
                Log.d("DebugSeedReceiver", "Seeding completed successfully.")
            } catch (e: Exception) {
                Log.e("DebugSeedReceiver", "Seeding failed", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
