/**
 * This is the source code of Cherrygram for Android.
 *
 * We do not and cannot prevent the use of our code,
 * but be respectful and credit the original author.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 *
 * Licensed under the GNU GPL v. 3 or later, with the additional terms
 * in ADDITIONAL_TERMS.md at the root of the repository.
 */

package uz.unnarsx.cherrygram.preferences;

import static org.telegram.messenger.LocaleController.getString;

import static uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.applyProSpan;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.ActionBarMenuSubItem;
import org.telegram.ui.ActionBar.SimpleActionBarMenu;
import org.telegram.ui.ActionBar.SimpleActionBarMenuItem;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Cells.SettingsSearchCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.ProfileActivity;
import org.telegram.ui.SettingsActivity;

import java.util.ArrayList;

import kotlin.Pair;
import uz.unnarsx.cherrygram.chats.CGChatMenuInjector;
import uz.unnarsx.cherrygram.core.configs.CherrygramFirebaseConfig;
import uz.unnarsx.cherrygram.core.firebase.crashlytics.Crashlytics;
import uz.unnarsx.cherrygram.core.firebase.FirebaseAnalyticsHelper;
import uz.unnarsx.cherrygram.core.helpers.AppRestartHelper;
import uz.unnarsx.cherrygram.core.helpers.DeeplinkHelper;
import uz.unnarsx.cherrygram.core.configs.backup.BackupHelper;
import uz.unnarsx.cherrygram.preferences.helpers.TelegramSettingsHelper;

public class CGPreferencesEntry extends BaseCGPreferencesEntry {

    private final int generalRow = 1;
    private final int appearanceRow = 2;
    private final int chatsRow = 3;
    private final int cameraRow = 4;
    private final int experimentalRow = 5;
    private final int privacyRow = 6;
    private final int aboutRow = 7;

    private final int supportRow = 8;
    private final int proxyRow = 9;

    private final int alternativeSupportRow = 10;
    private final int onionRouterRow = 11;
    private final int onionFunstatRow = 12;
    private final int onionHostRow = 13;
    private final int onionThemesRow = 14;
    private final int onionPrivacyRow = 15;
    private final int onionHeroRow = 16;

    private android.widget.LinearLayout onionHeroView;

    private static final int MENU_EXPORT = 1;
    private static final int MENU_IMPORT = 2;
    private static final int MENU_RESET = 3;
    private static final int MENU_COPY_REPORT = 4;
    private static final int MENU_RESTART = 5;

    private ProfileActivity.SearchAdapter search;
    private boolean searchActive;

    @Override
    protected CharSequence getTitle() {
        FirebaseAnalyticsHelper.INSTANCE.trackEventWithEmptyBundle("main_preferences_screen");
        return getString(R.string.CGP_AdvancedSettings);
    }

    @Override
    protected String getKey() {
        return DeeplinkHelper.DeepLinksRepo.CG_Settings;
    }

