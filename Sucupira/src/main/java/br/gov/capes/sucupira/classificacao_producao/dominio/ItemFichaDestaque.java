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
@Table(name="ITEM_FICHA_DESTAQUE",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class ItemFichaDestaque implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqItemFichaDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_ITEM_FICHA_DESTAQUE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqItemFichaDestaque")
	@Column(name="ID_ITEM_FICHA_DESTAQUE", nullable=false)
	private long id;
	
	@Column(name="DS_TITULO_ITEM",nullable=false)
	private String titulo;
	
	@Column(name="NR_ORDEM",nullable=false)
	private long ordem;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_QUESITO_FICHA_DESTAQUE")
	private QuesitoFichaDestaque quesito;
	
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

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public QuesitoFichaDestaque getQuesito() {
		return quesito;
	}

	public void setQuesito(QuesitoFichaDestaque quesito) {
		this.quesito = quesito;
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
