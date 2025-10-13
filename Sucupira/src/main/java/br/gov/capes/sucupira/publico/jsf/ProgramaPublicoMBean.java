package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.RegiaoDao;
import br.gov.capes.corporativo.dao.UFDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;

/**
 * MBean responsável por cuidar da consulta pública dos dados cadastrais do
 * programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class ProgramaPublicoMBean extends BaseConsultaPublicaMBean<Programa> {

	/** Páginas */
	private final static String LISTAGEM = "/public/consultas/coleta/programa/listaPrograma";
	private final static String VIEW = "/public/consultas/coleta/programa/viewPrograma";
	private final static String VIEW_CURSOS_PROGRAMA = "/public/consultas/coleta/programa/quantitativoCursosPrograma";
	public final static String RELATORIOXLS = "xls";
	
	/** Checks usados no como filtro nas consultas */
	private boolean checkInstituicao, checkPrograma, checkSituacao;
	private boolean checkAreaConhecimento, checkAreaAvaliacao;
	private boolean checkConceito, checkRegiao, checkUf;
	private boolean checkModalidade, checkSomenteMinterDinter, checkSomenteProgramaEmRede;

	/** Variáveis usadas nos filtros da tela de consulta */
	private String conceitoCurso;
	private String nomePrograma;
	private long idUf, idRegiao, idSituacao, idModalidade;
	private AreaConhecimento areaConhecimento;
	private AreaAvaliacao areaAvaliacao;
	private List<String> conceitos;

	/** Variáveis passadas para a consulta de programas */
	private String nomeProgramaConsulta;
	private long idIesConsulta, idAreaConhecimentoConsulta, idAreaAvaliacaoConsulta;
	private long idRegiaoConsulta, idUfConsulta, idSituacaoConsulta, idModalidadeConsulta;
	private List<String> conceitosConsulta;

	/** Resultado da consulta */
	private List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino;
	
	private String tipoExibicaoRelatorio;
	
	private boolean exibirTipoRelatorio;
	
	/** Programas Minter/Dinter relacionados ao programa da view */
	private List<ProgramaMinterDinter> progsMinterDinter;

	/**
	 * Construtor padrão
	 */
	public ProgramaPublicoMBean() throws Exception {
		reset();
	}

	/**
	 * Método responsável por recuperar os filtros inseridos na tela inicial do portal público através de sessão
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	public void recuperarFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			HttpSession session = getCurrentSession();
			if (session.getAttribute("instituicaoEnsino") != null){
				Long idIesFiltro = (Long) session.getAttribute("instituicaoEnsino");
				if (idIesFiltro > 0){
					instituicaoEnsino = getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(idIesFiltro);
					atualizarProgramas(null);
					setCheckInstituicao(true);
				} else {
					setCheckInstituicao(false);
				}
			}
			if (session.getAttribute("programa") != null){
				Long idProgramaFiltro = (Long) session.getAttribute("programa");
				if (idProgramaFiltro > 0){
					programa = (Programa) getDao(ProgramaDao.class).findById(idProgramaFiltro);
					nomePrograma = programa.getNome();
					setCheckPrograma(true);
				} else {
					setCheckPrograma(false);
				}
			}
			
			if(ValidatorUtil.isNotEmpty(instituicaoEnsino) || ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}
	
	public void reset() throws Exception {
		resetCamposBase();
		setExibeAno(false);

		obj = null;

		conceitos = new ArrayList<String>();
		nomePrograma = "";
		idRegiao = idUf = 0;

		areaAvaliacao = new AreaAvaliacao();
		areaConhecimento = new AreaConhecimento();

		checkInstituicao = checkPrograma = checkRegiao = checkUf = checkConceito = checkAreaConhecimento = checkAreaAvaliacao = false;
		exibirTipoRelatorio = true;
	    tipoExibicaoRelatorio = "html";
	}

	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();

		if (checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino Superior", lista);
		if (checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		if (checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
		if (checkAreaConhecimento)
			ValidatorUtil.validateRequiredFiltroBusca(areaConhecimento, "Área Básica", lista);
		if (checkRegiao)
			ValidatorUtil.validateRequiredFiltroBusca(idRegiao, "Região", lista);
		if (checkUf)
			ValidatorUtil.validateRequiredFiltroBusca(idUf, "UF", lista);
		if (checkConceito)
			ValidatorUtil.validateRequiredFiltroBusca(conceitos, "Nota do Curso", lista);
		if (checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação do Programa", lista);
		if (checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(idModalidade, "Modalidade", lista);

		if(!lista.isEmpty())
			addMensagensAjax(lista, null);

		return lista.isEmpty();
	}

	public void consultar() throws Exception {

		programasInstituicaoEnsino = new ArrayList<ProgramaInstituicaoEnsino>();
		
		if (!validate())
			return;

		updateVariaveisConsulta();
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
		
		if (programasInstituicaoEnsino.isEmpty()) 
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	/**
	 * Atualiza as variáveis para consulta, com base nos filtros
	 */
	private void updateVariaveisConsulta() {
		idIesConsulta = idRegiaoConsulta = idUfConsulta = idSituacaoConsulta = idAreaAvaliacaoConsulta = idAreaConhecimentoConsulta = idModalidadeConsulta = 0;
		nomeProgramaConsulta = "";
		conceitosConsulta = null;

		if (checkInstituicao)
			idIesConsulta = instituicaoEnsino.getId();
		if (checkPrograma)
			nomeProgramaConsulta = nomePrograma;
		if (checkSituacao)
			idSituacaoConsulta = idSituacao;
		if (checkRegiao)
			idRegiaoConsulta = idRegiao;
		if (checkUf)
			idUfConsulta = idUf;
		if (checkAreaAvaliacao)
			idAreaAvaliacaoConsulta = areaAvaliacao.getId();
		if (checkAreaConhecimento)
			idAreaConhecimentoConsulta = areaConhecimento.getId();
		if (checkConceito)
			conceitosConsulta = new ArrayList<String>(conceitos);
		if (checkModalidade)
			idModalidadeConsulta = idModalidade;
	}

	@Override
	public void carregarDadosListagem() throws Exception {

		programasInstituicaoEnsino = getDao(ProgramaInstituicaoEnsinoDao.class).findGeral(	nomeProgramaConsulta,
																							idIesConsulta, 
																							idAreaConhecimentoConsulta, 
																							idAreaAvaliacaoConsulta, 
																							conceitosConsulta,
																							idSituacaoConsulta, 
																							idModalidadeConsulta, 
																							checkSomenteProgramaEmRede, 
																							checkSomenteMinterDinter, 
																							idRegiaoConsulta, 
																							idUfConsulta,
																							false,
																							false,
																							getPaginacao());
		
		if(ValidatorUtil.isNotEmpty(programasInstituicaoEnsino)){
			List<Long> idsPrograma = SucupiraUtil.getIdsObjetos(programasInstituicaoEnsino, "programa.id");
			Map<Programa, List<Curso>> mapaProgramaCurso = getDao(CursoDao.class).findCursoComConceitoByPrograma(idsPrograma);
			for(ProgramaInstituicaoEnsino pies : programasInstituicaoEnsino){
				pies.getPrograma().setCursos(mapaProgramaCurso.get(pies.getPrograma()));
			}
		}
	}

	public String visualizar() throws ContentNotFoundException, ConfiguracaoAmbienteException, SQLException, DAOException {
		long idPrograma = getParameterLong("id_programa");
		
		if (idPrograma == 0 && ValidatorUtil.isNotEmpty(getParameter("cd_programa"))){
			String cdPrograma = getParameter("cd_programa");
			Programa programa = getDao(ProgramaDao.class).findByCodigo(cdPrograma);
			if (ValidatorUtil.isNotEmpty(programa))
				idPrograma = programa.getId();
		}
		
		getGenericDao().checkExitencia(Programa.class, idPrograma);

		obj = getDao(ProgramaDao.class).findDetalhamentoById(idPrograma);
		obj.setDataRecomendacao(getDao(ProgramaDao.class).findDataRecomendacao(idPrograma));
		obj.setHistoricoTipoRegimeLetivo(getDao(ProgramaTipoRegimeLetivoDao.class).findByPrograma(idPrograma));
		obj.setAreasConcentracaoPrograma(getDao(AreaConcentracaoProgramaDao.class).findByPrograma(idPrograma));
		obj.setCursos(getDao(CursoDao.class).findByProgramaProjetado(idPrograma));
		obj.setProgramasInstituicaoEnsino(getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaPublico(idPrograma));
		
		long idIes = 0;
		for (ProgramaInstituicaoEnsino progIes : obj.getProgramasInstituicaoEnsino()) {
			if (progIes.getPrincipal())
				idIes = progIes.getInstituicaoEnsino().getId();
		}
		obj.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(idPrograma, idIes));
		
		progsMinterDinter = getDao(ProgramaMinterDinterDao.class).findByPrograma(idPrograma, null);

		HashMap<Long, ArrayList<Portaria>> portarias = getDao(PortariaDao.class).findByCurso(SucupiraUtil.getIdsObjetos(obj.getCursos()));
		for (Curso c : obj.getCursos()) {
			c.setPortarias(portarias.get(c.getId()));
			
			if(ValidatorUtil.isNotEmpty(c.getIdProposta())) {
					c.setDataPublicacaoRecurso(getDao(CursoDao.class).findDataPublicacaoRecursoByIdPropostaPrograma(c.getIdProposta()));
					c.setNumeroProcessoSei(getDao(CursoDao.class).findNumeroSEIRecursoByIdPropostaPrograma(c.getIdProposta()));
			}
		}
		
		return null;
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	public void gerarXLS() throws IOException {
		
		programasInstituicaoEnsino = new ArrayList<ProgramaInstituicaoEnsino>();
		
		if (!validate())
			return;

		updateVariaveisConsulta();
		
		programasInstituicaoEnsino = getDao(ProgramaInstituicaoEnsinoDao.class).findGeral(nomeProgramaConsulta,
				idIesConsulta, 
				idAreaConhecimentoConsulta, 
				idAreaAvaliacaoConsulta, 
				conceitosConsulta,
				idSituacaoConsulta, 
				idModalidadeConsulta, 
				checkSomenteProgramaEmRede, 
				checkSomenteMinterDinter, 
				idRegiaoConsulta, 
				idUfConsulta,
				false,
				false,
				null);

		if(ValidatorUtil.isNotEmpty(programasInstituicaoEnsino)){
			List<Long> idsPrograma = SucupiraUtil.getIdsObjetos(programasInstituicaoEnsino, "programa.id");
			Map<Programa, List<Curso>> mapaProgramaCurso = getDao(CursoDao.class).findCursoComConceitoByPrograma(idsPrograma);
			for(ProgramaInstituicaoEnsino pies : programasInstituicaoEnsino)
				pies.getPrograma().setCursos(mapaProgramaCurso.get(pies.getPrograma()));
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Código", "Programa", "Instituição de Ensino",  "Área de Avaliação", "Área Básica", "Situação", "Modalidade",
								 "ME", "DO", "MP", "DP"});
		
		for(ProgramaInstituicaoEnsino pr: programasInstituicaoEnsino){
			linhas.add(new String[]{ 	pr.getPrograma().getCodigo(), 
										pr.getPrograma().getNome(), 
										pr.getInstituicaoEnsino().getNmPessoa(),
										pr.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome(),
										pr.getPrograma().getAreaConhecimento().getNome(),
										pr.getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao(),
										pr.getPrograma().getModalidade().getNome(),
										pr.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado()?"-":pr.getPrograma().getCsConceitoMestradoAcademico(),
										pr.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado()?"-":pr.getPrograma().getCsConceitoDoutorado(),
										pr.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado()?"-":pr.getPrograma().getCsConceitoMestradoProfissional(),
										pr.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado()?"-":pr.getPrograma().getCsConceitoDoutoradoProfissional()
			} );
		}
			
		SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Busca o ultimo CTC da proposta do curso
	 * @param curso
	 * @return
	 */
	public String buscaUltimoCTC(Curso curso){
		String ctc = getDao(CursoDao.class).findUltimoCTC(curso.getId());
		return ValidatorUtil.isEmpty(ctc) ? "-" : ctc;
	}
	
	/**
	 * Adiciona um conceito a lista do filtro
	 * 
	 */
	public void adicionarConceito(AjaxBehaviorEvent e) {

		boolean existe = false;
		for (String c : conceitos) {
			if (c.equals(conceitoCurso)) {
				existe = true;
				break;
			}
		}

		if (!existe)
			conceitos.add(conceitoCurso);

		checkConceito = true;
		conceitoCurso = "1";
	}

	public String entrarQuantitativoCursosProgramas() {
		return redirect(VIEW_CURSOS_PROGRAMA);
	}

	/**
	 * Remove um conceito da lista do filtro
	 * 
	 * @param valorConceito
	 */
	public void removerConceito(String valorConceito) {
		for (String c : conceitos) {
			if (c.equals(valorConceito)) {
				conceitos.remove(c);
				break;
			}
		}
	}

	/**
	 * Altera a região
	 * 
	 * @param e
	 */
	public void selecionarRegiao(AjaxBehaviorEvent e) {
		checkUf = false;
		idUf = 0;
	}

	/**
	 * Retorna os valores possíveis para conceito do programa
	 * 
	 * @return
	 */
	public List<SelectItem> getComboCursoConceito() {
		return CursoConceito.getAllComboCursoConceito();
	}

	/**
	 * Combobox de Região
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getComboRegiao() throws Exception {
		return toSelectItens(getDao(RegiaoDao.class).findAllProjetado(), "id", "nmRegiao");
	}

	/**
	 * Combobox de Uf
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getComboUf() throws Exception {
		return toSelectItens(getDao(UFDao.class).findAllProjetada(idRegiao), "id", "nmUf");
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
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

	public boolean isCheckConceito() {
		return checkConceito;
	}

	public void setCheckConceito(boolean checkConceito) {
		this.checkConceito = checkConceito;
	}

	public boolean isCheckRegiao() {
		return checkRegiao;
	}

	public void setCheckRegiao(boolean checkRegiao) {
		this.checkRegiao = checkRegiao;
	}

	public boolean isCheckUf() {
		return checkUf;
	}

	public void setCheckUf(boolean checkUf) {
		this.checkUf = checkUf;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public long getIdUf() {
		return idUf;
	}

	public void setIdUf(long idUf) {
		this.idUf = idUf;
	}

	public long getIdRegiao() {
		return idRegiao;
	}

	public void setIdRegiao(long idRegiao) {
		this.idRegiao = idRegiao;
	}

	public List<String> getConceitos() {
		return conceitos;
	}

	public void setConceitos(List<String> conceitos) {
		this.conceitos = conceitos;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasInstituicaoEnsino() {
		return programasInstituicaoEnsino;
	}

	public void setProgramasInstituicaoEnsino(List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino) {
		this.programasInstituicaoEnsino = programasInstituicaoEnsino;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}

	public boolean isCheckSomenteMinterDinter() {
		return checkSomenteMinterDinter;
	}

	public void setCheckSomenteMinterDinter(boolean checkSomenteMinterDinter) {
		this.checkSomenteMinterDinter = checkSomenteMinterDinter;
	}

	public boolean isCheckSomenteProgramaEmRede() {
		return checkSomenteProgramaEmRede;
	}

	public void setCheckSomenteProgramaEmRede(boolean checkSomenteProgramaEmRede) {
		this.checkSomenteProgramaEmRede = checkSomenteProgramaEmRede;
	}

	public List<ProgramaMinterDinter> getProgsMinterDinter() {
		return progsMinterDinter;
	}

	public void setProgsMinterDinter(List<ProgramaMinterDinter> progsMinterDinter) {
		this.progsMinterDinter = progsMinterDinter;
	}
	
	public Date getDataPrevista() {
		if (obj.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.PROJETO) {
			return getDao(SolicitacaoCoordenadorDao.class).findDataDeInicioPrevistaDoPrograma(obj.getId());
		}
		return null;
	}
}
