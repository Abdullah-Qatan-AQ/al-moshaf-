package com.qatan.quranoffline;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Optional, on-demand recitation downloads kept in the app's private storage. */
public class OfflineAudioActivity extends Activity {
  private static final String API = "https://api.alquran.cloud/v1/surah/";
  private static final String CDN_HOST = "cdn.islamic.network";
  private final String[] editions = {"ar.alafasy", "ar.husary", "ar.minshawi", "ar.abdulbasitmurattal"};
  private Spinner editionSpinner, surahSpinner;
  private TextView status;
  private ProgressBar progress;
  private Button download;
  private final ExecutorService executor = Executors.newSingleThreadExecutor();
  private final Handler main = new Handler(Looper.getMainLooper());

  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL); root.setPadding(24, 24, 24, 24);
    TextView title = new TextView(this); title.setText("التلاوات دون إنترنت"); title.setTextSize(24); title.setGravity(Gravity.CENTER); root.addView(title);
    TextView note = new TextView(this); note.setText("نزّل سورة محددة إلى مساحة التطبيق الخاصة. التسجيلات ليست ملكية عامة أو ترخيصًا مفتوحًا؛ للاستخدام الشخصي أو التعليمي وفق الشروط الرسمية."); note.setTextSize(15); note.setPadding(0, 18, 0, 18); root.addView(note);
    editionSpinner = new Spinner(this); editionSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"العفاسي", "الحصري", "المنشاوي", "عبد الباسط"})); root.addView(editionSpinner);
    String[] surahs = new String[114]; for (int i = 0; i < surahs.length; i++) surahs[i] = "السورة " + (i + 1);
    surahSpinner = new Spinner(this); surahSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, surahs)); root.addView(surahSpinner);
    int requestedSurah = getIntent().getIntExtra("surah", 0);
    if (requestedSurah >= 1 && requestedSurah <= 114) surahSpinner.setSelection(requestedSurah - 1);
    download = new Button(this); download.setText("تنزيل السورة"); download.setOnClickListener(v -> startDownload()); root.addView(download);
    progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); progress.setMax(100); progress.setVisibility(View.GONE); root.addView(progress, new LinearLayout.LayoutParams(-1, -2));
    status = new TextView(this); status.setText("اختر القارئ والسورة ثم ابدأ التنزيل."); status.setPadding(0, 18, 0, 0); root.addView(status);
    Button terms = new Button(this); terms.setText("الشروط الرسمية: alquran.cloud/terms-and-conditions"); terms.setOnClickListener(v -> startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://alquran.cloud/terms-and-conditions")))); root.addView(terms);
    setContentView(root);
  }

  private void startDownload() {
    final int surah = surahSpinner.getSelectedItemPosition() + 1;
    final String edition = editions[editionSpinner.getSelectedItemPosition()];
    download.setEnabled(false); progress.setVisibility(View.VISIBLE); progress.setProgress(0); status.setText("جارٍ الحصول على فهرس السورة…");
    executor.execute(() -> {
      try {
        JSONArray ayahs = new JSONObject(readUrl(API + surah + "/" + edition)).getJSONObject("data").getJSONArray("ayahs");
        File dir = new File(getFilesDir(), "recitations/" + edition + "/surah-" + surah); if (!dir.exists() && !dir.mkdirs()) throw new IOException("تعذر إنشاء مساحة التخزين");
        for (int i = 0; i < ayahs.length(); i++) {
          JSONObject ayah = ayahs.getJSONObject(i); String audio = ayah.optString("audio", "");
          URL validated = validateAudioUrl(audio); File target = new File(dir, String.format("%03d.mp3", i + 1));
          if (!target.exists() || target.length() < 512) downloadFile(validated, target);
          final int done = i + 1, total = ayahs.length(); main.post(() -> { progress.setProgress(Math.round(done * 100f / total)); status.setText("تم تنزيل " + done + " من " + total + " آية"); });
        }
        main.post(() -> { download.setEnabled(true); status.setText("اكتمل التنزيل وحُفظ داخل بيانات التطبيق."); });
      } catch (Exception e) { main.post(() -> { download.setEnabled(true); status.setText("تعذر إكمال التنزيل: " + e.getMessage()); }); }
    });
  }

  private URL validateAudioUrl(String raw) throws Exception {
    URL url = new URL(raw);
    if (!"https".equalsIgnoreCase(url.getProtocol()) || !CDN_HOST.equalsIgnoreCase(url.getHost())) throw new SecurityException("رابط صوت خارج CDN الرسمي مرفوض");
    return url;
  }

  private String readUrl(String raw) throws Exception {
    HttpURLConnection c = (HttpURLConnection) new URL(raw).openConnection(); c.setConnectTimeout(20000); c.setReadTimeout(30000); c.setRequestProperty("Accept", "application/json");
    try { if (c.getResponseCode() / 100 != 2) throw new IOException("HTTP " + c.getResponseCode()); return readStream(c.getInputStream()); } finally { c.disconnect(); }
  }
  private void downloadFile(URL url, File target) throws Exception {
    HttpURLConnection c = (HttpURLConnection) url.openConnection(); c.setConnectTimeout(20000); c.setReadTimeout(60000);
    File temp = new File(target.getParentFile(), target.getName() + ".part");
    int responseCode = c.getResponseCode();
    if (responseCode / 100 != 2) { c.disconnect(); throw new IOException("HTTP audio " + responseCode); }
    try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(temp)) { byte[] b = new byte[8192]; int n; while ((n = in.read(b)) != -1) out.write(b, 0, n); }
    finally { c.disconnect(); }
    if (temp.length() < 512) { temp.delete(); throw new IOException("ملف صوت فارغ أو غير صالح"); }
    if (target.exists()) target.delete(); if (!temp.renameTo(target)) throw new IOException("تعذر حفظ الملف");
  }
  private String readStream(InputStream in) throws IOException { StringBuilder s = new StringBuilder(); try (BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"))) { String line; while ((line = r.readLine()) != null) s.append(line); } return s.toString(); }
  @Override protected void onDestroy() { executor.shutdownNow(); super.onDestroy(); }
}
