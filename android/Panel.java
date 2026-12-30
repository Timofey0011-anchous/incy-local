package local.inspector;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.Base64;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;
import org.json.*;

public final class Panel {
    final Activity a;
    static int[] colors;
    public static void palette(int bg,int card,int ink,int muted,int accent,int error){
        colors=new int[]{bg,card,ink,muted,accent,error};
    }
    final int bg,panel,ink,muted,lime,error,highlight;
    final boolean light;
    final Typeface face,bold;
    static int solid(int c,int under){
        int alpha=Color.alpha(c);
        return Color.rgb((Color.red(c)*alpha+Color.red(under)*(255-alpha))/255,(Color.green(c)*alpha+Color.green(under)*(255-alpha))/255,(Color.blue(c)*alpha+Color.blue(under)*(255-alpha))/255);
    }
    Dialog dialog;
    LinearLayout root,body;
    String link="",source="",label="",query="";
    boolean temporary=false;
    List<Item> loaded=new ArrayList<>();
    Runnable back;
    Panel(Activity a){
        this.a=a;
        face=Build.VERSION.SDK_INT>=26?a.getResources().getFont(0x7f090001):Typeface.DEFAULT;
        bold=Build.VERSION.SDK_INT>=26?a.getResources().getFont(0x7f090003):Typeface.DEFAULT_BOLD;
        int[] c=colors;
        bg=c[0]; panel=solid(c[1],bg); ink=c[2]; muted=c[3]; lime=c[4];
        light=Color.red(bg)*299+Color.green(bg)*587+Color.blue(bg)*114>150000;
        error=light?0xffab192b:c[5];
        highlight=solid((lime&0xffffff)|0x45000000,bg);
    }
    int dp(int n){return Math.round(a.getResources().getDisplayMetrics().density*n);}
    GradientDrawable shape(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(16));g.setStroke(Math.max(1,dp(1)),(ink&0xffffff)|0x20000000);return g;}
    TextView text(String s,int size,int color){
        TextView t=new TextView(a);t.setTypeface(face);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(dp(9),dp(7),dp(9),dp(7));return t;
    }
    TextView action(String title,Runnable run){
        TextView b=text(title,14,lime);b.setGravity(Gravity.CENTER);b.setTypeface(bold);b.setMinHeight(dp(43));
        b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(highlight),shape(panel),null));b.setOnClickListener(v->run.run());return b;
    }
    private static java.lang.ref.WeakReference<Activity> host=new java.lang.ref.WeakReference<>(null);
    static Activity hostActivity(){return host.get();}
    private static Panel opened;
    private Dialog gate;
    public static void resume(Activity a){host=new java.lang.ref.WeakReference<>(a);}
    public static void lock(Activity a){
        if(host.get()==a)host.clear();
        Panel p=opened;
        if(p==null||p.a!=a)return;
        opened=null;
        p.stopPreview();
        if(p.gate!=null)p.gate.dismiss();
        if(p.dialog!=null)p.dialog.dismiss();
        p.loaded.clear();p.link=p.source=p.label=p.query="";
    }
    public static void requestPin(){
        Activity a=host.get();
        if(a==null||a.isFinishing()||a.isDestroyed()||opened!=null)return;
        Panel p=new Panel(a);
        opened=p;
        p.ask();
    }
    private static boolean verify(char[] chars){
        boolean modern=Build.VERSION.SDK_INT>=26;
        javax.crypto.spec.PBEKeySpec spec=new javax.crypto.spec.PBEKeySpec(chars,
            Base64.decode("@SALT@",Base64.DEFAULT),120000,256);
        try{
            byte[] calculated=javax.crypto.SecretKeyFactory.getInstance(modern?"PBKDF2WithHmacSHA256":"PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
            byte[] expected=Base64.decode(modern?"@SHA256@":"@SHA1@",Base64.DEFAULT);
            return java.security.MessageDigest.isEqual(calculated,expected);
        }catch(Exception e){return false;}
        finally{spec.clearPassword();Arrays.fill(chars,'\0');}
    }
    // Older window managers need resize for the numeric keyboard.
    @SuppressWarnings("deprecation")
    private static void keyboardLayout(Window w,boolean visible){
        int mode=visible?WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE:0;
        if(Build.VERSION.SDK_INT<30)mode|=WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        w.setSoftInputMode(mode);
    }
    private void ask(){
        final Dialog d=new Dialog(a,light?android.R.style.Theme_Material_Light_Dialog_NoActionBar:android.R.style.Theme_Material_Dialog_NoActionBar);
        gate=d;
        d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        d.getWindow().setBackgroundDrawable(shape(bg));
        keyboardLayout(d.getWindow(),true);
        LinearLayout form=column();form.setPadding(dp(15),dp(15),dp(15),dp(15));
        TextView title=text("Серверы VLESS",20,ink);title.setTypeface(bold);
        title.setGravity(Gravity.CENTER);add(form,title);
        TextView hint=text("Введите четырёхзначный PIN",14,muted);hint.setGravity(Gravity.CENTER);add(form,hint);
        EditText pin=new EditText(a);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        pin.setImeOptions(EditorInfo.IME_ACTION_DONE|EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        pin.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
        pin.setSaveEnabled(false);pin.setLongClickable(false);pin.setTextIsSelectable(false);
        if(Build.VERSION.SDK_INT>=26)pin.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        pin.setTextColor(lime);pin.setGravity(Gravity.CENTER);pin.setTextSize(25);pin.setLetterSpacing(0.35f);
        pin.setMinHeight(dp(62));pin.setBackground(shape(panel));pin.setContentDescription("PIN");
        add(form,pin);
        LinearLayout buttons=row(form);
        cell(buttons,action("Отмена",d::dismiss));
        SharedPreferences store=a.getSharedPreferences("local-editor",0);
        Runnable submit=()->{
            if(!pin.isEnabled()||!d.isShowing())return;
            long left=store.getLong("blockedUntil",0)-System.currentTimeMillis();
            if(left>0 && left<=30000){pin.setText("");hint.setText("Повторите через "+((left+999)/1000)+" с");return;}
            if(pin.length()!=4){hint.setText("Введите все 4 цифры");return;}
            char[] chars=new char[4];pin.getText().getChars(0,4,chars,0);
            pin.setEnabled(false);pin.setText("");hint.setText("Проверка…");
            new Thread(()->{
                boolean ok=verify(chars);
                a.runOnUiThread(()->{
                    if(opened!=this||host.get()!=a||!d.isShowing()||a.isFinishing()||a.isDestroyed())return;
                    if(ok){
                        store.edit().remove("failed").remove("blockedUntil").apply();
                        gate=null;d.dismiss();show();
                    }else{
                        int fails=store.getInt("failed",0)+1;
                        if(fails>=5){
                            store.edit().putInt("failed",0).putLong("blockedUntil",System.currentTimeMillis()+30000).apply();
                            hint.setText("Повторите через 30 с");
                        }else{
                            store.edit().putInt("failed",fails).apply();
                            hint.setText("Неверный PIN. Попробуйте ещё раз.");
                        }
                        hint.setTextColor(error);pin.setEnabled(true);pin.requestFocus();
                        a.getSystemService(InputMethodManager.class).showSoftInput(pin,0);
                    }
                });
            }).start();
        };
        cell(buttons,action("Войти",submit));
        pin.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_DONE){submit.run();return true;}return false;});
        d.setContentView(form);d.setCanceledOnTouchOutside(true);
        d.setOnDismissListener(x->{pin.setText("");if(gate==d){gate=null;if(opened==this)opened=null;}});
        d.show();d.getWindow().setLayout(Math.min(dp(360),a.getResources().getDisplayMetrics().widthPixels-dp(34)),-2);pin.requestFocus();
    }

    LinearLayout column(){LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);return l;}
    void add(LinearLayout to,View v){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.bottomMargin=dp(7);to.addView(v,l);}
    void add(View v){add(body,v);}
    LinearLayout row(LinearLayout to){LinearLayout r=new LinearLayout(a);r.setGravity(Gravity.CENTER_VERTICAL);add(to,r);return r;}
    void cell(LinearLayout r,View b){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);r.addView(b,lp);}
    void note(String s){add(text(s,14,muted));}
    void toast(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
    private void show(){
        dialog=new Dialog(a,light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar);
        root=column();root.setBackgroundColor(bg);root.setPadding(dp(16),dp(6),dp(16),dp(12));
        FrameLayout safe=new FrameLayout(a);safe.setFitsSystemWindows(true);
        if(Build.VERSION.SDK_INT>=30)safe.setOnApplyWindowInsetsListener((view,insets)->{
            Insets edges=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime()|WindowInsets.Type.displayCutout());
            view.setPadding(edges.left,edges.top,edges.right,edges.bottom);
            return WindowInsets.CONSUMED;
        });
        safe.setBackgroundColor(bg);safe.addView(root,new FrameLayout.LayoutParams(-1,-1));
        dialog.setContentView(safe);
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        keyboardLayout(dialog.getWindow(),false);
        dialog.setOnKeyListener((d,key,e)->{
            if(key==KeyEvent.KEYCODE_BACK){if(e.getAction()==KeyEvent.ACTION_UP)back.run();return true;}return false;
        });
        dialog.setOnDismissListener(d->{stopPreview();if(opened==this)opened=null;loaded.clear();link=source=label=query="";back=null;body=root=null;dialog=null;});
        dialog.show();servers();
    }
    private volatile Thread preview;
    private HttpURLConnection connection;
    private synchronized void stopPreview(){
        Thread task=preview;
        preview=null;
        if(task==null)return;
        task.interrupt();
        HttpURLConnection current=connection;
        connection=null;
        if(current!=null)new Thread(current::disconnect,"PreviewClose").start();
    }
    void page(String title,Runnable parent){
        stopPreview();
        back=parent;root.removeAllViews();
        LinearLayout h=row(root);
        TextView arrow=action("←",parent);arrow.setTextSize(23);arrow.setTextColor(ink);arrow.setBackground(null);arrow.setMinWidth(dp(42));arrow.setContentDescription("Назад");h.addView(arrow);
        TextView t=text(title,19,ink);t.setTypeface(bold);t.setMaxLines(2);cell(h,t);
        TextView done=action("Готово",dialog::dismiss);done.setBackground(null);h.addView(done);View rule=new View(a);rule.setBackgroundColor((ink&0xffffff)|0x27000000);root.addView(rule,new LinearLayout.LayoutParams(-1,Math.max(1,dp(1))));
    }
    void tabs(String[] names,Runnable[] handlers,int selected){
        LinearLayout r=row(root);r.setBackground(shape(panel));r.setPadding(dp(3),dp(3),dp(3),dp(3));((LinearLayout.LayoutParams)r.getLayoutParams()).topMargin=dp(12);
        for(int i=0;i<names.length;i++){
            TextView b=action(names[i],handlers[i]);b.setTextSize(12);b.setPadding(dp(2),dp(6),dp(2),dp(6));
            b.setBackground(null);b.setTextColor(i==selected?lime:muted);if(i==selected)b.setBackground(shape(highlight));cell(r,b);
        }
        ScrollView scroll=new ScrollView(a);body=column();scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    }
    void top(int selected){
        page("Серверы VLESS",dialog::dismiss);
        tabs(new String[]{"Серверы","VLESS","Подписка"},new Runnable[]{this::servers,this::editor,this::subscription},selected);
    }
    EditText edit(String title,String value,int lines){
        EditText e=new EditText(a);e.setTypeface(face);e.setHighlightColor(highlight);e.setHint(title);e.setText(value);e.setTextColor(ink);e.setHintTextColor(muted);e.setTextSize(15);
        e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS|(lines==1?0:InputType.TYPE_TEXT_FLAG_MULTI_LINE));
        e.setMaxLines(lines);e.setMinHeight(dp(48));e.setBackground(shape(panel));e.setPadding(dp(12),dp(10),dp(12),dp(10));
        if(Build.VERSION.SDK_INT>=26)e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        add(e);return e;
    }
    interface Change { void on(String s); }
    void observe(EditText e, Change handler){
        e.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){handler.on(s.toString());}
            public void afterTextChanged(Editable e){}
        });
    }
    void share(String data){
        if(opened!=this||dialog==null||!dialog.isShowing()||data.isEmpty())return;
        if(data.getBytes(StandardCharsets.UTF_8).length>400000){toast("Слишком большой объём данных");return;}
        try{Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,data);a.startActivity(Intent.createChooser(send,"Поделиться сервером"));}catch(Exception e){toast("Не удалось открыть меню отправки");}
    }
    void copy(String data){
        if(data==null||data.isEmpty()){toast("Нет данных");return;}
        if(data.getBytes(StandardCharsets.UTF_8).length>400000){toast("Слишком много данных для буфера");return;}
        try{
            ClipData c=ClipData.newPlainText("VPN",data);
            {PersistableBundle ex=new PersistableBundle();ex.putBoolean("android.content.extra.IS_SENSITIVE",true);c.getDescription().setExtras(ex);}
            a.getSystemService(android.content.ClipboardManager.class).setPrimaryClip(c);
            if(Build.VERSION.SDK_INT<33)toast("Скопировано");
        }catch(Exception e){toast("Не удалось скопировать");}
    }
    void paste(EditText e){
        ClipData c=a.getSystemService(android.content.ClipboardManager.class).getPrimaryClip();
        if(c!=null&&c.getItemCount()>0)e.setText(c.getItemAt(0).getText());else toast("Буфер пуст");
    }
    static class Item{
        Object model;String name,raw;JSONObject data;boolean generated;
        final String searchName;
        Item(String name,String raw,JSONObject data){this.name=name;this.searchName=name.toLowerCase(Locale.ROOT);this.raw=raw;this.data=data;}
    }
    static Object field(Object o,String n)throws Exception{return o.getClass().getField(n).get(o);}
    static Object flow(Object vm,String n)throws Exception{
        Object state=field(field(vm,n),"c");return state.getClass().getMethod("getValue").invoke(state);
    }
    void servers(){
        top(0);temporary=false;
        List<Item> entries=new ArrayList<>();
        try{
            Object vm=a.getClass().getMethod("w").invoke(a);
            Object all=flow(vm,"y");
            if(all instanceof List)for(Object m:(List<?>)all){
                if(m==null||!m.getClass().getName().equals("llc.itdev.incy.domain.model.VLESSConfig"))continue;
                Item item=new Item(String.valueOf(field(m,"b")),null,null);item.model=m;entries.add(item);
            }
        }catch(Exception e){note("Список ещё не доступен. Откройте вкладку серверов в INCY и повторите.");}
        if(entries.isEmpty()){note("Добавьте сервер в INCY или откройте ссылку и подписку в соседних вкладках.");add(action("Обновить список",this::servers));}
        else list(entries);
    }
    void list(List<Item> entries){
        int count=0;for(Item it:entries)if(it.searchName.contains("серый список"))count++;
        add(text("СЕРВЕРЫ   "+entries.size()+"      СЕРЫЙ СПИСОК   "+count,12,muted));
        EditText search=edit("Поиск по названию",query,1);LinearLayout results=column();add(results);
        Change filter=s->{query=s;results.removeAllViews();ArrayList<Item> shown=new ArrayList<>();
            String term=s.toLowerCase(Locale.ROOT);
            for(Item it:entries)if(term.isEmpty()||it.searchName.contains(term))shown.add(it);
            display(results,shown,0);
        };observe(search,filter);filter.on(query);
    }
    void display(LinearLayout section,List<Item> data,int start){
        int end=Math.min(start+40,data.size());
        for(int i=start;i<end;i++){
            Item it=data.get(i);LinearLayout line=row(section);line.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(highlight),shape(panel),null));line.setPadding(dp(12),dp(9),dp(8),dp(9));
            View mark=new View(a){protected void onDraw(Canvas c){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(lime);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));for(int y:new int[]{11,22}){c.drawRoundRect(dp(10),dp(y),dp(30),dp(y+7),dp(2),dp(2),p);c.drawPoint(dp(14),dp(y+4),p);}}};mark.setBackground(shape(highlight));line.addView(mark,dp(40),dp(40));
            LinearLayout words=column();TextView name=text(it.name,15,ink);name.setTypeface(bold);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);words.addView(name);if(it.model!=null)try{String protocol=((Enum)field(it.model,Schema.FIELDS[4])).name()+" · "+String.valueOf(field(it.model,Schema.FIELDS[11])).toUpperCase(Locale.ROOT);if(!protocol.isEmpty()){TextView info=text(protocol,12,muted);info.setPadding(dp(9),0,dp(9),dp(4));words.addView(info);}}catch(Exception ignored){}cell(line,words);line.addView(text("›",24,muted));line.setOnClickListener(v->details(it,0));
        }
        if(end<data.size()){
            TextView more=action("Показать ещё",()->{section.removeViewAt(section.getChildCount()-1);display(section,data,end);});add(section,more);
        }
    }
    void snapshot(Item it)throws Exception{
        if(it.model==null||it.data!=null)return;
        Object m=it.model;JSONObject data=new JSONObject();
        for(int i=0;i<Schema.KEYS.length;i++){
            Object v=field(m,Schema.FIELDS[i]);
            if(v instanceof List)v=new JSONArray((List<?>)v);
            if(v instanceof Enum)v=((Enum<?>)v).name();
            data.put(Schema.KEYS[i],v==null?JSONObject.NULL:v);
        }
        it.data=data;
        Object full=field(m,"v0");
        if(full instanceof String && !((String)full).trim().isEmpty())it.raw=(String)full;
        else{
            it.generated=true;
            try{it.raw=(String)m.getClass().getMethod("k").invoke(m);}catch(Exception e){it.raw="";}
        }
    }
    void details(Item it,int tab){
        try{snapshot(it);}catch(Exception e){toast("Не удалось прочитать параметры");return;}
        page(it.name,()->{if(temporary)subscription();else servers();});
        tabs(new String[]{"Параметры","JSON","Источник"},new Runnable[]{()->details(it,0),()->details(it,1),()->details(it,2)},tab);
        String raw=it.raw==null?"":it.raw;
        if(tab==0){
            if(!raw.isEmpty()){
                LinearLayout r=row(body);
                add(action("Поделиться сервером",()->share(raw)));cell(r,action("Скопировать",()->copy(raw)));
                if(raw.trim().startsWith("{")||raw.toLowerCase(Locale.ROOT).startsWith("vless://"))
                    cell(r,action("Переименовать",()->{link=raw;label=it.name;editor();}));
            }
            note("Нажмите на значение для копирования.");
            EditText q=edit("Найти параметр","",1);LinearLayout fields=column();add(fields);
            ArrayList<String[]> values=new ArrayList<>();
            flatten(it.data,"",values,0);
            Change render=s->{
                fields.removeAllViews();
                String term=s.toLowerCase(Locale.ROOT);
                for(String[] pair:values){
                    String name=pair[0],value=pair[1];
                    if(!term.isEmpty()&&!(name+" "+value).toLowerCase(Locale.ROOT).contains(term))continue;
                    LinearLayout block=column();block.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(highlight),shape(panel),null));block.setPadding(dp(5),dp(2),dp(5),dp(2));
                    block.addView(text(name,12,lime));TextView txt=text(value.isEmpty()?"«»":value,14,ink);
                    txt.setTypeface(Typeface.MONOSPACE);block.addView(txt);
                    block.setOnClickListener(v->copy(value));add(fields,block);
                }
            };
            observe(q,render);render.on("");
        }else if(tab==1){
            String json;
            boolean full=raw.trim().startsWith("{");
            try{json=(full?new JSONObject(raw):it.data).toString(2);}catch(Exception e){json=raw;}
            note(full?"Импортированный JSON профиля":"JSON параметров сервера. Системные параметры запуска ядра сюда не входят.");
            String bodyText=json;add(action("Копировать JSON",()->copy(bodyText)));
            EditText find=edit("Поиск по JSON","",1);
            TextView code=text("",13,ink);code.setBackground(shape(panel));code.setPadding(dp(14),dp(14),dp(14),dp(14));code.setTypeface(Typeface.MONOSPACE);code.setTextIsSelectable(true);add(code);
            SpannableString styled=new SpannableString(bodyText);
            Matcher keys=Pattern.compile("\"[^\"\\n]*\"\\s*:").matcher(bodyText);
            int n=0;while(keys.find()&&n++<3500)styled.setSpan(new ForegroundColorSpan(lime),keys.start(),keys.end(),33);
            Change render=q->{
                SpannableString str=q.isEmpty()?styled:new SpannableString(styled);
                if(!q.isEmpty()){
                    Matcher hits=Pattern.compile(Pattern.quote(q),Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE).matcher(bodyText);
                    int k=0;while(hits.find()&&k++<2000)str.setSpan(new BackgroundColorSpan(highlight),hits.start(),hits.end(),33);
                }
                code.setText(str);
            };observe(find,render);render.on("");
        }else{
            if(it.generated)note("Ссылка восстановлена из модели INCY. Для исходной строки загрузите оригинал во вкладке «Подписка».");
            if(raw.isEmpty()){note("INCY не сохранил исходный текст для этой записи.");return;}
            add(action("Поделиться сервером",()->share(raw)));add(action("Скопировать",()->copy(raw)));TextView txt=text(raw,14,ink);txt.setTextIsSelectable(true);txt.setTypeface(Typeface.MONOSPACE);add(txt);
        }
    }
    void flatten(Object item,String path,ArrayList<String[]> out,int depth){
        if(depth<24 && item instanceof JSONObject && ((JSONObject)item).length()>0){
            JSONObject o=(JSONObject)item;Iterator<String> it=o.keys();
            while(it.hasNext()){String k=it.next();flatten(o.opt(k),path.isEmpty()?k:path+" › "+k,out,depth+1);}
        }else if(depth<24&&item instanceof JSONArray&&((JSONArray)item).length()>0){
            JSONArray arr=(JSONArray)item;
            for(int i=0;i<arr.length();i++)flatten(arr.opt(i),path+" ["+i+"]",out,depth+1);
        }else out.add(new String[]{path,String.valueOf(item)});
    }
    static String rename(String data,String title)throws Exception{
        String raw=data.trim(),name=title.trim();
        if(name.isEmpty())throw new IllegalArgumentException();
        if(raw.startsWith("{"))return new JSONObject(raw).put("remarks",name).toString(2);
        if(!raw.toLowerCase(Locale.ROOT).startsWith("vless://")||raw.contains("\n"))throw new IllegalArgumentException();
        parse(raw);
        return raw.split("#",2)[0]+"#"+Uri.encode(name);
    }
    void editor(){
        top(1);
        note("Изменения применяются к копии. Для добавления скопируйте её и нажмите «Вставить» на главной.");
        EditText e=edit("Ссылка VLESS или Xray JSON",link,6);observe(e,s->link=s);
        add(action("Вставить из буфера",()->paste(e)));
        EditText title=edit("Название локации",label,1);observe(title,s->label=s);
        add(action("Скопировать с новым названием",()->{
            try{copy(rename(link,label));}catch(Exception ex){toast("Проверьте ссылку и название");}
        }));
        add(action("Посмотреть параметры",()->{
            try{Item item=parse(link);temporary=true;details(item,0);back=this::editor;}
            catch(Exception ex){toast("Проверьте формат сервера");}
        }));
        add(action("Очистить",()->{link=label="";editor();}));
    }
    static String decode(String s){return new String(Base64.decode(s.replace('-','+').replace('_','/'),Base64.DEFAULT),StandardCharsets.UTF_8);}
    static Item parse(String raw)throws Exception{
        String data=raw.trim();
        if(data.startsWith("{")){
            JSONObject o=new JSONObject(data);
            return profile(raw,o);
        }
        Uri u=Uri.parse(data);
        if("vmess".equalsIgnoreCase(u.getScheme())&&!data.contains("@")){
            JSONObject o=new JSONObject(decode(data.substring(8).split("#",2)[0]));
            return new Item(o.optString("ps","VMess"),raw,o);
        }
        if(u.getScheme()==null||u.getEncodedAuthority()==null)throw new IllegalArgumentException();
        String host=u.getHost();
        int port;
        // Older Android Uri implementations split the port at the first IPv6 colon.
        if(u.getEncodedAuthority().contains("[")){
            java.net.URI endpoint=new java.net.URI(u.getScheme()+"://"+u.getEncodedAuthority());
            host=endpoint.getHost();port=endpoint.getPort();
        }else port=u.getPort();
        if(host==null||host.isEmpty())throw new IllegalArgumentException();
        if("vless".equalsIgnoreCase(u.getScheme())&&(port<1||port>65535||u.getUserInfo()==null||u.getUserInfo().isEmpty()))throw new IllegalArgumentException();
        JSONObject meta=new JSONObject().put("Протокол",u.getScheme()).put("Адрес",host).put("Порт",port).put("UUID / пароль",u.getUserInfo());
        JSONObject args=new JSONObject();
        String query=u.getEncodedQuery();
        if(query!=null)for(String pair:query.split("&")){
            String[] kv=pair.split("=",2);args.accumulate(Uri.decode(kv[0]),kv.length<2?"":Uri.decode(kv[1]));
        }
        meta.put("Параметры",args);
        return new Item(u.getFragment()==null?host:u.getFragment(),raw,meta);
    }
    private static Item profile(String raw,JSONObject o){
        if(!o.has("outbounds")&&!o.has("protocol"))throw new IllegalArgumentException();
        return new Item(o.optString("remarks",o.optString("tag","Профиль Xray")),raw,o);
    }
    static List<Item> split(String data)throws Exception{
        String s=data.trim();
        if(s.isEmpty()||s.startsWith("<"))throw new IllegalArgumentException();
        if(!s.startsWith("[")&&!s.startsWith("{")&&!s.contains("://"))s=decode(s).trim();
        ArrayList<Item> list=new ArrayList<>();
        if(s.startsWith("[")){
            JSONArray parsed=new JSONArray(s);
            boolean quoted=false,escaped=false;int depth=0,start=0;
            for(int i=0;i<s.length();i++){
                char ch=s.charAt(i);
                if(escaped){escaped=false;continue;}
                if(quoted && ch=='\\'){escaped=true;continue;}
                if(ch=='"')quoted=!quoted;
                if(!quoted && ch=='{' && depth++==0)start=i;
                if(!quoted && ch=='}' && --depth==0)
                    list.add(profile(s.substring(start,i+1),parsed.getJSONObject(list.size())));
            }
            if(parsed.length()!=list.size())throw new IllegalArgumentException();
        }else if(s.startsWith("{"))list.add(parse(s));
        else for(String line:s.split("\\r?\\n"))if(line.contains("://")){try{list.add(parse(line));}catch(Exception ignored){}}
        if(list.isEmpty())throw new IllegalArgumentException();
        return list;
    }
    String fetch(String url,boolean incy,boolean hwid)throws Exception{
        URL target=new URL(url);
        SharedPreferences prefs=a.getSharedPreferences("local-editor",0);
        String seed=hwid?prefs.getString("seed",null):null;
        if(hwid&&seed==null){seed=UUID.randomUUID().toString();prefs.edit().putString("seed",seed).apply();}
        for(int i=0;i<6;i++){
            if(!"https".equals(target.getProtocol())||target.getUserInfo()!=null)throw new IOException();
            if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
            HttpURLConnection c=(HttpURLConnection)target.openConnection();
            try{
                synchronized(this){
                    if(Thread.currentThread()!=preview||Thread.currentThread().isInterrupted())throw new InterruptedIOException();
                    connection=c;
                }
                c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(18000);c.setUseCaches(false);
                c.setRequestProperty("User-Agent",incy?"INCY/4.0.9/android":"LocalVless/1.2 Android");
                c.setRequestProperty("Accept",incy?"*/*":"text/plain, */*;q=0.5");
                c.setRequestProperty("x-device-os","Android");
                c.setRequestProperty("x-ver-os",Build.VERSION.RELEASE);
                c.setRequestProperty("x-device-model",Build.MODEL);
                if(incy){
                    c.setRequestProperty("x-client","INCY");c.setRequestProperty("x-app-version","4.0.9");
                    c.setRequestProperty("x-device-locale",Locale.getDefault().toLanguageTag());
                    c.setRequestProperty("Accept-Language",Locale.getDefault().toLanguageTag());
                }
                if(hwid){
                    String id=UUID.nameUUIDFromBytes((seed+"/"+target.getAuthority()).getBytes(StandardCharsets.UTF_8)).toString();
                    c.setRequestProperty("x-hwid",id);if(incy)c.setRequestProperty("X-Device-ID",id);
                }
                int status=c.getResponseCode();
                if(status==301||status==302||status==303||status==307||status==308){
                    URL next=new URL(target,c.getHeaderField("Location"));
                    if(!target.getAuthority().equalsIgnoreCase(next.getAuthority()))throw new IOException();
                    target=next;continue;
                }
                if(status!=200)throw new IOException("HTTP "+status);
                if(c.getContentLengthLong()>4194304)throw new IOException("limit");
                ByteArrayOutputStream b=new ByteArrayOutputStream();
                try(InputStream in=c.getInputStream()){
                    byte[] chunk=new byte[8192];int count;
                    while((count=in.read(chunk))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();if(b.size()+count>4194304)throw new IOException("limit");b.write(chunk,0,count);}
                }
                return b.toString("UTF-8");
            }finally{
                synchronized(this){if(connection==c)connection=null;}
                c.disconnect();
            }
        }
        throw new IOException();
    }
    void subscription(){
        top(2);temporary=true;
        EditText e=edit("HTTPS, список, Base64 или JSON",source,4);observe(e,s->{stopPreview();source=s;});
        LinearLayout row=row(body);cell(row,action("Вставить",()->paste(e)));
        cell(row,action("Очистить",()->{source=query="";loaded.clear();subscription();}));
        SharedPreferences prefs=a.getSharedPreferences("local-editor",0);
        for(String key:new String[]{"incy","hwid"}){
            CheckBox box=new CheckBox(a);box.setTextColor(ink);box.setButtonTintList(android.content.res.ColorStateList.valueOf(lime));
            box.setText(key.equals("incy")?"Формат INCY":"Отправлять HWID провайдеру");
            box.setChecked(prefs.getBoolean(key,false));
            box.setOnCheckedChangeListener((w,on)->prefs.edit().putBoolean(key,on).apply());add(box);
        }
        LinearLayout screen=body;
        TextView go=action("Загрузить конфигурации",()->{
            String input=source.trim();boolean c=prefs.getBoolean("incy",false),h=prefs.getBoolean("hwid",false);
            if(input.isEmpty()){toast("Введите ссылку или список");return;}
            if(preview!=null)return;
            toast("Чтение…");
            preview=new Thread(()->{
                Thread task=Thread.currentThread();
                try{
                    List<Item> result=split(input.startsWith("https://")?fetch(input,c,h):input);
                    a.runOnUiThread(()->{
                        if(task!=preview)return;
                        preview=null;
                        if(screen==body&&source.trim().equals(input)){loaded=result;query="";subscription();}
                    });
                }catch(Exception err){
                    String message=err.getMessage();
                    String safe="limit".equals(message)?"Подписка больше 4 МБ":message!=null&&message.matches("HTTP [0-9]{3}")?message:"Проверьте ссылку, подключение и формат подписки";
                    a.runOnUiThread(()->{if(task==preview){preview=null;if(screen==body)toast(safe);}});
                }
            },"ServerPreview");
            preview.start();
        });add(go);
        if(!loaded.isEmpty())list(loaded);
        else note("Просмотр без добавления в INCY. Для копирования и переименования выберите локацию.");
    }
}
