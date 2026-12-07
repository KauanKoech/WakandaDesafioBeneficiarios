package com.wakanda.desafiobeneficiarios.beneficiario.application;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;

public record DocumentoInformado(TipoDocumento tipoDocumento, String descricao) {
}
