package market.domain;

public enum Role {
    ADMIN("Администратор"), CLIENT("Клиент"), WORKER("Исполнитель");

    private final String label;

    Role(String label) { this.label = label; }

    public String toString() { return label; }
}
