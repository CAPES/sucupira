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
@Table(name="QUESITO_DESTAQUE_AREA",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class QuesitoFichaDestaqueArea implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqQuesitoFichaDestaqueArea", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_QUESITO_DESTAQUE_AREA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqQuesitoFichaDestaqueArea")
	@Column(name="ID_QUESITO_DESTAQUE_AREA", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_FICHA_DESTAQUE_AREA")
	private FichaAvaliacaoDestaqueArea fichaDestaqueArea;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_QUESITO_FICHA_DESTAQUE")
	private QuesitoFichaDestaque quesito;
	
	@Column(name="NR_ORDEM",nullable=false)
	private long ordem;
	
	@Column(name="NM_QUESITO",nullable=false)
	private String nome;
	
	@Column(name="IN_EXIBE_PARECER",nullable=false)
	private boolean exibeParecer;
	
	@Column(name="IN_EXIBE_JUSTIFICATIVA",nullable=false)
	private boolean exibeJustificativa;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "quesitoDestaqueArea")
	private List<ParecerFichaDestaqueArea> pareceres;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "quesitoArea")
	private List<ItemFichaDestaqueArea> itens;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacaoDestaqueArea getFichaDestaqueArea() {
		return fichaDestaqueArea;
	}

	public void setFichaDestaqueArea(FichaAvaliacaoDestaqueArea fichaDestaqueArea) {
		this.fichaDestaqueArea = fichaDestaqueArea;
	}

	public QuesitoFichaDestaque getQuesito() {
		return quesito;
	}

	public void setQuesito(QuesitoFichaDestaque quesito) {
		this.quesito = quesito;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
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

	public List<ParecerFichaDestaqueArea> getPareceres() {
		return pareceres;
	}

	public void setPareceres(List<ParecerFichaDestaqueArea> pareceres) {
		this.pareceres = pareceres;
	}

	public List<ItemFichaDestaqueArea> getItens() {
		return itens;
	}

	public void setItens(List<ItemFichaDestaqueArea> itens) {
		this.itens = itens;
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

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
}
