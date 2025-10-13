package br.gov.capes.sucupira.gestaoppg.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.converter.CnpjConverter;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CNAEDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NaturezaJuridicaDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaFomentoExterno;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Bean no qual vai centralizar as ações do Programa de Fomento Externo
 * 
 * @author
 *
 */
@Named("programaFomentoExternoMBean")
@SessionScoped
public class ProgramaFomentoExternoMBean extends SucupiraMBean<ProgramaFomentoExterno>{
	
	private static final String TRANSACAO_GERENCIAR = "coletaOnline.programaFomentoExterno.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_programaFomentoExterno_ListarVisualizar";
	
	/**
	 * Páginas usadas no caso de uso
	 */
	private static final String INDEX = "/coleta_online/index";
	private static final String CADASTRO = "/gestaoppg/programaFomentoExterno/formProgramaFomentoExterno";
	private final static String LISTAGEM = "/gestaoppg/programaFomentoExterno/listaProgramaFomentoExterno";
	
	/**
	 * Variáveis usadas como filtro da listagem
	 */
	private	boolean checkNomeProgramaFomento, checkAtivos, checkFinanciador, situacaoConsulta;
	private Financiador financiadorSelecionadoConsulta;
	private List<ProgramaFomentoExterno> programasFomentoExterno;
	private String nomeProgramaFomentoConsulta;

	private String programaParaConsulta;
	private long idFinanciadorParaConsulta;
	
	/** Realiza as validações de regra de negócio referentes ao programa de fomento externo */
	@EJB
	private ProcessadorProgramaFomentoExterno processadorProgramaFomentoExterno;
	
	/**
	 * Método usado para inicializar todas a variáveis do caso de uso
	 */
	public void init(){
		obj = new ProgramaFomentoExterno();
		obj.setFinanciador(new Financiador());
		
		financiadorSelecionadoConsulta = new Financiador();
		financiadorSelecionadoConsulta.setPapelPessoa(new PapelPessoa());
		financiadorSelecionadoConsulta.getPapelPessoa().setPessoa(new PessoaJuridica());
		
		nomeProgramaFomentoConsulta = "";
		
		checkFinanciador = false;
		checkNomeProgramaFomento = false;
		checkAtivos = false;
		situacaoConsulta = false;
	}
	
	
	private void reset(){
		programasFomentoExterno = new ArrayList<ProgramaFomentoExterno>();
		
		model = new ListDataModel<ProgramaFomentoExterno>(programasFomentoExterno);
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Inicializa os dados para a realização do cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Realiza a ativação ou desativação de uma Programa de Fomento Externo
	 *  
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String ativarDesativar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		obj = model.getRowData();
		
		processadorProgramaFomentoExterno.ativarDesativarProgFomentoExterno(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Programa de fomento externo");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Programa de fomento externo");
		
		return "";
	}
	
