package br.gov.capes.sucupira.curso.dominio;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoProgramaCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.dominio.TipoCodigoDiscenteSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Entidade que representa um Curso de Pós-Graduação.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="curso_ppg",schema="curso")
@PrimaryKeyJoinColumn(name="id_curso")
@DiscriminatorValue("P")
public class Curso extends AbstractCurso{

	/** Indica um programa de pós-graduação */
	private Programa programa;	
	
	/** Indica o nome de um curso */
	private String nome;		
	
	/** Indica o código para a proposta de cursos novos */
	private String codigoSNPG;	
	
	/** Indica o código de um curso */
	private String codigo;	
	
	/** Indica os créditos para titulação. */	
	private Long creditosDisciplinas;	
	
	/** Indica o número de créditos para TCC */
	private Long creditosTrabConclusao;	
	
	/** Indica os crédito de outros trabalhos */
	private Long creditosOutros;
	
	/** Representa o número de horas de aula que equivalem a um crédito. */	
	private Long equivalenciaCreditoCargaHoraria;	
	
	/** Representa as observações */
	private String observacoes;
	
	/** Representa o tipo de programa de pós-graduação */
	private String tipoProg;
	
	/** Indica a data de início de um curso */
	private Date inicioFuncionamento;	
	
	/** Modalidade do curso, se é acadêmico ou profissional */	
	private ProgramaModalidade modalidade;	
	
	/** Situação Atual do Programa */	
	private SituacaoCurso situacaoCurso;	
	
	/** Data e Hora da ultima alteração feita na entidade*/	
	private Date dhUltimaAlteracao;	
	
	/** Usuário que fez ultima alteração na entidade*/	
	private String dsUsuarioUltimaAlteracao;	
	
	/** Representa as situações de um curso */
	private Collection<SituacaoCurso> situacoesCurso;
	
	/** Representa as disciplinas de um curso */
	private Collection<DisciplinaCurso> disciplinasCurso;
	
	/** Indica as áreas de concentração */
	private Collection<AreaConcentracaoProgramaCurso> areaConcentracaoProgramaCurso;
	
	/** Indica os discentes de um curso */
	private Collection<Discente> discentesCurso;
	
	/** Indica a data de recomendação de um curso */
	private Date dataRecomendacao;
	
	/** Indica a situação atual do curso. */	
	private SituacaoCurso situacao;	
	
	/** Indica os créditos de uma disciplina */	
	private int creditos;	
	
	/** Indica a caraga horária de um curso */
	private int cargaHorariaCalculada;	
	
	/** Indica a justificativa de um curso */
	private String justificativa;
	
	/** Seleção */
	private boolean selecionado;
	
	/** Verifica se existe solicitação */
	private boolean existeSolicitacao;
	
	/** Indica um novo nome */
	private String novoNome;	
	
	/** Indica uma nova data de início de funcionamento de um curso */
	private Date novaDataInicioFuncionamento;
	
	/** Indica a data de desativação de um curso */
	private Date dataDesativacao;
	
	/** Indica o tipo de um programa */
	private TipoPrograma tipoPrograma;
	
	/** Verifica se é consistente */
	private boolean isConsistente;	
	
	/**Hash com os quantitados para fluxo discente, agrupados pelo codigo*/	
	private HashMap<Character, HashMap<Long, Integer>> hashQuantSituacoes;	
	
	/**Hash com os as Situacoes Dicente possiveis para o curso */	
	private HashMap<Character, HashMap<Long, String>> hashDiscenteSitucaoCurso;	
	
	private long alunosAnoAnterior, qtMatriculas, alunosSairamEntraram;
	
	/** Indica o conceito de um curso  */
	private String csConceito;
	
	/** Indica o conceito de um curso  */
	private String origemConceito;
	
	/** Indica os cursos avalaiados com conceito */
	private CursoConceito cursoConceito;
	
	/** Representa o documento */
	private Long idDocumento;
	
