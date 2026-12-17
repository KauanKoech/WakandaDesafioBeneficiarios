package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Documento;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;

import java.time.LocalDateTime;

public record DocumentoResponse(
        Long id,
        TipoDocumento tipoDocumento,
        String descricao,
        LocalDateTime dataInclusao,
        LocalDateTime dataAtualizacao) {

    static DocumentoResponse de(Documento documento) {
        return new DocumentoResponse(documento.getId(), documento.getTipoDocumento(), documento.getDescricao(),
                documento.getDataInclusao(), documento.getDataAtualizacao());
    }
}
