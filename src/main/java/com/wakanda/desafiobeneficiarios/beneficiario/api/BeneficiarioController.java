package com.wakanda.desafiobeneficiarios.beneficiario.api;

import com.wakanda.desafiobeneficiarios.beneficiario.application.BeneficiarioService;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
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
@RequestMapping("/beneficiarios")
public class BeneficiarioController {

    private final BeneficiarioService service;

    public BeneficiarioController(BeneficiarioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BeneficiarioComDocumentosResponse> cadastrar(@Valid @RequestBody BeneficiarioRequest request) {
        Beneficiario cadastrado = service.cadastrar(request.paraNovoBeneficiario());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cadastrado.getId())
                .toUri();

        return ResponseEntity.created(location).body(BeneficiarioComDocumentosResponse.de(cadastrado));
    }

    @GetMapping
    public List<BeneficiarioResponse> listar() {
        return service.listar().stream().map(BeneficiarioResponse::de).toList();
    }

    @GetMapping("/{id}/documentos")
    public List<DocumentoResponse> listarDocumentos(@PathVariable Long id) {
        return service.listarDocumentos(id).stream().map(DocumentoResponse::de).toList();
    }

    @PutMapping("/{id}")
    public BeneficiarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody DadosCadastraisRequest request) {
        return BeneficiarioResponse.de(service.atualizar(id, request.paraDadosCadastrais()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
