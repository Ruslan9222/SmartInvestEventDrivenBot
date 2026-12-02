package by.ruslan.radzevich.tgbotservice.telegram;

import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.event.PriceAlertEvent;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Component
public class MessageFormatter {

    private static final NumberFormat PRICE_FMT;

    static {
        PRICE_FMT = NumberFormat.getNumberInstance(Locale.US);
        PRICE_FMT.setMaximumFractionDigits(8);
        PRICE_FMT.setMinimumFractionDigits(2);
        PRICE_FMT.setGroupingUsed(true);
    }

    public String formatAlertNotification(PriceAlertEvent event) {
        String dir = "ABOVE".equals(event.direction()) ? "поднялась выше" : "опустилась ниже";
        String cur = event.currency().toUpperCase();
        return String.format("*АЛЕРТ\\!* Цена %s %s вашего порога\\!\n\nМонета: *%s*\nПорог: `%s %s`\nТекущая цена: `%s %s`",
                esc(cap(event.coinId())), dir, esc(cap(event.coinId())),
                esc(fmtP(event.targetPrice())), cur, esc(fmtP(event.currentPrice())), cur);
    }

    public String formatHelp() {
        return """
                *Криптовалюты и цены:*
                /price `<криптовалюта>` — текущая цена криптовалюты
                /top `<количество>` — топ криптовалют
                
                *Избранное:*
                /watchlist — список избранного с ценами
                В `/top` нажми на криптовалюту — добавить в избранное ☆/⭐
                
                *Алерты:*
                /alert `<криптовалюта> <цена>` — алерт при достижении цены
                /alerts — список алертов
                
                /help — справка
                """;
    }

    public String formatWelcome() {
        return """
                Привет\\! Я CryptoHelper Bot — помощник по криптовалютам\\.
                
                • `/top 10` — топ\\-10 криптовалют \\(или другое количество\\) — нажми на выбранную криптовалюту чтобы добавить её в избранное
                • `/watchlist` — список избранных криптовалют
                • `/price bitcoin` — цена биткоина \\(или другой криптовалюты\\)
                • `/alert bitcoin 70000` — уведомить, когда достигнет отметки в 70000$
                
                /help — все команды
                """;
    }

    public String formatTopHeaderHtml(int limit, String currency) {
        return "<b>Топ-" + limit + " криптовалют</b>\n\n" +
                "<i>Нажмите на выбранную криптовалюту чтобы добавить её в избранное</i>";
    }

    public String formatFavAddedHtml(String coinId) {
        return "⭐ <b>" + escHtml(cap(coinId)) + "</b> добавлен в избранное!\n\n/watchlist — посмотреть избранное";
    }

    public String formatFavRemovedHtml(String coinId) {
        return "🗑 <b>" + escHtml(cap(coinId)) + "</b> удалён из избранного.";
    }

    public String formatCoinPriceInfo(List<CoinMarketDto> coins, String currency) {
        if (coins == null || coins.isEmpty()) return "Данные не найдены\\.";
        StringBuilder sb = new StringBuilder("*Текущие цены* \\(").append(currency.toUpperCase()).append("\\)\n\n");
        for (CoinMarketDto coin : coins) {
            sb.append("*").append(esc(cap(coin.name()))).append("* \\(").append(coin.symbol().toUpperCase()).append("\\)\n");
            sb.append("   Цена: `").append(fmtP(coin.currentPrice())).append(" ").append(currency.toUpperCase()).append("`\n\n");
        }
        return sb.toString();
    }

    public String fmtP(BigDecimal price) {
        return price == null ? "N/A" : PRICE_FMT.format(price);
    }

    public String cap(String str) {
        return str == null || str.isEmpty() ? str : str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public String esc(String text) {
        return text == null ? "" : text.replaceAll("([_\\[\\]()~`>#+\\-=|{}.!])", "\\\\$1");
    }

    public String escHtml(String text) {
        return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
