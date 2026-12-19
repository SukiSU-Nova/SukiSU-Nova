package com.sukisu.nova.ui.component.miuix

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme


@Composable
fun LogConsole(
    text: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        // BasicText with an explicit TextStyle: Miuix Text may merge the
        // theme text style over the fontFamily parameter, which breaks
        // monospace alignment of the ksud ASCII banner in the flash log
        // (see compose-miuix-ui/miuix#528).
        BasicText(
            modifier = Modifier.padding(16.dp),
            text = text,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = colorScheme.onSurfaceContainer,
            ),
        )
    }
}
