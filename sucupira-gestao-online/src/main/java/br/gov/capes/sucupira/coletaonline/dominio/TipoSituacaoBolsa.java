package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o tipo da situação da bolsa
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="TIPO_SITUACAO_BOLSA", schema="PPG_ONLINE")
public class TipoSituacaoBolsa implements PersistDBLog{

	/** Número que representa a situação */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_TIPO_SITUACAO_BOLSA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TIPO_SITUACAO_BOLSA")
	private long id;

	/** Denominação da situação */
	@Column(name="NM_TIPO_SITUACAO_BOLSA")
	private String nmTipoSituacaoBolsa;
	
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

	public String getNmTipoSituacaoBolsa() {
		return nmTipoSituacaoBolsa;
	}

	public void setNmTipoSituacaoBolsa(String nmTipoSituacaoBolsa) {
		this.nmTipoSituacaoBolsa = nmTipoSituacaoBolsa;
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
