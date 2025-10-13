package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa as informações de bolsa de iniciação científica do Discente
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="DISCENTE_BOLSA", schema="PPG_ONLINE")
public class DiscenteBolsa implements PersistDBLog{

	/** Identificador sequencial da bolsa do discente */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DISCENTE_BOLSA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DISCENTE_BOLSA")
	private long id;

	/** Identificador do discente que um relacioamento da pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_DISCENTE")
	private Discente discente;
	
	/** Transient que representa o financiador do programa e o tipo de financiamento */
	@Transient
	private FinanciadorProgramaTpBolsa financiadorProgramaTpBolsa;
	
	/** Data de ínicio da bolsa */
	@Column(name="DT_INICIO_BOLSA")
	private Date dtInicioBolsa;
	
	/** Data de fim da bolsa */
	@Column(name="DT_FIM_BOLSA")
	private Date dtFimBolsa;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public DiscenteBolsa(){
		financiadorProgramaTpBolsa = new FinanciadorProgramaTpBolsa();
		financiadorProgramaTpBolsa.setProgramaFinanciador(new ProgramaFinanciador());
		financiadorProgramaTpBolsa.setTipoFinanciamento(new TipoFinanciamento());
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public FinanciadorProgramaTpBolsa getFinanciadorProgramaTpBolsa() {
		return financiadorProgramaTpBolsa;
	}

	public void setFinanciadorProgramaTpBolsa(FinanciadorProgramaTpBolsa financiadorProgramaTpBolsa) {
		this.financiadorProgramaTpBolsa = financiadorProgramaTpBolsa;
	}

	public Date getDtInicioBolsa() {
		return dtInicioBolsa;
	}

	public void setDtInicioBolsa(Date dtInicioBolsa) {
		this.dtInicioBolsa = dtInicioBolsa;
	}

	public Date getDtFimBolsa() {
		return dtFimBolsa;
	}

	public void setDtFimBolsa(Date dtFimBolsa) {
		this.dtFimBolsa = dtFimBolsa;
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
