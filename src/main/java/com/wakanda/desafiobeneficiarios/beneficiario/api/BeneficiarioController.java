package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.BeneficiarioService;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@Tag(name = "Beneficiários", description = "Cadastro de beneficiários do plano de saúde e seus documentos")
@RequestMapping("/beneficiarios")
public class BeneficiarioController {

    private final BeneficiarioService service;

    public BeneficiarioController(BeneficiarioService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastra um beneficiário com seus documentos")
    @ApiResponse(responseCode = "201", description = "Beneficiário cadastrado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @PostMapping
    public ResponseEntity<BeneficiarioComDocumentosResponse> cadastrar(@Valid @RequestBody BeneficiarioRequest request) {
        Beneficiario cadastrado = service.cadastrar(request.paraNovoBeneficiario());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cadastrado.getId())
                .toUri();

        return ResponseEntity.created(location).body(BeneficiarioComDocumentosResponse.de(cadastrado));
    }

    @Operation(summary = "Lista todos os beneficiários")
    @ApiResponse(responseCode = "200", description = "Lista de beneficiários (sem documentos)")
    @GetMapping
    public List<BeneficiarioResponse> listar() {
        return service.listar().stream().map(BeneficiarioResponse::de).toList();
    }

    @Operation(summary = "Lista os documentos de um beneficiário")
    @ApiResponse(responseCode = "200", description = "Documentos do beneficiário")
    @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado")
    @GetMapping("/{id}/documentos")
    public List<DocumentoResponse> listarDocumentos(@PathVariable Long id) {
        return service.listarDocumentos(id).stream().map(DocumentoResponse::de).toList();
    }

    @Operation(summary = "Atualiza os dados cadastrais de um beneficiário")
    @ApiResponse(responseCode = "200", description = "Dados atualizados")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado")
    @PutMapping("/{id}")
    public BeneficiarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody DadosCadastraisRequest request) {
        return BeneficiarioResponse.de(service.atualizar(id, request.paraDadosCadastrais()));
    }

    @Operation(summary = "Remove um beneficiário e seus documentos")
    @ApiResponse(responseCode = "204", description = "Beneficiário removido")
    @ApiResponse(responseCode = "404", description = "Beneficiário não encontrado")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
