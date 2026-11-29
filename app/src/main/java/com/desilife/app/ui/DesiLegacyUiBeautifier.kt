package com.desilife.app.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

object DesiLegacyUiBeautifier {

    @JvmStatic
    fun wrapAndBeautify(activity: Activity, legacyRoot: View): FrameLayout {
        val outer = FrameLayout(activity)

        // Live animated backdrop behind every legacy screen!
        val backdrop = LiveBackdropView(activity)
        outer.addView(
            backdrop,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        // Safe-inset container
        val contentHolder = FrameLayout(activity).apply {
            setBackgroundColor(Color.TRANSPARENT)
            if (Build.VERSION.SDK_INT >= 21) {
                setOnApplyWindowInsetsListener { v, insets ->
                    v.setPadding(0, insets.systemWindowInsetTop, 0, insets.systemWindowInsetBottom)
                    insets
                }
            }
        }

        // Recursively modernize the legacy view hierarchy
        beautifyTree(activity, legacyRoot, depth = 0)

        contentHolder.addView(
            legacyRoot,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        outer.addView(
            contentHolder,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        return outer
    }

    private fun beautifyTree(activity: Activity, view: View, depth: Int) {
        // Make outer ScrollView & top root container transparent so live animated skyline shines through
        if (view is ScrollView) {
            view.setBackgroundColor(Color.TRANSPARENT)
            view.isVerticalScrollBarEnabled = false
        } else if (depth <= 1 && view is LinearLayout) {
            view.setBackgroundColor(Color.TRANSPARENT)
            view.setPadding(
                DesiTheme.dp(activity, 14),
                DesiTheme.dp(activity, 14),
                DesiTheme.dp(activity, 14),
                DesiTheme.dp(activity, 24)
            )
        } else if (view is LinearLayout && view.background != null) {
            // Upgrade flat legacy info boxes into frosted glass cards
            view.background = DesiPremiumFx.glassCardDrawable(
                activity,
                DesiTheme.BG_CARD_ALT,
                DesiTheme.BG_CARD,
                16,
                DesiTheme.BORDER_SUBTLE
            )
            view.elevation = DesiTheme.dp(activity, 3).toFloat()
            if (view.isClickable) {
                DesiPremiumFx.attach3DTiltPhysics(view)
            }
        }

        when (view) {
            is EditText -> {
                view.background = DesiTheme.rounded(DesiTheme.BG_CARD, 14, activity, strokeColor = DesiTheme.BORDER_GOLD)
                view.setTextColor(DesiTheme.TEXT_PRIMARY)
                view.setHintTextColor(DesiTheme.TEXT_SECONDARY)
            }
            is Button, is TextView -> {
                val tv = view as TextView
                val rawText = tv.text?.toString()?.trim().orEmpty()
                val isBackButton = rawText.contains("BACK", ignoreCase = true) || rawText.contains("CLOSE", ignoreCase = true)
                val isActionClickable = tv.isClickable || view is Button

                if (isActionClickable && rawText.isNotEmpty() && tv.background != null) {
                    if (isBackButton) {
                        tv.background = DesiPremiumFx.glassCardDrawable(
                            activity,
                            DesiTheme.BG_CARD_ALT,
                            DesiTheme.BG_SURFACE,
                            16,
                            DesiTheme.BORDER_GOLD
                        )
                        tv.setTextColor(DesiTheme.GOLD)
                    } else {
                        // Replace flat dull tan buttons with rich frosted glass + gold border + 3D tilt!
                        tv.background = DesiPremiumFx.glassCardDrawable(
                            activity,
                            DesiTheme.BG_CARD_ALT,
                            DesiTheme.BG_CARD,
                            16,
                            DesiTheme.BORDER_GOLD
                        )
                        tv.setTextColor(DesiTheme.TEXT_PRIMARY)
                        tv.gravity = Gravity.CENTER_VERTICAL or Gravity.START
                        tv.setPadding(
                            DesiTheme.dp(activity, 16),
                            DesiTheme.dp(activity, 13),
                            DesiTheme.dp(activity, 16),
                            DesiTheme.dp(activity, 13)
                        )
                    }
                    tv.typeface = Typeface.create("sans-serif", Typeface.BOLD)
                    tv.elevation = DesiTheme.dp(activity, 3).toFloat()
                    DesiPremiumFx.attach3DTiltPhysics(tv)
                } else if (tv.background is GradientDrawable || tv.background is ColorDrawable) {
                    // Static legacy dark green stat card -> Frosted Glass Card
                    val bgColor = (tv.background as? ColorDrawable)?.color
                    if (bgColor != Color.TRANSPARENT) {
                        tv.background = DesiPremiumFx.glassCardDrawable(
                            activity,
                            DesiTheme.BG_CARD_ALT,
                            DesiTheme.BG_SURFACE,
                            14,
                            DesiTheme.BORDER_SUBTLE
                        )
                        tv.setPadding(
                            DesiTheme.dp(activity, 14),
                            DesiTheme.dp(activity, 11),
                            DesiTheme.dp(activity, 14),
                            DesiTheme.dp(activity, 11)
                        )
                    }
                }
            }
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                beautifyTree(activity, view.getChildAt(i), depth + 1)
            }
        }
    }
}
