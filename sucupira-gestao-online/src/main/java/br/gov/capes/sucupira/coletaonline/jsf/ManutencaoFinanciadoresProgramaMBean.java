package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf.SolicitarFinanciadorMBean;

/**
 * ManagedBean responsável por controlar o fluxo da indicação do FinanciadorPrograma
 * 
 * @author Jusabe Samuel
 * 
 */
@Named
@SessionScoped
public class ManutencaoFinanciadoresProgramaMBean extends ColetaOnlineMBean<Financiador> {
	
	private static final String LISTAGEM = "/coleta_online/manutencaoFinanciadoresPrograma/listaFinanciadorPrograma";
	private static final String CADASTRO = "/coleta_online/manutencaoFinanciadoresPrograma/formFinanciadorPrograma";
	private static final String TRANSACAO = "coletaOnline.financiadorPrograma.gerenciar";
	
	/** Variáveis usadas na listagem */
	private boolean checkTipoFinanciador, checkNomeFinanciador;
	private long idTipoFinanciador;
	private String nmFinanciador;
	private boolean isProgramaAtivo;
	/** Variáveis para o dao realizar a consulta */
	private long idTipoFinanciadorConsulta;
	private String nmFinanciadorConsulta;
	
	/** Lista de financiadores do programa */
	private List<Financiador> financiadores;
	
	/** Variáveis usadas no cadastro */
	private long idTipoFinanciadorCadastro;
	
	/** Representa o programa financiador associado ao Financiador */
	private ProgramaFinanciador programaFinanciador;
	
	/** Indica os atributos de alteração */
	private boolean alteracao, alterarProgramaFomento;
	
	/** Variáveis usadas apenas na visualização */
	private List<ProjetoPesquisa> projetosPesquisa;
	
	/** Responsável pelas operações de persistência referente ao programa financiador */
	@EJB
	private ProcessadorProgramaFinanciador processador;
	
	/** Programas de fomento removidos */
	List<ProgramaFinanciador> fomentosRemovidos;
	
	/**
	 * Todos os MBeans que extendem de ColetaOnlineMBean precisam ter o construtor,
	 * pois é utilizado no envio do coleta.
	 */
	public ManutencaoFinanciadoresProgramaMBean(){
		obj = new Financiador();
	}
	
