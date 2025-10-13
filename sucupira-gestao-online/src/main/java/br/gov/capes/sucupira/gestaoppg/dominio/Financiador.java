package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;

/**
 * Esta entidade armazena os dados de Financiador
 * 
 * @author Igor Linnik
 * @author Mário Melo
 *
 */
@Entity
@Table(name="agencia_fomento",schema="ppg_gestao")
public class Financiador implements PersistDBLog {
	
	/** Informações sobre os tipos de busca */
	public static final long BUSCA_AMBOS = 0;
	public static final long BUSCA_FISICA = 1;
	public static final long BUSCA_JURIDICA = 2;

	/** Chave Primária */
	@Id
	@Column(name="id_agencia_fomento")
	private long id;
	
	/** Representa a solicitação de cadastro do financiador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_solicitacao_agencia_fomento")
	private SolicitacaoFinanciador solicitacao;
	
	/** Indica o tipo de agência de fomento responsável pelo financiador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_tipo_agencia_fomento")
	private TipoAgenciaFomento tipoAgenciaFomento;

	/** Indica o papel pessoa associado ao financiador */
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="id_agencia_fomento",updatable=false,insertable=false)
	private PapelPessoa papelPessoa;

	/** Data de início */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dhInicio;
	
	/** Data de fim */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que representa pessoa jurídica associada ao financiador */
	@Transient
	private PessoaJuridica pessoaJuridica;
	
	/** Transient que representa pessoa física associada ao financiador */
	@Transient
	private PessoaFisica pessoaFisica;
	
	/** Transient que representa seleção de pessoa física */
	@Transient 
	private boolean pessoaFisicaSelecionada;
	
	/** Transient que representa um programa de pós-graduação */ 
	@Transient
	private Programa programa;
	
	/** Transient que representa uma lista de programa financiador */
	@Transient
	private List<ProgramaFinanciador> programasFinanciador;
	
	/**
	 * Construtor padrão
	 */
	public Financiador(){
		papelPessoa = new PapelPessoa();
		papelPessoa.setPessoa(new PessoaJuridica());
	}
	
	/**
	 * Método que indica se o financiador está ligado a CAPES
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isFinanciadorCapes() throws DAOException{
		if(!ValidatorUtil.isEmpty(getPapelPessoa())){
			return this.getPapelPessoa().getPessoa().getId() == ParametroHelper.getInstance().getParametroLong(ParametrosGerais.ID_PESSOA_CAPES);
		}
		return false;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PapelPessoa getPapelPessoa() {
		return papelPessoa;
	}

	public void setPapelPessoa(PapelPessoa papelPessoa) {
		this.papelPessoa = papelPessoa;
	}
	
	public Pessoa getPessoa(){
		return papelPessoa.getPessoa();
	}
	
	public void setPessoa(Pessoa pessoa){
		papelPessoa.setPessoa(pessoa);
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
	}

	public SolicitacaoFinanciador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoFinanciador solicitacao) {
		this.solicitacao = solicitacao;
	}
	
	public TipoAgenciaFomento getTipoAgenciaFomento() {
		return tipoAgenciaFomento;
	}

	public void setTipoAgenciaFomento(TipoAgenciaFomento tipoAgenciaFomento) {
		this.tipoAgenciaFomento = tipoAgenciaFomento;
	}

	public PessoaJuridica getPessoaJuridica() {
		return pessoaJuridica;
	}

	public void setPessoaJuridica(PessoaJuridica pessoaJuridica) {
		this.pessoaJuridica = pessoaJuridica;
	}
	
	/**
	 * Retora a situação do financiador
	 * 
	 * @return
	 */
	public String getDescricaoSituacao(){
		if(ValidatorUtil.isEmpty(dhFim))
			return "Ativo";
		else
			return "Inativo";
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
	
	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public boolean isPessoaFisicaSelecionada() {
		return pessoaFisicaSelecionada;
	}

	public void setPessoaFisicaSelecionada(boolean pessoaFisicaSelecionada) {
		this.pessoaFisicaSelecionada = pessoaFisicaSelecionada;
	}
	
	/**
	 * Método que recupera a descrição do documento
	 * 
	 * @return
	 */
	public String getDescricaoNomeDocumento(){
		return getPessoa().getNmPessoa() + 
				" (" + getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado() + 
				") ";
	}
	
	public String getNome(){
		if(pessoaJuridica != null)
			return pessoaJuridica.getNmPessoa();
		
		if(pessoaFisica != null)
			return pessoaFisica.getNmPessoa();
		
		return "";
	}
	
	public void setNmFantasiaPessoaJuridica (String NmFantasiaPessoauridica){
		pessoaJuridica.setNmFantasiaPessoaJuridica(NmFantasiaPessoauridica);
	}
	
	public String getNmFantasiaPessoaJuridica (){
		return pessoaJuridica.getNmFantasiaPessoaJuridica();
	}

	public List<ProgramaFinanciador> getProgramasFinanciador() {
		return programasFinanciador;
	}

	public void setProgramasFinanciador(
			List<ProgramaFinanciador> programasFinanciador) {
		this.programasFinanciador = programasFinanciador;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
	/**
	 * Retorna se o financiador é do tipo pessoa jurídica
	 * 
	 * @return
	 */
	public boolean isFinanciadorPessoaJuridica(){
		if(papelPessoa == null || papelPessoa.getPessoa() == null)
			return false;
		
		return getPessoa() instanceof PessoaJuridica;
	}

	/**
	 * Retorna se o financiador é do tipo pessoa física
	 * 
	 * @return
	 */
	public boolean isFinanciadorPessoaFisica(){
		if(papelPessoa == null || papelPessoa.getPessoa() == null)
			return false;
		
		return getPessoa() instanceof PessoaFisica;
	}
}
