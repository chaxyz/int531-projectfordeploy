package dev.ssi.two.backend.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Validator {
    public void validateNotNull(Object object, ErrorMessage errorMessage) {
        if (object == null) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validateNotEmpty(String string, ErrorMessage errorMessage) {
        if (string == null || string.isEmpty()) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validateNotEmpty(Object[] array, ErrorMessage errorMessage) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validatePositive(Long number, ErrorMessage errorMessage) {
        if (number == null || number <= 0) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validatePositive(Integer number, ErrorMessage errorMessage) {
        if (number == null || number <= 0) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validatePositive(Double number, ErrorMessage errorMessage) {
        if (number == null || number <= 0) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validatePositive(Float number, ErrorMessage errorMessage) {
        if (number == null || number <= 0) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }

    public void validatePositive(Number number, ErrorMessage errorMessage) {
        if (number == null || number.doubleValue() <= 0) {
            throw new IllegalArgumentException(errorMessage.getMessage());
        }
    }
}
