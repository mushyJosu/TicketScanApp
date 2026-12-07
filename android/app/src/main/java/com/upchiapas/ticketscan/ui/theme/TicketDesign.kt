package com.upchiapas.ticketscan.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.ticketscan.R

internal val TicketBackground = Color(0xFFF5F8F6)
internal val TicketInk = Color(0xFF122C25)
internal val TicketMuted = Color(0xFF60746C)
internal val TicketGreen = Color(0xFF087F5B)
internal val TicketMint = Color(0xFFDDF3E8)
internal val TicketLine = Color(0xFFDCE7E1)
internal val TicketDark = Color(0xFF102B25)
internal val TicketRed = Color(0xFFB84242)
internal val TicketPink = Color(0xFFFBE6E6)

@OptIn(ExperimentalTextApi::class)
private val Inter = FontFamily(
    Font(R.font.inter, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.inter, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

@Composable
fun TicketTheme(content: @Composable () -> Unit) {
    val base = TextStyle(fontFamily = Inter, fontSize = 15.sp, lineHeight = 21.sp)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = TicketGreen, onPrimary = Color.White, secondary = TicketMint,
            onSecondary = TicketInk, background = TicketBackground, onBackground = TicketInk,
            surface = Color.White, onSurface = TicketInk, onSurfaceVariant = TicketMuted,
            outline = TicketLine, error = TicketRed, errorContainer = TicketPink,
        ),
        typography = Typography(
            bodyLarge = base, bodyMedium = base.copy(fontSize = 14.sp, lineHeight = 19.sp),
            bodySmall = base.copy(fontSize = 12.sp, lineHeight = 16.sp),
            titleLarge = base.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
            headlineSmall = base.copy(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
            headlineMedium = base.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
            labelLarge = base.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
            labelMedium = base.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
            labelSmall = base.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp),
        ),
        content = content,
    )
}

@Composable
internal fun TicketPage(
    spacing: Int = 13,
    top: Int = 18,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = TicketBackground, contentColor = TicketInk) {
        Column(Modifier.systemBarsPadding().imePadding()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = top.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.dp),
                content = content,
            )
            bottomBar?.invoke()
        }
    }
}

@Composable
internal fun TicketHeading(title: String, subtitle: String? = null, eyebrow: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (eyebrow != null) Text(eyebrow, color = TicketGreen, style = MaterialTheme.typography.labelSmall)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (subtitle != null) Text(subtitle, color = TicketMuted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun TicketBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier.size(58.dp).background(TicketGreen, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) { Text("TS", color = Color.White, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp)) }
        Column {
            Text("TicketScan", style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp))
            Text("FINANZAS PERSONALES", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TicketMuted)
        }
    }
}

@Composable
internal fun TicketButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    secondary: Boolean = false,
    destructive: Boolean = false,
) {
    Button(
        onClick = onClick, modifier = modifier.heightIn(min = 54.dp), enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                destructive -> TicketRed
                secondary -> TicketMint
                else -> TicketGreen
            },
            contentColor = if (secondary) TicketGreen else Color.White,
        ),
    ) { Text(label, style = MaterialTheme.typography.labelLarge) }
}

@Composable
internal fun TicketField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    hint: String = "",
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TicketMuted)
        BasicTextField(
            value = value, onValueChange = onChange, enabled = enabled, singleLine = singleLine,
            modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TicketInk),
            keyboardOptions = keyboardOptions, visualTransformation = visualTransformation,
            cursorBrush = SolidColor(TicketGreen),
            decorationBox = { field ->
                Box(
                    Modifier.fillMaxWidth().heightIn(min = if (singleLine) 50.dp else 92.dp)
                        .background(Color.White, RoundedCornerShape(12.dp)).padding(horizontal = 15.dp, vertical = 12.dp),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty() && hint.isNotEmpty()) Text(hint, color = TicketInk)
                    field()
                }
            },
        )
    }
}

@Composable
internal fun TicketCard(
    modifier: Modifier = Modifier.fillMaxWidth(),
    color: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier, shape = RoundedCornerShape(18.dp), color = color, contentColor = TicketInk) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable
internal fun TicketNotice(message: String, error: Boolean = false) {
    TicketCard(color = if (error) TicketPink else TicketMint) {
        Text(message, style = MaterialTheme.typography.labelMedium, color = if (error) TicketRed else TicketGreen)
    }
}

@Composable
internal fun TicketSymbol(symbol: String, error: Boolean = false, size: Int = 100) {
    Box(
        Modifier.size(size.dp).background(if (error) TicketPink else TicketMint, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, color = if (error) TicketRed else TicketGreen, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
internal fun TicketCenteredTitle(title: String, explanation: String) {
    Text(title, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall)
    Text(explanation, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = TicketMuted)
}
