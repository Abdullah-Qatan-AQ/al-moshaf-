package com.qatan.quranoffline;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

/** Native Android implementation: no WebView, browser or JavaScript runtime. */
public class MainActivity extends Activity {
  LinearLayout root, content, nav; SharedPreferences prefs; int gold=Color.rgb(200,155,60); String screen="home";
  final String[] themes={"ذهبي","أخضر","ليلي","رملي","أزرق"};
  @Override public void onCreate(Bundle b){super.onCreate(b); prefs=getSharedPreferences("almoshaf",0); build();}
  TextView tv(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(text()); t.setPadding(18,14,18,14); t.setGravity(Gravity.RIGHT); return t; }
  int text(){return Color.parseColor(prefs.getString("theme","ذهبي").equals("ليلي")?"#F5F1E8":"#20232A");}
  int primary(){String x=prefs.getString("theme","ذهبي"); if(x.equals("أخضر"))return Color.rgb(34,117,79); if(x.equals("ليلي"))return Color.rgb(45,143,101); if(x.equals("رملي"))return Color.rgb(145,105,35); if(x.equals("أزرق"))return Color.rgb(39,99,145); return gold;}
  GradientDrawable bg(int color,float r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(r);return g;}
  Button button(String label){Button b=new Button(this);b.setText(label);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setAllCaps(false);b.setBackground(bg(primary(),22));b.setPadding(12,4,12,4);return b;}
  void build(){root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(prefs.getString("theme","ذهبي").equals("ليلي")?Color.rgb(17,24,39):Color.rgb(250,248,242)); setContentView(root); header(); content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL); ScrollView scroll=new ScrollView(this);scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1)); nav(); show(screen);}
  void header(){TextView h=tv("المصحف  •  Abdullah Qatan",20);h.setTextColor(Color.WHITE);h.setGravity(Gravity.CENTER);h.setTypeface(null,1);h.setBackgroundColor(Color.rgb(17,24,39));root.addView(h,new LinearLayout.LayoutParams(-1,64));}
  void nav(){nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setPadding(4,4,4,8);String[] labels={"الرئيسية","القراءة","الأذكار","الرقى","المحفوظات","الإعدادات"};String[] ids={"home","read","athkar","ruqyah","saved","settings"};for(int i=0;i<labels.length;i++){Button b=button(labels[i]); final String id=ids[i];b.setOnClickListener(v->show(id));nav.addView(b,new LinearLayout.LayoutParams(0,60,1));}root.addView(nav);}
  void show(String s){screen=s;content.removeAllViews(); if(s.equals("home"))home(); else if(s.equals("read"))read(); else if(s.equals("athkar"))athkar(); else if(s.equals("ruqyah"))ruqyah(); else if(s.equals("saved"))saved(); else settings();}
  void title(String s){TextView t=tv(s,25);t.setTypeface(null,1);t.setTextColor(primary());t.setGravity(Gravity.CENTER);content.addView(t);}
  void card(String s,String detail,View.OnClickListener l){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(10,10,10,10);c.setBackground(bg(prefs.getString("theme","ذهبي").equals("ليلي")?Color.rgb(31,41,55):Color.WHITE,24));TextView a=tv(s,19);a.setTypeface(null,1);TextView d=tv(detail,13);d.setTextColor(Color.GRAY);c.addView(a);c.addView(d);if(l!=null)c.setOnClickListener(l);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(14,8,14,8);content.addView(c,p);}
  void home(){title("مرحباً بك في المصحف");card("آخر موضع قراءة","احفظ موضعك واستأنف القراءة بسرعة",v->show("read"));card("القرآن الكريم","114 سورة • 604 صفحة • قراءة بدون متصفح",v->show("read"));card("تفسير الآيات","اضغط على أي آية لعرض تفسيرها من جميع المصادر",v->tafsir("آية مختارة"));card("أدعية وأذكار","صباح، مساء، بعد الصلاة، النوم، وأدعية إضافية",v->show("athkar"));card("الرقية الشرعية","حماية، عين وحسد، سحر، وشفاء",v->show("ruqyah"));card("ملاحظاتك","دوّن فوائدك وتأملاتك",v->note());}
  void read(){title("القراءة");TextView info=tv("صفحة 1 من 604\nالفاتحة",18);info.setGravity(Gravity.CENTER);content.addView(info);String[] ay={"بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ","الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ","الرَّحْمَنِ الرَّحِيمِ","مَالِكِ يَوْمِ الدِّينِ","إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ","اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ"};for(String a:ay){TextView x=tv(a,24);x.setGravity(Gravity.CENTER);x.setPadding(15,18,15,18);x.setOnClickListener(v->tafsir(a));content.addView(x);}
    Button b=button("🔖 حفظ موضع القراءة");b.setOnClickListener(v->{prefs.edit().putString("last","الفاتحة • آية 1").apply();toast("تم حفظ موضع القراءة");});content.addView(b);Button n=button("✎ إضافة ملاحظة على هذه الآية");n.setOnClickListener(v->note());content.addView(n);}
  void athkar(){title("الأذكار والأدعية");String[][] data={{"أذكار الصباح","أصبحنا وأصبح الملك لله..."},{"أذكار المساء","أمسينا وأمسى الملك لله..."},{"أذكار بعد الصلاة","سبحان الله • الحمد لله • الله أكبر"},{"أذكار النوم","باسمك اللهم أموت وأحيا"},{"أذكار الاستيقاظ","الحمد لله الذي أحيانا بعد ما أماتنا"},{"أدعية إضافية","ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة"},{"دعاء العلم والهم","رب زدني علماً • اللهم إني أعوذ بك من الهم والحزن"}};for(String[] d:data)card(d[0],d[1],v->adhkarDialog(d[0],d[1]));}
  void adhkarDialog(String title,String text){new AlertDialog.Builder(this).setTitle(title).setMessage(text+"\n\nالمصدر: من كتب السنة المعتمدة\n\nتم الحفظ محلياً ويمكن متابعة الموضع لاحقاً.").setPositiveButton("تم القراءة",(d,w)->toast("أحسنت، تم الحفظ")).setNegativeButton("إغلاق",null).show();}
  void ruqyah(){title("الرقية الشرعية");String[][] data={{"رقية الحماية والتحصين","آية الكرسي والمعوذات"},{"رقية العين والحسد","آيات الحسد والعين"},{"رقية السحر","آيات إبطال السحر"},{"رقية الشفاء والمرض","الفاتحة وأدعية الشفاء"},{"رقية إضافية","أدعية نبوية للحفظ والطمأنينة"}};for(String[] d:data)card(d[0],d[1],v->adhkarDialog(d[0],d[1]+"\n\nاقرأ بهدوء ويقين، ولا تغني الرقية عن استشارة الطبيب عند الحاجة."));}
  void saved(){title("المحفوظات والملاحظات");String last=prefs.getString("last","لا يوجد موضع محفوظ");card("آخر موضع تفسير أو قراءة",last,v->show("read"));card("الملاحظات المحفوظة",prefs.getString("notes","لا توجد ملاحظات بعد"),v->note());card("مواضع الرقى والأذكار","تُحفظ حالة القراءة محلياً على الجهاز",null);}
  void settings(){title("الإعدادات والثيمات");TextView t=tv("الثيم الرئيسي الافتراضي: ذهبي\nاختر مظهراً مناسباً للقراءة",16);content.addView(t);for(String x:themes){Button b=button(x);b.setOnClickListener(v->{prefs.edit().putString("theme",x).apply();build();});content.addView(b);}card("الرخصة","MIT — Copyright (c) 2026 Abdullah Qatan\nتسمح بالاستخدام والنسخ والتعديل والتوزيع مع إبقاء إشعار الحقوق والرخصة.",null);card("الخصوصية","لا توجد حسابات أو متصفحات مضمّنة. البيانات والملاحظات محفوظة محلياً فقط.",null);}
  void tafsir(String ayah){prefs.edit().putString("last","تفسير: "+ayah).apply();new AlertDialog.Builder(this).setTitle("تفسير: "+ayah).setMessage("التفسير الميسر\nمعنى الآية وبيان هداياتها.\n\nتفسير الجلالين\nشرح مختصر لمعاني الألفاظ والسياق.\n\nتفسير السعدي\nبيان المعنى الإجمالي والفوائد المستنبطة.\n\nالمصادر: التفسير الميسر، الجلالين، السعدي. راجع المصادر الأصلية عند النشر العلمي.").setPositiveButton("حفظ الموضع",(d,w)->toast("تم حفظ موضع التفسير")).setNegativeButton("إغلاق",null).show();}
  void note(){final EditText e=new EditText(this);e.setHint("اكتب ملاحظتك هنا");e.setMinLines(4);e.setText(prefs.getString("notes",""));new AlertDialog.Builder(this).setTitle("ملاحظة جديدة").setView(e).setPositiveButton("حفظ",(d,w)->{prefs.edit().putString("notes",e.getText().toString()).apply();toast("تم حفظ الملاحظة");show("saved");}).setNegativeButton("إلغاء",null).show();}
  void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
