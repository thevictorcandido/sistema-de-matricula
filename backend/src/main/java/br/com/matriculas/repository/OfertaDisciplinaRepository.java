package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.matriculas.model.OfertaDisciplina;

public interface OfertaDisciplinaRepository extends MongoRepository<OfertaDisciplina, String> {

	List<OfertaDisciplina> findBySemestreId(String semestreId);

	List<OfertaDisciplina> findBySemestreIdAndProfessorId(String semestreId, String professorId);

	List<OfertaDisciplina> findByProfessorId(String professorId);

	Optional<OfertaDisciplina> findBySemestreIdAndDisciplinaId(String semestreId, String disciplinaId);

	boolean existsBySemestreIdAndDisciplinaId(String semestreId, String disciplinaId);

	long countByDisciplinaId(String disciplinaId);

	long countByProfessorId(String professorId);

}
