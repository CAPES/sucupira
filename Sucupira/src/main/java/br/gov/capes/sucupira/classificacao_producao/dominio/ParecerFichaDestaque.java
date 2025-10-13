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
@Table(name="PARECER_FICHA_DESTAQUE",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class ParecerFichaDestaque implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name="seqParecerFichaDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_PARECER_FICHA_DESTAQUE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqParecerFichaDestaque")
	@Column(name="ID_PARECER_FICHA_DESTAQUE", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_FICHA_AVALIACAO_DESTAQUE")
	private FichaAvaliacaoDestaque fichaDestaque;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_QUESITO_FICHA_DESTAQUE")
	private QuesitoFichaDestaque quesitoDestaque;
	
	@Column(name="NR_ORDEM",nullable=false)
	private long ordem;
	
	@Column(name="DS_PARECER",nullable=false)
	private String descricao;
	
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

	public FichaAvaliacaoDestaque getFichaDestaque() {
		return fichaDestaque;
	}

	public void setFichaDestaque(FichaAvaliacaoDestaque fichaDestaque) {
		this.fichaDestaque = fichaDestaque;
	}

	public QuesitoFichaDestaque getQuesitoDestaque() {
		return quesitoDestaque;
	}

	public void setQuesitoDestaque(QuesitoFichaDestaque quesitoDestaque) {
		this.quesitoDestaque = quesitoDestaque;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
