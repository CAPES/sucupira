package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.SequenceGenerator;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

@MappedSuperclass
public abstract class AbstractIndicacaoDestaqueProducao implements PersistDBLog {

	@Id
	@SequenceGenerator(name="seqIndicacaoDestaqProd", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_INDICACAO_DESTAQUE_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqIndicacaoDestaqProd")
	@Column(name="ID_INDICACAO_DESTAQUE_PRODUCAO", nullable=false)
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_EVENTO_INDICACAO",nullable=false)
	private EventoIndicacaoDestaque eventoIndicacao;
	
	@Fetch(FetchMode.JOIN)
	@ManyToOne
	@JoinColumn(name="ID_PROGRAMA",nullable=false)
	private Programa programa;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_INSTITUICAO_ENSINO",nullable=false)
	private InstituicaoEnsino instituicaoEnsino;
	
	@Fetch(FetchMode.JOIN)
	@ManyToOne
	@JoinColumn(name="id_add_producao_intelectual",nullable=false)
	private AddProducao addProducao;
	
	@Lob
	@Column(name="DS_JUSTIFICATIVA",nullable=false)
	private String justificativa;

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

	public EventoIndicacaoDestaque getEventoIndicacao() {
		return eventoIndicacao;
	}

	public void setEventoIndicacao(EventoIndicacaoDestaque eventoIndicacao) {
		this.eventoIndicacao = eventoIndicacao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public AddProducao getAddProducao() {
		return addProducao;
	}

	public void setAddProducao(AddProducao addProducao) {
		this.addProducao = addProducao;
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
}
