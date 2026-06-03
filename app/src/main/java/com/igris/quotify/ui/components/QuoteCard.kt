package com.igris.quotify.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.igris.quotify.data.repository.Quote

@Composable
fun QuoteCard(
    quote: Quote,
    modifier: Modifier = Modifier
) {
    val accentColor = MaterialTheme.colorScheme.primary

    AnimatedContent(
        targetState = quote,
        transitionSpec = {
            (fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 6 })
                .togetherWith(fadeOut(tween(250)) + slideOutVertically(tween(250)) { -it / 6 })
        },
        label = "quote_anim",
        modifier = modifier
    ) { q ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Decorative left accent bar
                val barColor = accentColor
                Text(
                    text = "\u201C",   // opening curly quote
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 64.sp,
                        color = accentColor,
                        lineHeight = 48.sp
                    ),
                    modifier = Modifier.height(48.dp)
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = q.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.height(24.dp))

                // Divider line
                val dividerColor = accentColor.copy(alpha = 0.4f)
                Text(
                    text = "— ${q.author}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .drawBehind {
                            drawLine(
                                color = dividerColor,
                                start = Offset(0f, -8.dp.toPx()),
                                end = Offset(48.dp.toPx(), -8.dp.toPx()),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        .padding(top = 4.dp)
                )
            }
        }
    }
}