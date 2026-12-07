package br.com.matriculas.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import br.com.matriculas.exception.RegraNegocioException;

@Document(collection = "semestres")
public class SemestreLetivo {

	@Id
	private String id;
	private String codigo;
	private LocalDate inicioMatricula;
	private LocalDate fimMatricula;
	private StatusSemestre status = StatusSemestre.PLANEJADO;

	public SemestreLetivo() {
	}

	public SemestreLetivo(String codigo, LocalDate inicioMatricula, LocalDate fimMatricula, StatusSemestre status) {
		validarDatas(inicioMatricula, fimMatricula);
		this.codigo = codigo;
		this.inicioMatricula = inicioMatricula;
		this.fimMatricula = fimMatricula;
		this.status = status != null ? status : StatusSemestre.PLANEJADO;
	}

	private static void validarDatas(LocalDate inicio, LocalDate fim) {
		if (inicio == null || fim == null || fim.isBefore(inicio)) {
			throw new RegraNegocioException("A data final de matrículas não pode ser anterior à data inicial.");
		}
	}

	public void abrirMatriculas() {
		if (status == StatusSemestre.ENCERRADO) {
			throw new RegraNegocioException("Este semestre já teve o período de matrículas encerrado.");
		}
		this.status = StatusSemestre.MATRICULAS_ABERTAS;
	}

	public void encerrarMatriculas() {
		if (status != StatusSemestre.MATRICULAS_ABERTAS) {
			throw new RegraNegocioException("Somente um período de matrículas aberto pode ser encerrado.");
		}
		this.status = StatusSemestre.ENCERRADO;
	}

	public boolean aceitaAlteracaoMatricula(LocalDate hoje) {
		if (status != StatusSemestre.MATRICULAS_ABERTAS) {
			return false;
		}
		if (hoje == null || inicioMatricula == null || fimMatricula == null) {
			return false;
		}
		return !hoje.isBefore(inicioMatricula) && !hoje.isAfter(fimMatricula);
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public LocalDate getInicioMatricula() {
		return inicioMatricula;
	}

	public void setInicioMatricula(LocalDate inicioMatricula) {
		this.inicioMatricula = inicioMatricula;
	}

	public LocalDate getFimMatricula() {
		return fimMatricula;
	}

	public void setFimMatricula(LocalDate fimMatricula) {
		this.fimMatricula = fimMatricula;
	}

	public StatusSemestre getStatus() {
		return status;
	}

	public void setStatus(StatusSemestre status) {
		this.status = status;
	}

}
