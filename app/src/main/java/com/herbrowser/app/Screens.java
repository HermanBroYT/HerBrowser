package com.herbrowser.app;

import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.text.InputType;

import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;
import org.json.JSONObject;
import org.json.JSONArray;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.DownloadManager;
import android.app.PendingIntent;
import android.content.pm.PackageInstaller;
import android.app.admin.DevicePolicyManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.animation.DecelerateInterpolator;
import android.view.View;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.MimeTypeMap;
import android.webkit.URLUtil;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

abstract class Screens extends Base {

    static final String APK_MIME = "application/vnd.android.package-archive";

    Dialog themeDlg, settingsDlg;

    // ---------------------------------------------------------------- Настройки (на весь экран)

    void showSettings(boolean animate) {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(12), dp(16), dp(22));
        // Компактная праздничная шапка раздела настроек.
        LinearLayout settingsHero = new LinearLayout(this);
        settingsHero.setGravity(Gravity.CENTER_VERTICAL);
        settingsHero.setPadding(dp(12), dp(10), dp(14), dp(10));
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                dark ? new int[]{0xFF3B176B, 0xFF21163D} : new int[]{0xFF8C35D8, 0xFF5420A8});
        heroBg.setCornerRadius(dp(24));
        settingsHero.setBackground(heroBg);
        ImageView heroIcon = new ImageView(this);
        heroIcon.setImageResource(R.drawable.herbrowser_festive_icon);
        heroIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        settingsHero.addView(heroIcon, new LinearLayout.LayoutParams(dp(58), dp(58)));
        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        heroText.setPadding(dp(12), 0, 0, 0);
        TextView heroTitle = tv("HerBrowser 1.8.9", 18, Color.WHITE);
        heroTitle.setTypeface(null, Typeface.BOLD);
        heroText.addView(heroTitle);
        heroText.addView(tv("Новогоднее оформление и настройки", 12, 0xFFE9D9FF));
        settingsHero.addView(heroText, new LinearLayout.LayoutParams(0, WRAP, 1f));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        heroLp.bottomMargin = dp(14);
        body.addView(settingsHero, heroLp);

        String[] g = {"\uD83C\uDFA8", "\uD83E\uDDED", "\uD83D\uDCBE", "\uD83D\uDD14", "\uD83D\uDD0B", "\u26C5", "\uD83D\uDD12", "\uD83C\uDF10", "\u2139"};
        String[] n = {"Оформление", "Навигация", "Память", "Уведомления сайтов", "Экономия аккумулятора", "Погода", "Безопасность", "Язык", "О приложении"};
        String[] ds = {"Тема и свои цвета", "Панель, кнопки и быстрые действия", "Кэш и сохранённые данные",
                "Сайты и мессенджеры", "Включать при низком заряде",
                "Яндекс.Погода слева вверху",
                "Родительский контроль, защита, установки",
                "Русский и English (United States)", "Версия и сведения"};
        final Runnable[] acts = {() -> showThemeScreen(true), () -> showNavigationSettings(), () -> showMemoryScreen(),
                () -> showNotifScreen(), () -> showSaverScreen(), () -> showWeatherSettings(),
                () -> showSecurityScreen(), () -> showLanguageSettings(), () -> showAboutScreen()};
        for (int i = 0; i < n.length; i++) {
            final int idx = i;
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(MATCH, WRAP);
            rowLp.bottomMargin = dp(10);
            body.addView(menuRow(g[i], n[i], ds[i], v -> acts[idx].run()), rowLp);
        }
        settingsDlg = screen("Настройки", body, animate);
    }

    /** Настройки нижней панели навигации. */
    void showNavigationSettings() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(12), dp(16), dp(22));
        body.addView(secRow("↔", "Кнопка «Вперёд»",
                "Выбрать действие для кнопки навигации", "›",
                v -> editNavigationAction("forward")));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(10);
        body.addView(secRow("⌕", "Кнопка поиска",
                "Настроить быстрое действие кнопки поиска", "›",
                v -> editNavigationAction("search")), lp);
        TextView hint = tv("Подсказка: удерживайте кнопку «Вперёд» или «Поиск» на панели, чтобы быстро изменить её действие.", 13, sub);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(MATCH, WRAP);
        hp.topMargin = dp(16);
        body.addView(hint, hp);
        screen("Навигация", body, true);
    }

    void editNavigationAction(String key) {
        final String[] choices = key.equals("forward")
                ? new String[]{"Стандартное действие: Вперёд", "Открыть поиск"}
                : new String[]{"Стандартное действие: Поиск", "Перейти вперёд"};
        int selected = "alternate".equals(store.getStr("nav_" + key, "default")) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle(key.equals("forward") ? "Кнопка «Вперёд»" : "Кнопка «Поиск»")
                .setSingleChoiceItems(choices, selected, (dialog, which) -> {
                    store.setStr("nav_" + key, which == 0 ? "default" : "alternate");
                    toast("Настройка сохранена");
                    dialog.dismiss();
                })
                .setNegativeButton(tr("Отмена"), null)
                .show();
    }

    /** Выбор языка с фирменным подтверждением и перезапуском приложения. */
    void showLanguageSettings() {
        final String[] values = {"ru", "en-US"};
        final String[] labels = {"🇷🇺  Русский", "🇺🇸  English (United States)"};
        String current = store.getStr("app_language", "ru");
        int selected = "en-US".equals(current) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle(tr("🌐  Язык HerBrowser"))
                .setSingleChoiceItems(labels, selected, (dialog, which) -> {
                    dialog.dismiss();
                    String chosen = values[which];
                    if (chosen.equals(current)) return;
                    modernDialog("🌐", "Изменить язык?",
                            "Вы точно хотите, чтобы язык изменился?\nHerBrowser перезапустится и применит выбранный язык.",
                            null, "Да", () -> {
                                store.setStr("app_language", chosen);
                                Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
                                if (launch != null) {
                                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(launch);
                                }
                                finish();
                            }, "Нет", () -> showLanguageSettings());
                })
                .setNegativeButton(tr("Отмена"), null)
                .show();
    }

    /** Применяет выбранную палитру сразу ко всему приложению, не дожидаясь закрытия настроек. */
    void recolor() {
        View decor = getWindow().getDecorView();
        decor.animate().alpha(0.72f).setDuration(ms(100)).withEndAction(() -> {
            applyTheme();
            // Пересоздаём основное содержимое, чтобы фон, карточки, панели и текст
            // одновременно перешли на выбранную палитру.
            reloadMainUi();
            decor.animate().alpha(1f).setDuration(ms(240))
                    .setInterpolator(new DecelerateInterpolator()).start();
            showThemeScreen(false);
        }).start();
    }

    /** Нажали «назад» в «Оформлении»: обновляем всё приложение сразу. */
    void onThemeClosed() {
        if (isFinishing()) return;
        applyTheme();
        reloadMainUi();
        if (settingsDlg != null && settingsDlg.isShowing()) {
            settingsDlg.dismiss();
            showSettings(false);
        }
    }

    void showThemeScreen(boolean animate) {
        if (themeDlg != null) {
            themeDlg.setOnDismissListener(null);
            themeDlg.dismiss();
        }
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(24));

        TextView t0 = tv("Режим", 16, text);
        t0.setTypeface(null, Typeface.BOLD);
        body.addView(t0);
        LinearLayout chips = new LinearLayout(this);
        final String[] vals = {"light", "dark", "system"};
        String[] labs = {"Светлая", "Тёмная", "Системная"};
        String mode = store.getStr("theme", "light");
        boolean customBg = customColor("c_bg") != null;
        for (int i = 0; i < 3; i++) {
            final String val = vals[i];
            boolean sel = val.equals(mode) && !customBg;
            LinearLayout chip = new LinearLayout(this);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setBackground(box(sel ? brand : card, 20));
            chip.setPadding(dp(13), dp(10), dp(14), dp(10));
            View indicator = new View(this);
            GradientDrawable indicatorBg = new GradientDrawable();
            indicatorBg.setShape(GradientDrawable.OVAL);
            indicatorBg.setColor(sel ? Color.WHITE : Color.TRANSPARENT);
            indicatorBg.setStroke(dp(2), sel ? Color.WHITE : sub);
            indicator.setBackground(indicatorBg);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(12), dp(12));
            dotLp.rightMargin = dp(8);
            chip.addView(indicator, dotLp);
            TextView label = tv(labs[i], 14, sel ? Color.WHITE : text);
            chip.addView(label, new LinearLayout.LayoutParams(WRAP, WRAP));
            rip(chip, 20);
            press(chip);
            if (sel) {
                indicator.setScaleX(0.35f);
                indicator.setScaleY(0.35f);
                indicator.animate().scaleX(1f).scaleY(1f).setDuration(ms(240))
                        .setInterpolator(new DecelerateInterpolator()).start();
            }
            chip.setOnClickListener(v -> {
                if (val.equals(store.getStr("theme", "light")) && store.getStr("c_bg", "").isEmpty()) return;
                indicator.animate().scaleX(0.1f).scaleY(0.1f).alpha(0f).setDuration(ms(120))
                        .withEndAction(() -> {
                            store.setStr("theme", val);
                            store.setStr("c_bg", "");
                            recolor();
                        }).start();
            });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(WRAP, WRAP);
            cp.topMargin = dp(10);
            cp.rightMargin = dp(8);
            chips.addView(chip, cp);
        }
        body.addView(chips);

        body.addView(colorSection("Основной цвет", "c_accent", ACCENTS));
        body.addView(colorSection("Цвет фона", "c_bg", BGS));
        body.addView(bigButton("Сбросить цвета", () -> {
            store.setStr("c_accent", "");
            store.setStr("c_bg", "");
            store.setStr("theme", "light");
            recolor();
        }));
        themeDlg = screen("Оформление", body, animate);
        themeDlg.setOnDismissListener(dd -> onThemeClosed());
    }

    static final int[] SW = {0xFFE53030, 0xFFFF8F0A, 0xFFFFDC1A, 0xFF2FB344, 0xFF12B5D4, 0xFF1E6FE8,
            0xFF8A2BE2, 0xFFF0508F, 0xFFF783B0, 0xFF7F4A2F, 0xFF9AA0AA, 0xFF0D0D0D,
            0xFFF4F4F6, 0xFFB388F5, 0xFF5252B8, 0xFF74A3F5, 0xFF80D0B0, 0xFFE5CDB8};
    static final String[] SW_NAMES = {"Красный", "Оранжевый", "Жёлтый", "Зелёный", "Бирюзовый", "Синий",
            "Фиолетовый", "Розовый", "Светло-розовый", "Коричневый", "Серый", "Чёрный",
            "Белый", "Сиреневый", "Индиго", "Голубой", "Мятный", "Бежевый"};

    String colorName(int c) {
        int best = 0;
        long bd = Long.MAX_VALUE;
        for (int i = 0; i < SW.length; i++) {
            long dr = Color.red(c) - Color.red(SW[i]);
            long dg = Color.green(c) - Color.green(SW[i]);
            long db = Color.blue(c) - Color.blue(SW[i]);
            long dist = dr * dr * 3 + dg * dg * 4 + db * db * 2;
            if (dist < bd) {
                bd = dist;
                best = i;
            }
        }
        return SW_NAMES[best];
    }

    String hexOf(int c) {
        return String.format("#%06X", c & 0xFFFFFF);
    }

    /** Цветовой круг: оттенок по углу, насыщенность по расстоянию от центра. */
    static class ColorWheel extends View {
        interface Listener {
            void onColor(int color);
        }

        final Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint dim = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        float hue = 270f, sat = 1f, val = 1f, cx, cy, r;
        Listener listener;

        ColorWheel(Context c) {
            super(c);
            float d = c.getResources().getDisplayMetrics().density;
            ring.setStyle(Paint.Style.STROKE);
            ring.setColor(Color.WHITE);
            ring.setStrokeWidth(3f * d);
            dot.setStyle(Paint.Style.FILL);
        }

        int color() {
            return Color.HSVToColor(new float[]{hue, sat, val});
        }

        void setColor(int c) {
            float[] h = new float[3];
            Color.colorToHSV(c, h);
            hue = h[0];
            sat = h[1];
            val = h[2];
            invalidate();
        }

        void setVal(float v) {
            val = v;
            invalidate();
            if (listener != null) listener.onColor(color());
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            cx = w / 2f;
            cy = h / 2f;
            r = Math.min(w, h) / 2f - 4f * getResources().getDisplayMetrics().density;
            int[] cols = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
            Shader sweep = new SweepGradient(cx, cy, cols, null);
            Shader radial = new RadialGradient(cx, cy, r, 0xFFFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
            wp.setShader(new ComposeShader(sweep, radial, PorterDuff.Mode.SRC_OVER));
        }

        @Override
        protected void onDraw(Canvas c) {
            c.drawCircle(cx, cy, r, wp);
            dim.setColor(Color.argb((int) ((1f - val) * 255), 0, 0, 0));
            c.drawCircle(cx, cy, r, dim);
            double a = Math.toRadians(hue);
            float x = cx + (float) Math.cos(a) * sat * r;
            float y = cy + (float) Math.sin(a) * sat * r;
            float d = getResources().getDisplayMetrics().density;
            dot.setColor(color());
            c.drawCircle(x, y, 11f * d, dot);
            c.drawCircle(x, y, 11f * d, ring);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getAction();
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
                getParent().requestDisallowInterceptTouchEvent(true);
                float dx = e.getX() - cx;
                float dy = e.getY() - cy;
                sat = Math.min(1f, (float) Math.sqrt(dx * dx + dy * dy) / r);
                hue = (float) ((Math.toDegrees(Math.atan2(dy, dx)) + 360.0) % 360.0);
                invalidate();
                if (listener != null) listener.onColor(color());
            }
            return true;
        }
    }

    /** Блок «Основной цвет» / «Цвет фона»: текущий цвет и кнопка «Выбрать цвет». */
    View colorSection(String title, final String key, int[] presets) {
        LinearLayout sec = new LinearLayout(this);
        sec.setOrientation(LinearLayout.VERTICAL);
        sec.setPadding(0, dp(20), 0, 0);
        TextView t = tv(title, 16, text);
        t.setTypeface(null, Typeface.BOLD);
        sec.addView(t);

        Integer curC = customColor(key);
        final int shown = curC != null ? curC.intValue() : ("c_bg".equals(key) ? bg : accent);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(box(card, 18));
        View sw = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(shown);
        g.setStroke(dp(1), sub);
        sw.setBackground(g);
        row.addView(sw, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.addView(tv(colorName(shown), 15, text));
        tx.addView(tv(hexOf(shown) + (curC == null ? " (по умолчанию)" : ""), 12, sub));
        LinearLayout.LayoutParams txp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        txp.leftMargin = dp(12);
        row.addView(tx, txp);
        TextView pick = tv("Выбрать цвет", 14, Color.WHITE);
        pick.setTypeface(null, Typeface.BOLD);
        pick.setBackground(box(brand, 20));
        pick.setPadding(dp(16), dp(10), dp(16), dp(10));
        rip(pick, 20);
        press(pick);
        pick.setOnClickListener(v -> showColorPicker(key, shown));
        row.addView(pick);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(MATCH, WRAP);
        rp.topMargin = dp(10);
        sec.addView(row, rp);
        return sec;
    }

    /** Экран «Выбор цвета»: круг, готовые цвета, «Сохранить». */
    void showColorPicker(final String key, int initial) {
        final Dialog[] dlg = new Dialog[1];
        final int[] chosen = {initial | 0xFF000000};
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(8), dp(16), dp(24));

        LinearLayout top = new LinearLayout(this);
        final ColorWheel wheel = new ColorWheel(this);
        top.addView(wheel, new LinearLayout.LayoutParams(dp(190), dp(190)));

        LinearLayout pv = new LinearLayout(this);
        pv.setOrientation(LinearLayout.VERTICAL);
        pv.setGravity(Gravity.CENTER);
        pv.setPadding(dp(10), dp(10), dp(10), dp(10));
        pv.setBackground(box(card, 20));
        final GradientDrawable pg = new GradientDrawable();
        pg.setShape(GradientDrawable.OVAL);
        View big = new View(this);
        big.setBackground(pg);
        pv.addView(big, new LinearLayout.LayoutParams(dp(84), dp(84)));
        final TextView nameTv = tv("", 15, text);
        nameTv.setTypeface(null, Typeface.BOLD);
        nameTv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(WRAP, WRAP);
        nlp.topMargin = dp(10);
        pv.addView(nameTv, nlp);
        final TextView hexTv = tv("", 13, sub);
        pv.addView(hexTv);
        LinearLayout.LayoutParams pvp = new LinearLayout.LayoutParams(0, dp(190), 1f);
        pvp.leftMargin = dp(12);
        top.addView(pv, pvp);
        body.addView(top);

        TextView bl = tv("Яркость", 13, sub);
        bl.setPadding(dp(4), dp(12), 0, 0);
        body.addView(bl);
        final SeekBar bright = new SeekBar(this);
        bright.setMax(100);
        bright.setProgressTintList(ColorStateList.valueOf(brand));
        bright.setThumbTintList(ColorStateList.valueOf(brand));
        body.addView(bright, new LinearLayout.LayoutParams(MATCH, WRAP));

        final List<GradientDrawable> ringDraw = new ArrayList<GradientDrawable>();
        final Runnable[] update = new Runnable[1];
        update[0] = () -> {
            pg.setColor(chosen[0]);
            nameTv.setText(colorName(chosen[0]));
            hexTv.setText(hexOf(chosen[0]));
            for (int i = 0; i < SW.length; i++) {
                boolean sel = (SW[i] & 0xFFFFFF) == (chosen[0] & 0xFFFFFF);
                ringDraw.get(i).setStroke(dp(sel ? 3 : 1), sel ? brand : light);
            }
        };

        for (int rowI = 0; rowI < 3; rowI++) {
            LinearLayout gr = new LinearLayout(this);
            gr.setGravity(Gravity.CENTER);
            for (int k = 0; k < 6; k++) {
                final int idx = rowI * 6 + k;
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setColor(SW[idx]);
                ringDraw.add(g);
                View sw = new View(this);
                sw.setBackground(g);
                press(sw);
                sw.setOnClickListener(v -> {
                    chosen[0] = SW[idx];
                    wheel.setColor(SW[idx]);
                    bright.setProgress(Math.round(wheel.val * 100f));
                    update[0].run();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
                lp.setMargins(dp(5), dp(6), dp(5), dp(6));
                gr.addView(sw, lp);
            }
            body.addView(gr, new LinearLayout.LayoutParams(MATCH, WRAP));
        }

        wheel.listener = c -> {
            chosen[0] = c;
            update[0].run();
        };
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (fromUser) wheel.setVal(p / 100f);
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
            }
        });
        wheel.setColor(chosen[0]);
        bright.setProgress(Math.round(wheel.val * 100f));
        update[0].run();

        body.addView(bigButton("\uD83D\uDCBE  Сохранить", () -> {
            store.setStr(key, String.valueOf(chosen[0]));
            dlg[0].dismiss();
            recolor();
        }));
        dlg[0] = screen("Выбор цвета", body, true);
    }

    void showMemoryScreen() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(16));
        String[][] stats = {
                {"Закладки", String.valueOf(store.list("bookmarks").size())},
                {"История", String.valueOf(store.list("history").size())},
                {"Пароли", String.valueOf(store.list("passwords").size())},
                {"Загрузки", String.valueOf(store.list("downloads").size())},
                {"Кэш", String.format(Locale.getDefault(), "%.1f МБ", size(getCacheDir()) / 1048576.0)}};
        for (String[] s : stats) {
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(16), dp(14), dp(16), dp(14));
            r.setBackground(box(card, 14));
            r.addView(tv(s[0], 16, text), new LinearLayout.LayoutParams(0, WRAP, 1f));
            TextView v = tv(s[1], 16, accent);
            v.setTypeface(null, Typeface.BOLD);
            r.addView(v);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
            lp.bottomMargin = dp(8);
            body.addView(r, lp);
        }
        body.addView(bigButton("Очистить кэш", () -> {
            for (Tab t : tabs) {
                t.web.clearCache(true);
                t.thumb = null;
            }
            wipe(getCacheDir());
            store.setStr("intro_seen_" + VERSION, "0");
            toast(tr("Очистить кэш. Видео приветствия будет показано при следующем запуске."));
        }));
        body.addView(bigButton("Сбросить запомненные разрешения сайтов", () -> {
            store.clear("sitePerm");
            toast("Сайты снова будут спрашивать разрешения");
        }));
        screen("Память", body, true);
    }

    void showNotifScreen() {
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        final Runnable[] render = new Runnable[1];
        render[0] = () -> {
            body.removeAllViews();
            List<String[]> l = store.list("notif");
            if (l.isEmpty()) {
                TextView e = tv("Пока ни один сайт не просил уведомления", 15, sub);
                e.setPadding(dp(24), dp(32), dp(24), dp(24));
                body.addView(e);
            }
            for (int i = 0; i < l.size(); i++) {
                final String[] e = l.get(i);
                final boolean on = "1".equals(e[1]);
                body.addView(listRow(firstLetter(e[0]), avatarColor(e[0]), e[0],
                        on ? "Уведомления включены" : "Уведомления выключены",
                        v -> {
                            setSiteState(e[0], !on);
                            render[0].run();
                        },
                        v -> popup(v, new String[]{on ? "Выключить" : "Включить", "Удалить"}, new Runnable[]{
                                () -> {
                                    setSiteState(e[0], !on);
                                    render[0].run();
                                },
                                () -> {
                                    List<String[]> all = store.list("notif");
                                    for (int k = 0; k < all.size(); k++) {
                                        if (all.get(k)[0].equals(e[0])) {
                                            all.remove(k);
                                            break;
                                        }
                                    }
                                    store.save("notif", all);
                                    render[0].run();
                                }})));
            }
        };
        screen("Уведомления сайтов", body, true);
        render[0].run();
    }


    /** Галерея актуальных экранов HerBrowser 1.8.4. */
    void addHerBrowser18Gallery(LinearLayout body) {
        TextView heading = tv("Обновлённые экраны HerBrowser 1.8.4", 18, text);
        heading.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(MATCH, WRAP);
        hp.topMargin = dp(26);
        body.addView(heading, hp);
        TextView caption = tv("Посмотрите обновлённые экраны приложения", 13, sub);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(MATCH, WRAP);
        cp.topMargin = dp(5);
        body.addView(caption, cp);

        final int[] ids = {
                R.drawable.update_wallpaper, R.drawable.update_add_link,
                R.drawable.update_clear_history, R.drawable.update_close_tabs
        };
        final String[] labels = {
                "Обои", "Добавить ссылку", "Очистить историю", "Закрыть вкладки"
        };
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setPadding(0, dp(12), dp(8), dp(8));
        for (int i = 0; i < ids.length; i++) {
            final int imageId = ids[i];
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setPadding(dp(7), dp(7), dp(7), dp(7));
            tile.setBackground(box(card, 16));
            ImageView preview = new ImageView(this);
            preview.setImageResource(imageId);
            preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            tile.addView(preview, new LinearLayout.LayoutParams(dp(112), dp(128)));
            TextView label = tv(labels[i], 12, text);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(112), WRAP);
            lp.topMargin = dp(7);
            tile.addView(label, lp);
            rip(tile, 16);
            press(tile);
            tile.setOnClickListener(v -> {
                Dialog previewDialog = fullScreen();
                LinearLayout content = new LinearLayout(this);
                content.setOrientation(LinearLayout.VERTICAL);
                content.setGravity(Gravity.CENTER);
                content.setPadding(dp(12), dp(12), dp(12), dp(12));
                content.setBackgroundColor(Color.BLACK);
                ImageView full = new ImageView(this);
                full.setImageResource(imageId);
                full.setAdjustViewBounds(true);
                full.setScaleType(ImageView.ScaleType.FIT_CENTER);
                content.addView(full, new LinearLayout.LayoutParams(MATCH, 0, 1f));
                TextView close = bigButton("Закрыть", previewDialog::dismiss);
                LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(MATCH, WRAP);
                closeParams.topMargin = dp(12);
                content.addView(close, closeParams);
                previewDialog.setContentView(content);
                previewDialog.show();
            });
            LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(WRAP, WRAP);
            tileParams.rightMargin = dp(9);
            strip.addView(tile, tileParams);
        }
        hsv.addView(strip);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(MATCH, WRAP);
        scrollParams.topMargin = dp(4);
        body.addView(hsv, scrollParams);
    }


    // ---------------------------------------------------------------- Редактор текста
    void showEditorScreen() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(12), dp(16), dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = tv("✎", 27, accent);
        mark.setGravity(Gravity.CENTER);
        header.addView(mark, new LinearLayout.LayoutParams(dp(42), dp(48)));
        TextView title = tv("Редактор", 22, text);
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleP = new LinearLayout.LayoutParams(0, WRAP, 1f);
        titleP.leftMargin = dp(8);
        header.addView(title, titleP);
        TextView undo = tv("↶", 30, accent);
        undo.setGravity(Gravity.CENTER);
        undo.setOnClickListener(v -> toast("Используйте отмену на клавиатуре Android"));
        header.addView(undo, new LinearLayout.LayoutParams(dp(42), dp(48)));
        TextView redo = tv("↷", 30, accent);
        redo.setGravity(Gravity.CENTER);
        redo.setOnClickListener(v -> toast("Используйте повтор на клавиатуре Android"));
        header.addView(redo, new LinearLayout.LayoutParams(dp(42), dp(48)));
        body.addView(header);
        View line = new View(this);
        line.setBackgroundColor(light);
        body.addView(line, new LinearLayout.LayoutParams(MATCH, dp(1)));

        TextView hint = tv("✎   Напишите текст или вставьте из буфера", 15, accent);
        hint.setGravity(Gravity.CENTER_VERTICAL);
        hint.setPadding(dp(16), dp(14), dp(16), dp(14));
        hint.setBackground(box(card, 22));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(MATCH, WRAP);
        hp.topMargin = dp(14);
        body.addView(hint, hp);

        EditText editor = new EditText(this);
        editor.setHint(tr("Начните писать здесь..."));
        editor.setTextColor(text);
        editor.setHintTextColor(sub);
        editor.setTextSize(17);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
                | InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE);
        editor.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable editBg = new GradientDrawable();
        editBg.setColor(dark ? 0xFF10091B : Color.WHITE);
        editBg.setCornerRadius(dp(24));
        editBg.setStroke(dp(1), accent);
        editor.setBackground(editBg);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        ep.topMargin = dp(14);
        ep.bottomMargin = dp(12);
        body.addView(editor, ep);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setWeightSum(3f);
        String[] labels = {"Исправить", "Переписать", "Перевести"};
        String[] icons = {"▤", "✧", "文"};
        for (int i = 0; i < labels.length; i++) {
            final int action = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            TextView ico = tv(icons[i], 23, accent);
            TextView lab = tv(labels[i], 12, text);
            lab.setTypeface(null, Typeface.BOLD);
            item.addView(ico);
            item.addView(lab);
            item.setPadding(dp(4), dp(8), dp(4), dp(8));
            rip(item, 12);
            item.setOnClickListener(v -> {
                String value = editor.getText().toString().trim();
                if (value.isEmpty()) { toast("Сначала напишите или вставьте текст"); return; }
                if (action == 0) toast("Автоисправление зависит от клавиатуры Android. Проверьте подчёркнутые слова.");
                else if (action == 1) toast("Для ИИ-переписывания нужно подключить сервер HerBrowser AI.");
                else toast("Выберите текст и используйте перевод в меню Android либо откройте сайт-переводчик.");
            });
            actions.addView(item, new LinearLayout.LayoutParams(0, WRAP, 1f));
        }
        body.addView(actions);
        screen("Редактор", body, true);
        editor.requestFocus();
    }

    void showAboutScreen() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(24), dp(40), dp(24), dp(24));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.herbrowser_festive_icon);
        logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        logo.setContentDescription("Новогодняя эмблема HerBrowser");
        GradientDrawable lg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFFFF5FA8, brand});
        lg.setCornerRadius(dp(22));
        logo.setBackground(lg);
        logo.setClipToOutline(true);
        body.addView(logo, new LinearLayout.LayoutParams(dp(112), dp(112)));
        TextView n = tv("HerBrowser", 26, text);
        n.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(WRAP, WRAP);
        np.topMargin = dp(18);
        body.addView(n, np);
        TextView desc = tv("HerBrowser \u2014 это приложение-браузер, которое вы сможете настроить под себя, "
                + "открывать в нём любые сайты без ограничений, сохранять важное и работать в интернете "
                + "так, как удобно именно вам.", 16, sub);
        desc.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dsp = new LinearLayout.LayoutParams(WRAP, WRAP);
        dsp.topMargin = dp(16);
        body.addView(desc, dsp);
        LinearLayout vr = new LinearLayout(this);
        vr.setGravity(Gravity.CENTER_VERTICAL);
        vr.setPadding(dp(16), dp(14), dp(16), dp(14));
        vr.setBackground(box(card, 16));
        vr.addView(tv("Версия " + VERSION, 16, text), new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView cp = tv("Скопировать", 14, accent);
        cp.setTypeface(null, Typeface.BOLD);
        vr.addView(cp);
        rip(vr, 16);
        press(vr);
        vr.setOnClickListener(v -> copy("HerBrowser " + VERSION));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(MATCH, WRAP);
        vlp.topMargin = dp(24);
        body.addView(vr, vlp);
        final LinearLayout upd = new LinearLayout(this);
        upd.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(MATCH, WRAP);
        up.topMargin = dp(16);
        body.addView(upd, up);
        body.addView(bigButton("Проверить обновления", () -> checkUpdate(upd)));
        TextView updateHint = tv("Проверка доступных официальных релизов GitHub. Для работы укажите публичный репозиторий проекта.", 12, sub);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        hintLp.topMargin = dp(8);
        body.addView(updateHint, hintLp);
        screen("О приложении", body, true);
        checkUpdate(upd);
    }

    // ---------------------------------------------------------------- закладки, история, загрузки, пароли

    void addBookmarkRaw(String title, String url) {
        if (isBookmarked(url)) {
            toast("Уже в закладках");
            return;
        }
        store.add("bookmarks", new String[]{title, url, "Избранное"}, 500);
        toast("Добавлено в закладки");
    }

    void chooseBookmarkFolder(final int index, final Runnable refresh) {
        final String[] folders = {"Избранное", "Работа", "Учёба", "Развлечения", "Другое"};
        new AlertDialog.Builder(this).setTitle("Папка закладки")
                .setItems(folders, (dialog, which) -> {
                    List<String[]> items = store.list("bookmarks");
                    if (index < 0 || index >= items.size()) return;
                    String[] old = items.get(index);
                    String[] updated = new String[Math.max(3, old.length)];
                    System.arraycopy(old, 0, updated, 0, old.length);
                    updated[2] = folders[which];
                    items.set(index, updated);
                    store.save("bookmarks", items);
                    toast("Закладка перемещена: " + folders[which]);
                    if (refresh != null) refresh.run();
                }).setNegativeButton("Отмена", null).show();
    }

    /** mode: 0 закладки, 1 история, 2 загрузки, 3 пароли */
    void showListScreen(final int mode) {
        final String[] keys = {"bookmarks", "history", "downloads", "passwords"};
        final String[] titles = {"Закладки", "История", "Загрузки", "Пароли"};
        final String key = keys[mode];
        final Dialog[] dlg = new Dialog[1];
        final boolean[] running = {false};

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        final EditText q = new EditText(this);
        q.setHint(tr("Поиск"));
        q.setSingleLine(true);
        q.setTextSize(15);
        q.setTextColor(text);
        q.setHintTextColor(sub);
        q.setBackground(box(card, 24));
        q.setPadding(dp(18), dp(10), dp(18), dp(10));
        LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(MATCH, WRAP);
        qp.setMargins(dp(16), dp(4), dp(16), dp(8));
        body.addView(q, qp);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        body.addView(list, new LinearLayout.LayoutParams(MATCH, WRAP));

        final Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            running[0] = false;
            String f = q.getText().toString().trim().toLowerCase(Locale.getDefault());
            List<String[]> items = store.list(key);
            String lastDay = null;
            int shown = 0;
            if (mode == 2) {
                for (final Dl dl : new ArrayList<Dl>(active)) {
                    running[0] = true;
                    shown++;
                    list.addView(listRow(ext(dl.name), avatarColor(ext(dl.name)), dl.name, dl.status,
                            v -> { },
                            v -> popup(v, new String[]{"Отменить"}, new Runnable[]{() -> {
                                dl.cancel = true;
                                render[0].run();
                            }})));
                }
            }
            for (int i = 0; i < items.size(); i++) {
                final int idx = i;
                final String[] it = items.get(i);
                String hay = (it[0] + " " + (mode == 2 ? "" : (it.length > 1 ? it[1] : ""))).toLowerCase(Locale.getDefault());
                if (!f.isEmpty() && !hay.contains(f)) continue;
                shown++;

                if (mode == 0 || mode == 1) {
                    if (mode == 1) {
                        long historyTime = 0L;
                        if (it.length > 2) {
                            try { historyTime = Long.parseLong(it[2]); } catch (Exception ignored) { }
                        }
                        String day = dayLabel(historyTime);
                        if (!day.equals(lastDay)) {
                            lastDay = day;
                            TextView h = tv(day, 14, accent);
                            h.setTypeface(null, Typeface.BOLD);
                            h.setPadding(dp(20), dp(14), dp(20), dp(4));
                            list.addView(h);
                        }
                    }
                    final Runnable openNew = () -> {
                        dlg[0].dismiss();
                        newTab(false);
                        go(it[1]);
                    };
                    final Runnable del = () -> {
                        if (mode == 1 && pcDeny("hist")) return;
                        store.remove(key, idx);
                        render[0].run();
                    };
                    String historySubtitle = it[1];
                    if (mode == 0) {
                        String folder = it.length > 2 && it[2] != null && !it[2].isEmpty()
                                ? it[2] : "Избранное";
                        historySubtitle = folder + "  ·  " + it[1];
                    }
                    if (mode == 1 && it.length > 2) {
                        try {
                            historySubtitle = it[1] + "  ·  " + new SimpleDateFormat("HH:mm", Locale.getDefault())
                                    .format(new Date(Long.parseLong(it[2])));
                        } catch (Exception ignored) { }
                    }
                    list.addView(listRow(firstLetter(it[0]), avatarColor(it[1]), it[0], historySubtitle,
                            v -> {
                                dlg[0].dismiss();
                                go(it[1]);
                            },
                            v -> popup(v,
                                    mode == 0
                                            ? new String[]{"Открыть в новой вкладке", "Копировать ссылку", "Переместить в папку", "Удалить"}
                                            : new String[]{"Открыть в новой вкладке", "Копировать ссылку", "В закладки", "Удалить"},
                                    mode == 0
                                            ? new Runnable[]{openNew, () -> copy(it[1]), () -> chooseBookmarkFolder(idx, render[0]), del}
                                            : new Runnable[]{openNew, () -> copy(it[1]),
                                            () -> addBookmarkRaw(it[0], it[1]), del})));
                } else if (mode == 2) {
                    String st = entryStatus(it);
                    if (st.startsWith("Загрузка")) running[0] = true;
                    list.addView(listRow(ext(it[0]), avatarColor(ext(it[0])), it[0], st,
                            v -> openEntry(it),
                            v -> popup(v, new String[]{"Открыть", "Удалить"}, new Runnable[]{
                                    () -> openEntry(it),
                                    () -> {
                                        if (pcDeny("dl")) return;
                                        deleteEntry(it);
                                        store.remove(key, idx);
                                        render[0].run();
                                    }})));
                } else {
                    View row = listRow(firstLetter(it[0]), avatarColor(it[0]), it[0],
                            it[1].isEmpty() ? "Без имени пользователя" : it[1],
                            v -> showPassword(it),
                            v -> popup(v, new String[]{"Копировать пароль", "Копировать имя", "Удалить"}, new Runnable[]{
                                    () -> requirePassLock(() -> copy(it[2])),
                                    () -> copy(it[1]),
                                    () -> confirm("Удалить пароль?", () -> {
                                        if (pcDeny("pw")) return;
                                        store.remove(key, idx);
                                        render[0].run();
                                    })}));
                    row.setOnLongClickListener(v -> {
                        confirm("Удалить пароль?", () -> {
                            if (pcDeny("pw")) return;
                            store.remove(key, idx);
                            render[0].run();
                        });
                        return true;
                    });
                    list.addView(row);
                }
            }
            if (shown == 0) {
                TextView e = tv(f.isEmpty() ? "Пока пусто" : "Ничего не найдено", 16, sub);
                e.setGravity(Gravity.CENTER);
                e.setPadding(dp(24), dp(48), dp(24), dp(24));
                list.addView(e, new LinearLayout.LayoutParams(MATCH, WRAP));
            }
            ui.removeCallbacks(render[0]);
            if (mode == 2 && running[0] && dlg[0] != null && dlg[0].isShowing()) {
                ui.postDelayed(render[0], 1000);
            }
        };
        q.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                render[0].run();
            }
        });

        View[] acts = new View[0];
        if (mode == 1) {
            acts = new View[]{actionBtn("\uD83D\uDDD1", v ->
                    modernDialog("▤","Очистить историю?","Вы уверены, что хотите очистить историю браузера?",null,
                            "Да",()->{if(pcDeny("hist"))return;store.clear("history");render[0].run();},"Нет",null))};
        } else if (mode == 2) {
            acts = new View[]{actionBtn("\u2699", v -> showDlSettings())};
        } else if (mode == 3) {
            acts = new View[]{actionBtn("\uFF0B", v -> addPasswordDialog(() -> render[0].run()))};
        }
        dlg[0] = screen(titles[mode], body, true, acts);
        render[0].run();
    }

    EditText dlgField(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setInputType(inputType);
        return e;
    }

    void addPasswordDialog(final Runnable done) {
        LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
        final EditText site=modernField("◎   Сайт",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        final EditText user=modernField("●   Имя пользователя",InputType.TYPE_CLASS_TEXT);
        final EditText pass=modernField("▣   Пароль",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        for(EditText f:new EditText[]{site,user,pass}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(MATCH,WRAP);lp.bottomMargin=dp(8);col.addView(f,lp);}
        modernDialog("🔒","Добавление нового пароля","Сохраните данные для быстрого входа",col,"Сохранить",()->{
            String s=site.getText().toString().trim(),pw=pass.getText().toString();
            if(s.isEmpty()||pw.isEmpty())toast("Введите сайт и пароль");
            else{store.add("passwords",new String[]{s,user.getText().toString().trim(),pw},500);toast("Пароль сохранён");}
            done.run();
        },"Отмена",null);
    }

    /** Email (имя пользователя) виден всегда, пароль скрыт: показать его можно после проверки блокировки экрана. */
    void showPassword(final String[] it) {
        modernDialog("🔐", "Защищённый пароль",
                "✦  " + it[0] + "\\n\\nИмя пользователя: " + (it[1].isEmpty() ? "—" : it[1])
                        + "\\nПароль: ••••••••"
                        + (deviceSecure() ? "" : "\\n\\nВключите блокировку экрана телефона, чтобы просмотреть пароль."),
                null, "Показать", () -> requirePassLock(() -> showPasswordNow(it)),
                "Закрыть", null);
    }

    void showPasswordNow(final String[] it) {
        modernDialog("✨", "Пароль открыт",
                "✦  " + it[0] + "\\n\\nИмя пользователя: " + (it[1].isEmpty() ? "—" : it[1])
                        + "\\nПароль: " + it[2]
                        + "\\n\\nНе показывайте пароль посторонним.",
                null, "Копировать пароль", () -> copy(it[2]), "Скрыть", null);
    }

    // ---------------------------------------------------------------- куда сохранять загрузки

    String pendingTree = "";
    Runnable treeRefresh;

    String folderLabel(String tree) {
        if (tree == null || tree.isEmpty()) {
            return "Стандартные папки: «Загрузки», «Фото», «Видео», «Музыка» (папка HerBrowser)";
        }
        try {
            String id = Uri.decode(DocumentsContract.getTreeDocumentId(Uri.parse(tree)));
            int i = id.indexOf(':');
            String vol = i > 0 ? id.substring(0, i) : id;
            String path = i >= 0 ? id.substring(i + 1) : "";
            return ("primary".equals(vol) ? "Память телефона" : vol) + (path.isEmpty() ? "" : "/" + path);
        } catch (Exception e) {
            return tree;
        }
    }

    void showDlSettings() {
        pendingTree = store.getStr("dl_tree", "");
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(8), dp(16), dp(24));
        body.addView(tv("Куда сохранять загрузки", 16, text));
        final TextView label = tv(folderLabel(pendingTree), 15, accent);
        label.setPadding(dp(16), dp(14), dp(16), dp(14));
        label.setBackground(box(card, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(10);
        body.addView(label, lp);
        treeRefresh = () -> label.setText(folderLabel(pendingTree));
        body.addView(bigButton("Выбрать папку", () -> pickFolder()));
        body.addView(bigButton("Стандартные папки", () -> {
            pendingTree = "";
            treeRefresh.run();
        }));
        body.addView(bigButton("Сохранить", () -> {
            store.setStr("dl_tree", pendingTree);
            toast(pendingTree.isEmpty() ? "Сохранено: стандартные папки"
                    : "Сохранено: новые загрузки будут появляться в выбранной папке");
        }));
        screen("Настройки загрузок", body, true);
    }

    void pickFolder() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(i, 78);
        } catch (Exception e) {
            toast("Не удалось открыть выбор папки");
        }
    }

    void onTreePicked(Intent data) {
        Uri u = data.getData();
        if (u == null) return;
        try {
            getContentResolver().takePersistableUriPermission(u,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        } catch (Exception e) {
            toast("Не удалось запомнить папку");
            return;
        }
        pendingTree = u.toString();
        if (treeRefresh != null) treeRefresh.run();
    }

    // ---------------------------------------------------------------- экономия аккумулятора

    void showSaverScreen() {
        final boolean[] on = {"1".equals(store.getStr("saver_on", "0"))};
        final int[] pct = {savePct()};
        final boolean[] reading = {"1".equals(store.getStr("saver_reading", "0"))};
        final boolean[] webMotion = {"1".equals(store.getStr("saver_web_motion", "1"))};
        final boolean[] uiMotion = {"1".equals(store.getStr("saver_ui_anim", "1"))};
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(8), dp(16), dp(24));
        body.addView(tv("Сейчас заряд: " + batteryLevel() + "%" + (saver ? " \u2014 экономия включена" : ""), 15, sub));

        TextView t0 = tv("Экономия аккумулятора", 16, text);
        t0.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams t0p = new LinearLayout.LayoutParams(WRAP, WRAP);
        t0p.topMargin = dp(18);
        body.addView(t0, t0p);

        LinearLayout chips = new LinearLayout(this);
        final TextView cOn = tv("Включена", 14, text);
        final TextView cOff = tv("Выключена", 14, text);
        final Runnable paint = () -> {
            cOn.setBackground(box(on[0] ? brand : card, 20));
            cOn.setTextColor(on[0] ? Color.WHITE : text);
            cOff.setBackground(box(on[0] ? card : brand, 20));
            cOff.setTextColor(on[0] ? text : Color.WHITE);
        };
        cOn.setPadding(dp(16), dp(10), dp(16), dp(10));
        cOff.setPadding(dp(16), dp(10), dp(16), dp(10));
        press(cOn);
        press(cOff);
        cOn.setOnClickListener(v -> {
            on[0] = true;
            paint.run();
        });
        cOff.setOnClickListener(v -> {
            on[0] = false;
            paint.run();
        });
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(WRAP, WRAP);
        cp.topMargin = dp(10);
        cp.rightMargin = dp(8);
        chips.addView(cOn, cp);
        chips.addView(cOff, cp);
        body.addView(chips);

        final TextView pl = tv("Включать при заряде: " + pct[0] + "%", 16, text);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(WRAP, WRAP);
        plp.topMargin = dp(22);
        body.addView(pl, plp);
        SeekBar sb = new SeekBar(this);
        sb.setMax(89);
        sb.setProgress(pct[0] - 1);
        sb.setProgressTintList(ColorStateList.valueOf(brand));
        sb.setThumbTintList(ColorStateList.valueOf(brand));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                pct[0] = p + 1;
                pl.setText(tr("Включать при заряде: ") + pct[0] + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
            }
        });
        body.addView(sb, new LinearLayout.LayoutParams(MATCH, WRAP));
        TextView featuresTitle = tv("Функции в режиме энергосбережения", 16, text);
        featuresTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams ftp = new LinearLayout.LayoutParams(WRAP, WRAP);
        ftp.topMargin = dp(20);
        body.addView(featuresTitle, ftp);

        CheckBox readingBox = new CheckBox(this);
        readingBox.setText(tr("Режим чтения"));
        readingBox.setTextColor(text);
        readingBox.setButtonTintList(ColorStateList.valueOf(brand));
        readingBox.setChecked(reading[0]);
        readingBox.setOnCheckedChangeListener((b, checked) -> reading[0] = checked);
        body.addView(readingBox);

        CheckBox webMotionBox = new CheckBox(this);
        webMotionBox.setText(tr("Плавная анимация элементов веб-страниц"));
        webMotionBox.setTextColor(text);
        webMotionBox.setButtonTintList(ColorStateList.valueOf(brand));
        webMotionBox.setChecked(webMotion[0]);
        webMotionBox.setOnCheckedChangeListener((b, checked) -> webMotion[0] = checked);
        body.addView(webMotionBox);

        CheckBox uiMotionBox = new CheckBox(this);
        uiMotionBox.setText(tr("Анимации интерфейса приложения"));
        uiMotionBox.setTextColor(text);
        uiMotionBox.setButtonTintList(ColorStateList.valueOf(brand));
        uiMotionBox.setChecked(uiMotion[0]);
        uiMotionBox.setOnCheckedChangeListener((b, checked) -> uiMotion[0] = checked);
        body.addView(uiMotionBox);

        TextView hint = tv("Выберите, какие функции отключать при включении энергосбережения. "
                + "Режим чтения и плавность веб-анимаций сохраняются как настройки; анимации интерфейса "
                + "учитываются при запуске новых переходов. Фоновые вкладки также приостанавливаются.", 13, sub);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(WRAP, WRAP);
        hp.topMargin = dp(8);
        body.addView(hint, hp);
        body.addView(bigButton("Сохранить", () -> {
            store.setStr("saver_on", on[0] ? "1" : "0");
            store.setStr("saver_pct", String.valueOf(pct[0]));
            store.setStr("saver_reading", reading[0] ? "1" : "0");
            store.setStr("saver_web_motion", webMotion[0] ? "1" : "0");
            store.setStr("saver_ui_anim", uiMotion[0] ? "1" : "0");
            checkSaver(true);
            toast(on[0] ? "Сохранено: экономия включится при заряде " + pct[0] + "% и ниже"
                    : "Экономия аккумулятора выключена");
        }));
        screen("Экономия аккумулятора", body, true);
        paint.run();
    }

    // ---------------------------------------------------------------- Безопасность

    Runnable secRefresh, pcRefresh;

    View secRow(String glyph, String name, String desc, String status, View.OnClickListener l) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(14), dp(12));
        row.setBackground(box(dark ? card : 0xFFF9F6FF, 24));
        TextView ic = tv(glyph, 28, accent);
        ic.setGravity(Gravity.CENTER);
        ic.setBackground(box(dark ? soft : 0xFFE9DFFF, 20));
        row.addView(ic, new LinearLayout.LayoutParams(dp(62), dp(62)));
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.addView(tv(name, 17, text));
        tx.addView(tv(desc, 13, sub));
        LinearLayout.LayoutParams txp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        txp.leftMargin = dp(14);
        row.addView(tx, txp);
        row.addView(tv(status, 22, accent), new LinearLayout.LayoutParams(WRAP, WRAP));
        rip(row, 24);
        press(row);
        row.setOnClickListener(l);
        return row;
    }

    void showSecurityScreen() {
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(12), dp(16), dp(22));
        final Runnable[] render = new Runnable[1];
        render[0] = () -> {
            body.removeAllViews();
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
            lp.bottomMargin = dp(12);
            body.addView(secRow("\uD83D\uDEE1", "Родительский контроль",
                    "PIN-код, ограничения, запрещённые сайты", "\u203A", v -> showParental()), lp);
            boolean lock = "1".equals(store.getStr("app_lock", "0")) && deviceSecure();
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(MATCH, WRAP); lp2.bottomMargin = dp(12);
            body.addView(secRow("\uD83D\uDD12", "Защита приложений паролем",
                    "Вход по блокировке экрана телефона", lock ? "\u2705" : "\u274C",
                    v -> toggleAppLock(render[0])), lp2);
            boolean inst = Build.VERSION.SDK_INT < 26 || getPackageManager().canRequestPackageInstalls();
            LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(MATCH, WRAP); lp3.bottomMargin = dp(12);
            body.addView(secRow("\uD83D\uDCE5", "Установка неизвестных приложений",
                    "Разрешение устанавливать из HerBrowser", inst ? "\u2705" : "\u274C",
                    v -> openInstallSettings()), lp3);
            boolean safeBrowsing = Build.VERSION.SDK_INT >= 26;
            LinearLayout.LayoutParams lp4 = new LinearLayout.LayoutParams(MATCH, WRAP); lp4.bottomMargin = dp(12);
            body.addView(secRow("\uD83D\uDEE1", "Защита от опасных сайтов",
                    safeBrowsing ? "Встроенная защита WebView включается для вкладок" : "Недоступно на этой версии Android",
                    safeBrowsing ? "\u2705" : "—", v -> toast(safeBrowsing
                            ? "Защита WebView включена на поддерживаемых устройствах"
                            : "Эта функция требует Android 8.0 или новее")), lp4);
        };
        Dialog dd = screen("Безопасность", body, true);
        secRefresh = render[0];
        dd.setOnDismissListener(x -> secRefresh = null);
        render[0].run();
    }

    void needScreenLockDialog(String what) {
        builder().setTitle(tr("Нужна блокировка экрана"))
                .setMessage(tr("Чтобы ") + what + ", включите блокировку экрана (PIN-код, графический ключ или пароль) в настройках телефона.")
                .setPositiveButton(tr("Открыть настройки"), (d, w) -> {
                    try {
                        startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
                    } catch (Exception e) {
                        toast("Откройте настройки телефона");
                    }
                })
                .setNegativeButton(tr("Отмена"), null)
                .show();
    }

    void toggleAppLock(Runnable after) {
        boolean on = "1".equals(store.getStr("app_lock", "0"));
        if (!on && !deviceSecure()) {
            needScreenLockDialog("защитить приложение паролем");
            return;
        }
        store.setStr("app_lock", on ? "0" : "1");
        toast(on ? "Защита приложения выключена" : "Защита включена: при входе нужна блокировка экрана");
        after.run();
    }

    void openInstallSettings() {
        if (Build.VERSION.SDK_INT < 26) {
            toast("На вашей версии Android это включается в настройках телефона");
            return;
        }
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            toast("Не удалось открыть настройки");
        }
    }

    // ---------------------------------------------------------------- Родительский контроль

    EditText pinField(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        return e;
    }

    void showParental() {
        if (!pinSet()) setupPin(() -> showParentalScreen());
        else askPin(() -> showParentalScreen());
    }

    void askPin(final Runnable ok) {
        if ("pattern".equals(store.getStr("pc_auth_type", "pin"))) {
            showPatternAuth(ok);
            return;
        }
        LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
        final EditText pin=modernField("Введите PIN-код",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        col.addView(pin,new LinearLayout.LayoutParams(MATCH,WRAP));
        modernDialog("🔒","Родительский контроль",parentLabel()+", введите PIN-код",col,"Продолжить",()->{
            if(checkPin(pin.getText().toString()))ok.run();else toast("Неверный PIN-код");
        },"Отмена",null);
    }

    void setupPin(final Runnable ok) {
        new AlertDialog.Builder(this).setTitle("Способ защиты родителей")
                .setItems(new String[]{"PIN-код (4–8 цифр)", "Графический ключ"}, (d, which) -> {
                    if (which == 0) setupPinCode(ok);
                    else setupPatternSetup(ok);
                }).setNegativeButton("Отмена", null).show();
    }

    void setupPinCode(final Runnable ok) {
        LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
        final EditText p1=modernField("Придумайте PIN-код (4–8 цифр)",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        final EditText p2=modernField("Повторите PIN-код",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        for(EditText f:new EditText[]{p1,p2}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(MATCH,WRAP);lp.bottomMargin=dp(9);col.addView(f,lp);}
        modernDialog("🔒","Установите PIN-код родителя","PIN-код защищает ограничения: ребёнок не сможет их снять. Введите его два раза.",col,"Сохранить",()->{
            String a=p1.getText().toString(),b=p2.getText().toString();
            if(a.length()<4||a.length()>8){toast("PIN-код должен быть из 4–8 цифр");setupPinCode(ok);}
            else if(!a.equals(b)){toast("PIN-коды не совпадают");setupPinCode(ok);}
            else{setPin(a);store.setStr("pc_auth_type","pin");toast("PIN-код установлен");ok.run();}
        },"Отмена",null);
    }

    void setupPatternSetup(final Runnable ok) {
        final PatternPad first = new PatternPad(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(tv("Соедините не менее четырёх точек. Запомните свой графический ключ.", 13, sub));
        col.addView(first, new LinearLayout.LayoutParams(MATCH, dp(230)));
        modernDialog("🔐", "Создать графический ключ", "Проведите пальцем по точкам, затем нажмите «Продолжить».", col,
                "Продолжить", () -> {
                    final String pattern = first.pattern();
                    if (pattern.length() < 4) {
                        toast("Нужно соединить не менее четырёх точек");
                        setupPatternSetup(ok);
                        return;
                    }
                    confirmPatternSetup(pattern, ok);
                }, "Отмена", null);
    }

    void confirmPatternSetup(final String expected, final Runnable ok) {
        final PatternPad second = new PatternPad(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(tv("Повторите графический ключ для подтверждения.", 13, sub));
        col.addView(second, new LinearLayout.LayoutParams(MATCH, dp(230)));
        modernDialog("🔐", "Подтвердите графический ключ", "Нарисуйте тот же рисунок ещё раз.", col,
                "Сохранить", () -> {
                    if (!expected.equals(second.pattern())) {
                        toast("Графические ключи не совпадают");
                        setupPatternSetup(ok);
                        return;
                    }
                    setParentPattern(expected);
                    toast("Графический ключ установлен");
                    ok.run();
                }, "Отмена", null);
    }

    void showPatternAuth(final Runnable ok) {
        final PatternPad pad = new PatternPad(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(tv(parentLabel() + ", нарисуйте графический ключ", 13, sub));
        col.addView(pad, new LinearLayout.LayoutParams(MATCH, dp(230)));
        modernDialog("🔐", "Родительский контроль", "Введите графический ключ для продолжения.", col,
                "Продолжить", () -> {
                    if (checkPin(pad.pattern())) ok.run();
                    else { toast("Неверный графический ключ"); showPatternAuth(ok); }
                }, "Отмена", null);
    }

    void setParentPattern(String pattern) {
        byte[] r = new byte[12];
        new java.security.SecureRandom().nextBytes(r);
        StringBuilder salt = new StringBuilder();
        for (byte b : r) salt.append(String.format(Locale.US, "%02x", b));
        store.setStr("pc_salt", salt.toString());
        store.setStr("pc_hash", hashPin(pattern, salt.toString()));
        store.setStr("pc_auth_type", "pattern");
    }

    /** Минимальный 3×3 графический ключ: сохраняется только солёный SHA-256-хеш. */
    class PatternPad extends View {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final ArrayList<Integer> points = new ArrayList<Integer>();
        final Path path = new Path();
        boolean tracking;
        PatternPad(Context context) { super(context); setBackground(box(card, 18)); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        float cx(int i) { return getWidth() * (0.18f + (i % 3) * 0.32f); }
        float cy(int i) { return getHeight() * (0.18f + (i / 3) * 0.32f); }
        int hit(float x, float y) {
            float best = dp(30); int found = -1;
            for (int i=0;i<9;i++) {
                float dx=x-cx(i), dy=y-cy(i), d=(float)Math.sqrt(dx*dx+dy*dy);
                if (d<best) { best=d; found=i; }
            }
            return found;
        }
        String pattern() { StringBuilder b=new StringBuilder(); for(Integer i:points)b.append(i); return b.toString(); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(3)); paint.setColor(accent);
            if (points.size()>1) {
                for(int k=1;k<points.size();k++) c.drawLine(cx(points.get(k-1)),cy(points.get(k)),cx(points.get(k)),cy(points.get(k)),paint);
            }
            for(int i=0;i<9;i++) {
                boolean chosen=points.contains(i);
                paint.setStyle(Paint.Style.FILL); paint.setColor(chosen?accent:sub);
                c.drawCircle(cx(i),cy(i),dp(chosen?9:6),paint);
                if(chosen){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(accent);c.drawCircle(cx(i),cy(i),dp(15),paint);}
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getAction()==MotionEvent.ACTION_DOWN){points.clear();path.reset();tracking=true; int i=hit(e.getX(),e.getY()); if(i>=0)points.add(i); invalidate(); return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE && tracking){int i=hit(e.getX(),e.getY());if(i>=0&&!points.contains(i))points.add(i);invalidate();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){tracking=false;invalidate();return true;}
            return true;
        }
    }

    View checkRow(String label, final boolean[] st) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setBackground(box(card, 14));
        row.addView(tv(label, 15, text), new LinearLayout.LayoutParams(0, WRAP, 1f));
        final TextView mark = tv(st[0] ? "\u2705" : "\u2B1C", 20, accent);
        row.addView(mark);
        rip(row, 14);
        press(row);
        row.setOnClickListener(v -> {
            st[0] = !st[0];
            mark.setText(st[0] ? "\u2705" : "\u2B1C");
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    ComponentName adminCn() {
        return new ComponentName(this, AdminReceiver.class);
    }

    boolean adminOn() {
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        return dpm != null && dpm.isAdminActive(adminCn());
    }

    void toggleAdmin() {
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        if (dpm == null) return;
        if (adminOn()) {
            dpm.removeActiveAdmin(adminCn());
            toast("Защита от удаления выключена");
            if (pcRefresh != null) pcRefresh.run();
            return;
        }
        Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminCn());
        i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Пока включено, приложение HerBrowser нельзя удалить, не отключив эту защиту.");
        try {
            startActivityForResult(i, 81);
        } catch (Exception e) {
            toast("Не удалось включить защиту от удаления");
        }
    }

    void showParentalScreen() {
        final boolean[] on = {"1".equals(store.getStr("pc_on", "0"))};
        final boolean[] bh = {pcBlocks("hist")};
        final boolean[] bd = {pcBlocks("dl")};
        final boolean[] bp = {pcBlocks("pw")};
        final boolean[] bpriv = {"1".equals(store.getStr("pc_blk_priv", "0"))};
        final boolean[] bins = {"1".equals(store.getStr("pc_blk_install", "0"))};
        final int nowYear = Calendar.getInstance().get(Calendar.YEAR);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(24));

        body.addView(checkRow("Родительский контроль включён", on));

        TextView rl = tv("Кто вы", 15, text);
        rl.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(WRAP, WRAP);
        rlp.topMargin = dp(18);
        body.addView(rl, rlp);
        final String[] role = {store.getStr("pc_role", "Мама")};
        final TextView rM = tv("Мама", 14, text);
        final TextView rP = tv("Папа", 14, text);
        final Runnable paintRole = () -> {
            boolean m = "Мама".equals(role[0]);
            rM.setBackground(box(m ? brand : card, 20));
            rM.setTextColor(m ? Color.WHITE : text);
            rP.setBackground(box(m ? card : brand, 20));
            rP.setTextColor(m ? text : Color.WHITE);
        };
        rM.setPadding(dp(18), dp(10), dp(18), dp(10));
        rP.setPadding(dp(18), dp(10), dp(18), dp(10));
        press(rM);
        press(rP);
        rM.setOnClickListener(v -> {
            role[0] = "Мама";
            paintRole.run();
        });
        rP.setOnClickListener(v -> {
            role[0] = "Папа";
            paintRole.run();
        });
        LinearLayout roles = new LinearLayout(this);
        LinearLayout.LayoutParams rcp = new LinearLayout.LayoutParams(WRAP, WRAP);
        rcp.topMargin = dp(8);
        rcp.rightMargin = dp(8);
        roles.addView(rM, rcp);
        roles.addView(rP, rcp);
        body.addView(roles);
        paintRole.run();

        final EditText nameF = new EditText(this);
        nameF.setHint(tr("Ваше имя"));
        nameF.setSingleLine(true);
        nameF.setTextColor(text);
        nameF.setHintTextColor(sub);
        nameF.setBackground(box(card, 14));
        nameF.setPadding(dp(16), dp(12), dp(16), dp(12));
        nameF.setText(store.getStr("pc_name", ""));
        LinearLayout.LayoutParams nfp = new LinearLayout.LayoutParams(MATCH, WRAP);
        nfp.topMargin = dp(8);
        body.addView(nameF, nfp);

        TextView yl = tv("▦  Дата рождения ребёнка (необязательно)", 16, text);
        yl.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams ylp = new LinearLayout.LayoutParams(WRAP, WRAP);
        ylp.topMargin = dp(18);
        body.addView(yl, ylp);
        final String[] dob = {pcDob()};
        final TextView modeTv = tv(modeLabel(dob[0]), 13, sub);
        final TextView dobBtn = tv("▣  " + dobLabel(dob[0]), 15, accent);
        dobBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        dobBtn.setBackground(box(card, 14));
        rip(dobBtn, 14);
        press(dobBtn);
        dobBtn.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int yy0 = cal.get(Calendar.YEAR) - 10;
            int mm0 = 0;
            int dd0 = 1;
            if (dob[0].length() >= 10) {
                try {
                    yy0 = Integer.parseInt(dob[0].substring(0, 4));
                    mm0 = Integer.parseInt(dob[0].substring(5, 7)) - 1;
                    dd0 = Integer.parseInt(dob[0].substring(8, 10));
                } catch (Exception e) {
                    // оставим дату по умолчанию
                }
            }
            DatePickerDialog dp = new DatePickerDialog(this, (view, yy, mm, ddd) -> {
                dob[0] = String.format(Locale.US, "%04d-%02d-%02d", yy, mm + 1, ddd);
                dobBtn.setText(tr("▣  ") + dobLabel(dob[0]));
                modeTv.setText(modeLabel(dob[0]));
            }, yy0, mm0, dd0);
            dp.getDatePicker().setMaxDate(System.currentTimeMillis());
            dp.show();
        });
        LinearLayout.LayoutParams dbp = new LinearLayout.LayoutParams(MATCH, WRAP);
        dbp.topMargin = dp(8);
        body.addView(dobBtn, dbp);
        body.addView(modeTv);
        body.addView(tv("Детский режим: 4–11 лет · Подростковый: 12–15 лет · Обычный режим: 16–17 лет. Родительские ограничения действуют до 18 лет.", 12, sub));

        TextView t1 = tv("Запретить ребёнку", 15, text);
        t1.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams t1p = new LinearLayout.LayoutParams(WRAP, WRAP);
        t1p.topMargin = dp(18);
        body.addView(t1, t1p);
        body.addView(checkRow("Очищать историю браузера", bh));
        body.addView(checkRow("Удалять установки (загрузки)", bd));
        body.addView(checkRow("Удалять пароли", bp));
        body.addView(checkRow("Запретить создание приватных вкладок", bpriv));
        body.addView(checkRow("Запретить установку APK-файлов без разрешения родителя", bins));
        body.addView(tv("Ограничение действует внутри HerBrowser. Разрешение Android на установку приложений управляется отдельно в настройках устройства.", 12, sub));

        long pendingPinRemoval = 0L;
        try { pendingPinRemoval = Long.parseLong(store.getStr("pc_pin_delete_at", "0")); } catch (Exception ignored) { }
        if (pendingPinRemoval > 0L && System.currentTimeMillis() >= pendingPinRemoval) {
            store.setStr("pc_hash", "");
            store.setStr("pc_salt", "");
            store.setStr("pc_pin_delete_at", "0");
            pendingPinRemoval = 0L;
        }
        final long pendingRemovalAt = pendingPinRemoval;
        if (pendingRemovalAt > 0L) {
            body.addView(tv("Удаление PIN-кода запланировано. Можно отменить до истечения 24 часов.", 13, sub));
            body.addView(bigButton("Отменить удаление PIN-кода", () -> {
                store.setStr("pc_pin_delete_at", "0");
                toast("Удаление PIN-кода отменено");
                showParentalScreen();
            }));
        } else {
            body.addView(bigButton("Удалить PIN-код через 24 часа", () -> askPin(() ->
                    confirm("PIN-код будет удалён через 24 часа. Продолжить?", () -> {
                        store.setStr("pc_pin_delete_at", String.valueOf(System.currentTimeMillis() + 24L * 60L * 60L * 1000L));
                        toast("Удаление PIN-кода запланировано на 24 часа");
                        showParentalScreen();
                    }))));
        }

        TextView t2 = tv("Запрещённые сайты", 15, text);
        t2.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams t2p = new LinearLayout.LayoutParams(WRAP, WRAP);
        t2p.topMargin = dp(18);
        body.addView(t2, t2p);
        final LinearLayout sites = new LinearLayout(this);
        sites.setOrientation(LinearLayout.VERTICAL);
        body.addView(sites);
        final EditText addSite = new EditText(this);
        addSite.setHint(tr("Адрес сайта, например example.com"));
        addSite.setSingleLine(true);
        addSite.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        addSite.setTextColor(text);
        addSite.setHintTextColor(sub);
        addSite.setBackground(box(card, 14));
        addSite.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams asp = new LinearLayout.LayoutParams(MATCH, WRAP);
        asp.topMargin = dp(8);
        body.addView(addSite, asp);

        final Runnable[] renderSites = new Runnable[1];
        renderSites[0] = () -> {
            sites.removeAllViews();
            List<String[]> l = store.list("pc_sites");
            if (l.isEmpty()) sites.addView(tv("Список пуст", 13, sub));
            for (int i = 0; i < l.size(); i++) {
                final int idx = i;
                LinearLayout r = new LinearLayout(this);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(dp(14), dp(10), dp(8), dp(10));
                r.setBackground(box(card, 12));
                r.addView(tv("\uD83D\uDEAB  " + l.get(i)[0], 15, text), new LinearLayout.LayoutParams(0, WRAP, 1f));
                TextView x = tv("\u2715", 16, sub);
                x.setPadding(dp(12), dp(6), dp(12), dp(6));
                x.setOnClickListener(v -> {
                    store.remove("pc_sites", idx);
                    renderSites[0].run();
                });
                r.addView(x);
                LinearLayout.LayoutParams siteRowParams = new LinearLayout.LayoutParams(MATCH, WRAP);
                siteRowParams.topMargin = dp(6);
                sites.addView(r, siteRowParams);
            }
        };
        renderSites[0].run();
        body.addView(bigButton("Добавить сайт в запрещённые", () -> {
            String h = normHost(addSite.getText().toString());
            if (h.isEmpty() || !h.contains(".")) {
                toast("Введите адрес сайта, например example.com");
                return;
            }
            for (String[] e : store.list("pc_sites")) {
                if (e[0].equals(h)) {
                    toast("Этот сайт уже в списке");
                    return;
                }
            }
            store.append("pc_sites", new String[]{h});
            addSite.setText(tr(""));
            renderSites[0].run();
        }));

        TextView t3 = tv("Защита от удаления приложения", 15, text);
        t3.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams t3p = new LinearLayout.LayoutParams(WRAP, WRAP);
        t3p.topMargin = dp(18);
        body.addView(t3, t3p);
        final TextView adminState = tv("", 14, sub);
        adminState.setPadding(0, dp(4), 0, 0);
        body.addView(adminState);
        body.addView(tv("Включает системную защиту: приложение нельзя удалить, пока её не отключат. "
                + "Её можно отключить и в настройках телефона, поэтому отключать её лучше только вам.", 12, sub));
        final Runnable paintAdmin = () -> adminState.setText(adminOn()
                ? "\u2705 Защита включена \u2014 нажмите, чтобы выключить"
                : "\u274C Защита выключена \u2014 нажмите, чтобы включить");
        paintAdmin.run();
        adminState.setOnClickListener(v -> toggleAdmin());
        pcRefresh = paintAdmin;

        body.addView(bigButton("Сменить PIN-код", () -> setupPin(() -> { })));
        body.addView(bigButton("Сохранить", () -> {
            int age = ageOf(dob[0]);
            String nm = nameF.getText().toString().trim();
            if (on[0] && nm.isEmpty()) {
                toast("Укажите ваше имя");
                return;
            }
            if ("1".equals(store.getStr("pc_on", "0")) && !on[0]) {
                askPin(() -> {
                    store.setStr("pc_on", "0");
                    store.setStr("pc_dob", dob[0]);
                    store.setStr("pc_role", role[0]);
                    store.setStr("pc_name", nm);
                    toast("Родительский контроль выключен, PIN-код удалён");
                    store.setStr("pc_hash", "");
                    store.setStr("pc_salt", "");
                });
                return;
            }
            store.setStr("pc_dob", dob[0]);
            store.setStr("pc_role", role[0]);
            store.setStr("pc_name", nm);
            store.setStr("pc_on", on[0] ? "1" : "0");
            store.setStr("pc_blk_hist", bh[0] ? "1" : "0");
            store.setStr("pc_blk_dl", bd[0] ? "1" : "0");
            store.setStr("pc_blk_pw", bp[0] ? "1" : "0");
            store.setStr("pc_blk_priv", bpriv[0] ? "1" : "0");
            store.setStr("pc_blk_install", bins[0] ? "1" : "0");
            if (age >= 18) {
                store.setStr("pc_on", "0");
                store.setStr("pc_hash", "");
                store.setStr("pc_salt", "");
                store.setStr("pc_pin_delete_at", "0");
                toast("Ребёнку исполнилось 18 лет: родительский контроль и PIN-код отключены");
            } else {
                toast(on[0] ? "Родительский контроль включён (режим " + modeOfAge(age) + ")"
                        : "Родительский контроль выключен");
            }
        }));
        Dialog pd = screen("Родительский контроль", body, true);
        pd.setOnDismissListener(x -> pcRefresh = null);
    }

    // ---------------------------------------------------------------- Погода

    String dobLabel(String dob) {
        if (dob == null || dob.length() < 10) return "Выбрать дату рождения";
        return dob.substring(8, 10) + "." + dob.substring(5, 7) + "." + dob.substring(0, 4);
    }

    String modeLabel(String dob) {
        int a = ageOf(dob);
        if (a < 0) return "Режим появится после выбора даты";
        if (a >= 18) return "Ребёнку " + a + " \u2014 контроль не действует (он до 18 лет)";
        String m = modeOfAge(a);
        return "Возраст: " + a + " \u00B7 режим " + m
                + ("Kids".equals(m) ? " (все ограничения включены)"
                : "Teenager".equals(m) ? " (история и пароли защищены)" : "");
    }

    void showWeatherSettings() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(8), dp(16), dp(24));
        body.addView(tv("Выберите сервис, который будет открываться по кнопке погоды на главной странице.", 14, sub));
        final String[] providers = {"yandex", "openmeteo", "custom"};
        final String[] labels = {"Яндекс.Погода", "Open-Meteo", "Своя ссылка"};
        String current = store.getStr("weather_provider", "yandex");
        final RadioGroup rg = new RadioGroup(this);
        for (int i = 0; i < providers.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(labels[i]);
            rb.setTextColor(text);
            rb.setTag(providers[i]);
            rb.setChecked(providers[i].equals(current));
            rg.addView(rb);
        }
        body.addView(rg);
        final EditText url = new EditText(this);
        url.setHint(tr("Ссылка на сайт погоды (https://...)"));
        url.setSingleLine(true);
        url.setTextColor(text);
        url.setHintTextColor(sub);
        url.setBackground(box(card, 14));
        url.setPadding(dp(16), dp(12), dp(16), dp(12));
        url.setText(store.getStr("weather_url", ""));
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(MATCH, WRAP);
        up.topMargin = dp(12);
        body.addView(url, up);
        final EditText key = new EditText(this);
        key.setHint(tr("API-ключ Яндекс.Погоды (необязательно)"));
        key.setSingleLine(true);
        key.setTextColor(text);
        key.setHintTextColor(sub);
        key.setBackground(box(card, 14));
        key.setPadding(dp(16), dp(12), dp(16), dp(12));
        key.setText(store.getStr("ya_key", ""));
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(MATCH, WRAP);
        kp.topMargin = dp(10);
        body.addView(key, kp);
        body.addView(bigButton("Сохранить", () -> {
            int checked = rg.getCheckedRadioButtonId();
            RadioButton selected = checked == -1 ? null : rg.findViewById(checked);
            String provider = selected == null ? "yandex" : String.valueOf(selected.getTag());
            String u = url.getText().toString().trim();
            if ("custom".equals(provider) && !(u.startsWith("https://") || u.startsWith("http://"))) {
                toast("Укажите корректную ссылку, начиная с https://");
                return;
            }
            store.setStr("weather_provider", provider);
            store.setStr("weather_url", u);
            store.setStr("ya_key", key.getText().toString().trim());
            toast("Настройки погоды сохранены");
        }));
        screen("Погода", body, true);
    }

    void chooseWallpaper() {
        LinearLayout choices=new LinearLayout(this);choices.setOrientation(LinearLayout.VERTICAL);
        String[] labels={"▧   Выбрать из галереи","◎   Сфотографировать","□   Убрать обои"};
        for(int k=0;k<labels.length;k++){final int which=k;TextView b=modernButton(labels[k],true);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(MATCH,WRAP);lp.bottomMargin=dp(9);choices.addView(b,lp);
            b.setOnClickListener(v->{if(which==0){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");startActivityForResult(i,96);}
                else if(which==1){Intent i=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);if(i.resolveActivity(getPackageManager())!=null)startActivityForResult(i,97);else toast("Камера недоступна");}
                else{store.setStr("wallpaper_path","");reloadMainUi();}((Dialog)v.getTag()).dismiss();});}
        Dialog d=modernDialog("▧","Обои","Выберите действие",choices,null,null,"Отмена",null);
        for(int i=0;i<choices.getChildCount();i++)choices.getChildAt(i).setTag(d);
    }

    void saveWallpaper(Bitmap bitmap) {
        if (bitmap == null) { toast("Не удалось получить изображение"); return; }
        try {
            File dir = new File(getFilesDir(), "wallpaper");
            if (!dir.exists()) dir.mkdirs();
            File target = new File(dir, "home.jpg");
            FileOutputStream out = new FileOutputStream(target);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out);
            out.close();
            store.setStr("wallpaper_path", target.getAbsolutePath());
            reloadMainUi();
            toast("Обои установлены");
        } catch (Exception e) { toast("Не удалось сохранить обои"); }
    }

    // ---------------------------------------------------------------- QR-код

    /** «Сканировать QR-код»: камера или фото из галереи. */
    void showQrScanner() {
        LinearLayout choices=new LinearLayout(this);choices.setOrientation(LinearLayout.HORIZONTAL);
        TextView camera=modernButton("◎\nКамера",true),gallery=modernButton("▧\nФото в галерее",true);
        choices.addView(camera,new LinearLayout.LayoutParams(0,dp(88),1f));
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(0,dp(88),1f);gp.leftMargin=dp(8);choices.addView(gallery,gp);
        Dialog d=modernDialog("▦","Сканирование QR-код","Выберите источник:",choices,null,null,"Отмена",null);
        camera.setOnClickListener(v->{d.dismiss();showQrCamera();});gallery.setOnClickListener(v->{d.dismiss();pickQrImage();});
    }

    void pickQrImage() {
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        i.setType("image/*");
        try {
            startActivityForResult(i, 95);
        } catch (Exception e) {
            try {
                Intent g = new Intent(Intent.ACTION_GET_CONTENT);
                g.setType("image/*");
                g.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(g, 95);
            } catch (Exception e2) {
                toast("Не удалось открыть галерею");
            }
        }
    }

    Bitmap loadBitmap(Uri uri, int max) throws IOException {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        InputStream in = getContentResolver().openInputStream(uri);
        if (in == null) throw new IOException("нет файла");
        BitmapFactory.decodeStream(in, null, o);
        in.close();
        int s = 1;
        while (Math.max(o.outWidth, o.outHeight) / s > max) s *= 2;
        BitmapFactory.Options o2 = new BitmapFactory.Options();
        o2.inSampleSize = s;
        in = getContentResolver().openInputStream(uri);
        if (in == null) throw new IOException("нет файла");
        Bitmap b = BitmapFactory.decodeStream(in, null, o2);
        in.close();
        return b;
    }

    void onQrImagePicked(final Uri uri) {
        toast("Ищем QR-код на фото\u2026");
        new Thread(() -> {
            String t = null;
            try {
                t = QrDecode.decode(loadBitmap(uri, 2400));
            } catch (Throwable e) {
                t = null;
            }
            final String res = t;
            ui.post(() -> {
                if (res == null) toast("QR-код на фото не найден");
                else handleQr(res);
            });
        }).start();
    }

    void showQrCamera() {
        if (!has(Manifest.permission.CAMERA)) {
            toast("Разрешите доступ к камере и нажмите «Сканировать QR-код» ещё раз");
            ask(new String[]{Manifest.permission.CAMERA}, 12);
            return;
        }
        final Dialog d = new Dialog(this, android.R.style.Theme_Material_NoActionBar_Fullscreen);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        final QrView qv = new QrView(this, new QrView.Listener() {
            @Override
            public void onText(String t) {
                d.dismiss();
                handleQr(t);
            }

            @Override
            public void onError() {
                d.dismiss();
                toast("Не удалось открыть камеру");
            }
        });
        root.addView(qv, new FrameLayout.LayoutParams(MATCH, MATCH));
        View frame = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.TRANSPARENT);
        g.setStroke(dp(3), Color.WHITE);
        g.setCornerRadius(dp(24));
        frame.setBackground(g);
        root.addView(frame, new FrameLayout.LayoutParams(dp(240), dp(240), Gravity.CENTER));
        TextView hint = tv("Наведите камеру на QR-код", 16, Color.WHITE);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(WRAP, WRAP,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        hp.bottomMargin = dp(80);
        root.addView(hint, hp);
        TextView close = tv("\u2715", 24, Color.WHITE);
        close.setPadding(dp(18), dp(18), dp(18), dp(18));
        close.setOnClickListener(v -> d.dismiss());
        root.addView(close, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.START));
        d.setContentView(root);
        d.setOnDismissListener(x -> qv.release());
        d.show();
    }

    void handleQr(final String t) {
        String low = t.trim().toLowerCase(Locale.ROOT);
        if (low.startsWith("http://") || low.startsWith("https://")) {
            go(t.trim());
            return;
        }
        builder().setTitle(tr("QR-код"))
                .setMessage(t)
                .setPositiveButton(tr("Перейти на страницу"), (d, w) -> go(t))
                .setNeutralButton(tr("Открыть в приложении"), (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(t)));
                    } catch (Exception e) {
                        toast("Нет приложения для этой ссылки");
                    }
                })
                .setNegativeButton(tr("Копировать"), (d, w) -> copy(t))
                .show();
    }

    // ---------------------------------------------------------------- обновление браузера (GitHub Releases)

    final Set<String> autoOpen = new HashSet<String>();

    String ghRepo() {
        String r = BuildConfig.GH_REPO;
        if (r == null || r.isEmpty()) r = store.getStr("gh_repo", "");
        return r == null ? "" : r.trim();
    }

    int[] verParts(String v) {
        String[] p = v.replaceAll("[^0-9.]", "").split("\\.");
        int[] r = new int[4];
        for (int i = 0; i < 4; i++) {
            try {
                r[i] = i < p.length ? Integer.parseInt(p[i]) : 0;
            } catch (Exception e) {
                r[i] = 0;
            }
        }
        return r;
    }

    boolean isNewer(String remote, String local) {
        int[] a = verParts(remote);
        int[] b = verParts(local);
        for (int i = 0; i < 4; i++) {
            if (a[i] != b[i]) return a[i] > b[i];
        }
        return false;
    }

    /** Ищет в релизах GitHub новую версию с APK и показывает кнопку «Обновить браузер». */
    void checkUpdate(final LinearLayout holder) {
        final String repo = ghRepo();
        holder.removeAllViews();
        if (repo.isEmpty()) {
            holder.addView(tv("Чтобы проверять обновления, укажите репозиторий GitHub (владелец/название):", 13, sub));
            final EditText in = new EditText(this);
            in.setHint(tr("например, ivan/HerBrowser"));
            in.setSingleLine(true);
            in.setTextColor(text);
            in.setHintTextColor(sub);
            in.setBackground(box(card, 14));
            in.setPadding(dp(16), dp(12), dp(16), dp(12));
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(MATCH, WRAP);
            ip.topMargin = dp(8);
            holder.addView(in, ip);
            holder.addView(bigButton("Сохранить и проверить", () -> {
                String v = in.getText().toString().trim();
                if (!v.matches("[\\w.\\-]+/[\\w.\\-]+")) {
                    toast("Введите так: владелец/название");
                    return;
                }
                store.setStr("gh_repo", v);
                checkUpdate(holder);
            }));
            return;
        }
        holder.addView(tv("Проверяем обновления\u2026", 14, sub));
        new Thread(() -> {
            String tag = null;
            String url = null;
            boolean failed = false;
            try {
                Map<String, String> h = new HashMap<String, String>();
                h.put("Accept", "application/vnd.github+json");
                JSONArray arr = new JSONArray(Net.get("https://api.github.com/repos/" + repo + "/releases?per_page=15", "HerBrowser", h));
                for (int i = 0; i < arr.length() && url == null; i++) {
                    JSONObject r = arr.getJSONObject(i);
                    if (r.optBoolean("draft") || r.optBoolean("prerelease")) continue;
                    JSONArray as = r.optJSONArray("assets");
                    if (as == null) continue;
                    for (int k = 0; k < as.length(); k++) {
                        JSONObject a = as.getJSONObject(k);
                        if (a.optString("name").toLowerCase(Locale.ROOT).endsWith(".apk")) {
                            url = a.optString("browser_download_url");
                            tag = r.optString("tag_name", a.optString("name"));
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                failed = true;
            }
            final String fTag = tag;
            final String fUrl = url;
            final boolean fFailed = failed;
            ui.post(() -> {
                holder.removeAllViews();
                if (fFailed) {
                    holder.addView(tv("Не удалось проверить обновления. Проверьте интернет и что репозиторий " + repo + " открыт (public).", 13, PINK));
                    holder.addView(bigButton("Проверить ещё раз", () -> checkUpdate(holder)));
                } else if (fUrl == null) {
                    holder.addView(tv("Релизов с APK пока нет.", 14, sub));
                } else if (isNewer(fTag, VERSION)) {
                    TextView t = tv("Доступна новая версия: " + fTag.replaceAll("^[vV]", ""), 16, text);
                    t.setTypeface(null, Typeface.BOLD);
                    holder.addView(t);
                    holder.addView(tv("HerBrowser 1.9: обновлены экраны и навигация, добавлена отдельная кнопка проверки обновлений, улучшены уведомления и показ информации о версии. Защита WebView Safe Browsing доступна на поддерживаемых устройствах.", 13, sub));
                    holder.addView(bigButton("Обновить приложение", () -> confirmUpdate(fUrl)));
                } else {
                    holder.addView(tv("\u2705 У вас последняя версия", 14, accent));
                }
            });
        }).start();
    }

    /** Показывает список изменений и предупреждение о ручном возврате на старую версию. */
    void confirmUpdate(final String url) {
        modernDialog("✨", "HerBrowser 1.9 — что нового",
                "ДОБАВЛЕНО\\n• Обновлённые экраны и элементы интерфейса.\\n• Кнопка ручной проверки обновлений в разделе «О приложении».\\n• Версия 1.9 и обновлённые сведения о выпуске.\\n\\nУЛУЧШЕНО\\n• Уведомления сайтов показываются, пока HerBrowser открыт.\\n• Нижняя панель получила более лёгкое полупрозрачное оформление.\\n• Обновлена заставка приложения.\\n\\nБЕЗОПАСНОСТЬ\\n• Сохранены предупреждения перед открытием потенциально опасных файлов и небезопасных HTTP-страниц.\\n• Safe Browsing включается средствами Android WebView на поддерживаемых устройствах.\\n\\nВНИМАНИЕ: после обновления вернуться на старую версию можно только удалив HerBrowser и установив старую версию заново. При удалении приложения локальные данные могут быть потеряны. Установка старой версии поверх новой может быть запрещена Android.",
                null, "Да, я обновлю", () -> startUpdate(url),
                "Нет, не хочу обновлять!", null);
    }

    /** Загружает APK в приватный кэш и передаёт его Android Package Installer. */
    void startUpdate(String url) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            modernDialog("🔐", "Нужно разрешение",
                    "Разрешите HerBrowser устанавливать обновления. После возврата нажмите «Обновить приложение» ещё раз.",
                    null, "Открыть настройки", () -> {
                        startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + getPackageName())));
                    }, "Отмена", null);
            return;
        }
        final Dialog progressDialog = new Dialog(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(22), dp(22), dp(22), dp(22));
        panel.setBackground(modernPanel());
        TextView title = tv("Обновление HerBrowser", 19, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        panel.addView(title);
        TextView status = tv("Подготовка загрузки…", 14, 0xFFEAD9FF);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(MATCH, WRAP);
        stp.topMargin = dp(10);
        panel.addView(status, stp);
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgressTintList(ColorStateList.valueOf(0xFFB66BFF));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(MATCH, dp(8));
        bp.topMargin = dp(16);
        panel.addView(bar, bp);
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setContentView(panel);
        progressDialog.setCancelable(false);
        Window win = progressDialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setLayout((int)(getResources().getDisplayMetrics().widthPixels * .88f), WRAP);
        }
        progressDialog.show();
        if (win != null) win.setLayout((int)(getResources().getDisplayMetrics().widthPixels * .88f), WRAP);

        new Thread(() -> {
            File apk = new File(getCacheDir(), "herbrowser-update.apk");
            HttpURLConnection connection = null;
            boolean ok = false;
            String error = "Не удалось загрузить обновление";
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(30000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent", "HerBrowser/" + VERSION);
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
                int total = connection.getContentLength();
                try (InputStream in = connection.getInputStream();
                     FileOutputStream out = new FileOutputStream(apk)) {
                    byte[] buffer = new byte[16384];
                    long done = 0;
                    int count;
                    while ((count = in.read(buffer)) != -1) {
                        out.write(buffer, 0, count);
                        done += count;
                        if (total > 0) {
                            final int pct = (int)Math.min(100, done * 100 / total);
                            ui.post(() -> {
                                bar.setProgress(pct);
                                status.setText(tr("Загрузка обновления… ") + pct + "%");
                            });
                        } else {
                            final String size = fmtSize(done);
                            ui.post(() -> status.setText(tr("Загружено ") + size));
                        }
                    }
                    out.flush();
                }
                if (!apk.exists() || apk.length() < 1024) throw new IOException("Файл обновления пуст");
                ok = true;
            } catch (Exception e) {
                error = e.getMessage() == null ? error : e.getMessage();
            } finally {
                if (connection != null) connection.disconnect();
            }
            final boolean downloaded = ok;
            final String failure = error;
            ui.post(() -> {
                if (isFinishing()) return;
                if (!downloaded) {
                    progressDialog.dismiss();
                    modernDialog("⚠️", "Не удалось обновить приложение", failure,
                            null, "Повторить", () -> startUpdate(url), "Закрыть", null);
                    return;
                }
                status.setText(tr("Проверяем пакет и запускаем установщик…"));
                bar.setProgress(100);
                try {
                    installUpdatePackage(apk);
                    progressDialog.dismiss();
                } catch (Exception e) {
                    progressDialog.dismiss();
                    modernDialog("⚠️", "Ошибка установщика",
                            e.getMessage() == null ? "Не удалось передать обновление Android." : e.getMessage(),
                            null, "Повторить", () -> startUpdate(url), "Закрыть", null);
                }
            });
        }).start();
    }

    /** PackageInstaller открывает системное подтверждение, не заставляя искать APK вручную. */
    void installUpdatePackage(File apk) throws IOException {
        PackageInstaller installer = getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(getPackageName());
        int sessionId = installer.createSession(params);
        PackageInstaller.Session session = null;
        try {
            session = installer.openSession(sessionId);
            try (InputStream in = new FileInputStream(apk);
                 OutputStream out = session.openWrite("herbrowser-update", 0, apk.length())) {
                byte[] buffer = new byte[16384];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                session.fsync(out);
            }
            Intent callback = new Intent(this, InstallStatusReceiver.class);
            callback.setAction(InstallStatusReceiver.ACTION);
            callback.putExtra(InstallStatusReceiver.EXTRA_SESSION, sessionId);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent pending = PendingIntent.getBroadcast(this, sessionId, callback, flags);
            session.commit(pending.getIntentSender());
        } catch (Exception e) {
            try { installer.abandonSession(sessionId); } catch (Exception ignored) {}
            if (e instanceof IOException) throw (IOException)e;
            throw new IOException("Не удалось запустить установщик: " + e.getMessage(), e);
        } finally {
            if (session != null) session.close();
        }
    }

    // ---------------------------------------------------------------- загрузки файлов

    static final String[] UNKNOWN_EXT = {"bin", "bit", "dat", "tmp", "php", "asp", "aspx", "jsp",
            "cgi", "ashx", "download", "file"};

    String mimeFromName(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        int i = n.lastIndexOf('.');
        String e = i >= 0 ? n.substring(i + 1) : "";
        if (e.equals("apk")) return APK_MIME;
        if (e.equals("ts")) return "video/mp2t";
        String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(e);
        return m == null ? "application/octet-stream" : m;
    }

    String dirFor(String mime) {
        String m = mime == null ? "" : mime;
        if (m.startsWith("image/")) return Environment.DIRECTORY_PICTURES;
        if (m.startsWith("video/")) return Environment.DIRECTORY_MOVIES;
        if (m.startsWith("audio/")) return Environment.DIRECTORY_MUSIC;
        return Environment.DIRECTORY_DOWNLOADS;
    }

    String extOf(String name) {
        int i = name.lastIndexOf('.');
        return (i >= 0 && i < name.length() - 1) ? name.substring(i + 1).toLowerCase(Locale.ROOT) : "";
    }

    boolean isUnknownExt(String ex) {
        if (ex.isEmpty()) return true;
        for (String u : UNKNOWN_EXT) if (u.equals(ex)) return true;
        return false;
    }

    String family(String mime) {
        if (APK_MIME.equals(mime)) return "apk";
        int i = mime.indexOf('/');
        return i > 0 ? mime.substring(0, i) : mime;
    }

    boolean at(byte[] b, int n, int off, String s) {
        if (n < off + s.length()) return false;
        for (int i = 0; i < s.length(); i++) if (b[off + i] != (byte) s.charAt(i)) return false;
        return true;
    }

    boolean contains(byte[] b, int n, String s) {
        int m = s.length();
        outer:
        for (int i = 0; i + m <= n; i++) {
            for (int j = 0; j < m; j++) if (b[i + j] != (byte) s.charAt(j)) continue outer;
            return true;
        }
        return false;
    }

    /** Определяет тип файла по первым байтам (фото, видео, музыка, приложение и т. д.). */
    String sniffExt(byte[] b, int n) {
        if (n < 4) return null;
        int b0 = b[0] & 0xFF, b1 = b[1] & 0xFF, b2 = b[2] & 0xFF, b3 = b[3] & 0xFF;
        if (b0 == 0x89 && at(b, n, 1, "PNG")) return "png";
        if (b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF) return "jpg";
        if (at(b, n, 0, "GIF8")) return "gif";
        if (at(b, n, 0, "RIFF") && at(b, n, 8, "WEBP")) return "webp";
        if (at(b, n, 0, "RIFF") && at(b, n, 8, "WAVE")) return "wav";
        if (at(b, n, 0, "%PDF")) return "pdf";
        if (at(b, n, 4, "ftyp")) {
            if (at(b, n, 8, "M4A ")) return "m4a";
            if (at(b, n, 8, "qt  ")) return "mov";
            if (at(b, n, 8, "3gp")) return "3gp";
            if (at(b, n, 8, "heic") || at(b, n, 8, "heix") || at(b, n, 8, "mif1")) return "heic";
            return "mp4";
        }
        if (at(b, n, 0, "ID3") || (b0 == 0xFF && (b1 & 0xE0) == 0xE0)) return "mp3";
        if (at(b, n, 0, "OggS")) return "ogg";
        if (at(b, n, 0, "fLaC")) return "flac";
        if (b0 == 0x1A && b1 == 0x45 && b2 == 0xDF && b3 == 0xA3) {
            return contains(b, Math.min(n, 64), "webm") ? "webm" : "mkv";
        }
        if (b0 == 'P' && b1 == 'K' && b2 == 3 && b3 == 4) {
            return contains(b, n, "AndroidManifest.xml") ? "apk" : "zip";
        }
        if (at(b, n, 0, "Rar!")) return "rar";
        if (b0 == 0x1F && b1 == 0x8B) return "gz";
        if (b0 == '7' && b1 == 'z' && b2 == 0xBC && b3 == 0xAF) return "7z";
        if (at(b, n, 0, "<!DO") || at(b, n, 0, "<!do") || at(b, n, 0, "<htm") || at(b, n, 0, "<HTM")) return "html";
        return null;
    }

    /** Имя файла без «.bin»: расширение берётся из заголовков и из самого файла. */
    String finalName(String url, String cd, String mime, byte[] head, int n) {
        String name = URLUtil.guessFileName(url, cd, mime);
        String ex = extOf(name);
        String sn = sniffExt(head, n);
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        if (sn != null) {
            String curMime = mimeFromName(name);
            boolean unknown = isUnknownExt(ex) || curMime.equals("application/octet-stream");
            boolean differs = !family(curMime).equals(family(mimeFromName("x." + sn)));
            if (unknown || differs) name = base + "." + sn;
        } else if (isUnknownExt(ex) && mime != null) {
            String fm = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime);
            if (fm != null) name = base + "." + fm;
        }
        String e2 = extOf(name);
        if (e2.equals("bin") || e2.equals("bit")) name = name.substring(0, name.lastIndexOf('.'));
        name = safeName(name);
        return name.isEmpty() ? "file" : name;
    }

    void startDownload(final String url, final String ua, final String cd, final String mime) {
        if (!url.startsWith("http")) {
            toast("Этот тип загрузки не поддерживается");
            return;
        }
        final String cookie = CookieManager.getInstance().getCookie(url);
        final Dl dl = new Dl();
        active.add(dl);
        toast("Загрузка началась");
        new Thread(() -> {
            Out o = null;
            boolean ok = false;
            String err = null;
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(url).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(30000);
                c.setInstanceFollowRedirects(true);
                if (ua != null) c.setRequestProperty("User-Agent", ua);
                if (cookie != null) c.setRequestProperty("Cookie", cookie);
                int code = c.getResponseCode();
                if (code >= 400) throw new IOException("HTTP " + code);
                String rcd = c.getHeaderField("Content-Disposition");
                String rct = c.getContentType();
                if (rct != null && rct.contains(";")) rct = rct.substring(0, rct.indexOf(';')).trim();
                long total = c.getContentLength();
                InputStream in = c.getInputStream();
                byte[] head = new byte[65536];
                int hn = 0;
                int r;
                while (hn < head.length && (r = in.read(head, hn, head.length - hn)) > 0) hn += r;
                String name = finalName(url, rcd != null ? rcd : cd, rct != null ? rct : mime, head, hn);
                dl.name = name;
                String mt = mimeFromName(name);
                if (mt.equals("application/octet-stream") && rct != null) mt = rct;
                o = openOut(name, mt);
                o.os.write(head, 0, hn);
                long done = hn;
                byte[] buf = new byte[64 * 1024];
                while ((r = in.read(buf)) > 0) {
                    if (dl.cancel) throw new IOException("Отменено");
                    o.os.write(buf, 0, r);
                    done += r;
                    dl.status = total > 0 ? "Загрузка\u2026 " + (done * 100 / total) + "%"
                            : "Загрузка\u2026 " + fmtSize(done);
                }
                ok = true;
            } catch (Exception e) {
                err = e.getMessage() == null ? e.toString() : e.getMessage();
            } finally {
                if (c != null) c.disconnect();
            }
            final Out fo = o;
            final boolean fok = ok;
            final String ferr = err;
            if (fo != null) closeOut(fo, fok);
            ui.post(() -> {
                active.remove(dl);
                if (fok && fo != null) {
                    String[] entry = fo.uri != null
                            ? new String[]{dl.name, fo.uri.toString(), "uri"}
                            : new String[]{dl.name, fo.file.getPath(), "path"};
                    store.add("downloads", entry, 200);
                    toast("Готово: " + dl.name);
                    if (autoOpen.remove(url)) openEntryNow(entry);
                } else if (!dl.cancel) {
                    toast("Не удалось скачать: " + ferr);
                }
            });
        }).start();
    }

    // старые записи (скачанные через системный загрузчик)
    String downloadStatus(long id) {
        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        Cursor c = null;
        try {
            c = dm.query(new DownloadManager.Query().setFilterById(id));
            if (c != null && c.moveToFirst()) {
                int st = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                if (st == DownloadManager.STATUS_SUCCESSFUL) return "Готово \u2014 нажмите, чтобы открыть";
                if (st == DownloadManager.STATUS_FAILED) return "Ошибка загрузки";
                return "Загрузка\u2026";
            }
        } catch (Exception e) {
            // ниже вернём "недоступен"
        } finally {
            if (c != null) c.close();
        }
        return "Файл недоступен";
    }

    String kindOf(String[] it) {
        return it.length > 2 ? it[2] : "dm";
    }

    String entryStatus(String[] it) {
        if ("dm".equals(kindOf(it))) return downloadStatus(Long.parseLong(it[1]));
        return "Готово \u2014 нажмите, чтобы открыть";
    }

    void openEntry(final String[] it) {
        String ex = extOf(it[0]);
        if (ex.equals("html") || ex.equals("htm")) {
            builder().setTitle(tr("\uD83D\uDEAB Файл HTML может быть опасным"))
                    .setMessage(tr("Такие файлы могут содержать вредоносные страницы, могут быть злоумышленники."))
                    .setPositiveButton(tr("Не открывать (рекомендую)"), null)
                    .setNegativeButton(tr("Рискнуть для проверки (не советую)"), (d, w) -> openEntryNow(it))
                    .show();
            return;
        }
        openEntryNow(it);
    }

    void openEntryNow(String[] it) {
        String k = kindOf(it);
        if (APK_MIME.equals(mimeFromName(it[0]))) {
            if (pcActive() && pcBlocks("install")) {
                toast("Установка запрещена родительским контролем");
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle(tr("⚠️ Проверьте APK перед установкой"))
                    .setMessage(tr("Устанавливайте приложения только из источников, которым доверяете. HerBrowser не является антивирусом и не может гарантировать, что файл безопасен. Android и Google Play Protect могут выполнить дополнительную проверку."))
                    .setPositiveButton(tr("Продолжить к проверке Android"), (d, w) -> launchEntryAfterWarning(it))
                    .setNegativeButton(tr("Не устанавливать"), null)
                    .show();
            return;
        }
        launchEntryAfterWarning(it);
    }

    void launchEntryAfterWarning(String[] it) {
        String k = kindOf(it);
        String mime = mimeFromName(it[0]);
        Uri u;
        try {
            if ("dm".equals(k)) {
                DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                long id = Long.parseLong(it[1]);
                u = dm.getUriForDownloadedFile(id);
                if (mime.equals("application/octet-stream")) {
                    String m = dm.getMimeTypeForDownloadedFile(id);
                    if (m != null) mime = m;
                }
            } else if ("uri".equals(k)) {
                u = Uri.parse(it[1]);
            } else {
                u = Uri.fromFile(new File(it[1]));
            }
        } catch (Exception e) {
            u = null;
        }
        if (u == null) {
            toast("Файл ещё не загружен или удалён");
            return;
        }
        if (APK_MIME.equals(mime) && Build.VERSION.SDK_INT >= 26
                && !getPackageManager().canRequestPackageInstalls()) {
            toast("Разрешите HerБраузеру устанавливать приложения и откройте файл ещё раз");
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(u, mime);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            toast("Нет приложения для открытия этого файла");
        }
    }

    void deleteEntry(String[] it) {
        String k = kindOf(it);
        try {
            if ("dm".equals(k)) {
                ((DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE)).remove(Long.parseLong(it[1]));
            } else if ("uri".equals(k)) {
                Uri du = Uri.parse(it[1]);
                if (DocumentsContract.isDocumentUri(this, du)) {
                    DocumentsContract.deleteDocument(getContentResolver(), du);
                } else {
                    getContentResolver().delete(du, null, null);
                }
            } else {
                new File(it[1]).delete();
            }
        } catch (Exception e) {
            // запись всё равно уберём
        }
    }

    // ---------------------------------------------------------------- запись файла в «Загрузки», «Фото», «Видео», «Музыку»

    File uniqueFile(File folder, String name) {
        File f = new File(folder, name);
        int n = 1;
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ex = dot > 0 ? name.substring(dot) : "";
        while (f.exists()) f = new File(folder, base + " (" + (n++) + ")" + ex);
        return f;
    }

    Out openOut(String name, String mime) throws Exception {
        Out o = new Out();
        String tree = store.getStr("dl_tree", "");
        if (!tree.isEmpty()) {
            try {
                Uri tu = Uri.parse(tree);
                Uri parent = DocumentsContract.buildDocumentUriUsingTree(tu, DocumentsContract.getTreeDocumentId(tu));
                Uri f = DocumentsContract.createDocument(getContentResolver(), parent, mime, name);
                if (f != null) {
                    o.uri = f;
                    o.doc = true;
                    o.os = getContentResolver().openOutputStream(f);
                    return o;
                }
            } catch (Exception e) {
                // выбранная папка недоступна: сохраняем в стандартную
            }
        }
        String dir = dirFor(mime);
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put(MediaStore.MediaColumns.RELATIVE_PATH, dir + "/HerBrowser");
            cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri coll;
            if (Environment.DIRECTORY_MOVIES.equals(dir)) coll = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            else if (Environment.DIRECTORY_MUSIC.equals(dir)) coll = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            else if (Environment.DIRECTORY_PICTURES.equals(dir)) coll = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            else coll = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
            o.uri = getContentResolver().insert(coll, cv);
            if (o.uri == null) throw new IOException("Не удалось создать файл");
            o.os = getContentResolver().openOutputStream(o.uri);
        } else {
            File base = has(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    ? Environment.getExternalStoragePublicDirectory(dir)
                    : getExternalFilesDir(dir);
            File folder = new File(base, "HerBrowser");
            folder.mkdirs();
            o.file = uniqueFile(folder, name);
            o.os = new FileOutputStream(o.file);
        }
        return o;
    }

    void closeOut(Out o, boolean ok) {
        try {
            o.os.close();
        } catch (Exception e) {
            // игнорируем
        }
        try {
            if (o.doc) {
                if (!ok) DocumentsContract.deleteDocument(getContentResolver(), o.uri);
            } else if (o.uri != null) {
                if (ok) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    getContentResolver().update(o.uri, cv, null, null);
                } else {
                    getContentResolver().delete(o.uri, null, null);
                }
            } else if (o.file != null) {
                if (ok) MediaScannerConnection.scanFile(this, new String[]{o.file.getPath()}, null, null);
                else o.file.delete();
            }
        } catch (Exception e) {
            // игнорируем
        }
    }
}
