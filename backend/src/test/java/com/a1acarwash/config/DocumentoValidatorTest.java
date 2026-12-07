package com.a1acarwash.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentoValidatorTest {

    private final DocumentoValidator validator = new DocumentoValidator();

    @Test
    void aceitaCpfComOnzeDigitosMesmoSemDigitosVerificadoresValidos() {
        assertDoesNotThrow(() -> validator.validarCpf("456.789.123-55"));
    }

    @Test
    void rejeitaCpfComFormatoOuQuantidadeDeDigitosInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validarCpf("456.789.123"));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validarCpf("abc45678912355"));
    }

    @Test
    void deveAceitarPlacaAntigaEMercosul() {
        assertDoesNotThrow(() -> validator.validarPlaca("ABC-1D23"));
        assertDoesNotThrow(() -> validator.validarPlaca("ABC1234"));
    }

    @Test
    void deveRejeitarPlacaInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validarPlaca("12ABC34"));
    }
}
