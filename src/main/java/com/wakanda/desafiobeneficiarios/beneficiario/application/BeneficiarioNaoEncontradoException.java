package com.wakanda.desafiobeneficiarios.beneficiario.application;

public class BeneficiarioNaoEncontradoException extends RuntimeException {

    public BeneficiarioNaoEncontradoException(Long id) {
        super("Beneficiário não encontrado: " + id);
    }
}
