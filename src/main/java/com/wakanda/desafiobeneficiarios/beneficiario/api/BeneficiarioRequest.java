package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.NovoBeneficiario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record BeneficiarioRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 20) String telefone,
        @NotNull @Past LocalDate dataNascimento,
        @NotEmpty @Valid List<DocumentoRequest> documentos) {

    NovoBeneficiario paraNovoBeneficiario() {
        return new NovoBeneficiario(nome, telefone, dataNascimento,
                documentos.stream().map(DocumentoRequest::paraDocumentoInformado).toList());
    }
}
