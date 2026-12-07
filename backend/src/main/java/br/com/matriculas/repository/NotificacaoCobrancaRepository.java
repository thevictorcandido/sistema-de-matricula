package br.com.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.com.matriculas.model.NotificacaoCobranca;

public interface NotificacaoCobrancaRepository extends MongoRepository<NotificacaoCobranca, String> {

	List<NotificacaoCobranca> findByAlunoIdOrderByCriadaEmDesc(String alunoId);

	List<NotificacaoCobranca> findBySemestreIdOrderByCriadaEmDesc(String semestreId);

	List<NotificacaoCobranca> findAllByOrderByCriadaEmDesc();

}
