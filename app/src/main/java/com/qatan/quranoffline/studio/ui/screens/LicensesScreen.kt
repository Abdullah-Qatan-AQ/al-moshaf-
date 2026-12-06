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
    GOOGLE_PLAY("سياسات Google Play")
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
        id = "fonts",
        titleAr = "١. الخطوط العربية المدمجة (Amiri, Scheherazade New, Reem Kufi, Cairo)",
        licenseBadge = "SIL OFL 1.1",
        commercialStatus = "مجاني للاستخدام التجاري والتصدير",
        category = LicenseCategory.FONTS,
        detailsAr = "جميع ملفات الخطوط (.ttf) مضمنة محلياً داخل التطبيق وتُستخدم في المعاينة وتوليد الفيديوهات.",
        requirementsAr = "الشرط: عدم بيع ملفات الخطوط نفسها منفردة، ويُسمح تماماً باستخدامها في التطبيقات التجارية وفي الفيديوهات المنتجة بدون أي رسوم."
    ),
    LicenseEntry(
        id = "android_jetpack",
        titleAr = "٢. مكتبات أندرويد و Jetpack Compose",
        licenseBadge = "Apache 2.0",
        commercialStatus = "مصرح به تجارياً (Google Play)",
        category = LicenseCategory.LIBRARIES,
        detailsAr = "يشمل Jetpack Compose و Material 3 و Navigation Compose و DataStore و Lifecycle و Kotlin Coroutines و AndroidX Core.",
        requirementsAr = "الشرط: تضمين إشعار حقوق النشر ورخصة Apache 2.0 في قسم التراخيص عند التوزيع (متوفر هنا تلقائياً)."
    ),
    LicenseEntry(
        id = "network_images",
        titleAr = "٣. مكتبات الشبكة والصور (Retrofit, OkHttp, Moshi, Coil)",
        licenseBadge = "Apache 2.0",
        commercialStatus = "مصرح به تجارياً",
        category = LicenseCategory.LIBRARIES,
        detailsAr = "تُستخدم لجلب نصوص السور والتلاوات بشكل آمن وتحميل الصور والخلفيات بكفاءة عالية.",
        requirementsAr = "الشرط: الإشارة إلى رخصة Apache License 2.0 للمكتبات مفتوحة المصدر (مضمنة في هذا القسم)."
    ),
    LicenseEntry(
        id = "dsp_audio",
        titleAr = "٤. المؤثرات الصوتية وصدى المسجد الرقمي (DSP Reverb & Ambient)",
        licenseBadge = "توليد رقمي خاص 100%",
        commercialStatus = "خالية تماماً من حقوق الملكية",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "تُولد جميع المؤثرات الصوتية الخلفية (مطر، نسيم، أمواج، نهر) ومعالجة صدى المسجد والحرم برمجياً بالمعالجة الرقمية اللحظية (DSP) داخل الكود دون ملفات صوتية خارجية.",
        requirementsAr = "الشرط: لا توجد أي قيود خارجية أو مطالبات حقوق نشر على الصوت أو الصدى المولد."
    ),
    LicenseEntry(
        id = "visual_assets",
        titleAr = "٥. الخلفيات المشهدية ومعالجة الفيديو والصور",
        licenseBadge = "أصول مدمجة ومعالجة محلية",
        commercialStatus = "مخصصة للاستخدام داخل التطبيق والفيديوهات",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "الخلفيات المدمجة وأيقونة التطبيق والزخارف المرسومة برمجياً ملك لمشروع التطبيق، وتُعالج الفيديوهات والصور الممزوجة محلياً عبر أدوات النظام (MediaMetadataRetriever و TextureView) دون أي رفع خارجي.",
        requirementsAr = "الشرط: الصور ومقاطع الفيديو التي يختارها المستخدم من جهازه تقع ضمن مسؤولية واختيار المستخدم."
    ),
    LicenseEntry(
        id = "alquran_api",
        titleAr = "٦. نصوص القرآن الكريم والترجمات (al-moshaf-data / Tanzil)",
        licenseBadge = "مصدر بيانات عامة",
        commercialStatus = "يتطلب الإسناد الواضح",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "يستخدم الاستوديو صفحات القرآن العربية وملفات Pickthall وKemenag من مستودع al-moshaf-data الموحد نفسه المستخدم في التطبيق. مصدر النص والترجمات المعلن هو Tanzil.",
        requirementsAr = "الشرط: الحفاظ على النص دون تعديل، وإبقاء إسناد Tanzil ورابط المصدر وشروط الرخصة في إشعارات التوزيع."
    ),
    LicenseEntry(
        id = "islamic_network_reciters",
        titleAr = "٧. التلاوات الصوتية للقرّاء (AlQuran.cloud / Islamic Network CDN)",
        licenseBadge = "محتوى قرآني خارجي",
        commercialStatus = "راجع سياسة التربح والإسناد",
        category = LicenseCategory.QURAN_AND_AUDIO,
        detailsAr = "يُستخدم فهرس AlQuran.cloud لاكتشاف ملفات الصوت، وتُحمّل الملفات من cdn.islamic.network بعد التحقق من HTTPS واسم المضيف، ثم تُدمج محليًا مع الفيديو.",
        requirementsAr = "الشرط للنشر على Google Play: الإبقاء على اسم القارئ واضحاً، وتجنب ادعاء ملكية التلاوة الصوتية، ومراجعة سياسات كل قارئ/منصة قبل التربح المباشر."
    ),
    LicenseEntry(
        id = "play_compliance",
        titleAr = "٨. جاهزية التطبيق لسياسات Google Play",
        licenseBadge = "متوافق 100%",
        commercialStatus = "جاهز للمراجعة والنشر",
        category = LicenseCategory.GOOGLE_PLAY,
        detailsAr = "• أذونات الشبكة فقط (INTERNET و ACCESS_NETWORK_STATE).\n• اختيار الصور والفيديو والشعار (منفرداً أو مختلطاً) عبر Android Photo Picker بدون صلاحيات قراءة التخزين أو الوسائط.\n• حفظ الفيديو والغلاف PNG عبر MediaStore القياسي.\n• لا يوجد تحميل أو تنفيذ أكواد ديناميكية (DCL).",
        requirementsAr = "تنبيه: أضف رابط سياسة الخصوصية في Google Play Console واذكر أن التطبيق لا يجمع بيانات شخصية."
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
                    text = "التراخيص والحقوق وسياسات النشر",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BurnishedGold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "مرجع شامل لجميع التراخيص المستخدمة في التطبيق وشروط النشر التجاري على متجر Google Play.",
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
                Text("نسخ ملخص الإسناد والتراخيص لمتجر Google Play")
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
                        label = { Text(cat.labelAr) },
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
                                text = entry.licenseBadge,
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
                                imageVector = if (entry.category == LicenseCategory.GOOGLE_PLAY) {
                                    Icons.Default.VerifiedUser
                                } else {
                                    Icons.Default.CheckCircle
                                },
                                contentDescription = null,
                                tint = SanctuaryEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = entry.commercialStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = SanctuaryEmerald
                            )
                        }
                    }

                    Text(
                        text = entry.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory
                    )
                    Text(
                        text = entry.detailsAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = ElevatedCardHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = entry.requirementsAr,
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
    appendLine("تطبيق تلاوة شورتس (TilawahShorts) — إشعارات التراخيص والإسناد:")
    appendLine("• الخطوط العربية (Amiri, Scheherazade New, Reem Kufi, Cairo): رخصة SIL Open Font License 1.1.")
    appendLine("• مكتبات أندرويد و Jetpack Compose و Retrofit و OkHttp و Moshi و Coil و DataStore: رخصة Apache License 2.0.")
    appendLine("• المؤثرات الصوتية الخلفية وصدى المسجد: توليد ومعالجة رقمية (DSP) داخل التطبيق خالية من حقوق الملكية.")
    appendLine("• معالجة خلفيات الفيديو والصور الممزوجة: عبر أدوات أندرويد القياسية (Photo Picker و MediaMetadataRetriever) محلياً.")
    appendLine("• نصوص القرآن والترجمات: من مستودع al-moshaf-data الموحد، مع إسناد Tanzil وشروط عدم تعديل النص.")
    appendLine("• التلاوات الصوتية: فهرس AlQuran.cloud مع ملفات من Islamic Network CDN فقط؛ الحقوق للقراء أو أصحاب الحقوق وليست رخصة مفتوحة.")
}
