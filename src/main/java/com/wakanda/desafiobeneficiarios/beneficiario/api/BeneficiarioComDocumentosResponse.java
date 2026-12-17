package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record BeneficiarioComDocumentosResponse(
        Long id,
        String nome,
        String telefone,
        LocalDate dataNascimento,
        LocalDateTime dataInclusao,
        LocalDateTime dataAtualizacao,
        List<DocumentoResponse> documentos) {

    static BeneficiarioComDocumentosResponse de(Beneficiario beneficiario) {
        return new BeneficiarioComDocumentosResponse(beneficiario.getId(), beneficiario.getNome(),
                beneficiario.getTelefone(), beneficiario.getDataNascimento(), beneficiario.getDataInclusao(),
                beneficiario.getDataAtualizacao(),
                beneficiario.getDocumentos().stream().map(DocumentoResponse::de).toList());
    }
}
