package com.wakanda.desafiobeneficiarios.beneficiario.application;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Documento;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;
import com.wakanda.desafiobeneficiarios.config.JpaAuditingConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaAuditingConfig.class)
class BeneficiarioRepositoryTest {

    @Autowired
    private BeneficiarioRepository repository;

    @Autowired
    private TestEntityManager em;

    private Beneficiario salvar(String nome, Documento... documentos) {
        Beneficiario beneficiario = new Beneficiario(nome, "11999990000", LocalDate.of(1990, 5, 20));
        for (Documento documento : documentos) {
            beneficiario.adicionarDocumento(documento);
        }
        Beneficiario salvo = repository.save(beneficiario);
        em.flush();
        em.clear();
        return salvo;
    }

    private boolean documentosCarregados(Beneficiario beneficiario) {
        return em.getEntityManager().getEntityManagerFactory().getPersistenceUnitUtil()
                .isLoaded(beneficiario, "documentos");
    }

    @Test
    void deveGerarIdAoSalvar() {
        Beneficiario salvo = salvar("Ana");

        assertTrue(repository.findById(salvo.getId()).isPresent());
    }

    @Test
    void deveListarBeneficiariosSemCarregarDocumentos() {
        long antes = repository.count();
        salvar("Ana", new Documento(TipoDocumento.CPF, "111"));
        salvar("Bia", new Documento(TipoDocumento.RG, "222"));

        List<Beneficiario> todos = repository.findAll();

        assertEquals(antes + 2, todos.size());
        assertFalse(documentosCarregados(todos.get(0)));
    }

    @Test
    void deveBuscarSomenteOsDocumentosDoBeneficiarioInformado() {
        Beneficiario ana = salvar("Ana", new Documento(TipoDocumento.CPF, "111"), new Documento(TipoDocumento.RG, "222"));
        salvar("Bia", new Documento(TipoDocumento.CNH, "333"));

        List<Documento> documentos = repository.buscarDocumentos(ana.getId());

        assertEquals(2, documentos.size());
        assertEquals(TipoDocumento.CPF, documentos.get(0).getTipoDocumento());
        assertEquals(TipoDocumento.RG, documentos.get(1).getTipoDocumento());
    }

    @Test
    void deveRetornarListaVaziaParaBeneficiarioSemDocumentosOuInexistente() {
        Beneficiario semDocumentos = salvar("Ana");

        assertTrue(repository.buscarDocumentos(semDocumentos.getId()).isEmpty());
        assertTrue(repository.buscarDocumentos(-1L).isEmpty());
    }

    @Test
    void deveExcluirBeneficiarioEOsDocumentos() {
        Beneficiario ana = salvar("Ana", new Documento(TipoDocumento.CPF, "111"));

        repository.deleteById(ana.getId());
        em.flush();

        assertFalse(repository.existsById(ana.getId()));
        assertTrue(repository.buscarDocumentos(ana.getId()).isEmpty());
    }
}
