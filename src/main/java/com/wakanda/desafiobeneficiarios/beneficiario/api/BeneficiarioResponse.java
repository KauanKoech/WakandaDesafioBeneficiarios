package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record BeneficiarioResponse(
        Long id,
        String nome,
        String telefone,
        LocalDate dataNascimento,
        LocalDateTime dataInclusao,
        LocalDateTime dataAtualizacao) {

    static BeneficiarioResponse de(Beneficiario beneficiario) {
        return new BeneficiarioResponse(beneficiario.getId(), beneficiario.getNome(), beneficiario.getTelefone(),
                beneficiario.getDataNascimento(), beneficiario.getDataInclusao(), beneficiario.getDataAtualizacao());
    }
}
