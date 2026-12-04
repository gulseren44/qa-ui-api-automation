package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("config.properties dosyası okunurken hata oluştu!", e);
        }
    }

    public static String get(String key) {
        // 1. Önce ortam değişkenine (GitHub Actions / CI için) bak
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        // 2. Yoksa yerel config.properties dosyasından oku
        String propValue = properties.getProperty(key);
        if (propValue != null && !propValue.isBlank()) {
            return propValue;
        }

        throw new RuntimeException("Gerekli ayar bulunamadı: " + key +
                " (Ortam değişkeni veya src/test/resources/config.properties dosyasını kontrol et)");
    }
}