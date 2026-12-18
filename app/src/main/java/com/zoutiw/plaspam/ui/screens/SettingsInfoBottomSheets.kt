package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamLogoMark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsFaqBottomSheet(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Kesyon yo Poze Souvan (FAQ)",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Jwenn repons pou tout kesyon enpòtan sou itilizasyon platfòm Plaspam la.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            FaqAccordionItem(
                question = "Kisa Plaspam ye?",
                answer = "Plaspam se premye platfòm videyo kout ak pataj konesans dijital an Ayiti ak nan dyaspora a. Li pèmèt kreyatè kontni pibliye videyo, vann kou ak atelye dijital, epi touche dirèkteman."
            )
            FaqAccordionItem(
                question = "Kouman pou mwen vann yon pwodwi konesans?",
                answer = "Ale nan seksyon 'Konesans' oswa peze bouton '+' sou ba navigasyon an. Chwazi 'Nouvo Pwodwi Konesans', mete tit la, deskripsyon an, pri a nan HTG oswa USD, epi pibliye li pou kominote a ka achte l."
            )
            FaqAccordionItem(
                question = "Kijan mwen ka retire lajan mwen touche?",
                answer = "Lajan ou fè sou vant konesans oswa donatè yo estoke nan bous Plaspam ou. Ou ka fè retrè fasilman pa MonCash, Natcash, oswa transfè labank lokal ak entènasyonal."
            )
            FaqAccordionItem(
                question = "Kijan pou m pwoteje videyo ak konesans mwen?",
                answer = "Plaspam itilize yon sistèm 'Watermark & Lisans Dijital' dinamik. Lè yon itilizatè achte oswa gade kontni ou, ID li enskri kòm filigram pou anpeche pirataj."
            )
            FaqAccordionItem(
                question = "Kisa Mòd Pwofil Prive a fè?",
                answer = "Lè pwofil ou prive, sèlman abòne ou apwouve ki ka gade videyo ou yo ak atelye ou yo. Sa pèmèt ou kenbe kontni ou pou yon sèk patikilye."
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Mwen konprann")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsPolicyBottomSheet(
    policyTypeToView: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            val isPrivacy = (policyTypeToView == "privacy")
            Text(
                text = if (isPrivacy) "Règleman sou Konfidansyalite (Privacy Policy)" else "Kondisyon Itilizasyon & Gid Kominotè",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Dènye mizajou: Septanm 2026",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )

            if (isPrivacy) {
                Text(
                    text = "1. Koleksyon Done:\nNou kolekte enfòmasyon debaz ou bay pandan kreyasyon kont la (non, nimewo telefòn/imèl, biyografi). Done sa yo sèvi sèlman pou idantifikasyon ou sou platfòm lan.\n\n" +
                        "2. Pwoteksyon Done:\nTout modpas ak tranzaksyon ou yo pwoteje avèk sekirite solid. Nou pa janm vann done ou bay okenn konpayi deyò.\n\n" +
                        "3. Dwa Itilizatè:\nOu ka mande efase kont ou ak tout enfòmasyon ki asosye ak li nenpòt lè nan paramèt sa yo oswa lè ou kontakte ekip sipò a.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "1. Respekte Kominote a:\nTout kontni ki ankouraje rayisman, diskriminasyon, fo nouvèl, oswa vyolans entèdi sevè sou Plaspam.\n\n" +
                        "2. Dwa Otè (Copyright):\nOu dwe posede oswa gen otorizasyon legal pou tout videyo, mizik, ak dokiman ou pibliye sou platfòm lan.\n\n" +
                        "3. Kalite Kontni:\nPlaspam se yon espas pozitif pou pataj talan, konesans, kreyativite, ak edikasyon. Kontni ki gen karaktè eksplisit oswa eskrokri ap efase imedyatman.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Dakò")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsAboutBottomSheet(
    appVersion: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlaspamLogoMark(
                size = 84.dp,
                withNeutralBadge = true,
                contentDescription = "PLASPAM — Espas pa mwen",
                modifier = Modifier.testTag("about_plaspam_logo")
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "PLASPAM",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Espas pa mwen",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = appVersion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Misyon nou se bay kreyatè ayisyen ak kreyatè nan tout mond lan yon platfòm teknolojik modèn pou pataje videyo, transmèt konesans, monetize travay yo, epi bati yon kominote djanm.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Devlope pou kominote kreyatif la", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Text("Sit Wèb: https://plaspam.app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text("Kontak: support@plaspam.app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Fèmen")
            }
        }
    }
}
