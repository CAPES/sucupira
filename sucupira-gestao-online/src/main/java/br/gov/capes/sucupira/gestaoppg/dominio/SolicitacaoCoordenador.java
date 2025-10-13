package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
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
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.SolicitacaoCoordenadorAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Representa uma solicitação do coordenador
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="solicitacao_alteracao", schema="ppg_gestao")
public class SolicitacaoCoordenador implements PersistDBLog,SolicitacaoCoordenadorAdapter {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_solicitacao_alteracao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_solicitacao")
	private long id;
	
	/** Representa o tipo de solicitação feita pelo coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_TIPO_SOLICITACAO_ALTERACAO")
	private TipoSolicitacao tipo;

	/** Representa o relacionamento pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_RELACIONAMENTO")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica o programa de pós-graduação da Instituição de Ensino */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_PROGRAMA_INSTITUICAO_ENSINO")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TIPO_ORIGEM_SOLICITACAO")
	private TipoOrigemSolicitacao tipoOrigemSolicitacao;
	
	/** Representa a descrição da solicitação */
	@Lob
	@Column(name="ds_solicitacao",columnDefinition = "clob")
	private String descricao;
	
	/** Representa a data da solicitação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_solicitacao")
	private Date dataSolicitacao;
	
	/** Representa a data em que as mudanças solicitadas serão persistidas no banco.*/
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_mudanca")
	private Date dataMudanca;
	
	/** Representa o número da solicitação */
	@Column(name="nr_solicitacao")
	private long numero;
	
	/** Representa o ano em que foi feita a solicitação */
	@Column(name="an_solicitacao")
	private int ano;
	
	/** Coleção com o histórico de solicitação */
	@OneToMany(mappedBy="solicitacao")
	@OrderBy("dataCadastro DESC")
	private Collection<HistoricoSolicitacao> historicoSolicitacao;
	
	/** Representa o histórico de uma solicitação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_SOL_ALT_SITUACAO_ATUAL")
	private HistoricoSolicitacao situacao;
	
	/** Representa a alteração de programa */
	@OneToOne(mappedBy="solicitacao", cascade=CascadeType.ALL)
	private SolicitacaoAlteracaoPrograma solicitacaoAlteracaoPrograma;
	
	/** Representa a solicitação de altereção de curso */
	@OneToMany(mappedBy="solicitacao", fetch=FetchType.LAZY)
	private Collection<SolicitacaoAlteracaoCurso> solicitacaoAlteracaoCurso;
	
	/** Representa a solicitação de altereção de curso */
	@OneToMany(mappedBy="solicitacao", fetch=FetchType.LAZY)
	private Collection<SolicitacaoAlteracaoDataMinterDinter> solicitacaoAlteracaoMinterDinter;

    /** Representa a solicitação de altereção de curso */
    @OneToMany(mappedBy="solicitacao", fetch=FetchType.LAZY)
    private Collection<SolicitacaoCadastroAlteracao> solicitacaoCadastroAlteracoes;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que representa a Instituição de Ensino */
	@Transient
	private InstituicaoEnsino ies;
	
	/** Transient que representa o programa de pós-graduação */
	@Transient
	private Programa programa;
	
	/** Transient que representa o status da solicitação  */
	@Transient
	private StatusSolicitacao status;
	
	/** Transient que representa uma observação */
	@Transient
	private String observacao;
	
	/** Transient que representa o usuário realizou a última alteração */
	@Transient
	private String usuarioUltimaAlteracao;
	
	/** Representa o arquivo */
	@Transient
	private Arquivo arquivo;
	
	/** Transient que representa a solicitação de cadastro de veículo */
	@Transient
	private SolicitacaoCadastroVeiculo solicitacaoCadastroVeiculo;
	
	/** Transient que representa a solicitação de financiador */
	@Transient
	private SolicitacaoFinanciador solicitacaoFinanciador;
	
	/** Transient que representa a solicitação de programa de fomento externo */
	@Transient
	private SolicitacaoProgramaFomentoExterno solicitacaoProgramaFomentoExterno;
	
	/** Transient que representa o botão de retornar */
	@Transient 
	private boolean botaoRetornado;
	
	/** Data de homo */
	@Transient
	private Date dataHomologacaoProReitor;
	
	/** Documentos associados a Solicitação de Alteração */
	@Transient
	private List<SolicitacaoDocumento> documentos;


    @Transient
    private Date dataHomologacaoDAV;
    
    @Transient
    private SolicitacaoAlteracaoCurso relatorioExcelsolicitacaoAlteracaoCurso;
	
	/**
	 * Construtor padrão
	 */
	public SolicitacaoCoordenador(){
		tipo = new TipoSolicitacao();
		relacionamento = new RelacionamentoPessoa();
		relacionamento.setSubPapel(new PapelPessoa());
		relacionamento.getSubPapel().setPessoa(new PessoaFisica());
		historicoSolicitacao = new ArrayList<HistoricoSolicitacao>();
		solicitacaoAlteracaoCurso = new ArrayList<SolicitacaoAlteracaoCurso>();
	}

	public SolicitacaoCadastroAlteracao getAlteracaoPrograma() {
		if(ValidatorUtil.isNotEmpty(solicitacaoCadastroAlteracoes)) {
			for (SolicitacaoCadastroAlteracao sca : solicitacaoCadastroAlteracoes) {
				Long tipoEntidade = sca.getCodigoTipoEntidade();
				if (tipoEntidade == TipoEntidadeSolicitacao.PROGRAMA) {
					return sca;
				}
			}
		}
		return null;
	}

	public List<SolicitacaoCadastroAlteracao> getAlteracoesCurso() {
		List<SolicitacaoCadastroAlteracao> lista = new ArrayList<SolicitacaoCadastroAlteracao>();
		if(ValidatorUtil.isNotEmpty(solicitacaoCadastroAlteracoes)) {
			for(SolicitacaoCadastroAlteracao sca : solicitacaoCadastroAlteracoes) {
				Long tipoEntidade = sca.getCodigoTipoEntidade();
				if(tipoEntidade == TipoEntidadeSolicitacao.CURSO) {
					lista.add(sca);
				}
			}
		}
		return lista;
	}

	public boolean isApenasPrograma() {
		return ValidatorUtil.isNotEmpty(getAlteracaoPrograma()) && ValidatorUtil.isEmpty(getAlteracoesCurso());
	}

	public boolean isApenasCurso() {
		return ValidatorUtil.isEmpty(getAlteracaoPrograma()) && ValidatorUtil.isNotEmpty(getAlteracoesCurso());
	}

	public boolean isSolicitacaoProgramaAndCurso() {
		return ValidatorUtil.isEmpty(getAlteracaoPrograma()) && ValidatorUtil.isNotEmpty(getAlteracoesCurso());
	}

	public boolean isContemAlteracaoPrograma() {
		return ValidatorUtil.isNotEmpty(getAlteracaoPrograma());
	}

	public boolean isContemAlteracaoCurso() {
		return ValidatorUtil.isNotEmpty(getAlteracoesCurso());
	}

	
	public SolicitacaoCoordenador(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}
	
	public String getNumeroAno(){
		return numero+"/"+ano;
	}

	public TipoSolicitacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoSolicitacao tipo) {
		this.tipo = tipo;
	}
	
	public void setTipo(long tipo) {
		this.tipo = new TipoSolicitacao();
		this.tipo.setId(tipo);
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataSolicitacao() {
		return dataSolicitacao;
	}

	public void setDataSolicitacao(Date dataSolicitacao) {
		this.dataSolicitacao = dataSolicitacao;
	}

	public SolicitacaoAlteracaoPrograma getSolicitacaoAlteracaoPrograma() {
		return solicitacaoAlteracaoPrograma;
	}

	public void setSolicitacaoAlteracaoPrograma(
			SolicitacaoAlteracaoPrograma solicitacaoAlteracaoPrograma) {
		this.solicitacaoAlteracaoPrograma = solicitacaoAlteracaoPrograma;
	}
	
	/**
	 * Retorna a área atual para as solicitações de mudança de área
	 * 
	 * @return
	 */
	public String getAreaAtual(){
		if(solicitacaoAlteracaoPrograma != null &&
			solicitacaoAlteracaoPrograma.getAreaAntiga() != null)
			return solicitacaoAlteracaoPrograma.getAreaAntiga().getNome();
		else
			return "";
	}
	
	/**
	 * Retorna a abrangência da área atual
	 * 
	 * @return
	 */
	public String getAbrangenciaAreaAtual(){
		if(solicitacaoAlteracaoPrograma != null &&
			solicitacaoAlteracaoPrograma.getAreaAntiga() != null)
			return solicitacaoAlteracaoPrograma.getAreaAntiga().getTipoAreaConhecimento().getDenominacao();
		else
			return "";
	}
	
	/**
	 * Retorna a área de avaliação atual da área de conhecimento atual
	 * 
	 * @return
	 */
	public String getAreaAvaliacaoAtual(){
		if(solicitacaoAlteracaoPrograma != null &&
			solicitacaoAlteracaoPrograma.getAreaAntiga() != null &&
			solicitacaoAlteracaoPrograma.getAreaAntiga().getAreaAvaliacao() != null)
			return solicitacaoAlteracaoPrograma.getAreaAntiga().getAreaAvaliacao().getNome();
		else
			return "";
	}
	
	/**
	 * Retorna a nova área para as solicitações de mudança de área
	 * 
	 * @return
	 */
	public String getNovaArea(){
		if(solicitacaoAlteracaoPrograma != null &&
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento() != null)
			return solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().getNome();
		else
			return "";
	}
	
	/**
	 * Retorna a abrangência da nova área
	 * 
	 * @return
	 */
	public String getAbrangenciaNovaArea(){
		if(solicitacaoAlteracaoPrograma != null &&
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento() != null)
			return solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().getTipoAreaConhecimento().getDenominacao();
		else
			return "";
	}
	
	/**
	 * Retorna a nova área de avaliação da área de conhecimento da nova área de conhecimento
	 * 
	 * @return
	 */
	public String getNovaAreaAvaliacao(){
		if(solicitacaoAlteracaoPrograma != null &&
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento() != null &&
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().getAreaAvaliacao() != null)
			return solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().getAreaAvaliacao().getNome();
		else
			return "";
	}
	
	public String getModalidadeOrigem() {
		if (ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma) && ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma.getModalidadeOrigem()))
			return solicitacaoAlteracaoPrograma.getModalidadeOrigem().getNome();
		return "";
	}
	
	public String getModalidadeDestino() {
		if (ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma) && ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma.getModalidadeDestino()))
			return solicitacaoAlteracaoPrograma.getModalidadeDestino().getNome();
		return "";
	}
	
	public String getModalidadeEnsinoOrigem() {
		if (ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma) && ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma.getModalidadeEnsinoOrigem()))
			return solicitacaoAlteracaoPrograma.getModalidadeEnsinoOrigem().getNome();
		return "";
	}
	
	public String getModalidadeEnsinoDestino() {
		if (ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma) && ValidatorUtil.isNotEmpty(solicitacaoAlteracaoPrograma.getModalidadeEnsinoDestino()))
			return solicitacaoAlteracaoPrograma.getModalidadeEnsinoDestino().getNome();
		return "";
	}

	public Collection<SolicitacaoAlteracaoCurso> getSolicitacaoAlteracaoCurso() {
		return solicitacaoAlteracaoCurso;
	}

	public void setSolicitacaoAlteracaoCurso(Collection<SolicitacaoAlteracaoCurso> solicitacaoAlteracaoCurso) {
		this.solicitacaoAlteracaoCurso = solicitacaoAlteracaoCurso;
	}

	public Collection<HistoricoSolicitacao> getHistoricoSolicitacao() {
		return historicoSolicitacao;
	}

	public void setHistoricoSolicitacao(
			Collection<HistoricoSolicitacao> historicoSolicitacao) {
		this.historicoSolicitacao = historicoSolicitacao;
	}

	/**
	 * 
	 * @return
	 */
	public InstituicaoEnsino getIes() {
		//Views já estão utilizando o getIes. Adaptanto para propriedade programaInstituicaoEnsino inserida posteriormente
		if( ies!=null ) {
			return ies;
		} else if( programaInstituicaoEnsino != null ) {
			return programaInstituicaoEnsino.getInstituicaoEnsino();
		}
		return null;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {		
		//Views já estão utilizando o getPrograma. Adaptanto para propriedade programaInstituicaoEnsino inserida posteriormente
		if( programa!=null ) {
			return programa;
		} else if( programaInstituicaoEnsino != null ) {
			return programaInstituicaoEnsino.getPrograma();
		}
		return null;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public StatusSolicitacao getStatus() {
		return status;
	}

	public void setStatus(StatusSolicitacao status) {
		this.status = status;
	}

	/**
	 * Retorna os cursos que serão descredenciados
	 * 
	 * @return
	 */
	public Collection<Curso> getCursos(){
		Collection<Curso> cursos = new ArrayList<Curso>();

		if(ValidatorUtil.isNotEmpty(tipo) && tipo.isMudancaNome() && ValidatorUtil.isNotEmpty(solicitacaoCadastroAlteracoes)) {
		    for(SolicitacaoCadastroAlteracao sca : solicitacaoCadastroAlteracoes) {
		        if(ValidatorUtil.isNotEmpty(sca.getCurso())) {
                    cursos.add(sca.getCurso());
                }
            }
        } else {
            if(solicitacaoAlteracaoCurso != null && !solicitacaoAlteracaoCurso.isEmpty())
                for(SolicitacaoAlteracaoCurso s : solicitacaoAlteracaoCurso)
                    cursos.add(s.getCurso());
        }

		return cursos;
	}
	
	/**
	 * Indica os nomes dos cursos que serão descredenciados
	 * 
	 * @return
	 */
	public String getDescricaoCursos(){
		String cursos = "";
		int qtdCursos = 0;
		for(Curso c : getCursos()){
			qtdCursos++;
			cursos += c.getNome();
			if(qtdCursos < getCursos().size())
				cursos += "<br/>";
		}
		return cursos;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public HistoricoSolicitacao getSituacao() {
		return situacao;
	}

	public void setSituacao(HistoricoSolicitacao situacao) {
		this.situacao = situacao;
	}

	public SolicitacaoCadastroVeiculo getSolicitacaoCadastroVeiculo() {
		return solicitacaoCadastroVeiculo;
	}

	public void setSolicitacaoCadastroVeiculo(SolicitacaoCadastroVeiculo solicitacaoCadastroVeiculo) {
		this.solicitacaoCadastroVeiculo = solicitacaoCadastroVeiculo;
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

	public boolean isBotaoRetornado() {
		return botaoRetornado;
	}

	public void setBotaoRetornado(boolean botaoRetornado) {
		this.botaoRetornado = botaoRetornado;
	}

	public SolicitacaoFinanciador getSolicitacaoFinanciador() {
		return solicitacaoFinanciador;
	}

	public void setSolicitacaoFinanciador(
			SolicitacaoFinanciador solicitacaoFinanciador) {
		this.solicitacaoFinanciador = solicitacaoFinanciador;
	}

	public SolicitacaoProgramaFomentoExterno getSolicitacaoProgramaFomentoExterno() {
		return solicitacaoProgramaFomentoExterno;
	}

	public void setSolicitacaoProgramaFomentoExterno(
			SolicitacaoProgramaFomentoExterno solicitacaoProgramaFomentoExterno) {
		this.solicitacaoProgramaFomentoExterno = solicitacaoProgramaFomentoExterno;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}
	
	public String getDescricaoPapelUsuarioQueFezSoicitacao() {
		return relacionamento.getSubPapel().getTipoPapel().getDescricao();
	}
	
	public String getNomePessoaQueFezSoicitacao() {
		return relacionamento.getSubPapel().getPessoa().getNmPessoa();
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}
	
	public Collection<SolicitacaoAlteracaoDataMinterDinter> getSolicitacaoAlteracaoMinterDinter() {
		return solicitacaoAlteracaoMinterDinter;
	}

	public void setSolicitacaoAlteracaoMinterDinter(
			Collection<SolicitacaoAlteracaoDataMinterDinter> solicitacaoAlteracaoMinterDinter) {
		this.solicitacaoAlteracaoMinterDinter = solicitacaoAlteracaoMinterDinter;
	}

	public boolean isSolicitacaoCoordenador() {
		if(relacionamento!= null && relacionamento.getSubPapel()!= null && relacionamento.getSubPapel().getTipoPapel() != null && 
				relacionamento.getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			return true;
		}
		return false;
	}
	
	
	public boolean isSolicitacaoProReitor() {
		if(relacionamento!= null && relacionamento.getSubPapel()!= null && relacionamento.getSubPapel().getTipoPapel() != null && 
				relacionamento.getSubPapel().getTipoPapel().isProReitor()) {
			return true;
		}
		return false;
	}
	
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof SolicitacaoCoordenador){
			if(this.getId() != 0)
				return ((SolicitacaoCoordenador)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getDataHomologacaoProReitor() {
		return dataHomologacaoProReitor;
	}

	public void setDataHomologacaoProReitor(Date dataHomologacaoProReitor) {
		this.dataHomologacaoProReitor = dataHomologacaoProReitor;
	}

	public List<SolicitacaoDocumento> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<SolicitacaoDocumento> documentos) {
		this.documentos = documentos;
	}

	public TipoOrigemSolicitacao getTipoOrigemSolicitacao() {
		return tipoOrigemSolicitacao;
	}

	public void setTipoOrigemSolicitacao(TipoOrigemSolicitacao tipoOrigemSolicitacao) {
		this.tipoOrigemSolicitacao = tipoOrigemSolicitacao;
	}

    public Date getDataHomologacaoDAV() {
        return dataHomologacaoDAV;
    }

    public void setDataHomologacaoDAV(Date dataHomologacaoDAV) {
        this.dataHomologacaoDAV = dataHomologacaoDAV;
    }

    public Collection<SolicitacaoCadastroAlteracao> getSolicitacaoCadastroAlteracoes() {    return solicitacaoCadastroAlteracoes;   }

    public void setSolicitacaoCadastroAlteracoes(Collection<SolicitacaoCadastroAlteracao> solicitacaoCadastroAlteracoes) {    this.solicitacaoCadastroAlteracoes = solicitacaoCadastroAlteracoes;   }

	public Date getDataMudanca() {
		return dataMudanca;
	}

	public void setDataMudanca(Date dataMudanca) {
		this.dataMudanca = dataMudanca;
	}

	public SolicitacaoAlteracaoCurso getRelatorioExcelsolicitacaoAlteracaoCurso() {
		return relatorioExcelsolicitacaoAlteracaoCurso;
	}

	public void setRelatorioExcelsolicitacaoAlteracaoCurso(
			SolicitacaoAlteracaoCurso relatorioExcelsolicitacaoAlteracaoCurso) {
		this.relatorioExcelsolicitacaoAlteracaoCurso = relatorioExcelsolicitacaoAlteracaoCurso;
	}
	
	

}
