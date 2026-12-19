package cn.garage.jishou;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.*;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;
import org.json.*;

final class SheetImport extends DefaultHandler {
 static final String[] HEAD={"编号","车牌","类型","物品","库位","保险公司","金额（元）","复勘","去向","登记数量","余量","备注","历史记录"};
 final JSONArray next=new JSONArray();
 final Set<String> ids=new HashSet<>();
 final List<String> strings=new ArrayList<>();
 final StringBuilder buf=new StringBuilder(),sample=new StringBuilder();
 String[] row; String type,problem="";
 int added,duplicates,bad,line,col;
 boolean header,modern,shared,collect,cell;
 boolean ready(){return added>0&&bad==0&&problem.isEmpty();}
 String preview(){return "新编号 "+added+" 笔 · 重复跳过 "+duplicates+" 笔 · 异常 "+bad+" 笔\n"+sample+"\n"+(ready()?"确认后仅追加，不覆盖已有账目或照片。\n雪地胎合并后："+(Stock.totals(next)[4]==0?"未盘点":Stock.totals(next)[3]+" 套"):"未写入。"+problem);}
 static SheetImport read(InputStream in,JSONArray current)throws Exception{
  SheetImport s=new SheetImport();
  for(int i=0;i<current.length();i++){JSONObject r=current.getJSONObject(i);s.ids.add(r.getString("ref"));s.next.put(r);}
  byte[] data=null,dict=null;int budget=24000000,entries=0;
  try(ZipInputStream z=new ZipInputStream(in)){
   for(ZipEntry e;(e=z.getNextEntry())!=null;){if(++entries>256)throw new IOException();
    String name=e.getName();boolean sheet=name.equals("xl/worksheets/sheet1.xml"),ss=name.equals("xl/sharedStrings.xml");
    ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[16384];int n;
    while((n=z.read(b))!=-1){if((budget-=n)<0)throw new IOException();if(sheet||ss)out.write(b,0,n);}
    if(sheet)data=out.toByteArray();if(ss)dict=out.toByteArray();
   }
  }
  if(data==null)throw new IOException();if(dict!=null)s.parse(dict,true);s.parse(data,false);
  if(!s.header)throw new IOException();
  if(s.bad>0)s.problem="请修正表格后整批重试。";
  else try{Stock.check(s.next);}catch(IllegalArgumentException e){s.problem=e.getMessage();}
  return s;
 }
 void parse(byte[] data,boolean shared)throws Exception{
  this.shared=shared;String xml=new String(data,"UTF-8");
  if(xml.indexOf('\0')>=0||xml.contains("<!DOCTYPE")||xml.contains("<!ENTITY"))throw new IOException();
  SAXParserFactory f=SAXParserFactory.newInstance();f.setNamespaceAware(true);
  f.newSAXParser().parse(new InputSource(new StringReader(xml)),this);
 }
 public InputSource resolveEntity(String p,String s)throws SAXException{throw new SAXException();}
 public void startElement(String ns,String name,String q,Attributes a)throws SAXException{
  if(name.equals("f"))throw new SAXException();
  if(shared){if(name.equals("si"))buf.setLength(0);if(name.equals("t"))collect=true;return;}
  if(name.equals("row")){if(++line>50000)throw new SAXException();row=new String[16];Arrays.fill(row,"");col=0;}
  if(name.equals("c")){cell=true;buf.setLength(0);type=a.getValue("t");String pos=a.getValue("r");if(pos!=null){if(!pos.matches("[A-Z]{1,3}[0-9]+"))throw new SAXException();col=pos.charAt(1)>='A'?16:pos.charAt(0)-'A';}}
  if(cell&&(name.equals("t")||name.equals("v")))collect=true;
 }
 public void characters(char[] c,int start,int len)throws SAXException{if(collect){if(buf.length()+len>32767)throw new SAXException();buf.append(c,start,len);}}
 public void endElement(String ns,String name,String q)throws SAXException{
  if(name.equals("t")||name.equals("v"))collect=false;
  if(shared){if(name.equals("si")){if(strings.size()>150000)throw new SAXException();strings.add(buf.toString());}return;}
  if(name.equals("c")){cell=false;String v=buf.toString();if(col<row.length)row[col]="s".equals(type)?strings.get(Integer.parseInt(v)):v;col++;}
  if(!name.equals("row"))return;
  if(!header){if(Arrays.equals(Arrays.copyOf(row,13),HEAD)){header=true;modern=row[13].equals("变更记录");}return;}
  boolean blank=true;for(String v:row)if(!v.isEmpty())blank=false;if(blank)return;
  try{accept();}catch(Exception ex){bad++;if(bad<=3)sample.append("第 ").append(line).append(" 行：请核对编号、日期、复勘和数量\n");}
 }
 void accept()throws Exception{
  String id=row[0],log=modern?row[12]:row[12].replaceAll("；(?=[0-9]{4}-[0-9]{2}-[0-9]{2}  )","\n");
  int k=Arrays.asList(Stock.types).indexOf(row[2]);
  if(k<0||!id.matches((k==0?"P":"T")+"[A-F0-9]{12}"))throw new IOException();
  if(ids.contains(id)){duplicates++;return;}
  if(row[1].trim().isEmpty()||row[3].trim().isEmpty()||!row[9].matches("[0-9]{1,5}")||!row[10].matches("[0-9]{1,5}"))throw new IOException();
  int n=Integer.parseInt(row[9]),left=Integer.parseInt(row[10]);
  for(String event:log.split("\n"))if(LocalDate.parse(event.substring(0,10)).isAfter(LocalDate.now()))throw new IOException();
  if(k==0){if(row[5].isEmpty()||!Arrays.asList("无需复勘","复勘完成","待复勘","待确认门槛","待核金额").contains(row[7]))throw new IOException();
   String auto=Rules.review(row[5],row[6]);if(left>0&&Rules.locked(auto)&&row[7].equals("无需复勘"))row[7]=auto;
  }
  JSONObject r=new JSONObject().put("kind",k).put("qty",n).put("left",left).put("log",log).put("audit",modern?row[13]:"");
  String[] keys={"ref","plate","","item","pos","co","money","review","route","","","note"};
  for(int i=0;i<keys.length;i++)if(!keys[i].isEmpty())r.put(keys[i],row[i]);
  if(left>n||k>=2&&left!=0||k==0&&n!=1||k!=3&&n==0)throw new IOException();
  ids.add(id);next.put(r);if(++added<=4)sample.append(row[1]).append(" · ").append(row[2]).append(" ").append(n).append("\n");
 }
}
