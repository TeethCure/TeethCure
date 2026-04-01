package com.teethcure.demo.brushing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.teethcure.demo.CharacterInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import com.teethcure.demo.util.LocalSoundEffectPlayer
import androidx.compose.ui.res.painterResource

@Composable
fun BrushingSuccessScreen(
    unlockedCharacter: CharacterInfo?,
    onGoHome: () -> Unit,
    onNext: ((CharacterInfo) -> Unit)? = null,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Background
        Image(
            painter = painterResource(id = com.teethcure.demo.R.drawable.main_bg),
            contentDescription = "배경",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Dialogue Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.White.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "양치 성공!",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF4FD3FF),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (unlockedCharacter != null)
                            "우와! 양치를 완벽하게 해냈어요!\n새로운 친구를 만났어요!"
                        else
                            "축하해요! 양치를 완벽하게 해냈어요!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF5C7792),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )

                    if (unlockedCharacter != null) {
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        AsyncImage(
                            model = unlockedCharacter.imageUrl.toImageModel(),
                            contentDescription = unlockedCharacter.name,
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFEAF4FF)),
                            contentScale = ContentScale.Fit,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = unlockedCharacter.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF16324F),
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "해금 완료!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4FD3FF),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Buttons
            if (unlockedCharacter != null && onNext != null) {
                val soundPlayer = LocalSoundEffectPlayer.current
                Button(
                    onClick = {
                        soundPlayer?.playClickSound()
                        onNext(unlockedCharacter)
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(64.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .border(
                            width = 4.dp,
                            color = Color(0xFFE2F6FF),
                            shape = RoundedCornerShape(32.dp)
                        ),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4FD3FF)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                ) {
                    Text(
                        text = "계속하기",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            val soundPlayer = LocalSoundEffectPlayer.current
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onGoHome()
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(
                        width = 4.dp,
                        color = if (unlockedCharacter != null && onNext != null) Color(0xFFFFF0F0) else Color(0xFFE2F6FF),
                        shape = RoundedCornerShape(32.dp)
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (unlockedCharacter != null && onNext != null) Color(0xFFFF9E9E) else Color(0xFF4FD3FF)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
            ) {
                Text(
                    text = "홈으로 돌아가기",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
fun BrushingFailureScreen(
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Background
        Image(
            painter = painterResource(id = com.teethcure.demo.R.drawable.main_bg),
            contentDescription = "배경",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // No Background Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                    Image(
                        painter = painterResource(id = com.teethcure.demo.R.drawable.fail_scribble),
                        contentDescription = "실패 엉망 아이콘",
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .aspectRatio(1f)
                            .padding(bottom = 32.dp),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "으아, 아쉬워요...",
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF7A7A),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "아파하는 친구를 구하지 못했어요.\n다시 도전해볼까요?",
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 16.sp,
                        color = Color(0xFF5C7792),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

            // Buttons
            val soundPlayer = LocalSoundEffectPlayer.current
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onRetry()
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(
                        width = 4.dp,
                        color = Color(0xFFE2F6FF),
                        shape = RoundedCornerShape(32.dp)
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4FD3FF)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
            ) {
                Text(
                    text = "다시 도전하기",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val soundPlayer = LocalSoundEffectPlayer.current
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onGoHome()
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(
                        width = 4.dp,
                        color = Color(0xFFFFF0F0),
                        shape = RoundedCornerShape(32.dp)
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9E9E)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
            ) {
                Text(
                    text = "홈으로 돌아가기",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

private fun String.toImageModel(): String {
    val trimmed = trim()
    return when {
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        else -> "file:///android_asset/$trimmed"
    }
}