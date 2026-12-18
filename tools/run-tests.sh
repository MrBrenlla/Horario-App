#!/bin/bash
# Executa as probas unitarias (app/src/test) na JVM, sen Gradle. Só cobre o código Kotlin puro: model/ e data/TxtFormat.kt.
# Usa un JUnit falso mínimo (Test, assertEquals, assertTrue, assertFalse). Require ter corrido antes tools/check-compile.sh
# (para descargar kotlinc a /tmp/kc).
set -e
KC=/tmp/kc; ROOT="$(cd "$(dirname "$0")/.." && pwd)"
export JAVA_TOOL_OPTIONS="-XX:+IgnoreUnrecognizedVMOptions"
T=/tmp/kt; rm -rf $T; mkdir -p $T/org/junit
cat > $T/org/junit/Stubs.kt <<'KT'
package org.junit
annotation class Test
object Assert {
    @JvmStatic fun assertEquals(a: Any?, b: Any?) { if (a != b) throw AssertionError("esperado <$a> pero foi <$b>") }
    @JvmStatic fun assertTrue(c: Boolean) { if (!c) throw AssertionError("esperado true") }
    @JvmStatic fun assertFalse(c: Boolean) { if (c) throw AssertionError("esperado false") }
}
KT
cat > $T/Runner.kt <<'KT'
import org.junit.Test
fun main(args: Array<String>) {
    var ok = 0; var fail = 0
    for (name in args) {
        val cls = Class.forName(name); val obj = cls.getDeclaredConstructor().newInstance()
        for (m in cls.declaredMethods.sortedBy { it.name }) {
            if (m.getAnnotation(Test::class.java) == null) continue
            try { m.invoke(obj); ok++ } catch (e: Exception) { fail++; println("FALLA ${cls.simpleName}.${m.name}: ${e.cause}") }
        }
    }
    println("$ok probas ben, $fail con erro")
    if (fail > 0) System.exit(1)
}
KT
CLASSES=$(grep -l "@Test" $ROOT/app/src/test/java/gal/horario/app/*.kt | xargs -n1 basename | sed 's/\.kt$//' | sed 's/^/gal.horario.app./' | tr '\n' ' ')
$KC/kotlinc/bin/kotlinc -d $T/out $ROOT/app/src/main/java/gal/horario/app/model/*.kt $ROOT/app/src/main/java/gal/horario/app/data/TxtFormat.kt $ROOT/app/src/test/java/gal/horario/app/*.kt $T/org/junit/Stubs.kt $T/Runner.kt 2>&1 | grep -v "Picked up\|^warning" || true
java -cp $T/out:$KC/kotlinc/lib/kotlin-stdlib.jar RunnerKt $CLASSES 2>&1 | grep -v "Picked up"
