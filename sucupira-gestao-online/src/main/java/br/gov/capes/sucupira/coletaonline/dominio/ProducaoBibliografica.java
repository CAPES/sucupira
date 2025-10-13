package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Entidade que representa uma Produção Bibliográfica
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="producao_bibliografica", schema="ppg_online")
public class ProducaoBibliografica extends AbstractProducao{
	
	/** Data e hora da última alteração */
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	private String dsUsuarioUltimaAlteracao;

	/** Identificador da entidade */
	@Id
	@Column(name="id_producao_bibliografica")
	public long getId(){
		return super.id;
	}
	
	/** Representa a produção intelectual */
	@ManyToOne
	@JoinColumn(name="id_producao_bibliografica", insertable=false, updatable = false)
	public Producao getProducao(){
		return super.producao;
	}
	
	/** Representa o tipo de produção intelectual */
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

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
}
