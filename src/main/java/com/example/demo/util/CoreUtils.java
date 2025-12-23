package com.example.demo.util;

import java.util.Collection;

public class CoreUtils {

    public static boolean isEmpty(Object obj) {
        if(obj == null) return true;

        if (obj instanceof String) {
            return ((String) obj).trim().isEmpty();
        }

        if (obj instanceof Collection<?> c) {
            return c.isEmpty();
        }

        return false;
    }
}
