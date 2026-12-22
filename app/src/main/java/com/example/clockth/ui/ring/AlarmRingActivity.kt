package com.example.clockth.ui.ring

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clockth.ClockthApp
import com.example.clockth.alarm.AlarmIntents
import com.example.clockth.alarm.AlarmRingingService
import com.example.clockth.data.FireKind
import com.example.clockth.ui.theme.ClockthTheme

class AlarmRingActivity : ComponentActivity() {
    private val requestedAlarmId = mutableLongStateOf(-1L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        turnScreenOn()
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = Unit
            },
        )

        requestedAlarmId.longValue = alarmId(intent)
        if (requestedAlarmId.longValue < 0L) {
            finish()
            return
        }

        val repo = (application as ClockthApp).container.repository
        enableEdgeToEdge()
        setContent {
            ClockthTheme(forceDark = true) {
                val requestedId by requestedAlarmId
                val sessions by AlarmRingingService.ringing.collectAsStateWithLifecycle()
                var sawSession by remember { mutableStateOf(false) }
                val shown = sessions.firstOrNull { it.alarm.id == requestedId } ?: sessions.lastOrNull()
                val ringViewModel: AlarmRingViewModel = viewModel(
                    factory = AlarmRingViewModel.factory(repo),
                )
                LaunchedEffect(sessions) {
                    if (sessions.isNotEmpty()) sawSession = true
                    if (sawSession && sessions.isEmpty()) finish()
                }
                LaunchedEffect(shown?.alarm?.id, shown?.alarm?.mathDifficulty) {
                    val current = shown ?: return@LaunchedEffect
                    ringViewModel.prepareForNext(current.alarm.mathDifficulty)
                }
                if (shown != null) {
                    AlarmRingScreen(
                        alarm = shown.alarm,
                        kind = shown.kind,
                        viewModel = ringViewModel,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val id = alarmId(intent)
        if (id >= 0L) requestedAlarmId.longValue = id
    }

    private fun turnScreenOn() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(KeyguardManager::class.java)
                .requestDismissKeyguard(this, null)
        }
    }

    companion object {
        private fun alarmId(intent: Intent): Long {
            return intent.getLongExtra(AlarmIntents.EXTRA_ALARM_ID, -1L)
        }

        fun intent(context: Context, alarmId: Long, kind: FireKind): Intent {
            return Intent(context, AlarmRingActivity::class.java).apply {
                putExtra(AlarmIntents.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmIntents.EXTRA_KIND, kind.name)
            }
        }
    }
}
