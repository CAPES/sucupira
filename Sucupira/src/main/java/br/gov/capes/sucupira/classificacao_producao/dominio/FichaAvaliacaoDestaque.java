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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="FICHA_AVALIACAO_DESTAQUE",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class FichaAvaliacaoDestaque implements PersistDBLog {
	
	@Id
	@SequenceGenerator(name="seqFichaAvaliacaoDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_FICHA_AVALIACAO_DESTAQUE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqFichaAvaliacaoDestaque")
	@Column(name="ID_FICHA_AVALIACAO_DESTAQUE", nullable=false)
	private long id;
	
	@Column(name="NM_FICHA_AVALIACAO_DESTAQUE",nullable=false)
	private String nome;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_EVENTO_INDICACAO")
	private EventoIndicacaoDestaque evento;
	
	/** Indica se o coordenador de área pode adicionar um novo quesito */
	@Column(name="IN_PERMITE_INCLUSAO_QUESITO",nullable=false)
	private boolean permiteInclusaoQuesito;
	
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	@Column(name="ID_DOCUMENTO")
	private Long idDocumento;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "fichaDestaque")
	private List<QuesitoFichaDestaque> quesitos;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "fichaDestaque")
	private List<ParecerFichaDestaque> pareceres;
	
	@Transient
	private Arquivo arquivo;
	
	public FichaAvaliacaoDestaque() {
		super();
		evento = new EventoIndicacaoDestaque();
	}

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

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public boolean isPermiteInclusaoQuesito() {
		return permiteInclusaoQuesito;
	}

	public void setPermiteInclusaoQuesito(boolean permiteInclusaoQuesito) {
		this.permiteInclusaoQuesito = permiteInclusaoQuesito;
	}
	
	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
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

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public List<QuesitoFichaDestaque> getQuesitos() {
		return quesitos;
	}

	public void setQuesitos(List<QuesitoFichaDestaque> quesitos) {
		this.quesitos = quesitos;
	}

	public List<ParecerFichaDestaque> getPareceres() {
		return pareceres;
	}

	public void setPareceres(List<ParecerFichaDestaque> pareceres) {
		this.pareceres = pareceres;
	}

	public FichaAvaliacaoDestaque(long id) {
		super();
		this.id = id;
	}
	
}
