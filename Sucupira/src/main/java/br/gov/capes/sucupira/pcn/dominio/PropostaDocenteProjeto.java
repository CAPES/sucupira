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
 * Representa uma associação entre docentes e projetos de pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_docente_projeto", schema="ppg_pcn")
public class PropostaDocenteProjeto implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_docente_projeto", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_docente_projeto")
	private long id;
	
	/** Representa a proposta por docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_docente")
	private PropostaDocente propostaDocente;
	
	/** Representa proposta de projeto de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_projeto_pesquisa")
	private PropostaProjetoPesquisa propostaProjeto;
	
	/** Representa a proposta de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Indica o Docente responsável pelo projeto */
	@Column(name="in_responsavel")
	private boolean responsavel;
	
	/** Usuárui que realizou a última alteração */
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

	public PropostaProjetoPesquisa getPropostaProjeto() {
		return propostaProjeto;
	}

	public void setPropostaProjeto(PropostaProjetoPesquisa propostaProjeto) {
		this.propostaProjeto = propostaProjeto;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public boolean isResponsavel() {
		return responsavel;
	}

	public void setResponsavel(boolean responsavel) {
		this.responsavel = responsavel;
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
		
		if(obj instanceof PropostaDocenteProjeto){
			if(this.getId() != 0)
				return ((PropostaDocenteProjeto)obj).getId() == this.getId();
		}
		return false;
	}
	
}
