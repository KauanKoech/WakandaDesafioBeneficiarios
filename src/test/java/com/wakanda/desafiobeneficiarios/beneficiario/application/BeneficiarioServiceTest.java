package com.wakanda.desafiobeneficiarios.beneficiario.application;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeneficiarioServiceTest {

    @Mock
    private BeneficiarioRepository repository;

    @InjectMocks
    private BeneficiarioService service;

    @Test
    void deveMontarBeneficiarioComSeusDocumentosAoCadastrar() {
        when(repository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));
        NovoBeneficiario novo = new NovoBeneficiario("Ana", "11999990000", LocalDate.of(1990, 5, 20),
                List.of(new DocumentoInformado(TipoDocumento.CPF, "111"), new DocumentoInformado(TipoDocumento.RG, "222")));

        service.cadastrar(novo);

        ArgumentCaptor<Beneficiario> capturado = ArgumentCaptor.forClass(Beneficiario.class);
        verify(repository).save(capturado.capture());
        assertEquals("Ana", capturado.getValue().getNome());
        assertEquals(2, capturado.getValue().getDocumentos().size());
    }

    @Test
    void deveFalharAoListarDocumentosDeBeneficiarioInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(BeneficiarioNaoEncontradoException.class, () -> service.listarDocumentos(99L));
        verify(repository, never()).buscarDocumentos(any());
    }

    @Test
    void deveFalharAoAtualizarBeneficiarioInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BeneficiarioNaoEncontradoException.class,
                () -> service.atualizar(99L, new DadosCadastrais("Bia", "11888880000", LocalDate.of(1991, 1, 1))));
    }

    @Test
    void deveFalharAoExcluirBeneficiarioInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BeneficiarioNaoEncontradoException.class, () -> service.excluir(99L));
        verify(repository, never()).delete(any());
    }
}
