package market.domain;

public record Account(int id, String login, String name, Role role) {
    public String toString() { return name + " (@" + login + ")"; }
}
