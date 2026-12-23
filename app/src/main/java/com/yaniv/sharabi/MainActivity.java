package com.yaniv.sharabi;
import android.app.*;import android.os.*;import android.widget.*;import android.net.*;import android.content.*;
import java.net.*;
public class MainActivity extends Activity{
 TextView t;VideoView v;EditText ip,u,p;SharedPreferences s;
 void light(){new Thread(()->{try{
  Socket k=new Socket();k.connect(new InetSocketAddress("192.168.1.50",502),2000);
  int a=2048+161;k.getOutputStream().write(new byte[]{0,1,0,0,0,6,1,5,(byte)(a>>8),(byte)a,(byte)0xFF,0});
  byte[] r=new byte[12];int n=k.getInputStream().read(r);k.close();
  runOnUiThread(()->t.setText(n>0?"מחובר ✓":"אין תשובה מהבקר"));
 }catch(Exception e){runOnUiThread(()->t.setText("לא מחובר: "+e.getMessage()));}}).start();}
 void cam(int c){
  s.edit().putString("ip",ip.getText()+"").putString("u",u.getText()+"").putString("p",p.getText()+"").apply();
  String url="rtsp://"+u.getText()+":"+p.getText()+"@"+ip.getText()+":554/Streaming/Channels/"+c+"02";
  t.setText("טוען מצלמה "+c+"...");v.setVideoURI(Uri.parse(url));v.start();}
 EditText field(String h,String val){EditText e=new EditText(this);e.setHint(h);e.setText(val);return e;}
 protected void onCreate(Bundle b){super.onCreate(b);s=getSharedPreferences("x",0);
  ScrollView sv=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(30,30,30,30);
  t=new TextView(this);t.setText("Sharabi - בקרת ניידות");t.setTextSize(24);
  Button btn=new Button(this);btn.setText("תאורה M161");btn.setTextSize(24);btn.setOnClickListener(x->light());
  ip=field("IP של NVR",s.getString("ip","192.168.1.64"));
  u=field("שם משתמש",s.getString("u","admin"));
  p=field("סיסמה",s.getString("p",""));p.setInputType(129);
  v=new VideoView(this);v.setLayoutParams(new LinearLayout.LayoutParams(-1,600));
  v.setOnPreparedListener(mp->t.setText("מצלמה עובדת ✓"));
  v.setOnErrorListener((mp,a,c)->{t.setText("מצלמה לא נטענה. בדוק IP / סיסמה / WiFi");return true;});
  l.addView(t);l.addView(btn);l.addView(ip);l.addView(u);l.addView(p);
  LinearLayout row=new LinearLayout(this);
  for(int i=1;i<=6;i++){int c=i;Button cb=new Button(this);cb.setText(""+i);cb.setOnClickListener(x->cam(c));row.addView(cb);}
  l.addView(row);l.addView(v);sv.addView(l);setContentView(sv);}
}
