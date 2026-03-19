package zad1;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Currency;
import java.util.Locale;

public class Service {
    private String country;
    private final String apiKey = "c3c9290b4ce2cad4ff7d43b75f977912";
    private final Gson gson = new Gson();

    public Service(String country) {
        this.country = country;
    }

    public String getCountry() {
        return country;
    }

    public String getWeather(String city) {
        try {
            String countryCode = getCountryCode(this.country);
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q="
                    + city + "," + countryCode + "&appid=" + apiKey + "&units=metric";
            return fetchUrl(urlStr);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getTemperatureFromJSON(String json) {
        try {
            if (json == null) return "N/A";
            JsonObject obj = gson.fromJson(json, JsonObject.class);
            return obj.getAsJsonObject("main").get("temp").getAsString() + "°C";
        } catch (Exception e) {
            return "Błąd danych";
        }
    }

    public Double getRateFor(String targetCurrencyCode) {
        try {
            String localCurrency = getCurrencyCodeByCountry(this.country);
            if (localCurrency.equals(targetCurrencyCode)) return 1.0;

            String urlStr = "https://api.frankfurter.app/latest?from=" + localCurrency + "&to=" + targetCurrencyCode;
            String json = fetchUrl(urlStr);
            JsonObject obj = gson.fromJson(json, JsonObject.class);
            return obj.getAsJsonObject("rates").get(targetCurrencyCode).getAsDouble();
        } catch (Exception e) {
            return 0.0;
        }
    }

    public Double getNBPRate() {
        try {
            String code = getCurrencyCodeByCountry(this.country);
            if (code.equals("PLN")) return 1.0;

            // Próbujemy tabelę A, jeśli nie ma - tabelę B
            String json = fetchUrl("http://api.nbp.pl/api/exchangerates/rates/A/" + code + "/?format=json");
            if (json == null) {
                json = fetchUrl("http://api.nbp.pl/api/exchangerates/rates/B/" + code + "/?format=json");
            }

            JsonObject obj = gson.fromJson(json, JsonObject.class);
            return obj.getAsJsonArray("rates").get(0).getAsJsonObject().get("mid").getAsDouble();
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String fetchUrl(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                return sb.toString();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private String getCountryCode(String countryName) {
        for (Locale locale : Locale.getAvailableLocales()) {
            if (locale.getDisplayCountry(Locale.ENGLISH).equalsIgnoreCase(countryName)) {
                return locale.getCountry();
            }
        }
        return countryName; // fallback
    }

    private String getCurrencyCodeByCountry(String countryName) {
        for (Locale locale : Locale.getAvailableLocales()) {
            if (locale.getDisplayCountry(Locale.ENGLISH).equalsIgnoreCase(countryName)) {
                try {
                    return Currency.getInstance(locale).getCurrencyCode();
                } catch (Exception e) { return "USD"; }
            }
        }
        return "USD";
    }
}