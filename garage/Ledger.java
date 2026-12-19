package cn.garage.jishou;
import android.database.sqlite.SQLiteDatabase;
import android.database.Cursor;
import android.content.*;
import org.json.*;
import java.util.*;
class Ledger {
 final SQLiteDatabase db;
 Ledger(Context ctx){db=ctx.openOrCreateDatabase("garage2.db",0,null);db.execSQL("CREATE TABLE IF NOT EXISTS entries(seq INTEGER PRIMARY KEY, ref TEXT UNIQUE NOT NULL,plate TEXT NOT NULL, body TEXT NOT NULL)");db.execSQL("CREATE INDEX IF NOT EXISTS bycar ON entries(plate)");}
 JSONArray load(SharedPreferences legacy)throws Exception{
  if(db.getVersion()==0){JSONArray old=new JSONArray(legacy.getString("rows","[]"));write(old);}
  JSONArray a=new JSONArray();try(Cursor c=db.rawQuery("SELECT body FROM entries ORDER BY seq",null)){while(c.moveToNext())a.put(new JSONObject(c.getString(0)));}return a;
 }
 void write(JSONArray a)throws Exception{
  Set<String> refs=new HashSet<>();db.beginTransaction();try{
   db.delete("entries","seq>=?",new String[]{Integer.toString(a.length())});
   for(int i=0;i<a.length();i++){JSONObject r=a.getJSONObject(i);String id=r.optString("ref");if(id.isEmpty()){id=(r.getInt("kind")==0?"P":"T")+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT);r.put("ref",id);}if(!id.matches("[PT][0-9A-F]{12}")||!refs.add(id))throw new IllegalArgumentException();
    db.execSQL("INSERT OR REPLACE INTO entries(seq,ref,plate,body) VALUES(?,?,?,?)",new Object[]{i,id,r.getString("plate"),r.toString()});}
   db.setVersion(2);db.setTransactionSuccessful();
  }finally{db.endTransaction();}
 }
}
