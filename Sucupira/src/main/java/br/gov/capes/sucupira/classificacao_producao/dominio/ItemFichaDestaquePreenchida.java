package br.gov.capes.sucupira.classificacao_producao.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="ITEM_FIC_DEST_PREENCHIDA",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class ItemFichaDestaquePreenchida implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqItemFichaDestaquePreenchida", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_ITEM_FIC_DEST_PREENCHIDA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqItemFichaDestaquePreenchida")
	@Column(name="ID_ITEM_FIC_DEST_PREENCHIDA", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_QUESITO_FIC_DEST_PREENCHIDA")
	private QuesitoFichaDestaquePreenchida quesitoFichaPreenchida;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_ITEM_FICHA_DESTAQUE_AREA")
	private ItemFichaDestaqueArea itemArea;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PARECER_FICHA_DESTAQUE_AREA")
	private ParecerFichaDestaqueArea parecerArea;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public QuesitoFichaDestaquePreenchida getQuesitoFichaPreenchida() {
		return quesitoFichaPreenchida;
	}

	public void setQuesitoFichaPreenchida(QuesitoFichaDestaquePreenchida quesitoFichaPreenchida) {
		this.quesitoFichaPreenchida = quesitoFichaPreenchida;
	}

	public ItemFichaDestaqueArea getItemArea() {
		return itemArea;
	}

	public void setItemArea(ItemFichaDestaqueArea itemArea) {
		this.itemArea = itemArea;
	}

	public ParecerFichaDestaqueArea getParecerArea() {
		return parecerArea;
	}

	public void setParecerArea(ParecerFichaDestaqueArea parecerArea) {
		this.parecerArea = parecerArea;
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
	
}
