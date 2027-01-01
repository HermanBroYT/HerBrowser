package com.herbrowser.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

abstract class Base extends Activity {

    /** Применяет сохранённый язык до создания экранов Activity. */
    @Override
    protected void attachBaseContext(Context newBase) {
        String language = newBase.getSharedPreferences("herbrowser", Context.MODE_PRIVATE)
                .getString("app_language", "ru");
        Locale locale = "en-US".equals(language) ? Locale.US : new Locale("ru");
        Locale.setDefault(locale);
        Configuration config = new Configuration(newBase.getResources().getConfiguration());
        if (Build.VERSION.SDK_INT >= 17) config.setLocale(locale);
        else config.locale = locale;
        super.attachBaseContext(newBase.createConfigurationContext(config));
    }

    /** Russian-to-English UI dictionary used when English is selected. */
    String tr(String value) {
        if (value == null || !"en-US".equals(getSharedPreferences("herbrowser", MODE_PRIVATE).getString("app_language", "ru"))) return value;
        String[][] pairs = {
            {"Настройки","Settings"},{"Оформление","Appearance"},{"Память","Storage"},{"Уведомления сайтов","Website notifications"},{"Экономия аккумулятора","Battery saver"},{"Погода","Weather"},{"Безопасность","Security"},{"Язык","Language"},{"О приложении","About"},{"Правила использования","Usage rules"},{"Безопасное и ответственное использование браузера","Safe and responsible browser use"},
            {"Пожалуйста, прочитайте правила перед использованием браузера. Они помогают защитить ваши данные и сделать работу в интернете безопаснее.","Please read these rules before using the browser. They help protect your data and make browsing safer."},
            {"1. Соблюдайте законы","1. Follow the law"},{"Используйте браузер законно и уважайте права других людей.","Use the browser lawfully and respect other people's rights."},
            {"2. Берегите личные данные","2. Protect personal data"},{"Не публикуйте адрес, номер телефона, пароли, документы и другие личные сведения на неизвестных сайтах.","Do not post your address, phone number, passwords, documents or other personal information on unfamiliar websites."},
            {"3. Проверяйте адрес сайта","3. Check website addresses"},{"Перед вводом пароля или оплатой убедитесь, что адрес сайта правильный. Остерегайтесь поддельных страниц и подозрительных ссылок.","Before entering a password or paying, make sure the website address is correct. Beware of fake pages and suspicious links."},
            {"4. Используйте надёжные пароли","4. Use strong passwords"},{"Не сообщайте пароли другим людям. Для разных важных сервисов используйте разные пароли и блокировку устройства.","Do not share passwords. Use different passwords for important services and keep your device locked."},
            {"5. Осторожно с загрузками","5. Be careful with downloads"},{"Скачивайте файлы только из источников, которым доверяете. Проверяйте файлы средствами Android и Google Play Protect. HerBrowser не является антивирусом.","Download files only from sources you trust. Check files with Android and Google Play Protect. HerBrowser is not an antivirus."},
            {"6. Разрешения — только по необходимости","6. Grant permissions only when needed"},{"Предоставляйте сайтам доступ к камере, микрофону и местоположению только тогда, когда это действительно нужно.","Give websites access to your camera, microphone and location only when it is necessary."},
            {"7. Защищайте устройство","7. Protect your device"},{"Устанавливайте обновления Android и приложений. Не отключайте системные средства защиты без необходимости.","Install Android and app updates. Do not disable system security features unnecessarily."},
            {"8. Уважайте других","8. Respect others"},{"Не используйте браузер для мошенничества, травли, угроз, нарушения авторских прав или распространения вредоносных материалов.","Do not use the browser for fraud, harassment, threats, copyright infringement or spreading harmful material."},
            {"9. Родительский контроль","9. Parental controls"},{"Если на устройстве включён родительский контроль, не пытайтесь обходить установленные ограничения. Обратитесь к родителю или ответственному взрослому.","If parental controls are enabled on the device, do not try to bypass them. Ask a parent or responsible adult for help."},
            {"10. Помните о приватности","10. Remember your privacy"},{"Очистка истории на устройстве не удаляет сведения, которые могли сохранить посещённые сайты или интернет-провайдер.","Clearing history on your device does not delete information that visited websites or your internet provider may have retained."},
            {"11. Проверяйте информацию","11. Verify information"},{"Не доверяйте автоматически сообщениям, рекламе и неизвестным источникам. Сверяйте важные сведения с надёжными источниками.","Do not automatically trust messages, ads or unknown sources. Check important information against reliable sources."},
            {"12. Сообщайте о проблемах","12. Report problems"},{"Если заметили ошибку, подозрительную страницу или проблему безопасности, прекратите взаимодействие с сайтом и сообщите ответственному взрослому или разработчику.","If you notice an error, suspicious page or security issue, stop interacting with the website and tell a responsible adult or the developer."},
            {"Продолжая пользоваться HerBrowser, вы подтверждаете, что ознакомились с этими рекомендациями. Правила не заменяют законы, условия сайтов и системные настройки безопасности Android.","By continuing to use HerBrowser, you acknowledge these recommendations. They do not replace laws, website terms or Android security settings."},
            {"Меню","Menu"},{"Уведомления","Notifications"},{"Родительский контроль","Parental controls"},
            {"Добро пожаловать!","Welcome!"},{"Добро пожаловать в HerBrowser! Браузер для комфортной работы, поиска и просмотра любимых сайтов.","Welcome to HerBrowser! A browser for comfortable browsing, searching and visiting your favorite websites."},
            {"Разрешения","Permissions"},{"Чтобы сайты и функции браузера работали полноценно, выберите нужные разрешения. Это можно сделать и позже.","Choose the permissions needed for websites and browser features. You can also do this later."},
            {"Камера","Camera"},{"Местоположение","Location"},{"Микрофон","Microphone"},{"Разрешить","Allow"},
            {"Память и сохранённые данные","Storage and saved data"},{"Оформление","Appearance"},{"Настройки","Settings"},
            {"Безопасность и защита","Security and protection"},{"Обновление HerBrowser","HerBrowser update"},
            {"Что нового","What's new"},{"Добавлено","Added"},{"Исправлено","Fixed"},
            {"Да, я обновлю","Yes, update"},{"Нет, не хочу обновлять!","No, don't update!"},
            {"Добро пожаловать","Welcome"},{"Приятного просмотра!","Enjoy browsing!"},
            {"Тема и свои цвета","Theme and custom colors"},{"Кэш и сохранённые данные","Cache and saved data"},{"Сайты и мессенджеры","Websites and messengers"},{"Включать при низком заряде","Enable at low battery"},{"Яндекс.Погода слева вверху","Yandex Weather at the top left"},{"Родительский контроль, защита, установки","Parental controls, protection and installs"},{"Русский и English (United States)","Russian and English (United States)"},{"Версия и сведения","Version and information"},
            {"Назад","Back"},{"Вперёд","Forward"},{"Поиск","Search"},{"Вкладки","Tabs"},{"Меню","Menu"},{"Главный экран (Домой)","Home screen"},{"Новая вкладка","New tab"},{"Закладки","Bookmarks"},{"История","History"},{"Загрузки","Downloads"},{"Пароли","Passwords"},{"Сохранённые пароли","Saved passwords"},{"Сохранённые страницы","Saved pages"},{"Избранное","Favorites"},
            {"Да","Yes"},{"Нет","No"},{"Отмена","Cancel"},{"Готово","Done"},{"Сохранить","Save"},{"Сохранить и проверить","Save and check"},{"Удалить","Delete"},{"Очистить","Clear"},{"Очистить историю","Clear history"},{"Очистить историю?","Clear history?"},{"Очистить кэш","Clear cache"},{"Понятно","Got it"},{"Продолжить","Continue"},{"Пропустить","Skip"},{"Повторить","Retry"},{"Проверить ещё раз","Check again"},{"Открыть","Open"},{"Скрыть","Hide"},{"Показать","Show"},{"Копировать","Copy"},{"Скопировано","Copied"},{"Поделиться","Share"},
            {"Оформление, безопасность, погода","Appearance, security and weather"},{"Основной цвет","Primary color"},{"Цвет фона","Background color"},{"Выбрать цвет","Choose color"},{"Выбор цвета","Color picker"},{"Сбросить цвета","Reset colors"},{"Светлая","Light"},{"Тёмная","Dark"},{"Системная","System"},{"Режим","Mode"},{"Красный","Red"},{"Оранжевый","Orange"},{"Жёлтый","Yellow"},{"Зелёный","Green"},{"Бирюзовый","Turquoise"},{"Синий","Blue"},{"Фиолетовый","Purple"},{"Розовый","Pink"},{"Белый","White"},{"Чёрный","Black"},{"Серый","Gray"},{"Голубой","Light blue"},{"Мятный","Mint"},{"Бежевый","Beige"},{"Коричневый","Brown"},{"Индиго","Indigo"},{"Сиреневый","Lilac"},
            {"Изменить язык?","Change language?"},{"🌐  Язык HerBrowser","🌐  HerBrowser language"},{"Вы точно хотите, чтобы язык изменился?\nHerBrowser перезапустится и применит выбранный язык.","Are you sure you want to change the language?\nHerBrowser will restart and apply the selected language."},{"Русский","Russian"},{"🇷🇺  Русский","🇷🇺  Russian"},{"🇺🇸  English (United States)","🇺🇸  English (United States)"},
            {"Безопасность","Security"},{"Родительский контроль","Parental controls"},{"Запретить ребёнку","Child restrictions"},{"Запрещённые сайты","Blocked websites"},{"Кто вы","Who are you?"},{"Мама","Mother"},{"Папа","Father"},{"Родитель","Parent"},{"Ваше имя","Your name"},{"Укажите ваше имя","Enter your name"},{"Возраст: ","Age: "},{"Выбрать дату рождения","Choose date of birth"},{"▦  Дата рождения ребёнка (необязательно)","▦  Child's date of birth (optional)"},{"Добавить сайт в запрещённые","Add website to blocklist"},{"Адрес сайта, например example.com","Website address, e.g. example.com"},{"Очистить историю браузера","Clear browser history"},{"Удалять установки (загрузки)","Delete installations (downloads)"},{"Удалять пароли","Delete passwords"},{"Запретить создание приватных вкладок","Block private tabs"},{"Запретить установку APK-файлов без разрешения родителя","Require parental approval to install APK files"},{"Установка запрещена родительским контролем","Installation blocked by parental controls"},{"Установите PIN-код родителя","Set parent PIN"},{"Введите PIN-код","Enter PIN"},{"Придумайте PIN-код (4–8 цифр)","Create a PIN (4–8 digits)"},{"Повторите PIN-код","Confirm PIN"},{"Неверный PIN-код","Incorrect PIN"},{"PIN-код установлен","PIN set"},{"PIN-коды не совпадают","PINs do not match"},{"PIN-код должен быть из 4–8 цифр","PIN must contain 4–8 digits"},
            {"Нужна блокировка экрана","Screen lock required"},{"Вход по блокировке экрана телефона","Use your phone's screen lock"},{"Защита приложений паролем","Protect app with a password"},{"Защита приложения выключена","App protection is off"},{"Защита включена: при входе нужна блокировка экрана","Protection enabled: screen lock required at launch"},{"Подтвердите блокировку экрана","Confirm screen lock"},{"Подтвердите, что это вы","Confirm it's you"},{"Показать пароль","Show password"},{"Копировать пароль","Copy password"},{"Копировать имя","Copy username"},{"Удалить пароль?","Delete password?"},{"Пароль открыт","Password revealed"},{"Пароль сохранён","Password saved"},{"Добавление нового пароля","Add new password"},{"Сохраните данные для быстрого входа","Save your details for quick sign-in"},{"Имя пользователя","Username"},{"Введите сайт и пароль","Enter website and password"},
            {"Загрузка","Download"},{"Загрузка началась","Download started"},{"Загружено ","Downloaded "},{"Ошибка загрузки","Download error"},{"Файл недоступен","File unavailable"},{"Файл ещё не загружен или удалён","File has not been downloaded or was deleted"},{"⚠️ Проверьте APK перед установкой","⚠️ Check the APK before installing"},{"Проверяем пакет и запускаем установщик…","Checking package and starting installer…"},{"Не устанавливать","Do not install"},{"Ограничение действует внутри HerBrowser. Разрешение Android на установку приложений управляется отдельно в настройках устройства.","This restriction applies inside HerBrowser. Android's permission to install apps is managed separately in device settings."},{"Устанавливайте приложения только из источников, которым доверяете. HerBrowser не является антивирусом и не может гарантировать, что файл безопасен. Android и Google Play Protect могут выполнить дополнительную проверку.","Only install apps from sources you trust. HerBrowser is not an antivirus and cannot guarantee that a file is safe. Android and Google Play Protect may perform additional checks."},
            {"Обновление HerBrowser","HerBrowser update"},{"Обновить приложение","Update app"},{"Обновить","Update"},{"Доступна новая версия: ","A new version is available: "},{"Загрузка обновления… ","Downloading update… "},{"Не удалось загрузить обновление","Could not download update"},{"Не удалось обновить приложение","Could not update app"},{"HerBrowser успешно обновлён","HerBrowser updated successfully"},{"Версия ","Version "},{"Проверяем соединение…","Checking connection…"},{"Нет подключения к интернету, включите Wi-Fi или мобильный интернет","No internet connection. Turn on Wi-Fi or mobile data."},{"Не удалось загрузить страницу. Проверьте адрес и попробуйте ещё раз","Could not load page. Check the address and try again"},{"Введите адрес или поисковый запрос","Enter an address or search query"},{"Введите адрес сайта, например example.com","Enter a website address, e.g. example.com"},{"Введите корректную ссылку","Enter a valid link"},{"Ничего не найдено","Nothing found"},{"Нет открытых вкладок","No open tabs"},{"Приватная вкладка: история не сохраняется","Private tab: history is not saved"},{"Приватных вкладок нет","No private tabs"},
            {"Открыть в новой вкладке","Open in new tab"},{"Открыть в приложении","Open in app"},{"Найти на странице","Find on page"},{"Перевести","Translate"},{"Показать оригинал","Show original"},{"Режим чтения","Reading mode"},{"Версия для ПК","Desktop site"},{"Версия для ПК включена","Desktop site enabled"},{"Мобильная версия включена","Mobile site enabled"},{"Добавить ссылку","Add link"},{"Добавить страницу в закладки","Add page to bookmarks"},{"Добавлено в закладки","Added to bookmarks"},{"Удалено из закладок","Removed from bookmarks"},{"Уже в закладках","Already bookmarked"},{"Закрыть вкладки","Close tabs"},{"Закрыть все","Close all"},{"Закрыть","Close"},
            {"Добро пожаловать!","Welcome!"},{"Добро пожаловать в HerBrowser! Браузер для комфортной работы, поиска и просмотра любимых сайтов.","Welcome to HerBrowser! A browser for comfortable browsing, searching and viewing your favorite websites."},{"♡  Приятного просмотра!  ♥","♡  Enjoy browsing!  ♥"},{"Быстрый. Удобный. Для тебя.","Fast. Convenient. Made for you."},{"Куда сохранять загрузки","Where to save downloads"},{"Выбрать папку","Choose folder"},{"Стандартные папки","Default folders"},{"Сохранено: стандартные папки","Saved: default folders"},{"Сохранено: новые загрузки будут появляться в выбранной папке","Saved: new downloads will appear in the selected folder"},{"Настройки загрузок","Download settings"},{"Память телефона","Phone storage"},{"Кэш очищен. При следующем запуске появится приветствие","Cache cleared. The welcome screen will appear on next launch"},{"Список пуст","The list is empty"},{"Пока пусто","Nothing here yet"},{"Сайт","Website"},{"Адрес","Address"},{"Имя пользователя","Username"},{"Пароль","Password"},{"Включить","Enable"},{"Выключить","Disable"},{"Включена","Enabled"},{"Выключена","Disabled"},{"Разрешить","Allow"},{"Запретить","Block"},{"Нужно разрешение","Permission required"},{"Откройте настройки телефона","Open phone settings"},{"Разрешения","Permissions"},{"Камера","Camera"},{"Микрофон","Microphone"},{"Местоположение","Location"},{"Сканировать QR-код","Scan QR code"},{"QR-код","QR code"},{"Камера недоступна","Camera unavailable"},{"Голосовой ввод недоступен на этом телефоне","Voice input is unavailable on this phone"},{"Сегодня","Today"},{"Вчера","Yesterday"},{"Ранее","Earlier"},{"Открыть в приложении","Open in app"},{"Выберите приложение","Choose an app"},{"Приложение не найдено","No compatible app found"},{"Перевод страницы","Translate page"},{"Исходный язык","From"},{"Язык перевода","To"},{"Автоопределение","Auto-detect"},{"Английский","English"},{"Русский","Russian"},{"Поменять местами","Swap languages"},{"Применить","Apply"},{"Очистить кэш. Видео приветствия будет показано при следующем запуске.","Cache cleared. The welcome video will play on the next launch."}
        };
        for (String[] pair : pairs) if (pair[0].equals(value)) return pair[1];
        return value;
    }

