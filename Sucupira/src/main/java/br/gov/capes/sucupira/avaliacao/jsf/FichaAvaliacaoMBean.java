package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.QuesitoFichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemQuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorFichaAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a manutenção das fichas de avaliação.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class FichaAvaliacaoMBean extends SucupiraMBean<FichaAvaliacao>{
	
	private final static String TRANSACAO_GERENCIAR = "gestaoCursosNovos.fichaAvaliacao.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoCursosNovos_fichaAvaliacao_listarVisualizar";
	
	private final static String FORM_FICHA_AVALIACAO = "/avaliacao/fichaAvaliacao/formFichaAvaliacao";
	
	private final static String FORM_ITENS_QUESITOS = "/avaliacao/fichaAvaliacao/formItensQuesitos";
	
	private final static String RESUMO_FICHA_AVALIACAO = "/avaliacao/fichaAvaliacao/resumoFichaAvaliacao";
	
	private final static String LISTAGEM = "/avaliacao/fichaAvaliacao/listaFichaAvaliacao";
	
	/** Responsável por realizar as validações de regra de negócio de ficha */
	@EJB
	private ProcessadorFichaAvaliacao processador;
	
	/** Indica o tipo de avaliação */
	private TipoAvaliacao tipoAvaliacao;
	
	/** Indica o período de avaliação */
	private PeriodoAvaliacao periodoAvaliacao;
	
	/** Indica um quesito a ser adicionado à ficha de avaliação */
	private QuesitoFichaAvaliacao quesito, quesitoView;
	
	/** Indica um item de um quesito já adicionado à ficha de avaliação */
	private ItemQuesitoFichaAvaliacao itemQuesito;
	
	/** Indica se é uma operação de alteração de um quesito */
	private boolean alterarQuesito;
	
	/** Indica se é uma operação de alteração de um item de quesito */
	private boolean alterarItemQuesito;
	
	/** Indica se a consulta é pelo tipo da avaliação */
	private boolean checkTipo;
	
	/** Indica se a consulta é pelo período da avaliação */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapa;
	
	/** Indica se a consulta é pela modalidade do programa */
	private boolean checkModalidade;
	
	/** Indica o tipo da avaliação utilizado na consulta */
	private TipoAvaliacao tipo;
	
	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;
	
	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;
	
	/** Indica as fichas de avaliação encontradas na consulta */
	private List<FichaAvaliacao> fichas;
		
	/**
	 * Construtor padrão
	 */
	public FichaAvaliacaoMBean(){
		reset();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new FichaAvaliacao();
		obj.inicializaDados();
		
		tipoAvaliacao = new TipoAvaliacao();
		periodoAvaliacao = new PeriodoAvaliacao();
		
		quesito = new QuesitoFichaAvaliacao();
		quesito.inicializaDados();
		
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		
		alterarQuesito = false;
		alterarItemQuesito = false;		
	}
	
	/**
	 * Inicializa os objetos da consulta
	 */
	private void resetConsulta(){
		checkTipo = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkModalidade = false;
		
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		modalidade = new ProgramaModalidade();
		
		fichas = new ArrayList<FichaAvaliacao>();
	}
	
	/**
	 * Responsável por redirecionar para a página do caso de uso
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		iniciarOperacao();
		reset();
		return redirect(FORM_FICHA_AVALIACAO);
	}
	
	/**
	 * Valida os dados obrigatórios do quesito
	 * 
	 * @return
	 */
	private boolean validaQuesito(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(quesito.getNome(), "Denominação", erros);
		ValidatorUtil.validateRequired(quesito.getGrupo(), "Grupo de Conceito", erros);
		
		if(quesito.isPonderavel()){
			if(quesito.getPesoMinimo() < 0)
				erros.addErro(MensagensArquitetura.CAMPO_MAIOR_IGUAL_ZERO, "Peso Mínimo");
			
			if(quesito.getPesoMaximo() < 0)
				erros.addErro(MensagensArquitetura.CAMPO_MAIOR_IGUAL_ZERO, "Peso Máximo");
			
			if(quesito.getPesoMaximo() < quesito.getPesoMinimo())
				erros.addErro("O peso mínimo deve ser menor ou igual ao peso máximo.");
		}
		
		if(ValidatorUtil.isEmpty(quesito.getItens()))
			erros.addErro("É necessário informar pelo menos um item.");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		for(QuesitoFichaAvaliacao q : obj.getQuesitos()){
			if(alterarQuesito){
				if(q.getOrdem() != quesito.getOrdem() && q.getNome().equalsIgnoreCase(quesito.getNome()))
					erros.addErro("Este quesito já foi adicionado.");
			}
			else{
				if(q.getNome().equalsIgnoreCase(quesito.getNome()))
					erros.addErro("Este quesito já foi adicionado.");
			}
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar um quesito à ficha de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void adicionarQuesito() throws DAOException{
		if(!validaQuesito())
			return ;
		
		if(quesito.getOrdem() <= 0)
			quesito.setOrdem(obj.getQuesitos().size() + 1);
		
		if(!existeQuesito(quesito)){
			quesito.setGrupo(getGenericDao().findByPrimaryKey(quesito.getGrupo()));
			obj.getQuesitos().add(quesito);
		}
		
		quesito = new QuesitoFichaAvaliacao();
		quesito.inicializaDados();
		alterarQuesito = false;
	}
	
	/**
	 * Responsável por atualizar um quesito já adicionado à ficha
	 * 
	 * @param q
	 */
	public void atualizarQuesito(QuesitoFichaAvaliacao q){
		alterarQuesito = true;
		quesito = new QuesitoFichaAvaliacao();
		quesito.inicializaDados();
		quesito = q;
	}
	
	/**
	 * Responsável por remover um quesito da ficha de avaliação
	 * 
	 * @param q
	 */
	public void removerQuesito(QuesitoFichaAvaliacao q){
		obj.getQuesitos().remove(q);
		
		int i = 0;
		for(QuesitoFichaAvaliacao quesito_aux : obj.getQuesitos()){
			if(quesito_aux.getOrdem() == q.getOrdem()){
				obj.getQuesitos().remove(i);
				break;
			}
			i++;
		}
		
		int ordem_aux = 1;
		for(QuesitoFichaAvaliacao quesito_aux : obj.getQuesitos()){
			quesito_aux.setOrdem(ordem_aux++);
		}
		
		if(ValidatorUtil.isEmpty(obj.getQuesitosRemovidos()))
			obj.setQuesitosRemovidos(new ArrayList<QuesitoFichaAvaliacao>());
		
		if(q.getId() > 0)
			obj.getQuesitosRemovidos().add(q);
	}
	
	/**
	 * Responsável por mover um quesito já adicionado para cima
	 */
	public void moverCimaQuesito(){
		int ordem = getParameterInt("ordemAtual");
		
		if(ordem == 1)
			return;
		
		QuesitoFichaAvaliacao q1 = obj.getQuesitos().get(ordem-2);
		QuesitoFichaAvaliacao q2 = obj.getQuesitos().get(ordem-1);
		
		q1.setOrdem(ordem);
		q2.setOrdem(ordem-1);
		
		obj.getQuesitos().set(ordem-1, q1);
		obj.getQuesitos().set(ordem-2, q2);
	}
	
	/**
	 * Responsável por mover um quesito já adicionado para baixo
	 */
	public void moverBaixoQuesito(){
		int ordem = getParameterInt("ordemAtual");
		
		if(ordem == obj.getQuesitos().size())
			return;
		
		QuesitoFichaAvaliacao q1 = obj.getQuesitos().get(ordem-1);
		QuesitoFichaAvaliacao q2 = obj.getQuesitos().get(ordem);
		
		q1.setOrdem(ordem+1);
		q2.setOrdem(ordem);
		
		obj.getQuesitos().set(ordem, q1);
		obj.getQuesitos().set(ordem-1, q2);
	}
	
	/**
	 * Responsável por cancelar a atualização de um quesito já adicionado
	 */
	public void cancelarAtualizarQuesito(){
		quesito = new QuesitoFichaAvaliacao();
		quesito.inicializaDados();
		alterarQuesito = false;
	}
	
	/**
	 * Verifica se os campos obrigatórios da ficha de avaliação foram preenchidos
	 * 
	 * @return
	 */
	private boolean validaDadosFicha(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Denominação", erros);
		ValidatorUtil.validateRequired(tipoAvaliacao, "Tipo da Avaliação", erros);
		ValidatorUtil.validateRequired(periodoAvaliacao, "Período de Avaliação", erros);
		ValidatorUtil.validateRequired(obj.getEtapa(), "Etapa da Avaliação", erros);
		ValidatorUtil.validateRequired(obj.getModalidade(), "Modalidade do Programa", erros);
		ValidatorUtil.validateRequired(obj.getGrupoConceito(), "Grupo de Conceito", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por redirecionar para o formulário de cadastro dos itens de quesitos
	 * 
	 * @return
	 */
	public String avancarItemQuesito(){
		if(!validaDadosFicha())
			return null;
		
		quesito = new QuesitoFichaAvaliacao();
		quesito.inicializaDados();
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		alterarItemQuesito = false;
		alterarQuesito = false;
		
		return redirect(FORM_ITENS_QUESITOS);
	}
	
	/**
	 * Responsável por voltar para o formulário da ficha de avaliação
	 * 
	 * @return
	 */
	public String voltarFichaAvaliacao(){
		return redirect(FORM_FICHA_AVALIACAO);
	}
	
	
	/**
	 * Valida os dados obrigatórios do item de quesito
	 * 
	 * @return
	 */
	private boolean validaItemQuesito(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(itemQuesito.getNome(), "Denominação", erros);
		
		if(itemQuesito.isPonderavel()){
			if(itemQuesito.getPesoMinimo() < 0)
				erros.addErro(MensagensArquitetura.CAMPO_MAIOR_IGUAL_ZERO, "Peso Mínimo");
			
			if(itemQuesito.getPesoMaximo() < 0)
				erros.addErro(MensagensArquitetura.CAMPO_MAIOR_IGUAL_ZERO, "Peso Máximo");
			
			if(itemQuesito.getPesoMaximo() < itemQuesito.getPesoMinimo())
				erros.addErro("O peso mínimo deve ser menor ou igual ao peso máximo.");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		for(ItemQuesitoFichaAvaliacao item : quesito.getItens()){
			if(alterarItemQuesito){
				if(item.getOrdem() != itemQuesito.getOrdem() && item.getNome().equals(itemQuesito.getNome()))
					erros.addErro("Este item de quesito já foi adicionado.");
			}
			else{
				if(item.getNome().equals(itemQuesito.getNome()))
					erros.addErro("Este item de quesito já foi adicionado.");
			}
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar um item ao quesito da ficha de avaliação
	 * 
	 * @return
	 */
	public void adicionarItemQuesito(){
		if(!validaItemQuesito())
			return;
		
		if(itemQuesito.getOrdem() <= 0)
			itemQuesito.setOrdem(quesito.getItens().size() + 1);
		
		if(!existeItemQuesito(itemQuesito))
			quesito.getItens().add(itemQuesito);
			
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		alterarItemQuesito = false;
	}
	
	/**
	 * Responsável por atualizar um item de questio já adicionado
	 * 
	 * @param item
	 */
	public void atualizarItemQuesito(ItemQuesitoFichaAvaliacao item){
		alterarItemQuesito = true;
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		itemQuesito = item;
	}
	
	/**
	 * Responsável por remover um item de quesito
	 * 
	 * @param item
	 * @return
	 */
	public void removerItemQuesito(ItemQuesitoFichaAvaliacao item){
				
		int ordem = getParameterInt("indice");
		
		if(ordem > quesito.getItens().size() || ordem < 1)
			return;
		
		if(ValidatorUtil.isEmpty(quesito.getItensRemovidos()))
			quesito.setItensRemovidos(new ArrayList<ItemQuesitoFichaAvaliacao>());
		
		if(item.getId() > 0)
			quesito.getItensRemovidos().add(item);
	 
		quesito.getItens().remove(ordem - 1);
					
		int ordem_aux = 1;
		for(ItemQuesitoFichaAvaliacao aux : quesito.getItens()){
			aux.setOrdem(ordem_aux++);
		}
	}
	
	/**
	 * Responsável por cancelar a atualização de um item de quesito já adicionado
	 */
	public void cancelarAtualizarItemQuesito(){
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		alterarItemQuesito = false;
	}
	
	/**
	 * Responsável por mover um item de quesito já adicionado para cima
	 */
	public void moverCimaItemQuesito(){
		int ordem = getParameterInt("ordemAtual");
		
		if(ordem == 1)
			return;
		
		ItemQuesitoFichaAvaliacao item1 = quesito.getItens().get(ordem-2);
		ItemQuesitoFichaAvaliacao item2 = quesito.getItens().get(ordem-1);
		
		item1.setOrdem(ordem);
		item2.setOrdem(ordem-1);
		
		quesito.getItens().set(ordem-1, item1);
		quesito.getItens().set(ordem-2, item2);
	}
	
	/**
	 * Responsável por mover um item de quesito já adicionado para baixo
	 */
	public void moverBaixoItemQuesito(){
		int ordem = getParameterInt("ordemAtual");
		
		if(ordem == quesito.getItens().size())
			return;
		
		ItemQuesitoFichaAvaliacao item1 = quesito.getItens().get(ordem-1);
		ItemQuesitoFichaAvaliacao item2 = quesito.getItens().get(ordem);
		
		item1.setOrdem(ordem+1);
		item2.setOrdem(ordem);
		
		quesito.getItens().set(ordem, item1);
		quesito.getItens().set(ordem-1, item2);
	}
	
	/**
	 * Responsável por redirecionar para o resumo da ficha de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String avancarCadastrar() throws DAOException {
		obj.setEtapa(getGenericDao().findByPrimaryKey(obj.getEtapa()));
		obj.setModalidade(getGenericDao().findByPrimaryKey(obj.getModalidade()));
		obj.setGrupoConceito(getGenericDao().findByPrimaryKey(obj.getGrupoConceito()));
		
		if(!validaDadosQuesito())
			return null;
		
		quesito = new QuesitoFichaAvaliacao();
		quesito.inicializaDados();
		alterarItemQuesito = false;
		alterarQuesito = false;
		
		itemQuesito = new ItemQuesitoFichaAvaliacao();
		
		return redirect(RESUMO_FICHA_AVALIACAO);
	}
	
	/**
	 * Responsável por realizar a validação da aba de Quesitos
	 * @return
	 */
	private boolean validaDadosQuesito(){
		erros = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(obj.getQuesitos()))
			erros.addErro("É necessário informar pelo menos um quesito.");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Responsável por voltar para a página de itens de quesitos
	 * 
	 * @return
	 */
	public String voltarItensQuesitos(){
		return redirect(FORM_ITENS_QUESITOS);
	}
	
	/**
	 * Responsável por cadastrar uma ficha de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO_GERENCIAR);
			
			if(isAlterar()){
				processador.cadastrar(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Ficha de Avaliação");

				finalizarOperacao();
				return consultar();
			}else{
				processador.cadastrar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Ficha de Avaliação");
				
				finalizarOperacao();
				return redirect(cancelar());
			}
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 */
	public String listar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		resetConsulta();
		return consultar();
	}
	
	/**
	 * Responsável por realizar a consulta das fichas de avaliação
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		Long idTipo = null;
		Long idPeriodo = null;
		Long idEtapa = null;
		Long idModalidade = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipo = tipo.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade do Programa", lista);
			idModalidade = modalidade.getId();
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTAGEM;
		}
		
		fichas = getDao(FichaAvaliacaoDao.class).findGeral(idTipo, idPeriodo, idEtapa, idModalidade);
		
		if(fichas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por iniciar a alteração da ficha de avaliação
	 * 
	 * @param ficha
	 * @return
	 * @throws Exception
	 */
	public String preAlterar(FichaAvaliacao ficha) throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		reset();
		
		obj = getGenericDao().findByPrimaryKey(ficha);
		
		tipoAvaliacao = obj.getEtapa().getTipoAvaliacao();
		periodoAvaliacao = obj.getEtapa().getPeriodoAvaliacao();
		
		obj.setQuesitos(getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(obj.getId()));
		
		return redirect(FORM_FICHA_AVALIACAO);
	}
	
	/**
	 * Responsável por remover uma ficha de avaliação
	 * 
	 * @param ficha
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String remover(FichaAvaliacao ficha) throws NegocioException, DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		processador.remover(ficha);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Ficha de Avaliação");
		return consultar();
	}
	
	public String copiarFicha(FichaAvaliacao ficha){
		checkTransacao(TRANSACAO_GERENCIAR);
		reset();
		
		obj = getGenericDao().findByPrimaryKey(ficha);
		
		tipoAvaliacao = obj.getEtapa().getTipoAvaliacao();
		periodoAvaliacao = obj.getEtapa().getPeriodoAvaliacao();
		
		obj.setQuesitos(getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(obj.getId()));
		
		obj.setId(0);
		for (QuesitoFichaAvaliacao quesito : obj.getQuesitos()){
			quesito.setId(0);
			quesito.setFicha(obj);
			for (ItemQuesitoFichaAvaliacao item : quesito.getItens()){
				item.setId(0);
				item.getQuesito().setId(0);
			}
		}
		
		return redirect(FORM_FICHA_AVALIACAO);
	}
	
	/**
	 * Responsável por ativar/inativat uma ficha de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String ativarInativar(FichaAvaliacao ficha) throws NegocioException, DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		processador.ativarDesativar(ficha);
		
		if(ficha.isAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Ficha de Avaliação");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Ficha de Avaliação");
		
		return consultar();
	}
	
	/**
	 * Responsável por visualizar os dados dos pesos das áreas
	 * 
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idFicha = getParameterLong("idFicha");
		
		obj = getGenericDao().findByPrimaryKey(FichaAvaliacao.class, idFicha);
		obj.setQuesitos(getDao(QuesitoFichaAvaliacaoDao.class).findByFichaAvaliacao(obj.getId()));
	}
	
	/**
	 * Responsável por visualizar os dados um quesito
	 * 
	 * @throws DAOException
	 */
	public void visualizarQuesito() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		quesitoView = new QuesitoFichaAvaliacao();
		
		long ordem = getParameterLong("ordemAtual");
		
		for(QuesitoFichaAvaliacao q : obj.getQuesitos()){
			if(q.getOrdem() == ordem){
				quesitoView = q;
				break;
			}
		}
	}
	
	/**
	 * Responsável por inicializar o período e etapa de avaliação ao selecionar o tipo da avaliação
	 */
	public void selecionaTipoAvaliacao(){
		periodoAvaliacao = new PeriodoAvaliacao();
		obj.setEtapa(new EtapaAvaliacao());
	}
	
	/**
	 * Responsável por inicializar a etapa de avaliação ao selecionar o período da avaliação
	 */
	public void selecionaPeriodoAvaliacao(){
		obj.setEtapa(new EtapaAvaliacao());
	}
	
	/**
	 * Indica se o quesito é ou não ponderável
	 */
	public void selecionaPonderavel(){
		if(!quesito.isPonderavel()){
			quesito.setPesoMinimo(0);
			quesito.setPesoMaximo(0);
		}
	}
	
	/**
	 * Indica se o item de quesito é ou não ponderável
	 */
	public void selecionaItemPonderavel(){
		if(!itemQuesito.isPonderavel()){
			itemQuesito.setPesoMinimo(0);
			itemQuesito.setPesoMaximo(0);
		}
	}
	
	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar os períodos de avaliação de acordo com o tipo de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findByField(PeriodoAvaliacao.class, 
			"tipoAvaliacao.id", tipoAvaliacao.getId(), "nmPeriodoAvaliacao", "ASC"), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar as etapas de avaliação de acordo com o tipo e período de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).
			findByTipoPeriodo(tipoAvaliacao.getId(), periodoAvaliacao.getId()), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as modalidades de programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesPrograma() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodos() throws Exception {
		return toSelectItens(getGenericDao().findAll(PeriodoAvaliacao.class, "nmPeriodoAvaliacao", "ASC"), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapas() throws Exception {
		return toSelectItens(getGenericDao().findAll(EtapaAvaliacao.class, "nmEtapaAvaliacao", "ASC"), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todos os grupos de conceito ativos
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getGruposConceito() throws Exception {
		return toSelectItens(getGenericDao().findByField(GrupoConceito.class, "ativo", true, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os quesitos da ficha de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getQuesitos() throws Exception {
		return toSelectItens(obj.getQuesitos(), "ordem", "nome");
	}
	
	/**
	 * Verifica se o quesito já foi adicionado na ficha de avaliação
	 * 
	 * @param quesito
	 * @return
	 */
	private boolean existeQuesito(QuesitoFichaAvaliacao quesito){
		for(QuesitoFichaAvaliacao q : obj.getQuesitos()){
			if(q.getNome().toUpperCase().equals(quesito.getNome().toUpperCase()))
				return true;
		}
		return false;
	}
	
	/**
	 * Verifica se o quesito de excelencia já foi adicionado na ficha de avaliação
	 * 
	 * @param quesito
	 * @return
	 */
	private boolean existeQuesitoExcelencia(){
		for(QuesitoFichaAvaliacao q : obj.getQuesitos()){
			if(q.isExcelencia())
				return true;
		}
		return false;
	}
	
	/**
	 * Verifica se o item já foi adicionado ao quesito
	 * 
	 * @param item
	 * @return
	 */
	private boolean existeItemQuesito(ItemQuesitoFichaAvaliacao item){
		for(ItemQuesitoFichaAvaliacao i : quesito.getItens()){
			if(i.getNome().toUpperCase().equals(item.getNome().toUpperCase()))
				return true;
		}
		return false;
	}
	/**
	 * Retorna a descrição do quesito
	 */
	public String getDescricaoBotaoQuesito(){
		if(alterarQuesito)
			return "Atualizar Quesito";
		else
			return "Inserir Quesito";
	}
	/**
	 * Retorna a descrição do item
	 * 
	 * @return
	 */
	public String getDescricaoBotaoItemQuesito(){
		if(alterarItemQuesito)
			return "Atualizar Item";
		else
			return "Inserir Item";
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public QuesitoFichaAvaliacao getQuesito() {
		return quesito;
	}

	public void setQuesito(QuesitoFichaAvaliacao quesito) {
		this.quesito = quesito;
	}

	public ItemQuesitoFichaAvaliacao getItemQuesito() {
		return itemQuesito;
	}

	public void setItemQuesito(ItemQuesitoFichaAvaliacao itemQuesito) {
		this.itemQuesito = itemQuesito;
	}
	
	public boolean isAlterarQuesito() {
		return alterarQuesito;
	}

	public void setAlterarQuesito(boolean alterarQuesito) {
		this.alterarQuesito = alterarQuesito;
	}

	public boolean isAlterarItemQuesito() {
		return alterarItemQuesito;
	}

	public void setAlterarItemQuesito(boolean alterarItemQuesito) {
		this.alterarItemQuesito = alterarItemQuesito;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public List<FichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<FichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public QuesitoFichaAvaliacao getQuesitoView() {
		return quesitoView;
	}

	public void setQuesitoView(QuesitoFichaAvaliacao quesitoView) {
		this.quesitoView = quesitoView;
	}

}