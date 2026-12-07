package br.com.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.matriculas.model.InscricaoSemestre;

public interface InscricaoSemestreRepository extends MongoRepository<InscricaoSemestre, String> {

	Optional<InscricaoSemestre> findByAlunoIdAndSemestreId(String alunoId, String semestreId);

	List<InscricaoSemestre> findBySemestreId(String semestreId);

}
