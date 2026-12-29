package com.oniongram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.oniongram.OnionConfig;
import com.oniongram.net.OnionMtpEngine;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import uz.unnarsx.cherrygram.core.configs.CherrygramAppearanceConfig;
import uz.unnarsx.cherrygram.preferences.AboutPreferencesEntry;

/**
 * Genuine Apple iOS 26 Settings & Liquid Glass hub for onionGram 4.0.0:
 *  - Pure AMOLED #000000 canvas letting Spark stars / Winter snow peek through
 *  - Floating Liquid Glass navigation bar (circular back button + glass title pill)
 *  - iOS Profile-style glass hero card with animated OnionIntroView
 *  - iOS 26 Glass Segmented Control (Spark | Winter | Dark)
 *  - iOS Grouped Inset Glass Cards with real iOS #30D158 green pill switches,
 *    30dp SF-style squircle icons, muted right values, and disclosure chevrons (›)
 */
public class OnionAppleSettingsFragment extends BaseFragment {

    private static final int IOS_BG = 0xFF000000;
    private static final int IOS_CARD_BG = 0xCC1C1C1E;
    private static final int IOS_CARD_STROKE = 0x26FFFFFF;
    private static final int IOS_DIVIDER = 0x1FFFFFFF;
    private static final int IOS_TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int IOS_TEXT_SECONDARY = 0xFF8E8E93;
    private static final int IOS_BLUE = 0xFF0A84FF;
    private static final int IOS_GREEN = 0xFF30D158;
    private static final int IOS_INDIGO = 0xFF5E5CE6;
    private static final int IOS_CYAN = 0xFF32ADE6;
    private static final int IOS_PURPLE = 0xFFBF5AF2;
    private static final int IOS_ORANGE = 0xFFFF9F0A;
    private static final int IOS_GRAY = 0xFF636366;

    private TextView segSpark, segWinter, segDark;
    private TextView valTheme, valRouter, valPrivacy;
    private IosToggleView swGlass, swGhost, swAntiDel, swRouter;

