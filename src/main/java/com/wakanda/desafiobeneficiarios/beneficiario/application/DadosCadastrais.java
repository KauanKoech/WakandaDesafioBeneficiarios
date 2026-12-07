package com.wakanda.desafiobeneficiarios.beneficiario.application;

import java.time.LocalDate;

public record DadosCadastrais(String nome, String telefone, LocalDate dataNascimento) {
}
