package br.uniesp.si.techback.repository;

import br.uniesp.si.techback.model.Funcionario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

    @Query("select f from Funcionario f " +
            "where f.uf = :uf " +
            "and f.localidade = :localidade " +
            "order by f.nome asc")
    Page<Funcionario> buscarPorUfELocalidade(@Param("uf") String uf,
                                             @Param("localidade") String localidade,
                                             Pageable pageable);
}
