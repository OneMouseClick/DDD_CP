package miit.cp.fastfoodnetwork.orders.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;

public record Money(BigDecimal amount) {

    public Money {
        if (amount == null) {
            throw new InvalidDataException("Сумма обязательна");
        }
        if (amount.signum() < 0) {
            throw new InvalidDataException("Сумма не может быть отрицательной");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(BigDecimal amount) {
        return new Money(amount);
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money multiply(int quantity) {
        if (quantity <= 0) {
            throw new InvalidDataException("Количество должно быть положительным");
        }
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
    }
}
