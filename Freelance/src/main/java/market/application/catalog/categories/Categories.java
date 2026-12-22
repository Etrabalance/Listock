package market.application.catalog.categories;

import java.util.*;
import market.domain.MarketException;

public class Categories {
    public static final Set<String> ALL = Collections.unmodifiableSet(new TreeSet<>(Set.of(
            "Дизайн", "Разработка", "Тексты", "Видео", "Перевод",
            "Маркетинг", "Фотография", "Аудио", "Анимация", "Анализ данных"
    )));

    public static void validate(String name) {
        if (!ALL.contains(name)) throw new MarketException("Выберите категорию из списка.");
    }
}
