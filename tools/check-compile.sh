#!/bin/bash
# Comproba que todo o Kotlin compila, sen Gradle nin Android Studio (útil nun sandbox con acceso a GitHub).
# Descarga unha vez kotlinc e android.jar a /tmp/kc e xera un R.kt falso co que hai en res/. Tarda ~1 min.
set -e
KC=/tmp/kc; ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p $KC
if [ ! -d $KC/kotlinc ]; then
  curl -sL -o $KC/kotlinc.zip https://github.com/JetBrains/kotlin/releases/download/v1.9.24/kotlin-compiler-1.9.24.zip
  (cd $KC && unzip -q -o kotlinc.zip)
fi
[ -f $KC/android-34.jar ] || curl -sL -o $KC/android-34.jar https://raw.githubusercontent.com/Sable/android-platforms/master/android-34/android.jar
# R.kt falso: ids (@+id/x) e layouts de res/
python3 - "$ROOT" <<'PY'
import re,glob,sys,os
root=sys.argv[1]
ids=set(); lay=set()
res={k:set() for k in ("string","plurals","array")}
res["drawable"]={os.path.basename(f).split(".")[0] for f in glob.glob(root+"/app/src/main/res/drawable*/*")}
for f in glob.glob(root+"/app/src/main/res/values/*.xml"):
    for tag,n in re.findall(r'<(string-array|string|plurals) name="(\w+)"',open(f).read()): res["array" if tag=="string-array" else tag].add(n)
for f in glob.glob(root+"/app/src/main/res/layout/*.xml"):
    lay.add(os.path.basename(f)[:-4]); ids|=set(re.findall(r"@\+id/(\w+)",open(f).read()))
kt="package gal.horario.app\nobject R {\n    object id {\n"+"".join(f"        const val {i} = {n}\n" for n,i in enumerate(sorted(ids),1))+"    }\n    object layout {\n"+"".join(f"        const val {l} = {n}\n" for n,l in enumerate(sorted(lay),100))+"    }\n"+"".join(f"    object {k} {{\n"+"".join(f"        const val {v} = {n}\n" for n,v in enumerate(sorted(s),1000))+"    }\n" for k,s in res.items())+"}\n"
os.makedirs("/tmp/kcsrc",exist_ok=True); open("/tmp/kcsrc/R.kt","w").write(kt)
PY
export JAVA_TOOL_OPTIONS="-XX:+IgnoreUnrecognizedVMOptions"
rm -rf /tmp/kcout
OUT=$($KC/kotlinc/bin/kotlinc -cp $KC/android-34.jar -d /tmp/kcout $(find $ROOT/app/src/main/java -name "*.kt") /tmp/kcsrc/R.kt -jvm-target 17 2>&1 | grep -v "Picked up" | grep -v "^warning:" || true)
if echo "$OUT" | grep -q "error:"; then echo "$OUT" | grep -A2 "error:"; echo "COMPILACIÓN CON ERROS"; exit 1; fi
echo "Compila ben."
