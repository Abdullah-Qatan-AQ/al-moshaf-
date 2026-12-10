package com.qatan.quranoffline.studio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.ElevatedCardHigh
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald

private enum class LicenseCategory(val label: String) {
    ALL("الكل"),
    FONTS("الخطوط"),
    LIBRARIES("المكتبات"),
    QURAN_AUDIO("القرآن والصوت"),
    MEDIA("الصور والوسائط"),
    GOOGLE_PLAY("سياسات Google Play")
}

private data class LicenseEntry(
    val id: String,
    val title: String,
    val badge: String,
    val details: String,
    val conditions: String,
    val category: LicenseCategory
)

private val licenseEntries = listOf(
    LicenseEntry(
        "fonts", "الخطوط العربية المضمنة", "SIL OFL 1.1",
        "Amiri وCairo وReem Kufi وScheherazade New. تراخيص الخطوط محفوظة في إشعارات الطرف الثالث، ونص OFL الكامل ضمن LICENSES/.",
        "اتبع شروط OFL 1.1 عند إعادة توزيع ملفات الخطوط أو تضمينها؛ لا يعني ذلك انتقال ملكية الخطوط إلى التطبيق.",
        LicenseCategory.FONTS
    ),
    LicenseEntry(
        "android-libraries", "مكتبات AndroidX وCompose", "Apache License 2.0",
        "مكتبات AndroidX وJetpack Compose وما يورده THIRD_PARTY_NOTICES.md عن تبعيات التطبيق.",
        "أبقِ الإشعارات ونصوص التراخيص ذات الصلة عند إعادة التوزيع. راجع THIRD_PARTY_NOTICES.md ولا تفترض أن ترخيصاً واحداً يغطي كل التبعيات.",
        LicenseCategory.LIBRARIES
    ),
    LicenseEntry(
        "network-libraries", "الشبكة وتحميل الوسائط", "إشعارات حسب المكتبة",
        "يعرض THIRD_PARTY_NOTICES.md قائمة المكتبات وإصداراتها وتراخيصها؛ تحقق من الترخيص لكل تبعية بدلاً من تعميم رخصة واحدة.",
        "تظل شروط كل مكتبة ومصدر بيانات مستقلة عن ترخيص شفرة التطبيق.",
        LicenseCategory.LIBRARIES
    ),
    LicenseEntry(
        "quran", "نص القرآن والترجمات", "إسناد وشروط المصدر",
        "النص العربي يأتي من صفحات المصحف الموحدة نفسها التي يستخدمها القارئ. يحتفظ الاستوديو بترجمتي Pickthall وKemenag من مستودع البيانات، ويحمّل التفسير الميسر مع نطاق الآيات لنسخه، ويجلب طبعات Sahih والفرنسية والإندونيسية عند اختيارها.",
        "حافظ على النص القرآني كما ورد وانسب البيانات والترجمات إلى مصادرها. خيارات AlQuran.cloud الإضافية تحتاج اتصالاً؛ لا تستبدل مصدر النص العربي الموحد.",
        LicenseCategory.QURAN_AUDIO
    ),
    LicenseEntry(
        "recitations", "تسجيلات التلاوة", "حقوق أصحاب التسجيلات",
        "ينزّل الاستوديو ملفات الآيات من EveryAyah أولاً، ثم يستخدم Islamic Network CDN احتياطياً للقراء الذين لديهم معرّف مصدر مطابق. لا تُضمّن التسجيلات في APK.",
        "لا تعرض صفحة فهرس EveryAyah نص ترخيص لإعادة التوزيع. تبقى حقوق الأداء والتسجيل لأصحابها؛ وشروط AlQuran.cloud تخص خدماتها ولا تمنح إذناً تجارياً عاماً. راجع شروط كل مصدر قبل الاستخدام.",
        LicenseCategory.QURAN_AUDIO
    ),
    LicenseEntry(
        "audio-processing", "معالجة الصوت والمؤثرات", "معالجة رقمية محلية",
        "تولّد إعدادات المطر والنسيم والأمواج والنهر مؤثرات محيطية حسابياً داخل التطبيق. وتُعالج التلاوة وملفات المستخدم محلياً في مسار التصدير.",
        "المؤثر المولّد لا يغيّر حقوق التسجيل الأساسي. لا تمنح أدوات المعالجة إذناً بإعادة نشر التلاوة أو أي وسائط مستخدم.",
        LicenseCategory.QURAN_AUDIO
    ),
    LicenseEntry(
        "images", "الخلفيات والوسائط", "إسناد غير متاح لبعض الصور",
        "أُزيلت صور JPG مجهولة المنشأ من موارد البناء؛ تستخدم المعاينة خلفيات متدرجة. يستطيع المستخدم اختيار صور أو فيديو عبر منتقي النظام.",
        "على المستخدم التأكد من امتلاك حق استعمال الوسائط التي يختارها. لا ندّعي ملكية أصول غير موثقة.",
        LicenseCategory.MEDIA
    ),
    LicenseEntry(
        "imported-code", "شفرة الاستوديو المنقولة من الأرشيف", "ترخيص مستقل غير مثبت",
        "لم يتضمن الأرشيف المرفق ترخيصاً مستقلاً واضحاً لبعض الشفرة المنقولة. إدراج الملفات في هذا المستودع لا يثبت ملكيتها ولا ينشئ إذناً بإعادة الترخيص أو الاستخدام التجاري.",
        "يلزم التحقق من حقوق صاحب الشفرة قبل إعادة توزيعها أو استخدامها خارج هذا الدمج.",
        LicenseCategory.LIBRARIES
    ),
    LicenseEntry(
        "google-play", "معلومات تقنية عن Google Play", "وصف فني غير ضمان امتثال",
        "يطلب AndroidManifest.xml إذن INTERNET فقط. اختيار صور وفيديو المستخدم يتم عبر منتقي النظام، ويكتب التطبيق الفيديو والغلاف إلى MediaStore ويشارك الملفات عبر FileProvider.",
        "هذه ملاحظات عن التنفيذ الحالي وليست ضماناً للامتثال أو الجاهزية للنشر. راجع متطلبات Google Play الحالية وسياسة الخصوصية قبل الإصدار.",
        LicenseCategory.GOOGLE_PLAY
    )
)

