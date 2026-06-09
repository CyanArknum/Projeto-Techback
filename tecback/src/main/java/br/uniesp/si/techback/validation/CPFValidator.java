package br.uniesp.si.techback.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CPFValidator implements ConstraintValidator<ValidCPF, String> {

    @Override
    public boolean isValid(String cpf, ConstraintValidatorContext context) {
        if (cpf == null || cpf.isBlank()) {
            return false;
        }

        String cpfLimpo = cpf.replaceAll("\\D", "");
        if (cpfLimpo.length() != 11) {
            return false;
        }

        if (cpfLimpo.chars().distinct().count() == 1) {
            return false;
        }

        return validarDigitos(cpfLimpo);
    }

    private boolean validarDigitos(String cpf) {
        int[] multiplicador1 = {10, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] multiplicador2 = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};

        String tempCpf = cpf.substring(0, 9);
        int soma = 0;

        for (int i = 0; i < multiplicador1.length; i++) {
            soma += Integer.parseInt(String.valueOf(tempCpf.charAt(i))) * multiplicador1[i];
        }

        int resto = soma % 11;
        int digito1 = resto < 2 ? 0 : 11 - resto;
        if (digito1 != Integer.parseInt(String.valueOf(cpf.charAt(9)))) {
            return false;
        }

        tempCpf += digito1;
        soma = 0;
        for (int i = 0; i < multiplicador2.length; i++) {
            soma += Integer.parseInt(String.valueOf(tempCpf.charAt(i))) * multiplicador2[i];
        }

        resto = soma % 11;
        int digito2 = resto < 2 ? 0 : 11 - resto;
        return digito2 == Integer.parseInt(String.valueOf(cpf.charAt(10)));
    }
}