	/**
	 * Ponto de entrada para o caso de uso de financiadores
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarManutencaoFinanciador() throws DAOException{
		checkTransacao(TRANSACAO);
		setIsProgramaAtivo();
		resetDadosListagem();
		return redirect(consultar());
	}
	
	/**
	 * Limpa os dados usados na listagem
	 */
	public void resetDadosListagem(){
		checkNomeFinanciador = false;
		checkTipoFinanciador = false;
		
		idTipoFinanciador = 0;
		idTipoFinanciadorConsulta = 0;
		
		nmFinanciador = null;
		nmFinanciadorConsulta = null;
		
		financiadores = new ArrayList<Financiador>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Limpa os dados do financiador
	 */
	public void resetDadosFinanciador(){
		obj = new Financiador();
		obj.setProgramasFinanciador(new ArrayList<ProgramaFinanciador>());
	}
	
	/**
	 * Responsável por validar os filtros da busca
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkTipoFinanciador)
			ValidatorUtil.validateRequiredFiltroBusca(idTipoFinanciador, "Tipo do Financiador", lista);
		
		if(checkNomeFinanciador)
			ValidatorUtil.validateRequiredFiltroBusca(nmFinanciador, "Financiador", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por consultar os financiadores do programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validateConsulta())
			return null;
		
		idTipoFinanciadorConsulta = 0;
		nmFinanciadorConsulta = null;
		
		if(checkTipoFinanciador)
			idTipoFinanciadorConsulta = idTipoFinanciador;
		
		if(checkNomeFinanciador)
			nmFinanciadorConsulta = nmFinanciador;
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
		
		if(financiadores.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		financiadores = getDao(FinanciadorDao.class).findGeral(	getProgramaAtual().getId(), 
																nmFinanciadorConsulta, 
																idTipoFinanciadorConsulta, 
																getPaginacao());
	}
	
	/**
	 * Prepara o MBean para cadastrar um financiador no programa
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		alteracao = false;
		alterarProgramaFomento = false;
		
		programaFinanciador = new ProgramaFinanciador();
		
		idTipoFinanciadorCadastro = Financiador.BUSCA_JURIDICA;

		resetDadosFinanciador();
		obj.setPrograma(getProgramaAtual());
		
		return CADASTRO;
	}

	/**
	 * Responsável por carregar os dados do financiador para alteração
	 */
	@Override
	public String preAlterar() throws Exception {
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		alteracao = true;
		alterarProgramaFomento = false;
		
		programaFinanciador = new ProgramaFinanciador();
		fomentosRemovidos = null;
		
		long idFinanciador = getParameterLong("id_financiador");

		if(isAlteracaoColeta()){
			idFinanciador = getIdObj();
			setAlteracaoColeta(false);
			resetDadosListagem();
		}
		
		obj = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		
		List<ProgramaFinanciador> listaPF = getDao(ProgramaFinanciadorDao.class).findProjetadoByFinanciadorPrograma(obj.getId(), getProgramaAtual().getId());
		ordenaPorNome(listaPF);
		obj.setProgramasFinanciador(listaPF);
		
		obj.setPrograma(getProgramaAtual());
		
		if(obj.isFinanciadorPessoaJuridica()){
			((PessoaJuridica)obj.getPessoa()).setEnderecoUrl(getDao(EnderecoURLDao.class).findEnderecoByPessoa(obj.getPessoa().getId()));
			long[] tiposIdent = new long[] {TipoIdentificadorRegistrado.CNPJ, TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL};
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), tiposIdent));
		
		}else{
			obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
			long[] tiposIdent = new long[] {TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE};
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), tiposIdent));
		}
		
		return CADASTRO;
	}
	
	
	/**
	 * Valida os campos de cadastro
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	public void validate() throws NegocioException {
		processador.validaDadosObrigatorios(obj);
	}
	
	/**
	 * Responsável por alterar ou cadastrar um financiador no programa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		validate();
		
		processador.cadastrar(obj, getProgramaAtual(), alteracao ? fomentosRemovidos : null);
		
		if(alteracao)
			addMensagemInformacao("Financiador alterado com sucesso.");
		else
			addMensagemInformacao("Financiador cadastrado com sucesso.");
		
		finalizarOperacao();
		return consultar();
	}
	
	/**
	 * Carrega os dados do financiador na visualização
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		
		long idFinanciador = getParameterLong("id_financiador");
		long idPrograma = getParameterLong("id_programa");
		
		obj = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		
		List<ProgramaFinanciador> listaPF = getDao(ProgramaFinanciadorDao.class).findProjetadoByFinanciadorPrograma(obj.getId(), idPrograma);
		ordenaPorNome(listaPF);
		obj.setProgramasFinanciador(listaPF);
		
		obj.setPrograma(getDao(ProgramaDao.class).findNomePrograma(idPrograma));
		
		if(obj.isFinanciadorPessoaJuridica()){
			((PessoaJuridica)obj.getPessoa()).setEnderecoUrl(getDao(EnderecoURLDao.class).findEnderecoByPessoa(obj.getPessoa().getId()));
			long[] tiposIdent = new long[] {TipoIdentificadorRegistrado.CNPJ, TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL};
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), tiposIdent));
		
		}else{
			obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
			long[] tiposIdent = new long[] {TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE};
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), tiposIdent));
		}
		
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findProjetobyFinanciadores(obj.getId(), idPrograma);
	}
	
	/**
	 * Carrega os dados dos financiador selecionado
	 * 
	 * @param abe
	 * @throws DAOException
	 */
	public void carregarFinanciador(AjaxBehaviorEvent E) throws DAOException{
		
		if(obj.getId() == 0){
			resetDadosFinanciador();
			return;
		}
		
		obj = getGenericDao().findByPrimaryKey(Financiador.class, obj.getId());
		
		obj.setProgramasFinanciador(new ArrayList<ProgramaFinanciador>());
		
		obj.setPrograma(getProgramaAtual());
		
		if(obj.isFinanciadorPessoaJuridica()){
			((PessoaJuridica)obj.getPessoa()).setEnderecoUrl(getDao(EnderecoURLDao.class).findEnderecoByPessoa(obj.getPessoa().getId()));
			long[] tiposIdent = new long[] {TipoIdentificadorRegistrado.CNPJ, TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL};
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), tiposIdent));
		
		}else{
			obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
			long[] tiposIdent = new long[] {TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE};
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(obj.getPessoa().getId(), tiposIdent));
		}
		
	}

	/**
	 * Método que realiza a desassociação do Financiador do Programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws Exception 
	 */
	public String desvincularProgramaFinanciador() throws DAOException, NegocioException  {

		  checkTransacao(TRANSACAO);
		  
		  Long idFinanciador = getParameterLong("id_financiador");
		  
		  obj = getGenericDao().findByPrimaryKey(Financiador.class, idFinanciador);
		  
		  processador.desvincularProgramaFinanciador(obj, getProgramaAtual());
		  
		  addMensagemInformacao("Financiador foi desvinculado com sucesso.");
		  
		  return consultar();
	}
	
	/**
	 * Valida a inserção de um programa de fomento
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public boolean validateProgramaFomento(AjaxBehaviorEvent e) throws DAOException{
		ListaMensagens lista = processador.validaProgramaFomento(programaFinanciador, obj);

		if(!lista.isEmpty())
			addMensagensAjax(lista, e.getComponent().getClientId());
		
		return lista.isEmpty();
	}
	
	/**
	 * Adiciona um programa de fomento ao financiador
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void addProgramaFomento(AjaxBehaviorEvent e) throws DAOException{
		
		if(!validateProgramaFomento(e))
			return;
		
		if(obj.isFinanciadorCapes())
			programaFinanciador.setProgramaCapes(getGenericDao().findByPrimaryKey(ProgramaCapes.class, programaFinanciador.getIdProgramaFomento()));
		else
			programaFinanciador.setProgramaExterno(getGenericDao().findByPrimaryKey(ProgramaFomentoExterno.class, programaFinanciador.getIdProgramaFomento()));
		
		obj.getProgramasFinanciador().add(programaFinanciador);
		ordenaPorNome(obj.getProgramasFinanciador());
		
		programaFinanciador = new ProgramaFinanciador();
	}
	
	/**
	 * Recebe uma lista de ProgramaFinanciador e ordena pelo nome
	 * @param lista
	 * @return
	 */
	public void ordenaPorNome(List<ProgramaFinanciador> lista){
		Comparator<ProgramaFinanciador> comparator = new Comparator<ProgramaFinanciador>() {
			@Override
			public int compare(ProgramaFinanciador o1, ProgramaFinanciador o2) {
				return o1.getNomeProgramaFomento().compareTo(o2.getNomeProgramaFomento());
			}
		};
		Collections.sort(lista, comparator);
	}
	
	/**
	 * Valida a remoção de um programa de fomento
	 * 
	 * @param e
	 * @return
	 * @throws NegocioException 
	 */
	public void validateRemocaoFomento(ProgramaFinanciador pf) throws NegocioException{
		processador.validaRemocaoFomento(pf, getProgramaAtual().getId());
	}
	
	/**
	 * Remove um programa de fomento do financiador
	 * 
	 * @param e
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void removeProgramaFomento(long idProgramaFomento) throws DAOException, NegocioException{
		
		alterarProgramaFomento = false;
		programaFinanciador = new ProgramaFinanciador();
		
		if(fomentosRemovidos == null)
			fomentosRemovidos = new ArrayList<ProgramaFinanciador>();
		
		int index = -1;
		for(ProgramaFinanciador pf : obj.getProgramasFinanciador()){
			index++;
			
			if(	(obj.isFinanciadorCapes() && idProgramaFomento == pf.getProgramaCapes().getId()) || 
				(!obj.isFinanciadorCapes() && idProgramaFomento == pf.getProgramaExterno().getId()) ){
				
				if(pf.getId() > 0) {
					validateRemocaoFomento(pf);
					
					fomentosRemovidos.add(getGenericDao().findByPrimaryKey(pf));
				}
				
				obj.getProgramasFinanciador().remove(index);
				break;
			}
		}
	}
	
	/**
	 * Carrega os dados para alterar um programa de fomento
	 * 
	 * @param e
	 */
	public void preAlterarProgramaFomento(AjaxBehaviorEvent e){
		
		long idProgramaFinanciador = getParameterLong("id_programa_financiador");
		
		if(idProgramaFinanciador > 0){
			alterarProgramaFomento = true;
			
			for(ProgramaFinanciador pf : obj.getProgramasFinanciador()){
				if(pf.getId() == idProgramaFinanciador){
					programaFinanciador = CloneUtil.clone(pf);
					programaFinanciador.setProgramaCapes(CloneUtil.clone(programaFinanciador.getProgramaCapes()));
					programaFinanciador.setProgramaExterno(CloneUtil.clone(programaFinanciador.getProgramaExterno()));
					break;
				}
			}
		}
	}
	
	/**
	 * Altera um programa de fomento
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void alterarProgramaFomento(AjaxBehaviorEvent e) throws DAOException{
		
		if(!validateProgramaFomento(e))
			return;
		
		if(obj.isFinanciadorCapes())
			programaFinanciador.setProgramaCapes(getGenericDao().findByPrimaryKey(ProgramaCapes.class, programaFinanciador.getIdProgramaFomento()));
		else
			programaFinanciador.setProgramaExterno(getGenericDao().findByPrimaryKey(ProgramaFomentoExterno.class, programaFinanciador.getIdProgramaFomento()));
		
		for(ProgramaFinanciador pf : obj.getProgramasFinanciador()){
			if(pf.getId() == programaFinanciador.getId()){
				pf.setProgramaCapes(programaFinanciador.getProgramaCapes());
				pf.setProgramaExterno(programaFinanciador.getProgramaExterno());
				break;
			}
		}
		
		alterarProgramaFomento = false;
		programaFinanciador = new ProgramaFinanciador();
	}
	
	/**
	 * Cancela alteração de um programa de fomento
	 * 
	 * @param e
	 */
	public void cancelarAlterarProgramaFomento(AjaxBehaviorEvent e){
		alterarProgramaFomento = false;
		
		programaFinanciador = new ProgramaFinanciador();
	}
	
	/**
	 * Verifica se o finandidor possui um programa de fomento não informado
	 * 
	 * @return
	 */
	public boolean isPossuiProgramaFomentoNaoInformado(){
		if(obj == null || obj.getProgramasFinanciador() == null)
			return false;
		
		for(ProgramaFinanciador pf : obj.getProgramasFinanciador())
			if(isEmpty(pf.getProgramaCapes()) && isEmpty(pf.getProgramaExterno()))
				return true;
		
		return false;
	}
	
	/**
	 * Autocomplete dos financiadores baseado pelo programa
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteFinanciador(String nome) throws Exception{
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		List<Financiador> financiadores = getDao(FinanciadorDao.class).findByNomeTipoPrograma(nome, idTipoFinanciadorCadastro, getProgramaAtual().getId(), false, false);
		
		for(Financiador f : financiadores) 
			itens.add(new SelectItem(f.getId(), f.getPessoa().getNmPessoa() + " - " + ((PessoaJuridica)f.getPessoa()).getNmFantasiaPessoaJuridica()));
		
		return itens;
	}
	
	/**
	 * Autocomplete que retorna todos os financiadores da base
	 * 
	 * @param nome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteAllFinanciador(String nome) throws Exception{
		return toSelectItens(getDao(FinanciadorDao.class).findByNomeTipoPrograma(nome, idTipoFinanciador, 0, false, false), "id", "papelPessoa.pessoa.nmPessoa");
	}
	
	/**
	 * Autocomplete dos financiadores de acordo com o programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> financiadoresByPrograma(String cpfNome) throws Exception{
		return toSelectItens(getDao(FinanciadorDao.class).findByNomeTipoPrograma(cpfNome, 0, getProgramaAtual().getId(), true, false), "id", "pessoa.nmPessoa");
	}
	
	/**
	 * Responsável por iniciar a solititação de um novo financiador
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String iniciarSolicitacaoNovoFinanciador() throws DAOException, ConfiguracaoAmbienteException{
		if(isCadastroFinanciadorJuridico())
			return redirect(getMBean(SolicitarFinanciadorMBean.class).iniciarSolicitacaoJuridica());
		else
			return redirect(getMBean(SolicitarFinanciadorMBean.class).iniciarSolicitacao());
	}
	
	/**
	 * Retorna os tipos de financiadores para a consulta
	 * 
	 * @return
	 */
	public List<SelectItem> getComboTipoFinanciador(){
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(Financiador.BUSCA_FISICA, "FÍSICA"));
		itens.add(new SelectItem(Financiador.BUSCA_JURIDICA, "JURÍDICA"));
		return itens;
	}
	
	/**
	 * Método que retorna uma coleção de selectItem para popular um combobox de programaFomentoExterno
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public List<SelectItem> getComboProgramaFomentoExterno() throws DAOException, Exception {
		if(!isEmpty(obj))
			return toSelectItens(getDao(ProgramaFomentoExternoDao.class).findProgramaFomentoExternoByPessoaFinanciador(obj.getPapelPessoa().getPessoa().getId()),"id", "nmProgramaExterno");

		return new ArrayList<SelectItem>();
	}
	
	/**
	 * Método que retorna uma coleção de selectITem para popular um combobox de Programas Capes
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public List<SelectItem> getComboProgramaFomentoCapes() throws DAOException, Exception{
		List<ProgramaCapes> lista = getGenericDao().findAll(ProgramaCapes.class, "upper(nmProgramaCapes)", "asc");
		Collections.sort(lista);
		return toSelectItens(lista, "id", "nmProgramaCapes");
	}
	
	public boolean isCadastroFinanciadorJuridico(){
		return idTipoFinanciadorCadastro == Financiador.BUSCA_JURIDICA;
	}
	
	public boolean isCheckTipoFinanciador() {
		return checkTipoFinanciador;
	}

	public void setCheckTipoFinanciador(boolean checkTipoFinanciador) {
		this.checkTipoFinanciador = checkTipoFinanciador;
	}

	public boolean isCheckNomeFinanciador() {
		return checkNomeFinanciador;
	}

	public void setCheckNomeFinanciador(boolean checkNomeFinanciador) {
		this.checkNomeFinanciador = checkNomeFinanciador;
	}

	public long getIdTipoFinanciador() {
		return idTipoFinanciador;
	}

	public void setIdTipoFinanciador(long idTipoFinanciador) {
		this.idTipoFinanciador = idTipoFinanciador;
	}

	public String getNmFinanciador() {
		return nmFinanciador;
	}

	public void setNmFinanciador(String nmFinanciador) {
		this.nmFinanciador = nmFinanciador;
	}

	public List<Financiador> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<Financiador> financiadores) {
		this.financiadores = financiadores;
	}

	public boolean isAlteracao() {
		return alteracao;
	}

	public void setAlteracao(boolean alteracao) {
		this.alteracao = alteracao;
	}

	public long getIdTipoFinanciadorCadastro() {
		return idTipoFinanciadorCadastro;
	}

	public void setIdTipoFinanciadorCadastro(long idTipoFinanciadorCadastro) {
		this.idTipoFinanciadorCadastro = idTipoFinanciadorCadastro;
	}

	public ProgramaFinanciador getProgramaFinanciador() {
		return programaFinanciador;
	}

	public void setProgramaFinanciador(ProgramaFinanciador programaFinanciador) {
		this.programaFinanciador = programaFinanciador;
	}

	public boolean isAlterarProgramaFomento() {
		return alterarProgramaFomento;
	}

	public void setAlterarProgramaFomento(boolean alterarProgramaFomento) {
		this.alterarProgramaFomento = alterarProgramaFomento;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}
	
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}

}
