package com.br.Config;

public final class TextoUtil {

    private TextoUtil() {
    }

    /** Deixa só os números. Vazio vira null, para não colidir em colunas únicas como CPF. */
    public static String somenteDigitos(String valor) {
        if (valor == null) return null;
        String digitos = valor.replaceAll("\\D", "");
        return digitos.isEmpty() ? null : digitos;
    }

    /** CPF só com números, ou null se vazio. Rejeita tamanho errado. */
    public static String normalizarCpf(String cpf) {
        String digitos = somenteDigitos(cpf);
        if (digitos != null && digitos.length() != 11) {
            throw new IllegalArgumentException("O CPF deve ter 11 dígitos.");
        }
        return digitos;
    }
}
