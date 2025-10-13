package br.gov.capes.sucupira.coletaonline.dominio;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.apache.commons.lang.WordUtils;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Entidade que representa o Discente
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="discente", schema="ppg_online")
public class Discente implements PersistDBLog, IPessoaCategoriaMembro {
	
	private static final long serialVersionUID = -4559461201245413313L;

	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DISCENTE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DISCENTE")
	private long id;
	
	/** Representa o programa de pós-graduação */
	@ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o curso associado ao Discente */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_curso")
	private Curso curso;
	
	/** Indica o grau acadêmico do Discente */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_grau_academico")
	private GrauAcademico grauAcademico;	
	
	/** Representa a situação atual do Discente */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_discente_sit_curso_atual",nullable = false)
	private DiscenteSituacaoCurso situacaoAtual;
	
	/** Representa a situação do discente em um determinado contexto */
	@Transient
	private DiscenteSituacao situacao = new DiscenteSituacao();
	
	/** Representa um programa Minter/Dinter */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_minter_dinter")
	private ProgramaMinterDinter minterDinter;
	
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_DISCENTE_IES_ATUAL")
	private DiscenteIes associacaoIesDiscenteAtual;
	
	/** Indica a data de cadastro */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Indica a data de exclusão */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_exclusao")
	private Date dataExclusao;
	
	/** Indica a envidência de alteração */
	@Column(name="ds_evidencia_alteracao")
	private String evidenciaAlteracao;
	
