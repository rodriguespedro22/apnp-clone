package br.edu.ifsul.apnp.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatação de datas no estilo do Moodle em português. */
public final class Datas {

    public static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter CURTA = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", PT_BR);

    private Datas() {
    }

    public static String curta(LocalDateTime data) {
        return data == null ? "" : CURTA.format(data).replace(".", "");
    }
}
