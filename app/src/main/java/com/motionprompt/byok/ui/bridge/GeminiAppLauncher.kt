package com.motionprompt.byok.ui.bridge

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object GeminiAppLauncher {

    private const val GEMINI_PACKAGE = "com.google.android.apps.bard"
    private const val GEMINI_WEB_URL = "https://gemini.google.com/app"

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun readClipboardText(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip ?: return null
        if (clip.itemCount <= 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()
    }

    fun copyAndOpenGeminiApp(context: Context, promptText: String) {
        copyToClipboard(context, "MotionPrompt", promptText)
        Toast.makeText(context, "Prompt copied! Paste in Gemini.", Toast.LENGTH_SHORT).show()

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(GEMINI_PACKAGE)
            ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        if (launchIntent != null) {
            try {
                context.startActivity(launchIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Fall through to web fallback
            }
        }

        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(GEMINI_WEB_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(webIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "Prompt copied. Open Gemini app or gemini.google.com/app to paste.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }
}