	/** Verifica a autorização de transação financeira */
	@Column(name="IN_AUTORIZA_COMPL_FINANCEIRA")
	private boolean autorizaComplFinanceira;
		
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa uma coleção de situações de curso de Discente */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="discente")
	private Collection<DiscenteSituacaoCurso> discenteSituacoesCurso;
	
	/** Representa uma coleção de associações de Discente com a IES */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="discente")
	private List<DiscenteIes> associacoesDiscente;
	
	/** Representa a associaçao do Discente ao legado */
	@Transient
	private DiscenteLegado discenteLegado;
	
	/** Transient que representa o usuário que realizou a última alteração */
	@Transient
	private UsuarioSucupira usuarioUltimaAlteracao;
	
	/** Transient a data da alteração da situação */
	@Transient
	private Date dataAlteracaoSituacao;
	
	/** Transient que representa a data de matrícula */
	@Transient
	private Date dataMatricula;
	
	/** Transient que representa o orientador vinculado ao Discente */
	@Transient
	private Orientacao orientador;
	
	/** Transient que representa uma lista de orientadores */
	@Transient
	private List<Orientacao> orientadores;
	
	/** Transient que representa uma lista de orientadores removidos do programa */
	@Transient
	private List<Orientacao> orientadoresRemovidos;
	
	/** Transient que representa uma lista dos históricos das situações */
	@Transient
	private List<DiscenteSituacaoCurso> historicoSituacao;
	
	/** Transient que representa um mapa de cursos relacionados ao Discente */
	@Transient
	private Map<Long, Curso> mapaCursosDiscente;
	
	/** Transient que representa um mapa de produções relacionados ao Discente */
	@Transient
	private Map<Long,Producao> mapaProducoesDiscente;
	
	/** Transient que representa um mapa com as informações do Discente */
	@Transient 
	private Map<Long, DiscenteSituacao> mapaSituacaoDiscente;
	
	/** Transient que representa um mapa com os Orientadores */
	@Transient 
	private Map<Long, Orientacao> mapaOrientadores;
	
	/** Transient que representa um mapa com as bolsas de iniciação científica
	 * dos Discentes */
	@Transient
	private Map<Long, DiscenteBolsa> mapaDiscenteBolsas;
	
	/** Transient que representa uma lista das situações removidas*/
	@Transient
	private List<DiscenteSituacaoCurso> historicoSituacoesRemovidas;
	
	@Transient 
	private List<DiscenteSituacaoDocumento> arquivos;
	
	@Transient 
	private List<DiscenteCadastroDocumento> arquivosDeCadastroPelaDav;
	
	@Transient 
	private List<DiscenteAfastamento> afastamentos;
	
	@Transient 
	private Long idTpDiscenteSituacao;
	
	@Transient
	private String nmTpDiscenteSituacao;
	
	@Transient 
	private Long sitAtual;
	
	@Transient
	private Long ano_situacao;
	
	@Transient
	private Date dataSituacao;
	
	@Transient
	private String dsIdentificadorRegistrado;
	
	
	
	/**
	 * Inicializa os dados do Discente
	 */
	public Discente(){
		associacaoIesDiscenteAtual = new DiscenteIes();
		associacaoIesDiscenteAtual.setRelacionamento(new RelacionamentoPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
	}
	
	public Discente(long id, Programa programa, Curso curso, GrauAcademico grauAcademico,
			DiscenteSituacaoCurso situacaoAtual, ProgramaMinterDinter minterDinter,
			DiscenteIes associacaoIesDiscenteAtual, Date dataCadastro, String evidenciaAlteracao,
			boolean autorizaComplFinanceira) {
		super();
		this.id = id;
		this.programa = programa;
		this.curso = curso;
		this.grauAcademico = grauAcademico;
		this.situacaoAtual = situacaoAtual;
		this.minterDinter = minterDinter;
		this.associacaoIesDiscenteAtual = associacaoIesDiscenteAtual;
		this.dataCadastro = dataCadastro;
		this.evidenciaAlteracao = evidenciaAlteracao;
		this.autorizaComplFinanceira = autorizaComplFinanceira;
	}

	public void init(){
		associacaoIesDiscenteAtual = new DiscenteIes();
		associacaoIesDiscenteAtual.setRelacionamento(new RelacionamentoPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
		
		setSituacaoAtual(new DiscenteSituacaoCurso());
		getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao());
	}
	
	public Discente(long id){
		this.id = id;
	}
	
	public DiscenteSituacaoCurso getSituacaoAtual() {
		return situacaoAtual;
	}

	public void setSituacaoAtual(DiscenteSituacaoCurso situacaoAtual) {
		this.situacaoAtual = situacaoAtual;
	}

	public PapelPessoa getPapelPessoa() {
		return associacaoIesDiscenteAtual.getRelacionamento().getSubPapel();
	}

	public void setPapelPessoa(PapelPessoa papelPessoa) {
		associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(papelPessoa);
	}
	
	public Pessoa getPessoa() {
		return associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa();
	}
	
	public void setPessoa(Pessoa pessoa) {
		if(associacaoIesDiscenteAtual.getRelacionamento() == null)
			associacaoIesDiscenteAtual.setRelacionamento(new RelacionamentoPessoa());
		
		if(associacaoIesDiscenteAtual.getRelacionamento().getSubPapel() == null)
			associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
		
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setPessoa(pessoa);
	}
	
	public PessoaFisica getPessoaFisica(){
		return (PessoaFisica) getPessoa();
	}
	
	public String getNome(){
		return associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().getNmPessoa();
	}
	
	public String getNomeGrauAcademico(){
		if(associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().getNmPessoa() != null && grauAcademico != null)
			return associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().getNmPessoa() + " ("+ grauAcademico.getDenominacao()+")";
		else
			return "";
	}
	
	public String getSituacaoNomeGrauAcademico(){
		if(associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().getNmPessoa() != null && grauAcademico != null)
			return associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().getNmPessoa() + " ("+ grauAcademico.getDenominacao()+" - "+WordUtils.capitalizeFully(situacao.getDenominacao())+")";
		else
			return "";
	}
	
	public String getSituacaoDiscente(){
		if(associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().getNmPessoa() != null && grauAcademico != null)
			return WordUtils.capitalizeFully(situacao.getDenominacao());
		else
			return "";
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void inicializarVariaveis(){		
		
		associacaoIesDiscenteAtual = new DiscenteIes();
		associacaoIesDiscenteAtual.inicializarDados();
		
		inicializaRelacionamento();
		
		setIdentificador(new IdentificadorRegistrado());
		getIdentificador().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
		getIdentificador().getTipoIdentificadorRegistrado().setId(TipoIdentificadorRegistrado.CPF);
		
		programa = new Programa();
		minterDinter = new ProgramaMinterDinter();
		
		setCorreioDiscente(new CorreioEletronico());
		
		orientador = new Orientacao();
		
		curso = new Curso();
		if(grauAcademico == null)		
			grauAcademico = new GrauAcademico();
		
		situacaoAtual = new DiscenteSituacaoCurso();
		situacaoAtual.setDiscenteSituacao(new DiscenteSituacao());
		
		orientadores = new ArrayList<Orientacao>();
		historicoSituacao = new ArrayList<DiscenteSituacaoCurso>();
		
		mapaCursosDiscente = new HashMap<Long, Curso>();
		mapaProducoesDiscente = new HashMap<Long, Producao>();
		mapaSituacaoDiscente = new HashMap<Long, DiscenteSituacao>();
		mapaOrientadores = new HashMap<Long, Orientacao>();
		
	}
	
	/**
	 * Responsável por inicializar os dados da pessoa do Discente.
	 */
	public void inicializaRelacionamento(){
		associacaoIesDiscenteAtual.setRelacionamento(new RelacionamentoPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().setSubPapel(new PapelPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());		
		associacaoIesDiscenteAtual.getRelacionamento().setSuperPapel(new PapelPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().getSuperPapel().setPessoa(new PessoaFisica());
		associacaoIesDiscenteAtual.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa());
		associacaoIesDiscenteAtual.getRelacionamento().getSubPapel().getPessoa().setPais(new Pais());
	}

	public UsuarioSucupira getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(UsuarioSucupira usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public IdentificadorRegistrado getIdentificador() {
		return getPessoa().getIdentificadorRegistrado();
	}

	public void setIdentificador(IdentificadorRegistrado identificador) {
		getPessoa().setIdentificadorRegistrado(identificador);
	}

	public CorreioEletronico getCorreioDiscente() {
		return getPessoa().getCorreioEletronico();
	}

	public void setCorreioDiscente(CorreioEletronico correioDiscente) {
		getPessoa().setCorreioEletronico(correioDiscente);
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
	}

	public DiscenteSituacao getSituacao() {
		return situacao;
	}

	public void setSituacao(DiscenteSituacao situacao) {
		this.situacao = situacao;
	}

	public Date getDataAlteracaoSituacao() {
		return dataAlteracaoSituacao;
	}

	public void setDataAlteracaoSituacao(Date dataAlteracaoSituacao) {
		this.dataAlteracaoSituacao = dataAlteracaoSituacao;
	}

	public Orientacao getOrientador() {
		return orientador;
	}

	public void setOrientador(Orientacao orientador) {
		this.orientador = orientador;
	}

	public List<Orientacao> getOrientadores() {
		return orientadores;
	}

	public void setOrientadores(List<Orientacao> orientadores) {
		this.orientadores = orientadores;
	}

	public List<DiscenteSituacaoCurso> getHistoricoSituacao() {
		return historicoSituacao;
	}

	public void setHistoricoSituacao(List<DiscenteSituacaoCurso> historicoSituacao) {
		this.historicoSituacao = historicoSituacao;
	}

	public Map<Long, Curso> getMapaCursosDiscente() {
		return mapaCursosDiscente;
	}

	public void setMapaCursosDiscente(Map<Long, Curso> mapaCursosDiscente) {
		this.mapaCursosDiscente = mapaCursosDiscente;
	}

	public Map<Long, Producao> getMapaProducoesDiscente() {
		return mapaProducoesDiscente;
	}

	public void setMapaProducoesDiscente(Map<Long, Producao> mapaProducoesDiscente) {
		this.mapaProducoesDiscente = mapaProducoesDiscente;
	}

	public Map<Long, DiscenteSituacao> getMapaSituacaoDiscente() {
		return mapaSituacaoDiscente;
	}

	public void setMapaSituacaoDiscente(
			Map<Long, DiscenteSituacao> mapaSituacaoDiscente) {
		this.mapaSituacaoDiscente = mapaSituacaoDiscente;
	}

	public Map<Long, Orientacao> getMapaOrientadores() {
		return mapaOrientadores;
	}

	public void setMapaOrientadores(Map<Long, Orientacao> mapaOrientadores) {
		this.mapaOrientadores = mapaOrientadores;
	}
	
	/**
	 * Retorna um mapa de orientadores
	 * 
	 * @return
	 */
	public Collection<Orientacao> getOrientadoresMapa() {
		
		if( ! ValidatorUtil.isEmpty(orientadores)) {
			return orientadores;
		} else {			
			orientadores.addAll((Collection<Orientacao>)mapaOrientadores.values());			
		}		
		
		return orientadores;
		
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return associacaoIesDiscenteAtual.getRelacionamento();
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.associacaoIesDiscenteAtual.setRelacionamento(relacionamentoPessoa);
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public String getEvidenciaAlteracao() {
		return evidenciaAlteracao;
	}

	public void setEvidenciaAlteracao(String evidenciaAlteracao) {
		this.evidenciaAlteracao = evidenciaAlteracao;
	}

	public Collection<DiscenteSituacaoCurso> getDiscenteSituacoesCurso() {
		return discenteSituacoesCurso;
	}

	public void setDiscenteSituacoesCurso(
			Collection<DiscenteSituacaoCurso> discenteSituacoesCurso) {
		this.discenteSituacoesCurso = discenteSituacoesCurso;
	}

	/**
	 * Retorna a situação se o Discente se encontra ativo
	 * 
	 * @return
	 */
	public boolean isAtivo(){
		if(situacaoAtual == null || situacaoAtual.getId() <= 0)
			return false;
		else if(situacaoAtual.getDiscenteSituacao().getCodigoValor().equals(TipoCodigoDiscenteSituacao.SAIDA) &&
				situacaoAtual.getDiscenteSituacao().isInPossuiTrabalhoAssociado())
			return false;
		else 
			return true;
	}

	public ProgramaMinterDinter getMinterDinter() {
		return minterDinter;
	}

	public void setMinterDinter(ProgramaMinterDinter minterDinter) {
		this.minterDinter = minterDinter;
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

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		setPessoa(pessoaFisica);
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
		
		if(obj instanceof Discente){
			if(this.getId() != 0)
				return ((Discente)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getDataMatricula() {
		return dataMatricula;
	}

	public void setDataMatricula(Date dataMatricula) {
		this.dataMatricula = dataMatricula;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}
	
	/**
	 * Retorna se o orientador é o principal
	 * 
	 * @return
	 */
	public Orientacao getOrientadorPrincipal() {
		if ( ! ValidatorUtil.isEmpty(orientadores)) {
			for(Orientacao orientacao : orientadores) {
				if(orientacao.isInPrincipal()) {
					return orientacao;
				}
			}
		}
		
		return null;
	}

	public Map<Long, DiscenteBolsa> getMapaDiscenteBolsas() {
		return mapaDiscenteBolsas;
	}

	public void setMapaDiscenteBolsas(Map<Long, DiscenteBolsa> mapaDiscenteBolsas) {
		this.mapaDiscenteBolsas = mapaDiscenteBolsas;
	}

	public List<Orientacao> getOrientadoresRemovidos() {
		return orientadoresRemovidos;
	}

	public void setOrientadoresRemovidos(List<Orientacao> orientadoresRemovidos) {
		this.orientadoresRemovidos = orientadoresRemovidos;
	}

	public DiscenteLegado getDiscenteLegado() {
		return discenteLegado;
	}

	public void setDiscenteLegado(DiscenteLegado discenteLegado) {
		this.discenteLegado = discenteLegado;
	}

	public boolean isAutorizaComplFinanceira() {
		return autorizaComplFinanceira;
	}

	public void setAutorizaComplFinanceira(boolean autorizaComplFinanceira) {
		this.autorizaComplFinanceira = autorizaComplFinanceira;
	}
	
	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}

	public List<DiscenteIes> getAssociacoesDiscente() {
		return associacoesDiscente;
	}

	public void setAssociacoesDiscente(List<DiscenteIes> associacoesDiscente) {
		this.associacoesDiscente = associacoesDiscente;
	}

	public DiscenteIes getAssociacaoIesDiscenteAtual() {
		return associacaoIesDiscenteAtual;
	}

	public void setAssociacaoIesDiscenteAtual(DiscenteIes associacaoIesDiscenteAtual) {
		this.associacaoIesDiscenteAtual = associacaoIesDiscenteAtual;
	}

	public List<DiscenteSituacaoCurso> getHistoricoSituacoesRemovidas() {
		return historicoSituacoesRemovidas;
	}

	public void setHistoricoSituacoesRemovidas(List<DiscenteSituacaoCurso> historicoSituacoesRemovidas) {
		this.historicoSituacoesRemovidas = historicoSituacoesRemovidas;
	}

	public void setArquivos(List<DiscenteSituacaoDocumento> arquivos) {
		this.arquivos = arquivos;
	}

	public List<DiscenteSituacaoDocumento> getArquivos() {
		return arquivos;
	}

	public List<DiscenteCadastroDocumento> getArquivosDeCadastroPelaDav() {
		return arquivosDeCadastroPelaDav;
	}

	public void setArquivosDeCadastroPelaDav(List<DiscenteCadastroDocumento> arquivosDeCadastroPelaDav) {
		this.arquivosDeCadastroPelaDav = arquivosDeCadastroPelaDav;
	}

	public List<DiscenteAfastamento> getAfastamentos() {
		return afastamentos;
	}

	public void setAfastamentos(List<DiscenteAfastamento> afastamentos) {
		this.afastamentos = afastamentos;
	}

	public Long getIdTpDiscenteSituacao() {
		return idTpDiscenteSituacao;
	}

	public void setIdTpDiscenteSituacao(Long idTpDiscenteSituacao) {
		this.idTpDiscenteSituacao = idTpDiscenteSituacao;
	}

	public String getNmTpDiscenteSituacao() {
		return nmTpDiscenteSituacao;
	}

	public void setNmTpDiscenteSituacao(String nmTpDiscenteSituacao) {
		this.nmTpDiscenteSituacao = nmTpDiscenteSituacao;
	}

	public Long getSitAtual() {
		return sitAtual;
	}

	public void setSitAtual(Long sitAtual) {
		this.sitAtual = sitAtual;
	}

	public Long getAno_situacao() {
		return ano_situacao;
	}

	public void setAno_situacao(Long ano_situacao) {
		this.ano_situacao = ano_situacao;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public String getDsIdentificadorRegistrado() {
		return dsIdentificadorRegistrado;
	}

	public void setDsIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		this.dsIdentificadorRegistrado = dsIdentificadorRegistrado;
	}

	
	
}
