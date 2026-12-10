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
                        body = "الخطوط المضمنة موثقة بموجب SIL Open Font License 1.1. راجع إشعارات الأسماء وحقوق النشر، والنص الكامل في LICENSES/OFL-1.1.txt. رخصة الخطوط لا تغطي بقية مواد التطبيق."
                    )
                    LicenseCard(
                        title = "٢. مكتبات أندرويد والبرمجة",
                        body = "تختلف تراخيص المكتبات بحسب التبعية. راجع THIRD_PARTY_NOTICES.md وملفات LICENSES/ للإصدارات والإشعارات والنصوص المنطبقة؛ لا تفترض أن رخصة واحدة تغطي كل التبعيات."
                    )
                    LicenseCard(
                        title = "٣. المؤثرات الصوتية الخلفية (توليد رياضي خاص)",
                        body = "تتضمن أدوات الاستوديو خيارات لمعالجة ومزج الصوت؛ لا يعني ذلك أن التسجيل الأساسي أو أي ملف يضيفه المستخدم خالٍ من الحقوق. راجع مصدر كل ملف صوتي قبل النشر."
                    )
                    LicenseCard(
                        title = "٤. نصوص القرآن والتفسير والتلاوات (مهم للنشر)",
                        body = "يقرأ الاستوديو النص العربي من صفحات المصحف الموحدة، ويستخدم Pickthall وKemenag من al-moshaf-data. يجلب التفسير الميسر وطبعات Sahih والفرنسية والإندونيسية الإضافية من AlQuran.cloud عند اختيارها. ينزّل الصوت من EveryAyah أولاً ثم يستخدم CDN احتياطياً للقراء المطابقين. تضم القائمة 12 قارئاً؛ راجع QURAN_AUDIO.md وTHIRD_PARTY_NOTICES.md."
                    )
                    LicenseCard(
                        title = "٥. حقوق النشر والاستخدام",
                        body = "حقوق التسجيلات تبقى لأصحابها؛ فهرس EveryAyah لا يعرض نص ترخيص لإعادة التوزيع. شروط AlQuran.cloud تصف استخدام التلاوات الشخصي أو التعليمي ولا تمنح إذناً تجارياً شاملاً. لا تمنح أدوات التنزيل والتصدير حقوقاً لإعادة نشر التسجيلات أو الشفرة أو الوسائط."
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
