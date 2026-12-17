package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.DadosCadastrais;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record DadosCadastraisRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 20) String telefone,
        @NotNull @Past LocalDate dataNascimento) {

    DadosCadastrais paraDadosCadastrais() {
        return new DadosCadastrais(nome, telefone, dataNascimento);
    }
}
