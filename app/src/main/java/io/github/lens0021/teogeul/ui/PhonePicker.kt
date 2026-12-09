package io.github.lens0021.teogeul.ui

import android.app.ActivityOptions
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.view.Display
import io.github.lens0021.teogeul.input.PhonePickerPlan

/** '휴대폰에서 입력 방식 선택' 버튼의 동작. */
object PhonePicker {
    /** 투명 액티비티를 기본 디스플레이(휴대폰 화면, 0)에서 열어 선택 창을 띄웁니다. */
    fun launchDirect(context: Context) {
        val intent =
            Intent(context, PickerOnPhoneActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            val options = ActivityOptions.makeBasic().setLaunchDisplayId(Display.DEFAULT_DISPLAY)
            context.startActivity(intent, options.toBundle())
        } catch (_: Exception) {
            context.startActivity(intent)
        }
    }

    /** 화면 상태에 따라 직접 띄우거나 알림을 보냅니다. */
    fun smartLaunch(context: Context) {
        val power = context.getSystemService(PowerManager::class.java)
        val keyguard = context.getSystemService(KeyguardManager::class.java)
        val action =
            PhonePickerPlan.decide(
                screenInteractive = power?.isInteractive ?: true,
                keyguardLocked = keyguard?.isKeyguardLocked ?: false,
                notificationsEnabled = PickerNotification.canPost(context),
            )
        when (action) {
            PhonePickerPlan.Action.DIRECT -> launchDirect(context)
            PhonePickerPlan.Action.NOTIFICATION -> PickerNotification.send(context)
            PhonePickerPlan.Action.DIRECT_NO_NOTIFICATION_PERMISSION -> launchDirect(context)
        }
    }
}
