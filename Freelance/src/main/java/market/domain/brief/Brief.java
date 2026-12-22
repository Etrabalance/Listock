package market.domain.brief;

import market.domain.MarketException;

public record Brief(String title, String category, String description, int budget) {
    public Brief {
        title = title.strip();
        category = category.strip();
        description = description.strip();
        if (title.isEmpty() || category.isEmpty() || description.isEmpty())
            throw new MarketException("Заполните название, категорию и описание.");
        if (title.length() > 90 || category.length() > 35 || description.length() > 1500)
            throw new MarketException("Максимум 90 символов в названии, 35 в категории и 1500 в описании.");
        if (budget <= 0) throw new MarketException("Бюджет должен быть больше нуля.");
    }
}