	/** Representa o arquivo */
	private Arquivo arquivoDocumento;
	
	private PropostaProgramaAdapter proposta;
	
	private Long idProposta;
	
	private GrauAcademico grauAcademico;
	
	/** Representa as Potarias */
	private List<Portaria> portarias;
	
	private Map<Integer,CursoConceito> anoConceito;
	
	private String numeroProcessoSei;
	
	private List<String> listaNumerosProcessoSei;
	
	private Date dataPublicacaoRecurso;
	
	private List<DocumentoCursoPPG> documentosCurso;
	
	private List<DocumentoCursoPPG> documentosRemovidos;
	
	public Curso(){
		grauAcademico = new GrauAcademico();
	}
	
	public Curso(long id){
		this();
		setId(id);
	}
	
	@Lob
	@Column(name="DS_OBSERVACAO")
	public String getObservacoes() {
		return observacoes;
	}

	public void setObservacoes(String observacoes) {
		this.observacoes = observacoes;
	}	

	@Column(name = "QT_CREDITO_DISCIPLINA")
	public Long getCreditosDisciplinas() {
		return creditosDisciplinas;
	}

	public void setCreditosDisciplinas(Long creditosDisciplinas) {
		this.creditosDisciplinas = creditosDisciplinas;
	}

	@Column(name = "QT_CREDITO_CONCLUSAO")
	public Long getCreditosTrabConclusao() {
		return creditosTrabConclusao;
	}

	public void setCreditosTrabConclusao(Long creditosTrabConclusao) {
		this.creditosTrabConclusao = creditosTrabConclusao;
	}

	@Column(name = "QT_CREDITO_OUTRO")
	public Long getCreditosOutros() {
		return creditosOutros;
	}

	public void setCreditosOutros(Long creditosOutros) {
		this.creditosOutros = creditosOutros;
	}

	@Column(name="QT_CREDITO_CARGA_HORARIA",nullable=false)
	public Long getEquivalenciaCreditoCargaHoraria() {
		return equivalenciaCreditoCargaHoraria;
	}

	public void setEquivalenciaCreditoCargaHoraria(
			Long equivalenciaCreditoCargaHoraria) {
		this.equivalenciaCreditoCargaHoraria = equivalenciaCreditoCargaHoraria;
	}
	
	/**
	 * Calcula a carga horária do curso de acordo com os créditos da disciplina
	 * 
	 * @param creditosDisciplina
	 * @return
	 */
	@Transient
	public double getCargaHoraria(double creditosDisciplina){
		return equivalenciaCreditoCargaHoraria * creditosDisciplina;
	}

	
	@Column(name = "NM_CURSO")
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	@Column(name = "CD_CURSO_SNPG",columnDefinition="char")
	public String getCodigoSNPG() {
		return codigoSNPG;
	}

