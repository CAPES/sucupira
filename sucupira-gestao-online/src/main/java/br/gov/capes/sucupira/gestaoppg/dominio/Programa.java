package br.gov.capes.sucupira.gestaoppg.dominio;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SituacaoProgramaAdapter;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RelatorioQuantitativoDiscente;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * 
 * Esta entidade é responsável por armazenar os dados principais dos programas de pós-graduação
 * 
 * @author Igor Linnik
 * @author Mário Melo
 *
 */
@Entity
@Table(name="PROGRAMA_PPG",schema="ppg_gestao")
public class Programa implements ProgramaAdapter, Comparable<Programa> {

	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_PPG", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA")
	private long id;

	/** Nome do programa */	
	@Column(name="NM_PROGRAMA")	
	private String nome;
	
	/** Código do programa */
	@Column(name="CD_PROGRAMA_SNPG",columnDefinition="char")
	private String codigoSNPG;

	/** Código do programa */
	@Column(name="CD_PROGRAMA_PPG",columnDefinition="char")
	private String codigo;

	/** Observações relacionadas ao programa */
	@Lob
	@Column(name="DS_OBSERVACAO", columnDefinition="CLOB NOT NULL")
	private String observacoes;

	/** Data de Cadastro do programa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_CADASTRO")
	private Date dataCadastro;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Indica a modalidade do programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_programa_modalidade")
	private ProgramaModalidade modalidade;
	
	/** Indica uma área de conhecimento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_AREA_CONHECIMENTO_ATUAL")
	private AreaConhecimento areaConhecimento;
	
	/** Situação Atual do Programa */	
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA_SITUACAO_ATUAL")
	private SituacaoPrograma situacaoPrograma;	

	/** Associação do programa junto a instituições de ensino. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programa")
	private List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino;

	/** Cursos do programa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programa")
	@OrderBy(value="codigo")
	private List<Curso> cursos;
	
	/**Áreas de Concentração do Programa*/
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programa")
	private List<AreaConcentracaoPrograma> areasConcentracaoPrograma;
	
	/** Histórico de regimes letivos do programa */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programa")
	private Collection<ProgramaTipoRegimeLetivo> historicoTipoRegimeLetivo;
	
	/** Indica as situações de um programa de pós-graduação */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="programa")
	@OrderBy(value="dataCadastro")  
	private List<SituacaoPrograma> situacoesPrograma;
	
	/** Indica se o programa em questão é de formação para professores (PROFS) **/
	@Column(name="IN_PROGRAMA_FORMACAO")
	private boolean programaFormacao;
	
	/** Indica qual a modalidade de ensino do programa**/
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_modalidade_ensino")
	private ModalidadeEnsino modalidadeEnsino;
	
	/** Observações relacionadas ao programa */
	@Lob
	@Column(name="TX_JUSTIFICATIVA_PERDA_EFICACIA", columnDefinition="CLOB NOT NULL")
	private String justificativaPerdaEficacia;
	
	/** Data de Cadastro da homologação/prorrogação do programa com perda de eficácia*/
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_OPERACAO")
	private Date dataOperacao;

	/** Data de Cadastro da homologação/prorrogação do programa com perda de eficácia*/
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_PRORROGACAO_PERDA_EFICACIA")
	private Date dataProrrogacaoPerdaEficacia;

	@Column(name="in_multicamp")
	private boolean multicamp;

	@Transient
	private boolean rede;
	
	@Transient
	private String correioEletronico;
	
	@Transient
	private ProgramaTipoRegimeLetivo programaTipoRegimeLetivo;
	
	/** Transient que representa as coordenações de programa de pós-graduação */
	@Transient
	private List<CoordenadorPrograma> coordenacoes;	
	
	/** Nome do programa em inglês */
	@Transient
	private String nomeIngles;
	
	/** Transient que representa a Instituição de Ensino principal */
	@Transient
	private InstituicaoEnsino iesPrincipal;
	
	/** Indica um novo nome */
	@Transient
	private String novoNome;
	
	/** Transiente que representa uma justificativa */
	@Transient
	private String justificativa;
	
	/** Transient que representa uma data de recomendação */
	@Transient
	private Date dataRecomendacao;
	
	/** Transient que representa a data de início de funcionamento de um curso */
	@Transient
	private Date dataInicioFuncionamento;
	
	/** Transient que representa a data de desativacao do programa */
	@Transient
	private Date dataDesativacao;

	/** Transient que representa a data de homologação da desativacao do programa pelo gestor CAPES*/
	@Transient
	private Date dataHomologaDesativacaoCapes;
	
	/** Transient que representa os financiadores de programa de pós-graduação */
	@Transient
	private List<ProgramaFinanciador> financiadoresPrograma;
	
	/** Transient que representa um coordenado de programa */
	@Transient
	private CoordenadorPrograma coordenadorPrograma;
	
	/** Transient que lista as áreas de concentração removidas */
	@Transient
	private List<AreaConcentracaoPrograma> areasConcentracaoRemovidas;
	
	/** Transient que representa os cursos removidos */
	@Transient
	private List<Curso> cursosRemovidos;
	
	/** Transient lista os programas de pós-graduação removidos */
	@Transient
	private List<ProgramaInstituicaoEnsino> programasIesRemovidos;
	
	/** Indica se está selecionado */
	@Transient
	private boolean selecionado;
	
	/** Verifica se o envio para o portal Coleta */
	@Transient
	private Boolean nuncaEnviouColeta;
	
	/** Transient que representa os dados do relatório de Discente */
	@Transient
	private  Collection<RelatorioQuantitativoDiscente> dados;
	
	@Transient
	private String nomeIes;
	
	@Transient
	private String notaPrograma;
	
	@Transient
	private Date dataPublicacaoPortariaReconhecimento;
	
	@Transient
	private String nmAreaAvaliacao;
	
	@Transient
	private String nmGrandeArea;
	
	@Transient
	private String nmProgramaModalidade;
	
	@Transient
	private String nmModalidadeEnsino;
	
	@Transient
	private String parecerDaArea;
	
	@Transient
	private String nivelPrograma;
	
	
	@Transient
	private String parecerDaCapes;
	
	@Transient
	private String situacaoPPG;
	
	public Programa(){
		
	}
	
	public Programa(long id){
		this.id = id;
	}
	
	/** 
	 * Inicializador de objetos
	 */
	public void inicializarVariaveis() {
		coordenacoes = new ArrayList<CoordenadorPrograma>();
		novoNome = "";
		justificativa = ""; 
		financiadoresPrograma = new ArrayList<ProgramaFinanciador>();
		coordenadorPrograma = new CoordenadorPrograma();
		areasConcentracaoRemovidas = new ArrayList<AreaConcentracaoPrograma>();
		cursosRemovidos = new ArrayList<Curso>();
		programasIesRemovidos = new ArrayList<ProgramaInstituicaoEnsino>();
		iesPrincipal = new InstituicaoEnsino();
	}
	
	

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	
	public String getCorreioEletronico() {
		return correioEletronico;
	}

	public void setCorreioEletronico(String email) {
		this.correioEletronico = email;
	}
	
	
	
	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasInstituicaoEnsino() {
		return programasInstituicaoEnsino;
	}

	public void setProgramasInstituicaoEnsino(
			List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino) {
		this.programasInstituicaoEnsino = programasInstituicaoEnsino;
	}

	public List<Curso> getCursos() {
		return cursos;
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}
	
	public Map<Long, Long> mapCursosNivelId(){
		Map<Long, Long> mapa = new HashMap<Long, Long>();
		
		if(ValidatorUtil.isNotEmpty(cursos)){
			for(Curso c : cursos){
				mapa.put(c.getGrauAcademico().getId(), c.getId());
			}
		}
		
		return mapa;
	}
	
	public Map<Long, Long> mapCursosGrauId(){
		Map<Long, Long> mapa = new HashMap<Long, Long>();
		
		if(ValidatorUtil.isNotEmpty(cursos)){
			for(Curso c : cursos){
				mapa.put(c.getGrauAcademico().getId(), c.getId());
			}
		}
		
		return mapa;
	}
	
	public List<AreaConcentracaoPrograma> getAreasConcentracaoPrograma() {
		return areasConcentracaoPrograma;
	}

	public void setAreasConcentracaoPrograma(
			List<AreaConcentracaoPrograma> areasConcentracaoPrograma) {
		this.areasConcentracaoPrograma = areasConcentracaoPrograma;
	}

	/** 
	 * Retorna a Descrição do programa de pós-graduação
	 * 
	 * @return
	 */
	public String getDescricao() {
		
		if(  ValidatorUtil.isEmpty(getNome()) && ValidatorUtil.isEmpty(getCodigo()) ) {
			return "";
		}
		if( ! ValidatorUtil.isEmpty(getNome()) && ! ValidatorUtil.isEmpty(getCodigo()) ) {
			return getNome() + " (" + getCodigo() + ")";
		}
		
		if( ! ValidatorUtil.isEmpty(getNome())  ) {
			return getNome();
		}
		
		if( ! ValidatorUtil.isEmpty(getCodigo())  ) {
			return getCodigo();
		}
		
		return "";
		
	}
	
	/** 
	 * Retorna a Descrição em inglês do programa de pós-graduação
	 * 
	 * @return
	 */
	public String getDescricaoIngles() {
		
		if(  ValidatorUtil.isEmpty(getNome()) && ValidatorUtil.isEmpty(getCodigo()) ) {
			return "";
		}
		if( ! ValidatorUtil.isEmpty(getNome()) && ! ValidatorUtil.isEmpty(getCodigo()) ) {
			return getNomeIngles() + " (" + getCodigo() + ")";
		}
		
		if( ! ValidatorUtil.isEmpty(getNome())  ) {
			return getNomeIngles();
		}
		
		if( ! ValidatorUtil.isEmpty(getCodigo())  ) {
			return getCodigo();
		}
		
		return "";
		
	}
	
	/**
	 * Retorna o conceito de um mestrado acadêmico
	 * 
	 * @return
	 */
	public String getCsConceitoMestradoAcademico(){
		return getCsConceito(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
	}
	
	/**
	 * Retorna o conceito de um mestrado profissional
	 * 
	 * @return
	 */
	public String getCsConceitoMestradoProfissional(){
		return getCsConceito(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
	}
	
	/**
	 * Retorna o conceito de um Doutorado
	 * 
	 * @return
	 */
	public String getCsConceitoDoutorado(){
		return getCsConceito(new GrauAcademico(GrauAcademico.DOUTORADO));
	}

	/**
	 * Retorna o conceito de um Doutorado
	 * 
	 * @return
	 */
	public String getCsConceitoDoutoradoProfissional(){
		return getCsConceito(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
	}
	
	/**
	 * Retorna o conceito do curso levando em consideração o grau acadêmico
	 * @param grau
	 * @return
	 */
	public String getCsConceito(GrauAcademico grau){
		String retorno = null;

		if(!ValidatorUtil.isEmpty(cursos)){
			for(Curso c : cursos){
				if(ValidatorUtil.isNotEmpty(c.getGrauAcademico()) && c.getGrauAcademico().equals(grau)){
					retorno = c.getCsConceito();
					break;
				}
			}
		}
		
		return ValidatorUtil.isEmpty(retorno) ? "-" : retorno;
	}
	
	public List<CoordenadorPrograma> getCoordenacoes() {
		return coordenacoes;
	}

	public void setCoordenacoes(List<CoordenadorPrograma> coordenacoes) {
		this.coordenacoes = coordenacoes;
	}

	public String getCodigoSNPG() {
		return codigoSNPG;
	}

	public void setCodigoSNPG(String codigoSNPG) {
		this.codigoSNPG = codigoSNPG;
	}

	public SituacaoPrograma getSituacaoPrograma() {
		return situacaoPrograma;
	}

	public void setSituacaoPrograma(SituacaoProgramaAdapter situacaoPrograma) {
		this.situacaoPrograma = (SituacaoPrograma) situacaoPrograma;
	}
	
	public void setSituacaoPrograma(SituacaoPrograma situacaoPrograma) {
		this.situacaoPrograma = situacaoPrograma;
	}

	public List<SituacaoPrograma> getSituacoesPrograma() {
		return situacoesPrograma;
	}

	public void setSituacoesPrograma(List<SituacaoPrograma> situacoesPrograma) {
		this.situacoesPrograma = situacoesPrograma;
	}

	public String getNovoNome() {
		return novoNome;
	}

	public void setNovoNome(String novoNome) {
		this.novoNome = novoNome;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public CoordenadorPrograma getCoordenadorPrograma() {
		return coordenadorPrograma;
	}

	public void setCoordenadorPrograma(CoordenadorProgramaAdapter coordenadorPrograma) {
		this.coordenadorPrograma = (CoordenadorPrograma) coordenadorPrograma;
	}
	
	public List<AreaConcentracaoPrograma> getAreasConcentracaoRemovidas() {
		return areasConcentracaoRemovidas;
	}

	public void setAreasConcentracaoRemovidas(
			List<AreaConcentracaoPrograma> areasConcentracaoRemovidas) {
		this.areasConcentracaoRemovidas = areasConcentracaoRemovidas;
	}
	public List<Curso> getCursosRemovidos() {
		return cursosRemovidos;
	}

	public void setCursosRemovidos(List<Curso> cursosRemovidos) {
		this.cursosRemovidos = cursosRemovidos;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasIesRemovidos() {
		return programasIesRemovidos;
	}

	public void setProgramasIesRemovidos(
			List<ProgramaInstituicaoEnsino> programasIesRemovidos) {
		this.programasIesRemovidos = programasIesRemovidos;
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

	public List<ProgramaFinanciador> getFinanciadoresPrograma() {
		return financiadoresPrograma;
	}

	public void setFinanciadoresPrograma(List<ProgramaFinanciador> financiadoresPrograma) {
		this.financiadoresPrograma = financiadoresPrograma;
	}
	
	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public Boolean getNuncaEnviouColeta() {
		return nuncaEnviouColeta;
	}

	public void setNuncaEnviouColeta(Boolean nuncaEnviouColeta) {
		this.nuncaEnviouColeta = nuncaEnviouColeta;
	}

	public String getNomeIngles() {
		return nomeIngles;
	}

	public void setNomeIngles(String nomeIngles) {
		this.nomeIngles = nomeIngles;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Programa){
			return ((Programa)obj).getId() == this.getId();
		}
		return false;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public Date getDataRecomendacao() {
		return dataRecomendacao;
	}

	public void setDataRecomendacao(Date dataRecomendacao) {
		this.dataRecomendacao = dataRecomendacao;
	}

	public Collection<RelatorioQuantitativoDiscente> getDados() {
		return dados;
	}

	public void setDados( Collection<RelatorioQuantitativoDiscente> dados) {
		this.dados = dados;
	}

	public InstituicaoEnsino getIesPrincipal() {
		return iesPrincipal;
	}

	public void setIesPrincipal(InstituicaoEnsino iesPrincipal) {
		this.iesPrincipal = iesPrincipal;
	}

	public Date getDataInicioFuncionamento() {
		return dataInicioFuncionamento;
	}

	public void setDataInicioFuncionamento(Date dataInicioFuncionamento) {
		this.dataInicioFuncionamento = dataInicioFuncionamento;
	}

	@Override
	public int compareTo(Programa o) {
		Collator cot = Collator.getInstance(new Locale("pt", "BR"));
	    if (o != null) {
	         return cot.compare(this.getDescricao().toUpperCase(), o.getDescricao().toUpperCase());
	    } else {
	         return 0;
	    }
	}
	
	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public Collection<ProgramaTipoRegimeLetivo> getHistoricoTipoRegimeLetivo() {
		return historicoTipoRegimeLetivo;
	}

	public void setHistoricoTipoRegimeLetivo(Collection<ProgramaTipoRegimeLetivo> historicoTipoRegimeLetivo) {
		this.historicoTipoRegimeLetivo = historicoTipoRegimeLetivo;
	}

	public ProgramaTipoRegimeLetivo getProgramaTipoRegimeLetivo() {
		return programaTipoRegimeLetivo;
	}

	public void setProgramaTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo) {
		this.programaTipoRegimeLetivo = programaTipoRegimeLetivo;
	}

	public String getNotaPrograma() {
		return notaPrograma;
	}

	public void setNotaPrograma(String notaPrograma) {
		this.notaPrograma = notaPrograma;
	}

	public boolean isProgramaFormacao() {
		return programaFormacao;
	}

	public void setProgramaFormacao(boolean programaEmRede) {
		this.programaFormacao = programaEmRede;
	}

	public boolean isRede() {
		return rede;
	}

	public void setRede(boolean rede) {
		this.rede = rede;
	}

	public ModalidadeEnsino getModalidadeEnsino() {
		return modalidadeEnsino;
	}

	public void setModalidadeEnsino(ModalidadeEnsino modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}

	public Date getDataDesativacao() {
		return dataDesativacao;
	}

	public void setDataDesativacao(Date dataDesativacao) {
		this.dataDesativacao = dataDesativacao;
	}

	public Date getDataHomologaDesativacaoCapes() {
		return dataHomologaDesativacaoCapes;
	}

	public void setDataHomologaDesativacaoCapes(Date dataHomologaDesativacaoCapes) {
		this.dataHomologaDesativacaoCapes = dataHomologaDesativacaoCapes;
	}

	public String getJustificativaPerdaEficacia() {
		return justificativaPerdaEficacia;
	}

	public void setJustificativaPerdaEficacia(String justificativaPerdaEficacia) {
		this.justificativaPerdaEficacia = justificativaPerdaEficacia;
	}

	public Date getDataOperacao() {
		return dataOperacao;
	}

	public void setDataOperacao(Date dataOperacao) {
		this.dataOperacao = dataOperacao;
	}

	public Date getDataPublicacaoPortariaReconhecimento() {
		return dataPublicacaoPortariaReconhecimento;
	}

	public void setDataPublicacaoPortariaReconhecimento(Date dataPublicacaoPortariaReconhecimento) {
		this.dataPublicacaoPortariaReconhecimento = dataPublicacaoPortariaReconhecimento;
	}
	public String getNmAreaAvaliacao() {
		return nmAreaAvaliacao;
	}

	public void setNmAreaAvaliacao(String nmAreaAvaliacao) {
		this.nmAreaAvaliacao = nmAreaAvaliacao;
	}

	public String getNmGrandeArea() {
		return nmGrandeArea;
	}

	public void setNmGrandeArea(String nmGrandeArea) {
		this.nmGrandeArea = nmGrandeArea;
	}

	public String getNmProgramaModalidade() {
		return nmProgramaModalidade;
	}

	public void setNmProgramaModalidade(String nmProgramaModalidade) {
		this.nmProgramaModalidade = nmProgramaModalidade;
	}

	public String getNmModalidadeEnsino() {
		return nmModalidadeEnsino;
	}

	public void setNmModalidadeEnsino(String nmModalidadeEnsino) {
		this.nmModalidadeEnsino = nmModalidadeEnsino;
	}
	
	public Date getDataProrrogacaoPerdaEficacia() {
		return dataProrrogacaoPerdaEficacia;
	}

	public void setDataProrrogacaoPerdaEficacia(Date dataProrrogacaoPerdaEficacia) {
		this.dataProrrogacaoPerdaEficacia = dataProrrogacaoPerdaEficacia;
	}

	public String getParecerDaArea() {
		return parecerDaArea;
	}

	public void setParecerDaArea(String parecerDaArea) {
		this.parecerDaArea = parecerDaArea;
	}

	public String getParecerDaCapes() {
		return parecerDaCapes;
	}

	public void setParecerDaCapes(String parecerDaCapes) {
		this.parecerDaCapes = parecerDaCapes;
	}
	
	public String getNivelPrograma() {
		return nivelPrograma;
	}

	public void setNivelPrograma(String nivelPrograma) {
		this.nivelPrograma = nivelPrograma;
	}
	
	public boolean isMulticamp() {
		return multicamp;
	}

	public void setMulticamp(boolean isMulticamp) {
		this.multicamp = isMulticamp;
	}

	public String getSituacaoPPG() {
		return situacaoPPG;
	}

	public void setSituacaoPPG(String situacaoPPG) {
		this.situacaoPPG = situacaoPPG;
	}

}