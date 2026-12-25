package com.oniongram;

import org.telegram.ui.ActionBar.Theme;

import java.lang.reflect.Field;

/**
 * Direct native Theme color reader for onionGram standalone screens.
 */
public final class AppThemeBridge {

    private AppThemeBridge() {}

    public static Integer readThemeColor(String keyFieldName) {
        if (keyFieldName == null || keyFieldName.isEmpty()) return null;
        try {
            Field f = Theme.class.getField(keyFieldName);
            int key = f.getInt(null);
            return Theme.getColor(key);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
