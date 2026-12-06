package com.qatan.quranoffline.studio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qatan.quranoffline.studio.model.ExportedShort
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.MidnightSlate
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory

object CaptionGenerator {

    fun buildSocialCaption(short: ExportedShort, channelName: String): String {
        val handle = channelName.trim().takeIf { it.isNotEmpty() }?.let { "\n$it" } ?: ""
        return buildString {
            appendLine("﴿ ${short.title} ﴾ 🤍")
            appendLine("بصوت القارئ: ${short.reciterName}")
            if (handle.isNotEmpty()) appendLine(handle.trim())
            appendLine()
            append("#قرآن #تلاوات_خاشعة #قرآن_كريم #شورتس #تلاوة #Quran #QuranRecitation #IslamicShorts #Reels")
        }
    }
}

@Composable
fun LicensesAndComplianceDialog(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MidnightSlate,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 620.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SanctuaryEmerald)
                        Text(
                            text = "التراخيص والحقوق وسياسات النشر",
                            style = MaterialTheme.typography.titleLarge,
                            color = BurnishedGold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = WarmIvory)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LicenseCard(
                        title = "١. الخطوط العربية المدمجة (SIL OFL 1.1)",
                        body = "خطوط Amiri و Scheherazade New و Reem Kufi و Cairo مرخصة بموجب رخصة SIL Open Font License 1.1، وهي مجانية تماماً للاستخدام التجاري والتضمين داخل التطبيق وفي الفيديوهات المصدّرة بدون حقوق ملكية."
                    )
                    LicenseCard(
                        title = "٢. مكتبات أندرويد والبرمجة (Apache 2.0)",
                        body = "مكتبات Jetpack Compose و Material 3 و Navigation و DataStore و Retrofit و OkHttp و Moshi و Coil و Kotlin Coroutines مرخصة برخصة Apache License 2.0 وتسمح بالنشر التجاري على Google Play."
                    )
                    LicenseCard(
                        title = "٣. المؤثرات الصوتية الخلفية (توليد رياضي خاص)",
                        body = "مؤثرات المطر ونسيم الليل والأمواج تُولَّد برمجياً بالمعالجة الرقمية (DSP) داخل التطبيق لحظياً، ولا تعتمد على أي ملفات صوتية خارجية ذات حقوق نشر."
                    )
                    LicenseCard(
                        title = "٤. نصوص القرآن والتفسير والتلاوات (مهم للنشر)",
                        body = "الآيات والترجمات في مونتاج تُقرأ من مستودع al-moshaf-data نفسه المستخدم في التطبيق (صفحات القرآن وPickthall وKemenag) مع إسناد Tanzil وشروط عدم تعديل النص. فهرس AlQuran.cloud يستخدم للتلاوات فقط، وتُقبل روابط الصوت من Islamic Network CDN حصراً. التسجيلات ليست Creative Commons أو ملكاً عاماً؛ راجع شروط المصدر قبل أي نشر أو استخدام تجاري."
                    )
                    LicenseCard(
                        title = "٥. التوافق مع سياسات Google Play",
                        body = "• أذونات التطبيق مقتصرة على الإنترنت فقط (INTERNET و ACCESS_NETWORK_STATE).\n• اختيار الصور والشعارات يتم عبر Android Photo Picker بدون طلب أذونات قراءة التخزين.\n• حفظ الفيديو يتم عبر MediaStore.\n• لا يوجد تحميل أو تنفيذ أكواد ديناميكية خارجية (DCL)."
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurnishedGold,
                        contentColor = ObsidianNight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("إغلاق")
                }
            }
        }
    }
}

@Composable
private fun LicenseCard(
    title: String,
    body: String
) {
    Surface(
        color = ElevatedCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = BurnishedGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmIvory
            )
        }
    }
}
