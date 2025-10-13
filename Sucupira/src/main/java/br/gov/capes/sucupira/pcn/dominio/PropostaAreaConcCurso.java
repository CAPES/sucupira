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
 * Representa uma associação entre áreas de concentração e cursos.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_area_concentracao_curso", schema="ppg_pcn")
public class PropostaAreaConcCurso implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.SQ_PROP_AREA_CONCENTRACAO_CURS", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_area_concen_curso")
	private long id;
	
	/** Representa as propostas de cursos novos */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_curso")
	private PropostaCurso propostaCurso;
	
	/** Representa as propostas de área de concentração  */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_area_concentracao")
	private PropostaAreaConcentracao propostaArea;
	
	/** Representa a proposta de programa ou de curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaCurso getPropostaCurso() {
		return propostaCurso;
	}

	public void setPropostaCurso(PropostaCurso propostaCurso) {
		this.propostaCurso = propostaCurso;
	}

	public PropostaAreaConcentracao getPropostaArea() {
		return propostaArea;
	}

	public void setPropostaArea(PropostaAreaConcentracao propostaArea) {
		this.propostaArea = propostaArea;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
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
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaAreaConcCurso){
			if(this.getId() != 0)
				return ((PropostaAreaConcCurso)obj).getId() == this.getId();
		}
		return false;
	}

}
