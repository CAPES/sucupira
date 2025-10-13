package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.TipoSituacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar as operações que envolvem o relatório de coordenador de programa
 * 
 * @author Anelisa Diógenes 
 */

@Named("relatorioCoordenadorProgramaMBean")
@SessionScoped
public class RelatorioCoordenadorProgramaMBean extends SucupiraMBean<RelatorioCoordenadorProgramaMBean>{
	
	public final static String TRANSACAO = "gestaoppg_consultas_relatorioCoordenadorPrograma";
	public final static String FORM = "/coleta_online/relatorios/relatorioCoordenadorPrograma/formBuscaRelatorioCoordenadorPrograma";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioCoordenadorPrograma/relatorioCoordenadorPrograma";
	
	/** Atributos de auxílio nas consultas */
	private boolean checkCoordenador, checkInstituicao, checkPrograma, checkVigencia;
	private boolean checkPeriodo, checkAreaAvaliacao, checkConceito, checkModalidade, checkSituacaoPrograma;
	
	/** Indica o período final e inicial da vingência */
	private Date dataInicialVigencia, dataFinalVigencia;
	
	/** Representa a Instituição de Ensino vinculada ao coordenador */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o programa de pós-graduação vinculada ao coordenador */
	private Programa programa;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** HashMap com as Instituições de Ensino associadas ao coordenador de programa */
	private LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> iesCoordenadorPrograma;
	
	/** Representa o nome do coordenador de programa */
	private String nomeCoordenador;
	
	/** Representa um mapa com de emails associado ao coordenador de programa */
	private Map<Long, String> mapEmail;
	
	private Map<Long, List<Curso>> mapProgramaCurso;
	
	/** Filtro de Área de Avalição */
	private AreaAvaliacao areaAvaliacao;
	
	/** Representa o identificador da área de avaliação e o identificador de Modalidade */
	private long idAreaAvaliacao, idModalidade, idTipoSituacao;
	
	/** Representa uma lista com as áreas de avaliação selecionadas */
	private TreeSet<AreaAvaliacao> areasAvaliacaoSelecionadas;
	
	private TreeSet<TipoSituacao> tipoSituacaoSelecionados;
	
	/** Representa uma lista de conceitos de curso selecionados */
	private TreeSet<String> conceitosSelecionados;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/** Indica o conceito de curso */
	private String conceitoCurso;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		checkCoordenador = false;
		checkInstituicao = false;
		checkPrograma = false;
		checkVigencia = false;
		checkPeriodo = false;
		checkAreaAvaliacao = false;
		checkConceito = false;
		checkModalidade = false;
		checkSituacaoPrograma = false;
		
		dataFinalVigencia = null;
		dataInicialVigencia = null;
		
