package com.oniongram.ui;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import com.oniongram.OnionConfig;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import uz.unnarsx.cherrygram.core.configs.CherrygramAppearanceConfig;
import uz.unnarsx.cherrygram.core.configs.CherrygramPrivacyConfig;
import uz.unnarsx.cherrygram.preferences.BaseCGPreferencesEntry;
import uz.unnarsx.cherrygram.preferences.CherrygramPreferencesNavigator;

/**
 * Unified AyuGram + Cherrygram + OnionGram Privacy & Ghost Mode settings screen.
 */
public class OnionPrivacyPreferencesEntry extends BaseCGPreferencesEntry {

    private static final int ID_GHOST_MODE = 1;
    private static final int ID_HIDE_TYPING = 2;
    private static final int ID_ANTI_DELETE = 3;
    private static final int ID_ANTI_EDIT = 4;
    private static final int ID_SAVE_VIEW_ONCE = 5;
    private static final int ID_HIDE_PHONE = 6;
    private static final int ID_HIDE_PROXY_SPONSOR = 7;
    private static final int ID_DISABLE_ADS = 8;
    private static final int ID_STRIP_EXIF = 9;
    private static final int ID_HIDE_SCREENSHOT = 10;
    private static final int ID_CHERRY_PRIVACY = 11;

    @Override
    protected CharSequence getTitle() {
        return "Приватность и Призрак";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        OnionConfig cfg = OnionConfig.getInstance(ctx);

        items.add(UItem.asHeader("Режим призрака (AyuGram)"));
        items.add(UItem.asCheck(ID_GHOST_MODE, "Режим призрака (не читать сообщения)").setChecked(cfg.isGhostModeEnabled()));
        items.add(UItem.asCheck(ID_HIDE_TYPING, "Скрыть статус «печатает...»").setChecked(cfg.isHideTypingEnabled()));
        items.add(UItem.asShadow("В режиме призрака onionGram не отправляет отметки о прочтении и статус набора текста."));

        items.add(UItem.asHeader("История и защита сообщений"));
        items.add(UItem.asCheck(ID_ANTI_DELETE, "Чтение удалённых сообщений (Anti-Delete)").setChecked(cfg.isAntiDeleteEnabled()));
        items.add(UItem.asCheck(ID_ANTI_EDIT, "Сохранять историю изменений (Anti-Edit)").setChecked(cfg.isAntiEditEnabled()));
        items.add(UItem.asCheck(ID_SAVE_VIEW_ONCE, "Сохранять одноразовые фото/видео").setChecked(cfg.isSaveViewOnceEnabled()));
        items.add(UItem.asShadow("Удалённые собеседником сообщения остаются в чате и не стираются с устройства."));

        items.add(UItem.asHeader("Конфиденциальность"));
        items.add(UItem.asCheck(ID_HIDE_PHONE, "Скрывать номер телефона в интерфейсе").setChecked(CherrygramAppearanceConfig.INSTANCE.getProfileHidePhoneNumber()));
        items.add(UItem.asCheck(ID_HIDE_PROXY_SPONSOR, "Скрывать спонсорский канал прокси").setChecked(CherrygramPrivacyConfig.INSTANCE.getHideProxySponsor()));
        items.add(UItem.asCheck(ID_DISABLE_ADS, "Отключить рекламные сообщения").setChecked(cfg.isDisableAdsEnabled()));
        items.add(UItem.asCheck(ID_STRIP_EXIF, "Очищать EXIF-метаданные фото").setChecked(cfg.isStripExifEnabled()));
        items.add(UItem.asCheck(ID_HIDE_SCREENSHOT, "Скрывать уведомления о скриншотах").setChecked(cfg.isHideScreenshotEnabled()));
        items.add(UItem.asButton(ID_CHERRY_PRIVACY, "Блокировка, скрытие архива и биометрия"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        OnionConfig cfg = OnionConfig.getInstance(ctx);

        switch (item.id) {
            case ID_GHOST_MODE:
                boolean nextGhost = !cfg.isGhostModeEnabled();
                cfg.setGhostModeEnabled(nextGhost);
                Toast.makeText(ctx, nextGhost ? "Режим призрака включён" : "Режим призрака выключен", Toast.LENGTH_SHORT).show();
                updateRows(true);
                break;
            case ID_HIDE_TYPING:
                cfg.setHideTypingEnabled(!cfg.isHideTypingEnabled());
                updateRows(true);
                break;
            case ID_ANTI_DELETE:
                cfg.setAntiDeleteEnabled(!cfg.isAntiDeleteEnabled());
                updateRows(true);
                break;
            case ID_ANTI_EDIT:
                cfg.setAntiEditEnabled(!cfg.isAntiEditEnabled());
                updateRows(true);
                break;
            case ID_SAVE_VIEW_ONCE:
                cfg.setSaveViewOnceEnabled(!cfg.isSaveViewOnceEnabled());
                updateRows(true);
                break;
            case ID_HIDE_PHONE:
                boolean nextPhone = !CherrygramAppearanceConfig.INSTANCE.getProfileHidePhoneNumber();
                CherrygramAppearanceConfig.INSTANCE.setProfileHidePhoneNumber(nextPhone);
                cfg.setHidePhoneNumber(nextPhone);
                updateRows(true);
                break;
            case ID_HIDE_PROXY_SPONSOR:
                CherrygramPrivacyConfig.INSTANCE.setHideProxySponsor(!CherrygramPrivacyConfig.INSTANCE.getHideProxySponsor());
                updateRows(true);
                break;
            case ID_DISABLE_ADS:
                cfg.setDisableAdsEnabled(!cfg.isDisableAdsEnabled());
                updateRows(true);
                break;
            case ID_STRIP_EXIF:
                cfg.setStripExifEnabled(!cfg.isStripExifEnabled());
                updateRows(true);
                break;
            case ID_HIDE_SCREENSHOT:
                cfg.setHideScreenshotEnabled(!cfg.isHideScreenshotEnabled());
                updateRows(true);
                break;
            case ID_CHERRY_PRIVACY:
                CherrygramPreferencesNavigator.INSTANCE.createPrivacy(this);
                break;
        }
    }
}
