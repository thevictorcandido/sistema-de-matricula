package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

	List<Disciplina> findAllByOrderByCodigoAsc();

	List<Disciplina> findByCursoIdOrderByCodigoAsc(String cursoId);

	Optional<Disciplina> findByCodigo(String codigo);

	long countByCursoId(String cursoId);

}
