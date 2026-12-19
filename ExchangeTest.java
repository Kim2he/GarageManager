package cn.garage.jishou;
import org.json.*;import java.io.*;import java.util.*;
class ExchangeTest {
 static SheetImport test(JSONArray rows,JSONArray cur)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();Report.export(b,rows,"2025-01");return SheetImport.read(new ByteArrayInputStream(b.toByteArray()),cur);}
 public static void main(String[] args)throws Exception{
 JSONArray a=new JSONArray();for(int i=0;i<6;i++)a.put(Stock.snow(i,"吉A1",new int[]{1,6,4,10,1,2}[i],"张","2025-01-02","甲&乙").put("ref",String.format("%s%012X",i==0?"P":"T",i)));
 JSONObject part=a.getJSONObject(0).put("co","平安").put("money","12000").put("review","待复勘").put("left",1).put("log","2025-01-01  入库  甲\n2025-01-03  待复勘").put("audit","改库位").put("photos",new JSONArray());
 part.put("log",Stock.change(part.getString("log"),"2025-01-02","乙"));assert part.getString("log").endsWith("乙\n2025-01-03  待复勘");a.getJSONObject(1).put("left",6);
 SheetImport s=test(a,new JSONArray());assert s.ready()&&s.added==6&&Stock.totals(s.next)[3]==9:s.preview();assert s.next.getJSONObject(0).getString("log").equals(part.getString("log"));assert !Report.matches(s.next.getJSONObject(0),4,"");assert test(a,a).duplicates==6;
 part.put("trashed",true);assert test(a,new JSONArray()).added==5&&Report.month(a,"2025-01")[0]==0;assert test(s.next,a).duplicates==6;
 a.getJSONObject(5).put("trashed",true);assert Report.snow(a,"2025-01")[1]==0;ByteArrayOutputStream b=new ByteArrayOutputStream();Archive ar=new Archive(new File("build"));ar.write(b,a);JSONArray restored=ar.read(new ByteArrayInputStream(b.toByteArray()));Stock.check(restored);assert Stock.totals(restored)[3]==11&&restored.getJSONObject(0).getString("audit").equals("改库位")&&Stock.trash(restored.getJSONObject(0));
 a.getJSONObject(5).put("trashed",false).put("qty",12);assert !test(a,new JSONArray()).ready();a.getJSONObject(4).put("log","2025-02-30  无效");assert test(a,new JSONArray()).bad==1;
 System.out.println("Excel round trip, dedup, trash, edit history, ZIP, date & negative balance passed");}}
