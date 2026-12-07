package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.matriculas.model.Curso;

public interface CursoRepository extends MongoRepository<Curso, String> {

	List<Curso> findAllByOrderByCodigoAsc();

	Optional<Curso> findByCodigo(String codigo);

}
