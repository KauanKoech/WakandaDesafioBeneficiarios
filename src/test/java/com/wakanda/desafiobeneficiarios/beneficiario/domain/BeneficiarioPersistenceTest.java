package com.wakanda.desafiobeneficiarios.beneficiario.domain;

import com.wakanda.desafiobeneficiarios.config.JpaAuditingConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaAuditingConfig.class)
class BeneficiarioPersistenceTest {

    @Autowired
    private TestEntityManager em;

    private Beneficiario beneficiarioComDoisDocumentos() {
        Beneficiario beneficiario = new Beneficiario("Ana Souza", "11999990000", LocalDate.of(1990, 5, 20));
        beneficiario.adicionarDocumento(new Documento(TipoDocumento.CPF, "123.456.789-00"));
        beneficiario.adicionarDocumento(new Documento(TipoDocumento.RG, "12.345.678-9"));
        return beneficiario;
    }

    private long contarDocumentos() {
        return em.getEntityManager().createQuery("select count(d) from Documento d", Long.class).getSingleResult();
    }

    @Test
    void deveSalvarBeneficiarioJuntoComSeusDocumentos() {
        Long id = em.persistAndGetId(beneficiarioComDoisDocumentos(), Long.class);
        em.flush();
        em.clear();

        Beneficiario salvo = em.find(Beneficiario.class, id);

        assertEquals(2, salvo.getDocumentos().size());
        assertEquals(TipoDocumento.CPF, salvo.getDocumentos().get(0).getTipoDocumento());
        assertNotNull(salvo.getDocumentos().get(0).getId());
    }

    @Test
    void devePreencherDatasDeInclusaoEAtualizacao() {
        Long id = em.persistAndGetId(beneficiarioComDoisDocumentos(), Long.class);
        em.flush();
        em.clear();

        Beneficiario salvo = em.find(Beneficiario.class, id);

        assertNotNull(salvo.getDataInclusao());
        assertNotNull(salvo.getDataAtualizacao());
        assertNotNull(salvo.getDocumentos().get(0).getDataInclusao());
    }

    @Test
    void deveAtualizarDadosCadastrais() {
        Long id = em.persistAndGetId(beneficiarioComDoisDocumentos(), Long.class);
        em.flush();
        em.clear();

        Beneficiario salvo = em.find(Beneficiario.class, id);
        salvo.atualizarDados("Ana Lima", "11888880000", LocalDate.of(1991, 1, 1));
        em.flush();
        em.clear();

        Beneficiario atualizado = em.find(Beneficiario.class, id);
        assertEquals("Ana Lima", atualizado.getNome());
        assertEquals("11888880000", atualizado.getTelefone());
        assertEquals(LocalDate.of(1991, 1, 1), atualizado.getDataNascimento());
    }

    @Test
    void deveRemoverDocumentosAoRemoverBeneficiario() {
        long antes = contarDocumentos();
        Long id = em.persistAndGetId(beneficiarioComDoisDocumentos(), Long.class);
        em.flush();
        em.clear();
        assertEquals(antes + 2, contarDocumentos());

        em.remove(em.find(Beneficiario.class, id));
        em.flush();

        assertEquals(antes, contarDocumentos());
    }
}
