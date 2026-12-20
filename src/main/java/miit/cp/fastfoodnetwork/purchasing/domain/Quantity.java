package miit.cp.fastfoodnetwork.purchasing.domain;

import java.math.BigDecimal;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;

public record Quantity(BigDecimal value) {

    public Quantity {
        if (value == null) {
            throw new InvalidDataException("Количество обязательно");
        }
        if (value.signum() <= 0) {
            throw new InvalidDataException("Количество должно быть положительным");
        }
        if (value.stripTrailingZeros().scale() > 3) {
            throw new InvalidDataException("Количество допускает не более трёх знаков после запятой");
        }
    }

    public static Quantity of(BigDecimal value) {
        return new Quantity(value);
    }
}
