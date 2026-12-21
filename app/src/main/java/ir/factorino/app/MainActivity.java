package ir.factorino.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.text.NumberFormat;
import java.util.*;

public class MainActivity extends Activity {
    final int purple=Color.rgb(91,65,163), ink=Color.rgb(48,42,69), pale=Color.rgb(246,242,255), teal=Color.rgb(40,166,157);
    DB db; LinearLayout root, body; EditText customer, phone, desc, qty, price, discount, paid, note; Spinner store;
    TextView totalView, status; long editing=-1; int rows=1;
    String[] stores={"لوازم هنری آهنگری","فروشگاه فرشتگان","فروشگاه اکسسوری روجا"};
    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(purple);getWindow().setNavigationBarColor(Color.WHITE);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);db=new DB(this);home();}
    GradientDrawable bg(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(24);if(stroke!=0)d.setStroke(1,stroke);return d;}
    TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);t.setTypeface(Typeface.DEFAULT,Typeface.NORMAL);return t;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
    LinearLayout line(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);return l;}
    void base(String title){root=column();root.setBackgroundColor(Color.rgb(249,247,253));setContentView(root);LinearLayout head=column();head.setPadding(20,18,20,20);head.setBackground(bg(purple,0));TextView h=text("فاکتورینو",24,Color.WHITE);h.setTypeface(null,Typeface.BOLD);head.addView(h);TextView sub=text(title,13,Color.rgb(231,222,255));head.addView(sub);root.addView(head);ScrollView sc=new ScrollView(this);body=column();body.setPadding(16,16,16,22);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));}
    void card(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=12;v.setBackground(bg(Color.WHITE,Color.rgb(232,225,245)));v.setPadding(16,14,16,14);body.addView(v,p);}
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackground(bg(purple,0));return b;}
    EditText field(String hint,String value,int input){EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setHint(hint);e.setTextSize(14);e.setTextColor(ink);e.setHintTextColor(Color.GRAY);e.setInputType(input);e.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);e.setPadding(12,4,12,4);e.setBackground(bg(pale,Color.rgb(226,217,244)));return e;}
    void label(LinearLayout l,String s){TextView t=text(s,13,ink);t.setTypeface(null,Typeface.BOLD);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=9;p.bottomMargin=5;l.addView(t,p);}
    void home(){base("مدیریت فاکتور و فروش");TextView welcome=text("سلام! به فضای مدیریت فروش خوش آمدید.",16,ink);welcome.setTypeface(null,Typeface.BOLD);card(welcome);
        Cursor c=db.getReadableDatabase().rawQuery("SELECT COUNT(*),COALESCE(SUM(total),0) FROM invoices",null);c.moveToFirst();int count=c.getInt(0);long sales=c.getLong(1);c.close();
        LinearLayout stats=line();stats.addView(stat("تعداد فاکتورها",fa(count)),new LinearLayout.LayoutParams(0,-2,1));stats.addView(stat("جمع فروش",money(sales)+" تومان"),new LinearLayout.LayoutParams(0,-2,1));card(stats);
        Button n=button("＋  ثبت فاکتور جدید");card(n);n.setOnClickListener(v->invoice());
        Button list=button("▤  فاکتورهای ثبت‌شده");card(list);list.setOnClickListener(v->invoices());
        Button st=button("▣  مدیریت فروشگاه‌ها");card(st);st.setOnClickListener(v->storesDialog());
        TextView foot=text("اطلاعات فاکتورها روی همین دستگاه ذخیره می‌شود.",12,Color.GRAY);card(foot);
    }
    TextView stat(String title,String value){LinearLayout l=column();TextView a=text(title,12,Color.GRAY),b=text(value,17,purple);b.setTypeface(null,Typeface.BOLD);l.addView(a);l.addView(b);return wrap(l);}
    TextView wrap(View v){TextView t=new TextView(this);t.setVisibility(View.GONE);return t;}
    void invoice(){editing=-1;rows=1;base("صدور فاکتور فروش");LinearLayout f=column();label(f,"فروشگاه");store=new Spinner(this);ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,stores);store.setAdapter(ad);f.addView(store);
        label(f,"نام مشتری");customer=field("نام و نام خانوادگی","",android.text.InputType.TYPE_CLASS_TEXT);f.addView(customer);
        label(f,"شماره تماس");phone=field("شماره همراه","",android.text.InputType.TYPE_CLASS_PHONE);f.addView(phone);
        label(f,"شرح کالا / خدمت");desc=field("مثلاً رنگ اکریلیک ۷۵ میل","",android.text.InputType.TYPE_CLASS_TEXT);f.addView(desc);
        LinearLayout pair=line();qty=field("تعداد","1",android.text.InputType.TYPE_CLASS_NUMBER);price=field("قیمت واحد (تومان)","0",android.text.InputType.TYPE_CLASS_NUMBER);pair.addView(qty,new LinearLayout.LayoutParams(0,52,1));pair.addView(space(8),new LinearLayout.LayoutParams(8,1));pair.addView(price,new LinearLayout.LayoutParams(0,52,1));f.addView(pair);
        label(f,"تخفیف (تومان)");discount=field("۰","0",android.text.InputType.TYPE_CLASS_NUMBER);f.addView(discount);
        label(f,"مبلغ دریافتی (تومان)");paid=field("۰","0",android.text.InputType.TYPE_CLASS_NUMBER);f.addView(paid);
        label(f,"توضیحات");note=field("یادداشت فاکتور","",android.text.InputType.TYPE_CLASS_TEXT);f.addView(note);
        totalView=text("مبلغ نهایی: ۰ تومان",18,purple);totalView.setTypeface(null,Typeface.BOLD);f.addView(totalView);TextWatcherCalc watcher=new TextWatcherCalc();qty.addTextChangedListener(watcher);price.addTextChangedListener(watcher);discount.addTextChangedListener(watcher);
        Button save=button("ذخیره فاکتور");f.addView(save);save.setOnClickListener(v->saveInvoice());card(f);Button back=button("بازگشت به داشبورد");card(back);back.setOnClickListener(v->home());
    }
    View space(int w){View v=new View(this);return v;}
    class TextWatcherCalc implements android.text.TextWatcher{public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){if(totalView!=null&&qty!=null&&price!=null){long q=num(qty),p=num(price),d=num(discount);totalView.setText("مبلغ نهایی: "+money(Math.max(0,q*p-d))+" تومان");}}public void afterTextChanged(android.text.Editable e){}}
    long num(EditText e){try{return Long.parseLong(e.getText().toString().replaceAll("[^0-9]",""));}catch(Exception x){return 0;}}
    void saveInvoice(){String name=customer.getText().toString().trim(),item=desc.getText().toString().trim();long q=num(qty),p=num(price),d=num(discount),pay=num(paid),sum=q*p,total=Math.max(0,sum-d);if(name.isEmpty()||item.isEmpty()||q<1||p<0){toast("نام مشتری، شرح کالا، تعداد و قیمت را بررسی کنید.");return;}if(pay>total){toast("مبلغ دریافتی از مبلغ نهایی بیشتر است.");return;}
        SQLiteDatabase w=db.getWritableDatabase();w.execSQL("INSERT INTO invoices(store,customer,phone,item,qty,unit_price,discount,total,paid,note,created) VALUES(?,?,?,?,?,?,?,?,?,?,?)",new Object[]{stores[store.getSelectedItemPosition()],name,phone.getText().toString(),item,q,p,d,total,pay,note.getText().toString(),System.currentTimeMillis()});toast("فاکتور ذخیره شد.");home();}
    void invoices(){base("سوابق فاکتورها");Cursor c=db.getReadableDatabase().rawQuery("SELECT id,store,customer,item,total,paid FROM invoices ORDER BY id DESC",null);if(c.getCount()==0){card(text("هنوز فاکتوری ثبت نشده است.",15,ink));}while(c.moveToNext()){final long id=c.getLong(0);LinearLayout l=column();TextView title=text("فاکتور شماره "+fa(id)+" — "+c.getString(2),15,purple);title.setTypeface(null,Typeface.BOLD);l.addView(title);l.addView(text(c.getString(1)+" | "+c.getString(3),12,ink));l.addView(text("مبلغ: "+money(c.getLong(4))+" تومان | دریافتی: "+money(c.getLong(5)),13,ink));Button del=button("حذف فاکتور");l.addView(del);del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("این فاکتور حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(a,b)->{db.getWritableDatabase().delete("invoices","id=?",new String[]{""+id});invoices();}).show());card(l);}c.close();Button back=button("بازگشت");card(back);back.setOnClickListener(v->home());}
    void storesDialog(){new AlertDialog.Builder(this).setTitle("فروشگاه‌های فعال").setItems(stores,(d,w)->toast(stores[w])).setPositiveButton("باشه",null).show();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    String money(long n){return NumberFormat.getInstance(new Locale("en","US")).format(n);}
    String fa(int n){return (""+n).replace('0','۰').replace('1','۱').replace('2','۲').replace('3','۳').replace('4','۴').replace('5','۵').replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹');}
    class DB extends SQLiteOpenHelper{DB(Context c){super(c,"factorino.db",null,1);}public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE invoices(id INTEGER PRIMARY KEY AUTOINCREMENT,store TEXT,customer TEXT,phone TEXT,item TEXT,qty INTEGER,unit_price INTEGER,discount INTEGER,total INTEGER,paid INTEGER,note TEXT,created INTEGER)");}public void onUpgrade(SQLiteDatabase d,int o,int n){}}
}
