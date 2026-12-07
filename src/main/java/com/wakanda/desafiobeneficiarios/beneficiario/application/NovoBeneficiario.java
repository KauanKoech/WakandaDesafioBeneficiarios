package com.wakanda.desafiobeneficiarios.beneficiario.application;

import java.time.LocalDate;
import java.util.List;

public record NovoBeneficiario(String nome, String telefone, LocalDate dataNascimento,
                               List<DocumentoInformado> documentos) {
}
