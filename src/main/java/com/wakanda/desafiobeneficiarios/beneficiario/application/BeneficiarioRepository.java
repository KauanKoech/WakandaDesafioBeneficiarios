package com.wakanda.desafiobeneficiarios.beneficiario.application;

import com.wakanda.desafiobeneficiarios.beneficiario.domain.Beneficiario;
import com.wakanda.desafiobeneficiarios.beneficiario.domain.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

    @Query("select d from Beneficiario b join b.documentos d where b.id = :beneficiarioId order by d.id")
    List<Documento> buscarDocumentos(Long beneficiarioId);
}