private fun commercialStatusFor(id: String): String = when (id) {
    "fonts" -> "يسمح OFL 1.1 بالاستخدام التجاري مع الالتزام بشروطه"
    "android-libraries", "network-libraries" -> "تختلف الشروط بحسب رخصة كل تبعية"
    "quran" -> "الإسناد لا يثبت وحده إذناً تجارياً"
    "recitations" -> "حقوق التسجيل لأصحابها؛ تحقّق من الإذن"
    "audio-processing" -> "المعالجة لا تمنح حق نشر التسجيل الأصلي"
    "images" -> "على المستخدم التحقق من حقوق الملف المختار"
    "imported-code" -> "غير مثبت؛ تحقّق قبل إعادة التوزيع"
    "google-play" -> "معلومة فنية وليست ضماناً للموافقة"
    else -> "راجع شروط المصدر"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LicensesScreen(
    onCopiedSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(LicenseCategory.ALL) }
    val clipboard = LocalClipboardManager.current
    val summary = remember { buildAttributionText() }
    val visibleEntries = remember(selectedCategory) {
        if (selectedCategory == LicenseCategory.ALL) licenseEntries
        else licenseEntries.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = SanctuaryEmerald)
                Text("التراخيص والحقوق وسياسات النشر", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                Text(
                    "مرجع لمصادر المحتوى والتبعيات وشروطها. هذه الصفحة لا تمنح حقوقاً إضافية ولا تضمن قبول المتجر.",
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
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LicenseCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = SanctuaryEmerald
                            ),
                            modifier = Modifier.testTag("license_filter_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }
        items(visibleEntries, key = { it.id }) { entry ->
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SanctuaryEmerald)
                        Text(
                            "حالة الاستخدام التجاري: ${commercialStatusFor(entry.id)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SanctuaryEmerald
                        )
                    }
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
    appendLine("• النص العربي من صفحات المصحف الموحدة في al-moshaf-data. الترجمتان Pickthall وKemenag من المستودع نفسه؛ والتفسير الميسر وSahih والفرنسية والإندونيسية الإضافية تجلب من AlQuran.cloud.")
    appendLine("• التلاوات من EveryAyah أولاً، مع CDN احتياطي للقراء المطابقين. فهرس EveryAyah لا يعرض ترخيص إعادة توزيع؛ شروط AlQuran.cloud لا تمتد تلقائياً إليه، وحقوق التسجيل لأصحابها.")
    appendLine("• الخطوط: Amiri وCairo وReem Kufi وScheherazade New؛ راجع إشعارات الطرف الثالث ونص OFL 1.1 في LICENSES/.")
    appendLine("• راجع THIRD_PARTY_NOTICES.md لتراخيص المكتبات وحقوق الشفرة المنقولة. صور JPG مجهولة المنشأ مستبعدة.")
    appendLine("• يطلب التطبيق إذن INTERNET فقط، ويستخدم منتقي النظام وMediaStore. هذه معلومات فنية وليست ضمان امتثال أو ترخيصاً تجارياً للمحتوى.")
}
