package market.domain;

public class MarketException extends RuntimeException {
    public MarketException(String message) { super(message); }
    public MarketException(String message, Throwable cause) { super(message, cause); }
}