    static final String VERSION = "1.9.1";
    static final int PINK = 0xFFE0409A;
    static final int VIOLET = 0xFF8B3FE8;
    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    static final int[] PAL = {0xFF8B3FE8, 0xFFE0409A, 0xFF2787F5, 0xFF1FA67A,
            0xFFF29D38, 0xFFE5484D, 0xFF6E56CF, 0xFF0EA5B7};
    static final int[] ACCENTS = {0xFF8B3FE8, 0xFFE0409A, 0xFF2787F5, 0xFF1FA67A,
            0xFFF29D38, 0xFFE5484D, 0xFF0EA5B7, 0xFF3D3D3D};
    static final int[] BGS = {0xFFF3F0FF, 0xFFFFFFFF, 0xFFFFF1F5, 0xFFEAF6FF,
            0xFFEFFAF2, 0xFF15131F, 0xFF000000, 0xFF1B2433};

    /** Значки, нарисованные кодом: одинаковый размер и ровный центр. */
    static class Ico extends View {
        static final int LEFT = 0, RIGHT = 1, DOTS = 2;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int type;

        Ico(Context c, int type, int color) {
            super(c);
            this.type = type;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(c.getResources().getDisplayMetrics().density * 2.4f);
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float s = Math.min(getWidth(), getHeight()) * 0.2f;
            if (type == DOTS) {
                p.setStyle(Paint.Style.FILL);
                float r = p.getStrokeWidth() * 0.85f;
                c.drawCircle(cx, cy - s, r, p);
                c.drawCircle(cx, cy, r, p);
                c.drawCircle(cx, cy + s, r, p);
                p.setStyle(Paint.Style.STROKE);
            } else {
                float d = type == RIGHT ? 1f : -1f;
                float tip = cx + d * s;
                float tail = cx - d * s;
                c.drawLine(tail, cy, tip, cy, p);
                c.drawLine(tip, cy, tip - d * s * 0.9f, cy - s * 0.9f, p);
                c.drawLine(tip, cy, tip - d * s * 0.9f, cy + s * 0.9f, p);
            }
        }
    }

