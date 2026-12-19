package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
internal fun StudioEditMonetizationSection(
    isMonetized: Boolean,
    onMonetizedChange: (Boolean) -> Unit,
    priceUsd: Double,
    customPriceInput: String,
    onSelectPricePreset: (Double) -> Unit,
    onCustomPriceChange: (String) -> Unit,
    isDark: Boolean,
    softAmberBg: Color,
    amberInk: Color,
    amberSubInk: Color,
    borderlessFieldColors: TextFieldColors
) {
    EditSectionCard(
        title = "Monetizasyon & Peman",
        subtitle = "Defini si kontni an gratis oswa peye pou debloke",
        icon = Icons.Default.MonetizationOn,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMonetized) "Peman pou Gade (Peye Pou Aksè)" else "Kontni Gratis (Aksè Lib)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = if (isMonetized) "Itilizatè yo dwe peye pou debloke tout kontni an" else "Nenpòt moun ka gade kontni sa a san peye",
                        fontSize = 11.sp,
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
                Switch(
                    checked = isMonetized,
                    onCheckedChange = onMonetizedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFD97706),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFCBD5E1)
                    )
                )
            }

            AnimatedVisibility(visible = isMonetized) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Chwazi pwi an USD:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PlaspamGlassTokens.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.99, 4.99, 9.99, 19.99, 24.99).forEach { preset ->
                            val isSelected = priceUsd == preset
                            Surface(
                                onClick = { onSelectPricePreset(preset) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFFF59E0B) else softAmberBg,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$$preset",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color.White else amberInk
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customPriceInput,
                        onValueChange = onCustomPriceChange,
                        label = { Text("Pwi Pèsonalize ($ USD)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = null,
                                tint = amberInk
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = borderlessFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val creatorEarn = priceUsd * 0.85
                    val platformFee = priceUsd * 0.15
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) softAmberBg else Color(0xFFFEF3C7).copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Ou resevwa 85% sou chak vant:",
                                    fontSize = 11.sp,
                                    color = amberSubInk
                                )
                                Text(
                                    text = "+$${String.format("%.2f", creatorEarn)} USD dirèk nan bous ou",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = amberInk
                                )
                            }
                            Text(
                                text = "Frè Plaspam: 15%\n($${String.format("%.2f", platformFee)})",
                                fontSize = 10.sp,
                                color = amberSubInk,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}
