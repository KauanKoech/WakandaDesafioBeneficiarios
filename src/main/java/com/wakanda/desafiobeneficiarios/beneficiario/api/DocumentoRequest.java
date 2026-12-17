package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.DocumentoInformado;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DocumentoRequest(
        @NotNull TipoDocumento tipoDocumento,
        @NotBlank @Size(max = 255) String descricao) {

    DocumentoInformado paraDocumentoInformado() {
        return new DocumentoInformado(tipoDocumento, descricao);
    }
}
