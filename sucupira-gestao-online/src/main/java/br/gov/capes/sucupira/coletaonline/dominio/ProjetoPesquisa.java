package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.Calendar;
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
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Entidade que representa um Projeto de Pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="projeto_pesquisa", schema="ppg_online")
public class ProjetoPesquisa implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_projeto_pesquisa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_projeto_pesquisa")
	private long id;
	
	/** Representa o programa de pós-graduação assoiada ao projeto de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa a denominação do projeto de pesquisa */
	@Column(name="nm_projeto")
	private String nome;
	
	/** Indica a descrição do projeto de pesquisa */
	@Lob
	@Column(name="ds_projeto",columnDefinition="clob")
	private String descricao;
	
	/** Indica a data em que o projeto foi iniciado. */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio")
	private Date dataInicio;
	
	/** Indica a data em que o projeto foi removido. */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim")
	private Date dataFim;
	
	/** Indica a quantidade de alunos da especialização envolvidos com o projeto */
	@Column(name="QT_ALUNO_ESPECIALIZACAO")
	private long qtdAlunosEspecializacao;
	
	/** Representa a natureza do prejoto */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_natureza_projeto")
	private NaturezaProjeto natureza;
	
	/** Representa o histórico do projeto de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_projeto_pesquisa_situacao")
	private HistoricoProjetoPesquisa situacaoAtual;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa uma lista com os membros do prejeto de pesquisa */
	@OneToMany(mappedBy = "projeto", fetch= FetchType.LAZY)
	private List<MembroProjeto> membros;
	
	/** Transient que representa uma coleção com os membros removidos do 
	 * projeto de pesquisa */
	@Transient
	private Collection<MembroProjeto> membrosRemovidos;
	
	/** Representa uma lista com os financiadores do projeto de pesquisa */
	@OneToMany(mappedBy = "projeto", fetch= FetchType.LAZY)
	private List<FinanciadorProjeto> financiadores;
	
	/** Transient que representa uma coleção com os financiadores removidos do projeto
	 * de pesquisa */
	@Transient
	private Collection<FinanciadorProjeto> financiadoresRemovidos;
	
	/** Representa uma coleção com o histórico do projeto de pesquisa*/
	@OneToMany(mappedBy = "projeto", fetch= FetchType.LAZY)
	private List<HistoricoProjetoPesquisa> historico;
	
	/** Representa uma coleção com de linhas de pesquisa no projeto de pesquisa*/
	@OneToMany(mappedBy = "projetoPesquisa", fetch= FetchType.LAZY)
	private Collection<ProjetoLinhaPesquisa> historicoLinha;
	
	/** Transient que representa uma Instituição de Ensino */
	@Transient
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Transient que representa o programa de pós-graduação de uma Instituição de Ensino */
	@Transient
	private ProgramaInstituicaoEnsino programaInstituicao;
	
	/** Transient que representa a linha de pesquisa */
	@Transient
	private LinhaPesquisa linhaPesquisa;
	
	/** Transient que indica o membro responsável pelo projeto de pesquisa */
	@Transient
	private boolean responsavel;
	
	 /** Transient que identifica se o registro de projeto de pesquisa está sendo 
	 * referenciado por algum Trabalho de Conclusão ou Produção Intelectual */
	@Transient
	private boolean possuiReferenciaTrabalhoProducao;
	
	/** Recebe as Produções Intelectuiais associadas ao projeto */ 
	@Transient
	private List<Producao> producoesAssociadas;
	
	/** Recebe os Trabalhos de Conclusão associados ao projeto */ 
	@Transient
	private List<TrabalhoConclusao> trabalhosConclusao;
	/** Recebe as situações do projeto a serem removidas */
	@Transient
	private List<HistoricoProjetoPesquisa> historicoRemovido;
	
	/** Situação inicial do projeto de pesquisa */
	@Transient
	private HistoricoProjetoPesquisa situacaoInicial;
	
	@Transient
	private Date dataSituacao;
	
	@Transient
	private SituacaoProjeto situacaoProjeto;
	
	@Transient
	private HistoricoProjetoPesquisa situacaoAno;
	
	@Transient
	private MembroProjeto membroResponsavel;
	
	@Transient
	private boolean migrado;
	
	@Transient
	private String nomeSituacaoProjeto;
	
	
	public ProjetoPesquisa(long id){
		this.id = id;
	}
	
	/**
	 * Construtor
	 */
	public ProjetoPesquisa(){
		programa = new Programa();
		natureza = new NaturezaProjeto();
		membros = new ArrayList<MembroProjeto>();
		financiadores = new ArrayList<FinanciadorProjeto>();
		situacaoAtual = new HistoricoProjetoPesquisa();
		instituicaoEnsino = new InstituicaoEnsino();
		
		producoesAssociadas = new ArrayList<Producao>();
		trabalhosConclusao = new ArrayList<TrabalhoConclusao>();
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
		
		if(obj instanceof ProjetoPesquisa){
			if(this.getId() != 0)
				return ((ProjetoPesquisa)obj).getId() == this.getId();
		}
		return false;
	}
	
	public String getNomeLinhaPesquisa(){
		if(ValidatorUtil.isEmpty(linhaPesquisa)){
			return "NÃO ASSOCIADA";
		}
		return linhaPesquisa.getNome();
	}
	
	public String getNomeAreaConcentracao(){
		if(ValidatorUtil.isEmpty(linhaPesquisa) || ValidatorUtil.isEmpty(linhaPesquisa.getAreaConcentracaoPrograma())){
			return "NÃO ASSOCIADA";
		}
		return linhaPesquisa.getAreaConcentracaoPrograma().getNome();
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public long getQtdAlunosEspecializacao() {
		return qtdAlunosEspecializacao;
	}

	public void setQtdAlunosEspecializacao(long qtdAlunosEspecializacao) {
		this.qtdAlunosEspecializacao = qtdAlunosEspecializacao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public NaturezaProjeto getNatureza() {
		return natureza;
	}

	public void setNatureza(NaturezaProjeto natureza) {
		this.natureza = natureza;
	}

	public List<MembroProjeto> getMembros() {
		return membros;
	}

	public void setMembros(List<MembroProjeto> membros) {
		this.membros = membros;
	}

	public Collection<MembroProjeto> getMembrosRemovidos() {
		return membrosRemovidos;
	}

	public void setMembrosRemovidos(Collection<MembroProjeto> membrosRemovidos) {
		this.membrosRemovidos = membrosRemovidos;
	}

	public List<FinanciadorProjeto> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(
			List<FinanciadorProjeto> financiadores) {
		this.financiadores = financiadores;
	}

	public Collection<FinanciadorProjeto> getFinanciadoresRemovidos() {
		return financiadoresRemovidos;
	}

	public void setFinanciadoresRemovidos(
			List<FinanciadorProjeto> financiadoresRemovidos) {
		this.financiadoresRemovidos = financiadoresRemovidos;
	}

	public List<HistoricoProjetoPesquisa> getHistorico() {
		return historico;
	}

	public void setHistorico(List<HistoricoProjetoPesquisa> historico) {
		this.historico = historico;
	}

	public SituacaoProjeto getSituacao() {
		if(situacaoAtual != null) {
			return situacaoAtual.getSituacao();
		}
		return null;
	}

	public void setSituacao(SituacaoProjeto situacao) {
		this.situacaoAtual.setSituacao(situacao);
	}

	/**
	 * Verifica se o projeto possui responsável.
	 * 
	 * @return
	 */
	public boolean isPossuiResponsavel(){
		if(membros != null && !membros.isEmpty())
			for(MembroProjeto m : membros)
				if(m.isResponsavelProjeto() && ( ValidatorUtil.isEmpty(m.getDataFim()) || CalendarUtil.isContidoPeriodo(situacaoAtual.getDataSituacao(), m.getDataInicio(), m.getDataFim()) ) )
					return true;
		return false;
	}
	
	
	/**
	 * Verifica se o projeto possui responsável.
	 * 
	 * @return
	 */
	public boolean isPossuiResponsavel(Date dataInicio){
		if(membros != null && !membros.isEmpty()){
			Calendar ultimoDiaAno = Calendar.getInstance();
			
			ultimoDiaAno.setTime(situacaoAtual.getDataSituacao());
			
			ultimoDiaAno.set(Calendar.DAY_OF_MONTH, 31);
			ultimoDiaAno.set(Calendar.MONTH, Calendar.DECEMBER);
			
			ultimoDiaAno = CalendarUtil.descartarHoras(ultimoDiaAno);
			
			for(MembroProjeto m : membros)
				if(m.isResponsavelProjeto() && 
						( ValidatorUtil.isEmpty(m.getDataFim()) || situacaoAtual.getSituacao().isEmAndamento() || 
													(CalendarUtil.isContidoPeriodo(m.getDataInicio(), dataInicio,ultimoDiaAno.getTime()) || CalendarUtil.isContidoPeriodo(m.getDataFim(), dataInicio, ultimoDiaAno.getTime())) 
												)
						) 
					return true;
		}
			
		return false;
	}
	
	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsico) {
		this.instituicaoEnsino = instituicaoEnsico;
	}

	public boolean isPossuiReferenciaTrabalhoProducao() {
		return possuiReferenciaTrabalhoProducao;
	}

	public void setPossuiReferenciaTrabalhoProducao(
			boolean possuiReferenciaTrabalhoProducao) {
		this.possuiReferenciaTrabalhoProducao = possuiReferenciaTrabalhoProducao;
	}


	public ProgramaInstituicaoEnsino getProgramaInstituicao() {
		return programaInstituicao;
	}


	public void setProgramaInstituicao(ProgramaInstituicaoEnsino programaInstituicao) {
		this.programaInstituicao = programaInstituicao;
	}


	public HistoricoProjetoPesquisa getSituacaoAtual() {
		return situacaoAtual;
	}


	public void setSituacaoAtual(HistoricoProjetoPesquisa situacaoAtual) {
		this.situacaoAtual = situacaoAtual;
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

	public boolean isResponsavel() {
		return responsavel;
	}

	public void setResponsavel(boolean responsavel) {
		this.responsavel = responsavel;
	}

	public List<Producao> getProducoesAssociadas() {
		return producoesAssociadas;
	}

	public void setProducoesAssociadas(List<Producao> producoesAssociadas) {
		this.producoesAssociadas = producoesAssociadas;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public SituacaoProjeto getSituacaoProjeto() {
		return situacaoProjeto;
	}

	public void setSituacaoProjeto(SituacaoProjeto situacaoProjeto) {
		this.situacaoProjeto = situacaoProjeto;
	}

	public HistoricoProjetoPesquisa getSituacaoAno() {
		return situacaoAno;
	}

	public void setSituacaoAno(HistoricoProjetoPesquisa situacaoAno) {
		this.situacaoAno = situacaoAno;
	}

	public List<HistoricoProjetoPesquisa> getHistoricoRemovido() {
		return historicoRemovido;
	}

	public void setHistoricoRemovido(
			List<HistoricoProjetoPesquisa> historicoRemovido) {
		this.historicoRemovido = historicoRemovido;
	}

	public HistoricoProjetoPesquisa getSituacaoInicial() {
		return situacaoInicial;
	}

	public void setSituacaoInicial(HistoricoProjetoPesquisa situacaoInicial) {
		this.situacaoInicial = situacaoInicial;
	}

	public Collection<ProjetoLinhaPesquisa> getHistoricoLinha() {
		return historicoLinha;
	}

	public void setHistoricoLinha(Collection<ProjetoLinhaPesquisa> historicoLinha) {
		this.historicoLinha = historicoLinha;
	}

	public LinhaPesquisa getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(LinhaPesquisa linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public MembroProjeto getMembroResponsavel() {
		return membroResponsavel;
	}

	public void setMembroResponsavel(MembroProjeto membroResponsavel) {
		this.membroResponsavel = membroResponsavel;
	}

	public boolean isMigrado() {
		return migrado;
	}

	public void setMigrado(boolean migrado) {
		this.migrado = migrado;
	}

	public String getNomeSituacaoProjeto() {
		return nomeSituacaoProjeto;
	}

	public void setNomeSituacaoProjeto(String nomeSituacaoProjeto) {
		this.nomeSituacaoProjeto = nomeSituacaoProjeto;
	}

}