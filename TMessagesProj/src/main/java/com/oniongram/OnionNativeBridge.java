package com.oniongram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.ui.LaunchActivity;
import org.telegram.utils.proxy.ProxySettings;

/**
 * Direct native bridge into Telegram 13.4.6 / Cherrygram APIs (zero reflection, zero AyuGram stubs).
 */
public final class OnionNativeBridge {

    private OnionNativeBridge() {}

    public static void applyMtpProxy(Context ctx, String host, int port, String secret) {
        if (host == null || host.trim().isEmpty() || port <= 0) return;
        final String cleanHost = host.trim();
        final String cleanSecret = secret == null ? "" : secret.trim();
        final Runnable task = () -> {
            try {
                ProxySettings settings = ProxySettings.builder()
                        .setType(cleanSecret.isEmpty() ? ProxySettings.Type.SOCKS5 : ProxySettings.Type.MTPROTO)
                        .setAddress(cleanHost)
                        .setPort(port)
                        .setSecret(cleanSecret)
                        .build();
                SharedConfig.ProxyInfo info = SharedConfig.addProxy(new SharedConfig.ProxyInfo(settings));
                SharedConfig.currentProxy = info;
                SharedPreferences prefs = MessagesController.getGlobalMainSettings();
                if (prefs != null) {
                    prefs.edit()
                            .putBoolean("proxy_enabled", true)
                            .putString("proxy_ip", cleanHost)
                            .putInt("proxy_port", port)
                            .putString("proxy_secret", cleanSecret)
                            .putString("proxy_user", "")
                            .putString("proxy_pass", "")
                            .apply();
                }
                SharedConfig.saveProxyList();
                ConnectionsManager.setProxySettings(true, settings);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
            } catch (Throwable ignored) {}
        };
        AndroidUtilities.runOnUIThread(task);
    }

    public static void disableProxy(Context ctx) {
        AndroidUtilities.runOnUIThread(() -> {
            try {
                SharedPreferences prefs = MessagesController.getGlobalMainSettings();
                if (prefs != null) {
                    prefs.edit().putBoolean("proxy_enabled", false).apply();
                }
                ConnectionsManager.setProxySettings(false, ProxySettings.EMPTY);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
            } catch (Throwable ignored) {}
        });
    }

    public static void openUrl(Context ctx, String url) {
        if (url == null || url.trim().isEmpty()) return;
        Context target = ctx;
        if (!(target instanceof Activity) && LaunchActivity.instance != null) {
            target = LaunchActivity.instance;
        }
        if (target == null) {
            target = ApplicationLoader.applicationContext;
        }
        if (target != null) {
            Browser.openUrl(target, url.trim());
        }
    }
}
