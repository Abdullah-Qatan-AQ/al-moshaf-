package com.qatan.quranoffline.studio.ui.screens

import com.qatan.quranoffline.studio.studioText
import com.qatan.quranoffline.studio.studioLicenseText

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.qatan.quranoffline.studio.ui.theme.BurnishedGold
import com.qatan.quranoffline.studio.ui.theme.ElevatedCard
import com.qatan.quranoffline.studio.ui.theme.ElevatedCardHigh
import com.qatan.quranoffline.studio.ui.theme.GoldContainer
import com.qatan.quranoffline.studio.ui.theme.ObsidianNight
import com.qatan.quranoffline.studio.ui.theme.SanctuaryEmerald
import com.qatan.quranoffline.studio.ui.theme.WarmIvory

private enum class LicenseCategory(val labelAr: String) {
    ALL("الكل"),
    FONTS("الخطوط"),
    LIBRARIES("المكتبات البرمجية"),
    QURAN_AND_AUDIO("القرآن والصوت والصور"),
    TERMS("الشروط"),
    PRIVACY("الخصوصية")
}

private data class LicenseEntry(
    val id: String,
    val titleAr: String,
    val licenseBadge: String,
    val commercialStatus: String,
    val category: LicenseCategory,
    val detailsAr: String,
    val requirementsAr: String
)

