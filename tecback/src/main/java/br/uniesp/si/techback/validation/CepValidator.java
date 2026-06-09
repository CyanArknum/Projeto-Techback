package br.uniesp.si.techback.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CepValidator implements ConstraintValidator<ValidCep, String> {

    @Override
    public boolean isValid(String cep, ConstraintValidatorContext context) {
        if (cep == null || cep.isBlank()) {
            return false;
        }

        String cepLimpo = cep.replaceAll("\\D", "");
        return cepLimpo.length() == 8 && cepLimpo.matches("\\d{8}");
    }
}
