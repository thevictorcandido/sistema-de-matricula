package br.com.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ofertas_disciplina")
public class OfertaDisciplina {

	public static final int MINIMO_PADRAO = 3;
	public static final int MAXIMO_PADRAO = 60;

	@Id
	private String id;
	private String semestreId;
	private String disciplinaId;
	private String cursoId;
	private String professorId;
	private String horario;
	private int totalMatriculados;
	private int minimoAlunos = MINIMO_PADRAO;
	private int maximoAlunos = MAXIMO_PADRAO;
	private StatusOferta status = StatusOferta.ABERTA;
	@Version
	private Long versao;

	public OfertaDisciplina() {
	}

	public OfertaDisciplina(String semestreId, String disciplinaId, String cursoId, String professorId,
			String horario) {
		this.semestreId = semestreId;
		this.disciplinaId = disciplinaId;
		this.cursoId = cursoId;
		this.professorId = professorId;
		this.horario = horario;
		this.totalMatriculados = 0;
		this.minimoAlunos = MINIMO_PADRAO;
		this.maximoAlunos = MAXIMO_PADRAO;
		this.status = StatusOferta.ABERTA;
	}

	public boolean possuiVagaDisponivel() {
		return status == StatusOferta.ABERTA && totalMatriculados < maximoAlunos;
	}

	public boolean atingiuQuorumMinimo() {
		return totalMatriculados >= minimoAlunos;
	}

	/**
	 * Ao final do período de matrículas, uma disciplina só fica ativa se tiver pelo menos 3 alunos
	 * matriculados; caso contrário, é cancelada.
	 */
	public StatusOferta consolidarNoEncerramento() {
		this.status = totalMatriculados >= minimoAlunos ? StatusOferta.ATIVA : StatusOferta.CANCELADA;
		return this.status;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSemestreId() {
		return semestreId;
	}

	public void setSemestreId(String semestreId) {
		this.semestreId = semestreId;
	}

	public String getDisciplinaId() {
		return disciplinaId;
	}

	public void setDisciplinaId(String disciplinaId) {
		this.disciplinaId = disciplinaId;
	}

	public String getCursoId() {
		return cursoId;
	}

	public void setCursoId(String cursoId) {
		this.cursoId = cursoId;
	}

	public String getProfessorId() {
		return professorId;
	}

	public void setProfessorId(String professorId) {
		this.professorId = professorId;
	}

	public String getHorario() {
		return horario;
	}

	public void setHorario(String horario) {
		this.horario = horario;
	}

	public int getTotalMatriculados() {
		return totalMatriculados;
	}

	public void setTotalMatriculados(int totalMatriculados) {
		this.totalMatriculados = totalMatriculados;
	}

	public int getMinimoAlunos() {
		return minimoAlunos;
	}

	public void setMinimoAlunos(int minimoAlunos) {
		this.minimoAlunos = minimoAlunos;
	}

	public int getMaximoAlunos() {
		return maximoAlunos;
	}

	public void setMaximoAlunos(int maximoAlunos) {
		this.maximoAlunos = maximoAlunos;
	}

	public StatusOferta getStatus() {
		return status;
	}

	public void setStatus(StatusOferta status) {
		this.status = status;
	}

	public Long getVersao() {
		return versao;
	}

	public void setVersao(Long versao) {
		this.versao = versao;
	}

}
