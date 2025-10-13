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
 * Representa uma associação entre docentes e disciplinas da proposta.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_disciplina_docente", schema="ppg_pcn")
public class PropostaDocenteDisciplina implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_disciplina_docente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_disciplina_docente")
	private long id;
	
	/** Representa a proposta pro docentes */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_docente")
	private PropostaDocente propostaDocente;
	
	/** Representa a proposta de Disciplinas */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_disciplina")
	private PropostaDisciplina propostaDisciplina;
	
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

	public PropostaDocente getPropostaDocente() {
		return propostaDocente;
	}

	public void setPropostaDocente(PropostaDocente propostaDocente) {
		this.propostaDocente = propostaDocente;
	}

	public PropostaDisciplina getPropostaDisciplina() {
		return propostaDisciplina;
	}

	public void setPropostaDisciplina(PropostaDisciplina propostaDisciplina) {
		this.propostaDisciplina = propostaDisciplina;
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
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PropostaDocenteDisciplina){
			if(this.getId() != 0)
				return ((PropostaDocenteDisciplina)obj).getId() == this.getId();
			
		}
		return false;
	}
	
}
