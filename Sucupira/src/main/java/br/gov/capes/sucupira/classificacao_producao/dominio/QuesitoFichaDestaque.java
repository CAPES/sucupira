package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="QUESITO_FICHA_DESTAQUE",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class QuesitoFichaDestaque implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name="seqQuesitoFichaDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_QUESITO_FICHA_DESTAQUE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqQuesitoFichaDestaque")
	@Column(name="ID_QUESITO_FICHA_DESTAQUE", nullable=false)
	private long id;
	
	@Column(name="NM_QUESITO",nullable=false)
	private String nome;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_FICHA_AVALIACAO_DESTAQUE")
	private FichaAvaliacaoDestaque fichaDestaque;
	
	@Column(name="NR_ORDEM",nullable=false)
	private long ordem;
	
	/** Indica se aparece o campo de parecer para o quesito */
	@Column(name="IN_EXIBE_PARECER",nullable=false)
	private boolean exibeParecer;
	
	/** Indica se aparece campo de justificativa para o quesito */
	@Column(name="IN_EXIBE_JUSTIFICATIVA",nullable=false)
	private boolean exibeJustificativa;
	
	/** Indica se o coordenador de área pode incluir novos itens ao quesito */
	@Column(name="IN_PERMITE_INCLUSAO_ITEM",nullable=false)
	private boolean permiteInclusaoItem;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "quesitoDestaque")
	private List<ParecerFichaDestaque> pareceres;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "quesito")
	private List<ItemFichaDestaque> itens;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public FichaAvaliacaoDestaque getFichaDestaque() {
		return fichaDestaque;
	}

	public void setFichaDestaque(FichaAvaliacaoDestaque fichaDestaque) {
		this.fichaDestaque = fichaDestaque;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public boolean isExibeParecer() {
		return exibeParecer;
	}

	public void setExibeParecer(boolean exibeParecer) {
		this.exibeParecer = exibeParecer;
	}

	public boolean isExibeJustificativa() {
		return exibeJustificativa;
	}

	public void setExibeJustificativa(boolean exibeJustificativa) {
		this.exibeJustificativa = exibeJustificativa;
	}

	public boolean isPermiteInclusaoItem() {
		return permiteInclusaoItem;
	}

	public void setPermiteInclusaoItem(boolean permiteInclusaoItem) {
		this.permiteInclusaoItem = permiteInclusaoItem;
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

	public List<ParecerFichaDestaque> getPareceres() {
		return pareceres;
	}

	public void setPareceres(List<ParecerFichaDestaque> pareceres) {
		this.pareceres = pareceres;
	}

	public List<ItemFichaDestaque> getItens() {
		return itens;
	}

	public void setItens(List<ItemFichaDestaque> itens) {
		this.itens = itens;
	}
	
			

}
