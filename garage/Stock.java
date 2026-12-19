package cn.garage.jishou;
import org.json.*;import java.util.*;
class Stock {
 static final String[] types={"旧件（笔）","寄存（条）","往年取走（条）","雪地胎期初（套）","雪地胎入库（套）","雪地胎出库（套）"};
 static String units(int n){return n/4+" 套"+(n%4==0?"":" + "+n%4+" 条");}
 static boolean trash(JSONObject r){return r.optBoolean("trashed");}
 static int[] totals(JSONArray a){int[] t=new int[5];for(int i=0;i<a.length();i++){JSONObject r=a.optJSONObject(i);if(trash(r))continue;int k=r.optInt("kind");if(k>5||k<0)throw new IllegalArgumentException("记录类型无效");if(k>=3){t[k-3]=Math.addExact(t[k-3],r.optInt("qty"));if(k==3)t[4]++;}}t[3]=Math.addExact(t[0],t[1])-t[2];return t;}
 static void check(JSONArray a)throws Exception{int[] t=totals(a);if(t[4]>1)throw new IllegalArgumentException("已有期初库存，不能重复设置或恢复两笔期初");TreeMap<String,Integer> days=new TreeMap<>();String start="";for(int i=0;i<a.length();i++){JSONObject r=a.getJSONObject(i);int k=r.getInt("kind"),n=r.getInt("qty"),l=r.getInt("left");if(k<0||k>5||n<(k==3?0:1)||n>99999||l<0||l>n||k>=2&&l!=0||k==0&&n!=1)throw new IllegalArgumentException("库存数量或类型无效");String day=r.getString("log").substring(0,10);java.time.LocalDate.parse(day);if(trash(r)||k<3)continue;if(k==3)start=day;days.put(day,days.getOrDefault(day,0)+(k==5?-n:n));}if(!days.isEmpty()&&(start.isEmpty()||start.compareTo(days.firstKey())>0))throw new IllegalArgumentException("雪地胎流水必须有期初，且不能早于期初日期");int bal=0;for(int delta:days.values()){bal+=delta;if(bal<0)throw new IllegalArgumentException("雪地胎库存不足，操作会造成负库存");}}
 static JSONObject snow(int k,String p,int n,String tech,String date,String note)throws Exception{return new JSONObject().put("kind",k).put("qty",n).put("left",0).put("plate",k==3?"期初盘点":p).put("item",types[k]).put("co","").put("money","").put("route","").put("review","").put("pos","").put("note",note).put("log",date+"  "+types[k]+" "+n+" 套  "+tech);}
 static String change(String log,String date,String tech){int i=log.indexOf('\n');return date+"  入库  "+tech+(i<0?"":log.substring(i));}
}
