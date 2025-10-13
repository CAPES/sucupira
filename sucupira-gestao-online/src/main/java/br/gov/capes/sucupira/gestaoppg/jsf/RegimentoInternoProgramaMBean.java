package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.RegimentoInternoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimentoInternoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dto.RegimentoInternoProgramaDTO;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorRegimentoInternoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável por realizar as operações de tela necessárias para o cadastro do Regimento do Programa
 * 
 * @author taeko
 *
 */

@Named
@SessionScoped
public class RegimentoInternoProgramaMBean extends SucupiraMBean<RegimentoInternoPrograma> {

	private static final String TRANSACAO = "gestaoppg_regimentoProgramas_gerenciar";
	
	private static final String CADASTRO = "/gestaoppg/regimentoPrograma/formRegimentoInternoPrograma";

	private static final String CONSULTA = "/gestaoppg/regimentoPrograma/formConsultaRegimentoInternoPrograma";
	
	/** Reponsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsavél pelo controle da paginação de programas na aba 'Associação de Programas' */
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	@Inject
	private IProgramaInstituicaoEnsinoDao programaIesDao;

	RegimentoInternoProgramaDTO regimento;
	
	/** Processador do caso de uso */
	@EJB
	private ProcessadorRegimentoInternoPrograma processador;
	
	/** Utilizadas na seção de documentos do caso de uso para armazenar o arquivo anexado.*/
	private UploadedFile anexo;


	/** Utilizado para armazenas os dados temporarios de documento durante a associação de um arquivo */
	private RegimentoInternoPrograma regimentoInternoPrograma;
	
	/** Utilizado para armazenar os dados de documentos associados */
	private List<RegimentoInternoPrograma> regimentos;
	
	/** Representa uma lista de programas*/
	private List<SelectItem> programas;
	
	private boolean exibirFiltroConsulta;

	public List<RegimentoInternoProgramaDTO> getListaResultado() {
		return listaResultado;
	}

	public void setListaResultado(List<RegimentoInternoProgramaDTO> listaResultado) {
		this.listaResultado = listaResultado;
	}

	/** Utilizado para armazenar resultado da consulta de programas na aba 'Associação de Programas' */
	private List<RegimentoInternoProgramaDTO> listaResultado;

	private HashMap<String, List<String>> mapaProgramaIES;
	private HashMap<String,List<RegimentoInternoProgramaDTO>> mapRegimentoPrograma;

	private List<SelectItem> programasIes;
	
	/** Utilizado para armazenar os programas selecionados para associação */
	private Map<Programa,Boolean> mapaProgramasSelecionados;
	
	/** Utilizado como referência para informar se foram selecionados todos os programas da página para associação */
	private boolean marcarTodosPagina;

	/** Utilizado para armazenar os programas associados na aba 'Associação de Programas' */
	private List<Programa> programasAssociados;
	
	/** Utilizado para armazenar os programas associados selecionados para desassociação */
	private Map<Programa,Boolean> mapaProgramasAssociadosSelecionados;
	
	/** Utilizado como referência para informar se foram selecionados todos os programas da página para associação */
	private boolean marcarTodosAssociadosPagina;
	
	/** Objetos associados aos filtros na tela de consulta */
	private InstituicaoEnsino instituicaoEnsino;
	private ProgramaInstituicaoEnsino programa;
	private AreaAvaliacao areaAvaliacao;
	private AreaConhecimento areaConhecimento;
	private ProgramaModalidade modalidade;
	private TipoSituacao tipoSituacao;

	/** Variáveis utilizadas para determinar se quais filtros estão ativos para consulta*/
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkAreaAvaliacao;
	private boolean checkArea;
	private boolean checkModalidade;
	private boolean checkTpSituacao;

	private boolean checkAcumulaBolsa;

	private List<AreaAvaliacao> listaAreas;
	
	/** Variáveis utilizadas como parâmetros para consulta */
	private long idProgramaConsulta;
	private String nmProgramaConsulta;
	private long idIesConsulta;
	private long idAreaAvalConsulta;
	private long idAreaConConsulta;
	private long idModalidadeConsulta;
	private long idTpSituacaoConsulta;
	
