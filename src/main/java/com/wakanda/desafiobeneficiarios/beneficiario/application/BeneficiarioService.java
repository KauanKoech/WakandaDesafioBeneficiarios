package com.wakanda.desafiobeneficiarios.beneficiario.application;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Documento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BeneficiarioService {

    private final BeneficiarioRepository repository;

    public BeneficiarioService(BeneficiarioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Beneficiario cadastrar(NovoBeneficiario novo) {
        Beneficiario beneficiario = new Beneficiario(novo.nome(), novo.telefone(), novo.dataNascimento());
        novo.documentos().forEach(documento ->
                beneficiario.adicionarDocumento(new Documento(documento.tipoDocumento(), documento.descricao())));
        return repository.save(beneficiario);
    }

    @Transactional(readOnly = true)
    public List<Beneficiario> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Documento> listarDocumentos(Long beneficiarioId) {
        if (!repository.existsById(beneficiarioId)) {
            throw new BeneficiarioNaoEncontradoException(beneficiarioId);
        }
        return repository.buscarDocumentos(beneficiarioId);
    }

    @Transactional
    public Beneficiario atualizar(Long id, DadosCadastrais dados) {
        Beneficiario beneficiario = buscar(id);
        beneficiario.atualizarDados(dados.nome(), dados.telefone(), dados.dataNascimento());
        return beneficiario;
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private Beneficiario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new BeneficiarioNaoEncontradoException(id));
    }
}
