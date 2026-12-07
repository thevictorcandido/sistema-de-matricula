package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import br.com.matriculas.model.Professor;

public interface ProfessorRepository extends MongoRepository<Professor, String> {

	@Query(value = "{ 'perfil': 'PROFESSOR' }", sort = "{ 'nome': 1 }")
	List<Professor> listarTodosOrdenados();

	@Query("{ '_id': ?0, 'perfil': 'PROFESSOR' }")
	Optional<Professor> buscarDocentePorId(String id);

	@Query("{ 'registroFuncional': ?0, 'perfil': 'PROFESSOR' }")
	Optional<Professor> buscarPorRegistroFuncional(String registroFuncional);

}
