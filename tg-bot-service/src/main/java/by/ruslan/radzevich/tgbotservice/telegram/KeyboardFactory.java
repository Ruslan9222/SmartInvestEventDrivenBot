package by.ruslan.radzevich.tgbotservice.telegram;

import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.PriceAlertDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class KeyboardFactory {

    static final String CB_FAV = "fav:";
    static final String CB_UNFAV = "unfav:";
    static final String CB_DEL_ALERT = "da:";

    private final MessageFormatter fmt;

    public InlineKeyboardMarkup topCoins(List<CoinMarketDto> coins, String currency, Set<String> watchlist) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        String cur = currency.toUpperCase();

        for (CoinMarketDto coin : coins) {
            boolean inFav = watchlist.contains(coin.id());
            String favIcon = inFav ? "⭐" : "☆";

            String label = coin.marketCapRank() + ". " + coin.name()
                    + " (" + coin.symbol().toUpperCase() + ") — "
                    + fmt.fmtP(coin.currentPrice()) + " " + cur + " " + favIcon;

            String cbData = (inFav ? CB_UNFAV : CB_FAV) + coin.id();
            rows.add(List.of(btn(label, cbData)));
        }

        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup watchlist(List<CoinMarketDto> coins, String currency, Set<String> watchlist) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        String cur = currency.toUpperCase();

        for (CoinMarketDto coin : coins) {
            boolean inFav = watchlist.contains(coin.id());
            String favIcon = inFav ? "⭐" : "☆";

            String label = coin.name() + " (" + coin.symbol().toUpperCase() + ") — "
                    + fmt.fmtP(coin.currentPrice()) + " " + cur + " " + favIcon;
            String cbData = (inFav ? CB_UNFAV : CB_FAV) + coin.id();
            rows.add(List.of(btn(label, cbData)));
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup alerts(List<PriceAlertDto> alerts) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (PriceAlertDto alert : alerts) {
            String dir = "ABOVE".equals(alert.direction()) ? "вырастет до" : "упадёт до";
            String price = alert.targetPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();
            String label = "🗑 " + fmt.cap(alert.coinId()) + " " + dir + " " + price + " " + alert.currency().toUpperCase();
            rows.add(List.of(btn(label, CB_DEL_ALERT + alert.id())));
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    private InlineKeyboardButton btn(String text, String callbackData) {
        return InlineKeyboardButton.builder().text(text).callbackData(callbackData).build();
    }
}
