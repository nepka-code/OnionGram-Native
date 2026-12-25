package com.oniongram.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;

import com.oniongram.OnionConfig;

import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import uz.unnarsx.cherrygram.preferences.BaseCGPreferencesEntry;

/**
 * Native Funstat OSINT settings screen inside Cherrygram's Liquid Glass architecture.
 */
public class OnionFunstatPreferencesEntry extends BaseCGPreferencesEntry {

    private static final int ID_ENABLED = 1;
    private static final int ID_TOKEN = 2;
    private static final int ID_LOOKUP = 3;
    private static final int ID_NAME_HISTORY = 4;
    private static final int ID_COMMON_GROUPS = 5;

    @Override
    protected CharSequence getTitle() {
        return "Анализ Funstat";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        OnionConfig cfg = OnionConfig.getInstance(ctx);
        String tok = cfg.getFunstatToken();
        String tokState = (tok == null || tok.isEmpty()) ? "Не задан" : "Задан";

        items.add(UItem.asHeader("Funstat / Telelog OSINT"));
        items.add(UItem.asCheck(ID_ENABLED, "Включить анализ Funstat",
                "Досье пользователей по ID или @username", false).setChecked(cfg.isFunstatEnabled()));
        items.add(UItem.asButton(ID_TOKEN, "API-токен Funstat", tokState));
        items.add(UItem.asButton(ID_LOOKUP, "Открыть досье пользователя"));
        items.add(UItem.asShadow("Введите собственный API-токен Funstat для работы запросов."));

        items.add(UItem.asHeader("Параметры отчёта"));
        items.add(UItem.asCheck(ID_NAME_HISTORY, "История имён и username",
                "Запрашивать смену никнеймов", false).setChecked(cfg.isFunstatNameHistory()));
        items.add(UItem.asCheck(ID_COMMON_GROUPS, "Общие группы и чаты",
                "Показывать список найденных чатов", false).setChecked(cfg.isFunstatCommonGroups()));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        Activity act = getParentActivity();
        if (act == null) return;
        final OnionConfig cfg = OnionConfig.getInstance(act);

        switch (item.id) {
            case ID_ENABLED:
                cfg.setFunstatEnabled(!cfg.isFunstatEnabled());
                updateRows(true);
                break;
            case ID_TOKEN: {
                final EditText et = new EditText(act);
                et.setSingleLine(true);
                et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                et.setHint("Вставьте свой API-токен");
                et.setText(cfg.getFunstatToken());
                new AlertDialog.Builder(act)
                        .setTitle("API-токен Funstat")
                        .setView(et)
                        .setPositiveButton("Сохранить", (d, w) -> {
                            cfg.setFunstatToken(et.getText().toString().trim());
                            BulletinFactory.of(this).createSimpleBulletin(0, "Токен сохранён").show();
                            updateRows(true);
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
                break;
            }
            case ID_LOOKUP: {
                final EditText et = new EditText(act);
                et.setSingleLine(true);
                et.setHint("@username или ID");
                new AlertDialog.Builder(act)
                        .setTitle("Открыть досье")
                        .setView(et)
                        .setPositiveButton("Поиск", (d, w) -> {
                            String q = et.getText().toString().trim();
                            if (q.isEmpty()) return;
                            Intent i = new Intent(act, OnionDossierActivity.class);
                            if (q.startsWith("@")) {
                                i.putExtra("username", q.substring(1));
                            } else {
                                try {
                                    i.putExtra("user_id", Long.parseLong(q));
                                } catch (NumberFormatException ignored) {
                                    i.putExtra("username", q);
                                }
                            }
                            act.startActivity(i);
                        })
                        .setNegativeButton("Отмена", null)
                        .show();
                break;
            }
            case ID_NAME_HISTORY:
                cfg.setFunstatNameHistory(!cfg.isFunstatNameHistory());
                updateRows(true);
                break;
            case ID_COMMON_GROUPS:
                cfg.setFunstatCommonGroups(!cfg.isFunstatCommonGroups());
                updateRows(true);
                break;
        }
    }
}
