package edu.sst.homerepairservicehub.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class PatchFieldsValidator implements ConstraintValidator<ValidPatchFields, ExplicitNullCheckable> {

    @Override
    public boolean isValid(ExplicitNullCheckable value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        List<String> nullFields = value.explicitNullFields();
        if (nullFields.isEmpty()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        for (String field : nullFields) {
            context.buildConstraintViolationWithTemplate(field + " must not be null")
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }
        return false;
    }
}
