package local;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.security.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.*;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlinx.coroutines.flow.StateFlow;
import static java.nio.charset.StandardCharsets.UTF_8;
import com.google.zxing.*;
import com.google.zxing.qrcode.QRCodeWriter;
public class Extra {
 static volatile StateFlow<?> servers;
 public static void vm(Object obj){try{servers=(StateFlow<?>)obj.getClass().getMethod("h").invoke(obj);}catch(Exception ex){throw new IllegalStateException(ex);}}
 static final String[][] palettes={"ff626b ff9370 180e12 2b171d 381e25 49222b fff5f3 e5bcc1 c59198 60333c 3c2229 dfabb2".split(" "),"ff91c8 dca1ff 1b111e 301c32 40243d 512b48 fff5fb e9c6df c7a0bd 643854 42283f e2b5d2".split(" ")};
 public static int index(int i){return i>=4?2:i;}
 public static String label(String s,Object o){return switch(((Enum<?>)o).name()){case "RUBY"->"Рубин";case "SAKURA"->"Сакура";default->s;};}
 public static long color(long c,Object o,int i){int t=((Enum<?>)o).ordinal()-4;return t<0?c:(0xff000000L|Long.parseLong(palettes[t][i],16))<<32;}
 public static Function0<Unit> action(Object p){return ()->{SwingUtilities.invokeLater(()->new Extra(p).unlock());return Unit.INSTANCE;};}
 static long until;static int failures;
 final Color bg,card,fg,accent;
 JDialog win=new JDialog(KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow(),"Серверы VLESS",Dialog.ModalityType.APPLICATION_MODAL);
 static Color tone(Object p,String k,int fallback){try{return new Color((int)((long)p.getClass().getMethod(k).invoke(p)>>>32));}catch(Exception ex){return new Color(fallback);}}
 Extra(Object p){bg=tone(p,"c",0x13161a);card=tone(p,"d",0x24262b);fg=tone(p,"g",0xffffff);accent=tone(p,"a",0x89c7ff);win.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);}
 static boolean valid(char[] pin){try{return MessageDigest.isEqual(MessageDigest.getInstance("SHA-256").digest(new String(pin).getBytes(UTF_8)),HexFormat.of().parseHex("@WIN_HASH@"));}catch(Exception e){return false;}finally{Arrays.fill(pin,'\0');}}
 void unlock(){
 var pass=new JPasswordField(18);pass.setHorizontalAlignment(JTextField.CENTER);pass.setEchoChar('●');var hint=new JLabel("Введите PIN для просмотра серверов");
 Runnable enter=()->{if(System.nanoTime()<until){hint.setText("Повторите через 30 секунд");return;}boolean ok=valid(pass.getPassword());pass.setText("");if(ok){failures=0;showPanel();}else{hint.setText("Неверный PIN");if(++failures>=5){until=System.nanoTime()+30000000000L;failures=0;}}};
 pass.addActionListener(e->enter.run());var root=box(box(heading("Серверы VLESS"),hint,null),pass,row(button("Отмена",win::dispose),button("Войти",enter)));win.setContentPane(root);style(root);win.pack();win.setSize(Math.max(378,win.getWidth()),win.getHeight()+12);win.setLocationRelativeTo(win.getOwner());win.setVisible(true);}
 JPanel box(Component n,Component c,Component s){var b=new JPanel(new BorderLayout(8,10));b.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));if(n!=null)b.add(n,"North");if(c!=null)b.add(c);if(s!=null)b.add(s,"South");return b;}
 JPanel row(Component... cs){var r=new JPanel(new FlowLayout(FlowLayout.LEFT,7,3));for(var c:cs)r.add(c);return r;}
 JButton button(String name,Runnable r){var b=new JButton(name){protected void paintComponent(Graphics g){paintRound(g,getWidth(),getHeight(),mix(accent,bg,getModel().isPressed()?54:getModel().isRollover()?36:18));super.paintComponent(g);}};b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.addActionListener(e->{try{r.run();}catch(Exception ex){msg("Не удалось выполнить действие");}});return b;}
 void msg(String s){JOptionPane.showMessageDialog(win,s,"Серверы VLESS",1);}

 Color mix(Color x,Color y,int p){return new Color((x.getRed()*p+y.getRed()*(100-p))/100,(x.getGreen()*p+y.getGreen()*(100-p))/100,(x.getBlue()*p+y.getBlue()*(100-p))/100);}
 JLabel heading(String title){var t=new JLabel(title);t.setName("heading");return t;}
 void paintRound(Graphics graphics,int w,int h,Color fill){
  Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setColor(fill);g.fillRoundRect(0,0,w,h,18,18);g.setColor(mix(fg,fill,13));g.drawRoundRect(0,0,w-1,h-1,18,18);g.dispose();
 }
 void style(Component c){
  boolean title="heading".equals(c.getName());
  c.setFont(new Font("Segoe UI",title||c instanceof JButton?Font.BOLD:Font.PLAIN,title?20:c instanceof JPasswordField?22:14));
  c.setForeground(c instanceof JButton?accent:c instanceof JLabel&&!title?mix(fg,bg,72):fg);
  c.setBackground(c instanceof JPanel||c instanceof JCheckBox?bg:card);
  if(c instanceof JButton b){b.setContentAreaFilled(false);b.setOpaque(false);b.setBorder(BorderFactory.createEmptyBorder(9,14,9,14));}
  if(c instanceof JTextComponent t){
   t.setCaretColor(fg);t.setSelectionColor(accent);t.setSelectedTextColor(bg);
   t.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(mix(fg,card,12)),BorderFactory.createEmptyBorder(10,12,10,12)));
  }
  if(c instanceof JScrollPane p)p.setBorder(BorderFactory.createLineBorder(mix(fg,card,12)));
  if(c instanceof JSplitPane p){p.setBorder(null);p.setDividerSize(2);}
  if(c instanceof Container ct)for(Component sub:ct.getComponents())style(sub);
 }
 void share(){
  var e=list.getSelectedValue();if(e==null)return;
  String value=tabs.getSelectedIndex()==1?json.getText():e.raw;
  if(value.isBlank()){msg("У сервера нет ссылки. Выберите JSON.");return;}
  Object[] actions={"Копировать","QR-код","Отмена"};
  int choice=JOptionPane.showOptionDialog(win,"Передать данные доступа к серверу «"+e.name+"»?","Поделиться сервером",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,actions,actions[2]);
  if(choice==0)copy(value);else if(choice==1)code();
 }
 void finishStyle(){
  table.setRowHeight(36);table.setGridColor(mix(fg,card,10));table.setShowVerticalLines(false);
  table.setSelectionBackground(mix(accent,card,25));table.setSelectionForeground(fg);
  table.getTableHeader().setDefaultRenderer((t,v,sel,focus,r,col)->{
   JLabel l=new JLabel("   "+v);l.setOpaque(true);l.setBackground(mix(fg,card,6));l.setForeground(accent);l.setPreferredSize(new java.awt.Dimension(120,36));return l;});
  list.setFixedCellHeight(50);list.setBackground(bg);
  list.setCellRenderer((l,e,i,sel,focus)->{
   JLabel t=new JLabel(){protected void paintComponent(Graphics g){paintRound(g,getWidth(),getHeight()-3,sel?mix(accent,card,20):card);super.paintComponent(g);}};
   t.putClientProperty("html.disable",true);t.setText((sel?"●   ":"○   ")+e.name);t.setFont(new Font("Segoe UI",sel?1:0,14));t.setForeground(sel?accent:fg);t.setBorder(BorderFactory.createEmptyBorder(0,14,3,8));return t;
  });
  tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI(){
   protected void installDefaults(){super.installDefaults();tabInsets=new Insets(9,18,9,18);contentBorderInsets=new Insets(6,0,0,0);}
   protected void paintTabBackground(Graphics g,int pos,int idx,int x,int y,int w,int h,boolean sel){
    Graphics sub=g.create(x,y,w,h);paintRound(sub,w-3,h,sel?mix(accent,bg,22):card);sub.dispose();}
   protected void paintTabBorder(Graphics g,int p,int i,int x,int y,int w,int h,boolean s){}
   protected void paintContentBorder(Graphics g,int pos,int idx){}
   protected void paintFocusIndicator(Graphics g,int a,Rectangle[] b,int c,Rectangle d,Rectangle e,boolean f){}
  });
  tabs.setBackground(bg);json.setFont(new Font("Consolas",0,14));src.setFont(json.getFont());
  win.getRootPane().registerKeyboardAction(e->win.dispose(),KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),JComponent.WHEN_IN_FOCUSED_WINDOW);
 }
 static void copy(String s){if(!s.isBlank())Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(s),null);}
 record Entry(String name,JSONObject data,String raw,boolean original,String searchName,String searchAddress){
  Entry(String name,JSONObject data,String raw,boolean original){
   this(name,data,raw,original,name.toLowerCase(Locale.ROOT),data.optString("address").toLowerCase(Locale.ROOT));
  }
  public String toString(){return name;}
 }
 static String enc(String s){return URLEncoder.encode(s,UTF_8).replace("+","%20");}
 static String link(JSONObject o){
 String proto=o.optString("proxyProtocol").toLowerCase(Locale.ROOT);
 if(!Set.of("vless","trojan","hysteria2").contains(proto))return "";
 String host=o.optString("address");if(host.contains(":")&&!host.startsWith("["))host="["+host+"]";
 var q=new StringJoiner("&");for(String pair:"network:type encryption flow security sni fingerprint:fp publicKey:pbk shortId:sid spiderX:spx path host serviceName authority alpn headerType xhttpMode:mode xhttpExtra:extra xhttpSessionIDTable:sit xhttpSessionIDLength:sil kcpSeed:seed kcpMtu:mtu kcpTti:tti quicSecurity quicKey:key finalmask:fm pinnedPeerCertSha256:pcs verifyPeerCertByName:vcn echConfigList:ech mldsa65Verify:pqv hy2Obfs:obfs hy2ObfsPassword:obfs-password".split(" ")){
 var kv=pair.split(":");Object val=o.opt(kv[0]);String s=val instanceof JSONArray ar?ar.join(",").replace("\"",""):o.optString(kv[0],"");if(!s.isBlank())q.add(kv[kv.length-1]+"="+enc(s));}
 if(o.optBoolean("allowInsecure"))q.add("allowInsecure=1");
 return proto+"://"+enc(o.optString(proto.equals("vless")?"uuid":"password"))+"@"+host+":"+o.optInt("port")+"?"+q+"#"+enc(o.optString("name"));}
 private static final Pattern JSON_KEYS=Pattern.compile("\"(?:\\\\.|[^\"\\\\])*+\"(?=\\s*:)|\\b(?:true|false|null)\\b");
 private static final ClassValue<Field[]> MODEL_FIELDS=new ClassValue<>(){
  protected Field[] computeValue(Class<?> type){
   return Arrays.stream(type.getDeclaredFields()).filter(f->!Modifier.isStatic(f.getModifiers()))
     .peek(f->f.setAccessible(true)).toArray(Field[]::new);
  }
 };
 static Entry model(Object v,String raw)throws Exception{
 JSONObject o=new JSONObject();for(Field field:MODEL_FIELDS.get(v.getClass())){Object x=field.get(v);o.put(field.getName(),x==null?JSONObject.NULL:x instanceof Enum<?> a?a.name():JSONObject.wrap(x));}
 String json=o.optString("fullConfigJson","");if(raw==null&&!json.isBlank())raw=json;
 return new Entry(o.optString("name"),o,raw==null?link(o):raw,raw!=null);}
 static List<Entry> parse(String txt)throws Exception{
 var entries=new ArrayList<Entry>();String s=txt.strip();
 if(!s.contains("://")&&!s.startsWith("{")&&!s.startsWith("["))s=new String(Base64.getDecoder().decode(s.replaceAll("\\s","").replace('-','+').replace('_','/')),UTF_8).strip();
 if(s.startsWith("{")||s.startsWith("[")){var ar=s.startsWith("[")?new JSONArray(s):new JSONArray().put(new JSONObject(s));for(Object val:ar)if(val instanceof JSONObject o)entries.add(new Entry(o.optString("remarks","Xray "+(entries.size()+1)),o,s.startsWith("[")?o.toString():s,true));}
 else{var parser=new llc.itdev.incy.data.b.b();for(String line:s.split("\\R")){if(line.isBlank())continue;try{Object v=parser.a(line.strip(),null);if(v!=null){Entry e=model(v,line);entries.add(e);try{var u=URI.create(line.strip());if(u.getRawQuery()!=null){var params=new JSONObject();for(String p:u.getRawQuery().split("&")){String[] a=p.split("=",2);params.accumulate(a[0],a.length==1?"":URLDecoder.decode(a[1],UTF_8));}e.data.put("query",params);}}catch(Exception ignored){}continue;}}catch(Exception ignored){}
 if(line.contains("://")){var o=new JSONObject().put("source",line);URI u;try{u=URI.create(line);if(u.getRawQuery()!=null)for(String kv:u.getRawQuery().split("&")){var parts=kv.split("=",2);o.accumulate(parts[0],parts.length>1?URLDecoder.decode(parts[1],UTF_8):"");}entries.add(new Entry(u.getFragment()==null?u.getScheme():u.getFragment(),o,line,true));}catch(Exception ignored){entries.add(new Entry("Источник",o,line,true));}}}}
 if(entries.isEmpty())throw new IOException();return entries;}
 final DefaultListModel<Entry> items=new DefaultListModel<>();final JList<Entry> list=new JList<>(items);
 final JTextField search=new JTextField(),find=new JTextField(17);final JCheckBox gray=new JCheckBox("Серый список");final JLabel count=new JLabel(),origin=new JLabel();
 final JTextPane json=new JTextPane();final JTextArea src=new JTextArea();final JTabbedPane tabs=new JTabbedPane();
 final javax.swing.table.DefaultTableModel rows=new javax.swing.table.DefaultTableModel(new String[]{"Параметр","Значение"},0){public boolean isCellEditable(int r,int c){return false;}};
 final JTable table=new JTable(rows);
 List<Entry> all=new ArrayList<>();
 private abstract static class Preview extends SwingWorker<List<Entry>,Void>{
  volatile HttpsURLConnection connection;
  void stop(){
   cancel(true);
   var c=connection;
   if(c!=null)Thread.startVirtualThread(c::disconnect);
  }
 }
 private Preview request;
 private void cancelPreview(){
  if(request!=null){var pending=request;request=null;pending.stop();}
 }
 void local(){cancelPreview();all=new ArrayList<>();if(servers!=null)for(Object v:(List<?>)servers.getValue())try{all.add(model(v,null));}catch(Exception ignored){}all.sort(Comparator.comparing(Entry::name,String.CASE_INSENSITIVE_ORDER));filter();if(servers==null)msg("Список ещё не загружен. Откройте раздел «Серверы» в INCY.");}
 void filter(){
  String term=search.getText().toLowerCase(Locale.ROOT);
  var visible=new ArrayList<Entry>();
  Entry selected=list.getSelectedValue();int keep=0,gr=0;
  for(Entry e:all){
   boolean g=e.searchName.contains("серый список");if(g)gr++;
   if((!gray.isSelected()||g)&&(e.searchName.contains(term)||e.searchAddress.contains(term))){
    if(e==selected)keep=visible.size();
    visible.add(e);
   }
  }
 list.setValueIsAdjusting(true);
 try{items.clear();items.addAll(visible);if(!items.isEmpty())list.setSelectedIndex(keep);}
 finally{list.setValueIsAdjusting(false);}

 count.setText("Показано "+items.size()+" из "+all.size()+"    ·    Серый список "+gr);if(items.isEmpty())render();}
 void flatten(Object o,String k){if(o instanceof JSONObject j&&!j.isEmpty()){for(String a:new TreeSet<>(j.keySet()))flatten(j.get(a),k.isEmpty()?a:k+"."+a);}else if(o instanceof JSONArray a&&!a.isEmpty()){for(int i=0;i<a.length();i++)flatten(a.get(i),k+"["+i+"]");}else rows.addRow(new Object[]{k,String.valueOf(o)});}
 private Entry rendered;
 void render(){Entry e=list.getSelectedValue();if(e==rendered)return;rendered=e;
 rows.setRowCount(0);src.setText("");json.setText("");origin.setText("");if(e==null)return;
 flatten(e.data,"");src.setText(e.raw);src.setCaretPosition(0);origin.setText(e.original?"Сохранённый фрагмент":"Восстановленная ссылка · возможны отличия");if(e.raw.isBlank())origin.setText("Исходник не сохранён. Доступен JSON модели.");
 String s=e.data.toString(2);boolean full=false;try{if(e.raw.stripLeading().startsWith("{")){s=new JSONObject(e.raw).toString(2);full=true;}}catch(Exception ignored){}
 tabs.setTitleAt(1,full?"JSON · профиль":"JSON · модель");json.setText(s);json.setCaretPosition(0);
 var attr=new SimpleAttributeSet();StyleConstants.setForeground(attr,accent);Matcher m=JSON_KEYS.matcher(s);while(m.find())json.getStyledDocument().setCharacterAttributes(m.start(),m.end()-m.start(),attr,true);}
 void next(){String q=find.getText().toLowerCase(Locale.ROOT);if(q.isEmpty())return;
 if(tabs.getSelectedIndex()==0){int n=table.getRowCount(),start=table.getSelectedRow();for(int i=1;i<=n;i++){int r=(start+i)%n;if((table.getValueAt(r,0)+" "+table.getValueAt(r,1)).toLowerCase(Locale.ROOT).contains(q)){table.setRowSelectionInterval(r,r);table.scrollRectToVisible(table.getCellRect(r,0,true));return;}}}
 else{JTextComponent t=tabs.getSelectedIndex()==1?json:src;String s=t.getText().toLowerCase(Locale.ROOT);int i=s.indexOf(q,t.getSelectionEnd());if(i<0)i=s.indexOf(q);if(i>=0){t.requestFocusInWindow();t.select(i,i+q.length());return;}}msg("Ничего не найдено");}
 void copyCurrent(){if(tabs.getSelectedIndex()==0){int r=table.getSelectedRow();if(r>=0)copy(""+table.getValueAt(r,1));else msg("Выберите параметр");}else copy(tabs.getSelectedIndex()==1?json.getText():src.getText());}
 static String rename(String s,String name){if(s.stripLeading().startsWith("{"))return new JSONObject(s).put("remarks",name).toString(2);if(!s.matches("(?i)^(vless|trojan|hysteria2|hy2|ss)://.*"))throw new IllegalArgumentException();return s.split("#",2)[0]+"#"+enc(name);}
 void edit(){Entry e=list.getSelectedValue();if(e==null)return;String n=JOptionPane.showInputDialog(win,"Новое имя для копии",e.name);if(n==null||n.isBlank())return;try{copy(rename(e.raw,n));msg("Копия в буфере обмена. Добавьте её через «Вставить» в INCY.");}catch(Exception ex){msg("Для этого формата переименование недоступно");}}
 static BufferedImage qr(String s)throws Exception{var bits=new QRCodeWriter().encode(s,BarcodeFormat.QR_CODE,420,420,Map.of(EncodeHintType.CHARACTER_SET,"UTF-8"));var im=new BufferedImage(420,420,BufferedImage.TYPE_INT_RGB);for(int y=0;y<420;y++)for(int x=0;x<420;x++)im.setRGB(x,y,bits.get(x,y)?0:0xffffff);return im;}
 void code(){try{String s=tabs.getSelectedIndex()==1?json.getText():src.getText();if(!s.isBlank())JOptionPane.showMessageDialog(win,new ImageIcon(qr(s)),"QR · содержит данные доступа",JOptionPane.PLAIN_MESSAGE);}catch(Exception ex){msg("Слишком много данных для QR. Скопируйте текст.");}}
 void preview(){
 if(request!=null)return;
 var a=new JTextArea(7,46);a.setLineWrap(true);var id=new JCheckBox("Отправить отдельный HWID предпросмотра");var ua=new JCheckBox("User-Agent INCY/3.9.13/windows",true);
 if(JOptionPane.showConfirmDialog(win,new Object[]{"HTTPS, ссылки, Base64 или JSON",new JScrollPane(a),ua,id},"Предпросмотр без сохранения",2)!=0)return;
 String input=a.getText().strip();boolean send=id.isSelected(),agent=ua.isSelected();count.setText("Загрузка…");
 request=new Preview(){protected List<Entry> doInBackground()throws Exception{
 if(!input.startsWith("https://")||input.contains("\n"))return parse(input);
 HttpsURLConnection c=(HttpsURLConnection)URI.create(input).toURL().openConnection();c.setUseCaches(false);c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(12000);
 if(agent)c.setRequestProperty("User-Agent","INCY/3.9.13/windows");
 if(send){var prefs=java.util.prefs.Preferences.userNodeForPackage(Extra.class).node("IncyPreview");String hw=prefs.get("id",null);if(hw==null){hw=UUID.randomUUID().toString();prefs.put("id",hw);}c.setRequestProperty("x-hwid",hw);c.setRequestProperty("x-device-os","Windows");c.setRequestProperty("x-ver-os",System.getProperty("os.version"));c.setRequestProperty("x-device-model",System.getProperty("os.arch"));}
 connection=c;
 try{
  if(isCancelled()||c.getResponseCode()!=200||c.getContentLengthLong()>4194304)throw new IOException();
  try(var in=c.getInputStream()){
   byte[] b=in.readNBytes(4194305);
   if(isCancelled()||b.length>4194304)throw new IOException();
   return parse(new String(b,UTF_8));
  }
 }finally{connection=null;c.disconnect();}}
 protected void done(){
  if(request!=this)return;
  request=null;
  if(isCancelled()||!win.isDisplayable())return;
  try{all=get();gray.setSelected(false);if(search.getText().isEmpty())filter();else search.setText("");}catch(Exception ex){filter();msg("Не удалось загрузить или разобрать подписку");}}};
 request.execute();}
 void showPanel(){
 win.addWindowListener(new WindowAdapter(){public void windowClosed(WindowEvent e){
  cancelPreview();all=List.of();rendered=null;items.clear();rows.setRowCount(0);src.setText("");json.setText("");
 }});
 list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);list.setFixedCellWidth(226);
 list.addListSelectionListener(e->{if(!e.getValueIsAdjusting())render();});
 gray.addActionListener(e->filter());search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});
 table.setAutoCreateRowSorter(true);table.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2)copyCurrent();}});
 src.setLineWrap(true);src.setEditable(false);json.setEditable(false);json.setFont(new Font("Consolas",0,14));tabs.addTab("Параметры",new JScrollPane(table));tabs.addTab("JSON",new JScrollPane(json));tabs.addTab("Источник",box(origin,new JScrollPane(src),null));
 find.addActionListener(e->next());var left=box(box(new JLabel("Поиск по имени или адресу"),search,gray),new JScrollPane(list),null);
 var right=box(row(find,button("Найти далее",this::next)),tabs,row(button("Копировать",this::copyCurrent),button("Поделиться",this::share),button("Переименовать копию",this::edit)));
 var main=new JSplitPane(1,left,right);main.setDividerLocation(296);var root=box(row(heading("Серверы VLESS"),button("Мои серверы",this::local),button("Подписка / ссылка",this::preview),count),main,new JLabel("Данные доступа видны на экране. Двойной щелчок копирует значение параметра."));
 win.setContentPane(root);style(root);finishStyle();win.setSize(1020,680);win.setLocationRelativeTo(win.getOwner());win.validate();local();}
}
