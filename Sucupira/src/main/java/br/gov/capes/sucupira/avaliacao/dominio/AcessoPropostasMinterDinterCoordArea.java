package br.gov.capes.sucupira.avaliacao.dominio;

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
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

/**
 * Entidade responsável pelas informações de acesso do coordenador de área as proposta
 * Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Entity
@Table(name="PERMISSAO_PROD_MD_COORD_AREA", schema="PPG_MINTER_DINTER")
public class AcessoPropostasMinterDinterCoordArea implements PersistDBLog {

	public static final long ACESSO_COORDENADOR_AREA = 1;

	public static final long ACESSO_COMISSAO = 2;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_permissao_prop_coord_area", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "ID_PERMISSAO_PROP_COORD_AREA")
	private long id;

	/** Representa uma proposta Minter/Dinter */
	@Fetch(FetchMode.JOIN)
	@ManyToOne
	@JoinColumn(name = "ID_PROPOSTA_MINTER_DINTER")
	private PropostaMinterDinter proposta;

	/** Representa o tipo de etapa de avaliação */
	@Fetch(FetchMode.JOIN)
	@ManyToOne
	@JoinColumn(name = "ID_TIPO_ETAPA")
	private TipoEtapa tipoEtapa;

	/** Representa o tipo de acesso associado ao coordenador de área */
	@Column(name = "TP_ACESSO")
	private long tipoAcesso;

	/** Representa a área de avaliação */
	@Fetch(FetchMode.JOIN)
	@ManyToOne
	@JoinColumn(name = "ID_AREA_AVALIACAO")
	private AreaAvaliacao areaAvaliacao;

	/** Indica a data de início da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_INICIAL")
	private Date dataInicial;

	/** Indica a data de fim da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_FINAL")
	private Date dataFinal;

	/** Usuário que realizou a última alteração */
	@Column(name = "DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;

	@Column(name = "ID_EVENTO_SAE")
	private long eventoSAE;

	
	/**
	 * Resposável por inicializar os dados
	 */
	public void inicializaDados() {
		proposta = new PropostaMinterDinter();
		areaAvaliacao = new AreaAvaliacao();
	}

	public boolean isAcessoCoordenadorArea() {
		return tipoAcesso == ACESSO_COORDENADOR_AREA;
	}

	public boolean isAcessoComissao() {
		return tipoAcesso == ACESSO_COMISSAO;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public long getTipoAcesso() {
		return tipoAcesso;
	}

	public void setTipoAcesso(long tipoAcesso) {
		this.tipoAcesso = tipoAcesso;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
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

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AcessoPropostasMinterDinterCoordArea other = (AcessoPropostasMinterDinterCoordArea) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public long getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(long eventoSAE) {
		this.eventoSAE = eventoSAE;
	}
	
}
