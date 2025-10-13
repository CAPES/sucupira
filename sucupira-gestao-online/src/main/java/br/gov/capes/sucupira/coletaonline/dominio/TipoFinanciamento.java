package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o tipo de financiamento
 * 
 * @author Jusabe Samuel
 *
 */

public class TipoFinanciamento implements PersistDBLog{
	
	/** Identificador do tipo de financiamento */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_TIPO_FINANCIAMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TIPO_FINANCIAMENTO")
	private long id;
	
	/** nome do tipo de financiamento */
	@Column(name="nm_tipo_financiamento")
	private String descricao;

	/** Indicador de financiamento de bolsa */
	@Column(name="in_financiamento_bolsa")
	private boolean inFinanciamentoBolsa;
	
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public boolean isInFinanciamentoBolsa() {
		return inFinanciamentoBolsa;
	}

	public void setInFinanciamentoBolsa(boolean inFinanciamentoBolsa) {
		this.inFinanciamentoBolsa = inFinanciamentoBolsa;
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
