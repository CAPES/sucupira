package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;
import java.util.List;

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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Representa uma solicitação de mudança de área de uma proposta
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_mudanca_area", schema="ppg_avaliacao")
public class MudancaAreaProposta implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_prop_mudanca_area", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_mudanca_area")
	private long id;
	
	/** Indica a proposta que irá mudar de área */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Indica a ficha que a proposta estava inserida */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	private FichaAvaliacaoPreenchida ficha;
	
	/** Indica a área de origem da proposta */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_conhecimento_origem")
	private AreaConhecimento areaOrigem;
	
	/** Indica a área de destino da proposta */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_conhecimento_destino")
	private AreaConhecimento areaDestino;
	
	/** Indica a situação da solicitação de mudança de área */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_prop_mudanca_area")
	private SituacaoMudancaAreaProposta situacao;
	
	/** Data e hora que foi cadastrado */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que representa a comissão responsável pela solicitação de mudança de área */
	@Transient
	private List<ContextoRelacionamento> comissaoSolicitante;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		proposta = new PropostaPrograma();
		ficha = new FichaAvaliacaoPreenchida();
		areaOrigem = new AreaConhecimento();
		areaDestino = new AreaConhecimento();
		situacao = new SituacaoMudancaAreaProposta();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}

	public FichaAvaliacaoPreenchida getFicha() {
		return ficha;
	}

	public void setFicha(FichaAvaliacaoPreenchida ficha) {
		this.ficha = ficha;
	}

	public AreaConhecimento getAreaOrigem() {
		return areaOrigem;
	}

	public void setAreaOrigem(AreaConhecimento areaOrigem) {
		this.areaOrigem = areaOrigem;
	}

	public AreaConhecimento getAreaDestino() {
		return areaDestino;
	}

	public void setAreaDestino(AreaConhecimento areaDestino) {
		this.areaDestino = areaDestino;
	}

	public SituacaoMudancaAreaProposta getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoMudancaAreaProposta situacao) {
		this.situacao = situacao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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

	public List<ContextoRelacionamento> getComissaoSolicitante() {
		return comissaoSolicitante;
	}

	public void setComissaoSolicitante(
			List<ContextoRelacionamento> comissaoSolicitante) {
		this.comissaoSolicitante = comissaoSolicitante;
	}

}
