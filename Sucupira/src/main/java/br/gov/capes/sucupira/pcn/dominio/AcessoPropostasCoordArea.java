package br.gov.capes.sucupira.pcn.dominio;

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

import br.gov.capes.comum.ppg_pcn.adapter.dominio.AcessoPropostasCoordAreaAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;

/**
 * Representa as permissões do coordenador de área para a visualização de 
 * propostas para sua área
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="permissao_proposta_coord_area", schema="ppg_pcn")
public class AcessoPropostasCoordArea implements AcessoPropostasCoordAreaAdapter{
	
	public static final long ACESSO_COORDENADOR_AREA = 1;
	
	public static final long ACESSO_COMISSAO = 2;
	
	/** Identificador de entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_permissao_prop_coord_area", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_permissao_prop_coord_area")
	private long id;
	
	/** Representa a proposta de programa e de curso */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Representa o tipo de etapa de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_etapa")
	private TipoEtapa tipoEtapa;
	
	/** Indica o tipo de acesso pelo coordenador */
	@Column(name="tp_acesso")
	private long tipoAcesso;
	
	/** Representa a área de avaliação associada ao coordenador */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica a data de início da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_inicial")
	private Date dataInicial;
	
	/** Indica a data de fim da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_final")
	private Date dataFinal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica o evento cujo os membros podem ter acesso a visualização das propostas*/
	@Column(name="id_evento_sae")
	private Long eventoSAE;
	
	/**
	 * Inicializa os dados
	 */
	public void inicializaDados(){
		proposta = new PropostaPrograma();
		areaAvaliacao = new AreaAvaliacao();
	}
	
	/**
	 * Representa o acesso do coordenador de área
	 * 
	 * @return
	 */
	public boolean isAcessoCoordenadorArea(){
		return tipoAcesso == ACESSO_COORDENADOR_AREA;
	}
	
	/**
	 * Representa o acesso de comissão
	 * 
	 * @return
	 */
	public boolean isAcessoComissao(){
		return tipoAcesso == ACESSO_COMISSAO;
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

	public Long getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(Long eventoSAE) {
		this.eventoSAE = eventoSAE;
	}
	
	@Override
	public long ACESSO_COORDENADOR_AREA() {
		return ACESSO_COORDENADOR_AREA;
	}
	
	@Override
	public long ACESSO_COMISSAO() {
		return ACESSO_COMISSAO;
	}
	
}