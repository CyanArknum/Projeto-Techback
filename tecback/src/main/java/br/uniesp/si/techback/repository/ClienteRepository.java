package br.uniesp.si.techback.repository;

import br.uniesp.si.techback.model.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("select c from Cliente c " +
            "where c.assinatura.ativa = true " +
            "order by c.nome asc")
    Page<Cliente> listarClientesAtivos(Pageable pageable);

    @Query("select c from Cliente c " +
            "where c.assinatura.ativa = false " +
            "order by c.nome asc")
    Page<Cliente> listarClientesComAssinaturaInativa(Pageable pageable);

    Optional<Cliente> findByCpf(String cpf);
}
