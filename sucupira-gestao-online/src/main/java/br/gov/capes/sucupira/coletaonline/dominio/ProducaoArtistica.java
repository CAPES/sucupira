package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Entidade que representa uma Produção Artística
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="producao_artistica", schema="ppg_online")
public class ProducaoArtistica extends AbstractProducao{
	
	
	/** Data e hora da última alteração */
	private Date dhUltimaAlteracao;
	private String dsUsuarioUltimaAlteracao;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_producao_artistica")
	public long getId() {
		return super.id;
	}
	
	/** Representa as produções intelectuais */
	@ManyToOne
	@JoinColumn(name="id_producao_artistica", insertable=false, updatable = false)
	public Producao getProducao(){
		return super.producao;
	}
	
	/** Representa os tipos de produção intelectual */
	@ManyToOne
	@JoinColumn(name="ID_TP_PRODUCAO")
	public TipoProducao getTipoProducao() {
		return super.tipoProducao;
	}	

	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}	

	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")	
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
}