    @Override
    public View createView(Context context) {
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == MENU_EXPORT) {
                    BackupHelper.INSTANCE.backupSettings(CGPreferencesEntry.this);
                } else if (id == MENU_IMPORT) {
                    BackupHelper.INSTANCE.importSettings(CGPreferencesEntry.this);
                } else if (id == MENU_RESET) {
                    BackupHelper.INSTANCE.resetSettings(CGPreferencesEntry.this);
                } else if (id == MENU_COPY_REPORT) {
                    AndroidUtilities.addToClipboard(Crashlytics.getReportMessage() + "\n\n#bug");
                    BulletinFactory.of(CGPreferencesEntry.this).createErrorBulletin(getString(R.string.CG_ReportDetailsCopied))
                            .setDuration(Bulletin.DURATION_SHORT)
                            .show();
                } else if (id == MENU_RESTART) {
                    AppRestartHelper.restartApp(getContext());
                }
            }
        });

        final SimpleActionBarMenu menu = simpleActionBar.createMenu();

        search = new ProfileActivity.SearchAdapter(this, context) {
            @Override
            public void notifyDataSetChanged() {
                updateRows(true);
            }
        };
        search.loadFaqWebPage();
        searchItem = menu.addItem(0, R.drawable.outline_header_search, getResourceProvider()).setIsSearchField(true).setActionBarMenuItemSearchListener(new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
            @Override
            public void onSearchExpand() {
                searchActive = true;
                search.search("");
                updateActionBarVisible();
                updateRows(false);
            }

            @Override
            public void onSearchCollapse() {
                searchActive = false;
                search.search("");
                updateActionBarVisible();
                updateRows(false);
            }

            @Override
            public void onTextChanged(EditText editText) {
                search.search(editText.getText().toString());
            }
        });
        searchItem.setSearchFieldHint(getString(R.string.Search));

        final SimpleActionBarMenuItem otherItem = menu.addItem(0, R.drawable.ic_ab_other);
        otherItem.setContentDescription(getString(R.string.AccDescrMoreOptions));
        otherItem.addSubItem(MENU_EXPORT, R.drawable.msg_shareout_solar, getString(R.string.CG_ExportSettings));
        otherItem.addSubItem(MENU_IMPORT, R.drawable.msg_photo_settings_solar, getString(R.string.CG_ImportSettings));
        otherItem.addColoredGap();
        final ActionBarMenuSubItem resetItem = otherItem.addSubItem(MENU_RESET, R.drawable.msg_reset_solar, getString(R.string.CG_ResetSettings));
        final int red = getThemedColor(Theme.key_text_RedRegular);
        resetItem.setColors(red, red);
        resetItem.setSelectorColor(Theme.multAlpha(red, .12f));
        otherItem.addSpaceGap();
        otherItem.addSubItem(MENU_COPY_REPORT, R.drawable.bug_solar, getString(R.string.CG_CopyReportDetails));
        otherItem.addColoredGap();
        otherItem.addSubItem(MENU_RESTART, R.drawable.msg_retry_solar, getString(R.string.CG_Restart));

        onionHeroView = buildOnionHeroHeader(context);
        return super.createView(context);
    }

    private android.widget.LinearLayout buildOnionHeroHeader(Context context) {
        android.widget.LinearLayout root = new android.widget.LinearLayout(context);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        root.setPadding(0, AndroidUtilities.dp(8), 0, AndroidUtilities.dp(12));

        android.widget.FrameLayout animHolder = new android.widget.FrameLayout(context);
        com.oniongram.ui.OnionIntroView.attach(animHolder);
        root.addView(animHolder, org.telegram.ui.Components.LayoutHelper.createLinear(240, 175, android.view.Gravity.CENTER_HORIZONTAL));

        android.widget.TextView title = new android.widget.TextView(context);
        title.setText("onionGram");
        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 24);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        root.addView(title, org.telegram.ui.Components.LayoutHelper.createLinear(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER_HORIZONTAL, 0, 2, 0, 4));

        android.widget.TextView badge = new android.widget.TextView(context);
        badge.setText("4.0.0 • Liquid Glass");
        badge.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        badge.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteGrayText));
        badge.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(4), AndroidUtilities.dp(12), AndroidUtilities.dp(4));
        badge.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12),
                androidx.core.graphics.ColorUtils.setAlphaComponent(getThemedColor(Theme.key_windowBackgroundWhiteBlackText), 0x16)));
        root.addView(badge, org.telegram.ui.Components.LayoutHelper.createLinear(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER_HORIZONTAL, 0, 2, 0, 4));

        return root;
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (searchActive) {
            search.fillItems(items);
            return;
        }

        if (onionHeroView != null) {
            UItem hero = UItem.asFullyCustom(onionHeroView);
            hero.id = onionHeroRow;
            items.add(hero);
        }

        items.add(UItem.asHeader("onionGram • Все модули"));
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        onionThemesRow,
                        IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom,
                        R.drawable.settings_palette_filled_solar,
                        "Темы и Liquid Glass"
                )
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        onionPrivacyRow,
                        IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom,
                        R.drawable.settings_privacy_solar_filled,
                        "Приватность и Призрак"
                )
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        onionRouterRow,
                        IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom,
                        R.drawable.settings_language,
                        "onionRouter"
                )
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        onionFunstatRow,
                        IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom,
                        R.drawable.msg_stats,
                        "Анализ аккаунта (Funstat)"
                )
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        onionHostRow,
                        IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom,
                        R.drawable.msg_bots,
                        "onionHost"
                )
        );
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Настройки клиента"));
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        generalRow,
                        IconBackgroundColors.ORANGE_DEEP.bottom, IconBackgroundColors.RED.bottom,
                        R.drawable.settings_filled_solar,
                        getString(R.string.AP_Header_General)
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_General)
        );
        Pair<Integer, Integer> colors = TelegramSettingsHelper.Helper.INSTANCE.getProfileButtonColor(getUserConfig().getCurrentUser(), true);
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        appearanceRow,
                        Theme.isCurrentThemeDay() ? colors.getSecond() : colors.getFirst(),
                        Theme.isCurrentThemeDay() ? colors.getFirst() : colors.getSecond(),
                        R.drawable.settings_palette_filled_solar,
                        getString(R.string.AP_Header_Appearance)
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Appearance)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        chatsRow, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom,
                        R.drawable.settings_chats_filled_solar,
                        getString(R.string.FilterChats)
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Chats)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        cameraRow,
                        0xFFE54C7F, 0xFFA33156,
                        R.drawable.settings_camera_filled_solar,
                        getString(R.string.CP_Category_Camera)
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Camera)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        experimentalRow,
                        IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom,
                        R.drawable.settings_tube_filled_solar,
                        getString(R.string.EP_Category_Experimental)
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Experimental)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        aboutRow,
                        0xFF3A82F6, 0xFF1D4ED8,
                        R.drawable.settings_info_filled_solar,
                        getString(R.string.CGP_Header_About)
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_About)
        );
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.instanceOf(SettingsSearchCell.Factory.class)) {
            if (item.object instanceof ProfileActivity.SearchAdapter.SearchResult result) {
                result.open(getParentLayout());
            } else if (item.object instanceof MessagesController.FaqSearchResult result) {
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.openArticle, search.faqWebPage, result.url);
            }
            if (item.object != null) {
                search.addRecent(item.object);
            }
            return;
        }

        if (item.id == onionThemesRow) {
            presentFragment(new com.oniongram.ui.OnionThemesPreferencesEntry());
        } else if (item.id == onionPrivacyRow) {
            presentFragment(new com.oniongram.ui.OnionPrivacyPreferencesEntry());
        } else if (item.id == onionRouterRow) {
            presentFragment(new com.oniongram.ui.OnionRouterPreferencesEntry());
        } else if (item.id == onionFunstatRow) {
            presentFragment(new com.oniongram.ui.OnionFunstatPreferencesEntry());
        } else if (item.id == onionHostRow) {
            if (getParentActivity() != null) {
                getParentActivity().startActivity(new android.content.Intent(getParentActivity(), com.oniongram.ui.OnionHostActivity.class));
            }
        } else if (item.id == generalRow) {
            CherrygramPreferencesNavigator.INSTANCE.createGeneral(this);
        } else if (item.id == appearanceRow) {
            CherrygramPreferencesNavigator.INSTANCE.createAppearance(this);
        } else if (item.id == chatsRow) {
            CherrygramPreferencesNavigator.INSTANCE.createChats(this);
        } else if (item.id == cameraRow) {
            CherrygramPreferencesNavigator.INSTANCE.createCamera(this);
        } else if (item.id == experimentalRow) {
            CherrygramPreferencesNavigator.INSTANCE.createExperimental(this);
        } else if (item.id == privacyRow) {
            CherrygramPreferencesNavigator.INSTANCE.createPrivacy(this);
        } else if (item.id == aboutRow) {
            CherrygramPreferencesNavigator.INSTANCE.createAbout(this);
        } else if (item.id == supportRow) {
            CherrygramPreferencesNavigator.INSTANCE.createDonate(this);
        } else if (item.id == proxyRow) {
            Browser.openUrl(getContext(), CherrygramFirebaseConfig.INSTANCE.getProxyURL());
        } else if (item.id == alternativeSupportRow) {
            CherrygramPreferencesNavigator.INSTANCE.createAlternativeSupport(this);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        String link = null;
        if (item.instanceOf(SettingsSearchCell.Factory.class)) {
            if (item.object instanceof ProfileActivity.SearchAdapter.SearchResult result) {
                link = result.link;
            } else if (item.object instanceof MessagesController.FaqSearchResult result) {
                link = result.url;
            }
        }
        if (!TextUtils.isEmpty(link)) {
            final String finalLink = link;
            ItemOptions.makeOptions(this, view)
                    .setScrimViewBackground(listView.getClipBackground(view))
                    .add(R.drawable.msg_copy, getString(R.string.CopyLink), () -> {
                        AndroidUtilities.addToClipboard(finalLink);
                        BulletinFactory.of(this).createCopyLinkBulletin().show();
                    })
                    .setMinWidth(190)
                    .show();
            return true;
        }
        return false;
    }

}