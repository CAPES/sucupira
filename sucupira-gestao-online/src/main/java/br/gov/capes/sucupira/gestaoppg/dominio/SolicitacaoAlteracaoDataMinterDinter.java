package br.gov.capes.sucupira.gestaoppg.dominio;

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
 * Solicitação de Alteração de data de início e fim de um programa minter/dinter
 * @author Rafael Amorim
 *
 */

@Entity
@Table(name="sol_alteracao_minter_dinter", schema="ppg_gestao")
public class SolicitacaoAlteracaoDataMinterDinter implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_sol_alteracao_minter_dinter", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOLICITACAO_MINTER_DINTER")
	private long id; 
	
	/** Representa uma solicitação feira pelo coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Representa o minter/dinter solicitado para alteração */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_minter_dinter")
	private ProgramaMinterDinter minterDinter;
	
	/** Atual data de início de minter/dinter */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_ANTIGO")
	private Date dataInicioAntiga;
	
	/** Nova data de início de minter/dinter */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_NOVO")
	private Date dataInicioNova;
	
	/** Atual data de fim de minter/dinter */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_ANTIGO")
	private Date dataFimAntiga;
	
	/** Nova data de fim de minter/dinter */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_NOVO")
	private Date dataFimNova;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public ProgramaMinterDinter getMinterDinter() {
		return minterDinter;
	}

	public void setMinterDinter(ProgramaMinterDinter minterDinter) {
		this.minterDinter = minterDinter;
	}

	public Date getDataInicioAntiga() {
		return dataInicioAntiga;
	}

	public void setDataInicioAntiga(Date dataInicioAntiga) {
		this.dataInicioAntiga = dataInicioAntiga;
	}

	public Date getDataInicioNova() {
		return dataInicioNova;
	}

	public void setDataInicioNova(Date dataInicioNova) {
		this.dataInicioNova = dataInicioNova;
	}

	public Date getDataFimAntiga() {
		return dataFimAntiga;
	}

	public void setDataFimAntiga(Date dataFimAntiga) {
		this.dataFimAntiga = dataFimAntiga;
	}

	public Date getDataFimNova() {
		return dataFimNova;
	}

	public void setDataFimNova(Date dataFimNova) {
		this.dataFimNova = dataFimNova;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	
	
	
}
