package cn.garage.jishou;
class Rules {
 static String review(String co,String money){
  int limit=co.equals("人保")?20000:co.equals("平安")||co.equals("太平洋")?10000:0;
  if(!money.isEmpty()&&!money.matches("[0-9]{1,8}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("金额请填数字，最多两位小数");
  if(limit==0)return "无需复勘";
  if(money.isEmpty())return "待核金额";
  int cmp=new java.math.BigDecimal(money).compareTo(java.math.BigDecimal.valueOf(limit));
  return cmp>0?"待复勘":cmp==0?"待确认门槛":"无需复勘";
 }
 static int remain(int stock,int taken){if(taken<1||taken>stock)throw new IllegalArgumentException("取走数量应在 1 至 "+stock+" 条之间");return stock-taken;}
 static boolean locked(String s){return !s.equals("无需复勘")&&!s.equals("复勘完成");}
}
