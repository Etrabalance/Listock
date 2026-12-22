package market.infrastructure.datasource;

public class DatabaseBuilder {
    private String url;
    private String user;
    private String password;

    public DatabaseBuilder url(String value) {
        url = value;
        return this;
    }

    public DatabaseBuilder user(String value) {
        user = value;
        return this;
    }

    public DatabaseBuilder password(String value) {
        password = value;
        return this;
    }

    public Settings build() {
        return new Settings(url, user, password);
    }

    public record Settings(String url, String user, String password) {}
}
