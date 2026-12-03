package com.momosi.trucktrack.core.uilibrary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIActivityViewController
import platform.UIKit.popoverPresentationController

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberTextSharer(): (String) -> Unit {
    val viewController = LocalUIViewController.current
    return remember(viewController) {
        { text ->
            val shareController = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
            shareController.popoverPresentationController?.let { popover ->
                val anchorView = viewController.view
                popover.sourceView = anchorView
                popover.sourceRect = anchorView.bounds.useContents {
                    CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0)
                }
            }
            viewController.presentViewController(shareController, animated = true, completion = null)
        }
    }
}
