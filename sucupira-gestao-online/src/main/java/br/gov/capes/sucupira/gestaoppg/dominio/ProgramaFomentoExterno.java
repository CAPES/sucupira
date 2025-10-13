package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.ProgramaFomento;

/**
 * Entidade que representa o Programa de Fomento Externo
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="programa_fomento_externo", schema="ppg_gestao")
public class ProgramaFomentoExterno implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_programa_externo")
	private long id;
	
	/** Representa o programa de fomento externo */
	@ManyToOne
	@JoinColumn(name="id_programa_externo", updatable=false,insertable=false)
	private ProgramaFomento programaFomento;
	
	/** Representa o financiador associado ao programa de fomento externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_agencia_fomento")
	private Financiador financiador;
	
	/** Representa a solicitação de programa de fomento externo */
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="id_sol_prog_fomento_externo")
	private SolicitacaoProgramaFomentoExterno solicitacao;
	
	/** Indica o nome de programa de fomento externo */
	@Column(name="nm_programa_externo")
	private String nmProgramaExterno;
	
	/** Indica a sigla de nome do programa de fomento externo */
	@Column(name="sg_programa_externo")
	private String sgProgramaExterno;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Data de início do programa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Data de fim do programa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	public ProgramaFomentoExterno(){
		
	}
	
	public ProgramaFomentoExterno(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmProgramaExterno() {
		return nmProgramaExterno;
	}

	public void setNmProgramaExterno(String nmProgramaExterno) {
		this.nmProgramaExterno = nmProgramaExterno;
	}

	public String getSgProgramaExterno() {
		return sgProgramaExterno;
	}

	public void setSgProgramaExterno(String sgProgramaExterno) {
		this.sgProgramaExterno = sgProgramaExterno;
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

	public Financiador getFinanciador() {
		return financiador;
	}

	public void setFinanciador(Financiador financiador) {
		this.financiador = financiador;
	}

	public ProgramaFomento getProgramaFomento() {
		return programaFomento;
	}

	public void setProgramaFomento(ProgramaFomento programaFomento) {
		this.programaFomento = programaFomento;
	}

	

	public SolicitacaoProgramaFomentoExterno getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoProgramaFomentoExterno solicitacao) {
		this.solicitacao = solicitacao;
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
		
		if(obj instanceof ProgramaFomentoExterno){
			if(this.getId() != 0)
				return ((ProgramaFomentoExterno)obj).getId() == this.getId();
		}
		return false;
	}
}