	/** Variáveis utilizadas na listagem do caso de uso */
	private String assunto;
	private Integer anoBase;
	private String nomePrograma;
	private String nomeDocumento;
	private Long tipoDocumento;
	private boolean avaliacao;
	private boolean checkAssunto;
	private boolean checkAnoBase;
	private boolean checkNomePrograma;
	private boolean checkNomeDocumento;
	private boolean checkTipoDocumento;
	private boolean checkAvaliacao;
	private List<DocumentacaoDetalhe> documentacoes;
	private boolean exibePrograma;
	
	public boolean isShowBotaoCadastrar() {
		return getPrograma() != null && getPrograma().getId() > 0; 
	}

	public Date getInicioVigencia() {
		return inicioVigencia;
	}

	public void setInicioVigencia(Date inicioVigencia) {
		this.inicioVigencia = inicioVigencia;
	}

	private Date inicioVigencia;

	private Boolean iesPrincipal;

	@PostConstruct
	private void reset() throws DAOException {
		

		assunto = "";
		anoBase = null;
		nomePrograma = null;
		nomeDocumento = null;
		tipoDocumento = null;
		avaliacao = false;
		checkAssunto = false;
		checkAnoBase = false;
		checkNomePrograma = false;
		checkNomeDocumento = false;
		checkTipoDocumento = false;
		checkAvaliacao = false;
		exibePrograma = false;
		exibirFiltroConsulta = false;

		regimentoInternoPrograma = new RegimentoInternoPrograma();
		obj = new RegimentoInternoPrograma();
		obj.setDsResponsavelCadastro(getUsuarioLogado().getPessoaFisica().getDsIdentificadorRegistrado());
		if(getUsuarioLogado().getPrograma() != null && getUsuarioLogado().getPrograma().getId()> 0) {
		obj.setIdPrograma(getUsuarioLogado().getPrograma().getId());
		}

		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new ProgramaInstituicaoEnsino();
		areaAvaliacao = new AreaAvaliacao();
		areaConhecimento = new AreaConhecimento();
		modalidade = new ProgramaModalidade();

		tipoSituacao = new TipoSituacao();
		
		checkIes = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkArea = false;
		checkModalidade = false;
		checkTpSituacao = false;
		checkAcumulaBolsa = false;
		iesPrincipal = false;
		listaAreas = new ArrayList<>();
		regimentos = new ArrayList<RegimentoInternoPrograma>();
		listaResultado = new ArrayList<RegimentoInternoProgramaDTO>();
		programasAssociados = new ArrayList<Programa>();
		programas = new ArrayList<SelectItem>();
		programasIes = new ArrayList<SelectItem>();
		setInicioVigencia(null);

		if (getUsuarioLogado() != null && getUsuarioLogado().getCoordenador() != null && getUsuarioLogado().getCoordenador().getProgramasIes().size() <= 1){
			checkPrograma = true;
			programa = (ProgramaInstituicaoEnsino) getUsuarioLogado().getCoordenador().getProgramaIes();
		} else if(getUsuarioLogado() != null && getUsuarioLogado().getProReitor() != null){
			if(!ValidatorUtil.isEmpty(getUsuarioLogado().getPrograma())) {
				programa = (ProgramaInstituicaoEnsino) programaIesDao.findAtivoByProgramaInstituicaoEnsino(getUsuarioLogado().getIes().getId(), getUsuarioLogado().getPrograma().getId());

				getUsuarioLogado().setPrograma(programa.getPrograma());
				setCheckPrograma(!ValidatorUtil.isEmpty(programa.getPrograma()));
			}
		}

		iesPrincipal = programa.getPrincipal();

		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
	}


