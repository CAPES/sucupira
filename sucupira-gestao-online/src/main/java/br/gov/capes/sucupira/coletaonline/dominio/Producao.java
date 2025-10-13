package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Collection;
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
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade genérica que representa uma Produção Intelectual.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="producao",schema="ppg_online")
public class Producao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_producao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PRODUCAO_INTELECTUAL")
	private long id;
	
	/** Indica o tipo de produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao")
	private TipoProducao tipo;
	
	/** Representa o sub tipo de produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipo;
	
	/** Representa o programa de pós-graduação associado a produção intelectual */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa a Instituição de Ensino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Indica a área de concentração do programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_area_concentracao_programa")
	private AreaConcentracaoPrograma areaConcentracao;
	
	/** Representa a linha de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_linha_pesquisa")
	private LinhaPesquisa linhaPesquisa;
	
	/** Representa o projeto de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_projeto_pesquisa")
	private ProjetoPesquisa projeto;
	
	/** Representa a denominação da produção intelectual */
	@Column(name="nm_producao")
	private String nome;
	
	/** Representa a data de atual da produção */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_producao")
	private Date dataProducao;
	
	/** Representa a data de cadastro da produção */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Representa a data de remoção da produção */ 
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_exclusao")
	private Date dataExclusao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa uma coleção com o valor dos itens de Formulário de Produção */
	@OneToMany(mappedBy = "producao", fetch= FetchType.LAZY)
	//@OrderBy("item.numeroOrdem ASC")
	private Collection<ValorItemFormularioProducao> valores;
	
	/** Representa uma lista com os autores de produção */
	@OneToMany(mappedBy = "producao", fetch= FetchType.LAZY)
	@OrderBy("numeroOrdem ASC")
	private List<AutorProducao> autores;
	
	/** Indica colaboração no projeto */
	@Column(name="IN_GRANDE_COLABORACAO")
	private boolean grandeColaboracao;
	
	/** Indica vinculação do projeto em um trabalho */
	@Column(name="IN_TRAB_VINCULADO")
	private boolean trabalhoVinculado;
	
	/** Indica se o registro da produção está consistente */
	@Column(name="IN_CONSISTENCIA")
	private boolean consistente;
	
	/** Indica se a produção foi importada do Lattes*/
	@Column(name="IN_IMPORTADA_LATTES")
	private boolean importadaLattes;
	
	/** Transient que indica o identificador Lattes */
	@Transient
	private long idProducaoLattes;
	
	/** Transient que representa uma coleção de autores removidos da produção */
	@Transient
	private Collection<AutorProducao> autoresRemovidos;
	
	/** Transient que representa os autor principal responsável pela produção intelectual */
	@Transient
	private AutorProducao autorPrincipal;
	
	/** Transient que representa o formulário */
	@Transient
	private FormularioProducao formulario;
	
	/** Transient que representa um novo projeto de pesquisa */
	@Transient
	private ProjetoPesquisa novoProjetoPesquisa;
	
	/** Transient que representa uma nova loja de pesquisa */
	@Transient
	private LinhaPesquisa novaLinhaPesquisa;
	
	/** Representa a cor da linha */
	@Transient
	private String corLinha;
	
	/** Transient que representa uma lista de projetos de pesquisa */
	@Transient
	private List<ProjetoPesquisa> projetosPesquisaDaLinha;
	
	/** Transient que representa seleção */
	@Transient
	private boolean selecionada;
	
	/** Transient que indica a existência de duplicidade de produção */
	@Transient
	private boolean existeIgual;
	
	/** Transient que indica a importação de dados de produção */
	@Transient
	private boolean importada;
	
	/** Transient que indica a ordem de relevância de produção */
	@Transient
	private Integer ordemRelevancia;
	
	/** Indica o identificador referente a foto desta produção */
	@Transient
	private long idAddProducao;
	
	/** Indica o nome do periódico assiciado a produção */
	@Transient
	private String nomePeriodico;
	
	/** Indica se a foto da produção foi glosada */
	@Transient
	private boolean glosa;
	
	/** Indica se a produção possui pendências na importação do curriculo Lattes */
	@Transient
	private boolean pendenteImportacao;
	
	/** Indica se será criada uma nova produção ou se ela irá substituir uma existente, na mportação */
	@Transient
	private boolean importacaoSubstituir;
	
	/** Indica se a produção foi já foi migrada */
	@Transient
	private boolean migrado;
	
	/** Indica se o arquivo foi anexado à produção para a renderezição do ícone de clip */
	@Transient
	private boolean isArquivoAnexado;
	
	@Transient
	private List<TrabalhoConclusaoProducao> trabalhosAssociados;
	
	@Transient
	private List<TrabalhoConclusaoProducao> trabalhosRemovidos;
	
	@Transient
	private boolean cadastroTodosAutoresLattes;
	
	@Transient
	private boolean cadastroParcialAutoresLattes;
	
	@Transient
	private boolean grandeColaboracaoLattes;
	
	public Producao(long id){
		this.id = id;
	}
	
	/**
	 * Contrutor da entidade
	 */
	public Producao(){
		linhaPesquisa = new LinhaPesquisa();
		projeto = new ProjetoPesquisa();
		areaConcentracao = new AreaConcentracaoPrograma();
		tipo = new TipoProducao();
		subtipo = new SubtipoProducao();
		valores = new ArrayList<ValorItemFormularioProducao>();
		autores = new ArrayList<AutorProducao>();
		subtipo = new SubtipoProducao();
		
		novoProjetoPesquisa = new ProjetoPesquisa();
		novaLinhaPesquisa = new LinhaPesquisa();
		
		projetosPesquisaDaLinha = new ArrayList<ProjetoPesquisa>();
		
		corLinha = "";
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

	public LinhaPesquisa getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(LinhaPesquisa linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public ProjetoPesquisa getProjeto() {
		return projeto;
	}

	public void setProjeto(ProjetoPesquisa projeto) {
		this.projeto = projeto;
	}

	public AreaConcentracaoPrograma getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoPrograma areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public TipoProducao getTipo() {
		return tipo;
	}

	public void setTipo(TipoProducao tipo) {
		this.tipo = tipo;
	}

	public SubtipoProducao getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(SubtipoProducao subtipo) {
		this.subtipo = subtipo;
	}

	public Date getDataProducao() {
		return dataProducao;
	}

	public void setDataProducao(Date dataProducao) {
		this.dataProducao = dataProducao;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public Collection<ValorItemFormularioProducao> getValores() {
		return valores;
	}

	public void setValores(Collection<ValorItemFormularioProducao> valores) {
		this.valores = valores;
	}

	public List<AutorProducao> getAutores() {
		return autores;
	}

	public void setAutores(List<AutorProducao> autores) {
		this.autores = autores;
	}
	
	/**
	 * Recupera o autor responsável pela produção
	 * 
	 * @return
	 */
	public AutorProducao getPrimeiroAutor(){
		if(autores != null && !autores.isEmpty())
			return ((List<AutorProducao>)autores).get(0);
		else
			return new AutorProducao();
	}

	public Collection<AutorProducao> getAutoresRemovidos() {
		return autoresRemovidos;
	}

	public void setAutoresRemovidos(Collection<AutorProducao> autoresRemovidos) {
		this.autoresRemovidos = autoresRemovidos;
	}

	public AutorProducao getAutorPrincipal() {
		return autorPrincipal;
	}

	public void setAutorPrincipal(AutorProducao autorPrincipal) {
		this.autorPrincipal = autorPrincipal;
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

	public FormularioProducao getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioProducao formulario) {
		this.formulario = formulario;
	}

	public ProjetoPesquisa getNovoProjetoPesquisa() {
		return novoProjetoPesquisa;
	}

	public void setNovoProjetoPesquisa(ProjetoPesquisa novoProjetoPesquisa) {
		this.novoProjetoPesquisa = novoProjetoPesquisa;
	}
	
	public long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}
	
	/**
	 * Recupera o nome dos autores responsáveis pela produção
	 * 
	 * @return
	 */
	public String getNomeAutores(){
		String nomes = "";
		if(autores != null && !autores.isEmpty()){
			int cont = 0;
			for(AutorProducao a: autores){
				cont++;
				nomes += a.getNome();
				if(cont < autores.size())
					nomes +=" <br/> ";
			}
		}
		
		return nomes;
	}

	public LinhaPesquisa getNovaLinhaPesquisa() {
		return novaLinhaPesquisa;
	}

	public void setNovaLinhaPesquisa(LinhaPesquisa novaLinhaPesquisa) {
		this.novaLinhaPesquisa = novaLinhaPesquisa;
	}

	public String getCorLinha() {
		return corLinha;
	}

	public void setCorLinha(String corLinha) {
		this.corLinha = corLinha;
	}

	public List<ProjetoPesquisa> getProjetosPesquisaDaLinha() {
		return projetosPesquisaDaLinha;
	}

	public void setProjetosPesquisaDaLinha(
			List<ProjetoPesquisa> projetosPesquisaDaLinha) {
		this.projetosPesquisaDaLinha = projetosPesquisaDaLinha;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Producao){
			if(this.getId() != 0)
				return ((Producao)obj).getId() == this.getId();
		}
		return false;
	}

	public boolean isSelecionada() {
		return selecionada;
	}

	public void setSelecionada(boolean selecionada) {
		this.selecionada = selecionada;
	}

	public long getIdProducaoLattes() {
		return idProducaoLattes;
	}

	public void setIdProducaoLattes(long idProducaoLattes) {
		this.idProducaoLattes = idProducaoLattes;
	}

	public boolean isExisteIgual() {
		return existeIgual;
	}

	public void setExisteIgual(boolean existeIgual) {
		this.existeIgual = existeIgual;
	}

	public Integer getOrdemRelevancia() {
		return ordemRelevancia;
	}

	public void setOrdemRelevancia(Integer ordemRelevancia) {
		this.ordemRelevancia = ordemRelevancia;
	}

	public String getAnoProducao() {
		int ano = 0;
		if(dataProducao != null)
			ano = CalendarUtil.getAno(dataProducao);
		return ano+"";
	}
	
	public int getAno() {
		int ano = 0;
		if(dataProducao != null)
			ano = CalendarUtil.getAno(dataProducao);
		return ano;
	}
	
	public boolean isImportada() {
		return importada;
	}

	public void setImportada(boolean importada) {
		this.importada = importada;
	}

	public boolean isGrandeColaboracao() {
		return grandeColaboracao;
	}

	public void setGrandeColaboracao(boolean grandeColaboracao) {
		this.grandeColaboracao = grandeColaboracao;
	}

	public boolean isTrabalhoVinculado() {
		return trabalhoVinculado;
	}

	public void setTrabalhoVinculado(boolean trabalhoVinculado) {
		this.trabalhoVinculado = trabalhoVinculado;
	}

	public boolean isConsistente() {
		return consistente;
	}

	public void setConsistente(boolean consistente) {
		this.consistente = consistente;
	}

	public boolean isImportadaLattes() {
		return importadaLattes;
	}

	public void setImportadaLattes(boolean importadaLattes) {
		this.importadaLattes = importadaLattes;
	}

	public String getNomePeriodico() {
		return nomePeriodico;
	}

	public void setNomePeriodico(String nomePeriodico) {
		this.nomePeriodico = nomePeriodico;
	}

	public boolean isGlosa() {
		return glosa;
	}

	public void setGlosa(boolean glosa) {
		this.glosa = glosa;
	}

	public boolean isPendenteImportacao() {
		return pendenteImportacao;
	}

	public void setPendenteImportacao(boolean pendenteImportacao) {
		this.pendenteImportacao = pendenteImportacao;
	}

	public boolean isImportacaoSubstituir() {
		return importacaoSubstituir;
	}

	public void setImportacaoSubstituir(boolean importacaoSubstituir) {
		this.importacaoSubstituir = importacaoSubstituir;
	}

	public boolean isMigrado() {
		return migrado;
	}

	public void setMigrado(boolean migrado) {
		this.migrado = migrado;
	}

	public boolean isArquivoAnexado() {
		return isArquivoAnexado;
	}

	public void setArquivoAnexado(boolean isArquivoAnexado) {
		this.isArquivoAnexado = isArquivoAnexado;
	}

	public List<TrabalhoConclusaoProducao> getTrabalhosAssociados() {
		return trabalhosAssociados;
	}

	public void setTrabalhosAssociados(List<TrabalhoConclusaoProducao> trabalhosAssociados) {
		this.trabalhosAssociados = trabalhosAssociados;
	}

	public List<TrabalhoConclusaoProducao> getTrabalhosRemovidos() {
		return trabalhosRemovidos;
	}

	public void setTrabalhosRemovidos(List<TrabalhoConclusaoProducao> trabalhosRemovidos) {
		this.trabalhosRemovidos = trabalhosRemovidos;
	}

	public boolean isCadastroTodosAutoresLattes() {
		return cadastroTodosAutoresLattes;
	}

	public void setCadastroTodosAutoresLattes(boolean cadastroTodosAutoresLattes) {
		this.cadastroTodosAutoresLattes = cadastroTodosAutoresLattes;
	}

	public boolean isGrandeColaboracaoLattes() {
		return grandeColaboracaoLattes;
	}

	public void setGrandeColaboracaoLattes(boolean grandeColaboracaoLattes) {
		this.grandeColaboracaoLattes = grandeColaboracaoLattes;
	}

	public boolean isCadastroParcialAutoresLattes() {
		return cadastroParcialAutoresLattes;
	}

	public void setCadastroParcialAutoresLattes(boolean cadastroParcialAutoresLattes) {
		this.cadastroParcialAutoresLattes = cadastroParcialAutoresLattes;
	}
	
	
	
}
