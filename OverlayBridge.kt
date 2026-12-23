package com.etour.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.webkit.JavascriptInterface

class OverlayBridge(private val ctx: Context) {

    @JavascriptInterface
    fun canDraw(): Boolean = Settings.canDrawOverlays(ctx)

    @JavascriptInterface
    fun requestPermission() {
        ctx.startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + ctx.packageName))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    @JavascriptInterface
    fun show(json: String): Boolean {
        if (!canDraw()) { requestPermission(); return false }
        val i = Intent(ctx, OverlayService::class.java).putExtra(OverlayService.EXTRA_JSON, json)
        if (android.os.Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
        return true
    }

    @JavascriptInterface
    fun update(json: String) {
        if (OverlayService.running && canDraw()) show(json)
    }

    /** নোটিফিকেশন চালু আছে কিনা (Android 13+ পারমিশন + সেটিংস দুটোই)। */
    @JavascriptInterface
    fun notifEnabled(): Boolean = try {
        androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    } catch (e: Exception) { true }

    /**
     * "অ্যালাউ করুন" বাটন: সিস্টেম ডায়ালগ আবার দেখানো গেলে সেটা, নইলে অ্যাপের নোটিফিকেশন সেটিংস পেজ খোলে।
     */
    @JavascriptInterface
    fun requestNotif() {
                val a = ctx as? android.app.Activity ?: return
        a.runOnUiThread {
            try {
                val perm = android.Manifest.permission.POST_NOTIFICATIONS
                if (android.os.Build.VERSION.SDK_INT >= 33 && a.shouldShowRequestPermissionRationale(perm)) {
                    a.requestPermissions(arrayOf(perm), 1)
                } else {
                    val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, a.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    a.startActivity(i)
                }
            } catch (e: Exception) {}
        }
    }

    @JavascriptInterface
    fun googleSignIn() {
        (ctx as? MainActivity)?.let { a -> a.runOnUiThread { a.startGoogle() } }
    }

    @JavascriptInterface
    fun readClipboard(): String {
        return try {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = cm.primaryClip
            if (clip != null && clip.itemCount > 0) clip.getItemAt(0).coerceToText(ctx).toString() else ""
        } catch (e: Exception) { "" }
    }

    @JavascriptInterface
    fun copyText(text: String): Boolean {
        return try {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("etour", text))
            true
        } catch (e: Exception) { false }
    }

    @JavascriptInterface
    fun setExternalId(uid: String) {
        try { com.onesignal.OneSignal.login(uid) } catch (e: Exception) {}
    }

    @JavascriptInterface
    fun clearExternalId() {
        try { com.onesignal.OneSignal.logout() } catch (e: Exception) {}
    }

    @JavascriptInterface
    fun hide() { ctx.stopService(Intent(ctx, OverlayService::class.java)) }
}
