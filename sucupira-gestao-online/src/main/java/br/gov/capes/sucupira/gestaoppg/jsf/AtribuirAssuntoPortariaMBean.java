package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.DetalhePortariaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorPortaria;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.DetalhePortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.AssuntoNormativo;
import br.gov.capes.sucupira.gestaoppg.dominio.DetalhePortaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoAssuntoNormativo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Classe responsável pela atribuição de portarias aos Programas e Cursos
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class AtribuirAssuntoPortariaMBean extends SucupiraMBean<Portaria>{

	public final static String FORM_DADOS_GERAIS = "/gestaoppg/atribuirAssuntoPortaria/forms/formDadosDaPortaria";
	public final static String FORM_ENVOLVIDOS = "/gestaoppg/atribuirAssuntoPortaria/forms/formEnvolvidos";
	public final static String RESUMO = "/gestaoppg/atribuirAssuntoPortaria/forms/formResumoInformacoes";
	private final static String LISTAGEM = "/gestaoppg/atribuirAssuntoPortaria/listaPortaria";

	private final static String TRANSACAO = "gestaoppg.portariasMec.gerenciar";
	
	/** Vai realizar as operações de persistência referentes a Portaria */
	@EJB
	private IProcessadorPortaria processador;
	
	@Inject
	private PortariaMBean portariaMBean;
	
	/** Indica o arquivo anexado */
	private UploadedFile anexo;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Checks usados no filtro do cadastro das portarias */
	private boolean checkInstituicao;
	private boolean checkPrograma;
	private boolean checkNivel;
	private boolean checkEtapaCTC;
	private boolean checkAreaConhecimento;
	private boolean checkAreaAvaliacao;
	private boolean checkConceitoCurso;
	private boolean checkSituacao;
	private boolean checkModalidade;
	private boolean checkSomenteProgramasMinterDinter;
	private boolean checkApenasProgramaEmRede;
	
	/** Variáveis usadas na nos filtros da listagem interna do cadastro da portaria */
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	private long idNivel;
	private Long etapaCTC;
	private List<SelectItem> programas;
	private AreaConhecimento areaConhecimento;
	private AreaAvaliacao areaAvaliacao;
	private long idSituacaoPrograma, idModalidade;
	private String conceitoCurso;
	private Set<String> conceitosSelecionados;
	private Set<Programa> programasSelecionados;
	
	/** Variáveis usadas na consulta interna do cadastro da portaria */
	private long idIesConsulta;
	private long idNivelConsulta;
	private long idEtapaCTC;
	private long idAreaBasica;
	private long idAreaAvaliacao;
	private long situacaoPrograma;
	
	/** Lista de retorno da consulta de cursos no cadastro */
	private List<Curso> cursos;
	
	/** Lista de detalhes que foram removidos */
	private List<DetalhePortaria> detalhesRemovidos;
	
	/** Indica quais abas já estão habilitadas para inserção de dados */
	private Map<Integer, Boolean> abasHabilitadas;
	
	/** Indica as abas numericamente e seus respectivos destinos */
	private Map<Integer, String> mapAbas;
	
	public AtribuirAssuntoPortariaMBean(){
		init();
	}

	private void init() {
		obj = new Portaria();
		
		mapAbas = new HashMap<Integer, String>();
		mapAbas.put(1, FORM_DADOS_GERAIS);
		mapAbas.put(2, FORM_ENVOLVIDOS);
		mapAbas.put(3, RESUMO);
		mapAbas.put(4, LISTAGEM);
	}
	
	/**
	 * Reseta os dados da listagem dos cursos
	 */
	private void resetDadosListagem() {
		checkInstituicao = 
		checkPrograma = 
		checkNivel = 
		checkEtapaCTC =
		checkAreaConhecimento =
		checkAreaAvaliacao =
		checkConceitoCurso =
		checkSituacao =
		checkModalidade = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		idNivel = 0;
		etapaCTC = 0L;
		
		areaConhecimento = new AreaConhecimento();
		areaAvaliacao = new AreaAvaliacao();
		idSituacaoPrograma = 0;
		idModalidade = 0;
		conceitoCurso = "1";
		conceitosSelecionados = new TreeSet<>();
		programasSelecionados = new TreeSet<>();
		
		cursos = new ArrayList<Curso>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(FORM_ENVOLVIDOS);
	}
	
	/**
	 * Ponto de entrada para cadastrar uma portaria
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		
		resetDadosListagem();
		
		obj = new Portaria();
		obj.setDetalhes(new ArrayList<DetalhePortaria>());
		obj.setAssuntoNormativo(new AssuntoNormativo());
		obj.setTipoAssuntoNormativo(new TipoAssuntoNormativo());
		
		int i = 0;
		abasHabilitadas = new HashMap<Integer, Boolean>();
		while(i < mapAbas.size())
			abasHabilitadas.put(++i, i==1);
		
		return mapAbas.get(1);
	}
	
	/**
	 * Adiciona um conceito a lista dos selecionados
	 */
	public void adicionarConceito(AjaxBehaviorEvent e) {
		conceitosSelecionados.add(conceitoCurso);
		checkConceitoCurso = true;
		conceitoCurso = "1";
	}
	
	/**
	 * Remove um conceito da lista dos selecionados
	 * @param valorConceito
	 */
	public void removerConceito(String valorConceito) {
		conceitosSelecionados.remove(valorConceito);
	}
	
	/**
	 * Adiciona um programa a lista dos selecionados
	 */
	public void adicionarPrograma(AjaxBehaviorEvent e) {
		if(ValidatorUtil.isNotEmpty(programa)){
			if(ValidatorUtil.isEmpty(programa.getNome())|| ValidatorUtil.isEmpty(programa.getCodigo()))
				programa = getGenericDao().findByPrimaryKey(programa);

			checkPrograma = true;
			
			if(!programasSelecionados.contains(programa)){
				programasSelecionados.add(programa);
			}
			programa = new Programa();
		}
	}
	
	/**
	 * Remove um programa da lista dos selecionados
	 * @param valorConceito
	 */
	public void removerPrograma(Programa p) {
		programasSelecionados.remove(p);
	}
	
	/**
	 * Responsável por cadastrar e alterar uma portaria
	 * @return
	 * @throws DAOException
	 * @throws ArqException
	 */
	public boolean cadastrar(int nrAbaAtual) throws DAOException, ArqException{
		checkTransacao(TRANSACAO);
		
		boolean sucesso = false;
		try{
			ListaMensagens lista = new ListaMensagens();
			if(!ValidatorUtil.validateNumeroInteiro(obj.getNrPortaria(), "Número do Ato Normativo", lista)){
				addMensagens(lista);
				return sucesso;
			}
			
			List<DetalhePortariaAdapter> detalhesRemovidosAdapter = new ArrayList<DetalhePortariaAdapter>();
			if(ValidatorUtil.isNotEmpty(detalhesRemovidos))
				for(DetalhePortaria d : detalhesRemovidos)
					detalhesRemovidosAdapter.add((DetalhePortaria) d);
			
			processador.salvar(obj, detalhesRemovidosAdapter);
			
			if(nrAbaAtual == 1)
				addMensagemInformacao("%s salvo com sucesso.", "Dados Gerais do Ato Normativo");
			else if(nrAbaAtual == 2)
				addMensagemInformacao("%s salvo com sucesso.", "Envolvidos");
			else if(nrAbaAtual == 3)
				addMensagemInformacao("%s salvo com sucesso.", "Ato Normativo");
			
			if(nrAbaAtual == (mapAbas.size() - 1)){
				finalizarOperacao();
				portariaMBean.consultar();
			}
			sucesso = true;
		} catch (NegocioException e) {
			addMensagemErro(e.getListaMensagens());
		}
		
		return sucesso;
	}
	
	/**
	 * Ponto de entrada para começar a alteração de uma portaria
	 * @return
	 * @throws DAOException
	 * @throws ServicoDocumentosException 
	 */
	public String preAlterar() throws DAOException, ServicoDocumentosException{
		checkTransacao(TRANSACAO);
		
		long idPortaria = getParameterLong("id_portaria");
		
		obj = getGenericDao().findByPrimaryKey(Portaria.class, idPortaria);
		obj.setDetalhes(getDao(DetalhePortariaDao.class).findGeral(obj.getId()));
		
		if(!ValidatorUtil.isEmpty(obj.getIdDocumento()))
			obj.setArquivo(arquivoMBean.getArquivo(obj.getIdDocumento()));
		
		detalhesRemovidos = new ArrayList<DetalhePortaria>();
		
		int i = 0;
		abasHabilitadas = new HashMap<Integer, Boolean>();
		while(i < mapAbas.size())
			abasHabilitadas.put(++i, true);
		
		resetDadosListagem();
		
		return mapAbas.get(1);
	}

	/**
	 * Responsável por validar os filtros da consulta do cadastro
	 * @return
	 */
	private boolean validateConsulta(AjaxBehaviorEvent e, boolean showMessagens) {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programasSelecionados, "Programa", lista);
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível", lista);
		if(checkEtapaCTC)
			ValidatorUtil.validateRequiredFiltroBusca(etapaCTC, "Etapa de Avaliação", lista);
		if(checkAreaConhecimento)
			ValidatorUtil.validateRequiredFiltroBusca(areaConhecimento, "Área Básica", lista);
		if(checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
		if(checkConceitoCurso)
			ValidatorUtil.validateRequiredFiltroBusca(conceitosSelecionados, "Nota do Curso", lista);
		if(checkSituacao)
			ValidatorUtil.validateRequiredIdCampoBusca(idSituacaoPrograma, "Situação", lista);
		if(checkModalidade)
			ValidatorUtil.validateRequiredIdCampoBusca(idModalidade, "Modalidade", lista);
		
		if(showMessagens){
			if(e == null)
				addMensagens(lista);
			else
				addMensagensAjax(lista, e.getComponent().getClientId());
		}
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por consultar as portarias
	 * @return
	 * @throws DAOException 
	 */
	public String consultar(AjaxBehaviorEvent e) throws DAOException {
		checkTransacao(TRANSACAO);
		
		if(!validateConsulta(e, true))
			return null;
		
		updateVariaveisConsulta();
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		if(cursos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return FORM_ENVOLVIDOS;
	}
	
	/**
	 * Atualiza as variáveis do filtro de consulta dos cursos
	 */
	private void updateVariaveisConsulta() {
		idIesConsulta = 0;
		idNivelConsulta = 0;
		idEtapaCTC = 0;
		idAreaBasica = 0;
		idAreaAvaliacao = 0;
		situacaoPrograma = 0;
		
		if(checkInstituicao)
			idIesConsulta = instituicaoEnsino.getId();
		if(checkNivel)
			idNivelConsulta = idNivel;
		if(checkEtapaCTC)
			idEtapaCTC = etapaCTC;
		if(checkAreaConhecimento)
			idAreaBasica = areaConhecimento.getId();
		if(checkAreaAvaliacao)
			idAreaAvaliacao = areaAvaliacao.getId();
		if(checkSituacao)
			situacaoPrograma = idSituacaoPrograma;
	}

	/**
	 * Método que carrega os dados da listagem na paginação
	 * 
	 * @throws DAOException 
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{

		List<Long> cursosDetalhe = null;
		if(!ValidatorUtil.isEmpty(obj.getDetalhes())){
			cursosDetalhe = SucupiraUtil.getPropertyValueFromList(obj.getDetalhes(), "curso.id");
		}
		
		List<Long> idsPrograma = null;
		if(!ValidatorUtil.isEmpty(programasSelecionados)&&checkPrograma){
			idsPrograma = SucupiraUtil.getPropertyValueFromList(programasSelecionados, "id");
		}
		
		cursos = getDao(CursoDao.class).findByIesProgramaGrauAcademico(	idIesConsulta, 
																idsPrograma, 
																idNivelConsulta, 
																idEtapaCTC,
																cursosDetalhe,
																idAreaBasica,
																idAreaAvaliacao,
																conceitosSelecionados,
																situacaoPrograma,
																idModalidade,
																checkApenasProgramaEmRede,
																checkSomenteProgramasMinterDinter,
																getPaginacao());

	}
	
	/**
	 * Resposável por redirecionar para a próxima aba
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ParseException 
	 * @throws ArqException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String proximaAba(int nrAbaAtual) throws DAOException, ArqException {
		String retorno = null;
		
		if(validateAba(nrAbaAtual)){
			
			abasHabilitadas.put(nrAbaAtual, true);
			
			if(cadastrar(nrAbaAtual))
				retorno = mapAbas.get(nrAbaAtual+1);
		}
		
		return retorno;
	}
	
	/**
	 * Responsável por mudar de aba
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String mudarAba(int nrAbaAtual, int nrProxAba) throws DAOException{
		
		String retorno = null;
	
		if(abasHabilitadas.get(nrProxAba) && validateAba(nrAbaAtual))
			retorno = mapAbas.get(nrProxAba);
		
		return retorno;
	}

	public boolean abaHabilitada(int aba) {
		return abasHabilitadas.get(aba);
	} 
	
	/**
	 * Verifica se está na ultima aba do cadastro
	 * @return
	 */
	public boolean ultimaAba(int nrAba){
		return (mapAbas.size() - nrAba) == 1;
	}
	
	/**
	 * Valida os dados da aba atual
	 * @param numeroAba
	 * @return
	 */
	private boolean validateAba(int numeroAba) {
		
		boolean valid = true; 
		
		if(numeroAba == 1)
			valid = validateDadosGerais();
		else if(numeroAba == 2)
			valid = validateEnvolvidos();
		
		return valid;
	}

	/**
	 * Valida os campos da aba Envolvidos
	 * @return
	 */
	private boolean validateEnvolvidos() {
		ListaMensagens lista = new ListaMensagens();

		if(obj.getDetalhes().isEmpty())
			lista.addErro("É necessário informar pelo menos um curso.");
		
		addMensagens(lista);

		return lista.isEmpty();
	}

	/**
	 * Valida os campos da aba Dados Gerais
	 * @return
	 */
	private boolean validateDadosGerais() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getAssuntoNormativo(), "Assunto Normativo", lista);
		ValidatorUtil.validateRequired(obj.getTipoAssuntoNormativo(), "Tipo de Ato Normativo", lista);
		
		ValidatorUtil.validateRequired(obj.getNrPortaria(), "Número do Ato Normativo", lista);
		ValidatorUtil.validateRequired(obj.getDataPubicacao(), "Data da Publicação", lista);

		if(ValidatorUtil.isNotEmpty(obj.getNrPortaria()) && obj.getNrPortaria().length() != 4){
			lista.addErro("O Número do Ato Normativo deve conter 4 dígitos.");
		}
		ValidatorUtil.validateUrl(obj.getUrlPortaria(), lista);
		ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Descrição", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Realiza o download do arquivo anexado
	 * @return
	 * @throws Exception
	 */
	public void realizarDownloadDocumento() throws Exception{
		if (obj.getIdDocumento() > 0)
			arquivoMBean.recuperaArquivo(obj.getIdDocumento());		
	}
	
	/**
	 * Resconsulta os dados de cursos
	 * @throws DAOException
	 */
	private void atualizarListaCursos() throws DAOException {
		if(!validateConsulta(null, false)){
			resetDadosListagem();
		}
		
		consultar(null);
	}

	/**
	 * Adiciona um curso a listagem dos escolhidos
	 * @param e
	 * @throws DAOException 
	 */
	public void addCurso(Curso curso) throws DAOException{
		DetalhePortaria detalhe = new DetalhePortaria();
		detalhe.setCurso(curso);
		
		if(!obj.getDetalhes().contains(detalhe))
			obj.getDetalhes().add(detalhe);
		
		atualizarListaCursos();
	}

	/**
	 * Adiciona todos os cursos da listagem dos escolhidos
	 * @param e
	 * @throws DAOException 
	 */
	public void addTodosCursos(AjaxBehaviorEvent e) throws DAOException{
		for(Curso c : cursos){
			DetalhePortaria d = new DetalhePortaria();
			d.setCurso(c);
			
			if(!obj.getDetalhes().contains(d))
				obj.getDetalhes().add(d);
		}
		
		atualizarListaCursos();
	}
	
	/**
	 * Remove um curso da listagem dos escolhidos
	 * @param curso
	 */
	public void removerCurso(Curso curso){
		for(DetalhePortaria d : obj.getDetalhes()){
			if(d.getCurso().getId() == curso.getId()){
				
				if(d.getId() > 0)
					detalhesRemovidos.add(d);
				
				obj.getDetalhes().remove(d);
				break;
			}
		}
	}
	
	/**
	 * Remove todos os cursos da listagem de escolhidos
	 * @param curso
	 * @throws DAOException 
	 */
	public void removerTodosCurso(AjaxBehaviorEvent e) throws DAOException{
		for(DetalhePortaria d : obj.getDetalhes())
			if(d.getId() > 0)
				detalhesRemovidos.add(d);

		obj.setDetalhes(new ArrayList<DetalhePortaria>());
		
		atualizarListaCursos();
	}
	
	/**
	 * Valida o arquivo que foi solicitado o upload
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws IOException 
	 */
	private boolean validateDocumento() throws DAOException, SQLException, ServicoDocumentosException, IOException {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo == null){
			lista.addErro("Será necessário informar um documento");
		
		}else{
			//Limite é de 100 Megas
			if(anexo.getSize() > 104857600)
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a 100MB");
			
			Arquivo arquivo = new Arquivo(anexo);
			if(!arquivoMBean.existeExtensaoArquivo(arquivo)) 
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
		}
			
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por adicionar um arquivo a ser anexado
	 * 
	 * @return
	 * @throws Exception
	 */
	public String addDocumento() throws Exception {
		
		if(!validateDocumento())
			return null;
		
		obj.setIdDocumento(null);
		obj.setArquivo(new Arquivo(anexo));
		
		return FORM_DADOS_GERAIS;
	}
	
	/**
	 * Responsável por remover um arquivo anexado
	 */
	public void removerDocumento() {
		obj.setIdDocumento(null);
		obj.setArquivo(null);
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0){
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		}else{
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
		}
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

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public List<Curso> getCursos() {
		return cursos;
	}

	public void setCursos(List<Curso> cursos) {
		this.cursos = cursos;
	}

	public boolean isCheckEtapaCTC() {
		return checkEtapaCTC;
	}

	public void setCheckEtapaCTC(boolean checkEtapaCTC) {
		this.checkEtapaCTC = checkEtapaCTC;
	}

	public Long getEtapaCTC() {
		return etapaCTC;
	}

	public void setEtapaCTC(Long etapaCTC) {
		this.etapaCTC = etapaCTC;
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

	public boolean isCheckConceitoCurso() {
		return checkConceitoCurso;
	}

	public void setCheckConceitoCurso(boolean checkConceitoCurso) {
		this.checkConceitoCurso = checkConceitoCurso;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckSomenteProgramasMinterDinter() {
		return checkSomenteProgramasMinterDinter;
	}

	public void setCheckSomenteProgramasMinterDinter(boolean checkSomenteProgramasMinterDinter) {
		this.checkSomenteProgramasMinterDinter = checkSomenteProgramasMinterDinter;
	}

	public boolean isCheckApenasProgramaEmRede() {
		return checkApenasProgramaEmRede;
	}

	public void setCheckApenasProgramaEmRede(boolean checkApenasProgramaEmRede) {
		this.checkApenasProgramaEmRede = checkApenasProgramaEmRede;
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

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public long getIdSituacaoPrograma() {
		return idSituacaoPrograma;
	}

	public void setIdSituacaoPrograma(long idSituacaoPrograma) {
		this.idSituacaoPrograma = idSituacaoPrograma;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}

	public Set<String> getConceitosSelecionados() {
		return conceitosSelecionados;
	}

	public void setConceitosSelecionados(Set<String> conceitosSelecionados) {
		this.conceitosSelecionados = conceitosSelecionados;
	}

	public Set<Programa> getProgramasSelecionados() {
		return programasSelecionados;
	}

	public void setProgramasSelecionados(Set<Programa> programasSelecionados) {
		this.programasSelecionados = programasSelecionados;
	}
	
}