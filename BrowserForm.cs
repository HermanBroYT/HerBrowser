using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.WinForms;
using System.Drawing;

namespace HerBrowser;

public sealed class BrowserForm : Form
{
    private readonly WebView2 browser = new() { Dock = DockStyle.Fill };
    private readonly TextBox address = new() { Dock = DockStyle.Fill, Font = new Font("Segoe UI", 11), BorderStyle = BorderStyle.FixedSingle };
    private readonly Label status = new() { AutoSize = true, Text = "HerBrowser 1.8.5", ForeColor = Color.FromArgb(95, 62, 177), Padding = new Padding(10, 8, 10, 0) };

    public BrowserForm()
    {
        Text = "HerBrowser 1.8.5";
        MinimumSize = new Size(900, 600);
        Size = new Size(1280, 800);
        BackColor = Color.FromArgb(244, 238, 255);
        StartPosition = FormStartPosition.CenterScreen;

        var root = new TableLayoutPanel { Dock = DockStyle.Fill, RowCount = 2, ColumnCount = 1, BackColor = BackColor };
        root.RowStyles.Add(new RowStyle(SizeType.Percent, 100));
        root.RowStyles.Add(new RowStyle(SizeType.Absolute, 78));
        root.Controls.Add(browser, 0, 0);

        var bottom = new Panel { Dock = DockStyle.Fill, BackColor = Color.FromArgb(250, 247, 255), Padding = new Padding(18, 12, 18, 12) };
        var nav = new TableLayoutPanel { Width = 720, Height = 52, Anchor = AnchorStyles.None, ColumnCount = 5, RowCount = 1, BackColor = Color.FromArgb(239, 230, 255), Padding = new Padding(8) };
        nav.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 12));
        nav.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 12));
        nav.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 52));
        nav.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 12));
        nav.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 12));
        AddNavButton(nav, "←", 0, (_, _) => { if (browser.CanGoBack) browser.GoBack(); });
        AddNavButton(nav, "→", 1, (_, _) => { if (browser.CanGoForward) browser.GoForward(); });
        address.Text = "https://www.google.com";
        address.KeyDown += (_, e) => { if (e.KeyCode == Keys.Enter) { Navigate(address.Text); e.SuppressKeyPress = true; } };
        nav.Controls.Add(address, 2, 0);
        AddNavButton(nav, "▢", 3, (_, _) => status.Text = "Вкладки: 1");
        AddNavButton(nav, "☰", 4, (_, _) => ShowMenu());
        bottom.Controls.Add(nav);
        bottom.Controls.Add(status);
        nav.Location = new Point((bottom.Width - nav.Width) / 2, 12);
        nav.Anchor = AnchorStyles.None;
        bottom.Resize += (_, _) => nav.Location = new Point((bottom.ClientSize.Width - nav.Width) / 2, 12);
        root.Controls.Add(bottom, 0, 1);
        Controls.Add(root);
        Shown += async (_, _) => await InitializeBrowser();
    }

    private static void AddNavButton(TableLayoutPanel panel, string text, int column, EventHandler click)
    {
        var button = new Button { Text = text, Dock = DockStyle.Fill, FlatStyle = FlatStyle.Flat, Font = new Font("Segoe UI", 17, FontStyle.Bold), ForeColor = Color.FromArgb(105, 61, 190), BackColor = Color.FromArgb(232, 219, 255), Margin = new Padding(3) };
        button.FlatAppearance.BorderSize = 0;
        button.Click += click;
        panel.Controls.Add(button, column, 0);
    }

    private async Task InitializeBrowser()
    {
        try
        {
            await browser.EnsureCoreWebView2Async();
            browser.CoreWebView2.NavigationStarting += (_, e) => address.Text = e.Uri;
            browser.CoreWebView2.DocumentTitleChanged += (_, _) => Text = $"{browser.CoreWebView2.DocumentTitle} — HerBrowser 1.8.5";
            Navigate(address.Text);
        }
        catch (Exception ex)
        {
            MessageBox.Show("Не удалось запустить веб-компонент Microsoft Edge WebView2. Установите Microsoft Edge WebView2 Runtime.\n\n" + ex.Message, "HerBrowser", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
    }

    private void Navigate(string value)
    {
        if (browser.CoreWebView2 is null) return;
        var target = value.Trim();
        if (!target.Contains(".") || target.Contains(' ')) target = "https://www.google.com/search?q=" + Uri.EscapeDataString(target);
        else if (!target.StartsWith("http://", StringComparison.OrdinalIgnoreCase) && !target.StartsWith("https://", StringComparison.OrdinalIgnoreCase)) target = "https://" + target;
        if (Uri.TryCreate(target, UriKind.Absolute, out var uri)) browser.CoreWebView2.Navigate(uri.ToString());
    }

    private void ShowMenu()
    {
        var menu = new ContextMenuStrip();
        foreach (var item in new[] { "HerBrowser", "Закладки", "Загрузки", "История", "Настройки", "Безопасность", "О приложении" })
            menu.Items.Add(item, null, (_, _) => MessageBox.Show($"Раздел «{item}» будет добавлен в следующем этапе Windows-версии.", "HerBrowser 1.8.5", MessageBoxButtons.OK, MessageBoxIcon.Information));
        menu.Show(this, new Point(Width - 220, Height - 115));
    }
}
