package br.gov.capes.sucupira.ppgcoleta.dominio;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto dos principais dados da associação entre financiador e o projeto.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_financiador_contexto", schema="ppg_coleta")
public class AddFinanciadorProjeto implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_financiador_contexto", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_financiador_contexto")
	private long id;
	
	/** Representa o identificador do financiador do projeto */
	@Column(name="id_financiador_projeto")
	private long idFinanciadorProjeto;
	
	/** Associa a foto do Financiador à associação entre Financiador e o Projeto */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_agencia_fomento")
	private AddFinanciador addFinanciador;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Associa a foto de Contexto à associação enre Financiador e o Projeto */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_contexto")
	private AddContexto addContexto;
	
	/** Representa o identificador da Natureza de Financiamento */
	@Column(name="id_natureza_financiamento")
	private long idNaturezaFinanciamento;
	
	/** Representa o nome da Natureza de Financiamento */
	@Column(name="nm_natureza_financiamento")
	private String nomeNaturezaFinanciamento;
	
	/** Data de início de vigência do financiador */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_INICIO")
	private Date dataInicio;
	
	/** Data de fim de vigência do financiador */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_FIM")
	private Date dataFim;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transiente que representa o identificador do Programa Financiador */
	@Transient
	private long idProgramaFinanciador;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdFinanciadorProjeto() {
		return idFinanciadorProjeto;
	}

	public void setIdFinanciadorProjeto(long idFinanciadorProjeto) {
		this.idFinanciadorProjeto = idFinanciadorProjeto;
	}

	public AddFinanciador getAddFinanciador() {
		return addFinanciador;
	}

	public void setAddFinanciador(AddFinanciador addFinanciador) {
		this.addFinanciador = addFinanciador;
	}

	public AddContexto getAddContexto() {
		return addContexto;
	}

	public void setAddContexto(AddContexto addContexto) {
		this.addContexto = addContexto;
	}

	public long getIdNaturezaFinanciamento() {
		return idNaturezaFinanciamento;
	}

	public void setIdNaturezaFinanciamento(long idNaturezaFinanciamento) {
		this.idNaturezaFinanciamento = idNaturezaFinanciamento;
	}

	public String getNomeNaturezaFinanciamento() {
		return nomeNaturezaFinanciamento;
	}

	public void setNomeNaturezaFinanciamento(String nomeNaturezaFinanciamento) {
		this.nomeNaturezaFinanciamento = nomeNaturezaFinanciamento;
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
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof AddFinanciadorProjeto){
			if(this.getId() != 0)
				return ((AddFinanciadorProjeto)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdProgramaFinanciador() {
		return idProgramaFinanciador;
	}

	public void setIdProgramaFinanciador(long idProgramaFinanciador) {
		this.idProgramaFinanciador = idProgramaFinanciador;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

}
