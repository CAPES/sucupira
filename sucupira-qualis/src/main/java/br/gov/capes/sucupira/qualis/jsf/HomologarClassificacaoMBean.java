package br.gov.capes.sucupira.qualis.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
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
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.EstratoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.CalculoEstatisticaQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.DocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorDocumentoQualis;
import br.gov.capes.sucupira.qualis.relatorio.DadosVeiculoExtracao;

/**
 * Responsável por realizar as operações que envolve a homologação das classificações de veículos.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarClassificacaoMBean extends AbstractRelatorioClassificacao{
	
	private final static String TRANSACAO = "qualis_homologarClassificacao_gerenciar";
	
	private final static String HOMOLOGAR = "/gestao_qualis/homologarClassificacao/homologarClassificacao";
	
	@EJB
	protected ProcessadorDocumentoQualis processadorDocumento;
	
	@EJB
	private ProcessadorClassificacaoVeiculo processador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para a classificação dos veículos. */
	private AreaAvaliacao area;
	
	private SubtipoProducao subtipoProducao;
	
	private Estrato estrato;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private boolean checkEstrato;
	
	private boolean checkPeriodico;
	
	private boolean buscaUnificados;
	
	private String issn;
	
	private String titulo;
	
	private boolean periodico;
	
	private String codigoIssn = null;
	private String nomeTitulo = null;
	private Long idEstrato = null;
	private Boolean isPeriodico = null;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	private List<Estrato> estratos;
	
	private List<ClassificacaoVeiculo> classificacoes;
	
	private List<ClassificacaoVeiculo> classificacoesEmCash;
	
	private Map<VeiculoPublicacao, ClassificacaoVeiculo> mapaVeiculosClassificacoes;
	
	private UploadedFile anexoCriteriosAvaliacao;
	
	private Arquivo criteriosAvaliacao;
	
	private CalculoEstatisticaQualis estatistica;
	
	private boolean considerarTodosPeriodicos;
	
	private Arquivo documentoXls;
	
	private String dataDocumentoXls;
	
	private boolean existeDocumentoXls;
	
	private Arquivo documentoXlsDav;
	
	private String dataDocumentoXlsDav;
	
	private boolean existeDocumentoXlsDav;
	
	private List<ClassificacaoVeiculo> classificacoesUnificadas;
	
	/**
	 * Construtor padrão.
	 */
	public HomologarClassificacaoMBean(){
		reset();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		subtipoProducao = new SubtipoProducao();
		
		estratos = new ArrayList<Estrato>();
		classificacoes = new ArrayList<ClassificacaoVeiculo>();
		classificacoesEmCash = new ArrayList<ClassificacaoVeiculo>();
		
		considerarTodosPeriodicos = true;
		
		criteriosAvaliacao = null;
		existeDocumentoXls = false;
		existeDocumentoXlsDav = false;
		dataDocumentoXls = new String();
		dataDocumentoXlsDav = new String();
		
		inicializaArquivos();
		inicializaClassificacoesUnificadas();
	}
	
	/**
	 * Inicializa os objetos da consulta.
	 */
	private void resetConsulta(){
		checkIssn = false;
		checkTitulo = false;
		checkEstrato = false;
		checkPeriodico = false;
		buscaUnificados = false;
		
		issn = new String();
		titulo = new String();
		estrato = new Estrato();
		
		setPaginacao(new PaginacaoListagem(1));
		
		classificacoes = new ArrayList<ClassificacaoVeiculo>();
		mapaVeiculosClassificacoes = new HashMap<VeiculoPublicacao, ClassificacaoVeiculo>();
	}
	
	/**
	 * Responsável por redirecionar para a homologação das classificações de veículos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		resetConsulta();
		
		area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		eventos = getDao(EventoClassificacaoDao.class).findByAreaTipoProducao(area.getId(),TipoProducao.BIBLIOGRAFICA);
		
		return redirect(HOMOLOGAR);
	}
	
	private void inicializaClassificacoesUnificadas(){
		classificacoesUnificadas = new ArrayList<ClassificacaoVeiculo>();
	}
	
	public ClassificacaoVeiculo getClassificacaoEmCashByVeiculo(VeiculoPublicacao v){
		for(int i = 0; i < classificacoesEmCash.size(); i++){
			ClassificacaoVeiculo c = classificacoesEmCash.get(i);
			
			if(c.getVeiculo().equals(v))
				return c;
		}
		return null;
	}
	
	/**
	 * Responsável por realizar a consulta das classificações de veículos.
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public String consultar() throws DAOException, ServicoDocumentosException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		ValidatorUtil.validateRequired(subtipoProducao, "Tipo de Produção", lista);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", lista);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		
		if(checkPeriodico)
			ValidatorUtil.validateRequiredFiltroBusca(periodico, "Periódico", erros);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		if(ValidatorUtil.isNotEmpty(evento)){
			if(ValidatorUtil.isEmpty(classificacoesEmCash))
				classificacoesEmCash = getDao(ClassificacaoVeiculoDao.class).findGeral(null, null, null, null, area.getId(), evento.getId(), subtipoProducao.getId(), getSituacoes(),false, new ArrayList<Long>(), null);
			else
				if(!classificacoesEmCash.get(0).getFaseEvento().getEvento().equals(evento))
					classificacoesEmCash = getDao(ClassificacaoVeiculoDao.class).findGeral(null, null, null, null, area.getId(), evento.getId(), subtipoProducao.getId(), getSituacoes(),false, new ArrayList<Long>(), null);
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash)){
			for(int i = 0; i < classificacoesEmCash.size(); i++){
				ClassificacaoVeiculo c = classificacoesEmCash.get(i);
				
				if(ValidatorUtil.isNotEmpty(c.getVeiculoUnificado())){
					ClassificacaoVeiculo classificacaoPrincipal = getClassificacaoEmCashByVeiculo(c.getVeiculoUnificado());
					
					if(ValidatorUtil.isNotEmpty(classificacaoPrincipal)){
						if(ValidatorUtil.isEmpty(classificacaoPrincipal.getVeiculo().getVeiculosUnificados()))
							classificacaoPrincipal.getVeiculo().setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
							
						if(!classificacaoPrincipal.getVeiculo().equals(c.getVeiculo()) && !classificacaoPrincipal.getVeiculo().getVeiculosUnificados().contains(c.getVeiculo()))
							classificacaoPrincipal.getVeiculo().getVeiculosUnificados().add(c.getVeiculo());
					}
				}
			}
		}
		
		mapaVeiculosClassificacoes = new HashMap<VeiculoPublicacao, ClassificacaoVeiculo>();
		for(ClassificacaoVeiculo c : classificacoesEmCash)
			mapaVeiculosClassificacoes.put(c.getVeiculo(), c);
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash)){
			for(ClassificacaoVeiculo c : classificacoesEmCash){
				calculaNotaComissao(c);
				c.getVeiculo().setClassificacao(c);
			}
		}
		
		setCamposConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(classificacoes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		recuperaDocumentos();
		
		return redirect(HOMOLOGAR);
	}
	
	/**
	 * Seta as variáveis para consultar dos veículos.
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
		if(ValidatorUtil.isNotEmpty(classificacoes) && ValidatorUtil.isNotEmpty(classificacoesEmCash)){
			for(ClassificacaoVeiculo c : classificacoes){
				if(classificacoesEmCash.contains(c)){
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setAlterado(c.isAlterado());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).getVeiculo().setSelecionado(c.getVeiculo().isSelecionado());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setPeriodico(c.isPeriodico());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setEstrato(c.getEstrato().clone());
				}
			}
		}
		
		List<Long> idsVeiculosUnificados = new ArrayList<Long>();
		if(buscaUnificados){
			classificacoes = getDao(ClassificacaoVeiculoDao.class).findClassificacoesVeiculosUnificados(codigoIssn, nomeTitulo, idEstrato, isPeriodico, area.getId(),  evento.getId(), subtipoProducao.getId(),  getSituacoes());
			for(ClassificacaoVeiculo c : classificacoes){
				if(ValidatorUtil.isNotEmpty(c.getVeiculoUnificado().getId())){
					idsVeiculosUnificados.add(c.getVeiculo().getId());
					if(!idsVeiculosUnificados.contains(c.getVeiculoUnificado().getId()))
						idsVeiculosUnificados.add(c.getVeiculoUnificado().getId());					
				}
			}
			if (ValidatorUtil.isNotEmpty(idsVeiculosUnificados)){
				classificacoes = getDao(ClassificacaoVeiculoDao.class).findGeral(codigoIssn, nomeTitulo, idEstrato, isPeriodico, area.getId(), evento.getId(), subtipoProducao.getId(), getSituacoes(),true, idsVeiculosUnificados, getPaginacao());
			}
		}
		else {
			classificacoes = getDao(ClassificacaoVeiculoDao.class).findGeral(codigoIssn, nomeTitulo, idEstrato, isPeriodico, area.getId(), evento.getId(), subtipoProducao.getId(), getSituacoes(),true, idsVeiculosUnificados, getPaginacao());
		}
		if(ValidatorUtil.isNotEmpty(classificacoes) && ValidatorUtil.isNotEmpty(classificacoesEmCash)){
			for(ClassificacaoVeiculo c : classificacoesEmCash){
				if(classificacoes.contains(c)){
					classificacoes.get(classificacoes.indexOf(c)).setAlterado(c.isAlterado());
					classificacoes.get(classificacoes.indexOf(c)).getVeiculo().setSelecionado(c.getVeiculo().isSelecionado());
					classificacoes.get(classificacoes.indexOf(c)).setPeriodico(c.isPeriodico());
					classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
				}
			}
		}
		
		for(ClassificacaoVeiculo c : classificacoes)
			if(!c.isPeriodico())
				c.setEstrato(new Estrato());
		
		calculaDadosComissaoCoordenador();
		
		if(ValidatorUtil.isNotEmpty(classificacoes) && ValidatorUtil.isNotEmpty(classificacoesEmCash)){
			for(ClassificacaoVeiculo c : classificacoes){
				if(classificacoesEmCash.contains(c)){
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setNotaComissao(c.getNotaComissao());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setNotasComissao(c.getNotasComissao());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setPeriodico(c.isPeriodico());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setSugestoesClassificacao(c.getSugestoesClassificacao());
					c.getVeiculo().setClassificacao(c);
				}
			}
		}
		
		verificaVeiculosPeriodicos();
		
		separarClassificacoesUnificadas();
	}
	
	/**
	 * Responsável por verificar se todos os veículos são considerados periódicos.
	 */
	private void verificaVeiculosPeriodicos(){
		boolean considerarTodosPeriodicos = true;
		if(ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c: classificacoes){
				if(!c.isPeriodico()){
					considerarTodosPeriodicos = false;
					break;
				}
			}
		}
		this.considerarTodosPeriodicos = considerarTodosPeriodicos;
	}
	
	/**
	 * Responsável por selecionar todos os veículos como periódico ou não periódico.
	 */
	public void selecionarTodosVeiculosPeriodicos(){
		if(ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c: classificacoes){
				c.setPeriodico(!considerarTodosPeriodicos);
				c.setAlterado(true);
				
				if(!c.isPeriodico())
					c.setEstrato(new Estrato());
				
				if(c.getVeiculo().isUnificado()){
					for(VeiculoPublicacao v : c.getVeiculo().getVeiculosUnificados()){
						v.getClassificacao().setAlterado(true);
						v.getClassificacao().setEstrato(c.getEstrato().clone());
						v.getClassificacao().setPeriodico(c.isPeriodico());
						
						classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setEstrato(c.getEstrato().clone());
						classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setPeriodico(c.isPeriodico());
						classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setAlterado(c.isAlterado());
					}
				}
				
				if(ValidatorUtil.isNotEmpty(classificacoesEmCash) && classificacoesEmCash.contains(c)){
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setEstrato(c.getEstrato().clone());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setPeriodico(c.isPeriodico());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setAlterado(c.isAlterado());
					classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).getVeiculo().setVeiculosUnificados(c.getVeiculo().getVeiculosUnificados());
				}
			}
			considerarTodosPeriodicos = !considerarTodosPeriodicos;
		}
	}
	
	/**
	 * Responsável por calcular as notas da comissão e as sugestões para o coordenador.
	 */
	private void calculaDadosComissaoCoordenador(){
		if(ValidatorUtil.isNotEmpty(classificacoes))
			for(ClassificacaoVeiculo c : classificacoes)
				calculaNotaComissao(c);
	}
	
	/**
	 * Recupera a média das notas informadas pela comissão.
	 * 
	 * @param c
	 * @return
	 */
	private void calculaNotaComissao(ClassificacaoVeiculo c){
		String nota = new String();
		
		if(ValidatorUtil.isNotEmpty(c.getSugestoesClassificacao())){
			c.setNotasComissao(new ArrayList<String>());
			
			for(SugestaoClassificacaoVeiculo s : c.getSugestoesClassificacao()){
				nota = new String();
				
				if(ValidatorUtil.isNotEmpty(s.getEstrato()) && ValidatorUtil.isNotEmpty(s.getEstrato().getValor()))
					nota = StringUtil.trim(s.getEstrato().getSigla());
				
				if(ValidatorUtil.isNotEmpty(nota) && !c.getNotasComissao().contains(nota))
					c.getNotasComissao().add(nota);
			}
			
			Collections.sort(c.getNotasComissao());
			
			nota = new String();
			int i = 0;
			
			for(String n : c.getNotasComissao()){
				i++;
				
				nota += n;
				
				if(i < c.getNotasComissao().size())
					nota += " - ";
			}
		}
		
		c.setNotaComissao(ValidatorUtil.isNotEmpty(nota) ? nota : " - ");
	}
	
	/**
	 * Responsável por aceitar as classificações informadas pela comissão.
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws SQLException 
	 */
	public String aceitarSugestoesComissao() throws NegocioException, DAOException, SQLException{
		int qtdSemSugestoes = 0;
		for(ClassificacaoVeiculo c : classificacoesEmCash){
			if(ValidatorUtil.isEmpty(c.getSugestoesClassificacao()))
				qtdSemSugestoes++;
		}
		if(qtdSemSugestoes == classificacoesEmCash.size()){
			addMensagemAviso("Não há classificações sugeridas pela comissão.");
			return null;
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash))
			for(ClassificacaoVeiculo c : classificacoesEmCash)
				sugereNotasCoordenador(c);
		
		if(ValidatorUtil.isNotEmpty(classificacoes))
			for(ClassificacaoVeiculo c : classificacoes)
				sugereNotasCoordenador(c);
		
		processador.salvarClassificacoes(classificacoesEmCash);
		
		addMensagemInformacao("As classificações sugeridas pela comissão foram salvas com sucesso.");
		
		return null;
	}
	
	/**
	 * Sugere uma nota para o coordenador de área avaliar, desde que apenas um consultor tenha classificado o veículo.
	 */
	private void sugereNotasCoordenador(ClassificacaoVeiculo c){
		if(ValidatorUtil.isNotEmpty(c.getSugestoesClassificacao()) && ValidatorUtil.isNotEmpty(c.getNotasComissao()) && c.getNotasComissao().size() == 1 && c.isPeriodico()){
			for(SugestaoClassificacaoVeiculo s : c.getSugestoesClassificacao()){
				if(ValidatorUtil.isNotEmpty(s.getEstrato())){
					c.setEstrato(s.getEstrato().clone());
					break;
				}
				else
					c.setEstrato(new Estrato());
			}
		}
		
		if(!c.isPeriodico())
			c.setEstrato(new Estrato());
	}
	
	public void calculaIndices(){
		estatistica = new CalculoEstatisticaQualis(classificacoesEmCash);
	}
	
	/**
	 * Responsável por salvar as classificações de veículos informadas pelo coordenador de área.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 */
	public String salvar() throws DAOException, ServicoDocumentosException, SQLException{
		try {
			checkTransacao(TRANSACAO);
			
			List<ClassificacaoVeiculo> classificacoesUnificadas = new ArrayList<ClassificacaoVeiculo>();
			
			for(ClassificacaoVeiculo c : classificacoes){
				if(c.getVeiculo().isUnificado()){
					for(VeiculoPublicacao vp: c.getVeiculo().getVeiculosUnificados()){
						vp.getClassificacao().setEstrato(c.getEstrato().clone());
						vp.getClassificacao().setPeriodico(c.isPeriodico());
						
						classificacoesUnificadas.add(vp.getClassificacao());
					}
				}
			}
			
			salvar(classificacoesEmCash);
			
			atualizaClassificacoesBanco(classificacoes);
			
			if(ValidatorUtil.isNotEmpty(classificacoesUnificadas)){
				processador.salvarClassificacoes(classificacoesUnificadas);
				atualizaClassificacoesBanco(classificacoesUnificadas);
			}
			
			addMensagemInformacao(MensagensArquitetura.INFORMACOES_SALVAS_COM_SUCESSO);
			
			carregarDadosListagem();
			
			return null;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	private void salvar(List<ClassificacaoVeiculo> classificacoes) throws NegocioException, DAOException, SQLException{
		List<ClassificacaoVeiculo> classificacoesSalvar = new ArrayList<ClassificacaoVeiculo>();
		
		for(ClassificacaoVeiculo c : classificacoes){
			if(!c.isPeriodico())
				c.setEstrato(new Estrato());
			
			if(c.isAlterado())
				classificacoesSalvar.add(c);
		}
		
		processador.salvarClassificacoes(classificacoesSalvar);
		
		for(ClassificacaoVeiculo c : classificacoes)
			c.setAlterado(false);
	}
	
	/**
	 * Responsável por homologar as classificações de veículos informadas pelo coordenador de área.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws SQLException 
	 */
	public String cadastrar() throws DAOException, SQLException{
		try {
			checkTransacao(TRANSACAO);
			
			if(criteriosAvaliacao == null){
				addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Critérios de Avaliação");
				return null;
			}
			
			processador.homologarClassificacoes(classificacoesEmCash);
			
			addMensagemInformacao("Homologação das classificações de veículo foi realizada com sucesso.");
			
			finalizarOperacao();
			
			carregarDadosListagem();
			
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaSubtipoProducao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		evento = new EventoClassificacao();
		classificacoes = new ArrayList<ClassificacaoVeiculo>();
		estratos = getDao(EstratoDao.class).findListBySubtipos((long)e.getNewValue());
	}
	
	/**
	 * Seleciona a classificação para a unificação.
	 * 
	 * @param c
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaClassificacao(ClassificacaoVeiculo c) throws DAOException, ConfiguracaoAmbienteException{
		classificacoes.get(classificacoes.indexOf(c)).getVeiculo().setSelecionado(c.getVeiculo().isSelecionado());
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).getVeiculo().setSelecionado(c.getVeiculo().isSelecionado());
		
		if(c.getVeiculo().isSelecionado())
			classificacoesUnificadas.add(c);
		else
			classificacoesUnificadas.remove(c);
	}
	
	/**
	 * 
	 * @param c
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaEstrato(ClassificacaoVeiculo c) throws DAOException, ConfiguracaoAmbienteException{
		inicializaArquivos();
		
		c.setAlterado(true);
		
		if(ValidatorUtil.isEmpty(c.getEstrato())){
			c.setEstrato(new Estrato());
		}else{
			for(Estrato e : estratos){
				if(c.getEstrato().equals(e)){
					c.setEstrato(e.clone());
					break;
				}
			}
		}
		
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setAlterado(c.isAlterado());
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setEstrato(c.getEstrato().clone());
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setPeriodico(c.isPeriodico());
		
		if(c.getVeiculo().isUnificado()){
			for(VeiculoPublicacao v : c.getVeiculo().getVeiculosUnificados()){
				classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setAlterado(c.isAlterado());
				classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setEstrato(c.getEstrato().clone());
				classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setPeriodico(c.isPeriodico());
			}
		}
	}
	
	public void selecionaPeriodico(ClassificacaoVeiculo c) {
		c.setAlterado(true);
		
		if(!c.isPeriodico()){
			c.setEstrato(new Estrato());
			
			if(classificacoes.contains(c))
				classificacoes.set(classificacoes.indexOf(c), c);
		}
		else{
			sugereNotasCoordenador(c);
			
			if(c.getVeiculo().isUnificado()){
				for(VeiculoPublicacao v : c.getVeiculo().getVeiculosUnificados()){
					v.getClassificacao().setEstrato(c.getEstrato().clone());
					v.getClassificacao().setPeriodico(c.isPeriodico());
				}
			}
		}
		
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setAlterado(c.isAlterado());
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setEstrato(c.getEstrato().clone());
		classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setPeriodico(c.isPeriodico());
		
		if(c.getVeiculo().isUnificado()){
			for(VeiculoPublicacao v : c.getVeiculo().getVeiculosUnificados()){
				classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setAlterado(c.isAlterado());
				classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setEstrato(c.getEstrato().clone());
				classificacoesEmCash.get(classificacoesEmCash.indexOf(v.getClassificacao())).setPeriodico(c.isPeriodico());
			}
		}
	}
	
	/**
	 * Responsável por realizar a operação de unificar.
	 * 
	 * @throws Exception
	 */
	private void unificar() throws Exception{
		List<ClassificacaoVeiculo> classificacoesUnificadas = new ArrayList<ClassificacaoVeiculo>();
		
		for(ClassificacaoVeiculo cv: this.classificacoesUnificadas){
			if(cv.getVeiculo().isSelecionado())
				classificacoesUnificadas.add(classificacoesEmCash.get(classificacoesEmCash.indexOf(cv)));
		}
		
		if(ValidatorUtil.isEmpty(classificacoesUnificadas) || classificacoesUnificadas.size() <= 1){
			String msg = "Para realizar a unificação é necessário selecionar pelo menos dois veículos.";
			if(!erros.toListString().contains(msg))
				erros.addErro(msg);
			return;
		}
		
		int qtdVeiculosPeriodicos = 0;
		ClassificacaoVeiculo classificacaoPrincipal = classificacoesUnificadas.get(classificacoesUnificadas.indexOf(this.classificacoesUnificadas.get(0)));
		
		for(ClassificacaoVeiculo c : classificacoesUnificadas){
			if(c.isPeriodico())
				qtdVeiculosPeriodicos++;
			
			if(c.getEstrato().getId() != classificacaoPrincipal.getEstrato().getId()){
				String msg = "Para realizar a unificação é necessário selecionar apenas veículos com o mesmo estrato.";
				if(!erros.toListString().contains(msg))
					erros.addErro(msg);
				return;
			}
		}
		
		if(qtdVeiculosPeriodicos != 0 && qtdVeiculosPeriodicos != classificacoesUnificadas.size()){
			String msg = "Para realizar a unificação é necessário que todos os veículos sejam considerados como periódicos ou não periódicos.";
			if(!erros.toListString().contains(msg))
				erros.addErro(msg);
			return;
		}
		
		try {
			processador.unificarVeiculosPublicacao(classificacaoPrincipal, classificacoesUnificadas);
			
			for(ClassificacaoVeiculo c : classificacoesUnificadas){
				c.getVeiculo().setSelecionado(false);
				c.getVeiculo().setClassificacao(c);
			}
			
			classificacaoPrincipal.getVeiculo().setSelecionado(false);
			classificacaoPrincipal.getVeiculo().setClassificacao(classificacaoPrincipal);
			
			inicializaClassificacoesUnificadas();
			
			for(ClassificacaoVeiculo classificacaoCache : classificacoesEmCash)
				classificacaoCache.getVeiculo().setSelecionado(false);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
		}
	}
	
	public String unificarPeriodicos() throws Exception{
		checkTransacao(TRANSACAO);
		
		try {
			erros = new ListaMensagens();
			
			unificar();
			
			if(!erros.isEmpty())
				addMensagens(erros);
			else
				addMensagemInformacao("Veículos unificados com sucesso.");
			
			carregarDadosListagem();
			
			return redirect(HOMOLOGAR);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public String desunificarPeriodicos(ClassificacaoVeiculo classificacao) throws DAOException, ServicoDocumentosException{
		checkTransacao(TRANSACAO);
		
		processador.desunificarVeiculosPublicacao(classificacao, classificacao.getVeiculo().getVeiculosUnificados());
		
		for(int i = 0; i < classificacao.getVeiculo().getVeiculosUnificados().size(); i++){
			VeiculoPublicacao vp = classificacao.getVeiculo().getVeiculosUnificados().get(i);
			ClassificacaoVeiculo classificacaoEmCash = classificacoesEmCash.get(classificacoesEmCash.indexOf(vp.getClassificacao()));
			
			classificacaoEmCash.setVeiculoUnificado(new VeiculoPublicacao());
			classificacaoEmCash.setEstrato(classificacao.getEstrato().clone());
			classificacaoEmCash.setPeriodico(classificacao.isPeriodico());
			classificacaoEmCash.getVeiculo().setSelecionado(false);
			classificacaoEmCash.getVeiculo().setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
			
			if(classificacoes.contains(classificacaoEmCash)){
				ClassificacaoVeiculo c = classificacoes.get(classificacoes.indexOf(classificacaoEmCash));
				c.setVeiculoUnificado(new VeiculoPublicacao());
				c.setEstrato(classificacao.getEstrato().clone());
				c.setPeriodico(classificacao.isPeriodico());
				c.getVeiculo().setSelecionado(false);
				c.getVeiculo().setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
			}
		}
		
		classificacao.getVeiculo().getVeiculosUnificados().clear();
		classificacao.getVeiculo().setSelecionado(false);
		
		classificacoesEmCash.get(classificacoesEmCash.indexOf(classificacao)).getVeiculo().setVeiculosUnificados(classificacao.getVeiculo().getVeiculosUnificados());
		
		if(classificacoes.contains(classificacao))
			classificacoes.get(classificacoes.indexOf(classificacao)).getVeiculo().setVeiculosUnificados(classificacao.getVeiculo().getVeiculosUnificados());
		
		carregarDadosListagem();
		
		addMensagemInformacao("Remoção da unificação dos veículos realizada com sucesso.");
		
		return redirect(HOMOLOGAR);
	}
	
	private void separarClassificacoesUnificadas() {
		if(checkIssn || checkTitulo){
			List<ClassificacaoVeiculo> classificacoesAux = new ArrayList<ClassificacaoVeiculo>();
			
			for(ClassificacaoVeiculo c : classificacoes){
				ClassificacaoVeiculo classificacaoUnificada = new ClassificacaoVeiculo();
				
				if(ValidatorUtil.isNotEmpty(c.getVeiculoUnificado()))
					classificacaoUnificada = getClassificacaoEmCashByVeiculo(c.getVeiculoUnificado());
				else
					classificacaoUnificada = c;
				
				if(classificacaoUnificada != null && !classificacoesAux.contains(classificacaoUnificada))
					classificacoesAux.add(classificacaoUnificada);
			}
			
			classificacoes = new ArrayList<ClassificacaoVeiculo>();
			classificacoes.addAll(classificacoesAux);
			
			getPaginacao().setTotalRegistros(classificacoes.size());
		}
		
		for(ClassificacaoVeiculo classificacaoCache: classificacoesEmCash){
			if(ValidatorUtil.isNotEmpty(classificacaoCache.getVeiculoUnificado())){				
				for(ClassificacaoVeiculo c : classificacoes) {
					if(c.getVeiculo().getId() == classificacaoCache.getVeiculoUnificado().getId()) {
						if(ValidatorUtil.isEmpty(c.getVeiculo().getVeiculosUnificados()))
							c.getVeiculo().setVeiculosUnificados(new ArrayList<VeiculoPublicacao>());
						
						if(!c.getVeiculo().equals(classificacaoCache.getVeiculo()) && !c.getVeiculo().getVeiculosUnificados().contains(classificacaoCache.getVeiculo()))
							c.getVeiculo().getVeiculosUnificados().add(classificacaoCache.getVeiculo());						
					}
				}
			}
		}
	}
	
	/**
	 * Recupera os documentos associados a classificação dos veículos.
	 * 
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 * 
	 * @throws Exception
	 */
	private void recuperaDocumentos() throws DAOException, ServicoDocumentosException {
		criteriosAvaliacao = null;
		existeDocumentoXls = false;
		existeDocumentoXlsDav = false;
		dataDocumentoXls = new String();
		dataDocumentoXlsDav = new String();
		
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento)){
			FaseEventoArea faseEventoArea = getFaseEventoArea();
			
			List<DocumentoClassificacao> documentos = getGenericDao().findByField(DocumentoClassificacao.class, "faseEventoArea.id", faseEventoArea.getId(), "id", "ASC");
			
			for(DocumentoClassificacao d : documentos){
				Arquivo arquivo = arquivoMBean.getArquivo(d.getIdDocumento());
				
				if(ValidatorUtil.isNotEmpty(arquivo)){
					if(arquivo.getTipo() == TipoDocumento.CRITERIOS_AVALIACAO_QUALIS)
						criteriosAvaliacao = arquivo;
					else if(arquivo.getTipo() == TipoDocumento.ARQUIVO_CLASSIFICACAO_QUALIS){
						setDocumentoXls(arquivo);
						existeDocumentoXls = true;
						dataDocumentoXls = CalendarUtil.format(d.getDhUltimaAlteracao(), "dd/MM/yyyy") +
								" às " + CalendarUtil.getHoraMinutos(d.getDhUltimaAlteracao());
					}else if(arquivo.getTipo() == TipoDocumento.ARQUIVO_CLASSIFICACAO_QUALIS_DAV){
						setDocumentoXlsDav(arquivo);
						existeDocumentoXlsDav = true;
						dataDocumentoXlsDav = CalendarUtil.format(d.getDhUltimaAlteracao(), "dd/MM/yyyy") +
								" às " + CalendarUtil.getHoraMinutos(d.getDhUltimaAlteracao());
					}
				}
			}
		}
	}
	
	/**
	 * Anexa um documento que representa um critério de avaliação considerado na classificação de veículo.
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarCriteriosAvaliacao() throws Exception, ArqException{
		if(anexoCriteriosAvaliacao == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!anexoCriteriosAvaliacao.getName().toLowerCase().endsWith("pdf")
			&& !anexoCriteriosAvaliacao.getName().toLowerCase().endsWith("doc")
			&& !anexoCriteriosAvaliacao.getName().toLowerCase().endsWith("docx")){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return null;
		}
		
		if(anexoCriteriosAvaliacao.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		criteriosAvaliacao = new Arquivo(anexoCriteriosAvaliacao);
		
		if(isExisteCriteriosAvaliacao()){
			try{
				processadorDocumento.cadastrar(getFaseEventoArea(), criteriosAvaliacao, TipoDocumento.CRITERIOS_AVALIACAO_QUALIS);
			}catch(Exception ne){
				criteriosAvaliacao = null;
				addMensagemErro(ne.getMessage());
			}
		}
		
		return null;
	}
	
	/**
	 * Remove um documento anexado que representa o critério de avaliação.
	 * 
	 * @throws DAOException 
	 */
	public void removerCriteriosAvaliacao() throws Exception{
		processadorDocumento.remover(criteriosAvaliacao);
		criteriosAvaliacao = null;
	}
	
	/**
	 * Anexa um documento que representa um arquivo xls com os índices dos veículos.
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String importarArquivo() throws Exception {
		
		if(!validaArquivo())
			return null;
		
		documentoXls = new Arquivo(anexoArquivoXls);
		
		Map<Long, DadosVeiculoExtracao> dados = getConteudoRelatorio();
		
		if(ValidatorUtil.isEmpty(dados)) {
			addMensagemErro("Este não é um arquivo válido para realizar a importação das classificações.");
			return null;
		}
		
		anexarArquivoXls();
		
		if(isExisteMensagensErro())
			return null;
		
		for(int i = 0; i < classificacoesEmCash.size(); i++){
			ClassificacaoVeiculo c = classificacoesEmCash.get(i);
			c.setAlterado(true);
			
			if(dados.containsKey(c.getVeiculo().getId())){
				DadosVeiculoExtracao linhaDadosExtracao = dados.get(c.getVeiculo().getId());
				
				if(ValidatorUtil.isEmpty(linhaDadosExtracao.getEstrato())){
					c.setEstrato(new Estrato());
					c.setPeriodico(linhaDadosExtracao.isPeriodico());
				}
				else{
					for(Estrato e : estratos){
						if(StringUtil.trim(e.getSigla()).equals(linhaDadosExtracao.getEstrato())){
							c.setEstrato(e.clone());
							c.setPeriodico(linhaDadosExtracao.isPeriodico());
							break;
						}
					}
					
					if(ValidatorUtil.isEmpty(c.getEstrato()))
						c.setEstrato(new Estrato());
				}
				
				if(ValidatorUtil.isNotEmpty(c.getVeiculo().getVeiculosUnificados())){
					for(int j = 0; j < c.getVeiculo().getVeiculosUnificados().size(); j++){
						ClassificacaoVeiculo classificacaoUnificada = c.getVeiculo().getVeiculosUnificados().get(j).getClassificacao();
						classificacaoUnificada.setAlterado(true);
						classificacaoUnificada.setPeriodico(c.isPeriodico());
						
						if(c.isPeriodico())
							classificacaoUnificada.setEstrato(c.getEstrato().clone());
						else
							classificacaoUnificada.setEstrato(new Estrato());
					}
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash))
			for(ClassificacaoVeiculo c : classificacoesEmCash)
				calculaNotaComissao(c);
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c : classificacoesEmCash){
				if(classificacoes.contains(c)){
					classificacoes.get(classificacoes.indexOf(c)).setAlterado(true);
					classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
					classificacoes.get(classificacoes.indexOf(c)).setPeriodico(c.isPeriodico());
				}
			}
		}
		
		addMensagemAviso("Atenção: confira os dados abaixo e clique em salvar, antes de prosseguir.");
		
		return consultar();
	}
	
	public String importarArquivoDav() throws Exception {
		erros = new ListaMensagens();
		
		if(!validaArquivoDav())
			return null;
		
		documentoXlsDav = new Arquivo(anexoArquivoXlsDav);
				
		if(isExisteMensagensErro())
			return null;
		
		Map<Long, DadosVeiculoExtracao> dados = getConteudoRelatorioDav();
		
		if(ValidatorUtil.isEmpty(dados)) {
			addMensagemErro("Este não é um arquivo válido para realizar a importação das classificações.");
			return null;
		}
		
		anexarArquivoXlsDav();
		
		Map<Long, List<ClassificacaoVeiculo>> mapaUnificacoes = new HashMap<Long, List<ClassificacaoVeiculo>>();
		
		for(ClassificacaoVeiculo c : classificacoesEmCash){
			if(dados.containsKey(c.getVeiculo().getId())){
				DadosVeiculoExtracao linhaDadosExtracao = dados.get(c.getVeiculo().getId());
				
				if(!mapaUnificacoes.containsKey(linhaDadosExtracao.getIdVeiculo())){
					mapaUnificacoes.put(linhaDadosExtracao.getIdVeiculo(), new ArrayList<ClassificacaoVeiculo>());
					mapaUnificacoes.get(linhaDadosExtracao.getIdVeiculo()).add(c);
				}
			}
		}
		
		for(int i = 0; i < classificacoesEmCash.size(); i++){
			ClassificacaoVeiculo c = classificacoesEmCash.get(i);
			c.setAlterado(true);
			
			if(dados.containsKey(c.getVeiculo().getId())){
				DadosVeiculoExtracao linhaDadosExtracao = dados.get(c.getVeiculo().getId());
				
				c.setEstrato(getEstratoByString(linhaDadosExtracao.getEstrato()));
				c.setPeriodico(linhaDadosExtracao.isPeriodico());
				
				if(!c.isPeriodico())
					c.setEstrato(new Estrato());
				
				if(linhaDadosExtracao.getIdVeiculoUnificado() > 0 && mapaUnificacoes.containsKey(linhaDadosExtracao.getIdVeiculoUnificado()))
					mapaUnificacoes.get(linhaDadosExtracao.getIdVeiculoUnificado()).add(c);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(mapaUnificacoes)){
			for(Entry<Long, List<ClassificacaoVeiculo>> entry : mapaUnificacoes.entrySet()){
				inicializaClassificacoesUnificadas();
				
				if(entry.getValue().size() > 1){
					classificacoesUnificadas.addAll(entry.getValue());
					
					for(ClassificacaoVeiculo c : classificacoesUnificadas){
						ClassificacaoVeiculo classificacao = classificacoesEmCash.get(classificacoesEmCash.indexOf(c));
						classificacao.getVeiculo().setSelecionado(true);
					}
					
					unificar();
				}
			}
		}
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c : classificacoesEmCash){
				c.getVeiculo().setSelecionado(false);
				if(classificacoes.contains(c)){
					classificacoes.get(classificacoes.indexOf(c)).setAlterado(true);
					classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
					classificacoes.get(classificacoes.indexOf(c)).setPeriodico(c.isPeriodico());
				}
			}
		}
		
		addMensagemAviso("Atenção: confira os dados abaixo e clique em salvar, antes de prosseguir.");
		
		return consultar();
	}
	
	private Estrato getEstratoByString(String estrato){
		Estrato estratoClassificacao = new Estrato();
		
		if(ValidatorUtil.isEmpty(estrato))
			return estratoClassificacao;
		
		for(Estrato e : estratos){
			if(StringUtil.trim(e.getSigla()).equals(estrato)){
				estratoClassificacao = e.clone();
				return estratoClassificacao;
			}
		}
		
		return estratoClassificacao;
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	private String anexarArquivoXls() throws Exception, ArqException{
		
		
		try{
			processadorDocumento.cadastrar(getFaseEventoArea(), documentoXls, TipoDocumento.ARQUIVO_CLASSIFICACAO_QUALIS);
			dataDocumentoXls = CalendarUtil.format(new Date(), "dd/MM/yyyy") + " às " + CalendarUtil.getHoraMinutos(new Date());
			existeDocumentoXls = true;
		}catch(Exception ne){
			documentoXls = null;
			addMensagemErro(ne.getMessage());
		}
		
		return null;
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	private String anexarArquivoXlsDav() throws Exception, ArqException{
		
		try{
			processadorDocumento.cadastrar(getFaseEventoArea(), documentoXlsDav, TipoDocumento.ARQUIVO_CLASSIFICACAO_QUALIS_DAV);
			dataDocumentoXlsDav = CalendarUtil.format(new Date(), "dd/MM/yyyy") + " às " + CalendarUtil.getHoraMinutos(new Date());
			existeDocumentoXlsDav = true;
		}catch(Exception ne){
			documentoXlsDav = null;
			addMensagemErro(ne.getMessage());
		}
		
		return null;
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public String exportarArquivo() throws Exception{
		List<VeiculoPublicacao> veiculos = new ArrayList<VeiculoPublicacao>();
		
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c : classificacoes){
				classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setAlterado(c.isAlterado());
				classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setEstrato(c.getEstrato().clone());
				classificacoesEmCash.get(classificacoesEmCash.indexOf(c)).setPeriodico(c.isPeriodico());
			}
		}
		
		for(ClassificacaoVeiculo c : classificacoesEmCash){
			c.getVeiculo().setClassificacao(c);
			
			if(ValidatorUtil.isEmpty(c.getVeiculoUnificado()))
				veiculos.add(c.getVeiculo());
		}
		
		setRelatorioCoordenador();
		gerarRelatorio(evento, area, subtipoProducao, veiculos);
		
		return redirect(HOMOLOGAR);
	}
	
	private void atualizaClassificacoesBanco(List<ClassificacaoVeiculo> classificacoes){
		if(ValidatorUtil.isNotEmpty(classificacoesEmCash) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoVeiculo c : classificacoes)
				if(classificacoesEmCash.contains(c))
					classificacoesEmCash.set(classificacoesEmCash.indexOf(c), c);
		}
	}
	
	private FaseEventoArea getFaseEventoArea(){
		if(ValidatorUtil.isNotEmpty(area) && ValidatorUtil.isNotEmpty(evento))
			return getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());
		return null;
	}
	
	/**
	 * Retorna apenas as situações que devem ser consideradas na consultas para a homologação pelo coordenador.
	 * 
	 * @return
	 */
	private Collection<Long> getSituacoes(){
		Collection<Long> situcoes = new ArrayList<Long>();
		
		situcoes.add(TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_COORDENADOR);
		situcoes.add(TipoSituacaoFaseEventoArea.AGUARDANDO_LIBERACAO_CONSULTOR);
		situcoes.add(TipoSituacaoFaseEventoArea.EM_CLASSIFICACAO);
		situcoes.add(TipoSituacaoFaseEventoArea.ESTORNADO);
		
		return situcoes;
	}
	
	/**
	 * Recupera os eventos de classificação que o consultor está envolvido.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public Collection<SelectItem> getEventos() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(eventos, "id", "nome");
	}
	
	public Collection<SelectItem> getEstratos() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(estratos, "id", "sigla");
	}
	
	public Collection<SelectItem> getEstratosConsulta() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(EstratoDao.class).findListBySubtipos(SubtipoProducao.ARTIGO_EM_PERIODICO), "id", "sigla");
	}
	
	public String getMensagemAlertaSugestao(){
		return "Todas as classificações informadas até o momento serão sobrescritas por àquelas " +
			"sugeridas pelos consultores. Deseja realmente aceitar as classificações sugeridas pela comissão?";
	}
	
	public String getDescricaoDocumentoXls(){
		return "Última importação do Arquivo de Classificação realizada em " + dataDocumentoXls;
	}
	
	public String getDescricaoDocumentoXlsDav(){
		return "Última importação do Arquivo de Classificação Formatado Pela DAV realizada em " + dataDocumentoXlsDav;
	}
	
	public boolean isExisteDocumentoXls(){
		return existeDocumentoXls;
	}
	
	public boolean isExisteDocumentoXlsDav(){
		return existeDocumentoXlsDav;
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

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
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

	public boolean isCheckEstrato() {
		return checkEstrato;
	}

	public void setCheckEstrato(boolean checkEstrato) {
		this.checkEstrato = checkEstrato;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public List<ClassificacaoVeiculo> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoVeiculo> classificacoes) {
		this.classificacoes = classificacoes;
	}

	public UploadedFile getAnexoCriteriosAvaliacao() {
		return anexoCriteriosAvaliacao;
	}

	public void setAnexoCriteriosAvaliacao(UploadedFile anexoCriteriosAvaliacao) {
		this.anexoCriteriosAvaliacao = anexoCriteriosAvaliacao;
	}

	public Arquivo getCriteriosAvaliacao() {
		return criteriosAvaliacao;
	}

	public void setCriteriosAvaliacao(Arquivo criteriosAvaliacao) {
		this.criteriosAvaliacao = criteriosAvaliacao;
	}
	
	public boolean isExisteCriteriosAvaliacao(){
		return criteriosAvaliacao != null && !criteriosAvaliacao.getNome().isEmpty();
	}

	public CalculoEstatisticaQualis getEstatistica() {
		return estatistica;
	}

	public void setEstatistica(CalculoEstatisticaQualis estatistica) {
		this.estatistica = estatistica;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
	}

	public boolean isCheckPeriodico() {
		return checkPeriodico;
	}

	public void setCheckPeriodico(boolean checkPeriodico) {
		this.checkPeriodico = checkPeriodico;
	}

	public boolean isPeriodico() {
		return periodico;
	}

	public void setPeriodico(boolean periodico) {
		this.periodico = periodico;
	}

	public boolean isConsiderarTodosPeriodicos() {
		return considerarTodosPeriodicos;
	}

	public void setConsiderarTodosPeriodicos(boolean considerarTodosPeriodicos) {
		this.considerarTodosPeriodicos = considerarTodosPeriodicos;
	}

	public Arquivo getDocumentoXls() {
		return documentoXls;
	}

	public void setDocumentoXls(Arquivo documentoXls) {
		this.documentoXls = documentoXls;
	}

	public Arquivo getDocumentoXlsDav() {
		return documentoXlsDav;
	}

	public void setDocumentoXlsDav(Arquivo documentoXlsDav) {
		this.documentoXlsDav = documentoXlsDav;
	}

	public boolean isBuscaUnificados() {
		return buscaUnificados;
	}

	public void setBuscaUnificados(boolean buscaUnificados) {
		this.buscaUnificados = buscaUnificados;
	}
	
}