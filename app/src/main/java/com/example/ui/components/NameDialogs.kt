package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppThemeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingNameDialog(
    currentName: String,
    onSave: (String) -> Unit
) {
    val colors = LocalAppThemeColors.current
    var nameInput by remember { mutableStateOf(currentName) }
    val dialogShape = RoundedCornerShape(28.dp)

    BasicAlertDialog(
        onDismissRequest = { /* mandatory onboarding */ },
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .frostedGlass(
                shape = dialogShape,
                colors = colors,
                baseColor = colors.glassBg,
                borderWidth = 1.3.dp,
                elevation = 24.dp,
                sheenAlphaMultiplier = 1.25f,
                accentBorderTint = colors.primary.copy(alpha = 0.35f)
            )
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .frostedGlass(
                        shape = CircleShape,
                        colors = colors,
                        baseColor = colors.inputFill,
                        borderWidth = 1.2.dp,
                        accentBorderTint = colors.primary.copy(alpha = 0.45f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Spt",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 21.sp,
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Введи Своё Имя",
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Добро пожаловать в ChatSptAi! Как к тебе обращаться?",
                color = colors.textSecondary,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                placeholder = { Text("Введи имя...", color = colors.textSecondary.copy(alpha = 0.6f)) },
                singleLine = true,
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 15.sp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.inputFill,
                    unfocusedContainerColor = colors.inputFill,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.glassRimBottom,
                    cursorColor = colors.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    val finalName = nameInput.trim().ifEmpty { "Пользователь" }
                    onSave(finalName)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Начать общение",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val colors = LocalAppThemeColors.current
    var nameInput by remember { mutableStateOf(currentName) }
    val dialogShape = RoundedCornerShape(26.dp)

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .frostedGlass(
                shape = dialogShape,
                colors = colors,
                baseColor = colors.glassBg,
                borderWidth = 1.2.dp,
                elevation = 22.dp,
                sheenAlphaMultiplier = 1.2f,
                accentBorderTint = colors.primary.copy(alpha = 0.3f)
            )
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Изменить имя",
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                placeholder = { Text("Введи имя...", color = colors.textSecondary.copy(alpha = 0.6f)) },
                singleLine = true,
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 15.sp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.inputFill,
                    unfocusedContainerColor = colors.inputFill,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.glassRimBottom,
                    cursorColor = colors.primary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.textSecondary)
                ) {
                    Text("Отмена", fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        val updated = nameInput.trim()
                        if (updated.isNotEmpty()) {
                            onSave(updated)
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Сохранить",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
