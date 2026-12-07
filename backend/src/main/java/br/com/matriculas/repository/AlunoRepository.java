package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import br.com.matriculas.model.Aluno;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

	@Query(value = "{ 'perfil': 'ALUNO' }", sort = "{ 'nome': 1 }")
	List<Aluno> listarTodosOrdenados();

	@Query("{ '_id': ?0, 'perfil': 'ALUNO' }")
	Optional<Aluno> buscarDiscentePorId(String id);

	@Query("{ 'matricula': ?0, 'perfil': 'ALUNO' }")
	Optional<Aluno> buscarPorMatricula(String matricula);

	@Query(value = "{ 'cursoId': ?0, 'perfil': 'ALUNO' }", count = true)
	long contarPorCursoId(String cursoId);

}