	/**
	 * Retorna todos os programas do coordenador
	 * @return
	 */
	public List<SelectItem> getAllProgramasByCoordenador() throws DAOException {

			if (isModuloCoordenadorPrograma())
				return toSelectItens(getUsuarioLogado().getCoordenador().getProgramasIes(), "id", "descricao");
			else if (isModuloProReitor())
				return toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).
								findProgramaIesGeralByIesPPG(
										Arrays.asList(getUsuarioLogado().getProReitor().getProgramaIes().getInstituicaoEnsino().getId()), 0l, true, true),
						"id", "descricao");

		return null;
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public List<SelectItem> getComboProgramas() throws Exception{
		return programas;
	}

	
	/**
	 * Inicia o processo de listagem
	 * @return
	 */
	public String iniciaListagem() throws Exception {
		checkTransacao(TRANSACAO);
		exibirFiltroConsulta = false;
		reset();
		if (getUsuarioLogado().proReitor()) {
			initFiltroProReitor();
		} else if (getUsuarioLogado().coordenador()) {
			initFiltroCoordenador();
		} else if (getUsuarioLogado().coordenadorArea()) {
			initFiltroCoordenadorDeArea();
		}else if (getUsuarioLogado().consultor()) {
			initFiltroConsultor();
		}
		
		
		consultar();
		
		iniciarConversacao();
		
		if(getUsuarioLogado().isUsuarioDav() || getUsuarioLogado().coordenadorArea() || getUsuarioLogado().consultor() ) {
			exibirFiltroConsulta = true;
			
		}

		return CONSULTA;
	}
	
	/**
	 * Inicia o processo de cadastro
	 * @return
	 * @throws Exception
	 */
	public String iniciaCadastro() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		iniciarConversacao();
		
		return CADASTRO;
	}

	/**
	 * Consulta utilizada na listagem do caso de uso
	 * Redmine 55264 - 24/01/24 - Incluído regra para verificar se usuário logado é coordenador, para recuperar o id do programa. 
	 * O form foi atualizado para funcionar para os perfis, gestor dav, coordenador de área e consultor.
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{
		if(!validate())
			return null;
		if(getUsuarioLogado().coordenador()) {
			programa = getGenericDao().findByPrimaryKey(programa);
		}

		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if (listaResultado.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();

		if (checkNomePrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nomePrograma, "Programa", lista);
		
		if (checkNomeDocumento)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocumento, "Nome do Documento", lista);
		
		if (checkTipoDocumento)
			ValidatorUtil.validateRequiredFiltroBusca(tipoDocumento, "Tipo do Documento", lista);
		
		if (checkAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(avaliacao, "Utilizado na Avaliação?", lista);
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}

	public boolean validaInclusao() {
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequiredData(obj.getDtVigencia(), "Início Vigência", lista);
		ValidatorUtil.validaDataMaiorDataAtual(obj.getDtVigencia(), "Início Vigência", lista);
		if(obj.getIdPrograma() == null)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa");
		if(getUsuarioLogado().getPrograma().getId() == 0 && !isAlterar())
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa");
		if(obj.getArquivo() == null )
			lista.addErro("É necessário anexar um arquivo.");

		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}

		return true;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		boolean isBuscaIesPrincipal =  getUsuarioLogado().coordenador() || getUsuarioLogado().proReitor();
		listaResultado = getDao(RegimentoInternoProgramaDao.class)
				.findRegimentoInterno((checkArea ? areaAvaliacao.getId() : 0), (checkIes ? instituicaoEnsino.getId() : 0), (checkPrograma ? programa.getPrograma().getId() : 0),
				(checkModalidade ? modalidade.getId() : 0), (checkAcumulaBolsa ? isCheckAcumulaBolsa() : false), isBuscaIesPrincipal, getPaginacao());
		if(!listaResultado.isEmpty()){
			mapaProgramaIES = new LinkedHashMap<>();
			mapRegimentoPrograma = new LinkedHashMap<>();
			for (RegimentoInternoProgramaDTO regimentoInternoProgramaDTO : listaResultado ) {
				if(!mapaProgramaIES.containsKey(regimentoInternoProgramaDTO.getDescricaoIes())){
					mapaProgramaIES.put(regimentoInternoProgramaDTO.getDescricaoIes(), new ArrayList<String>());
					mapaProgramaIES.get(regimentoInternoProgramaDTO.getDescricaoIes()).add(regimentoInternoProgramaDTO.getDescricaoPrograma());
				}else{
					if(!mapaProgramaIES.get(regimentoInternoProgramaDTO.getDescricaoIes()).contains(regimentoInternoProgramaDTO.getDescricaoPrograma())){
						mapaProgramaIES.get(regimentoInternoProgramaDTO.getDescricaoIes()).add(regimentoInternoProgramaDTO.getDescricaoPrograma());
					}
				}

				if(!mapRegimentoPrograma.containsKey(regimentoInternoProgramaDTO.getDescricaoPrograma())){
					mapRegimentoPrograma.put(regimentoInternoProgramaDTO.getDescricaoPrograma(), new ArrayList<RegimentoInternoProgramaDTO>());
					mapRegimentoPrograma.get(regimentoInternoProgramaDTO.getDescricaoPrograma()).add(regimentoInternoProgramaDTO);
				}else{
					mapRegimentoPrograma.get(regimentoInternoProgramaDTO.getDescricaoPrograma()).add(regimentoInternoProgramaDTO);
				}

			}
			
		}
	}
	




	/**
	 * Executa validação dos dados informados na aba 'Dados Gerais'
	 * @return
	 */
	private boolean validaDadosGerais() {
		ListaMensagens lista = new ListaMensagens();
		

		if (regimentos.isEmpty())
			lista.addErro("É necessário adicionar, ao menos, um documento para continuar o cadastro.");
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}


	/**
	 * Reseta os filtros da consulta de programas na aba 'Associação de Programas'
	 */
	private void resetFiltrosConsulta(){
		idProgramaConsulta = 0;
		nmProgramaConsulta = "";
		idIesConsulta = 0;
		idAreaAvalConsulta = 0;
		idAreaConConsulta = 0;
		idModalidadeConsulta = 0;
		idTpSituacaoConsulta = 0;

		listaResultado = new ArrayList<RegimentoInternoProgramaDTO>();
	}
	


	/**
	 * Método executado ao adicionar um anexo na aba 'Dados Gerais'
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 * @throws ServicoDocumentosException
	 */
	public String anexarDocumento() throws DAOException, IOException, SQLException, ServicoDocumentosException{
		
		if (!validaAnexo())
			return null;
		
		if (!validaExistenciaDocumento())
			return null;
		
		ListaMensagens lista = new ListaMensagens();

		
		obj.setArquivo(new Arquivo(anexo));
		obj.getArquivo().setTipo(TipoDocumento.REGIMENTO_REGULAMENTO_CURSO);

		obj.setDtVigencia(this.inicioVigencia);
		obj.setNmArquivo(anexo.getName());
		obj.setLimiteArquivo(anexo.getSize());

		return null;
	}

	/**
	 * Valida se o documento já foi anexado anteriormente 
	 * 
	 * @return
	 */
	private boolean validaExistenciaDocumento() {
		ListaMensagens lista = new ListaMensagens();
		for (RegimentoInternoPrograma docs : regimentos){
			if (anexo.getName().equalsIgnoreCase(docs.getArquivo().getNome())
					&& anexo.getSize() == docs.getArquivo().getTamanho()){
				lista.addErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}

	public boolean isVigente(RegimentoInternoProgramaDTO dto){
		if(!dto.isPrincipal())
			return false;
		
		String retorno = "";
		
		if(dto.getVigencia().equals("Não"))
			retorno = "false";
		else retorno = "true";
		
		return Boolean.parseBoolean(retorno);
	}
	
	public boolean isUsuarioLogadoGestorDav() {
		if(getUsuarioLogado().isUsuarioDav()) {
			return true;
		}
		
		return false;
		
	}
	
	public boolean isUsuarioLogadoCoordenadorArea() {
		if(getUsuarioLogado().coordenadorArea()) {
			return true;
		}
		
		return false;
		
	}

	public boolean isUsuarioLogadoConsultor() {
		if(getUsuarioLogado().consultor()) {
			return true;
		}
		
		return false;
		
	}

	
	/**
	 * Valida os dados do arquivo anexado
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 * @throws SQLException
	 * @throws ServicoDocumentosException
	 */
	private boolean validaAnexo() throws IOException, DAOException, SQLException, ServicoDocumentosException{
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo != null){
			if(anexo.getSize() > (DocumentacaoDocumento.LIMITE_TAMANHO_ARQUIVO*2))		
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a "+((RegimentoInternoPrograma.LIMITE_TAMANHO_ARQUIVO*2)/1024/1024)+" MB.");
			
			Arquivo arquivo = new Arquivo(anexo);
			if(!arquivoMBean.existeExtensaoArquivo(arquivo))
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());

			String extensao = arquivo.getExtensao();
			if (!extensao.equals("pdf") && !extensao.equals("png") && !extensao.equals("jpg")) {
				lista.addErro("Não é possível anexar este arquivo. Extensão inválida.");
			}

			RegimentoInternoProgramaDTO savedRegimento = getDao(RegimentoInternoProgramaDao.class).findByNmArquivo(anexo.getName(), obj.getIdPrograma());
			if (!ValidatorUtil.isEmpty(savedRegimento) && anexo.getName().equalsIgnoreCase(savedRegimento.getNmArquivo())) {
				lista.addErro("O arquivo já foi associado anteriormente.");
			}

		} else {
			lista.addErro("Nenhum arquivo foi anexado.");
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Remove um regimento anexado
	 * 
	 *
	 */
	public String removeArquivoRegimento() throws ServicoDocumentosException, DAOException {
		boolean alteracao = isAlterar();

		reset();

		if(alteracao)
			recuperaRegimento();

		obj.setNmArquivo(null);
		obj.setArquivo(null);
		return CADASTRO;

	}
	/**
	 * Método que realiza o carregamento e direciona para a operação de alterar editora.
	 * @return
	 */
	public String preAlterar() throws ServicoDocumentosException, DAOException {
		reset();

		recuperaRegimento();


		return CADASTRO;
	}

	private void recuperaRegimento() throws ServicoDocumentosException {
		Long idRegimento = getParameterLong("idRegimento");
		getGenericDao().checkExitencia(RegimentoInternoPrograma.class, idRegimento);
		obj = getGenericDao().findByPrimaryKey(RegimentoInternoPrograma.class, idRegimento);

		obj.setArquivo(arquivoMBean.getArquivo(obj.getIdDocumento()));

		setInicioVigencia(obj.getDtVigencia());
		setCheckAcumulaBolsa(obj.isInAcumuloBolsa());
	}

	public String removeRegimento() throws Exception {
		recuperaRegimento();
		processador.remove(obj);
		addMensagemInformacao("Regimento excluído com sucesso!");
		return iniciaListagem();
	}

	public boolean possuiArquivo() throws Exception {
		return regimentoInternoPrograma.getArquivo() != null;
	}
	
	/**
	 * Recupera quantos programas foram selecionado até o momento para associação
	 * @return
	 */
	public int getQntProgramasSelecionados(){
		int qnt = 0;
		if (ValidatorUtil.isNotEmpty(mapaProgramasSelecionados)){
			for(Boolean checked : mapaProgramasSelecionados.values())
				if(checked)
					qnt++;
		}
		
		return qnt;
	}
	
	/**
	 * Método executado para associar todos os programas selecionados para associação
	 * @param e
	 */
	public void associarSelecionados(AjaxBehaviorEvent e){
		boolean associouPrograma = false;
		if (ValidatorUtil.isNotEmpty(mapaProgramasSelecionados)){
			for(Entry<Programa,Boolean> programaSelecao : mapaProgramasSelecionados.entrySet()){
				if (programaSelecao.getValue() && !programasAssociados.contains(programaSelecao.getKey())){
					programasAssociados.add(programaSelecao.getKey());
					if (!associouPrograma)
						associouPrograma = true;
				}
			}
		}
		
		if (!associouPrograma){
			addMensagemAvisoAjax("Nenhum programa novo foi associado.", e.getComponent().getClientId());
		} else {
			addMensagemInformacaoAjax("Programa(s) associado(s) com sucesso.", e.getComponent().getClientId());
		}
		return;
	}
	
	/**
	 * Método executado para associar todos os programas retornados na conculta para associação
	 * 
	 * @param e
	 */
	public void associarTodos(AjaxBehaviorEvent e){
		List<Programa> todosProgramas = getDao(ProgramaDao.class).findGeral(idProgramaConsulta, nmProgramaConsulta, idIesConsulta, 
				idAreaConConsulta, idAreaAvalConsulta, idModalidadeConsulta, idTpSituacaoConsulta, null);
		
		if (!todosProgramas.isEmpty()) {
			for (Programa ppg : todosProgramas){
				if (!programasAssociados.contains(ppg))
					programasAssociados.add(ppg);
			}
			addMensagemInformacaoAjax("Programa(s) associado(s) com sucesso.", e.getComponent().getClientId());
		} else {
			addMensagemAvisoAjax("Nenhum programa novo foi associado.", e.getComponent().getClientId());
		}
		return;
	}
	
	/**
	 * Recupera quantos programas foram selecionado até o momento para desassociação
	 * @return
	 */
	public int getQntAssociadosSelecionados(){
		int qnt = 0;
		if (ValidatorUtil.isNotEmpty(mapaProgramasAssociadosSelecionados)){
			for(Boolean checked : mapaProgramasAssociadosSelecionados.values())
				if(checked)
					qnt++;
		}
		
		return qnt;
	}
	
	/**
	 * Método executado para deaassociar todos os programas selecionados para desassociação
	 * @param e
	 */
	public void desassociarSelecionados(AjaxBehaviorEvent e){
		boolean desassociouPrograma = false;
		if (ValidatorUtil.isNotEmpty(mapaProgramasAssociadosSelecionados)){
			for(Entry<Programa,Boolean> programaSelecao : mapaProgramasAssociadosSelecionados.entrySet()){
				if (programaSelecao.getValue() && programasAssociados.contains(programaSelecao.getKey())){
					programasAssociados.remove(programaSelecao.getKey());
					mapaProgramasAssociadosSelecionados.put(programaSelecao.getKey(), false);
					if (!desassociouPrograma)
						desassociouPrograma = true;
				}
			}
		}
		
		if (!desassociouPrograma){
			addMensagemAvisoAjax("Nenhum programa novo foi desassociado.", e.getComponent().getClientId());
		} else {
			marcarTodosAssociadosPagina = false;
			addMensagemInformacaoAjax("Programa(s) desassociado(s) com sucesso.", e.getComponent().getClientId());
		}
		return;
	}

	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programa = new ProgramaInstituicaoEnsino();
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}


	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public ProgramaInstituicaoEnsino getPrograma() {
		if (programa == null) return new ProgramaInstituicaoEnsino();
		return programa;
	}

	public void setPrograma(ProgramaInstituicaoEnsino programa) {
		this.programa = programa;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public TipoSituacao getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacao tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckTpSituacao() {
		return checkTpSituacao;
	}

	public void setCheckTpSituacao(boolean checkTpSituacao) {
		this.checkTpSituacao = checkTpSituacao;
	}

	public Map<Programa, Boolean> getMapaProgramasSelecionados() {
		return mapaProgramasSelecionados;
	}

	public void setMapaProgramasSelecionados(
			Map<Programa, Boolean> mapaProgramasSelecionados) {
		this.mapaProgramasSelecionados = mapaProgramasSelecionados;
	}

	public boolean isMarcarTodosPagina() {
		return marcarTodosPagina;
	}

	public void setMarcarTodosPagina(boolean marcarTodosPagina) {
		this.marcarTodosPagina = marcarTodosPagina;
	}

	public List<Programa> getProgramasAssociados() {
		return programasAssociados;
	}

	public void setProgramasAssociados(List<Programa> programasAssociados) {
		this.programasAssociados = programasAssociados;
	}

	public Map<Programa, Boolean> getMapaProgramasAssociadosSelecionados() {
		return mapaProgramasAssociadosSelecionados;
	}

	public void setMapaProgramasAssociadosSelecionados(
			Map<Programa, Boolean> mapaProgramasAssociadosSelecionados) {
		this.mapaProgramasAssociadosSelecionados = mapaProgramasAssociadosSelecionados;
	}

	public boolean isMarcarTodosAssociadosPagina() {
		return marcarTodosAssociadosPagina;
	}

	public void setMarcarTodosAssociadosPagina(boolean marcarTodosAssociadosPagina) {
		this.marcarTodosAssociadosPagina = marcarTodosAssociadosPagina;
	}

	public String getAssunto() {
		return assunto;
	}

	public void setAssunto(String assunto) {
		this.assunto = assunto;
	}

	public Integer getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(Integer anoBase) {
		this.anoBase = anoBase;
	}

	public boolean isCheckAssunto() {
		return checkAssunto;
	}

	public void setCheckAssunto(boolean checkAssunto) {
		this.checkAssunto = checkAssunto;
	}

	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}

	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(
			ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public List<DocumentacaoDetalhe> getDocumentacoes() {
		return documentacoes;
	}

	public void setDocumentacoes(List<DocumentacaoDetalhe> documentacoes) {
		this.documentacoes = documentacoes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}



	public String salvar() throws Exception {
		checkTransacao(TRANSACAO);

		boolean isAlteracao = obj.getId() != 0;

		if(!validaInclusao())
			return "";

		//obj.setDsResponsavelCadastro(getUsuarioLogado().getPessoaFisica().getDsIdentificadorRegistrado());
		//obj.setIdPrograma(getUsuarioLogado().getPrograma().getId());
		obj.setInAcumuloBolsa(this.checkAcumulaBolsa);
		obj.setDtCAdastro(new Date());


		processador.salvarAlterar(obj);



		if (!isAlteracao)
			addMensagemInformacao("Cadastro realizado com sucesso!");
		else
			addMensagemInformacao("Alteração realizada com sucesso!");

		return iniciaListagem();
	}

	public void alteraVigencia(ValueChangeEvent e) {
		Date selectedDate = (Date)e.getNewValue();
		setInicioVigencia(selectedDate);
		obj.setDtVigencia(getInicioVigencia());
	}

	private void initFiltroProReitor() {
		setCheckIes(Boolean.TRUE);
		setInstituicaoEnsino(getUsuarioLogado().getIes());
		
	}

	private void initFiltroCoordenador() {
		setCheckIes(Boolean.TRUE);
		setInstituicaoEnsino(getUsuarioLogado().getIes());
		ProgramaInstituicaoEnsino programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setId(getUsuarioLogado().getProgramaIes().getId());
		setCheckPrograma(Boolean.TRUE);
		setPrograma(getGenericDao().findByPrimaryKey(programaIes));
	}
	
	private void initFiltroCoordenadorDeArea() {
		setCheckArea(Boolean.TRUE);
		//this.programa.setId(getUsuarioLogado().getProgramaIes().getPrograma().getId());
		this.areaAvaliacao.setId(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		
	}
	
	private void initFiltroConsultor() {
		setCheckArea(Boolean.TRUE);
		//this.programa.setId(getUsuarioLogado().getProgramaIes().getPrograma().getId());
		this.areaAvaliacao.setId(getUsuarioLogado().getConsultor().getAreasAvaliacao().get(0).getId());
		
	}

	/**
	 * Responsável por adicionar uma área de avaliação à lista de áreas consideradas 
	 * na consulta
	 * 
	 * @param e
	 */
	public void addAreaAvaliacao(ActionEvent e){
		if(ValidatorUtil.isEmpty(areaAvaliacao)){
			addMensagemErroAjax("Selecione uma área de avaliação.", e.getComponent().getClientId());
			return;
		}
		
		if(listaAreas.contains(areaAvaliacao)){
			addMensagemErroAjax("Esta área de avaliação já foi adicionada.", e.getComponent().getClientId());
			return;
		}
		 AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findAreaAvaliacao(areaAvaliacao.getId());	
		listaAreas.add(area);
		areaAvaliacao = new AreaAvaliacao();
		
		if(!checkArea)
			checkArea = true;
	}
	
	public void removeAreaAvaliacao(ActionEvent e) {
        if (!isExisteParametro("aAvaliacaoAdicionada")) {
            addMensagemErroAjax("Não foi possível identificar a Área de Avaliação para remoção.", e.getComponent().getClientId());
            return;
        }

        Long idAreaAvaliacaoRemove = getParameterLong("aAvaliacaoAdicionada");
        AreaAvaliacao areaRem = new AreaAvaliacao(idAreaAvaliacaoRemove);
        if (!listaAreas.contains(areaRem)) {
            addMensagemErroAjax("A Área de Avaliação não está presente entre as adicionadas.", e.getComponent().getClientId());
            return;
        }

        listaAreas.remove(areaRem);
    }
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, ConfiguracaoAmbienteException {
		Collection<SelectItem> areasAvaliacaoPorUsuario = new ArrayList<SelectItem>();
		if(isGestorDAV()) {
			
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(),"id", "nome");
		}
		if(getUsuarioLogado().coordenadorArea()) {
		
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		}
		
		if(getUsuarioLogado().consultor()) {
			
			return toSelectItens(getUsuarioLogado().getConsultor().getAreasAvaliacao(), "id", "nome");
		}

		
		return areasAvaliacaoPorUsuario;
		
	}

	
	public List<SelectItem> getProgramasIes() {
		return programasIes;
	}

	public void setProgramasIes(List<SelectItem> programasIes) {
		this.programasIes = programasIes;
	}
	public boolean isCheckAcumulaBolsa() {
		return checkAcumulaBolsa;
	}

	public void setCheckAcumulaBolsa(boolean checkAcumulaBolsa) {
		this.checkAcumulaBolsa = checkAcumulaBolsa;
	}

	public List<RegimentoInternoPrograma> getRegimentos() {
		return regimentos;
	}

	public void setRegimentos(List<RegimentoInternoPrograma> regimentos) {
		this.regimentos = regimentos;
	}

	public ArquivoMBean getArquivoMBean() {
		return arquivoMBean;
	}

	public void setArquivoMBean(ArquivoMBean arquivoMBean) {
		this.arquivoMBean = arquivoMBean;
	}

	public List<AreaAvaliacao> getListaAreas() {
		return listaAreas;
	}

	public void setListaAreas(List<AreaAvaliacao> listaAreas) {
		this.listaAreas = listaAreas;
	}

	public RegimentoInternoProgramaDTO getRegimento() {
		return regimento;
	}

	public void setRegimento(RegimentoInternoProgramaDTO regimento) {
		this.regimento = regimento;
	}

	public RegimentoInternoPrograma getRegimentoInternoPrograma() {
		return regimentoInternoPrograma;
	}

	public void setRegimentoInternoPrograma(RegimentoInternoPrograma regimentoInternoPrograma) {
		this.regimentoInternoPrograma = regimentoInternoPrograma;
	}

	public HashMap<String, List<String>> getMapaProgramaIES() {
		return mapaProgramaIES;
	}

	public void setMapaProgramaIES(HashMap<String, List<String>> mapaProgramaIES) {
		this.mapaProgramaIES = mapaProgramaIES;
	}

	public HashMap<String, List<RegimentoInternoProgramaDTO>> getMapRegimentoPrograma() {
		return mapRegimentoPrograma;
	}

	public void setMapRegimentoPrograma(HashMap<String, List<RegimentoInternoProgramaDTO>> mapRegimentoPrograma) {
		this.mapRegimentoPrograma = mapRegimentoPrograma;
	}

	public Boolean getIesPrincipal() {
		return iesPrincipal;
	}

	public void setIesPrincipal(Boolean iesPrincipal) {
		this.iesPrincipal = iesPrincipal;
	}
	
	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isExibirFiltroConsulta() {
		return exibirFiltroConsulta;
	}

	public void setExibirFiltroConsulta(boolean exibirFiltroConsulta) {
		this.exibirFiltroConsulta = exibirFiltroConsulta;
	}

	public boolean isExibePrograma() {
		return exibePrograma;
	}

	public void setExibePrograma(boolean exibePrograma) {
		this.exibePrograma = exibePrograma;
	}

}
