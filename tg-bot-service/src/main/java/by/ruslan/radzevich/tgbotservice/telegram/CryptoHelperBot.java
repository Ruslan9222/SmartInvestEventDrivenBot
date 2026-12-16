package by.ruslan.radzevich.tgbotservice.telegram;

import by.ruslan.radzevich.commons.dto.ApiResponseDto;
import by.ruslan.radzevich.commons.dto.CoinMarketDto;
import by.ruslan.radzevich.commons.dto.CreateAlertRequestDto;
import by.ruslan.radzevich.commons.dto.PriceAlertDto;
import by.ruslan.radzevich.commons.dto.UserDto;
import by.ruslan.radzevich.commons.dto.WatchlistItemDto;
import by.ruslan.radzevich.commons.enums.AlertDirection;
import by.ruslan.radzevich.tgbotservice.client.CryptoServiceClient;
import by.ruslan.radzevich.tgbotservice.client.MarketDataClient;
import by.ruslan.radzevich.tgbotservice.client.UserHttpClient;
import by.ruslan.radzevich.tgbotservice.config.BotProperties;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static by.ruslan.radzevich.tgbotservice.telegram.KeyboardFactory.CB_DEL_ALERT;
import static by.ruslan.radzevich.tgbotservice.telegram.KeyboardFactory.CB_FAV;
import static by.ruslan.radzevich.tgbotservice.telegram.KeyboardFactory.CB_UNFAV;


@Slf4j
@Component
public class CryptoHelperBot extends TelegramLongPollingBot {

    private final BotProperties botProperties;
    private final CryptoServiceClient cryptoService;
    private final MarketDataClient marketDataClient;
    private final UserHttpClient userService;
    private final MessageFormatter fmt;
    private final KeyboardFactory keyboards;
    private final Map<Long, String> userCurrency = new ConcurrentHashMap<>();

    private record TopContext(List<CoinMarketDto> coins, String currency, int limit) {

    }

    private final Map<Long, TopContext> topCache = new ConcurrentHashMap<>();

    private record WatchlistContext(List<CoinMarketDto> coins, String currency) {

    }

    private final Map<Long, WatchlistContext> watchlistCache = new ConcurrentHashMap<>();

    public CryptoHelperBot(BotProperties botProperties,
        CryptoServiceClient cryptoService, MarketDataClient marketDataClient,
        UserHttpClient userService,
        MessageFormatter fmt,
        KeyboardFactory keyboards) {
        super(botProperties.getToken());
        this.botProperties = botProperties;
        this.cryptoService = cryptoService;
        this.marketDataClient = marketDataClient;
        this.userService = userService;
        this.fmt = fmt;
        this.keyboards = keyboards;
    }

    @Override
    public String getBotUsername() {
        return botProperties.getUsername();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasCallbackQuery()) {
            handleCallbackQuery(update);
            return;
        }

        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText().trim();
        User from = update.getMessage().getFrom();

