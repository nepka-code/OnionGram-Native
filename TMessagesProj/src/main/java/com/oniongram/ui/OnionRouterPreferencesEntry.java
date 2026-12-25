package com.oniongram.ui;

import android.content.Context;
import android.view.View;

import com.oniongram.OnionConfig;
import com.oniongram.OnionNativeBridge;
import com.oniongram.net.OnionMtpEngine;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import uz.unnarsx.cherrygram.preferences.BaseCGPreferencesEntry;

/**
 * Native onionRouter screen inside Cherrygram's Liquid Glass SimpleActionBar architecture.
 */
public class OnionRouterPreferencesEntry extends BaseCGPreferencesEntry {

    private static final int ID_TOGGLE = 1;
    private static final int ID_RESTART = 2;
    private static final int ID_PING = 3;
    private static final int ID_BENCH = 4;
    private static final int ID_SWITCH_NODE = 5;
    private static final int ID_APPLY = 6;
    private static final int ID_DPI_BYPASS = 7;
    private static final int ID_AUTO_NET = 8;
    private static final int ID_WHITELIST = 9;
    private static final int ID_STATUS_INFO = 10;

    @Override
    protected CharSequence getTitle() {
        return "onionRouter";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        OnionConfig cfg = OnionConfig.getInstance(ctx);
        OnionMtpEngine mtp = OnionMtpEngine.getInstance();

        boolean running = mtp.isRunning();
        OnionMtpEngine.Node active = mtp.getActiveNode();
        String statusVal = running
                ? (active != null ? (active.pingMs + " мс") : "Активен")
                : (mtp.isStarting() ? "Запуск..." : "Выкл");

        items.add(UItem.asHeader("Состояние"));
        items.add(UItem.asButton(ID_STATUS_INFO, "Статус маршрутизатора", statusVal));
        items.add(UItem.asButton(ID_TOGGLE, running ? "Остановить onionRouter" : "Запустить onionRouter",
                running ? ("127.0.0.1:" + mtp.getLocalPort()) : ""));
        items.add(UItem.asButton(ID_RESTART, "Перезапустить мост"));
        items.add(UItem.asShadow(mtp.getStatusText()));

        items.add(UItem.asHeader("Проверка и узлы"));
        items.add(UItem.asButton(ID_PING, "Реальная проверка пинга", active != null ? (active.pingMs + " мс") : ""));
        items.add(UItem.asButton(ID_BENCH, "Тест всех узлов пула", String.valueOf(mtp.getPoolSize())));
        items.add(UItem.asButton(ID_SWITCH_NODE, "Сменить рабочий узел"));
        items.add(UItem.asButton(ID_APPLY, "Применить прокси в onionGram"));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader("Обход блокировок"));
        items.add(UItem.asCheck(ID_DPI_BYPASS, "Обход DPI-фильтрации",
                "Фрагментация TLS-пакетов", false).setChecked(cfg.isDpiBypassEnabled()));
        items.add(UItem.asCheck(ID_AUTO_NET, "Автопереключение Wi-Fi ↔ 4G",
                "Автоматический перезапуск при смене сети", false).setChecked(cfg.isRouterNetAutoSwitch()));
        items.add(UItem.asCheck(ID_WHITELIST, "Режим белых списков",
                "Использовать маскировку SNI для строгих сетей", false).setChecked(cfg.isRouterWhitelistMode()));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        Context ctx = getParentActivity();
        if (ctx == null) ctx = getContext();
        if (ctx == null) return;
        final OnionConfig cfg = OnionConfig.getInstance(ctx);
        final OnionMtpEngine mtp = OnionMtpEngine.getInstance();
        final Context app = ctx.getApplicationContext();

        switch (item.id) {
            case ID_TOGGLE:
                if (mtp.isRunning()) {
                    mtp.stop(app);
                    showToast("onionRouter остановлен");
                    updateRows(true);
                } else {
                    showToast("Запуск onionRouter...");
                    mtp.startAsync(app, (ok, msg) -> AndroidUtilities.runOnUIThread(() -> {
                        showToast(msg);
                        updateRows(true);
                    }));
                }
                break;
            case ID_RESTART:
                showToast("Перезапуск onionRouter...");
                mtp.restartAsync(app, (ok, msg) -> AndroidUtilities.runOnUIThread(() -> {
                    showToast(msg);
                    updateRows(true);
                }));
                break;
            case ID_PING:
                showToast("Проверка пинга...");
                mtp.realPingCheckAsync(app, result -> AndroidUtilities.runOnUIThread(() -> {
                    showToast(result != null ? result.summary : "Ошибка проверки");
                    updateRows(true);
                }));
                break;
            case ID_BENCH:
                showToast("Тестирование узлов...");
                mtp.benchmarkPoolAsync(app, (ok, msg) -> AndroidUtilities.runOnUIThread(() -> {
                    showToast(msg);
                    updateRows(true);
                }));
                break;
            case ID_SWITCH_NODE:
                mtp.switchNodeAsync(app, (ok, msg) -> AndroidUtilities.runOnUIThread(() -> {
                    showToast(msg);
                    updateRows(true);
                }));
                break;
            case ID_APPLY: {
                OnionMtpEngine.Node n = mtp.getActiveNode();
                if (!mtp.isRunning() || n == null) {
                    showToast("Сначала запустите onionRouter");
                } else {
                    OnionNativeBridge.applyMtpProxy(app, "127.0.0.1", mtp.getLocalPort(), n.secret);
                    showToast("Прокси 127.0.0.1:" + mtp.getLocalPort() + " применён");
                }
                break;
            }
            case ID_DPI_BYPASS:
                cfg.setDpiBypassEnabled(!cfg.isDpiBypassEnabled());
                updateRows(true);
                break;
            case ID_AUTO_NET:
                cfg.setRouterNetAutoSwitch(!cfg.isRouterNetAutoSwitch());
                updateRows(true);
                break;
            case ID_WHITELIST:
                cfg.setRouterWhitelistMode(!cfg.isRouterWhitelistMode());
                updateRows(true);
                break;
            case ID_STATUS_INFO:
                showToast(mtp.getStatusText());
                break;
        }
    }

    private void showToast(String msg) {
        if (msg == null || msg.isEmpty()) return;
        try {
            BulletinFactory.of(this).createSimpleBulletin(0, msg).show();
        } catch (Throwable ignored) {}
    }
}