    @Override
    public View createView(Context context) {
        if (actionBar != null) {
            actionBar.setAddToContainer(false);
        }

        final OnionConfig cfg = OnionConfig.getInstance(context);
        final OnionMtpEngine mtp = OnionMtpEngine.getInstance();

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(IOS_BG);

        int topInset = AndroidUtilities.statusBarHeight;

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), topInset + dp(68), dp(16), dp(42));

        // 1. iOS Large Title
        TextView largeTitle = new TextView(context);
        largeTitle.setText("Настройки");
        largeTitle.setTextColor(IOS_TEXT_PRIMARY);
        largeTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
        largeTitle.setTypeface(AndroidUtilities.bold());
        largeTitle.setPadding(dp(4), 0, dp(4), dp(14));
        content.addView(largeTitle);

        // 2. iOS Profile-Style Liquid Glass Hero Card
        LinearLayout heroCard = createGlassCard(context);
        heroCard.setOrientation(LinearLayout.HORIZONTAL);
        heroCard.setGravity(Gravity.CENTER_VERTICAL);
        heroCard.setPadding(dp(14), dp(14), dp(16), dp(14));

        FrameLayout logoBox = new FrameLayout(context);
        OnionIntroView logoView = new OnionIntroView(context);
        logoBox.addView(logoView, LayoutHelper.createFrame(76, 76, Gravity.CENTER));
        heroCard.addView(logoBox, LayoutHelper.createLinear(76, 76, 0, 0, 14, 0));

        LinearLayout heroText = new LinearLayout(context);
        heroText.setOrientation(LinearLayout.VERTICAL);

        TextView heroTitle = new TextView(context);
        heroTitle.setText("onionGram");
        heroTitle.setTextColor(IOS_TEXT_PRIMARY);
        heroTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        heroTitle.setTypeface(AndroidUtilities.bold());
        heroText.addView(heroTitle);

        TextView heroSub = new TextView(context);
        heroSub.setText("v4.0.0 • Liquid Glass • iOS 26");
        heroSub.setTextColor(IOS_TEXT_SECONDARY);
        heroSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        heroSub.setPadding(0, dp(2), 0, 0);
        heroText.addView(heroSub);

        heroCard.addView(heroText, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        heroCard.addView(makeChevron(context));
        heroCard.setOnClickListener(v -> presentFragment(new AboutPreferencesEntry()));
        content.addView(heroCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 18));

        // 3. iOS 26 Glass Segmented Control (Spark | Winter | Dark)
        content.addView(makeSectionHeader(context, "ТЕМА ИНТЕРФЕЙСА"));
        LinearLayout segTrack = new LinearLayout(context);
        segTrack.setOrientation(LinearLayout.HORIZONTAL);
        segTrack.setPadding(dp(4), dp(4), dp(4), dp(4));
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(dp(20));
        trackBg.setColor(0xB81C1C1E);
        trackBg.setStroke(dp(1), IOS_CARD_STROKE);
        segTrack.setBackground(trackBg);

        segSpark = makeSegment(context, "Spark");
        segWinter = makeSegment(context, "Winter");
        segDark = makeSegment(context, "AMOLED");

        segSpark.setOnClickListener(v -> {
            cfg.setSparkTheme(true);
            CherrygramAppearanceConfig.INSTANCE.setDrawSnowInActionBar(false);
            CherrygramAppearanceConfig.INSTANCE.setIosSections(true);
            CherrygramAppearanceConfig.INSTANCE.setGlareEffectsType(CherrygramAppearanceConfig.GLARE_EFFECTS_STROKE);
            applyNightThemeIfNeeded();
            SparkStarfieldView.syncWithTelegram(context);
            refreshStates(context);
            Toast.makeText(context, "Тема Spark • звёзды везде", Toast.LENGTH_SHORT).show();
        });
        segWinter.setOnClickListener(v -> {
            cfg.setWinterTheme(true);
            CherrygramAppearanceConfig.INSTANCE.setDrawSnowInActionBar(true);
            CherrygramAppearanceConfig.INSTANCE.setIosSections(true);
            CherrygramAppearanceConfig.INSTANCE.setGlareEffectsType(CherrygramAppearanceConfig.GLARE_EFFECTS_STROKE);
            applyNightThemeIfNeeded();
            SparkStarfieldView.syncWithTelegram(context);
            refreshStates(context);
            Toast.makeText(context, "Тема Winter • снегопад везде", Toast.LENGTH_SHORT).show();
        });
        segDark.setOnClickListener(v -> {
            cfg.setSparkTheme(false);
            cfg.setWinterTheme(false);
            cfg.setDarkMode(true);
            cfg.setAmoledMode(true);
            CherrygramAppearanceConfig.INSTANCE.setDrawSnowInActionBar(false);
            applyNightThemeIfNeeded();
            SparkStarfieldView.syncWithTelegram(context);
            refreshStates(context);
            Toast.makeText(context, "Чистый AMOLED", Toast.LENGTH_SHORT).show();
        });

        segTrack.addView(segSpark, LayoutHelper.createLinear(0, 34, 1f));
        segTrack.addView(segWinter, LayoutHelper.createLinear(0, 34, 1f));
        segTrack.addView(segDark, LayoutHelper.createLinear(0, 34, 1f));
        content.addView(segTrack, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 22));

        // 4. iOS Grouped Inset Card #1 — Quick Toggles (Real iOS Green Switches!)
        content.addView(makeSectionHeader(context, "БЫСТРЫЕ ПЕРЕКЛЮЧАТЕЛИ"));
        LinearLayout quickCard = createGlassCard(context);

        swGlass = new IosToggleView(context);
        quickCard.addView(makeToggleRow(context, IOS_BLUE, R.drawable.settings_palette_filled_solar, "Liquid Glass", swGlass, () -> {
            boolean next = !cfg.isLiquidGlass();
            cfg.setLiquidGlass(next);
            CherrygramAppearanceConfig.INSTANCE.setIosSections(next);
            CherrygramAppearanceConfig.INSTANCE.setGlareEffectsType(next
                    ? CherrygramAppearanceConfig.GLARE_EFFECTS_STROKE
                    : CherrygramAppearanceConfig.GLARE_EFFECTS_DISABLE);
            refreshStates(context);
        }));
        quickCard.addView(makeInsetDivider(context));

        swGhost = new IosToggleView(context);
        quickCard.addView(makeToggleRow(context, IOS_GREEN, R.drawable.settings_privacy_solar_filled, "Режим призрака", swGhost, () -> {
            cfg.setGhostModeEnabled(!cfg.isGhostModeEnabled());
            refreshStates(context);
        }));
        quickCard.addView(makeInsetDivider(context));

        swAntiDel = new IosToggleView(context);
        quickCard.addView(makeToggleRow(context, IOS_ORANGE, R.drawable.msg_delete, "Чтение удалённых", swAntiDel, () -> {
            cfg.setAntiDeleteEnabled(!cfg.isAntiDeleteEnabled());
            refreshStates(context);
        }));
        quickCard.addView(makeInsetDivider(context));

        swRouter = new IosToggleView(context);
        quickCard.addView(makeToggleRow(context, IOS_CYAN, R.drawable.settings_language, "onionRouter", swRouter, () -> {
            if (mtp.isRunning()) {
                mtp.stop(context.getApplicationContext());
                refreshStates(context);
                Toast.makeText(context, "onionRouter остановлен", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Запуск onionRouter...", Toast.LENGTH_SHORT).show();
                mtp.startAsync(context.getApplicationContext(), (ok, msg) -> AndroidUtilities.runOnUIThread(() -> {
                    refreshStates(context);
                    if (msg != null) Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                }));
            }
        }));
        content.addView(quickCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 22));

        // 5. iOS Grouped Inset Card #2 — Exact 6 Categories
        content.addView(makeSectionHeader(context, "КАТЕГОРИИ"));
        LinearLayout catCard = createGlassCard(context);

        catCard.addView(makeNavRow(context, IOS_BLUE, R.drawable.settings_filled_solar, "Основные", null,
                () -> presentFragment(new OnionGeneralPreferencesEntry())));
        catCard.addView(makeInsetDivider(context));

        valTheme = new TextView(context);
        catCard.addView(makeNavRow(context, IOS_INDIGO, R.drawable.settings_palette_filled_solar, "Внешний вид", valTheme,
                () -> presentFragment(new OnionThemesPreferencesEntry())));
        catCard.addView(makeInsetDivider(context));

        valRouter = new TextView(context);
        catCard.addView(makeNavRow(context, IOS_CYAN, R.drawable.settings_language, "onionRouter", valRouter,
                () -> presentFragment(new OnionRouterPreferencesEntry())));
        catCard.addView(makeInsetDivider(context));

        catCard.addView(makeNavRow(context, IOS_PURPLE, R.drawable.msg_stats, "Анализ funstat", null,
                () -> presentFragment(new OnionFunstatPreferencesEntry())));
        catCard.addView(makeInsetDivider(context));

        valPrivacy = new TextView(context);
        catCard.addView(makeNavRow(context, IOS_GREEN, R.drawable.settings_privacy_solar_filled, "Приватность", valPrivacy,
                () -> presentFragment(new OnionPrivacyPreferencesEntry())));
        catCard.addView(makeInsetDivider(context));

        TextView valVer = new TextView(context);
        valVer.setText("4.0.0");
        catCard.addView(makeNavRow(context, IOS_GRAY, R.drawable.settings_info_filled_solar, "О приложении", valVer,
                () -> presentFragment(new AboutPreferencesEntry())));

        content.addView(catCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        scroll.addView(content);
        root.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        // 6. Floating iOS 26 Liquid Glass Navigation Bar (Top Overlay)
        FrameLayout topBar = new FrameLayout(context);
        topBar.setPadding(dp(16), topInset + dp(8), dp(16), dp(8));

        FrameLayout backBtn = new FrameLayout(context);
        GradientDrawable backBg = new GradientDrawable();
        backBg.setShape(GradientDrawable.OVAL);
        backBg.setColor(0xA81C1C1E);
        backBg.setStroke(dp(1), 0x38FFFFFF);
        backBtn.setBackground(backBg);
        ImageView backIcon = new ImageView(context);
        Drawable arrow = ContextCompat.getDrawable(context, R.drawable.ic_ab_back);
        if (arrow != null) {
            arrow = arrow.mutate();
            arrow.setColorFilter(new PorterDuffColorFilter(IOS_TEXT_PRIMARY, PorterDuff.Mode.SRC_IN));
            backIcon.setImageDrawable(arrow);
        }
        backBtn.addView(backIcon, LayoutHelper.createFrame(22, 22, Gravity.CENTER));
        backBtn.setOnClickListener(v -> finishFragment());
        topBar.addView(backBtn, LayoutHelper.createFrame(40, 40, Gravity.LEFT | Gravity.CENTER_VERTICAL));

        TextView navPill = new TextView(context);
        navPill.setText("onionGram");
        navPill.setTextColor(IOS_TEXT_PRIMARY);
        navPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        navPill.setTypeface(AndroidUtilities.bold());
        navPill.setGravity(Gravity.CENTER);
        navPill.setPadding(dp(18), dp(8), dp(18), dp(8));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(dp(20));
        pillBg.setColor(0xA81C1C1E);
        pillBg.setStroke(dp(1), 0x38FFFFFF);
        navPill.setBackground(pillBg);
        topBar.addView(navPill, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, 40, Gravity.CENTER));

        root.addView(topBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        refreshStates(context);
        fragmentView = root;
        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            refreshStates(getContext());
        }
    }

    private void refreshStates(Context ctx) {
        OnionConfig cfg = OnionConfig.getInstance(ctx);
        OnionMtpEngine mtp = OnionMtpEngine.getInstance();

        styleSegment(segSpark, cfg.isSparkTheme());
        styleSegment(segWinter, cfg.isWinterTheme());
        styleSegment(segDark, !cfg.isSparkTheme() && !cfg.isWinterTheme());

        if (swGlass != null) swGlass.setChecked(cfg.isLiquidGlass());
        if (swGhost != null) swGhost.setChecked(cfg.isGhostModeEnabled());
        if (swAntiDel != null) swAntiDel.setChecked(cfg.isAntiDeleteEnabled());
        if (swRouter != null) swRouter.setChecked(mtp.isRunning());

        if (valTheme != null) {
            valTheme.setText(cfg.isWinterTheme() ? "Winter" : (cfg.isSparkTheme() ? "Spark" : "AMOLED"));
        }
        if (valRouter != null) {
            valRouter.setText(mtp.isRunning() ? "Активен" : "Выкл");
        }
        if (valPrivacy != null) {
            valPrivacy.setText(cfg.isGhostModeEnabled() ? "Призрак" : "Стандарт");
        }
    }

    private LinearLayout createGlassCard(Context ctx) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(20));
        bg.setColor(IOS_CARD_BG);
        bg.setStroke(dp(1), IOS_CARD_STROKE);
        card.setBackground(bg);
        card.setClipToOutline(true);
        return card;
    }

    private TextView makeSectionHeader(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(IOS_TEXT_SECONDARY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setLetterSpacing(0.04f);
        tv.setPadding(dp(14), 0, dp(14), dp(7));
        return tv;
    }

    private TextView makeSegment(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        return tv;
    }

    private void styleSegment(TextView tv, boolean active) {
        if (tv == null) return;
        if (active) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(16));
            bg.setColor(0x550A84FF);
            bg.setStroke(dp(1), 0x8060A5FA);
            tv.setBackground(bg);
            tv.setTextColor(0xFFFFFFFF);
        } else {
            tv.setBackground(null);
            tv.setTextColor(IOS_TEXT_SECONDARY);
        }
    }

    private View makeInsetDivider(Context ctx) {
        View v = new View(ctx);
        v.setBackgroundColor(IOS_DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.6f)));
        lp.leftMargin = dp(58);
        v.setLayoutParams(lp);
        return v;
    }

    private FrameLayout makeSquircleIcon(Context ctx, int bgColor, int iconRes) {
        FrameLayout box = new FrameLayout(ctx);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(8));
        bg.setColor(bgColor);
        box.setBackground(bg);

        ImageView iv = new ImageView(ctx);
        Drawable d = ContextCompat.getDrawable(ctx, iconRes);
        if (d != null) {
            d = d.mutate();
            d.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN));
            iv.setImageDrawable(d);
        }
        box.addView(iv, LayoutHelper.createFrame(18, 18, Gravity.CENTER));
        return box;
    }

    private TextView makeChevron(Context ctx) {
        TextView tv = new TextView(ctx);
        tv.setText("›");
        tv.setTextColor(0xFF5A5A5E);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tv.setPadding(dp(8), 0, 0, dp(2));
        return tv;
    }

    private LinearLayout makeNavRow(Context ctx, int iconBg, int iconRes, String title, TextView valueTv, Runnable onClick) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(Theme.createSelectorDrawable(0x18FFFFFF, Theme.RIPPLE_MASK_ALL));

        row.addView(makeSquircleIcon(ctx, iconBg, iconRes), LayoutHelper.createLinear(30, 30, 0, 0, 14, 0));

        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextColor(IOS_TEXT_PRIMARY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setSingleLine(true);
        row.addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        if (valueTv != null) {
            valueTv.setTextColor(IOS_TEXT_SECONDARY);
            valueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            valueTv.setSingleLine(true);
            row.addView(valueTv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 8, 0, 0, 0));
        }

        row.addView(makeChevron(ctx));
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private LinearLayout makeToggleRow(Context ctx, int iconBg, int iconRes, String title, IosToggleView toggle, Runnable onClick) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(11), dp(14), dp(11));
        row.setBackground(Theme.createSelectorDrawable(0x18FFFFFF, Theme.RIPPLE_MASK_ALL));

        row.addView(makeSquircleIcon(ctx, iconBg, iconRes), LayoutHelper.createLinear(30, 30, 0, 0, 14, 0));

        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextColor(IOS_TEXT_PRIMARY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setSingleLine(true);
        row.addView(tv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        row.addView(toggle, LayoutHelper.createLinear(50, 30));
        row.setOnClickListener(v -> onClick.run());
        return row;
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

    private static int dp(float v) {
        return AndroidUtilities.dp(v);
    }

    /** Authentic Apple iOS #30D158 green pill toggle switch. */
    private static final class IosToggleView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean checked = false;

        IosToggleView(Context ctx) {
            super(ctx);
            thumbPaint.setColor(Color.WHITE);
        }

        void setChecked(boolean v) {
            if (checked != v) {
                checked = v;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float r = h * 0.5f;
            rect.set(0, 0, w, h);
            trackPaint.setColor(checked ? IOS_GREEN : 0xFF39393D);
            canvas.drawRoundRect(rect, r, r, trackPaint);

            float pad = dp(2.2f);
            float thumbR = r - pad;
            float cx = checked ? (w - pad - thumbR) : (pad + thumbR);
            canvas.drawCircle(cx, r, thumbR, thumbPaint);
        }
    }
}
