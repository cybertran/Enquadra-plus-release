package com.cybertran.enquadraplus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.cybertran.enquadraplus.R

/** Brand mark and low-noise content surface shared by operational screens. */
@Composable
internal fun InstitutionalMark(modifier: Modifier = Modifier) {
    // Transparent Lâminas E+ vector monogram: no raster halo or mismatched box.
    Image(
        painter = painterResource(R.drawable.enquadra_mark),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(38.dp),
    )
}

@Composable
internal fun InstitutionalPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}
