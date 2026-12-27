package com.oniongram.ui;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import com.oniongram.OnionConfig;

import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import uz.unnarsx.cherrygram.core.configs.CherrygramAppearanceConfig;
import uz.unnarsx.cherrygram.preferences.BaseCGPreferencesEntry;
import uz.unnarsx.cherrygram.preferences.CherrygramPreferencesNavigator;

/**
 * Unified General, Themes (Spark / Winter), Liquid Glass & Client Appearance hub for onionGram 4.0.0.
 */
public class OnionThemesPreferencesEntry extends BaseCGPreferencesEntry {

    private static final int ID_THEME_SPARK = 1;
    private static final int ID_THEME_WINTER = 2;
    private static final int ID_LIQUID_GLASS = 3;
    private static final int ID_IOS_SECTIONS = 4;
    private static final int ID_SNOW_HEADER = 5;
    private static final int ID_SHOW_ID_DC = 6;
    private static final int ID_3D_BADGES = 12;
    private static final int ID_FULL_APPEARANCE = 8;

    @Override
    protected CharSequence getTitle() {
        return "Внешний вид";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        OnionConfig cfg = OnionConfig.getInstance(ctx);
        CherrygramAppearanceConfig appCfg = CherrygramAppearanceConfig.INSTANCE;

        items.add(UItem.asHeader("Фирменные темы onionGram"));
        items.add(UItem.asCheck(ID_THEME_SPARK, "Тема Spark (AMOLED + звёзды)").setChecked(cfg.isSparkTheme()));
        items.add(UItem.asCheck(ID_THEME_WINTER, "Тема Winter (AMOLED + снегопад)").setChecked(cfg.isWinterTheme()));
        items.add(UItem.asShadow("Переключайте между тёмной темой Spark и зимней темой Winter с Liquid Glass."));

        items.add(UItem.asHeader("Liquid Glass и интерфейс"));
        items.add(UItem.asCheck(ID_LIQUID_GLASS, "Liquid Glass (стекло, блики, прозрачные меню)").setChecked(cfg.isLiquidGlass()));
        items.add(UItem.asCheck(ID_IOS_SECTIONS, "Скруглённые карточки в стиле iOS").setChecked(appCfg.getIosSections()));
        items.add(UItem.asCheck(ID_SNOW_HEADER, "Снегопад в шапке приложения").setChecked(appCfg.getDrawSnowInActionBar()));
        items.add(UItem.asCheck(ID_SHOW_ID_DC, "Показывать ID и DC в профилях").setChecked(appCfg.getShowIDDC()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("3D-модели и значки (3.0.0)"));
        String curBadge = cfg.getFreeBadgeStyle();
        items.add(UItem.asButton(ID_3D_BADGES, "3D-значки профиля (вращение 360°)", (curBadge == null || curBadge.isEmpty() || "none".equals(curBadge)) ? "Выбрать" : curBadge));
        items.add(UItem.asShadow("Живые 3D-модели значков из onionGram 3.0.0 с предпросмотром 360°."));

        items.add(UItem.asHeader("Дополнительно"));
        items.add(UItem.asButton(ID_FULL_APPEARANCE, "Вкладки, шрифты, анимации и иконки"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        OnionConfig cfg = OnionConfig.getInstance(ctx);
        CherrygramAppearanceConfig appCfg = CherrygramAppearanceConfig.INSTANCE;

        switch (item.id) {
            case ID_THEME_SPARK:
                cfg.setSparkTheme(true);
                appCfg.setDrawSnowInActionBar(false);
                appCfg.setIosSections(true);
                appCfg.setGlareEffectsType(CherrygramAppearanceConfig.GLARE_EFFECTS_STROKE);
                applyNightThemeIfNeeded();
                SparkStarfieldView.syncWithTelegram(ctx);
                Toast.makeText(ctx, "Применена тема Spark (звёзды везде) + Liquid Glass", Toast.LENGTH_SHORT).show();
                updateRows(true);
                break;
            case ID_THEME_WINTER:
                cfg.setWinterTheme(true);
                appCfg.setDrawSnowInActionBar(true);
                appCfg.setIosSections(true);
                appCfg.setGlareEffectsType(CherrygramAppearanceConfig.GLARE_EFFECTS_STROKE);
                applyNightThemeIfNeeded();
                SparkStarfieldView.syncWithTelegram(ctx);
                Toast.makeText(ctx, "Применена тема Winter (снегопад везде) + Liquid Glass", Toast.LENGTH_SHORT).show();
                updateRows(true);
                break;
            case ID_LIQUID_GLASS: {
                boolean next = !cfg.isLiquidGlass();
                cfg.setLiquidGlass(next);
                appCfg.setIosSections(next);
                appCfg.setGlareEffectsType(next
                        ? CherrygramAppearanceConfig.GLARE_EFFECTS_STROKE
                        : CherrygramAppearanceConfig.GLARE_EFFECTS_DISABLE);
                Toast.makeText(ctx, next ? "Liquid Glass включён" : "Liquid Glass выключен", Toast.LENGTH_SHORT).show();
                updateRows(true);
                break;
            }
            case ID_IOS_SECTIONS:
                appCfg.setIosSections(!appCfg.getIosSections());
                updateRows(true);
                break;
            case ID_SNOW_HEADER:
                appCfg.setDrawSnowInActionBar(!appCfg.getDrawSnowInActionBar());
                updateRows(true);
                break;
            case ID_SHOW_ID_DC:
                appCfg.setShowIDDC(!appCfg.getShowIDDC());
                updateRows(true);
                break;
            case ID_3D_BADGES: {
                final android.app.Activity act = getParentActivity();
                if (act != null) {
                    final String[] labels = new String[]{
                            "❄ Снежинка (3D)", "★ Звезда (3D)", "❖ Кристалл (3D)",
                            "⚡ Молния (3D)", "☾ Луна (3D)", "🔥 Искра (3D)",
                            "✦ Spark (3D)", "✴ Nova (3D)", "◈ Swifft (3D)", "Без значка"
                    };
                    final String[] keys = new String[]{
                            "free_snow", "free_star", "free_crystal",
                            "free_bolt", "free_moon", "free_flame",
                            "spark", "nova", "swifft", "none"
                    };
                    new android.app.AlertDialog.Builder(act)
                            .setTitle("3D-значки onionGram")
                            .setItems(labels, (d, which) -> {
                                String picked = keys[which];
                                cfg.setFreeBadgeStyle(picked);
                                updateRows(true);
                                if (!"none".equals(picked)) {
                                    com.oniongram.badges.OnionBadgeManager.showBadgeBottomSheet(act, picked, labels[which], 1);
                                }
                            })
                            .setNegativeButton("Отмена", null)
                            .show();
                }
                break;
            }
            case ID_FULL_APPEARANCE:
                CherrygramPreferencesNavigator.INSTANCE.createAppearance(this);
                break;
        }
    }

    private void applyNightThemeIfNeeded() {
        try {
            Theme.ThemeInfo night = Theme.getTheme("Night");
            if (night != null && !Theme.isCurrentThemeNight()) {
                Theme.applyTheme(night, true);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needSetDayNightTheme, night, true, null, -1);
            }
        } catch (Throwable ignored) {}
    }
}
