package miit.cp.fastfoodnetwork.inventory.domain;

import java.math.BigDecimal;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;

public record Quantity(BigDecimal value) {

    public Quantity {
        if (value == null) {
            throw new InvalidDataException("Количество обязательно");
        }
        if (value.signum() < 0) {
            throw new InvalidDataException("Количество не может быть отрицательным");
        }
        if (value.stripTrailingZeros().scale() > 3) {
            throw new InvalidDataException("Количество допускает не более трёх знаков после запятой");
        }
    }

    public static Quantity of(BigDecimal value) {
        return new Quantity(value);
    }

    public static Quantity positive(BigDecimal value) {
        Quantity quantity = new Quantity(value);
        if (quantity.value.signum() <= 0) {
            throw new InvalidDataException("Количество должно быть положительным");
        }
        return quantity;
    }

    public static Quantity zero() {
        return new Quantity(BigDecimal.ZERO);
    }

    public boolean isZero() {
        return value.signum() == 0;
    }

    public boolean isPositive() {
        return value.signum() > 0;
    }

    public Quantity add(Quantity other) {
        return new Quantity(value.add(other.value));
    }

    public Quantity subtract(Quantity other) {
        if (value.compareTo(other.value) < 0) {
            throw new InvalidDataException("Недостаточно запаса для операции");
        }
        return new Quantity(value.subtract(other.value));
    }

    public boolean greaterThanOrEqual(Quantity other) {
        return value.compareTo(other.value) >= 0;
    }
}
