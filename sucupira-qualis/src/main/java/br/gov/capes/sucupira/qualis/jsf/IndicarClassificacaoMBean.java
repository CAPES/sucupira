package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.EstratoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.CalculoEstatisticaQualis;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorDocumentoQualis;
import br.gov.capes.sucupira.qualis.relatorio.DadosVeiculoExtracao;
import jxl.read.biff.BiffException;

/**
 * Responsável por realizar as operações que envolve a indicação das classificações dos veículos.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class IndicarClassificacaoMBean extends AbstractRelatorioClassificacao{
	
	private final static String TRANSACAO = "qualis_indicarClassificacao_gerenciar";
	
	private final static String CONSULTA_AREAS = "/gestao_qualis/indicarClassificacao/consultaAreasIndicarClassificacao";
	
	private final static String FORM_INDICAR = "/gestao_qualis/indicarClassificacao/formIndicarClassificacao";
	
	@EJB
	private ProcessadorClassificacaoVeiculo processador;
	
	@EJB
	private ProcessadorDocumentoQualis processadorDocumento;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para a classificação dos veículos. */
	private AreaAvaliacao area;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	/** Indica as área de avaliação encontradas na consulta de acordo com o evento de classificação. */
	private List<AreaAvaliacao> areas;
	
	private List<Estrato> estratos;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private boolean checkEstrato;
	
	private boolean checkPeriodico;
	
	private String issn;
	
	private String titulo;
	
	private Estrato estrato;
	
	private boolean periodico;
	
	private boolean unificados;
	
	private String codigoIssn = null;
	private String nomeTitulo = null;
	private Long idEstrato = null;
	private Boolean isPeriodico = null;
	
	private SubtipoProducao subtipoProducao;
	
	private ComissaoClientelaQualis comissao;
	
	private List<VeiculoPublicacao> veiculos;
	
	private List<VeiculoPublicacao> veiculosEmCash;
	
	private CalculoEstatisticaQualis estatistica;
	
	private boolean considerarTodosPeriodicos;
	
	private List<VeiculoPublicacao> veiculosUnificados;
	
	/**
	 * Construtor padrão.
	 */
	public IndicarClassificacaoMBean(){
		reset();
		resetConsultaPeriodicos();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		subtipoProducao = new SubtipoProducao();
		evento = new EventoClassificacao();
		
		area = new AreaAvaliacao();
		
		areas = new ArrayList<AreaAvaliacao>();
		estratos = new ArrayList<Estrato>();
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		veiculosEmCash = new ArrayList<VeiculoPublicacao>();
		
		comissao = new ComissaoClientelaQualis();
		
		considerarTodosPeriodicos = true;
		inicializaVeiculosUnificados();
		
		setPaginacao(new PaginacaoListagem(1));
		
		inicializaArquivos();
	}
	
	private void inicializaVeiculosUnificados(){
		veiculosUnificados = new ArrayList<VeiculoPublicacao>();
	}
	
	/**
	 * Inicializa os objetos da consulta dos periódicos.
	 */
	private void resetConsultaPeriodicos(){
		checkIssn = false;
		checkTitulo = false;
		checkEstrato = false;
		checkPeriodico = false;
		
		issn = new String();
		titulo = new String();
		estrato = new Estrato();
		periodico = true;
		unificados = false;
		
		veiculos = new ArrayList<VeiculoPublicacao>();
	}
	
	/**
	 * Responsável por redirecionar para o cadastro indicação de classificação de veículos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		resetConsultaPeriodicos();
		
		Collection<Long> idsArea = CollectionUtil.getIds(getUsuarioLogado().getConsultor().getAreasQualis());
		if(ValidatorUtil.isEmpty(idsArea)){
			addMensagemErro("Não existem eventos de classificação para serem avaliados.");
			return null;
		}
		
		eventos = getDao(EventoClassificacaoDao.class).findByConsultorAreas(getUsuarioLogado().getId(), TipoProducao.BIBLIOGRAFICA, idsArea);
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Responsável por consultar as áreas de avaliação de um evento de classificação do consultor.
	 * 
	 * @return
	 */
	public String consultarAreas(){
		if(ValidatorUtil.isEmpty(evento))
			areas = new ArrayList<AreaAvaliacao>();
		else
			areas = getDao(EventoClassificacaoDao.class).findAreasByEventoConsultorAreas(evento.getId(), 
						getUsuarioLogado().getId(), CollectionUtil.getIds(getUsuarioLogado().getConsultor().getAreasQualis()));
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Seleciona uma área de avaliação para a classificação do veículo.
	 * 
	 * @param a
	 * @return
	 * @throws Exception 
	 */
	public String selecionarArea(AreaAvaliacao a) throws Exception{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(subtipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		iniciarOperacao();
		
		subtipoProducao = getGenericDao().findByPrimaryKey(subtipoProducao);
		evento = getGenericDao().findByPrimaryKey(evento);
		area = getGenericDao().findByPrimaryKey(a);
		
		estratos = getDao(EstratoDao.class).findListBySubtipos(subtipoProducao.getId());
		
		comissao = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(getUsuarioLogado().getPessoaFisica().getId(), evento.getId(), area.getId());
		
		veiculosEmCash = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoComissao(area.getId(), evento.getId(), null, null, null, subtipoProducao.getId(), comissao.getId(), null, false, new ArrayList<Long>(), null);
		for(int i = 0; i < veiculosEmCash.size(); i++){
			VeiculoPublicacao veiculo = veiculosEmCash.get(i);
			
			if(ValidatorUtil.isNotEmpty(veiculo.getSugestao().getClassificacao().getVeiculoUnificado())){
				VeiculoPublicacao veiculoPrincipal = new VeiculoPublicacao();
				
				if(veiculosEmCash.indexOf(veiculo.getSugestao().getClassificacao().getVeiculoUnificado()) > 0)
					veiculoPrincipal = veiculosEmCash.get(veiculosEmCash.indexOf(veiculo.getSugestao().getClassificacao().getVeiculoUnificado()));
				
				if(ValidatorUtil.isEmpty(veiculoPrincipal.getVeiculosUnificados()))
					veiculoPrincipal.setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
					
				if(!veiculoPrincipal.equals(veiculo) && !veiculoPrincipal.getVeiculosUnificados().contains(veiculo))
					veiculoPrincipal.getVeiculosUnificados().add(veiculo);
				
			}
		}
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		
		return redirect(FORM_INDICAR);
	}
	
	/**
	 * Responsável por recuperar os periodicos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarPeriodicos() throws DAOException{
		erros = new ListaMensagens();
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
		
		if(checkPeriodico)
			ValidatorUtil.validateRequiredFiltroBusca(periodico, "Periódico", erros);

		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		setCamposConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(veiculos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM_INDICAR);
	}
	
	/**
	 * Seta as variáveis para consultar dos periódicos.
	 */
	private void setCamposConsulta() {
		codigoIssn = null;
		nomeTitulo = null;
		idEstrato = null;
		isPeriodico = null;
		
		if(checkIssn)
			codigoIssn = issn;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		if(checkEstrato)
			idEstrato = estrato.getId();
		
		if(checkPeriodico)
			isPeriodico = periodico;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		if(ValidatorUtil.isNotEmpty(veiculos) && ValidatorUtil.isNotEmpty(veiculosEmCash)){
			for(VeiculoPublicacao v : veiculos){
				if(veiculosEmCash.contains(v)){
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).setSelecionado(v.isSelecionado());
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
				}
			}
		}
		
		List<Long> idsVeiculosUnificados = new ArrayList<Long>();	
		if(unificados){
			veiculos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoComissaoApenasUnificados(area.getId(), evento.getId(), comissao.getId());
			for(VeiculoPublicacao v: veiculos){
				if(ValidatorUtil.isNotEmpty(v.getSugestao().getClassificacao().getVeiculoUnificado())){
					idsVeiculosUnificados.add(v.getId());
					if(!idsVeiculosUnificados.contains(v.getSugestao().getClassificacao().getVeiculoUnificado()))
						idsVeiculosUnificados.add(v.getSugestao().getClassificacao().getVeiculoUnificado().getId());					
				}
			}
			if(ValidatorUtil.isNotEmpty(idsVeiculosUnificados)){
				veiculos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoComissao(area.getId(), evento.getId(), 
						codigoIssn, nomeTitulo, idEstrato, subtipoProducao.getId(), comissao.getId(), isPeriodico, true, idsVeiculosUnificados ,getPaginacao());
				
				if(ValidatorUtil.isNotEmpty(veiculos)){
					List<Long> idsVeiculosPrincipal = new ArrayList<Long>();
					
					for(VeiculoPublicacao v : veiculos){
						if(ValidatorUtil.isEmpty(v.getSugestao().getClassificacao().getVeiculoUnificado()) && !idsVeiculosPrincipal.contains(v.getId()))
							idsVeiculosPrincipal.add(v.getId());
						else if(ValidatorUtil.isNotEmpty(v.getSugestao().getClassificacao().getVeiculoUnificado()) 
								&& !idsVeiculosPrincipal.contains(v.getSugestao().getClassificacao().getVeiculoUnificado().getId()))
							idsVeiculosPrincipal.add(v.getSugestao().getClassificacao().getVeiculoUnificado().getId());
					}
				}
			}
			else{
				veiculos.clear();
				veiculos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoComissao(area.getId(), evento.getId(), 
						codigoIssn, nomeTitulo, idEstrato, subtipoProducao.getId(), comissao.getId(), isPeriodico, true, idsVeiculosUnificados ,getPaginacao());
			}
		}
		else{
			veiculos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoComissao(area.getId(), evento.getId(), 
					codigoIssn, nomeTitulo, idEstrato, subtipoProducao.getId(), comissao.getId(), isPeriodico, true, idsVeiculosUnificados ,getPaginacao());
		}
		if(ValidatorUtil.isNotEmpty(veiculos) && ValidatorUtil.isNotEmpty(veiculosEmCash)){
			for(VeiculoPublicacao v : veiculosEmCash){
				if(veiculos.contains(v)){
					veiculos.get(veiculos.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
					veiculos.get(veiculos.indexOf(v)).setSelecionado(v.isSelecionado());
					veiculos.get(veiculos.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
					
					if(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()))
						veiculos.get(veiculos.indexOf(v)).getSugestao().setEstrato(new Estrato());
					else
						veiculos.get(veiculos.indexOf(v)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
				}
			}
		}
		
		for(VeiculoPublicacao v : veiculos){
			if(!v.getSugestao().getClassificacao().isPeriodico()){
				if(v.getSugestao() == null){
					v.setSugestao(new SugestaoClassificacaoVeiculo());
					v.getSugestao().inicializaDados();
				}
				v.getSugestao().setEstrato(new Estrato());
			}
		}
		
		verificaVeiculosPeriodicos();
		
		separarVeiculosUnificados();
	}
	
	/**
	 * 
	 */
	private void verificaVeiculosPeriodicos(){
		boolean considerarTodosPeriodicos = true;
		if(ValidatorUtil.isNotEmpty(veiculos)){
			for(VeiculoPublicacao v : veiculos){
				if(!v.getSugestao().getClassificacao().isPeriodico()){
					considerarTodosPeriodicos = false;
					break;
				}
			}
		}
		this.considerarTodosPeriodicos = considerarTodosPeriodicos;
	}
	
	/**
	 * 
	 */
	public void selecionarTodosVeiculosPeriodicos(){
		if(ValidatorUtil.isNotEmpty(veiculos)){
			for(VeiculoPublicacao v : veiculos){
				v.getSugestao().getClassificacao().setPeriodico(!considerarTodosPeriodicos);
				v.getSugestao().setAlterado(true);
				
				if(!v.getSugestao().getClassificacao().isPeriodico())
					v.getSugestao().setEstrato(new Estrato());
				
				if(v.isUnificado()){
					for(VeiculoPublicacao vp : v.getVeiculosUnificados()){
						vp.getSugestao().getClassificacao().setAlterado(true);
						vp.getSugestao().getClassificacao().setEstrato(v.getSugestao().getEstrato().clone());
						vp.getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
						
						veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
						veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
						veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setAlterado(v.getSugestao().isAlterado());
					}
				}
				
				if(ValidatorUtil.isNotEmpty(veiculosEmCash) && veiculosEmCash.contains(v)){
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
					veiculosEmCash.get(veiculosEmCash.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
				}
			}
			considerarTodosPeriodicos = !considerarTodosPeriodicos;
		}
	}
	
	private void separarVeiculosUnificados() {
		List<VeiculoPublicacao> veiculosUnificados = new ArrayList<VeiculoPublicacao>();
		
		if(checkIssn || checkTitulo){
			List<VeiculoPublicacao> veiculosAux = new ArrayList<VeiculoPublicacao>();
			
			for(VeiculoPublicacao v : veiculos){
				VeiculoPublicacao veiculoUnificado = new VeiculoPublicacao();
				
				if(ValidatorUtil.isNotEmpty(v.getSugestao().getClassificacao().getVeiculoUnificado()))
					veiculoUnificado = veiculosEmCash.get(veiculosEmCash.indexOf(v.getSugestao().getClassificacao().getVeiculoUnificado()));
				else
					veiculoUnificado = v;
				
				if(!veiculosAux.contains(veiculoUnificado))
					veiculosAux.add(veiculoUnificado);
			}
			
			veiculos = new ArrayList<VeiculoPublicacao>();
			veiculos.addAll(veiculosAux);
		}
		
		for(VeiculoPublicacao vp: veiculosEmCash){
			if(ValidatorUtil.isNotEmpty(vp.getSugestao().getClassificacao().getVeiculoUnificado())){
				
				if(veiculos.contains(vp.getSugestao().getClassificacao().getVeiculoUnificado())){
					VeiculoPublicacao veiculoUnificado = veiculos.get(veiculos.indexOf(vp.getSugestao().getClassificacao().getVeiculoUnificado()));
					
					if(ValidatorUtil.isEmpty(veiculoUnificado.getVeiculosUnificados()))
						veiculoUnificado.setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
					
					if(!veiculoUnificado.equals(vp) && !veiculoUnificado.getVeiculosUnificados().contains(vp))
						veiculoUnificado.getVeiculosUnificados().add(vp);
				}
				
				if(!veiculosUnificados.contains(vp))
					veiculosUnificados.add(vp);
			}
		}
	}
	
	
	/**
	 * Responsável por unificar periódicos.
	 * 
	 * @return
	 * @throws Exception
	 */
	public String unificarPeriodicos() throws Exception{
		List<VeiculoPublicacao> veiculosUnificacao = new ArrayList<VeiculoPublicacao>();
		
		for(VeiculoPublicacao vp: veiculosUnificados){
			if(vp.isSelecionado())
				veiculosUnificacao.add(veiculosEmCash.get(veiculosEmCash.indexOf(vp)));
		}
		
		if(ValidatorUtil.isEmpty(veiculosUnificacao) || veiculosUnificacao.size() <= 1){
			addMensagemErro("Para realizar a unificação é necessário selecionar pelo menos dois veículos.");
			return null;
		}
		
		if(ValidatorUtil.isEmpty(veiculosUnificados))
			return null;
		
		int qtdVeiculosPeriodicos = 0;
		VeiculoPublicacao veiculoPrincipal = veiculosEmCash.get(veiculosEmCash.indexOf(veiculosUnificados.get(0)));

		for(VeiculoPublicacao v : veiculosUnificacao){
			if(v.getSugestao().getClassificacao().isPeriodico())
				qtdVeiculosPeriodicos++;
			
			if(v.getSugestao().getEstrato() != null && veiculoPrincipal.getSugestao().getEstrato() != null
				&& veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().getEstrato().getId() != veiculoPrincipal.getSugestao().getEstrato().getId()){
				addMensagemErro("Para realizar a unificação é necessário selecionar apenas veículos com o mesmo estrato.");
				return null;
			}
		}
		
		if(qtdVeiculosPeriodicos != 0 && qtdVeiculosPeriodicos != veiculosUnificacao.size()){
			addMensagemErro("Para realizar a unificação é necessário que todos os veículos sejam considerados como periódicos ou não periódicos.");
			return null;
		}
		
		try {
			//seta os dados do primeiro veiculo selecionado nos veiculos que compoem a unificação
			for(int i = 0; i < veiculosUnificacao.size(); i++){
				VeiculoPublicacao v = veiculosUnificacao.get(i);
				v.getSugestao().setEstrato(veiculoPrincipal.getSugestao().getEstrato().clone());
				v.getSugestao().getClassificacao().setPeriodico(veiculoPrincipal.getSugestao().getClassificacao().isPeriodico());
			}
			
			processador.unificarVeiculosPublicacao(evento, area, subtipoProducao, comissao, veiculoPrincipal, veiculosUnificacao);
			
			for(int i = 0; i < veiculosUnificacao.size(); i++){
				VeiculoPublicacao v = veiculosUnificacao.get(i);
				v.setSelecionado(false);			
				
				if(veiculosEmCash.contains(v)){
					VeiculoPublicacao veiculoEmCash = veiculosEmCash.get(veiculosEmCash.indexOf(v));
					veiculoEmCash.setSelecionado(v.isSelecionado());
					veiculoEmCash.getSugestao().setEstrato(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()) ? null : v.getSugestao().getEstrato().clone());
					veiculoEmCash.getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
					veiculoEmCash.getSugestao().getClassificacao().setVeiculoUnificado(v.getSugestao().getClassificacao().getVeiculoUnificado());
				}			
			}
			
			VeiculoPublicacao veiculoPrincipalEmCash = veiculosEmCash.get(veiculosEmCash.indexOf(veiculoPrincipal));
			veiculoPrincipalEmCash.setSelecionado(veiculoPrincipal.isSelecionado());
			veiculoPrincipalEmCash.getSugestao().setEstrato(ValidatorUtil.isEmpty(veiculoPrincipal.getSugestao().getEstrato()) ? null : veiculoPrincipal.getSugestao().getEstrato().clone());
			veiculoPrincipalEmCash.getSugestao().getClassificacao().setPeriodico(veiculoPrincipal.getSugestao().getClassificacao().isPeriodico());
			veiculoPrincipalEmCash.getSugestao().getClassificacao().setVeiculoUnificado(veiculoPrincipal.getSugestao().getClassificacao().getVeiculoUnificado());			
			
			addMensagemInformacao("Unificação dos veículos realizada com sucesso.");
			
			inicializaVeiculosUnificados();
			
			for(VeiculoPublicacao veiculoCache : veiculosEmCash)
				veiculoCache.setSelecionado(false);
			
			carregarDadosListagem();
			
			return redirect(FORM_INDICAR);
		} catch (Exception e) {
			return null;
		}
	}
	
	/**
	 * Responsável por separar dois periódicos unificados.
	 * @param v
	 * @return
	 * @throws Exception
	 */
	public String desunificarPeriodico(VeiculoPublicacao v) throws Exception{
		processador.desunificarVeiculosPublicacao(v, v.getVeiculosUnificados());
		
		for(int i = 0; i < v.getVeiculosUnificados().size(); i++){
			VeiculoPublicacao veiculoEmCash = veiculosEmCash.get(veiculosEmCash.indexOf(v.getVeiculosUnificados().get(i)));
			
			veiculoEmCash.setSelecionado(false);
			veiculoEmCash.getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
			veiculoEmCash.getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
			veiculoEmCash.getSugestao().getClassificacao().setVeiculoUnificado(new VeiculoPublicacao());
			veiculoEmCash.setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
			
			if(veiculos.contains(veiculoEmCash)){
				VeiculoPublicacao veiculo = veiculos.get(veiculos.indexOf(veiculoEmCash));
				veiculo.setSelecionado(false);
				veiculo.getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
				veiculo.getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
				veiculo.getSugestao().getClassificacao().setVeiculoUnificado(new VeiculoPublicacao());
				veiculo.setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
			}
		}
		
		v.getVeiculosUnificados().clear();
		v.getSugestao().getClassificacao().setVeiculoUnificado(new VeiculoPublicacao());
		v.setSelecionado(false);
		
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
		
		if(veiculos.contains(v))
			veiculos.get(veiculos.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
		
		carregarDadosListagem();
		
		addMensagemInformacao("Remoção da unificação dos veículos realizada com sucesso.");
		
		return redirect(FORM_INDICAR);
	}
	
	public void selecionaVeiculo(VeiculoPublicacao v) throws DAOException, ConfiguracaoAmbienteException{
		veiculos.get(veiculos.indexOf(v)).setSelecionado(v.isSelecionado());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).setSelecionado(v.isSelecionado());
		
		if(v.isSelecionado())
			veiculosUnificados.add(v);
		else
			veiculosUnificados.remove(v);
	}
	
	public void selecionaEstrato(VeiculoPublicacao v) {
		inicializaArquivos();
		
		v.getSugestao().setAlterado(true);
		
		if(v.getSugestao().getEstrato() == null || v.getSugestao().getEstrato().getId() == 0)
			v.getSugestao().setEstrato(new Estrato());
		else
			v.getSugestao().setEstrato(getEstrato(v.getSugestao().getEstrato()));
		
		if(v.isUnificado()){
			for(VeiculoPublicacao vp : v.getVeiculosUnificados()){
				if(veiculos.contains(vp)){
					veiculos.get(veiculos.indexOf(vp)).getSugestao().setAlterado(v.getSugestao().isAlterado());
					veiculos.get(veiculos.indexOf(vp)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
					veiculos.get(veiculos.indexOf(vp)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
				}
				
				veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setAlterado(v.getSugestao().isAlterado());
				veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
				veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
			}
		}
		
		if(veiculos.contains(v)){
			veiculos.get(veiculos.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
			veiculos.get(veiculos.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
			veiculos.get(veiculos.indexOf(v)).getSugestao().setEstrato(getEstrato(v.getSugestao().getEstrato().clone()));
			veiculos.get(veiculos.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
		}
		
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
	}
	
	public void selecionaPeriodico(VeiculoPublicacao v) {
		v.getSugestao().setAlterado(true);
		
		if(!v.getSugestao().getClassificacao().isPeriodico())
			v.getSugestao().setEstrato(new Estrato());
		else{
			if(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()))
				v.getSugestao().setEstrato(new Estrato());
			
			if(v.isUnificado()){
				for(VeiculoPublicacao vp : v.getVeiculosUnificados()){
					vp.getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
					vp.getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
					vp.getSugestao().setAlterado(v.getSugestao().isAlterado());
				}
			}
		}
		
		if(v.isUnificado()){
			for(VeiculoPublicacao vp : v.getVeiculosUnificados()){
				if(veiculos.contains(vp)){
					veiculos.get(veiculos.indexOf(vp)).getSugestao().setAlterado(v.getSugestao().isAlterado());
					veiculos.get(veiculos.indexOf(vp)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
					veiculos.get(veiculos.indexOf(vp)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
				}
				
				veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
				veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setAlterado(v.getSugestao().isAlterado());
				veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setEstrato(getEstrato(v.getSugestao().getEstrato().clone()));
			}
		}
		
		if(veiculos.contains(v)){
			veiculos.get(veiculos.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
			veiculos.get(veiculos.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
			veiculos.get(veiculos.indexOf(v)).getSugestao().setEstrato(getEstrato(v.getSugestao().getEstrato().clone()));
			veiculos.get(veiculos.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
		}
		
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setAlterado(v.getSugestao().isAlterado());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().setEstrato(v.getSugestao().getEstrato().clone());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
		veiculosEmCash.get(veiculosEmCash.indexOf(v)).setVeiculosUnificados(v.getVeiculosUnificados());
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public String exportarArquivo() throws Exception{
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		veiculos.addAll(veiculosEmCash);
		
		if(ValidatorUtil.isNotEmpty(veiculos)){
			for(VeiculoPublicacao v : veiculos){
				if(this.veiculos.contains(v))
					veiculos.set(veiculos.indexOf(v), this.veiculos.get(this.veiculos.indexOf(v)));
			}
		}
		
		List<VeiculoPublicacao> veiculosUnificados = new ArrayList<VeiculoPublicacao>();
		
		for(VeiculoPublicacao v: veiculos)
			if(ValidatorUtil.isNotEmpty(v.getVeiculosUnificados()))
				veiculosUnificados.addAll(v.getVeiculosUnificados());
		
		veiculos.removeAll(veiculosUnificados);
		
		setRelatorioComissao();
		gerarRelatorio(evento, area, subtipoProducao, veiculos);
		
		return redirect(FORM_INDICAR);
	}
	
	/**
	 * Anexa um documento que representa um arquivo xls com os índices dos veículos.
	 * 
	 * @return
	 * @throws Exception 
	 * @throws BiffException 
	 */
	public String importarArquivo() throws Exception{
		Map<Long, DadosVeiculoExtracao> dados = getConteudoRelatorio();
		
		if(isExisteMensagensErro())
			return null;
		
		if(ValidatorUtil.isEmpty(dados)) {
			addMensagemErro("Este não é um arquivo válido para realizar a importação das classificações.");
			return null;
		}
		
		for(int i = 0; i < veiculosEmCash.size(); i++){
			VeiculoPublicacao v = veiculosEmCash.get(i);
			
			v.getSugestao().setAlterado(true);
			
			if(dados.containsKey(v.getId())){
				DadosVeiculoExtracao linhaDadosExtracao = dados.get(v.getId());
				
				if(ValidatorUtil.isEmpty(linhaDadosExtracao.getEstrato())){
					v.getSugestao().setEstrato(new Estrato());
					v.getSugestao().getClassificacao().setPeriodico(linhaDadosExtracao.isPeriodico());
				}
				else{
					for(Estrato e : estratos){
						if(StringUtil.trim(e.getSigla()).equals(linhaDadosExtracao.getEstrato())){
							v.getSugestao().setEstrato(e.clone());
							v.getSugestao().getClassificacao().setPeriodico(linhaDadosExtracao.isPeriodico());
							break;
						}
					}
					
					if(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()))
						v.getSugestao().setEstrato(new Estrato());
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(veiculosEmCash) && ValidatorUtil.isNotEmpty(veiculos)){
			for(VeiculoPublicacao v : veiculosEmCash){
				if(veiculos.contains(v)){
					veiculos.get(veiculos.indexOf(v)).getSugestao().setAlterado(true);
					veiculos.get(veiculos.indexOf(v)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
					veiculos.get(veiculos.indexOf(v)).getSugestao().setEstrato(getEstrato(v.getSugestao().getEstrato().clone()));
				}
			}
		}
		
		addMensagemAviso("Atenção: confira os dados abaixo e clique em salvar, antes de prosseguir.");
		
		return null;
	}
	
	/**
	 * Responsável por cadastrar uma indicação de classificação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			List<VeiculoPublicacao> veiculosSalvar = new ArrayList<VeiculoPublicacao>();
			
			if(ValidatorUtil.isNotEmpty(veiculosEmCash)){
				for(VeiculoPublicacao v : veiculosEmCash){
					if(!v.getSugestao().getClassificacao().isPeriodico())
						v.getSugestao().setEstrato(new Estrato());
					
					if(veiculos.contains(v))
						veiculosEmCash.set(veiculosEmCash.indexOf(v), veiculos.get(veiculos.indexOf(v)));
					
					if(v.isUnificado()){
						for(VeiculoPublicacao vp: v.getVeiculosUnificados()){
							veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().setEstrato((ValidatorUtil.isEmpty(v.getSugestao().getEstrato())) ? null : v.getSugestao().getEstrato().clone());
							veiculosEmCash.get(veiculosEmCash.indexOf(vp)).getSugestao().getClassificacao().setPeriodico(v.getSugestao().getClassificacao().isPeriodico());
						}
					}
					
					if(v.getSugestao().isAlterado())
						veiculosSalvar.add(v);
				}
			}
			
			if(ValidatorUtil.isNotEmpty(veiculosSalvar)){
				processador.sugerirClassificacoes(evento, area, subtipoProducao, comissao, veiculosSalvar);
				
				for(VeiculoPublicacao v : veiculosEmCash){
					v.getSugestao().setAlterado(false);
					
					if(ValidatorUtil.isEmpty(v.getSugestao().getEstrato()))
						v.getSugestao().setEstrato(new Estrato());
					
					if(veiculosSalvar.contains(v))
						v.getSugestao().setId(veiculosSalvar.get(veiculosSalvar.indexOf(v)).getSugestao().getId());
				}
			}
			
			addMensagemInformacao(MensagensArquitetura.INFORMACOES_SALVAS_COM_SUCESSO);
			
			carregarDadosListagem();
			
			return null;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public void calculaIndices(){
		estatistica = new CalculoEstatisticaQualis(veiculosEmCash);
	}
	
	public Estrato getEstrato(Estrato estrato){
		return ValidatorUtil.isNotEmpty(estrato) ? CloneUtil.clone(estratos.get(estratos.indexOf(estrato))) : new Estrato();
	}
	
	/**
	 * Recupera os eventos de classificação que o consultor está envolvido.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public Collection<SelectItem> getEventosClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(eventos, "id", "nome");
	}
	
	public Collection<SelectItem> getEstratos() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(estratos, "id", "sigla");
	}
	
	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public boolean isCheckIssn() {
		return checkIssn;
	}

	public void setCheckIssn(boolean checkIssn) {
		this.checkIssn = checkIssn;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckPeriodico() {
		return checkPeriodico;
	}

	public void setCheckPeriodico(boolean checkPeriodico) {
		this.checkPeriodico = checkPeriodico;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public boolean isCheckEstrato() {
		return checkEstrato;
	}

	public void setCheckEstrato(boolean checkEstrato) {
		this.checkEstrato = checkEstrato;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}

	public void setEstratos(List<Estrato> estratos) {
		this.estratos = estratos;
	}
	
	public Boolean getPeriodico() {
		return periodico;
	}

	public void setPeriodico(Boolean periodico) {
		this.periodico = periodico;
	}

	public CalculoEstatisticaQualis getEstatistica() {
		return estatistica;
	}

	public void setEstatistica(CalculoEstatisticaQualis estatistica) {
		this.estatistica = estatistica;
	}

	public boolean isConsiderarTodosPeriodicos() {
		return considerarTodosPeriodicos;
	}

	public void setConsiderarTodosPeriodicos(boolean considerarTodosPeriodicos) {
		this.considerarTodosPeriodicos = considerarTodosPeriodicos;
	}

	public boolean isUnificados() {
		return unificados;
	}

	public void setUnificados(boolean unificados) {
		this.unificados = unificados;
	}
	
}