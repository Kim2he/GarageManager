package cn.garage.jishou;
import org.json.*;
class StockTest{
 static boolean valid(JSONArray a){try{Stock.check(a);return true;}catch(Exception e){return false;}}
 public static void main(String[] args)throws Exception{JSONArray a=new JSONArray();a.put(Stock.snow(2,"旧",4,"技师","2026-01-01",""));a.put(Stock.snow(3,"",100,"","2026-10-10",""));a.put(Stock.snow(5,"甲",1,"李","2026-10-11",""));a.put(Stock.snow(5,"乙",1,"周","2026-10-11",""));a.put(Stock.snow(4,"丙",1,"吴","2026-10-12",""));assert valid(a)&&Stock.totals(a)[3]==99;a.getJSONObject(2).put("trashed",true);assert Stock.totals(a)[3]==100;a.getJSONObject(2).put("trashed",false);assert Stock.totals(a)[3]==99;a.getJSONObject(1).put("trashed",true);assert !valid(a);a.getJSONObject(1).put("trashed",false);a.put(Stock.snow(5,"丁",100,"赵","2026-10-11",""));assert !valid(a);assert Stock.units(6).equals("1 套 + 2 条");System.out.println("snow ledger, reversals, legacy units passed");}}
