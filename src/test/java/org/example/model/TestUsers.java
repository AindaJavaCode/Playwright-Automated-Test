package org.example.model;

import io.github.cdimascio.dotenv.Dotenv;

public final class TestUsers {

    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private TestUsers() {}

    public static Credentials standardUser() {
        return new Credentials(required("TEST_USER_EMAIL"), required("TEST_USER_PASSWORD"));
    }

    public static Credentials incorrectPassword(){
        return new Credentials(required("TEST_USER_EMAIL"), "Password$12");
    }

    public static Credentials incorrectUsername(){
        return new Credentials("name@email.com", required("TEST_USER_PASSWORD"));
    }

    private static String required(String key) {
        String value = DOTENV.get(key); // real env vars take priority over .env
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }
}
