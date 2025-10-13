package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Collection;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.PapelPessoaPre;

/**
 * Representa uma solicitação de cadastro de financiador
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="solicitacao_agencia_fomento", schema="ppg_gestao")
@Inheritance(strategy=InheritanceType.JOINED)
public class SolicitacaoFinanciador implements PersistDBLog{
	
	/** Constante que representa se o financiador é Pessoa Física */
	public static final String TIPO_FISICA = "F";
	
	/** Constante que representa se o financiador é Pessoa Jurídica */
	public static final String TIPO_JURIDICA = "J";
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_solicitacao_agencia_fomento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_solicitacao_agencia_fomento")
	private long id;
	
	/** Representa uma solicitação feita pelo coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Representa o papel pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_papel_pessoa")
	private PapelPessoaPre papelPessoa;
	
	/** Representa o tipo de agência de fomento ligada ao financiador */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tipo_agencia_fomento")
	private TipoAgenciaFomento tipoAgenciaFomento;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private SolAgenciaFomentoPF dadosPessoaFisica;
	
	@Transient
	private SolAgenciaFomentoPJ dadosPessoaJuridica;
	
	/** Transient que representa os usuários interessados na solicitação */
	@Transient
	private Collection<InteressadoSolicitacao> interessados;
	
	/** Transient que representa os usuários interessados na solicitação */
	@Transient
	private Collection<InteressadoSolicitacao> programasInteressados;
	
	@Transient
	private Collection<InteressadoSolicitacao> instituicoesInteressadas;
	
	
	/** Transient que representao email */
	@Transient
	private CorreioEletronicoPre correioEletronico;
	
	/** Transient que representa um financiador estrangeiro */
	@Transient
	private boolean financiadorEstrangeiro;
	
	/** Transient que indica o tipo pessoa jurídica */
	@Transient
	private boolean tipoPessoaJuridica;
	
	/** Transient que representa o status de uma solicitação */
	@Transient
	private StatusSolicitacao status;
	
	/** Transient que indica o usuário que realizou a última alteração */
	@Transient
	private String usuarioUltimaAlteracao;
	
	/** Transient que representa uma observação */
	@Transient
	private String observacao;

	/**
	 * Inicia os atributos para financiador do tipo Pessoa Juridica
	 */
	public void iniciarPessoaJuridica(){
		solicitacao = new SolicitacaoCoordenador();
		tipoPessoaJuridica = true;
		tipoAgenciaFomento = new TipoAgenciaFomento();
		dadosPessoaJuridica = new SolAgenciaFomentoPJ();
	}
	
	/**
	 * Inicia os atributos para financiador do tipo Pessoa Fisica
	 */	
	public void iniciarPessoaFisica(){
		solicitacao = new SolicitacaoCoordenador();
		tipoPessoaJuridica = false;
		tipoAgenciaFomento = new TipoAgenciaFomento();
		correioEletronico = new CorreioEletronicoPre();		
		dadosPessoaFisica = new SolAgenciaFomentoPF();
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
	
	public PapelPessoaPre getPapelPessoa() {
		return papelPessoa;
	}

	public void setPapelPessoa(PapelPessoaPre papelPessoa) {
		this.papelPessoa = papelPessoa;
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

	public void setHistoricoSolicitacao(
			Collection<HistoricoSolicitacao> historicoSolicitacao) {
		this.solicitacao.setHistoricoSolicitacao(historicoSolicitacao);
	}

	public Collection<InteressadoSolicitacao> getInteressados() {
		return interessados;
	}

	public void setInteressados(Collection<InteressadoSolicitacao> interessados) {
		this.interessados = interessados;
	}

	public boolean isFinanciadorEstrangeiro() {
		return financiadorEstrangeiro;
	}

	public void setFinanciadorEstrangeiro(boolean financiadorEstrangeiro) {
		this.financiadorEstrangeiro = financiadorEstrangeiro;
	}
	
	public String getDescricaoFinanciadorEstrangeiro(){
		if(financiadorEstrangeiro)
			return "SIM";
		else
			return "NÃO";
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

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public TipoAgenciaFomento getTipoAgenciaFomento() {
		return tipoAgenciaFomento;
	}

	public void setTipoAgenciaFomento(TipoAgenciaFomento tipoAgenciaFomento) {
		this.tipoAgenciaFomento = tipoAgenciaFomento;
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

	public boolean isTipoPessoaJuridica(){
		return tipoPessoaJuridica;
	}
	
	public void setTipoPessoaJuridica(boolean tipoPessoaJuridica) {
		this.tipoPessoaJuridica = tipoPessoaJuridica;
	}

	public CorreioEletronicoPre getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(CorreioEletronicoPre correioEletronico) {
		this.correioEletronico = correioEletronico;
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

	public SolAgenciaFomentoPF getDadosPessoaFisica() {
		return dadosPessoaFisica;
	}

	public void setDadosPessoaFisica(SolAgenciaFomentoPF dadosPessoaFisica) {
		this.dadosPessoaFisica = dadosPessoaFisica;
	}

	public SolAgenciaFomentoPJ getDadosPessoaJuridica() {
		return dadosPessoaJuridica;
	}

	public void setDadosPessoaJuridica(SolAgenciaFomentoPJ dadosPessoaJuridica) {
		this.dadosPessoaJuridica = dadosPessoaJuridica;
	}
	
	
	
}
