package ru.protei.data;

import ru.protei.enums.Gender;

import java.util.ArrayList;
import java.util.List;

public record UserFormData(
        String email,
        String name,
        Gender gender,
        boolean check1,
        boolean check2,
        String radio
) {
    public List<String> toExpectedRow() {
        return List.of(
                email,
                name,
                gender.getDisplayName(),
                buildCheckboxesString(),
                radio
        );
    }

    private String buildCheckboxesString() {
        List<String> checked = new ArrayList<>();
        if (check1) checked.add("1.1");
        if (check2) checked.add("1.2");
        return checked.isEmpty() ? "Нет" : String.join(", ", checked);
    }
}