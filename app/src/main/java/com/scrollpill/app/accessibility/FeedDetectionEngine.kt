package com.scrollpill.app.accessibility

import android.view.accessibility.AccessibilityNodeInfo
import com.scrollpill.app.domain.AppSource

/**
 * Resilient feed detector that identifies short-form video feeds
 * by analyzing layout structure rather than relying on fragile view IDs.
 */
object FeedDetectionEngine {

    private const val INSTAGRAM_PKG = "com.instagram.android"
    private const val YOUTUBE_PKG = "com.google.android.youtube"

    // Known container class names for vertical pagers / recyclers
    private val VERTICAL_PAGER_CLASSES = setOf(
        "androidx.viewpager2.widget.ViewPager2",
        "androidx.recyclerview.widget.RecyclerView",
        "android.support.v7.widget.RecyclerView",
        "X.0Ke", // Instagram internal ViewPager
    )

    // Feed marker resource ID fragments (partial match)
    private val REELS_MARKERS = listOf(
        "reel_viewer",
        "clips_viewer",
        "reels_tray",
        "reel_feed",
        "shorts_video",
        "reel_pager",
    )

    fun detectSource(packageName: String?): AppSource? = when (packageName) {
        INSTAGRAM_PKG -> AppSource.INSTAGRAM
        YOUTUBE_PKG -> AppSource.YOUTUBE
        else -> null
    }

    /**
     * Determines if the current window contains a short-form video feed
     * by walking the accessibility tree looking for vertical pager containers
     * and feed-specific resource ID markers.
     */
    fun isShortFormFeed(rootNode: AccessibilityNodeInfo?, packageName: String?): Boolean {
        if (rootNode == null || packageName == null) return false
        return when (packageName) {
            INSTAGRAM_PKG -> detectInstagramReels(rootNode)
            YOUTUBE_PKG -> detectYoutubeShorts(rootNode)
            else -> false
        }
    }

    private fun detectInstagramReels(root: AccessibilityNodeInfo): Boolean {
        return findNodeWithMarker(root, REELS_MARKERS) ||
                findVerticalPagerInTree(root, maxDepth = 8)
    }

    private fun detectYoutubeShorts(root: AccessibilityNodeInfo): Boolean {
        // YouTube Shorts uses a vertical ViewPager2 with "shorts" in resource IDs
        return findNodeWithMarker(root, listOf("shorts", "reel_")) ||
                findVerticalPagerInTree(root, maxDepth = 8)
    }

    private fun findNodeWithMarker(
        node: AccessibilityNodeInfo,
        markers: List<String>,
        depth: Int = 0,
    ): Boolean {
        if (depth > 10) return false
        val viewId = node.viewIdResourceName.orEmpty().lowercase()
        val desc = node.contentDescription?.toString().orEmpty().lowercase()
        for (marker in markers) {
            if (viewId.contains(marker) || desc.contains(marker)) return true
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (findNodeWithMarker(child, markers, depth + 1)) {
                return true
            }
        }
        return false
    }

    private fun findVerticalPagerInTree(
        node: AccessibilityNodeInfo,
        maxDepth: Int,
        depth: Int = 0,
    ): Boolean {
        if (depth > maxDepth) return false
        val className = node.className?.toString().orEmpty()
        if (className in VERTICAL_PAGER_CLASSES && node.isScrollable) {
            return true
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (findVerticalPagerInTree(child, maxDepth, depth + 1)) {
                return true
            }
        }
        return false
    }
}
