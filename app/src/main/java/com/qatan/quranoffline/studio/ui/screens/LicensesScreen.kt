package com.qatan.quranoffline.studio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.ElevatedCardHigh
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald

data class LicenseEntry(
    val id: String,
    val title: String,
    val badge: String,
    val details: String,
    val conditions: String
)

private val licenseEntries = listOf(
    LicenseEntry(
        "fonts", "الخطوط العربية المضمنة", "SIL OFL 1.1",
        "Amiri وCairo وReem Kufi وScheherazade New. تراخيص الخطوط محفوظة في إشعارات الطرف الثالث، ونص OFL الكامل ضمن LICENSES/.",
        "اتبع شروط OFL 1.1 عند إعادة توزيع ملفات الخطوط أو تضمينها؛ لا يعني ذلك انتقال ملكية الخطوط إلى التطبيق."
    ),
    LicenseEntry(
        "libraries", "مكتبات AndroidX وCompose", "Apache License 2.0",
        "تشمل تبعيات AndroidX وJetpack Compose وOkHttp وCoil وغيرها مما يستخدمه البناء. راجع THIRD_PARTY_NOTICES.md لمعرفة قائمة التبعيات والإسنادات.",
        "تتطلب إعادة التوزيع إبقاء الإشعارات ونصوص التراخيص ذات الصلة؛ ملف Apache 2.0 الكامل في LICENSES/."
    ),
    LicenseEntry(
        "quran", "نص القرآن والترجمات", "إسناد وشروط المصدر",
        "يقرأ مونتاج الآيات من مسارات صفحات المصحف الموحدة نفسها المستخدمة في القارئ. Pickthall وKemenag ترجمتان، وليستا تفسيرًا؛ النص العربي محفوظ كما ورد.",
        "اتبع إسناد Tanzil وشروط مصدر البيانات، وانسب كل ترجمة إلى مصدرها. لا تُعدّل نص القرآن."
    ),
    LicenseEntry(
        "recitations", "تسجيلات التلاوة", "حقوق أصحاب التسجيلات",
        "تُجلب فهارس التلاوة من AlQuran.cloud، وتُنزّل الملفات عند طلب المستخدم من Islamic Network CDN. الملفات ليست مضمّنة في APK ولا تُمنح لها رخصة مفتوحة من التطبيق.",
        "شروط AlQuran.cloud تذكر الاستخدام الشخصي أو التعليمي، ولا تمنح إذنًا تجاريًا شاملًا. احتفظ بإسناد القارئ وراجع الشروط قبل أي إعادة نشر أو استخدام تجاري."
    ),
    LicenseEntry(
        "imported-code", "شفرة الاستوديو المنقولة من الأرشيف", "ترخيص مستقل غير مثبت",
        "لم يتضمن الأرشيف المرفق ترخيصًا مستقلًا واضحًا لبعض الشفرة المنقولة. إدراج الملفات في هذا المستودع لا يثبت ملكيتها ولا ينشئ إذنًا بإعادة الترخيص أو الاستخدام التجاري.",
        "يلزم التحقق من حقوق صاحب الشفرة قبل إعادة توزيعها أو استخدامها خارج هذا الدمج."
    ),
    LicenseEntry(
        "images", "الخلفيات والوسائط", "إسناد غير متاح لبعض الصور",
        "أُزيلت صور JPG مجهولة المنشأ من مصادر موارد البناء المولّد؛ يستخدم هذا الدمج تدرجات محلية للمعاينات. الصور أو الفيديوهات التي يختارها المستخدم لا يضمّنها التطبيق مسبقًا.",
        "على المستخدم التأكد من امتلاك حق استعمال الوسائط التي يختارها. لا ندّعي ملكية أصول غير موثقة."
    ),
    LicenseEntry(
        "audio-processing", "معالجة الصوت والمؤثرات", "راجع مصدر كل تسجيل",
        "تتضمن أدوات الاستوديو إعدادات لمزج الصوت والمؤثرات والمعالجة. لا تعني هذه الأدوات أن التسجيل الأساسي أو الصوت الناتج خالٍ من الحقوق.",
        "حقوق التلاوة والوسائط التي يضيفها المستخدم تبقى لأصحابها، ولا يمنح التطبيق ترخيصًا تجاريًا لها."
    )
)

@Composable
fun LicensesScreen(
    onCopiedSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val summary = remember { buildAttributionText() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = SanctuaryEmerald)
                Text("التراخيص والحقوق", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    "ملخص للمصادر والشروط التي جرى التحقق منها. لا تمثل هذه الصفحة ضمانًا للامتثال لمتجر أو إذنًا بإعادة توزيع المحتوى.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { clipboard.setText(AnnotatedString(summary)); onCopiedSummary() },
                    colors = ButtonDefaults.buttonColors(containerColor = SanctuaryEmerald),
                    modifier = Modifier.fillMaxWidth().testTag("copy_licenses_summary")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Text("نسخ ملخص المصادر والقيود", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        items(licenseEntries, key = { it.id }) { entry ->
            Surface(
                color = ElevatedCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().testTag("license_card_${entry.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(entry.badge, style = MaterialTheme.typography.labelSmall, color = SanctuaryEmerald, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                    }
                    Text(entry.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(entry.details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(color = ElevatedCardHigh, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(entry.conditions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private fun buildAttributionText(): String = buildString {
    appendLine("مونتاج — ملخص المصادر والقيود:")
    appendLine("• الخطوط: Amiri وCairo وReem Kufi وScheherazade New تحت SIL OFL 1.1، مع الشروط والإسنادات في THIRD_PARTY_NOTICES.md وLICENSES/.")
    appendLine("• مكتبات AndroidX/Compose ومكتبات البناء الأخرى: راجع إشعارات الطرف الثالث ونص Apache 2.0.")
    appendLine("• الآيات من مسارات المصحف الموحدة؛ Pickthall وKemenag ترجمتان لا تفسير. حافظ على النص والإسناد.")
    appendLine("• التسجيلات الصوتية تبقى حقوقها لأصحابها وليست رخصة مفتوحة. شروط AlQuran.cloud تصف استخدامًا شخصيًا أو تعليميًا ولا تمنح إذنًا تجاريًا شاملًا.")
    appendLine("• لم يثبت في الأرشيف المرفق ترخيص مستقل لبعض شفرة الاستوديو المنقولة؛ لا يُدّعى إعادة ترخيصها.")
    appendLine("• صور JPG مجهولة المصدر مستبعدة من موارد البناء المولّد؛ الخلفيات الافتراضية تدرجات.")
    appendLine("• لا تقدم هذه الشاشة ضمانًا لسياسات متجر أو تصريحًا تجاريًا للمحتوى.")
}
