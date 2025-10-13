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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa a situação da bolsa do Discente
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="BOLSA_DISCENTE_SITUACAO", schema="PPG_ONLINE")
public class BolsaDiscenteSituacao implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_BOLSA_DISCENTE_SITUACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_BOLSA_DISCENTE_SITUACAO")
	private long id;

	/** Representa a situação da bolsa de iniciação científica de um Discente */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_TIPO_SITUACAO_BOLSA")
	private TipoSituacaoBolsa tipoSituacaoBolsa;
	
	/** Representa o Discente beneficiado com a bolsa de iniciação científica */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_DISCENTE_BOLSA")
	private DiscenteBolsa discenteBolsa;
	
	/** Indica a data atual da bolsa de iniciação científica */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_SITUACAO_BOLSA")
	private Date dataSituacaoBolsa;	
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoSituacaoBolsa getTipoSituacaoBolsa() {
		return tipoSituacaoBolsa;
	}

	public void setTipoSituacaoBolsa(TipoSituacaoBolsa tipoSituacaoBolsa) {
		this.tipoSituacaoBolsa = tipoSituacaoBolsa;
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

	public DiscenteBolsa getDiscenteBolsa() {
		return discenteBolsa;
	}

	public void setDiscenteBolsa(DiscenteBolsa discenteBolsa) {
		this.discenteBolsa = discenteBolsa;
	}

	public Date getDataSituacaoBolsa() {
		return dataSituacaoBolsa;
	}

	public void setDataSituacaoBolsa(Date dataSituacaoBolsa) {
		this.dataSituacaoBolsa = dataSituacaoBolsa;
	}

}
