package service;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;

public class BrapiService {
    public record Quote(LocalDate date, double price) {}

    private String cachedSymbol;
    private String cachedHistory;
    private long expiresAt;

    public static boolean isTicker(String symbol) {
        if (symbol.length() != 5 && symbol.length() != 6) {
            return false;
        }
        // Os quatro primeiros caracteres podem ser letras ou números (ex.: B3SA3).
        // Depois deles, o código termina com um ou dois números (ex.: MXRF11).
        for (int i = 0; i < symbol.length(); i++) {
            char character = symbol.charAt(i);
            boolean digit = character >= '0' && character <= '9';
            boolean letter = character >= 'A' && character <= 'Z';
            if (!digit && (i >= 4 || !letter)) {
                return false;
            }
        }
        return true;
    }

    // Uma consulta por vez evita que duas respostas misturem o ativo e seu histórico.
    public synchronized Quote getQuote(String symbol, LocalDate day) throws IOException {
        if (!isTicker(symbol)) {
            throw new IOException("Check the ticker (e.g. PETR4).");
        }
        LocalDate today = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        if (day.isAfter(today)) {
            throw new IOException("Future date. Enter price manually.");
        }
        if (day.isBefore(today.minusMonths(3))) {
            throw new IOException("Free history covers 3 months.");
        }

        // Guardamos o histórico por cinco minutos para consultar outras datas sem repetir o pedido.
        if (symbol.equals(cachedSymbol) && System.currentTimeMillis() < expiresAt) {
            return readQuote(cachedHistory, symbol, day);
        }

        String history = downloadHistory(symbol);
        Quote quote = readQuote(history, symbol, day);
        cachedHistory = history;
        cachedSymbol = symbol;
        expiresAt = System.currentTimeMillis() + 300_000;
        return quote;
    }

    private String downloadHistory(String symbol) throws IOException {

        String address = "https://brapi.dev/api/quote/" + symbol + "?range=3mo&interval=1d";
        HttpURLConnection request = (HttpURLConnection) URI.create(address).toURL().openConnection();
        request.setConnectTimeout(5000);
        request.setReadTimeout(10000);
        request.setInstanceFollowRedirects(false);
        String token = System.getenv("BRAPI_TOKEN");
        if (token != null && !token.isBlank()) {
            request.setRequestProperty("Authorization", "Bearer " + token.trim());
        }

        try {
            int status;
            try {
                status = request.getResponseCode();
            } catch (IOException exception) {
                throw new IOException("Connection failed. Enter price.", exception);
            }
            if (status == 401 || status == 403) {
                throw new IOException("Check BRAPI_TOKEN or enter price.");
            }
            if (status == 429) {
                throw new IOException("Limit reached. Enter price.");
            }
            if (status != 200) {
                throw new IOException("Quote unavailable. Enter price.");
            }
            String json;
            try (InputStream input = request.getInputStream()) {
                json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new IOException("Download failed. Enter price.", exception);
            }
            return json;
        } finally {
            request.disconnect();
        }
    }

    Quote readQuote(String json, String symbol, LocalDate day) throws IOException {
        // O SQLite em memória lê o JSON sem gravar dados no banco do usuário.
        // Se não houve pregão, usamos a última cotação anterior à data escolhida.
        String sql = "SELECT date(json_extract(value, '$.date'), 'unixepoch') AS trading_day, "
            + "json_extract(value, '$.close') AS price "
            + "FROM json_each(?1, '$.results[0].historicalDataPrice') "
            + "WHERE trading_day <= ?2 AND price > 0 "
            + "AND json_extract(?1, '$.results[0].symbol') = ?3 "
            + "AND json_extract(?1, '$.results[0].currency') = 'BRL' "
            + "ORDER BY trading_day DESC LIMIT 1";
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, json);
            statement.setString(2, day.toString());
            statement.setString(3, symbol);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    double price = result.getDouble("price");
                    if (price > 0 && Double.isFinite(price)) {
                        return new Quote(LocalDate.parse(result.getString("trading_day")), price);
                    }
                }
            }
        } catch (SQLException exception) {
            throw new IOException("Invalid quote. Enter price.", exception);
        }
        throw new IOException("No earlier quote. Enter price.");
    }
}
