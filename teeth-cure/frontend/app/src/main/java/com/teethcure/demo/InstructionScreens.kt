package com.teethcure.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.teethcure.demo.util.LocalSoundEffectPlayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class InstructionMarker(
    val xFraction: Float,
    val positive: Boolean,
)

private data class InstructionIllustrationPage(
    val assetPath: String,
    val caption: String,
    val buttonLabel: String,
    val markers: List<InstructionMarker>,
)

private val instructionIllustrationPages = listOf(
    InstructionIllustrationPage(
        assetPath = "instructions/1_bright.png",
        caption = "\uBC1D\uC740 \uACF3\uC5D0\uC11C \uC0C9\uC774 \uC788\uB294 \uCE6B\uC194\uB85C \uD50C\uB808\uC774 \uD569\uC2DC\uB2E4.",
        buttonLabel = "\uB2E4\uC74C\uC73C\uB85C",
        markers = listOf(
            InstructionMarker(xFraction = 0.25f, positive = true),
            InstructionMarker(xFraction = 0.75f, positive = false),
        ),
    ),
    InstructionIllustrationPage(
        assetPath = "instructions/2_fix.png",
        caption = "\uD654\uBA74\uC774 \uD754\uB4E4\uB9AC\uC9C0 \uC54A\uB3C4\uB85D \uB2E8\uB9D0\uAE30\uB97C \uC798 \uACE0\uC815\uD569\uC2DC\uB2E4.",
        buttonLabel = "\uB2E4\uC74C\uC73C\uB85C",
        markers = listOf(
            InstructionMarker(xFraction = 0.25f, positive = true),
            InstructionMarker(xFraction = 0.75f, positive = false),
        ),
    ),
    InstructionIllustrationPage(
        assetPath = "instructions/3_strength.png",
        caption = "\uB108\uBB34 \uD798\uC744 \uC8FC\uACE0 \uC774\uB97C \uB2E6\uC9C0 \uC54A\uB3C4\uB85D \uC8FC\uC758\uD569\uC2DC\uB2E4.",
        buttonLabel = "\uB2E4\uC74C\uC73C\uB85C",
        markers = listOf(
            InstructionMarker(xFraction = 0.25f, positive = true),
            InstructionMarker(xFraction = 0.75f, positive = false),
        ),
    ),
    InstructionIllustrationPage(
        assetPath = "instructions/4_size.png",
        caption = "\uD654\uBA74\uC5D0 \uC5BC\uAD74\uC774 \uC798 \uB098\uC624\uB3C4\uB85D \uD50C\uB808\uC774 \uD569\uC2DC\uB2E4.",
        buttonLabel = "OK",
        markers = listOf(
            InstructionMarker(xFraction = 1f / 6f, positive = true),
            InstructionMarker(xFraction = 0.5f, positive = false),
            InstructionMarker(xFraction = 5f / 6f, positive = false),
        ),
    ),
)

@Composable
fun InstructionPagerScreen(
    pageIndex: Int,
    onNext: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4FAFF))
            .padding(horizontal = 20.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (pageIndex in instructionIllustrationPages.indices) {
            InstructionIllustrationCard(
                page = instructionIllustrationPages[pageIndex],
                onNext = onNext,
            )
        } else {
            InstructionSummaryCard(onNext = onNext)
        }
    }
}

@Composable
private fun InstructionIllustrationCard(
    page: InstructionIllustrationPage,
    onNext: () -> Unit,
) {
    val bitmap = rememberImageBitmap(page.assetPath)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = "\uC0AC\uC6A9 \uC2DC \uC720\uC758\uC0AC\uD56D",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                ) {
                    page.markers.forEach { marker ->
                        InstructionMarkerBadge(
                            positive = marker.positive,
                            modifier = Modifier.offset(
                                x = maxWidth * marker.xFraction - 17.dp,
                            ),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFD7E5F3), RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "\uC0AC\uC6A9 \uC2DC \uC720\uC758\uC0AC\uD56D \uC774\uBBF8\uC9C0",
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.FillWidth,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("\uC774\uBBF8\uC9C0\uB97C \uBD88\uB7EC\uC624\uB294 \uC911\uC785\uB2C8\uB2E4.")
                        }
                    }
                }
            }

            Text(
                text = page.caption,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = Color(0xFF27445A),
            )

            val soundPlayer = LocalSoundEffectPlayer.current
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onNext()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(page.buttonLabel)
            }
        }
    }
}

@Composable
private fun InstructionSummaryCard(
    onNext: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = "\uC0AC\uC6A9 \uC2DC \uC720\uC758\uC0AC\uD56D\uC740 \uBA54\uC778 \uD654\uBA74 \uC67C\uCABD \uC544\uB798\uC758 \uD1B1\uB2C8\uBC14\uD034 \uBC84\uD2BC\uC744 \uB204\uB974\uBA74 \uB098\uC624\uB294 \uC635\uC158\uC5D0\uC11C \uC120\uD0DD\uD558\uC5EC \uB2E4\uC2DC\uBCFC \uC218 \uC788\uC2B5\uB2C8\uB2E4.",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = Color(0xFF27445A),
            )

            val soundPlayer = LocalSoundEffectPlayer.current
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onNext()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("OK")
            }
        }
    }
}

@Composable
private fun InstructionMarkerBadge(
    positive: Boolean,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (positive) Color(0xFF39B56A) else Color(0xFFE54C4C)
    val symbol = if (positive) "\u2713" else "X"

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = symbol,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
