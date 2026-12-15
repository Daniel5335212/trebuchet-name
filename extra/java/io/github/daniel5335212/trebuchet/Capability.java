package io.github.daniel5335212.trebuchet;

import android.os.Build;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Decide se o aparelho tem o visual do Android 16 QPR1 ou mais novo (Material 3 Expressive).
 *
 * O build.prop é carregado nas propriedades do sistema, e ler o arquivo direto costuma ser
 * bloqueado pelo SELinux para apps comuns. Por isso a versão vem de Build.VERSION.SDK_INT_FULL
 * (e, se faltar, da propriedade ro.build.version.sdk_minor), que têm o mesmo valor.
 */
public final class Capability {
    private static final int BAKLAVA = 36;
    private static Boolean sModern;

    private Capability() {}

    /** Android 16 QPR1 (36.1) ou mais novo. */
    public static synchronized boolean isModern() {
        if (sModern == null) sModern = compute();
        return sModern;
    }

    /** Blur só onde o sistema aguenta bem. */
    public static boolean supportsBlur() {
        return isModern();
    }

    private static boolean compute() {
        if (Build.VERSION.SDK_INT > BAKLAVA) return true;
        if (Build.VERSION.SDK_INT < BAKLAVA) return false;
        try {
            Field f = Build.VERSION.class.getField("SDK_INT_FULL");
            int full = f.getInt(null); // maior * 100000 + menor
            return full >= BAKLAVA * 100000 + 1;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return minorFromProperty() >= 1;
        }
    }

    private static int minorFromProperty() {
        try {
            Method get = Class.forName("android.os.SystemProperties")
                    .getMethod("getInt", String.class, int.class);
            return (Integer) get.invoke(null, "ro.build.version.sdk_minor", 0);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0;
        }
    }
}