    static class Tab {
        WebView web;
        boolean priv;
        boolean home = true;
        boolean desktop;
        String error;
        String pendingUrl;
        volatile String lastUrl;
        Bitmap thumb, favicon;
        String origUrl;
    }

    static class Out {
        OutputStream os;
        Uri uri;
        File file;
        boolean doc;
    }

    /** Идущая загрузка файла. */
    static class Dl {
        volatile String name = "Загрузка\u2026";
        volatile String status = "Подготовка\u2026";
        volatile boolean cancel;
    }

    // цвета темы
    boolean dark;
    int bg, bar, card, text, sub, accent, brand, light, soft;

    Store store;
    final Handler ui = new Handler(Looper.getMainLooper());
    final List<Tab> tabs = new ArrayList<Tab>();
    Tab cur;
    boolean saver;
    final List<Dl> active = new ArrayList<Dl>();

    // то, что реализует MainActivity
    abstract void go(String input);

    abstract void newTab(boolean priv);

    abstract void reloadMainUi();

    abstract void requirePassLock(Runnable ok);

    abstract void refreshWeather();

    // ---------------------------------------------------------------- помощники

    int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    GradientDrawable box(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    GradientDrawable circle(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    TextView tv(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(tr(s));
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    void toast(String s) {
        Toast.makeText(this, tr(s), Toast.LENGTH_SHORT).show();
    }

    void copy(String s) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("text", s));
        toast("Скопировано");
    }


    /** Единый фиолетовый стиль диалогов HerBrowser. */
    GradientDrawable modernPanel() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF6500B9, 0xFF43008F, 0xFF6500B9});
        d.setCornerRadius(dp(28)); d.setStroke(dp(1), 0x668F3CFF); return d;
    }
    TextView modernButton(String label, boolean primary) {
        TextView b = tv(label, 16, Color.WHITE); b.setGravity(Gravity.CENTER);
        b.setTypeface(null, Typeface.BOLD); b.setPadding(dp(12), dp(14), dp(12), dp(14));
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                primary ? new int[]{0xFF9C19F5,0xFF7B16DF} : new int[]{0xFF741AC7,0xFF6412B4});
        gd.setCornerRadius(dp(26)); if (!primary) gd.setStroke(dp(1),0x887F35D6);
        b.setBackground(gd); rip(b,26); return b;
    }
    EditText modernField(String hint, int inputType) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(15);
        e.setTextColor(Color.WHITE); e.setHintTextColor(0xCCDFC7F5); e.setHint(tr(hint));
        e.setInputType(inputType); e.setPadding(dp(16),dp(10),dp(16),dp(10));
        GradientDrawable gd = new GradientDrawable(); gd.setColor(0x334D00A0);
        gd.setCornerRadius(dp(18)); gd.setStroke(dp(1),0xAAAD63F4); e.setBackground(gd); return e;
    }
    Dialog modernDialog(String icon, String title, String subtitle, View content,
                        String positive, Runnable onPositive, String negative, Runnable onNegative) {
        final Dialog d = new Dialog(this); d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL); root.setPadding(dp(20),dp(18),dp(20),dp(18));
        root.setBackground(modernPanel());
        TextView ic=tv(icon,42,Color.WHITE); ic.setGravity(Gravity.CENTER);
        root.addView(ic,new LinearLayout.LayoutParams(MATCH,dp(58)));
        TextView heading=tv(title,21,Color.WHITE); heading.setTypeface(null,Typeface.BOLD); heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(MATCH,WRAP); hp.topMargin=dp(5); root.addView(heading,hp);
        if(subtitle!=null&&!subtitle.isEmpty()){TextView desc=tv(subtitle,14,0xFFEAD9FF);desc.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(MATCH,WRAP);sp.topMargin=dp(8);root.addView(desc,sp);}
        if(content!=null){LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(MATCH,WRAP);cp.topMargin=dp(16);root.addView(content,cp);}
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(MATCH,WRAP);ap.topMargin=dp(16);
        if(negative!=null){TextView no=modernButton(negative,false);actions.addView(no,new LinearLayout.LayoutParams(0,WRAP,1f));
            no.setOnClickListener(v->{d.dismiss();if(onNegative!=null)onNegative.run();});
            if(positive!=null){View gap=new View(this);actions.addView(gap,new LinearLayout.LayoutParams(dp(10),1));}}
        if(positive!=null){TextView yes=modernButton(positive,true);actions.addView(yes,new LinearLayout.LayoutParams(0,WRAP,1f));
            yes.setOnClickListener(v->{if(onPositive!=null)onPositive.run();d.dismiss();});}
        root.addView(actions,ap);d.setContentView(root);d.setCancelable(true);
        Window w=d.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
            w.setLayout((int)(dm.widthPixels*.88f),WRAP);WindowManager.LayoutParams a=w.getAttributes();a.dimAmount=.68f;w.setAttributes(a);}
        d.show();if(w!=null)w.setLayout((int)(getResources().getDisplayMetrics().widthPixels*.88f),WRAP);return d;
    }

    AlertDialog.Builder builder() {
        return new AlertDialog.Builder(this, dark
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert);
    }

    void confirm(String msg, final Runnable yes) {
        builder().setMessage(tr(msg))
                .setPositiveButton(tr("Да"), (d, w) -> yes.run())
                .setNegativeButton(tr("Нет"), null)
                .show();
    }

    /** Волна при нажатии поверх текущего фона. */
    void rip(View v, int radiusDp) {
        v.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0x33000000 | (accent & 0xFFFFFF)),
                v.getBackground(), box(Color.WHITE, radiusDp)));
    }

    /** Плавное нажатие: вибро-отклик, сжатие и пружинистый возврат. */
    void press(View v) {
        v.setOnTouchListener((x, e) -> {
            int a = e.getAction();
            if (a == MotionEvent.ACTION_DOWN) {
                x.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                x.animate().scaleX(0.9f).scaleY(0.9f).setDuration(ms(80))
                        .setInterpolator(new DecelerateInterpolator()).start();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                x.animate().scaleX(1f).scaleY(1f).setDuration(ms(220))
                        .setInterpolator(new OvershootInterpolator(3f)).start();
            }
            return false;
        });
    }

    void hideKeyboard() {
        View f = getCurrentFocus();
        if (f != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
            f.clearFocus();
        }
    }

    void showKb(final EditText e) {
        e.post(() -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(e, InputMethodManager.SHOW_IMPLICIT);
        });
    }

    String toUrl(String s) {
        s = s.trim();
        if (s.isEmpty()) return null;
        boolean looksUrl = !s.contains(" ")
                && (s.startsWith("http://") || s.startsWith("https://")
                || s.startsWith("localhost") || s.contains("."));
        if (!looksUrl) {
            try {
                return "https://yandex.ru/search/?text=" + URLEncoder.encode(s, "UTF-8");
            } catch (Exception e) {
                return null;
            }
        }
        if (!s.startsWith("http://") && !s.startsWith("https://")) s = "https://" + s;
        return s;
    }

    String hostOf(String url) {
        if (url == null) return "";
        String h = Uri.parse(url).getHost();
        return h == null ? "" : h;
    }

    boolean has(String p) {
        return Build.VERSION.SDK_INT < 23 || checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED;
    }

    void ask(String[] perms, int code) {
        if (Build.VERSION.SDK_INT >= 23) requestPermissions(perms, code);
    }

    int avatarColor(String s) {
        return PAL[(s.hashCode() & 0x7fffffff) % PAL.length];
    }

    String firstLetter(String s) {
        s = s.trim();
        return s.isEmpty() ? "?" : s.substring(0, 1).toUpperCase();
    }

    String ext(String name) {
        int i = name.lastIndexOf('.');
        String e = (i >= 0 && i < name.length() - 1) ? name.substring(i + 1) : "FILE";
        if (e.length() > 4) e = e.substring(0, 4);
        return e.toUpperCase();
    }

    String clip(String s, int n) {
        return s.length() > n ? s.substring(0, n) : s;
    }

    String fmtSize(long b) {
        if (b <= 0) return "";
        if (b < 1024 * 1024) return String.format(Locale.getDefault(), "%.0f КБ", b / 1024.0);
        return String.format(Locale.getDefault(), "%.1f МБ", b / 1048576.0);
    }

    String safeName(String s) {
        s = s.replaceAll("[\\\\/:*?\"'<>|\\r\\n]", "_").trim();
        if (s.length() > 80) s = s.substring(0, 80);
        return s.isEmpty() ? "video" : s;
    }

    String dayLabel(long ts) {
        if (ts <= 0) return "Ранее";
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        long t0 = c.getTimeInMillis();
        if (ts >= t0) return "Сегодня";
        if (ts >= t0 - 86400000L) return "Вчера";
        return new SimpleDateFormat("d MMMM yyyy", new Locale("ru")).format(new Date(ts));
    }

    long size(File f) {
        if (f == null || !f.exists()) return 0;
        if (f.isFile()) return f.length();
        long s = 0;
        File[] c = f.listFiles();
        if (c != null) for (File x : c) s += size(x);
        return s;
    }

    void wipe(File dir) {
        File[] c = dir.listFiles();
        if (c == null) return;
        for (File x : c) {
            if (x.isDirectory()) wipe(x);
            x.delete();
        }
    }

    // ---------------------------------------------------------------- экономия аккумулятора

    /** Длительность анимации: в режиме экономии анимаций нет. */
    long ms(long d) {
        return saver && "1".equals(store.getStr("saver_ui_anim", "1")) ? 0 : d;
    }

    int batteryLevel() {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return 100;
        int lv = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int sc = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        return (lv < 0 || sc <= 0) ? 100 : lv * 100 / sc;
    }

    int savePct() {
        try {
            return Integer.parseInt(store.getStr("saver_pct", "20"));
        } catch (Exception e) {
            return 20;
        }
    }

    void checkSaver(boolean announce) {
        boolean on = "1".equals(store.getStr("saver_on", "0")) && batteryLevel() <= savePct();
        if (on != saver) {
            saver = on;
            onSaverChanged(announce);
        }
    }

    abstract void onSaverChanged(boolean announce);

    // ---------------------------------------------------------------- блокировка экрана и родительский контроль

    boolean deviceSecure() {
        try {
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isKeyguardSecure();
        } catch (Exception e) {
            return false;
        }
    }

    boolean pinSet() {
        return !store.getStr("pc_hash", "").isEmpty();
    }

    /** PBKDF2-HMAC-SHA1: compatible with Android API 21+, salted and deliberately slow. */
    String hashPin(String pin, String salt) {
        PBEKeySpec spec = null;
        try {
            byte[] saltBytes = new byte[salt.length() / 2];
            for (int i = 0; i < saltBytes.length; i++) {
                saltBytes[i] = (byte) Integer.parseInt(salt.substring(i * 2, i * 2 + 2), 16);
            }
            spec = new PBEKeySpec(pin.toCharArray(), saltBytes, 120000, 256);
            byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded();
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format(java.util.Locale.US, "%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        } finally {
            if (spec != null) spec.clearPassword();
        }
    }

    /** New PINs use PBKDF2; the old SHA-256 format is migrated after successful verification. */
    void setPin(String pin) {
        byte[] r = new byte[16];
        new SecureRandom().nextBytes(r);
        StringBuilder sb = new StringBuilder();
        for (byte b : r) sb.append(String.format(java.util.Locale.US, "%02x", b));
        String salt = sb.toString();
        String hash = hashPin(pin, salt);
        if (hash.isEmpty()) {
            toast("Не удалось защитить PIN-код. Попробуйте ещё раз.");
            return;
        }
        store.setStr("pc_salt", salt);
        store.setStr("pc_hash", hash);
        store.setStr("pc_pin_scheme", "pbkdf2-sha1-120000");
    }

    boolean checkPin(String pin) {
        String h = store.getStr("pc_hash", "");
        String salt = store.getStr("pc_salt", "");
        if (h.isEmpty() || salt.isEmpty()) return false;
        String scheme = store.getStr("pc_pin_scheme", "");
        if ("pbkdf2-sha1-120000".equals(scheme)) {
            String candidate = hashPin(pin, salt);
            try {
                return MessageDigest.isEqual(
                        h.getBytes("UTF-8"), candidate.getBytes("UTF-8"));
            } catch (Exception ignored) {
                return false;
            }
        }
        // Compatibility with PINs created by HerBrowser 1.9.0 and earlier.
        String legacy = "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((salt + ":" + pin).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format(java.util.Locale.US, "%02x", b));
            legacy = sb.toString();
        } catch (Exception ignored) { }
        boolean valid;
        try {
            valid = MessageDigest.isEqual(h.getBytes("UTF-8"), legacy.getBytes("UTF-8"));
        } catch (Exception ignored) {
            valid = false;
        }
        if (valid) setPin(pin); // Upgrade the stored verifier without changing the PIN.
        return valid;
    }

    String pcDob() {
        return store.getStr("pc_dob", "");
    }

    /** Полных лет по дате «гггг-мм-дд»; -1, если дата не указана. */
    int ageOf(String dob) {
        if (dob == null || dob.length() < 10) return -1;
        try {
            int y = Integer.parseInt(dob.substring(0, 4));
            int m = Integer.parseInt(dob.substring(5, 7));
            int dd = Integer.parseInt(dob.substring(8, 10));
            Calendar c = Calendar.getInstance();
            int age = c.get(Calendar.YEAR) - y;
            int cm = c.get(Calendar.MONTH) + 1;
            if (cm < m || (cm == m && c.get(Calendar.DAY_OF_MONTH) < dd)) age--;
            return age;
        } catch (Exception e) {
            return -1;
        }
    }

    /** Kids (до 11), Teenager (12\u201315), обычный (16\u201318). */
    String modeOfAge(int age) {
        if (age < 0) return "";
        if (age <= 11) return "Kids";
        if (age <= 15) return "Teenager";
        if (age <= 17) return "Обычный";
        return "";
    }

    String parentLabel() {
        String r = store.getStr("pc_role", "");
        String n = store.getStr("pc_name", "");
        return (r.isEmpty() ? "Родитель" : r) + (n.isEmpty() ? "" : " " + n);
    }

    /** Контроль действует, пока он включён и ребёнку нет 18 лет. */
    boolean pcActive() {
        int a = ageOf(pcDob());
        if (a >= 18 && (pinSet() || "1".equals(store.getStr("pc_on", "0")))) {
            store.setStr("pc_on", "0");
            store.setStr("pc_hash", "");
            store.setStr("pc_salt", "");
            store.setStr("pc_pin_delete_at", "0");
            return false;
        }
        long removeAt = 0L;
        try { removeAt = Long.parseLong(store.getStr("pc_pin_delete_at", "0")); } catch (Exception ignored) { }
        if (removeAt > 0L && System.currentTimeMillis() >= removeAt) {
            store.setStr("pc_hash", "");
            store.setStr("pc_salt", "");
            store.setStr("pc_pin_delete_at", "0");
            return false;
        }
        if (!"1".equals(store.getStr("pc_on", "0")) || !pinSet()) return false;
        return a < 0 || a < 18;
    }

    boolean pcBlocks(String k) {
        String m = modeOfAge(ageOf(pcDob()));
        if (m.equals("Kids")) return true;
        if (m.equals("Teenager") && (k.equals("hist") || k.equals("pw"))) return true;
        return "1".equals(store.getStr("pc_blk_" + k, "0"));
    }

    boolean pcDeny(String k) {
        if (pcActive() && pcBlocks(k)) {
            toast("Запрещено родительским контролем");
            return true;
        }
        return false;
    }

    String normHost(String s) {
        s = s.trim().toLowerCase(Locale.ROOT);
        int i = s.indexOf("://");
        if (i >= 0) s = s.substring(i + 3);
        int j = s.indexOf('/');
        if (j >= 0) s = s.substring(0, j);
        if (s.startsWith("www.")) s = s.substring(4);
        return s;
    }

    boolean isBlockedHost(String h) {
        if (h == null || h.isEmpty() || !pcActive()) return false;
        h = h.toLowerCase(Locale.ROOT);
        for (String[] e : store.list("pc_sites")) {
            if (h.equals(e[0]) || h.endsWith("." + e[0])) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- данные

    boolean isBookmarked(String url) {
        if (url == null) return false;
        for (String[] b : store.list("bookmarks")) if (b[1].equals(url)) return true;
        return false;
    }

    String siteState(String host) {
        for (String[] e : store.list("notif")) {
            if (e[0].equals(host)) return "1".equals(e[1]) ? "granted" : "denied";
        }
        return "default";
    }

    void setSiteState(String host, boolean allow) {
        List<String[]> l = store.list("notif");
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i)[0].equals(host)) {
                l.remove(i);
                break;
            }
        }
        l.add(0, new String[]{host, allow ? "1" : "0"});
        store.save("notif", l);
    }

    String sitePermState(String host, String kind) {
        for (String[] e : store.list("sitePerm")) {
            if (e[0].equals(host) && e[1].equals(kind)) return e[2];
        }
        return "";
    }

    void saveSitePerm(String host, String kind, boolean allow) {
        List<String[]> l = store.list("sitePerm");
        for (int i = l.size() - 1; i >= 0; i--) {
            if (l.get(i)[0].equals(host) && l.get(i)[1].equals(kind)) l.remove(i);
        }
        l.add(0, new String[]{host, kind, allow ? "1" : "0"});
        store.save("sitePerm", l);
    }

    // ---------------------------------------------------------------- тема

    int mix(int a, int b, float t) {
        return Color.rgb(
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    Integer customColor(String key) {
        String s = store.getStr(key, "");
        if (s.isEmpty()) return null;
        try {
            return Integer.parseInt(s) | 0xFF000000;
        } catch (Exception e) {
            return null;
        }
    }

    void applyTheme() {
        String mode = store.getStr("theme", "sky_glass");
        boolean sysDark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        dark = "dark".equals(mode) || ("system".equals(mode) && sysDark);
        Integer cb = customColor("c_bg");
        Integer ca = customColor("c_accent");
        if (cb != null) {
            bg = cb;
            dark = Color.red(bg) * 0.299 + Color.green(bg) * 0.587 + Color.blue(bg) * 0.114 < 128;
            card = mix(bg, 0xFFFFFFFF, dark ? 0.10f : 0.65f);
            bar = mix(bg, 0xFFFFFFFF, dark ? 0.05f : 0.40f);
        } else if ("sky_glass".equals(mode)) {
            // Sky Glass 2.0: cool blue surfaces with a clean, light glass-like palette.
            dark = false;
            bg = 0xFFEAF5FF;
            card = 0xFFF9FCFF;
            bar = 0xFFDCEEFF;
        } else {
            bg = dark ? 0xFF15131F : 0xFFF3F0FF;
            card = dark ? 0xFF2A2740 : 0xFFFFFFFF;
            bar = dark ? 0xFF1C1A29 : 0xFFF8F6FF;
        }
        text = dark ? 0xFFEDEAFF : ("sky_glass".equals(mode) ? 0xFF183653 : 0xFF1B1B4B);
        sub = dark ? 0xFFA7A1CF : ("sky_glass".equals(mode) ? 0xFF587A98 : 0xFF7A74A8);
        accent = ca != null ? ca : ("sky_glass".equals(mode) ? 0xFF2587D8 : (dark ? 0xFFB9A8FF : 0xFF5B4FA0));
        brand = ca != null ? ca : ("sky_glass".equals(mode) ? 0xFF2587D8 : VIOLET);
        light = mix(bg, accent, dark ? 0.35f : 0.22f);
        soft = mix(bg, accent, dark ? 0.25f : 0.13f);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bar);
        getWindow().setBackgroundDrawable(new ColorDrawable(bg));
        if (Build.VERSION.SDK_INT >= 23) {
            View dv = getWindow().getDecorView();
            int f = dv.getSystemUiVisibility();
            if (dark) f &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            dv.setSystemUiVisibility(f);
        }
    }

    // ---------------------------------------------------------------- полноэкранные страницы и строки

    Dialog fullScreen() {
        Dialog d = new Dialog(this, android.R.style.Theme_Material_NoActionBar);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(bg));
            w.setLayout(MATCH, MATCH);
            w.setStatusBarColor(bg);
            w.setNavigationBarColor(bar);
            if (Build.VERSION.SDK_INT >= 23) {
                View dv = w.getDecorView();
                int f = dv.getSystemUiVisibility();
                dv.setSystemUiVisibility(dark
                        ? (f & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
                        : (f | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR));
            }
        }
        return d;
    }

    /** Полноэкранная страница: стрелка назад, заголовок, кнопки справа и прокручиваемое содержимое. */
    Dialog screen(String title, View body, boolean animate, View... actions) {
        final Dialog d = fullScreen();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setFitsSystemWindows(true);

        LinearLayout tb = new LinearLayout(this);
        tb.setGravity(Gravity.CENTER_VERTICAL);
        tb.setPadding(dp(8), dp(6), dp(8), dp(6));
        Ico back = new Ico(this, Ico.LEFT, accent);
        press(back);
        back.setOnClickListener(v -> d.dismiss());
        tb.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView t = tv(title, 21, text);
        t.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        tp.leftMargin = dp(8);
        tb.addView(t, tp);
        for (View a : actions) tb.addView(a, new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(tb, new LinearLayout.LayoutParams(MATCH, WRAP));

        ScrollView sv = new ScrollView(this);
        sv.addView(body, new ViewGroup.LayoutParams(MATCH, WRAP));
        root.addView(sv, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        d.setContentView(root);
        d.show();
        if (animate) {
            root.setAlpha(0f);
            root.setTranslationX(dp(48));
            root.animate().alpha(1f).translationX(0f).setDuration(ms(260))
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
        return d;
    }

    TextView bigButton(String label, final Runnable r) {
        TextView b = tv(label, 16, Color.WHITE);
        b.setTypeface(null, Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(box(brand, 24));
        b.setPadding(dp(20), dp(14), dp(20), dp(14));
        rip(b, 24);
        press(b);
        b.setOnClickListener(v -> r.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.topMargin = dp(12);
        b.setLayoutParams(lp);
        return b;
    }

    TextView actionBtn(String glyph, View.OnClickListener l) {
        TextView t = tv(glyph, 18, accent);
        t.setGravity(Gravity.CENTER);
        rip(t, 22);
        press(t);
        t.setOnClickListener(l);
        return t;
    }

    View menuRow(String glyph, String name, String desc, View.OnClickListener l) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(10), dp(14), dp(10));
        row.setBackground(box(dark ? card : 0xFFF9F6FF, 30));
        TextView ic = tv(glyph, 30, accent);
        ic.setGravity(Gravity.CENTER);
        ic.setBackground(box(dark ? soft : 0xFFE9DFFF, 22));
        row.addView(ic, new LinearLayout.LayoutParams(dp(64), dp(64)));
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        TextView title = tv(name, 19, text);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        TextView subtitle = tv(desc, 15, sub);
        tx.addView(title);
        tx.addView(subtitle);
        LinearLayout.LayoutParams txp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        txp.leftMargin = dp(16);
        row.addView(tx, txp);
        row.addView(tv("\u203A", 34, accent), new LinearLayout.LayoutParams(WRAP, WRAP));
        rip(row, 30);
        press(row);
        row.setOnClickListener(l);
        return row;
    }

    View listRow(String avatar, int color, String title, String subtitle,
                 View.OnClickListener click, View.OnClickListener more) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(4), dp(10));

        TextView av = tv(avatar, avatar.length() > 2 ? 11 : 17, Color.WHITE);
        av.setTypeface(null, Typeface.BOLD);
        av.setGravity(Gravity.CENTER);
        av.setBackground(circle(color));
        row.addView(av, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = tv(title, 16, text);
        t1.setSingleLine(true);
        t1.setEllipsize(TextUtils.TruncateAt.END);
        TextView t2 = tv(subtitle, 13, sub);
        t2.setSingleLine(true);
        t2.setEllipsize(TextUtils.TruncateAt.END);
        tx.addView(t1);
        tx.addView(t2);
        LinearLayout.LayoutParams txp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        txp.leftMargin = dp(14);
        row.addView(tx, txp);

        if (more != null) {
            Ico dots = new Ico(this, Ico.DOTS, sub);
            dots.setOnClickListener(more);
            row.addView(dots, new LinearLayout.LayoutParams(dp(44), dp(44)));
        }
        rip(row, 0);
        row.setOnClickListener(click);
        return row;
    }

    void popup(View anchor, String[] labels, final Runnable[] acts) {
        PopupMenu pm = new PopupMenu(this, anchor);
        for (int i = 0; i < labels.length; i++) pm.getMenu().add(0, i, i, labels[i]);
        pm.setOnMenuItemClickListener(item -> {
            acts[item.getItemId()].run();
            return true;
        });
        pm.show();
    }
}
