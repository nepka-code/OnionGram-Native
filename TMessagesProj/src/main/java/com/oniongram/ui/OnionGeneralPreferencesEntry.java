package com.oniongram.ui;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import uz.unnarsx.cherrygram.preferences.BaseCGPreferencesEntry;
import uz.unnarsx.cherrygram.preferences.CherrygramPreferencesNavigator;

/**
 * Unified "Основные" category combining General, Chats, Camera, onionHost, and Experimental settings.
 */
public class OnionGeneralPreferencesEntry extends BaseCGPreferencesEntry {

    private static final int ID_GENERAL = 1;
    private static final int ID_CHATS = 2;
    private static final int ID_CAMERA = 3;
    private static final int ID_HOST = 4;
    private static final int ID_EXPERIMENTAL = 5;

    @Override
    protected CharSequence getTitle() {
        return "Основные";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Основные разделы"));
        items.add(UItem.asButton(ID_GENERAL, "Общие параметры клиента"));
        items.add(UItem.asButton(ID_CHATS, "Чаты и сообщения"));
        items.add(UItem.asButton(ID_CAMERA, "Камера и кружочки"));
        items.add(UItem.asButton(ID_HOST, "onionHost (хостинг ботов и прокси)"));
        items.add(UItem.asButton(ID_EXPERIMENTAL, "Экспериментальные функции"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        switch (item.id) {
            case ID_GENERAL:
                CherrygramPreferencesNavigator.INSTANCE.createGeneral(this);
                break;
            case ID_CHATS:
                CherrygramPreferencesNavigator.INSTANCE.createChats(this);
                break;
            case ID_CAMERA:
                CherrygramPreferencesNavigator.INSTANCE.createCamera(this);
                break;
            case ID_HOST:
                if (getParentActivity() != null) {
                    getParentActivity().startActivity(new Intent(getParentActivity(), OnionHostActivity.class));
                }
                break;
            case ID_EXPERIMENTAL:
                CherrygramPreferencesNavigator.INSTANCE.createExperimental(this);
                break;
        }
    }
}
