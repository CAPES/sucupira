package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Representa uma solicitação de cadastro de veículo.
 * 
 * @author Bernardo Souza
 *
 */
@Entity
@Table(name="sol_cadastro_veiculo", schema="ppg_online")
public class SolicitacaoCadastroVeiculo implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_SOL_CADASTRO_VEICULO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOL_CADASTRO_VEICULO")
	private long id;
	
	/** Representa uma solicitação de cadastro feita pelo coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	@Column(name="ID_VEICULO_PUBLICACAO")
	private Long idVeiculoPublicacao;
	
	@Transient
	private VeiculoPublicacaoAdapter veiculoPublicacao;
	
	/** Representa a denominação do veículo */
	@Column(name="nm_veiculo")
	private String nmVeiculo;
	
	/** Representa os tipos de produção qualis */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao_qualis", referencedColumnName="id_tipo_producao")
	private TipoProducaoQualis tipoProducaoQualis;
	
	/** Representa um sub tipo de produção intelectual */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_TP_SUBTP_PRODUCAO")
	private SubtipoProducao subtipoProducao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa a proposta caso a solicitação seja pela APCN */	
	@Column(name="ID_PROP_PROGRAMA")
	private Long idPropostaPrograma;	
	
	@Transient
	private PropostaProgramaAdapter propostaPrograma;
	
	/** Transient que representa uma coleção de coordenadores interessados na solicitação */
	@Transient
	private Collection<InteressadoSolicitacao> interessados;
	
	/** Transient que representa os usuários interessados na solicitação */
	@Transient
	private Collection<InteressadoSolicitacao> programasInteressados;
	
	@Transient
	private Collection<InteressadoSolicitacao> instituicoesInteressadas;
	
	/** Transient que representa o status da solicitação */
	@Transient
	private StatusSolicitacao status;
	
	/** Usuário que realizou a última alteração */
	@Transient
	private String usuarioUltimaAlteracao;
	
	/** Transient que representa a solicitação feita pelo um coordenador para o cadastro de veículo */
	@Transient
	private IdentificadorSolicitacaoCadastroVeiculo identificadorSolicitacaoCadastroVeiculo;
	
	@Transient
	private String parecerGestorDavHomologacao;
	
	/**
	 * Construtor
	 */
	public SolicitacaoCadastroVeiculo(){
		solicitacao = new SolicitacaoCoordenador();
		subtipoProducao = new SubtipoProducao();
		interessados = new ArrayList<InteressadoSolicitacao>();
		status = new StatusSolicitacao(0);
		identificadorSolicitacaoCadastroVeiculo = new IdentificadorSolicitacaoCadastroVeiculo();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public String getNmVeiculo() {
		return nmVeiculo;
	}

	public void setNmVeiculo(String nmVeiculo) {
		this.nmVeiculo = nmVeiculo;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public RelacionamentoPessoa getUsuarioSolicitacao() {
		return solicitacao.getRelacionamento();
	}

	public void setUsuarioSolicitacao(RelacionamentoPessoa relacionamento) {
		this.solicitacao.setRelacionamento(relacionamento);
	}
	
	public Programa getPrograma(){
		return solicitacao.getPrograma();
	}
	
	public InstituicaoEnsino getIes(){
		return solicitacao.getIes();
	}

	public Date getDataSolicitacao() {
		return solicitacao.getDataSolicitacao();
	}

	public void setDataSolicitacao(Date dataSolicitacao) {
		this.solicitacao.setDataSolicitacao(dataSolicitacao);
	}

	public String getDescricao() {
		return solicitacao.getDescricao();
	}

	public void setDescricao(String descricao) {
		this.solicitacao.setDescricao(descricao);
	}

	public Collection<HistoricoSolicitacao> getHistoricoSolicitacao() {
		return solicitacao.getHistoricoSolicitacao();
	}

	public void setHistoricoSolicitacao(Collection<HistoricoSolicitacao> historicoSolicitacao) {
		this.solicitacao.setHistoricoSolicitacao(historicoSolicitacao);
	}

	public Collection<InteressadoSolicitacao> getInteressados() {
		return interessados;
	}

	public void setInteressados(Collection<InteressadoSolicitacao> interessados) {
		this.interessados = interessados;
	}

	public StatusSolicitacao getStatus() {
		return status;
	}

	public void setStatus(StatusSolicitacao status) {
		this.status = status;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
		if(solicitacao != null)
			solicitacao.setUsuarioUltimaAlteracao(usuarioUltimaAlteracao);
	}
	
	public IdentificadorSolicitacaoCadastroVeiculo getIdentificadorSolicitacaoCadastroVeiculo() {
		return identificadorSolicitacaoCadastroVeiculo;
	}

	public void setIdentificadorSolicitacaoCadastroVeiculo(IdentificadorSolicitacaoCadastroVeiculo identificadorSolicitacaoCadastroVeiculo) {
		this.identificadorSolicitacaoCadastroVeiculo = identificadorSolicitacaoCadastroVeiculo;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public TipoProducaoQualis getTipoProducaoQualis() {
		return tipoProducaoQualis;
	}

	public void setTipoProducaoQualis(TipoProducaoQualis tipoProducaoQualis) {
		this.tipoProducaoQualis = tipoProducaoQualis;
	}

	public VeiculoPublicacaoAdapter getVeiculoPublicacao() {
		return veiculoPublicacao;
	}

	public void setVeiculoPublicacao(VeiculoPublicacaoAdapter veiculoPublicacao) {
		this.veiculoPublicacao = veiculoPublicacao;
	}
	
	
	public PropostaProgramaAdapter getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaProgramaAdapter propostaPrograma) {		
		this.propostaPrograma = propostaPrograma;
	}

	public String getStringTipoVeiculo() {
		
		String tipo =  "Não definido";
		if(subtipoProducao!= null && !subtipoProducao.getNome().isEmpty() && tipoProducaoQualis != null && !tipoProducaoQualis.getNmTipoProducao().isEmpty() ) {
			tipo = subtipoProducao.getNome() + " - " + tipoProducaoQualis.getNmTipoProducao();
		} else if(tipoProducaoQualis != null && !tipoProducaoQualis.getNmTipoProducao().isEmpty()) {
			tipo = tipoProducaoQualis.getNmTipoProducao();
		} else if (subtipoProducao!= null && !subtipoProducao.getNome().isEmpty()) {
			tipo = subtipoProducao.getNome();
		}
		
		return tipo;
	}

	public Collection<InteressadoSolicitacao> getProgramasInteressados() {
		return programasInteressados;
	}

	public void setProgramasInteressados(
			Collection<InteressadoSolicitacao> programasInteressados) {
		this.programasInteressados = programasInteressados;
	}

	public Collection<InteressadoSolicitacao> getInstituicoesInteressadas() {
		return instituicoesInteressadas;
	}

	public void setInstituicoesInteressadas(
			Collection<InteressadoSolicitacao> instituicoesInteressadas) {
		this.instituicoesInteressadas = instituicoesInteressadas;
	}

	public Long getIdPropostaPrograma() {
		return idPropostaPrograma;
	}

	public void setIdPropostaPrograma(Long idPropostaPrograma) {
		this.idPropostaPrograma = idPropostaPrograma;
	}

	public Long getIdVeiculoPublicacao() {
		return idVeiculoPublicacao;
	}

	public void setIdVeiculoPublicacao(Long idVeiculoPublicacao) {
		this.idVeiculoPublicacao = idVeiculoPublicacao;
	}

	public String getParecerGestorDavHomologacao() {
		return parecerGestorDavHomologacao;
	}

	public void setParecerGestorDavHomologacao(String parecerGestorDavHomologacao) {
		this.parecerGestorDavHomologacao = parecerGestorDavHomologacao;
	}
	
	
	

}