        try {
            ApiResponseDto<UserDto> resp = registerUser(chatId, from);
            if (resp == null || resp.data() == null) {
                sendPlain(chatId, "⚠️ Ошибка регистрации. Попробуйте позже.");
                return;
            }
            handleCommand(chatId, resp.data().id(), text);
        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage(), e);
            sendPlain(chatId, "⚠️ Ошибка. Попробуйте позже.");
        }
    }

    private void handleCallbackQuery(Update update) {
        CallbackQuery cb = update.getCallbackQuery();
        String data = cb.getData();
        long chatId = cb.getMessage().getChatId();
        int messageId = cb.getMessage().getMessageId();

        try {
            ApiResponseDto<UserDto> resp = registerUser(chatId, cb.getFrom());
            if (resp == null || resp.data() == null) {
                answerCallback(cb.getId(), "⚠️ Ошибка. Попробуйте позже.");
                return;
            }
            String userId = resp.data().id();

            if (data.startsWith(CB_FAV)) {
                handleFavCallback(cb.getId(), chatId, messageId, userId,
                    data.substring(CB_FAV.length()), true);
            } else if (data.startsWith(CB_UNFAV)) {
                handleFavCallback(cb.getId(), chatId, messageId, userId,
                    data.substring(CB_UNFAV.length()), false);
            } else if (data.startsWith(CB_DEL_ALERT)) {
                handleDeleteAlertCallback(cb.getId(), chatId, messageId, userId,
                    data.substring(CB_DEL_ALERT.length()));
            } else {
                answerCallback(cb.getId(), "");
            }
        } catch (Exception e) {
            log.error("Callback error: {}", e.getMessage(), e);
            answerCallback(cb.getId(), "⚠️ Ошибка. Попробуйте позже.");
        }
    }

    private ApiResponseDto<UserDto> registerUser(long chatId, User from) {
        Long telegramUserId = from != null ? from.getId() : null;
        String username = from != null ? from.getUserName() : null;
        String firstName = from != null ? from.getFirstName() : null;
        String lastName = from != null ? from.getLastName() : null;
        return userService.register(chatId, telegramUserId, username, firstName, lastName);
    }

    private void handleFavCallback(String callbackId, long chatId, int messageId,
        String userId, String coinId, boolean adding) {
        try {
            if (adding) {
                ApiResponseDto<WatchlistItemDto> resp = cryptoService.addToWatchlist(userId, coinId);
                if (resp != null && resp.data() != null) {
                    answerCallback(callbackId, "⭐ " + fmt.cap(coinId) + " добавлен в избранное");
                } else {
                    answerCallback(callbackId, "Не удалось добавить");
                    return;
                }
            } else {
                ApiResponseDto<Boolean> resp = cryptoService.removeFromWatchlist(userId, coinId);
                if (resp != null && Boolean.TRUE.equals(resp.data())) {
                    answerCallback(callbackId, "☆ " + fmt.cap(coinId) + " удалён из избранного");
                } else {
                    answerCallback(callbackId, "Не найдено в избранном");
                    return;
                }
            }

            if (watchlistCache.containsKey(chatId)) {
                rebuildWatchlistMessage(chatId, messageId, userId);
            } else {
                rebuildTopMessage(chatId, messageId, userId);
            }
        } catch (Exception e) {
            log.error("Fav callback failed: {}", e.getMessage());
            answerCallback(callbackId, "Ошибка");
        }
    }

    private void rebuildTopMessage(long chatId, int messageId, String userId) {
        TopContext ctx = topCache.get(chatId);
        if (ctx == null) {
            return;
        }

        Set<String> wl = getWatchlistCoinIds(userId);
        editHtmlWithKeyboard(chatId, messageId,
            fmt.formatTopHeaderHtml(ctx.limit(), ctx.currency()),
            keyboards.topCoins(ctx.coins(), ctx.currency(), wl));
    }

    private void rebuildWatchlistMessage(long chatId, int messageId, String userId) {
        WatchlistContext ctx = watchlistCache.get(chatId);
        if (ctx == null) {
            return;
        }

        Set<String> wl = getWatchlistCoinIds(userId);
        editHtmlWithKeyboard(chatId, messageId,
            "<b>Избранное</b>\n\n<i>Нажмите на криптовалюту чтобы убрать/добавить</i>",
            keyboards.watchlist(ctx.coins(), ctx.currency(), wl));
    }

    private void handleCommand(long chatId, String userId, String text) {
        String[] parts = text.replaceAll("\\s+", " ").trim().split(" ");
        String cmd = parts[0].split("@")[0].toLowerCase();
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        if (cmd.startsWith("/fav_")) {
            sendHtml(chatId, handleAddToWatchlist(userId, cmd.substring(5).replace("__", "-")));
            return;
        }
        if (cmd.startsWith("/unfav_")) {
            sendHtml(chatId,
                handleRemoveFromWatchlist(userId, cmd.substring(7).replace("__", "-")));
            return;
        }

        switch (cmd) {
            case "/start" -> sendMd(chatId, fmt.formatWelcome());
            case "/help" -> sendMd(chatId, fmt.formatHelp());
            case "/price", "/p" -> sendMd(chatId, handlePrice(chatId, args));
            case "/top", "/t" -> handleTopWithButtons(chatId, userId, args);
            case "/currency", "/cur" -> sendMd(chatId, handleCurrency(chatId, args));
            case "/alert" -> sendMd(chatId, handleAlert(userId, chatId, args));
            case "/alerts" -> handleAlertsWithButtons(chatId, userId);
            case "/deletealert", "/da" -> sendMd(chatId, handleDeleteAlert(userId, args));
            case "/watchlist", "/wl" -> handleWatchlistWithButtons(chatId, userId);
            default -> sendMd(chatId, handleQuickPrice(chatId, text));
        }
    }

    private void handleTopWithButtons(long chatId, String userId, String[] args) {
        int limit = 10;
        if (args.length > 0) {
            try {
                limit = Math.max(1, Math.min(Integer.parseInt(args[0]), 100));
            } catch (NumberFormatException e) {
                sendPlain(chatId, "Пример: /top 10");
                return;
            }
        }
        String cur = getCur(chatId);
        ApiResponseDto<List<CoinMarketDto>> resp = marketDataClient.getTopCoins(cur, limit);
        List<CoinMarketDto> coins = resp != null ? resp.data() : null;
        if (coins == null || coins.isEmpty()) {
            sendPlain(chatId, "Не удалось получить данные. Попробуйте позже.");
            return;
        }

        topCache.put(chatId, new TopContext(coins, cur, limit));
        watchlistCache.remove(chatId);

        Set<String> wl = getWatchlistCoinIds(userId);
        sendHtmlWithKeyboard(chatId, fmt.formatTopHeaderHtml(limit, cur),
            keyboards.topCoins(coins, cur, wl));
    }

    private void handleWatchlistWithButtons(long chatId, String userId) {
        ApiResponseDto<List<WatchlistItemDto>> resp = cryptoService.getWatchlist(userId);
        List<WatchlistItemDto> items = resp != null ? resp.data() : null;

        if (items == null || items.isEmpty()) {
            sendPlain(chatId, "Ваш список избранного пуст.\n\nДобавьте криптовалюты через /top");
            return;
        }

        String coinIds = items.stream().map(WatchlistItemDto::coinId)
            .collect(Collectors.joining(","));
        String cur = getCur(chatId);
        ApiResponseDto<List<CoinMarketDto>> pricesResp = marketDataClient.getCoinMarkets(coinIds, cur);
        List<CoinMarketDto> coins = pricesResp != null ? pricesResp.data() : null;

        if (coins == null || coins.isEmpty()) {
            sendHtml(chatId, "<b>Избранное:</b> " + fmt.escHtml(coinIds.replace(",", ", "))
                             + "\n\nНе удалось загрузить цены. Попробуйте позже.");
            return;
        }

        watchlistCache.put(chatId, new WatchlistContext(coins, cur));
        topCache.remove(chatId);

        Set<String> wl = new HashSet<>(items.stream().map(WatchlistItemDto::coinId).toList());
        sendHtmlWithKeyboard(chatId,
            "<b>Избранное</b>\n\n<i>Нажмите на криптовалюту чтобы убрать/добавить</i>",
            keyboards.watchlist(coins, cur, wl));
    }

    private String handleAddToWatchlist(String userId, String coinId) {
        try {
            ApiResponseDto<WatchlistItemDto> resp = cryptoService.addToWatchlist(userId, coinId);
            if (resp != null && resp.data() != null) {
                return fmt.formatFavAddedHtml(coinId);
            }
        } catch (Exception e) {
            log.error("Add to watchlist failed: {}", e.getMessage());
        }
        return "Не удалось добавить в избранное.";
    }

    private String handleRemoveFromWatchlist(String userId, String coinId) {
        try {
            ApiResponseDto<Boolean> resp = cryptoService.removeFromWatchlist(userId, coinId);
            if (resp != null && Boolean.TRUE.equals(resp.data())) {
                return fmt.formatFavRemovedHtml(coinId);
            }
        } catch (Exception e) {
            log.error("Remove from watchlist failed: {}", e.getMessage());
        }
        return "Монета не найдена в избранном.";
    }

    private Set<String> getWatchlistCoinIds(String userId) {
        try {
            ApiResponseDto<List<WatchlistItemDto>> resp = cryptoService.getWatchlist(userId);
            if (resp != null && resp.data() != null) {
                return new HashSet<>(resp.data().stream().map(WatchlistItemDto::coinId).toList());
            }
        } catch (Exception e) {
            log.warn("Failed to fetch watchlist: {}", e.getMessage());
        }
        return Collections.emptySet();
    }

    private String handlePrice(long chatId, String[] args) {
        if (args.length == 0) {
            return "Пример: `/price bitcoin ethereum`";
        }
        String cur = getCur(chatId);
        ApiResponseDto<List<CoinMarketDto>> resp = marketDataClient.getCoinMarkets(
            String.join(",", args), cur);
        return fmt.formatCoinPriceInfo(resp != null ? resp.data() : null, cur);
    }

    private String handleCurrency(long chatId, String[] args) {
        if (args.length == 0) {
            return "💱 Текущая валюта: *" + getCur(chatId).toUpperCase()
                   + "*\nИзменить: `/currency rub`";
        }
        userCurrency.put(chatId, args[0].toLowerCase());
        return "✅ Валюта: *" + args[0].toUpperCase() + "*";
    }

    private String handleAlert(String userId, long chatId, String[] args) {
        if (args.length < 2) {
            return "Пример: `/alert bitcoin 70000`";
        }

        String direction = null;
        BigDecimal target;
        String coinId;

        try {
            String lastArg = args[args.length - 1];
            String secondLastArg = args[args.length - 2];

            if (secondLastArg != null && (secondLastArg.equalsIgnoreCase("above")
                                          || secondLastArg.equalsIgnoreCase("below"))) {
                direction = secondLastArg.toUpperCase();
                target = new BigDecimal(lastArg);
                coinId = String.join("-", Arrays.copyOfRange(args, 0, args.length - 2))
                    .toLowerCase();
            } else {
                target = new BigDecimal(lastArg);
                coinId = String.join("-", Arrays.copyOfRange(args, 0, args.length - 1))
                    .toLowerCase();
            }

            if (coinId.isEmpty()) {
                return "Пример: `/alert bitcoin 70000`";
            }

            if (direction == null) {
                direction = determineAlertDirection(coinId, target, getCur(chatId));
                if (direction == null) {
                    return "Не удалось получить текущую цену\\. Попробуйте позже\\.";
                }
            }
        } catch (NumberFormatException e) {
            return "Неверный формат цены\\. Пример: `/alert bitcoin 70000`";
        }

        String cur = getCur(chatId);
        AlertDirection alertDir = AlertDirection.valueOf(direction);
        ApiResponseDto<PriceAlertDto> resp = cryptoService.createAlert(
            new CreateAlertRequestDto(userId, chatId, coinId, target, alertDir, cur)
        );


        if (resp != null && resp.data() != null) {
            PriceAlertDto created = resp.data();
            String dir = "ABOVE".equals(created.direction()) ? "вырастет до" : "упадёт до";
            String price = created.targetPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();
            return String.format("Алерт создан\\!\n\nЖдём когда *%s* %s `%s %s`",
                fmt.esc(fmt.cap(created.coinId())), dir, fmt.esc(price), cur.toUpperCase());
        }
        return "Не удалось создать алерт\\. Попробуйте позже\\.";
    }

    private String determineAlertDirection(String coinId, BigDecimal targetPrice, String currency) {
        try {
            ApiResponseDto<List<CoinMarketDto>> resp = marketDataClient.getCoinMarkets(coinId,
                currency);
            if (resp != null && resp.data() != null && !resp.data().isEmpty()) {
                BigDecimal currentPrice = resp.data().getFirst().currentPrice();
                if (currentPrice != null) {
                    return currentPrice.compareTo(targetPrice) < 0 ? "ABOVE" : "BELOW";
                }
            }
        } catch (Exception e) {
            log.warn("Failed to get current price for {}: {}", coinId, e.getMessage(), e);
        }
        return null;
    }

    private void handleAlertsWithButtons(long chatId, String userId) {
        ApiResponseDto<List<PriceAlertDto>> resp = cryptoService.getAlerts(userId);
        List<PriceAlertDto> alerts = resp != null ? resp.data() : null;

        if (alerts == null || alerts.isEmpty()) {
            sendPlain(chatId, "У вас нет активных алертов.\n\nСоздать: /alert bitcoin 70000");
            return;
        }
        sendHtmlWithKeyboard(chatId, "<b>Ваши активные алерты:</b>", keyboards.alerts(alerts));
    }

    private void handleDeleteAlertCallback(String callbackId, long chatId, int messageId,
        String userId, String alertId) {
        try {
            ApiResponseDto<Boolean> resp = cryptoService.deleteAlert(alertId, userId);
            if (resp != null && Boolean.TRUE.equals(resp.data())) {
                answerCallback(callbackId, "✅ Алерт удалён");
                rebuildAlertsMessage(chatId, messageId, userId);
            } else {
                answerCallback(callbackId, "Алерт не найден");
            }
        } catch (Exception e) {
            log.error("Delete alert callback failed: {}", e.getMessage());
            answerCallback(callbackId, "Ошибка");
        }
    }

    private void rebuildAlertsMessage(long chatId, int messageId, String userId) {
        ApiResponseDto<List<PriceAlertDto>> resp = cryptoService.getAlerts(userId);
        List<PriceAlertDto> alerts = resp != null ? resp.data() : null;

        if (alerts == null || alerts.isEmpty()) {
            editHtmlWithKeyboard(chatId, messageId,
                "<b>Все алерты удалены</b>\n\nСоздать новый: /alert bitcoin 70000",
                InlineKeyboardMarkup.builder().keyboard(List.of()).build());
            return;
        }
        editHtmlWithKeyboard(chatId, messageId, "<b>Ваши активные алерты:</b>",
            keyboards.alerts(alerts));
    }

    private String handleDeleteAlert(String userId, String[] args) {
        if (args.length == 0) {
            return "Пример: `/deletealert abc12345`";
        }
        ApiResponseDto<Boolean> resp = cryptoService.deleteAlert(args[0], userId);
        boolean ok = resp != null && Boolean.TRUE.equals(resp.data());
        return ok ? "✅ Алерт `" + fmt.esc(args[0]) + "` удалён\\." : "Алерт не найден\\.";
    }

    private String handleQuickPrice(long chatId, String text) {
        if (!text.startsWith("/") && !text.contains(" ")) {
            String cur = getCur(chatId);
            try {
                ApiResponseDto<List<CoinMarketDto>> resp = marketDataClient.getCoinMarkets(
                    text.toLowerCase(), cur);
                if (resp != null && resp.data() != null && !resp.data().isEmpty()) {
                    return fmt.formatCoinPriceInfo(resp.data(), cur);
                }
            } catch (Exception ignored) {
            }
        }
        return "🤔 Неизвестная команда\\. /help";
    }

    private String getCur(long chatId) {
        return userCurrency.getOrDefault(chatId, botProperties.getDefaultCurrency());
    }

    private void answerCallback(String callbackQueryId, String text) {
        try {
            execute(AnswerCallbackQuery.builder()
                .callbackQueryId(callbackQueryId).text(text).showAlert(false).build());
        } catch (TelegramApiException e) {
            log.error("Answer callback failed: {}", e.getMessage());
        }
    }

    public void sendMd(long chatId, String text) {
        try {
            execute(SendMessage.builder().chatId(chatId).text(text)
                .parseMode("MarkdownV2").disableWebPagePreview(true).build());
        } catch (TelegramApiException e) {
            log.error("Markdown send failed, falling back to plain: {}", e.getMessage());
            sendPlain(chatId, text.replaceAll("[\\\\*_`\\[\\]()~>#+\\-=|{}.!]", ""));
        }
    }

    public void sendHtml(long chatId, String text) {
        try {
            execute(SendMessage.builder().chatId(chatId).text(text)
                .parseMode("HTML").disableWebPagePreview(true).build());
        } catch (TelegramApiException e) {
            sendPlain(chatId, text.replaceAll("<[^>]+>", ""));
        }
    }

    public void sendHtmlWithKeyboard(long chatId, String text, InlineKeyboardMarkup keyboard) {
        try {
            execute(SendMessage.builder().chatId(chatId).text(text)
                .parseMode("HTML").disableWebPagePreview(true).replyMarkup(keyboard).build());
        } catch (TelegramApiException e) {
            sendHtml(chatId, text);
        }
    }

    public void editHtmlWithKeyboard(long chatId, int messageId, String text,
        InlineKeyboardMarkup keyboard) {
        try {
            execute(EditMessageText.builder().chatId(chatId).messageId(messageId)
                .text(text).parseMode("HTML").disableWebPagePreview(true).replyMarkup(keyboard)
                .build());
        } catch (TelegramApiException e) {
            log.error("Edit message failed: {}", e.getMessage());
        }
    }

    public void sendPlain(long chatId, String text) {
        try {
            execute(SendMessage.builder().chatId(chatId).text(text).build());
        } catch (TelegramApiException e) {
            log.error("Send failed: {}", e.getMessage());
        }
    }
}
