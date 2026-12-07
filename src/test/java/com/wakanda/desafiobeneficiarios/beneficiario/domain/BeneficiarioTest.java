package com.wakanda.desafiobeneficiarios.beneficiario.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeneficiarioTest {

    @Test
    void deveRejeitarNomeNulo() {
        assertThrows(NullPointerException.class,
                () -> new Beneficiario(null, "11999990000", LocalDate.of(1990, 5, 20)));
    }

    @Test
    void deveRejeitarDataDeNascimentoNula() {
        assertThrows(NullPointerException.class, () -> new Beneficiario("Ana", "11999990000", null));
    }

    @Test
    void naoDevePermitirAlterarListaDeDocumentosPorFora() {
        Beneficiario beneficiario = new Beneficiario("Ana", "11999990000", LocalDate.of(1990, 5, 20));

        assertThrows(UnsupportedOperationException.class,
                () -> beneficiario.getDocumentos().add(new Documento(TipoDocumento.CPF, "1")));
        assertTrue(beneficiario.getDocumentos().isEmpty());
    }

    @Test
    void deveRejeitarDocumentoSemTipo() {
        assertThrows(NullPointerException.class, () -> new Documento(null, "123"));
    }
}