	/**
	 * Carrega os dados do programa de fomento para alteração
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String preAlterar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		obj = model.getRowData();
		
		preencherIdentificadorRegistrado();
		
		return redirect(CADASTRO);
	}
	
	/**
	 * Método usado para cadastrar e alterar os programas de fomento externo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 * @throws SQLException 
	 */
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validate())
			return null;
		
		try {
			
			String retorno = "";
			if(isAlterar()){
					processadorProgramaFomentoExterno.alterarProgramaFomentoExterno(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Programa de fomento");
				retorno = LISTAGEM;
			}else{
				processadorProgramaFomentoExterno.salvarProgramaFomentoExterno(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Programa de fomento externo");
				retorno = INDEX;
			}

			finalizarOperacao();
			
			return retorno;
		
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Método usado para preencher os dados do financiador selecionado
	 * 
	 * @param e
	 * @throws Exception
	 */
	public void selecionarFinanciador(AjaxBehaviorEvent e) throws Exception{
		if(ValidatorUtil.isEmpty(obj.getFinanciador()))
			addMensagemErro("Financiador: Campo Obrigatório não informado.");
		else{
			obj.setFinanciador(getGenericDao().findByPrimaryKey(Financiador.class, obj.getFinanciador().getId()));
			preencherIdentificadorRegistrado();
		}
	}
	
	/**
	 * Preenche os dados do financiador selecionado no filtro da listagem
	 * 
	 * @param e
	 * @throws Exception
	 */
	public void selecionarFinanciadorConsulta(AjaxBehaviorEvent e) throws Exception{
		financiadorSelecionadoConsulta = getDao(FinanciadorDao.class).findByPrimaryKey(Financiador.class, financiadorSelecionadoConsulta.getId());
		
		if(financiadorSelecionadoConsulta.getId() == 0)
			addMensagemErro("Financiador: Campo Obrigatório não informado.");
	}
	
	/**
	 * Método usado para preencher o identificador registrado do financiador
	 * 
	 */
	public void preencherIdentificadorRegistrado(){
		List<IdentificadorRegistrado> listaIdentificadores = getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getFinanciador().getPessoa().getId());
		
		if(!ValidatorUtil.isEmpty(obj.getFinanciador().getPessoa().getPais()) && obj.getFinanciador().getPessoa().getPais().isPaisBrasil()){
			for(IdentificadorRegistrado i : listaIdentificadores){
				if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CNPJ){
					obj.getFinanciador().setPessoaFisicaSelecionada(false);
					obj.getFinanciador().getPessoa().setIdentificadorRegistrado(i);
					break;
				}
				else{
					if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CPF){
						obj.getFinanciador().setPessoaFisicaSelecionada(true);
						obj.getFinanciador().getPessoa().setIdentificadorRegistrado(i);
						break;
					}
				}
			}
		}else{
			for(IdentificadorRegistrado i : listaIdentificadores){
				if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL){
					obj.getFinanciador().getPessoa().setIdentificadorRegistrado(i);
					obj.getFinanciador().setPessoaFisicaSelecionada(false);
					break;
				}
				else{
					if(i.getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.PASSAPORTE){
						obj.getFinanciador().getPessoa().setIdentificadorRegistrado(i);
						obj.getFinanciador().setPessoaFisicaSelecionada(true);
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Retorna o número do identificador registrado do financiador
	 * 
	 * @return
	 */
	public String mostrarNumeroIdentificadorRegistrado(){
		String retorno = "";
		if(obj.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId() == TipoIdentificadorRegistrado.CNPJ){
			CnpjConverter cnpj = new CnpjConverter();
			retorno = cnpj.getAsString(null, null, obj.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
		}else
			retorno = obj.getFinanciador().getPapelPessoa().getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado();
		
		return retorno;
	}
	
	/**
	 * Redireciona o usuário para a página de listagem
	 * 
	 * @return
	 */
	public String irParalistar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		init();
		reset();
		return LISTAGEM;
	}
	
	
	
	/**
	 * Realiza a consulta no Programa de Fomento Externo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String consultar()  throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		reset();
		
		if(!validateConsulta())
			return null;
		
		programaParaConsulta = "";
		idFinanciadorParaConsulta = 0;
		
		if(checkNomeProgramaFomento)
			programaParaConsulta = nomeProgramaFomentoConsulta;
		
		if(checkFinanciador)
			idFinanciadorParaConsulta = financiadorSelecionadoConsulta.getId();
		
		
		
		
		
		carregarDadosListagem();
		
		
		if(programasFomentoExterno.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else
			model = new ListDataModel<ProgramaFomentoExterno>(programasFomentoExterno);
		
		return LISTAGEM;
	}
	
	/**
	 * Carrega os dados para listagem
	 * 
	 * 
	 */
	@Override
	public void carregarDadosListagem(){
		
		if(getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		}
		
		
		programasFomentoExterno = getDao(ProgramaFomentoExternoDao.class).consultaPorCampos(programaParaConsulta, 
				checkAtivos, 
				situacaoConsulta, 
				idFinanciadorParaConsulta,																								
				getPaginacao());
		
		preencherIdentificadores(programasFomentoExterno);
		
		model = new ListDataModel<ProgramaFomentoExterno>(programasFomentoExterno);
		
		
	}
	
	/**
	 * Método que invoca a consulta ao identificador registrado dos financiadores
	 * 
	 * @param programasFomento
	 */
	private void preencherIdentificadores(List<ProgramaFomentoExterno> programasFomento){
		List<Long> idsPessoaFinanciador = new ArrayList<Long>();
		for(ProgramaFomentoExterno pfe: programasFomento){
			idsPessoaFinanciador.add(pfe.getFinanciador().getPessoa().getId());
		}
		
		
		if(!ValidatorUtil.isEmpty(idsPessoaFinanciador)){
			Map<Long, IdentificadorRegistrado> identificadorFinanciadores = getDao(IdentificadorRegistradoDao.class).findIdentificadorByPessoaTipoDocumento(idsPessoaFinanciador, TipoIdentificadorRegistrado.CPF, 
																																												  TipoIdentificadorRegistrado.CNPJ,
																																												  TipoIdentificadorRegistrado.PASSAPORTE,
																																												  TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL);
					
			for(ProgramaFomentoExterno pfe: programasFomento){
				IdentificadorRegistrado ir = identificadorFinanciadores.get(pfe.getFinanciador().getPessoa().getId());
				if(ir != null){
					pfe.getFinanciador().getPessoa().setDsIdentificadorRegistrado(ir.getNumeroIdentificadorRegistrado());
					pfe.getFinanciador().getPessoa().setTipoIdentificador(ir.getTipoIdentificadorRegistrado());
				}
			}
		}
	}
	
	/**
	 * Valida os filtros passados para listagem dos programa de fomento externo
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkFinanciador)
			ValidatorUtil.validateRequiredFiltroBusca(financiadorSelecionadoConsulta, "Financiador", lista);
		
		if(checkNomeProgramaFomento)
			ValidatorUtil.validateRequiredFiltroBusca(nomeProgramaFomentoConsulta, "Programa Fomento Externo", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Valida os campos do formulário do programa de fomento externo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean validate() throws DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		if(obj.getFinanciador().getId() == 0)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Financiador");
		
		ValidatorUtil.validateRequired(obj.getNmProgramaExterno(), "Programa Fomento Externo", lista);
		ValidatorUtil.validateRequired(obj.getSgProgramaExterno(), "Sigla", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Método responsável por carregar os dados para visualização do programa de fomento 
	 * externo
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idProgramaFomentoExterno = getParameterLong("idProgramaFomentoExterno");
		
		obj = getGenericDao().findByPrimaryKey(ProgramaFomentoExterno.class, idProgramaFomentoExterno);
		
		preencherIdentificadorRegistrado();
	}
	
	public Collection<SelectItem> getAllComboNaturezaJuridica() throws DAOException, Exception{
		return toSelectItens(getDao(NaturezaJuridicaDao.class).findAllProjetado(), "id", "nmNaturezaJuridica");
	}
	
	public Collection<SelectItem> getAllCNAEClasse() throws DAOException, Exception{
		return toSelectItens(getDao(CNAEDao.class).findAllProjetado(), "id", "nmClasseCNAE");
	}
	
	public String mostrarPapelPessoa(){
		return obj.getFinanciador().getPapelPessoa().getTipoPapel().getDescricao();
	}
	
	public String mostrarPapelPessoaTabela(){
		return model.getRowData().getFinanciador().getPapelPessoa().getTipoPapel().getDescricao();
	}

	public List<ProgramaFomentoExterno> getProgramasFomentoExterno() {
		return programasFomentoExterno;
	}

	public void setProgramasFomentoExterno(
			List<ProgramaFomentoExterno> programasFomentoExterno) {
		this.programasFomentoExterno = programasFomentoExterno;
	}

	public boolean isCheckNomeProgramaFomento() {
		return checkNomeProgramaFomento;
	}

	public void setCheckNomeProgramaFomento(boolean checkNomeProgramaFomento) {
		this.checkNomeProgramaFomento = checkNomeProgramaFomento;
	}
	
	public Financiador getFinanciadorSelecionadoConsulta() {
		return financiadorSelecionadoConsulta;
	}

	public void setFinanciadorSelecionadoConsulta(Financiador financiadorSelecionadoConsulta) {
		this.financiadorSelecionadoConsulta = financiadorSelecionadoConsulta;
	}

	public boolean isCheckFinanciador() {
		return checkFinanciador;
	}

	public void setCheckFinanciador(boolean checkFinanciador) {
		this.checkFinanciador = checkFinanciador;
	}

	public boolean isCheckAtivos() {
		return checkAtivos;
	}

	public void setCheckAtivos(boolean checkAtivos) {
		this.checkAtivos = checkAtivos;
	}

	public boolean isSituacaoConsulta() {
		return situacaoConsulta;
	}

	public void setSituacaoConsulta(boolean situacaoConsulta) {
		this.situacaoConsulta = situacaoConsulta;
	}

	public String getNomeProgramaFomentoConsulta() {
		return nomeProgramaFomentoConsulta;
	}

	public void setNomeProgramaFomentoConsulta(String nomeProgramaFomentoConsulta) {
		this.nomeProgramaFomentoConsulta = nomeProgramaFomentoConsulta;
	}

	
	
}
