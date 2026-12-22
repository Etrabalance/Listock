package market.domain;

public enum Status {
    OPEN("Открыт"), ACTIVE("В работе"), DONE("Завершён");

    private final String label;

    Status(String label) { this.label = label; }

    public String toString() { return label; }
}
