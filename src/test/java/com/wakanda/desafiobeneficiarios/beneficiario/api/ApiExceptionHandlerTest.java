package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.BeneficiarioNaoEncontradoException;
import com.wakanda.desafiobeneficiarios.beneficiario.application.BeneficiarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BeneficiarioController.class)
class ApiExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BeneficiarioService service;

    @Test
    void deveRetornar404ComProblemDetailQuandoBeneficiarioNaoExiste() throws Exception {
        when(service.listarDocumentos(99L)).thenThrow(new BeneficiarioNaoEncontradoException(99L));

        mockMvc.perform(get("/beneficiarios/99/documentos"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Beneficiário não encontrado"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void deveRetornar404AoExcluirBeneficiarioInexistente() throws Exception {
        doThrow(new BeneficiarioNaoEncontradoException(99L)).when(service).excluir(99L);

        mockMvc.perform(delete("/beneficiarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar400ComErroPorCampo() throws Exception {
        mockMvc.perform(post("/beneficiarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"telefone\":\"1\",\"dataNascimento\":\"1990-01-01\",\"documentos\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.errors.documentos").exists());
    }

    @Test
    void deveRetornar500GenericoSemVazarDetalhes() throws Exception {
        when(service.listar()).thenThrow(new IllegalStateException("segredo interno"));

        mockMvc.perform(get("/beneficiarios"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(jsonPath("$.detail", not(containsString("segredo"))));
    }
}
