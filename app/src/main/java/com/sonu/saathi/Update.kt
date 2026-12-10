package com.sonu.saathi

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

object Updater {
    fun check(ctx: Context, onResult: (Int?) -> Unit, onError: () -> Unit = {}) {
        AppUpdateManagerFactory.create(ctx).appUpdateInfo
            .addOnSuccessListener { info ->
                onResult(if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE)
                    info.availableVersionCode() else null)
            }.addOnFailureListener { onError() }
    }

    fun startUpdate(ctx: Context, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val manager = AppUpdateManagerFactory.create(ctx)
        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                try {
                    if (!manager.startUpdateFlowForResult(info, launcher,
                        AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build())) openPlayStore(ctx)
                } catch (_: Exception) { openPlayStore(ctx) }
            } else openPlayStore(ctx)
        }.addOnFailureListener { openPlayStore(ctx) }
    }

    fun resumeUpdate(ctx: Context, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val manager = AppUpdateManagerFactory.create(ctx)
        manager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                try {
                    if (!manager.startUpdateFlowForResult(info, launcher,
                        AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build())) openPlayStore(ctx)
                } catch (_: Exception) {
                    Toast.makeText(ctx, "अपडेट फिर से शुरू नहीं हो सका।", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun openPlayStore(ctx: Context) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${ctx.packageName}"))
                .setPackage("com.android.vending").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                ctx.startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                Toast.makeText(ctx, "Google Play नहीं खुल सका।", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
