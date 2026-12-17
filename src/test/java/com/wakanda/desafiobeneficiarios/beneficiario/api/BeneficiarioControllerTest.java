package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.BeneficiarioService;
import com.wakanda.desafiobeneficiarios.beneficiario.application.NovoBeneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Documento;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.TipoDocumento;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BeneficiarioController.class)
class BeneficiarioControllerTest {

    private static final String CADASTRO_VALIDO = """
            {"nome":"Ana","telefone":"11999990000","dataNascimento":"1990-05-20",
             "documentos":[{"tipoDocumento":"CPF","descricao":"111"},{"tipoDocumento":"RG","descricao":"222"}]}
            """;

    private static final String ATUALIZACAO_VALIDA = """
            {"nome":"Ana Lima","telefone":"11888880000","dataNascimento":"1991-01-01"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BeneficiarioService service;

    private Beneficiario ana() {
        Beneficiario ana = new Beneficiario("Ana", "11999990000", LocalDate.of(1990, 5, 20));
        ReflectionTestUtils.setField(ana, "id", 1L);
        Documento cpf = new Documento(TipoDocumento.CPF, "111");
        ReflectionTestUtils.setField(cpf, "id", 10L);
        ana.adicionarDocumento(cpf);
        return ana;
    }

    private void postar(String json, int statusEsperado) throws Exception {
        mockMvc.perform(post("/beneficiarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(statusEsperado));
    }

    @Test
    void deveCadastrarERetornar201ComLocationEDocumentos() throws Exception {
        when(service.cadastrar(any(NovoBeneficiario.class))).thenReturn(ana());

        mockMvc.perform(post("/beneficiarios").contentType(MediaType.APPLICATION_JSON).content(CADASTRO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/beneficiarios/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.documentos[0].id").value(10))
                .andExpect(jsonPath("$.documentos[0].tipoDocumento").value("CPF"));
    }

    @Test
    void deveRejeitarCadastroSemDocumentos() throws Exception {
        postar("""
                {"nome":"Ana","telefone":"11999990000","dataNascimento":"1990-05-20","documentos":[]}
                """, 400);

        verifyNoInteractions(service);
    }

    @Test
    void deveValidarOsCamposDeCadaDocumento() throws Exception {
        postar("""
                {"nome":"Ana","telefone":"11999990000","dataNascimento":"1990-05-20",
                 "documentos":[{"tipoDocumento":"CPF","descricao":" "}]}
                """, 400);

        verifyNoInteractions(service);
    }

    @Test
    void deveRejeitarDataDeNascimentoNoFuturo() throws Exception {
        postar("""
                {"nome":"Ana","telefone":"11999990000","dataNascimento":"2999-01-01",
                 "documentos":[{"tipoDocumento":"CPF","descricao":"111"}]}
                """, 400);

        verifyNoInteractions(service);
    }

    @Test
    void deveRejeitarTipoDeDocumentoInexistente() throws Exception {
        postar("""
                {"nome":"Ana","telefone":"11999990000","dataNascimento":"1990-05-20",
                 "documentos":[{"tipoDocumento":"PASSAPORTE_ALIENIGENA","descricao":"111"}]}
                """, 400);

        verifyNoInteractions(service);
    }

    @Test
    void deveListarBeneficiariosSemDocumentos() throws Exception {
        when(service.listar()).thenReturn(List.of(ana()));

        mockMvc.perform(get("/beneficiarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ana"))
                .andExpect(jsonPath("$[0].documentos").doesNotExist());
    }

    @Test
    void deveListarDocumentosDeUmBeneficiario() throws Exception {
        when(service.listarDocumentos(1L)).thenReturn(ana().getDocumentos());

        mockMvc.perform(get("/beneficiarios/1/documentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipoDocumento").value("CPF"))
                .andExpect(jsonPath("$[0].descricao").value("111"));
    }

    @Test
    void deveAtualizarDadosCadastrais() throws Exception {
        when(service.atualizar(any(), any())).thenReturn(ana());

        mockMvc.perform(put("/beneficiarios/1").contentType(MediaType.APPLICATION_JSON).content(ATUALIZACAO_VALIDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.documentos").doesNotExist());
    }

    @Test
    void deveRejeitarAtualizacaoInvalida() throws Exception {
        mockMvc.perform(put("/beneficiarios/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"telefone\":\"1\",\"dataNascimento\":\"1991-01-01\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void deveExcluirERetornar204() throws Exception {
        mockMvc.perform(delete("/beneficiarios/1")).andExpect(status().isNoContent());

        verify(service).excluir(1L);
    }
}
