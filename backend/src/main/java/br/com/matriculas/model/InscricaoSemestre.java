package br.com.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.exception.RegraNegocioException;

@Document(collection = "inscricoes")
public class InscricaoSemestre {

	public static final int MAXIMO_OBRIGATORIAS = 4;
	public static final int MAXIMO_OPTATIVAS = 2;

	@Id
	private String id;
	private String alunoId;
	private String semestreId;
	private List<ItemMatricula> itens = new ArrayList<>();
	private Instant atualizadoEm;
	@Version
	private Long versao;

	public InscricaoSemestre() {
	}

	public InscricaoSemestre(String alunoId, String semestreId, Instant atualizadoEm) {
		this.alunoId = alunoId;
		this.semestreId = semestreId;
		this.atualizadoEm = atualizadoEm;
	}

	public boolean possuiDisciplinaAtiva(String ofertaDisciplinaId) {
		return itens.stream()
				.anyMatch(item -> item.isAtiva() && item.getOfertaDisciplinaId().equals(ofertaDisciplinaId));
	}

	public long contarAtivasPorTipo(TipoOpcao tipo) {
		return itens.stream()
				.filter(item -> item.isAtiva() && item.getTipoOpcao() == tipo)
				.count();
	}

	public void adicionarDisciplina(ItemMatricula novoItem, Instant instante) {
		if (possuiDisciplinaAtiva(novoItem.getOfertaDisciplinaId())) {
			throw new RegraNegocioException("Você já está matriculado nesta disciplina neste semestre.");
		}
		if (novoItem.getTipoOpcao() == TipoOpcao.OBRIGATORIA
				&& contarAtivasPorTipo(TipoOpcao.OBRIGATORIA) >= MAXIMO_OBRIGATORIAS) {
			throw new RegraNegocioException(
					"Limite máximo de 4 disciplinas obrigatórias (1ª opção) atingido neste semestre.");
		}
		if (novoItem.getTipoOpcao() == TipoOpcao.OPTATIVA
				&& contarAtivasPorTipo(TipoOpcao.OPTATIVA) >= MAXIMO_OPTATIVAS) {
			throw new RegraNegocioException(
					"Limite máximo de 2 disciplinas alternativas (optativas) atingido neste semestre.");
		}
		// Remove inscrição anterior já cancelada pelo aluno na mesma oferta para manter lista limpa no índice multikey
		itens.removeIf(item -> !item.isAtiva() && item.getOfertaDisciplinaId().equals(novoItem.getOfertaDisciplinaId()));
		itens.add(novoItem);
		this.atualizadoEm = instante;
	}

	public void cancelarDisciplina(String ofertaDisciplinaId, Instant instante) {
		ItemMatricula encontrado = itens.stream()
				.filter(item -> item.getStatus() == StatusItemMatricula.MATRICULADA
						&& item.getOfertaDisciplinaId().equals(ofertaDisciplinaId))
				.findFirst()
				.orElseThrow(() -> new RecursoNaoEncontradoException(
						"Matrícula ativa nesta disciplina não foi encontrada."));
		encontrado.setStatus(StatusItemMatricula.CANCELADA_PELO_ALUNO);
		this.atualizadoEm = instante;
	}

	public void consolidarItens(Map<String, StatusOferta> statusPorOferta, Instant instante) {
		for (ItemMatricula item : itens) {
			if (item.getStatus() == StatusItemMatricula.MATRICULADA) {
				StatusOferta statusOferta = statusPorOferta.get(item.getOfertaDisciplinaId());
				if (statusOferta == StatusOferta.ATIVA) {
					item.setStatus(StatusItemMatricula.CONFIRMADA);
				} else if (statusOferta == StatusOferta.CANCELADA) {
					item.setStatus(StatusItemMatricula.DISCIPLINA_CANCELADA);
				}
			}
		}
		this.atualizadoEm = instante;
	}

	public int calcularTotalCreditos() {
		return itens.stream()
				.filter(ItemMatricula::isAtiva)
				.mapToInt(ItemMatricula::getCreditos)
				.sum();
	}

	public BigDecimal calcularValorPrevisto() {
		return itens.stream()
				.filter(ItemMatricula::isAtiva)
				.map(ItemMatricula::getValor)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public List<ItemCobranca> gerarItensCobraveis() {
		return itens.stream()
				.filter(ItemMatricula::isAtiva)
				.map(i -> new ItemCobranca(i.getDisciplinaCodigo(), i.getDisciplinaNome(), i.getCreditos(),
						i.getTipoOpcao(), i.getValor()))
				.toList();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAlunoId() {
		return alunoId;
	}

	public void setAlunoId(String alunoId) {
		this.alunoId = alunoId;
	}

	public String getSemestreId() {
		return semestreId;
	}

	public void setSemestreId(String semestreId) {
		this.semestreId = semestreId;
	}

	public List<ItemMatricula> getItens() {
		return itens;
	}

	public void setItens(List<ItemMatricula> itens) {
		this.itens = itens != null ? itens : new ArrayList<>();
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public void setAtualizadoEm(Instant atualizadoEm) {
		this.atualizadoEm = atualizadoEm;
	}

	public Long getVersao() {
		return versao;
	}

	public void setVersao(Long versao) {
		this.versao = versao;
	}

}
