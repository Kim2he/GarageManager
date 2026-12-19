package cn.garage.jishou;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.graphics.*;
import android.media.ExifInterface;
import java.io.*;
public class CameraFile extends ContentProvider {
 static Uri uri(String name){return Uri.parse("content://cn.garage.jishou.camera/"+name);}
 public boolean onCreate(){return true;}
 public String getType(Uri u){return "image/jpeg";}
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int delete(Uri u,String w,String[] a){return 0;}
 public int update(Uri u,ContentValues v,String w,String[] a){return 0;}
 private File file(Uri u){String n=u.getLastPathSegment();if(n==null||!n.matches("shot-[a-f0-9-]{36}\\.jpg")||!uri(n).equals(u))throw new SecurityException();return new File(getContext().getCacheDir(),n);}
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.parseMode(mode));}
 public Cursor query(Uri u,String[] projection,String w,String[] args,String sort){File f=file(u);MatrixCursor c=new MatrixCursor(projection==null?new String[]{"_display_name","_size"}:projection);MatrixCursor.RowBuilder b=c.newRow();for(String k:c.getColumnNames())b.add("_display_name".equals(k)?f.getName():"_size".equals(k)?Long.valueOf(f.length()):null);return c;}
 static Bitmap load(File f,int size)throws IOException{
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),o);
  if(o.outWidth<=0||o.outHeight<=0||Math.max(o.outWidth,o.outHeight)>32000)throw new IOException();
  o.inJustDecodeBounds=false;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>size)o.inSampleSize*=2;
  Bitmap b=BitmapFactory.decodeFile(f.getPath(),o);if(b==null)throw new IOException();return b;
 }
 static void compress(File src,File dst)throws IOException{
  ExifInterface ex=new ExifInterface(src.getPath());int orientation=ex.getAttributeInt(ExifInterface.TAG_ORIENTATION,1);Bitmap b=load(src,2400);
  Matrix m=new Matrix();switch(orientation){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:case 6:m.setRotate(90);break;case 7:case 8:m.setRotate(-90);break;}if(orientation==5||orientation==7)m.postScale(-1,1);
  Bitmap out=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);if(out!=b)b.recycle();
  try(FileOutputStream stream=new FileOutputStream(dst)){if(!out.compress(Bitmap.CompressFormat.JPEG,84,stream))throw new IOException();}finally{out.recycle();}
 }
}
