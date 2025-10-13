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
@Table(name="QUESITO_FIC_DEST_PREENCHIDA",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class QuesitoFichaDestaquePreenchida implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqQuesitoFichaDestaquePreenchida", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_QUESITO_FIC_DEST_PREENCHIDA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqQuesitoFichaDestaquePreenchida")
	@Column(name="ID_QUESITO_FIC_DEST_PREENCHIDA", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_FICHA_DESTAQUE_PREENCHIDA")
	private FichaDestaquePreenchida fichaPreenchida;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_QUESITO_DESTAQUE_AREA")
	private QuesitoFichaDestaqueArea quesitoArea;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PARECER_FICHA_DESTAQUE_AREA")
	private ParecerFichaDestaqueArea parecerArea;
	
	@Column(name="TX_JUSTIFICATIVA")
	private String justificativa;
	
	@Column(name="TX_JUSTIFICATIVA_HOMOLOGACAO")
	private String justificativaHomologacao;

	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "quesitoFichaPreenchida")
	private List<ItemFichaDestaquePreenchida> itens;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaDestaquePreenchida getFichaPreenchida() {
		return fichaPreenchida;
	}

	public void setFichaPreenchida(FichaDestaquePreenchida fichaPreenchida) {
		this.fichaPreenchida = fichaPreenchida;
	}

	public QuesitoFichaDestaqueArea getQuesitoArea() {
		return quesitoArea;
	}

	public void setQuesitoArea(QuesitoFichaDestaqueArea quesitoArea) {
		this.quesitoArea = quesitoArea;
	}

	public ParecerFichaDestaqueArea getParecerArea() {
		return parecerArea;
	}

	public void setParecerArea(ParecerFichaDestaqueArea parecerArea) {
		this.parecerArea = parecerArea;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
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

	public List<ItemFichaDestaquePreenchida> getItens() {
		return itens;
	}

	public void setItens(List<ItemFichaDestaquePreenchida> itens) {
		this.itens = itens;
	}

	public String getJustificativaHomologacao() {
		return justificativaHomologacao;
	}

	public void setJustificativaHomologacao(String justificativaHomologacao) {
		this.justificativaHomologacao = justificativaHomologacao;
	}
	
}
