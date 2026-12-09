package br.ufscar.tes.sgma.dao;

import br.ufscar.tes.sgma.domain.Aeronave;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface IAeronaveDAO extends CrudRepository<Aeronave, Long> {
  @EntityGraph(attributePaths = "cliente")
  List<Aeronave> findAll();

  boolean existsByMatriculaIgnoreCaseAndAtivaTrue(String matricula);

  boolean existsByMatriculaIgnoreCase(String matricula);

  // MariaDB aceita FOR UPDATE sem a cláusula OF gerada pelo dialeto MySQL.
  @Query(value = "select a.* from Aeronave a where a.id = :id for update", nativeQuery = true)
  Optional<Aeronave> buscarParaAlteracao(@Param("id") Long id);
}