	public void setCodigoSNPG(String codigoSNPG) {
		this.codigoSNPG = codigoSNPG;
	}

	
	@Column(name = "CD_CURSO_PPG",columnDefinition="char")
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}	

	
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name = "ID_PROGRAMA")
	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	

	@Transient
	public String getNovoNome() {
		return novoNome;
	}

	public void setNovoNome(String novoNome) {
		this.novoNome = novoNome;
	}

	@Transient
	public Date getNovaDataInicioFuncionamento() {
		return novaDataInicioFuncionamento;
	}

	public void setNovaDataInicioFuncionamento(Date novaDataInicioFuncionamento) {
		this.novaDataInicioFuncionamento = novaDataInicioFuncionamento;
	}
	
	@Transient
	public Date getDataDesativacao() {
		return dataDesativacao;
	}

	public void setDataDesativacao(Date dataDesativacao) {
		this.dataDesativacao = dataDesativacao;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "curso")
	public Collection<DisciplinaCurso> getDisciplinasCurso() {
		return disciplinasCurso;
	}

	public void setDisciplinasCurso(Collection<DisciplinaCurso> disciplinasCurso) {
		this.disciplinasCurso = disciplinasCurso;
	}

	@Column(name="IN_TIPO_CURSO",columnDefinition="char")
	public String getTipoProg() {
		return tipoProg;
	}

	public void setTipoProg(String tipoProg) {
		this.tipoProg = tipoProg;
	}

	@Transient
	public String getDescricao(){
		if(this.getGrauAcademico() != null)
			return nome + " - " + this.getGrauAcademico().getDenominacao();

		return nome;
	}
	
	@Transient
	public String getNomeCodigo(){
		String descricao = nome;
		
		if (this.codigo != null)
			descricao += " ("+this.codigo+")";
		
		if (this.cursoConceito != null)
			descricao += " - Conceito: "+this.cursoConceito.getCsConceito();
		
		return descricao;
	}
	
	@Transient
	public long getCargaHoraria(){
		return equivalenciaCreditoCargaHoraria * getCreditos();
	}

	@Transient
	public int getCreditos() {
		return creditos;
	}

	public void setCreditos(int creditos) {
		this.creditos = creditos;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "curso")	
	public Collection<AreaConcentracaoProgramaCurso> getAreaConcentracaoProgramaCurso() {
		return areaConcentracaoProgramaCurso;
	}

	public void setAreaConcentracaoProgramaCurso(
			Collection<AreaConcentracaoProgramaCurso> areaConcentracaoProgramaCurso) {
		this.areaConcentracaoProgramaCurso = areaConcentracaoProgramaCurso;
	}

	@OneToMany(mappedBy = "curso", cascade=CascadeType.ALL)
	public Collection<Discente> getDiscentesCurso() {
		return discentesCurso;
	}

	public void setDiscentesCurso(Collection<Discente> discentesCurso) {
		this.discentesCurso = discentesCurso;
	}

	@Transient
	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	@Transient
	public boolean isExisteSolicitacao() {
		return existeSolicitacao;
	}

	public void setExisteSolicitacao(boolean existeSolicitacao) {
		this.existeSolicitacao = existeSolicitacao;
	}

	@ManyToOne(fetch = FetchType.EAGER,cascade = CascadeType.ALL)
    @JoinColumn(name="ID_CURSO_SITUACAO_ATUAL")
	public SituacaoCurso getSituacaoCurso() {
		return situacaoCurso;
	}

	public void setSituacaoCurso(SituacaoCurso situacaoCurso) {
		this.situacaoCurso = situacaoCurso;
	}
	
	/**
	 * Inidica se o curso está desativado.
	 * 
	 * @return
	 */
	@Transient
	public boolean isDesativado(){
		if(!ValidatorUtil.isEmpty(situacaoCurso) &&
			!ValidatorUtil.isEmpty(situacaoCurso.getTipoSituacao()) &&
			situacaoCurso.getTipoSituacao().getId() == TipoSituacao.DESATIVADO)
			return true;
		else
			return false;
	}
	
	/**
	 * Inidica se o curso está Em Funcionamento.
	 * 
	 * @return
	 */
	@Transient
	public boolean isEmDesativacao(){
		if(!ValidatorUtil.isEmpty(situacaoCurso) &&
			!ValidatorUtil.isEmpty(situacaoCurso.getTipoSituacao()) &&
			situacaoCurso.getTipoSituacao().getId() == TipoSituacao.EM_DESATIVACAO)
			return true;
		else
			return false;
	}
	
	/**
	 * Inidica se o curso está Em Funcionamento.
	 * 
	 * @return
	 */
	@Transient
	public boolean isEmFuncionamento(){
		if(!ValidatorUtil.isEmpty(situacaoCurso) &&
			!ValidatorUtil.isEmpty(situacaoCurso.getTipoSituacao()) &&
			situacaoCurso.getTipoSituacao().getId() == TipoSituacao.EM_FUNCIONAMENTO)
			return true;
		else
			return false;
	}
	
	/**
	 * Inidica se o curso está Em projeto.
	 * 
	 * @return
	 */
	@Transient
	public boolean isEmProjeto(){
		if(!ValidatorUtil.isEmpty(situacaoCurso) &&
			!ValidatorUtil.isEmpty(situacaoCurso.getTipoSituacao()) &&
			situacaoCurso.getTipoSituacao().getId() == TipoSituacao.PROJETO)
			return true;
		else
			return false;
	}

	@OneToMany(fetch=FetchType.LAZY, mappedBy="curso")
	@OrderBy(value="dataCadastro desc")
	public Collection<SituacaoCurso> getSituacoesCurso() {
		return situacoesCurso;
	}

	public void setSituacoesCurso(Collection<SituacaoCurso> situacoesCurso) {
		this.situacoesCurso = situacoesCurso;
	}	

	@Transient
	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof Curso){
			if(getId() != 0)
				return ((Curso)obj).getId() == getId();
			else
				return (nome.trim().equals(((Curso)obj).getNome().trim()) && getGrauAcademico().getId() == ((Curso)obj).getGrauAcademico().getId());
		}
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + getId());
		return result;
	}

	@Transient
	public int getCargaHorariaCalculada() {
		return cargaHorariaCalculada;
	}

	public void setCargaHorariaCalculada(int cargaHorariaCalculada) {
		this.cargaHorariaCalculada = cargaHorariaCalculada;
	}

	@Transient
	public TipoPrograma getTipoPrograma() {
		return tipoPrograma;
	}

	public void setTipoPrograma(TipoPrograma tipoPrograma) {
		this.tipoPrograma = tipoPrograma;
	}

	
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_FUNCIONAMENTO_PREVISTA")
	public Date getInicioFuncionamento() {
		return inicioFuncionamento;
	}

	public void setInicioFuncionamento(Date inicioFuncionamento) {
		this.inicioFuncionamento = inicioFuncionamento;
	}

	@Transient
	public Long getTotalBalancoAlunos() {
		return alunosAnoAnterior + qtMatriculas - getTotalSaidas();
	}
	
	@Transient
	public long getAlunosAnoAnterior() {
		return alunosAnoAnterior;
	}

	public void setAlunosAnoAnterior(long alunosAnoAnterior) {
		this.alunosAnoAnterior = alunosAnoAnterior;
	}

	@Transient
	public Long getTotalSaidas() {
		long retorno = 0;
		if( ! ValidatorUtil.isEmpty(hashQuantSituacoes)){
			for(Long chave : hashQuantSituacoes.get(TipoCodigoDiscenteSituacao.SAIDA.getId()).keySet()){
				retorno += hashQuantSituacoes.get(TipoCodigoDiscenteSituacao.SAIDA.getId()).get(chave);
			}
			//retorno += alunosSairamEntraram;
		}
		return retorno;
	}
	
	@Transient
	public SituacaoCurso getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoCurso situacao) {
		this.situacao = situacao;
	}

	@Transient
	public boolean isConsistente() {
		return isConsistente;
	}

	public void setConsistente(boolean isConsistente) {
		this.isConsistente = isConsistente;
	}

	@Column(name="dh_ultima_alteracao")
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Transient
	public HashMap<Character, HashMap<Long, Integer>> getHashQuantSituacoes() {
		return hashQuantSituacoes;
	}

	public void setHashQuantSituacoes(
			HashMap<Character, HashMap<Long, Integer>> hashQuantSituacoes) {
		this.hashQuantSituacoes = hashQuantSituacoes;
	}

	@Transient
	public long getQtMatriculas() {
		return qtMatriculas;
	}

	public void setQtMatriculas(long qtMatriculas) {
		this.qtMatriculas = qtMatriculas;
	}

	@Transient
	public HashMap<Character, HashMap<Long, String>> getHashDiscenteSitucaoCurso() {
		return hashDiscenteSitucaoCurso;
	}

	public void setHashDiscenteSitucaoCurso(
			HashMap<Character, HashMap<Long, String>> hashDiscenteSitucaoCurso) {
		this.hashDiscenteSitucaoCurso = hashDiscenteSitucaoCurso;
	}

	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="id_programa_modalidade")
	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	@Column(name="DT_RECOMENDACAO")
	public Date getDataRecomendacao() {
		return dataRecomendacao;
	}

	public void setDataRecomendacao(Date dataRecomendacao) {
		this.dataRecomendacao = dataRecomendacao;
	}

	@Transient
	public CursoConceito getCursoConceito() {
		return cursoConceito;
	}

	public void setCursoConceito(CursoConceito cursoConceito) {
		this.cursoConceito = cursoConceito;
	}

	@Transient
	public long getAlunosSairamEntraram() {
		return alunosSairamEntraram;
	}

	public void setAlunosSairamEntraram(long alunosSairamEntraram) {
		this.alunosSairamEntraram = alunosSairamEntraram;
	}

	@Column(name="id_documento")
	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	@Transient
	public Arquivo getArquivoDocumento() {
		return arquivoDocumento;
	}

	public void setArquivoDocumento(Arquivo arquivoDocumento) {
		this.arquivoDocumento = arquivoDocumento;
	}
	
	@Transient
	public PropostaProgramaAdapter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaProgramaAdapter proposta) {
		this.proposta = proposta;
	}

	@Transient
	public List<Portaria> getPortarias() {
		return portarias;
	}

	public void setPortarias(List<Portaria> portarias) {
		this.portarias = portarias;
	}

	@Transient
	public String getOrigemConceito() {
		return origemConceito;
	}

	public void setOrigemConceito(String origemConceito) {
		this.origemConceito = origemConceito;
	}

	@Column(name="id_prop_programa")
	public Long getIdProposta() {
		return idProposta;
	}

	public void setIdProposta(Long idProposta) {
		this.idProposta = idProposta;
	}

	@ManyToOne
	@JoinColumn(name="id_grau_academico")
	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}

	@Transient
	public String getCsConceito() {
		return csConceito;
	}

	public void setCsConceito(String csConceito) {
		this.csConceito = csConceito;
	}

	@Transient
	public Map<Integer, CursoConceito> getAnoConceito() {
		return anoConceito;
	}

	public void setAnoConceito(Map<Integer, CursoConceito> anoConceito) {
		this.anoConceito = anoConceito;
	}

	@Transient
	public String getNumeroProcessoSei() {
		return numeroProcessoSei;
	}

	public void setNumeroProcessoSei(String numeroProcessoSei) {
		this.numeroProcessoSei = numeroProcessoSei;
	}
	
	@Transient
	public List<String> getListaNumerosProcessoSei() {
		return listaNumerosProcessoSei;
	}

	public void setListaNumerosProcessoSei(List<String> listaNumerosProcessoSei) {
		this.listaNumerosProcessoSei = listaNumerosProcessoSei;
	}

	@Transient
	public Date getDataPublicacaoRecurso() {
		return dataPublicacaoRecurso;
	}

	public void setDataPublicacaoRecurso(Date dataPublicacaoRecurso) {
		this.dataPublicacaoRecurso = dataPublicacaoRecurso;
	}

	@Transient
	public List<DocumentoCursoPPG> getDocumentosCurso() {
		return documentosCurso;
	}

	public void setDocumentosCurso(List<DocumentoCursoPPG> documentosCurso) {
		this.documentosCurso = documentosCurso;
	}

	@Transient
	public List<DocumentoCursoPPG> getDocumentosRemovidos() {
		return documentosRemovidos;
	}

	public void setDocumentosRemovidos(List<DocumentoCursoPPG> documentosRemovidos) {
		this.documentosRemovidos = documentosRemovidos;
	}
	
}