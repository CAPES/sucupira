package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa uma associação entre áreas de concentração e disciplinas da proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_disciplina_area_conc", schema="ppg_pcn")
public class PropostaAreaConcDisciplina implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_disciplina_area_conc", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_disciplina_area_conc")
	private long id;
	
	/** Representa as propostas de Disciplina */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_disciplina")
	private PropostaDisciplina propostaDisciplina;
	
	/** Representa as propostas de área de concentração associadas a concursos */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_area_concen_curso")
	private PropostaAreaConcCurso areaConcCurso;
	
	/** Representa as propostas de cursos novos */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_curso")
	private PropostaCurso propostaCurso;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaAreaConcDisciplina){
			return ((PropostaAreaConcDisciplina)obj).getId() == id;
		}
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaDisciplina getPropostaDisciplina() {
		return propostaDisciplina;
	}

	public void setPropostaDisciplina(PropostaDisciplina propostaDisciplina) {
		this.propostaDisciplina = propostaDisciplina;
	}

	public PropostaAreaConcCurso getAreaConcCurso() {
		return areaConcCurso;
	}

	public void setAreaConcCurso(PropostaAreaConcCurso areaConcCurso) {
		this.areaConcCurso = areaConcCurso;
	}

	public PropostaCurso getPropostaCurso() {
		return propostaCurso;
	}

	public void setPropostaCurso(PropostaCurso propostaCurso) {
		this.propostaCurso = propostaCurso;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

}
