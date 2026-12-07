package br.com.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "notificacoes_cobranca")
public class NotificacaoCobranca {

	@Id
	private String id;
	private String protocolo;
	private String inscricaoId;
	private String alunoId;
	private String semestreId;
	private List<ItemCobranca> itens = new ArrayList<>();
	private int totalCreditos;
	private BigDecimal valorTotal;
	private String motivo;
	private StatusNotificacao status = StatusNotificacao.PENDENTE;
	private Instant criadaEm;
	private Instant enviadaEm;

	public NotificacaoCobranca() {
	}

	public NotificacaoCobranca(String protocolo, String inscricaoId, String alunoId, String semestreId,
			List<ItemCobranca> itens, int totalCreditos, BigDecimal valorTotal, String motivo, Instant criadaEm) {
		this.protocolo = protocolo;
		this.inscricaoId = inscricaoId;
		this.alunoId = alunoId;
		this.semestreId = semestreId;
		this.itens = itens != null ? new ArrayList<>(itens) : new ArrayList<>();
		this.totalCreditos = totalCreditos;
		this.valorTotal = valorTotal;
		this.motivo = motivo;
		this.status = StatusNotificacao.PENDENTE;
		this.criadaEm = criadaEm;
	}

	public void marcarEnviada(Instant instante) {
		this.status = StatusNotificacao.ENVIADA;
		this.enviadaEm = instante;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getProtocolo() {
		return protocolo;
	}

	public void setProtocolo(String protocolo) {
		this.protocolo = protocolo;
	}

	public String getInscricaoId() {
		return inscricaoId;
	}

	public void setInscricaoId(String inscricaoId) {
		this.inscricaoId = inscricaoId;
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

	public List<ItemCobranca> getItens() {
		return itens;
	}

	public void setItens(List<ItemCobranca> itens) {
		this.itens = itens != null ? itens : new ArrayList<>();
	}

	public int getTotalCreditos() {
		return totalCreditos;
	}

	public void setTotalCreditos(int totalCreditos) {
		this.totalCreditos = totalCreditos;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public void setValorTotal(BigDecimal valorTotal) {
		this.valorTotal = valorTotal;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}

	public StatusNotificacao getStatus() {
		return status;
	}

	public void setStatus(StatusNotificacao status) {
		this.status = status;
	}

	public Instant getCriadaEm() {
		return criadaEm;
	}

	public void setCriadaEm(Instant criadaEm) {
		this.criadaEm = criadaEm;
	}

	public Instant getEnviadaEm() {
		return enviadaEm;
	}

	public void setEnviadaEm(Instant enviadaEm) {
		this.enviadaEm = enviadaEm;
	}

}
