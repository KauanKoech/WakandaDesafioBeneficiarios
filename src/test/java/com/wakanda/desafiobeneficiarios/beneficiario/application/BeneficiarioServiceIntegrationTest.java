package com.wakanda.desafiobeneficiarios.beneficiario.application;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Documento;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Sem @Transactional na classe de teste: cada chamada ao service confirma (commit) de verdade,
 * como acontece na aplicacao. Por isso o banco e limpo ao final de cada teste.
 */
@SpringBootTest
class BeneficiarioServiceIntegrationTest {

    @Autowired
    private BeneficiarioService service;

    @Autowired
    private BeneficiarioRepository repository;

    @AfterEach
    void limparBanco() {
        repository.deleteAll();
    }

    private Beneficiario cadastrarAna() {
        return service.cadastrar(new NovoBeneficiario("Ana", "11999990000", LocalDate.of(1990, 5, 20),
                List.of(new DocumentoInformado(TipoDocumento.CPF, "111"), new DocumentoInformado(TipoDocumento.RG, "222"))));
    }

    @Test
    void deveCadastrarEListarOsDocumentos() {
        Beneficiario ana = cadastrarAna();

        List<Documento> documentos = service.listarDocumentos(ana.getId());

        assertEquals(2, documentos.size());
        assertEquals(TipoDocumento.CPF, documentos.get(0).getTipoDocumento());
    }

    @Test
    void devePersistirAtualizacaoSemChamarSave() {
        Beneficiario ana = cadastrarAna();

        service.atualizar(ana.getId(), new DadosCadastrais("Ana Lima", "11888880000", LocalDate.of(1991, 1, 1)));

        Beneficiario relido = repository.findById(ana.getId()).orElseThrow();
        assertEquals("Ana Lima", relido.getNome());
        assertEquals(LocalDate.of(1991, 1, 1), relido.getDataNascimento());
    }

    @Test
    void deveExcluirBeneficiarioEOsDocumentos() {
        Beneficiario ana = cadastrarAna();

        service.excluir(ana.getId());

        assertFalse(repository.existsById(ana.getId()));
        assertThrows(BeneficiarioNaoEncontradoException.class, () -> service.listarDocumentos(ana.getId()));
    }
}
