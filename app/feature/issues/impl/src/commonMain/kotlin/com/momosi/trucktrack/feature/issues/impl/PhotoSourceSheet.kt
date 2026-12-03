package com.momosi.trucktrack.feature.issues.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.momosi.trucktrack.core.uilibrary.components.BottomSheet
import com.momosi.trucktrack.core.uilibrary.components.Icon
import com.momosi.trucktrack.core.uilibrary.components.Text
import com.momosi.trucktrack.core.uilibrary.icons.TruckTrackIcons
import com.momosi.trucktrack.core.uilibrary.theme.AppTheme
import com.momosi.trucktrack.core.uilibrary.theme.TruckTrackTheme
import com.momosi.trucktrack.feature.issues.impl.resources.Res
import com.momosi.trucktrack.feature.issues.impl.resources.photo_source_choose_from_gallery
import com.momosi.trucktrack.feature.issues.impl.resources.photo_source_take_photo
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PhotoSourceSheet(
    onTakePhoto: () -> Unit,
    onChooseFromGallery: () -> Unit,
    onDismiss: () -> Unit,
) {
    BottomSheet(onDismiss = onDismiss) {
        PhotoSourceSheetContent(
            onTakePhoto = onTakePhoto,
            onChooseFromGallery = onChooseFromGallery,
        )
    }
}

@Composable
private fun PhotoSourceSheetContent(
    onTakePhoto: () -> Unit,
    onChooseFromGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 8.dp),
    ) {
        PhotoSourceOption(
            icon = TruckTrackIcons.PhotoCamera,
            label = stringResource(Res.string.photo_source_take_photo),
            onClick = onTakePhoto,
            modifier = Modifier.testTag("photo_source_take_photo"),
        )
        PhotoSourceOption(
            icon = TruckTrackIcons.PhotoLibrary,
            label = stringResource(Res.string.photo_source_choose_from_gallery),
            onClick = onChooseFromGallery,
            modifier = Modifier.testTag("photo_source_choose_from_gallery"),
        )
    }
}

@Composable
private fun PhotoSourceOption(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Icon(
            imageVector = icon,
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = AppTheme.typography.bodyLarge,
            color = AppTheme.colors.onSurface,
        )
    }
}

@Preview
@Composable
private fun PhotoSourceSheetContentPreview() {
    TruckTrackTheme {
        PhotoSourceSheetContent(
            onTakePhoto = {},
            onChooseFromGallery = {},
            modifier = Modifier.background(AppTheme.colors.surfaceContainerLowest),
        )
    }
}
