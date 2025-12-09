package dev.ssi.two.backend.utils;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.experimental.UtilityClass;

import java.util.Objects;

@UtilityClass
public class DotEnvUtil {
    static Dotenv dotenv = Dotenv.load();
    public static final String NO_REPLY_EMAIL = dotenv.get("NO_REPLY_EMAIL");
    public static final String EMAIL = dotenv.get("EMAIL");
    public static final String PASSWORD = dotenv.get("EMAIL_PASSWORD");
    public static final String FRONTEND_URL = dotenv.get("FRONTEND_URL");
    public static final String AZURE_TENANT_ID = dotenv.get("AZURE_TENANT_ID");
    public static final String AZURE_CLIENT_ID = dotenv.get("AZURE_CLIENT_ID");
    public static final String AZURE_REDIRECT_URI = dotenv.get("AZURE_REDIRECT_URI");
    public static final String AZURE_CLIENT_SECRET = dotenv.get("AZURE_CLIENT_SECRET");

    public static void loadDotenv() {
        if (EMAIL == null || PASSWORD == null) {
            throw new RuntimeException("Email and password not found in .env file");
        }

        System.setProperty("application.security.jwt.secret-key", Objects.requireNonNull(dotenv.get("JWT_SECRET")));
        System.setProperty("application.security.jwt.secret-key.refresh", Objects.requireNonNull(dotenv.get("JWT_SECRET_REFRESH")));

        System.setProperty("spring.mail.username", EMAIL);
        System.setProperty("spring.mail.password", PASSWORD);
    }
}
