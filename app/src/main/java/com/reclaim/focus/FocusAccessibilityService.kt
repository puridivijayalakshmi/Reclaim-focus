package com.reclaim.focus

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class FocusAccessibilityService : AccessibilityService() {

    companion object {
        const val PREFS_NAME = "reclaim_focus_prefs"
        const val KEY_BLOCK_SHORTS = "block_shorts"
        const val KEY_BLOCK_REELS = "block_reels"
        const val KEY_YT_STUDY_MODE = "yt_study_mode"
        const val KEY_ALLOWED_CHANNELS = "allowed_channels"
        const val DEFAULT_CHANNELS = "khan academy,3blue1brown,physics wallah,crashcourse"
    }

    private var lastBlockTime = 0L
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        val root = rootInActiveWindow ?: return

        val now = System.currentTimeMillis()
        if (now - lastBlockTime < 1200L) return

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val blockShorts = prefs.getBoolean(KEY_BLOCK_SHORTS, true)
        val blockReels = prefs.getBoolean(KEY_BLOCK_REELS, true)
        val studyMode = prefs.getBoolean(KEY_YT_STUDY_MODE, false)

        when (pkg) {
            "com.google.android.youtube" -> {
                if (blockShorts && isYouTubeShortsOpen(root)) {
                    blockNow("Shorts blocked — stay focused!")
                } else if (studyMode && isDisallowedYouTubeChannel(root, prefs.getString(KEY_ALLOWED_CHANNELS, DEFAULT_CHANNELS) ?: DEFAULT_CHANNELS)) {
                    blockNow("Only study channels are allowed right now")
                }
            }
            "com.instagram.android" -> {
                if (blockReels && isInstagramReelsOpen(root)) {
                    blockNow("Reels blocked — back to work!")
                }
            }
        }
    }

    private fun isYouTubeShortsOpen(root: AccessibilityNodeInfo): Boolean {
        val shortsViewIds = listOf(
            "com.google.android.youtube:id/reel_player_page_container",
            "com.google.android.youtube:id/reel_recycler",
            "com.google.android.youtube:id/reel_watch_fragment_root"
        )
        return shortsViewIds.any { id ->
            try {
                root.findAccessibilityNodeInfosByViewId(id).isNotEmpty()
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun isInstagramReelsOpen(root: AccessibilityNodeInfo): Boolean {
        return try {
            root.findAccessibilityNodeInfosByViewId("com.instagram.android:id/clips_viewer_view_pager")
                .isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    private fun isDisallowedYouTubeChannel(root: AccessibilityNodeInfo, rawAllowed: String): Boolean {
        val allowedChannels = rawAllowed
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()

        if (allowedChannels.isEmpty()) return false

        val channelNodes = try {
            root.findAccessibilityNodeInfosByViewId("com.google.android.youtube:id/channel_name")
        } catch (_: Exception) {
            emptyList()
        }
        if (channelNodes.isEmpty()) return false

        val detectedName = channelNodes
            .mapNotNull { it.text?.toString()?.trim()?.lowercase() }
            .firstOrNull { it.isNotEmpty() } ?: return false

        return allowedChannels.none { allowed -> detectedName.contains(allowed) }
    }

    private fun blockNow(message: String) {
        lastBlockTime = System.currentTimeMillis()
        performGlobalAction(GLOBAL_ACTION_BACK)
        mainHandler.post {
            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInterrupt() {
        // Required override
    }
}