private val appLicenseEntries = listOf(
    LicenseEntry(
        id = "montage_terms",
        titleAr = "١. شروط استخدام مونتاج",
        licenseBadge = "شروط الاستخدام",
        commercialStatus = "اقرأها قبل النشر",
        category = LicenseCategory.TERMS,
        detailsAr = "١) المعالجة محلية: يُنتَج الفيديو على جهازك ولا يُرسَل إلى المطوّر ولا إلى أي خادم؛ الاتصال بالإنترنت يقتصر على جلب النصوص والترجمات والتلاوات عند الحاجة.\n" +
            "٢) نص القرآن والترجمات والتفسير المعروضة في الفيديو تأتي من مستودع al-moshaf-data نفسه (Tanzil، Tafsir Center)؛ يُعرض نص الآية دون تغيير ويبقى الإسناد.\n" +
            "٣) التلاوات تُنزَّل من Islamic Network CDN عند طلبك، وحقوقها للقرّاء أو أصحاب الحقوق وليست رخصة مفتوحة؛ الاستخدام شخصي أو تعليمي، وأي نشر عام أو تربّح يتطلب مراجعة الشروط الرسمية (alquran.cloud/terms-and-conditions) والحصول على إذن عند الحاجة.\n" +
            "٤) يجب أن يبقى اسم القارئ صحيحًا في الفيديو ووصفه؛ لا يجوز نسبة تسجيل إلى قارئ آخر.\n" +
            "٥) الصور والفيديوهات والشعارات التي تضيفها بنفسك مسؤوليتك وحقوقها عليك.\n" +
            "٦) ملفات الصوت المنزّلة للعمل دون إنترنت تبقى في مساحة التطبيق الخاصة، ويمكنك حذفها في أي وقت من شاشة التنزيلات؛ لا يجوز إعادة استضافتها أو توزيعها كمكتبة.\n" +
            "٧) لا يجوز استخدام الاستوديو لتحريف الآيات أو الإساءة إلى القرآن أو إلى القرّاء، أو لإزالة الإسناد.\n" +
            "٨) المؤثرات الصوتية الخلفية (مطر، رياح، أمواج، نهر) وصدى المسجد مولَّدة برمجيًا داخل التطبيق دون ملفات صوتية خارجية.\n" +
            "٩) الخطوط المدمجة مرخّصة SIL OFL 1.1، والمكتبات Apache-2.0؛ وتفاصيلها في هذه الشاشة وفي «عن التطبيق ← التراخيص» وفي مجلد LICENSES.",
        requirementsAr = "هذه الشروط نفسها معروضة في «عن التطبيق ← الشروط» داخل التطبيق وفي ملف TERMS_OF_USE.md."
    ),
    LicenseEntry(
        id = "fonts",
        titleAr = "٢. الخطوط العربية المدمجة (Amiri, Scheherazade New, Reem Kufi, Cairo)",
        licenseBadge = "SIL OFL 1.1",
        commercialStatus = "مسموح للاستخدام التجاري والتصدير",
        category = LicenseCategory.FONTS,
        detailsAr = "ملفات الخطوط الكاملة غير المعدّلة كما نشرها أصحابها، مضمّنة محليًا وتُستخدم في المعاينة وفي الفيديوهات المُصدَّرة.",
        requirementsAr = "الشرط: عدم بيع ملفات الخطوط منفردة، وعدم تعديلها وتوزيعها بأسمائها المحجوزة (Scheherazade وSIL وJosefin Sans). نصوص الرخص وإشعارات حقوق النشر في LICENSES/fonts."
    ),
    LicenseEntry(
        id = "android_jetpack",
        titleAr = "٣. مكتبات أندرويد و Jetpack Compose",
        licenseBadge = "Apache 2.0",
        commercialStatus = "مسموح للاستخدام التجاري",
        category = LicenseCategory.LIBRARIES,
        detailsAr = "يشمل Jetpack Compose و Material 3 و Activity و Navigation Compose و DataStore و Lifecycle و Kotlin Coroutines.",
        requirementsAr = "الشرط: إبقاء إشعار حقوق النشر ونص رخصة Apache 2.0 عند التوزيع (LICENSES/texts/Apache-2.0.txt)."
    ),
    LicenseEntry(
        id = "network_images",
        titleAr = "٤. مكتبات الشبكة والصور (OkHttp, Coil)",
        licenseBadge = "Apache 2.0",
        commercialStatus = "مسموح للاستخدام التجاري",
        category = LicenseCategory.LIBRARIES,
        detailsAr = "تُستخدم لجلب النصوص والتلاوات من المصادر المحددة فقط (مستودع al-moshaf-data وAlQuran.cloud وIslamic Network CDN) ولعرض الصور.",
        requirementsAr = "الشرط: الإشارة إلى رخصة Apache License 2.0 (مضمنة في LICENSES)."
    ),
    LicenseEntry(
        id = "dsp_audio",
        titleAr = "٥. المؤثرات الصوتية وصدى المسجد الرقمي (DSP Reverb & Ambient)",
        licenseBadge = "توليد برمجي",
        commercialStatus = "لا ملفات صوتية خارجية",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "تُولد المؤثرات الصوتية الخلفية (مطر، نسيم، أمواج، نهر) ومعالجة صدى المسجد والحرم برمجيًا داخل الكود دون ملفات صوتية خارجية.",
        requirementsAr = "لا توجد تسجيلات من طرف ثالث في هذه المؤثرات."
    ),
    LicenseEntry(
        id = "visual_assets",
        titleAr = "٦. الخلفيات المدمجة ومعالجة الفيديو والصور",
        licenseBadge = "أصول مرفقة",
        commercialStatus = "للاستخدام داخل التطبيق",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "أربع خلفيات مرفقة بالتطبيق (فجر الصحراء، زخرفة إسلامية، مسجد ليلي، جبال الضباب). تُعالج الصور والفيديوهات التي تختارها محليًا عبر أدوات النظام دون أي رفع خارجي.",
        requirementsAr = "الصور ومقاطع الفيديو التي تختارها من جهازك تقع ضمن مسؤوليتك. تفاصيل أصول الصور في LICENSES/ASSETS.md."
    ),
    LicenseEntry(
        id = "alquran_api",
        titleAr = "٧. نصوص القرآن والترجمات والتفسير (al-moshaf-data)",
        licenseBadge = "Tanzil · Tafsir Center",
        commercialStatus = "يتطلب الإسناد الواضح",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "يقرأ الاستوديو من المسار نفسه الذي يستخدمه قارئ المصحف: ملفاتك المحفوظة على الجهاز أولًا، ثم مستودع al-moshaf-data، ثم نسخته على jsDelivr. النص العربي وترجمتا Pickthall وKemenag من Tanzil، والتفسير المختصر من مركز تفسير للدراسات القرآنية (CC BY 4.0).",
        requirementsAr = "الشرط: الحفاظ على النص دون تعديل، وإبقاء إسناد المصادر وروابطها وشروط رخصها."
    ),
    LicenseEntry(
        id = "islamic_network_reciters",
        titleAr = "٨. التلاوات الصوتية للقرّاء (AlQuran.cloud / Islamic Network CDN)",
        licenseBadge = "محتوى قرآني خارجي",
        commercialStatus = "راجع سياسة التربح والإسناد",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "يُستخدم فهرس AlQuran.cloud لاكتشاف الملفات، وتُحمّل من cdn.islamic.network حصرًا بعد التحقق من HTTPS واسم المضيف، وتُحفظ في مساحة التطبيق الخاصة للعمل دون إنترنت (يمكن حذفها من شاشة التنزيلات). القرّاء المتاحون: العفاسي، المعيقلي، عبدالباسط، الحصري، المنشاوي، الشريم، السديس، جبريل.",
        requirementsAr = "الشرط: الإبقاء على اسم القارئ صحيحًا، وعدم ادعاء ملكية التلاوة أو إعادة استضافتها، ومراجعة الشروط الرسمية قبل أي نشر عام أو تربّح."
    ),
    LicenseEntry(
        id = "privacy_permissions",
        titleAr = "٩. الخصوصية والأذونات",
        licenseBadge = "معلومات",
        commercialStatus = "راجع سياسة الخصوصية",
        category = LicenseCategory.PRIVACY,
        detailsAr = "• لا يطلب الاستوديو صلاحيات قراءة التخزين أو الوسائط؛ اختيار الصور والفيديو والشعار عبر Android Photo Picker.\n• حفظ الفيديو والغلاف عبر MediaStore القياسي.\n• لا تحميل أو تنفيذ أكواد ديناميكية.\n• يُنتَج الفيديو على الجهاز ولا يُرفع إلى أي خادم.",
        requirementsAr = "التفاصيل الكاملة: «عن التطبيق ← الخصوصية» وملف PRIVACY_POLICY.md."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LicensesScreen(
    onCopiedSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(LicenseCategory.ALL) }
    val clipboard = LocalClipboardManager.current

    val filtered = remember(selectedCategory) {
        if (selectedCategory == LicenseCategory.ALL) appLicenseEntries
        else appLicenseEntries.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = BurnishedGold)
                Text(
                    text = "التراخيص والحقوق والشروط",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BurnishedGold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "مرجع لتراخيص ومصادر وشروط مونتاج. النصوص الكاملة للرخص في مجلد LICENSES بمستودع التطبيق.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    val summary = buildAttributionText()
                    clipboard.setText(AnnotatedString(summary))
                    onCopiedSummary()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SanctuaryEmerald,
                    contentColor = ObsidianNight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("copy_licenses_summary")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(studioText("نسخ ملخص الإسناد والتراخيص"))
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LicenseCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(studioText(cat.labelAr)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = BurnishedGold
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { entry ->
            Surface(
                color = ElevatedCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("license_card_${entry.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = studioText(entry.licenseBadge),
                                style = MaterialTheme.typography.labelSmall,
                                color = BurnishedGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (entry.category == LicenseCategory.PRIVACY) {
                                    Icons.Default.VerifiedUser
                                } else {
                                    Icons.Default.CheckCircle
                                },
                                contentDescription = null,
                                tint = SanctuaryEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = studioText(entry.commercialStatus),
                                style = MaterialTheme.typography.labelSmall,
                                color = SanctuaryEmerald
                            )
                        }
                    }

                    Text(
                        text = studioText(entry.titleAr),
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    Text(
                        text = studioLicenseText(entry.id, "details", entry.detailsAr),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = ElevatedCardHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = studioLicenseText(entry.id, "requirements", entry.requirementsAr),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmIvory,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

private fun buildAttributionText(): String = buildString {
    appendLine("المصحف الإلكتروني — مونتاج: إشعارات التراخيص والإسناد")
    appendLine("• الخطوط (Amiri, Scheherazade New, Reem Kufi, Cairo): SIL Open Font License 1.1، ملفات غير معدّلة.")
    appendLine("• مكتبات AndroidX وJetpack Compose وKotlin Coroutines وOkHttp وCoil: Apache License 2.0.")
    appendLine("• المؤثرات الصوتية الخلفية وصدى المسجد: مولَّدة برمجيًا داخل التطبيق دون ملفات صوتية خارجية.")
    appendLine("• نص القرآن وترجمتا Pickthall وKemenag: من Tanzil عبر مستودع al-moshaf-data، دون تعديل النص ومع الإسناد.")
    appendLine("• التفسير المختصر: مركز تفسير للدراسات القرآنية، CC BY 4.0 (مع بيان إعادة تنسيق JSON).")
    appendLine("• التلاوات: فهرس AlQuran.cloud وملفات Islamic Network CDN؛ الحقوق للقرّاء أو أصحاب الحقوق وليست رخصة مفتوحة.")
    appendLine("• النصوص الكاملة للرخص: مجلد LICENSES في مستودع التطبيق.")
}