		conceitoCurso = "1";
		idAreaAvaliacao  = idTipoSituacao = idModalidade = 0;
		nomeCoordenador = null;
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		
		tipoSituacaoSelecionados = new TreeSet<>();
		areasAvaliacaoSelecionadas = new TreeSet<>();
		conceitosSelecionados = new TreeSet<>();
		iesCoordenadorPrograma = new LinkedHashMap<>();
		tipoExibicaoRelatorio = "html";
	}
	
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		if(getUsuarioLogado().getCoordenadorArea() != null) {
			checkAreaAvaliacao = true;
			checkVigencia = false;			
			areasAvaliacaoSelecionadas.addAll(getUsuarioLogado().getCoordenadorArea().getAreas());			
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(idModalidade, "Modalidade", lista);

		if(checkCoordenador)
			ValidatorUtil.validateRequiredFiltroBusca(nomeCoordenador, "Nome do Coordenador", lista);
		
		if(checkConceito)
			ValidatorUtil.validateRequiredFiltroBusca(conceitosSelecionados, "Nota do Curso", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicialVigencia, dataFinalVigencia, "Período de Vigência", lista);
			if(dataInicialVigencia != null && dataFinalVigencia != null){
				ValidatorUtil.validaOrdemTemporalDatas(dataInicialVigencia, dataFinalVigencia, true, "Período de Vigência", lista);
			}
		}
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areasAvaliacaoSelecionadas, "Área de Avaliação", lista);
		}
		if(checkSituacaoPrograma){
			
		}

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Realiza a consulta de coordenado de programa 
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 */
	public String consultar() throws DAOException, IOException{
		checkTransacao(TRANSACAO);
		
		if(!valitate()){
			return null;
		}
		
		iesCoordenadorPrograma = getDao(CoordenadorProgramaDao.class).findCoordenadorPrograma(
				checkPrograma ? programa.getId() : 0, 
				checkInstituicao ? instituicaoEnsino.getId() : 0, 
				checkCoordenador ? nomeCoordenador : null, 
				checkPeriodo ? dataInicialVigencia : null, 
				checkPeriodo ? dataFinalVigencia : null, 
				checkConceito ? conceitosSelecionados : null,
				checkAreaAvaliacao ? areasAvaliacaoSelecionadas : null, 
				checkModalidade ? idModalidade : 0,
				checkVigencia,
				checkSituacaoPrograma ? tipoSituacaoSelecionados : null
		);
		
		preencherMapas(iesCoordenadorPrograma);
		
		if(ValidatorUtil.isEmpty(iesCoordenadorPrograma)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls")){
			return gerarXLS(iesCoordenadorPrograma);
		}
		
		return redirect(RELATORIO);
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * @param iesCoordenadorPrograma 
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS(LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> iesCoordenadorPrograma) throws IOException {

		List<String[]> linhas = new ArrayList<>();
		
		List<String> head = new ArrayList<>();
		CollectionUtil.addAll(head, "Sigla IES", "Instituição de Ensino","Código Programa", "Programa","Modalidade" ,"Situação do Programa", "Área Básica" ,"Área de Avaliação");
		if(getUsuarioLogado().getCoordenadorArea() == null){
			head.add("Identificador");
		}
		CollectionUtil.addAll(head, "Coordenador", "Gênero","Bolsa de Produtividade e Pesquisa", "E-mail do Coordenador","E-mail do Programa", "Início", "Fim", "ME", "DO", "MP");
		
		linhas.add(head.toArray(new String[]{}));
		
		for (InstituicaoEnsino ies : iesCoordenadorPrograma.keySet()){
		
			for(Programa programa : iesCoordenadorPrograma.get(ies).keySet()){
			
				for(CoordenadorPrograma cp : iesCoordenadorPrograma.get(ies).get(programa)){

					PessoaFisica pf = cp.getPessoaFisica();
					
					if(getUsuarioLogado().getCoordenadorArea() == null){
						linhas.add(new String[]{
								ies.getSgInstituicaoEnsino(), 
								ies.getNmPessoa(),
								programa.getCodigo(), 
								programa.getNome(), 
								programa.getModalidade().getNome(), 
								programa.getSituacaoPrograma().getTipoSituacao().getDenominacao(),
								programa.getAreaConhecimento().getNome(), 
								programa.getAreaConhecimento().getAreaAvaliacao().getNome(),
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : cp.getPessoaFisica().getDsIdentificadorRegistradoFormatado(),
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : pf.getNmPessoa(),
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : pf.getTpGenero(),
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : cp.getSicaBolsaPessoa().getSicaBolsa().getCategoria(),
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : mapEmail.get(pf.getId()),
								programa.getCorreioEletronico() != null? programa.getCorreioEletronico(): " ",
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : StringUtil.formataData(cp.getInicioVigencia()),
								cp.getFimVigencia() != null && cp.getFimVigencia().before(new Date()) ? "-" : StringUtil.formataData(cp.getFimVigencia()),
								getConceito(programa.getId(), GrauAcademico.MESTRADO_ACADEMICO),
								getConceito(programa.getId(), GrauAcademico.DOUTORADO),
								getConceito(programa.getId(), GrauAcademico.MESTRADO_PROFISSIONAL)
						});
					}else{
						linhas.add(new String[]{
								ies.getSgInstituicaoEnsino(), 
								ies.getNmPessoa(),
								programa.getCodigo(), 
								programa.getNome(), 
								programa.getModalidade().getNome(),
								programa.getSituacaoPrograma().getTipoSituacao().getDenominacao(),
								programa.getAreaConhecimento().getNome(), 
								programa.getAreaConhecimento().getAreaAvaliacao().getNome(),
								pf.getNmPessoa(), 
								pf.getTpGenero(), 
								cp.getSicaBolsaPessoa().getSicaBolsa().getCategoria(),
								mapEmail.get(pf.getId()),
								programa.getCorreioEletronico() != null? programa.getCorreioEletronico(): " ",
								StringUtil.formataData(cp.getInicioVigencia()), 
								cp.getFimVigencia() != null ? StringUtil.formataData(cp.getFimVigencia()) : "-",
								getConceito(programa.getId(), GrauAcademico.MESTRADO_ACADEMICO),
								getConceito(programa.getId(), GrauAcademico.DOUTORADO),
								getConceito(programa.getId(), GrauAcademico.MESTRADO_PROFISSIONAL)
						});
					}
					
				}
				
			}
			
		}
		
		realizarDownloadArquivo(XlsUtil.gerarXLSFile(linhas), "xlsx", "relatorio_coordenador");
		
		return null; 
	}

	public String getConceitoMestradoAcademico(long idPrograma) {
		return getConceito(idPrograma, GrauAcademico.MESTRADO_ACADEMICO);
	}
	
	public String getConceitoMestradoProfissional(long idPrograma) {
		return getConceito(idPrograma, GrauAcademico.MESTRADO_PROFISSIONAL);
	}
	
	public String getConceitoDoutorado(long idPrograma) {
		return getConceito(idPrograma, GrauAcademico.DOUTORADO);
	}
	
	/**
	 * Busca o conceito de um programa em um determinado grau academico
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public String getConceito(long idPrograma, long idGrauAcademico) {
		List<Curso> cursos = mapProgramaCurso.get(idPrograma);
		if(ValidatorUtil.isNotEmpty(cursos)){
			for(Curso c : cursos){
				if(c.getGrauAcademico().getId() == idGrauAcademico){
					return c.getCsConceito();
				}
			}
		}
		return "";
	}

	/**
	 * 
	 */
	private void preencherMapas(LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> iesCoordenadorPrograma) {
		List<Long> idsPessoaCoordenador = new ArrayList<>();
		List<Long> idPrograma = new ArrayList<>();
		List<Programa> idsPrograma = new ArrayList<>();
		
		for (InstituicaoEnsino ies : iesCoordenadorPrograma.keySet()){
			for(Programa programa : iesCoordenadorPrograma.get(ies).keySet()){
				idsPrograma.add(programa);
				for(CoordenadorPrograma coordenador : iesCoordenadorPrograma.get(ies).get(programa)){
					idsPessoaCoordenador.add(coordenador.getPessoaFisica().getId());
				}
			}
		}
		
		mapEmail = new HashMap<Long, String>();
		if(!idsPessoaCoordenador.isEmpty()){
			mapEmail.putAll(getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsPessoaCoordenador, TipoFinalidadeEndereco.CONTATO));
		}		
		
		mapProgramaCurso = new HashMap<>();
		if(!idsPrograma.isEmpty()){
			mapProgramaCurso.putAll(getDao(CursoDao.class).buscarCursosConceitoByPrograma(idsPrograma));
		}
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkTransacao(TRANSACAO);
		
		checkInstituicao = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public void adicionarTipoSituacao() throws DAOException{
		if(idTipoSituacao > 0){
			tipoSituacaoSelecionados.add(getDao(TipoSituacaoDao.class).findProjetadoById(idTipoSituacao));
			checkSituacaoPrograma = true;
		}
		
		idTipoSituacao = 0;
	}
	
	/**
	 * Remove um tipo de situaçào de programa da lista dos selecionados
	 * @param tipo
	 */
	public void removerTipoSituacao(TipoSituacao tipo){
		tipoSituacaoSelecionados.remove(tipo);
		if(tipoSituacaoSelecionados.isEmpty()){
			checkSituacaoPrograma = false;
		}
	}
	
	/**
	 * Responsável por adicionar uma área como filtro
	 * @param e
	 * @throws DAOException
	 */
	public void adicionarArea() throws DAOException{
		if(idAreaAvaliacao > 0){
			areasAvaliacaoSelecionadas.add(getDao(AreaAvaliacaoDao.class).findProjetadoById(idAreaAvaliacao));
			checkAreaAvaliacao = true;
		}
		
		idAreaAvaliacao = 0;
	}
	
	/**
	 * Responsável por remover uma área da lista dos filtros
	 * @param area
	 */
	public void removerArea(AreaAvaliacao area){
		areasAvaliacaoSelecionadas.remove(area);
		if(areasAvaliacaoSelecionadas.isEmpty()){
			checkAreaAvaliacao = false;
		}
	}
	
	/**
	 * Adiciona um conceito a lista do filtro
	 */
	public void adicionarConceito(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(conceitoCurso, "Nota do Curso", lista);
		
		if(lista.isEmpty()){
			for (String c : conceitosSelecionados){
				if (c.equals(conceitoCurso)){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Nota do Curso");
					break;
				}
			}
		}
		
		if(lista.isEmpty()){
			conceitosSelecionados.add(conceitoCurso);
			checkConceito = true;
			conceitoCurso = "1";
		}
		
		addMensagens(lista);
	}
	
	/**
	 * Remove um conceito da lista do filtro
	 * 
	 * @param valorConceito
	 */
	public void removerConceito(String valorConceito){
		for (String c : conceitosSelecionados){
			if (c.equals(valorConceito)){
				conceitosSelecionados.remove(c);
				break;
			}
		}
	}
	
	public String getEmailCoordenador(long idPessoaCoordenador){
		if(mapEmail != null){
			return mapEmail.get(idPessoaCoordenador);
		}
		return null;
	}
	
	public boolean isDisabledTipo() {
		return getUsuarioLogado().getCoordenadorArea() != null;
	}
	
	public Date getDataInicialVigencia() {
		return dataInicialVigencia;
	}

	public void setDataInicialVigencia(Date dataInicialVigencia) {
		this.dataInicialVigencia = dataInicialVigencia;
	}

	public Date getDataFinalVigencia() {
		return dataFinalVigencia;
	}

	public void setDataFinalVigencia(Date dataFinalVigencia) {
		this.dataFinalVigencia = dataFinalVigencia;
	}

	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}

	public boolean isCheckCoordenador() {
		return checkCoordenador;
	}

	public void setCheckCoordenador(boolean checkCoordenador) {
		this.checkCoordenador = checkCoordenador;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isCheckVigencia() {
		return checkVigencia;
	}

	public void setCheckVigencia(boolean checkVigencia) {
		this.checkVigencia = checkVigencia;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public boolean isCheckConceito() {
		return checkConceito;
	}

	public void setCheckConceito(boolean checkConceito) {
		this.checkConceito = checkConceito;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}

	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> getIesCoordenadorPrograma() {
		return iesCoordenadorPrograma;
	}

	public void setIesCoordenadorPrograma(LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<CoordenadorPrograma>>> iesCoordenadorPrograma) {
		this.iesCoordenadorPrograma = iesCoordenadorPrograma;
	}

	public boolean isCheckSituacaoPrograma() {
		return checkSituacaoPrograma;
	}

	public void setCheckSituacaoPrograma(boolean checkSituacaoPrograma) {
		this.checkSituacaoPrograma = checkSituacaoPrograma;
	}

	public long getIdTipoSituacao() {
		return idTipoSituacao;
	}

	public void setIdTipoSituacao(long idTipoSituacao) {
		this.idTipoSituacao = idTipoSituacao;
	}

	public TreeSet<AreaAvaliacao> getAreasAvaliacaoSelecionadas() {
		return areasAvaliacaoSelecionadas;
	}

	public void setAreasAvaliacaoSelecionadas(TreeSet<AreaAvaliacao> areasAvaliacaoSelecionadas) {
		this.areasAvaliacaoSelecionadas = areasAvaliacaoSelecionadas;
	}

	public TreeSet<TipoSituacao> getTipoSituacaoSelecionados() {
		return tipoSituacaoSelecionados;
	}

	public void setTipoSituacaoSelecionados(TreeSet<TipoSituacao> tipoSituacaoSelecionados) {
		this.tipoSituacaoSelecionados = tipoSituacaoSelecionados;
	}

	public TreeSet<String> getConceitosSelecionados() {
		return conceitosSelecionados;
	}

	public void setConceitosSelecionados(TreeSet<String> conceitosSelecionados) {
		this.conceitosSelecionados = conceitosSelecionados;
	}

}
