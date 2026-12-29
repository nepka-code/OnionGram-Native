package com.oniongram.ui;

import android.content.Intent;
import android.view.View;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import uz.unnarsx.cherrygram.core.configs.CherrygramChatsConfig;
import uz.unnarsx.cherrygram.core.configs.CherrygramCoreConfig;
import uz.unnarsx.cherrygram.preferences.BaseCGPreferencesEntry;
import uz.unnarsx.cherrygram.preferences.CherrygramPreferencesNavigator;

/**
 * Unified Apple HIG "Основные" screen combining core client, speed, iOS chat ergonomics, and onionHost in one place.
 */
public class OnionGeneralPreferencesEntry extends BaseCGPreferencesEntry {

    private static final int ID_SYSTEM_FONTS = 1;
    private static final int ID_SYSTEM_EMOJI = 2;
    private static final int ID_NO_ROUNDING = 3;
    private static final int ID_DOWNLOAD_BOOST = 4;
    private static final int ID_UPLOAD_BOOST = 5;
    private static final int ID_HIDE_STORIES = 6;

    private static final int ID_IOS_INPUT = 10;
    private static final int ID_CENTER_TITLE = 11;
    private static final int ID_UNREAD_BACK = 12;
    private static final int ID_NO_SWIPE_NEXT = 13;
    private static final int ID_DISABLE_VIBRATION = 14;
    private static final int ID_INSTANT_VIEW = 15;

    private static final int ID_HOST = 20;
    private static final int ID_CHATS = 21;
    private static final int ID_CAMERA = 22;
    private static final int ID_EXPERIMENTAL = 23;

    @Override
    protected CharSequence getTitle() {
        return "Основные";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        CherrygramCoreConfig core = CherrygramCoreConfig.INSTANCE;
        CherrygramChatsConfig chats = CherrygramChatsConfig.INSTANCE;

        items.add(UItem.asHeader("Общие и скорость"));
        items.add(UItem.asCheck(ID_SYSTEM_FONTS, "Системные шрифты").setChecked(core.getSystemFonts()));
        items.add(UItem.asCheck(ID_SYSTEM_EMOJI, "Системные эмодзи").setChecked(core.getSystemEmoji()));
        items.add(UItem.asCheck(ID_NO_ROUNDING, "Точные счётчики (без округления)").setChecked(core.getNoRounding()));
        items.add(UItem.asCheck(ID_DOWNLOAD_BOOST, "Ускорение загрузки файлов").setChecked(core.getDownloadSpeedBoost() != CherrygramCoreConfig.BOOST_NONE));
        items.add(UItem.asCheck(ID_UPLOAD_BOOST, "Ускорение отправки файлов").setChecked(core.getUploadSpeedBoost()));
        items.add(UItem.asCheck(ID_HIDE_STORIES, "Скрыть истории").setChecked(core.getHideStories()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Чаты и эргономика iOS"));
        items.add(UItem.asCheck(ID_IOS_INPUT, "Поле ввода в стиле iOS").setChecked(chats.getIOSMessageInputField()));
        items.add(UItem.asCheck(ID_CENTER_TITLE, "Заголовок чата по центру").setChecked(chats.getCenterChatTitle()));
        items.add(UItem.asCheck(ID_UNREAD_BACK, "Счётчик непрочитанных на «Назад»").setChecked(chats.getUnreadBadgeOnBackButton_iOS()));
        items.add(UItem.asCheck(ID_NO_SWIPE_NEXT, "Отключить переход к следующему каналу").setChecked(chats.getDisableSwipeToNext()));
        items.add(UItem.asCheck(ID_DISABLE_VIBRATION, "Отключить вибрацию").setChecked(chats.getDisableVibration()));
        items.add(UItem.asCheck(ID_INSTANT_VIEW, "Открывать ссылки в Instant View").setChecked(chats.getOpenLinksInIV()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Модули и расширенно"));
        items.add(UItem.asButton(ID_HOST, "onionHost (хостинг ботов и прокси)"));
        items.add(UItem.asButton(ID_CHATS, "Все параметры чатов"));
        items.add(UItem.asButton(ID_CAMERA, "Камера и кружочки"));
        items.add(UItem.asButton(ID_EXPERIMENTAL, "Экспериментальные функции"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        CherrygramCoreConfig core = CherrygramCoreConfig.INSTANCE;
        CherrygramChatsConfig chats = CherrygramChatsConfig.INSTANCE;

        switch (item.id) {
            case ID_SYSTEM_FONTS:
                core.setSystemFonts(!core.getSystemFonts());
                updateRows(true);
                break;
            case ID_SYSTEM_EMOJI:
                core.setSystemEmoji(!core.getSystemEmoji());
                updateRows(true);
                break;
            case ID_NO_ROUNDING:
                core.setNoRounding(!core.getNoRounding());
                updateRows(true);
                break;
            case ID_DOWNLOAD_BOOST:
                core.setDownloadSpeedBoost(core.getDownloadSpeedBoost() == CherrygramCoreConfig.BOOST_NONE
                        ? CherrygramCoreConfig.BOOST_EXTREME
                        : CherrygramCoreConfig.BOOST_NONE);
                updateRows(true);
                break;
            case ID_UPLOAD_BOOST:
                core.setUploadSpeedBoost(!core.getUploadSpeedBoost());
                updateRows(true);
                break;
            case ID_HIDE_STORIES:
                core.setHideStories(!core.getHideStories());
                updateRows(true);
                break;
            case ID_IOS_INPUT:
                chats.setIOSMessageInputField(!chats.getIOSMessageInputField());
                updateRows(true);
                break;
            case ID_CENTER_TITLE:
                chats.setCenterChatTitle(!chats.getCenterChatTitle());
                updateRows(true);
                break;
            case ID_UNREAD_BACK:
                chats.setUnreadBadgeOnBackButton_iOS(!chats.getUnreadBadgeOnBackButton_iOS());
                updateRows(true);
                break;
            case ID_NO_SWIPE_NEXT:
                chats.setDisableSwipeToNext(!chats.getDisableSwipeToNext());
                updateRows(true);
                break;
            case ID_DISABLE_VIBRATION:
                chats.setDisableVibration(!chats.getDisableVibration());
                updateRows(true);
                break;
            case ID_INSTANT_VIEW:
                chats.setOpenLinksInIV(!chats.getOpenLinksInIV());
                updateRows(true);
                break;
            case ID_HOST:
                if (getParentActivity() != null) {
                    getParentActivity().startActivity(new Intent(getParentActivity(), OnionHostActivity.class));
                }
                break;
            case ID_CHATS:
                CherrygramPreferencesNavigator.INSTANCE.createChats(this);
                break;
            case ID_CAMERA:
                CherrygramPreferencesNavigator.INSTANCE.createCamera(this);
                break;
            case ID_EXPERIMENTAL:
                CherrygramPreferencesNavigator.INSTANCE.createExperimental(this);
                break;
        }
    }
}
