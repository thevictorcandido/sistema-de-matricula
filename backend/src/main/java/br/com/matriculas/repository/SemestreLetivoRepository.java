package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.matriculas.model.SemestreLetivo;

public interface SemestreLetivoRepository extends MongoRepository<SemestreLetivo, String> {

	List<SemestreLetivo> findAllByOrderByCodigoDesc();

	Optional<SemestreLetivo> findByCodigo(String codigo);

}
