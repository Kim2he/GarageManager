set -eu
export JAVA_HOME="$PWD/amazon-corretto-17.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PWD/tools/android-15:$PATH"
javac --release 8 -cp android-35/android.jar:tools/qr.jar:tools/tess/classes.jar -d build/classes garage/*.java
jar cf build/app.jar -C build/classes .
d8 --lib android-35/android.jar --min-api 26 --output build build/app.jar tools/qr.jar tools/tess/classes.jar
aapt2 link -I android-35/android.jar -A garage/assets --manifest garage/AndroidManifest.xml -o build/base.apk
zip -qj build/base.apk build/classes.dex
python3 -c 'import zipfile,pathlib; z=zipfile.ZipFile("build/base.apk","a",zipfile.ZIP_DEFLATED); [z.write(f,f.relative_to("build/native")) for f in pathlib.Path("build/native/lib").rglob("*.so")];z.close()'
zipalign -f 4 build/base.apk build/aligned.apk
apksigner sign --ks garage-sign.p12 --ks-pass file:sign.pass --out Garage-2.1.apk build/aligned.apk
apksigner verify --verbose Garage-2.1.apk
aapt2 dump badging Garage-2.1.apk | head -12
ls -lh Garage-2.1.apk