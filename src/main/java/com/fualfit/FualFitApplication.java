package com.fualfit;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FualFitApplication {
    public static void main(String[] args) {
        var app = new SpringApplication(FualFitApplication.class);
        var url = System.getenv("DATABASE_URL");
        if (url != null && !url.isBlank()) {
            app.setDefaultProperties(databaseDefaults(url.strip()));
        }
        app.run(args);
    }

    // Convert a provider's connection string to JDBC without putting credentials in the JDBC URL.
    static Map<String, Object> databaseDefaults(String value) {
        try {
            var uri = new URI(value);
            if (("postgresql".equals(uri.getScheme()) || "postgres".equals(uri.getScheme()))
                    && uri.getHost() != null && uri.getRawUserInfo() != null
                    && uri.getRawPath().length() > 1 && uri.getFragment() == null) {
                var credentials = uri.getRawUserInfo().split(":", 2);
                if (credentials.length == 2 && !credentials[0].isBlank() && !credentials[1].isBlank()) {
                    var host = uri.getHost() + (uri.getPort() == -1 ? "" : ":" + uri.getPort());
                    var query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery()
                        .replace("channel_binding=", "channelBinding=");
                    return Map.of(
                        "DB_URL", "jdbc:postgresql://" + host + uri.getRawPath() + query,
                        "DB_USER", decode(credentials[0]),
                        "DB_PASSWORD", decode(credentials[1]));
                }
            }
        } catch (URISyntaxException | IllegalArgumentException ignored) {
            // Parser errors can contain the password. Report only a safe configuration hint.
        }
        throw new IllegalArgumentException("Set DATABASE_URL to the full PostgreSQL connection string without quotes or a psql command.");
    }

    private static String decode(String raw) {
        return URLDecoder.decode(raw.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
