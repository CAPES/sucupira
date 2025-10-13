package br.gov.capes.sucupira.qualis.jsf;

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

import com.google.common.collect.Lists;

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
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.EstratoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.CalculoEstatisticaProducaoQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.DocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClassificacaoProducao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorDocumentoQualis;

/**
 * Responsável por realizar as operações que envolve a homologação das classificações de produções.
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class HomologarClassificacaoProducoesMBean extends AbstractRelatorioClassificacao{
	
	private final static String TRANSACAO = "qualis_homologarClassificacao_gerenciar";
	
	private final static String HOMOLOGAR = "/gestao_qualis/homologarClassificacao/producao/homologarClassificacao";
	
	@EJB
	protected ProcessadorDocumentoQualis processadorDocumento;
	
	@EJB
	private ProcessadorClassificacaoProducao processador;
	
	/** Responsável pelas operações de arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para a classificação dos veículos. */
	private AreaAvaliacao area;
	
	/** Variáveis passadas como parêmetro para consulta de classificações */
	private String nomeTituloConsulta, sgEstratoConsulta;
	private Long anoConsulta, idSubTipoProducaoConsulta;
	
	private SubtipoProducao subtipoProducao;
	
	private Estrato estrato;
	
	private boolean checkTitulo;
	
	private boolean checkAno;
	
	private boolean checkSubTipoProducao;
	
	private boolean checkEstrato;
	
	private String titulo;
	
	private Long ano;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	private List<Estrato> estratos;
	
	private List<ClassificacaoProducao> classificacoes;
	
	private List<ClassificacaoProducao> classificacoesImportadas;
	
	private List<ClassificacaoProducao> classificacoesBanco;
	
	private UploadedFile anexoCriteriosAvaliacao;
	
	private Arquivo criteriosAvaliacao;
	
	private CalculoEstatisticaProducaoQualis estatistica;
	
	private Map<Long,List<SelectItem>> mapaEstratosBySubtipoProducao;
	private Map<Long,Estrato> mapaEstratoById;
	
	private Map<Long,List<Estrato>> estratosBySubtipoProducao;
	
	private Arquivo documentoXls;
	
	private String dataDocumentoXls;
	
	private boolean existeDocumentoXls;
	
	/**
	 * Construtor padrão.
	 */
	public HomologarClassificacaoProducoesMBean(){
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
		classificacoes = new ArrayList<ClassificacaoProducao>();
		classificacoesBanco = new ArrayList<ClassificacaoProducao>();
		classificacoesImportadas = new ArrayList<ClassificacaoProducao>();
		
		
		criteriosAvaliacao = null;
		existeDocumentoXls = false;
		dataDocumentoXls = new String();
		
		setPaginacao(new PaginacaoListagem(1));
		
		inicializaArquivos();
	}
	
	/**
	 * Inicializa os objetos da consulta.
	 */
	private void resetConsulta(){
		checkTitulo = false;
		checkAno = false;
		checkEstrato = false;
		checkSubTipoProducao = false;
		
		titulo = new String();
		ano = null;
		estrato = new Estrato();
		
		classificacoes = new ArrayList<ClassificacaoProducao>();
	}
	
	/**
	 * Responsável por redirecionar para a homologação das classificações de veículos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		resetConsulta();
		
		area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		eventos = getDao(EventoClassificacaoDao.class).findByAreaTipoProducao(area.getId(),TipoProducao.ARTISTICA);
		
		estratosBySubtipoProducao = new HashMap<Long, List<Estrato>>();
		estratosBySubtipoProducao.put(SubtipoProducao.ARTES_CENICAS, getDao(EstratoDao.class).findListBySubtipos(SubtipoProducao.ARTES_CENICAS));
		estratosBySubtipoProducao.put(SubtipoProducao.ARTES_VISUAIS, getDao(EstratoDao.class).findListBySubtipos(SubtipoProducao.ARTES_VISUAIS));
		estratosBySubtipoProducao.put(SubtipoProducao.MUSICA, getDao(EstratoDao.class).findListBySubtipos(SubtipoProducao.MUSICA));
		estratosBySubtipoProducao.put(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL, getDao(EstratoDao.class).findListBySubtipos(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL));
		
		return redirect(HOMOLOGAR);
	}
	
	/**
	 * Valida os filtros informados para a consulta
	 * @return
	 */
	private boolean validateConsultar(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		}
		if(checkAno){
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		}
		if(checkSubTipoProducao){
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducao, "Tipo de Produção", lista);
		}
				
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a consulta das classificações das Produções.
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public String consultar() throws DAOException, ServicoDocumentosException{
		if(!validateConsultar())
			return null;
		
		if(ValidatorUtil.isNotEmpty(evento)){
			if(ValidatorUtil.isEmpty(classificacoesBanco) || !classificacoesBanco.get(0).getFaseEvento().getEvento().equals(evento)){
				classificacoesBanco = getDao(ClassificacaoProducaoDao.class).findGeral(null, null, area.getId(), evento.getId(), null, getSituacoes(), null, null);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesBanco))
			for(ClassificacaoProducao c : classificacoesBanco)
				calculaNotaComissao(c);
		
		setVariaveisConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(classificacoes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		recuperaDocumentos();
		
		return redirect(HOMOLOGAR);
	}
	
	/**
	 * Seta as variáveis para serem usadas na consulta das classificação
	 */
	private void setVariaveisConsulta(){
		anoConsulta = null; 
		sgEstratoConsulta = null;
		nomeTituloConsulta = null;
		idSubTipoProducaoConsulta = null;
		if(checkTitulo){
			nomeTituloConsulta = titulo;
		}
		if(checkAno){
			anoConsulta = ano;
		}
		if(checkEstrato){			
			if(estrato.getId() != 0){				
				estrato = getDao(EstratoDao.class).findByPrimaryKey(estrato);
				sgEstratoConsulta = estrato.getSigla();
			} else
				sgEstratoConsulta = "";
		}
		if(checkSubTipoProducao){
			idSubTipoProducaoConsulta = subtipoProducao.getId();
		}
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		classificacoes = getDao(ClassificacaoProducaoDao.class).findGeral(
				nomeTituloConsulta, 
				sgEstratoConsulta, 
				area.getId(), 
				evento.getId(), 
				idSubTipoProducaoConsulta, 
				getSituacoes(), 
				anoConsulta, 
				getPaginacao()
			);
		
		calculaDadosComissaoCoordenador();
		
		if(ValidatorUtil.isNotEmpty(classificacoes) && ValidatorUtil.isNotEmpty(classificacoesBanco)){
			for(ClassificacaoProducao c : classificacoes){
				if(classificacoesBanco.contains(c)){
					classificacoesBanco.get(classificacoesBanco.indexOf(c)).setNotaComissao(c.getNotaComissao());
					classificacoesBanco.get(classificacoesBanco.indexOf(c)).setNotasComissao(c.getNotasComissao());					
					classificacoesBanco.get(classificacoesBanco.indexOf(c)).setSugestoesClassificacao(c.getSugestoesClassificacao());
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesImportadas) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoProducao c : classificacoesImportadas)
				if(classificacoes.contains(c))
					classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesBanco) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoProducao c : classificacoesBanco)
				if(classificacoes.contains(c))
					classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
		}
		
		preencherAutores();
	}
	
	/**
	 * Preenche os autores das produções.
	 */
	private void preencherAutores(){
		List<Long> idsProducoes = new ArrayList<Long>();
		
		if(ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoProducao c : classificacoes)
				idsProducoes.add(c.getProducao().getId());
				
			Map<Long, List<AddAutorProducao>> mapAutores = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(idsProducoes);
			for(ClassificacaoProducao c : classificacoes){
				c.getProducao().setAutores(mapAutores.get(c.getProducao().getId()));				
			}
		}
	}
	
	/**
	 * Preenche os autores das produções para geração do relatório.
	 */
	private void preencherAutoresRelatorio(){
		List<Long> idsProducoes = new ArrayList<Long>();
		Map<Long, List<AddAutorProducao>> mapAutores = new HashMap<>();
		
		if(ValidatorUtil.isNotEmpty(classificacoesBanco)){
			for(ClassificacaoProducao c : classificacoesBanco)
				idsProducoes.add(c.getProducao().getId());
			
			List<List<Long>> conjuntoProducoes = Lists.partition(idsProducoes, 1000);
			
			for(List<Long> lista : conjuntoProducoes){
				Map<Long, List<AddAutorProducao>> mapAutoresAux = getDao(ClassificacaoProducaoDao.class).findAutoresProducao(lista);
				mapAutores.putAll(mapAutoresAux);
			}
				
			for(ClassificacaoProducao c : classificacoesBanco){
				c.getProducao().setAutores(mapAutores.get(c.getProducao().getId()));				
			}
		}
	}
	
	/**
	 * Responsável por calcular as notas da comissão e as sugestões para o coordenador.
	 */
	private void calculaDadosComissaoCoordenador(){
		if(ValidatorUtil.isNotEmpty(classificacoes))
			for(ClassificacaoProducao c : classificacoes)
				calculaNotaComissao(c);
	}
	
	/**
	 * Recupera a média das notas informadas pela comissão.
	 * 
	 * @param c
	 * @return
	 */
	private void calculaNotaComissao(ClassificacaoProducao c){
		String nota = new String();
		
		if(ValidatorUtil.isNotEmpty(c.getSugestoesClassificacao())){
			c.setNotasComissao(new ArrayList<String>());
			
			for(SugestaoClassificacaoProducao s : c.getSugestoesClassificacao()){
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
	 * @throws Exception 
	 */
	public String aceitarSugestoesComissao() throws Exception{
		List<ClassificacaoProducao> classificacoesSelecionadas = getDao(ClassificacaoProducaoDao.class).findGeral(
			nomeTituloConsulta, 
			sgEstratoConsulta, 
			area.getId(), 
			evento.getId(), 
			idSubTipoProducaoConsulta, 
			getSituacoes(), 
			anoConsulta,
			null
		);
		
		if(ValidatorUtil.isNotEmpty(classificacoesSelecionadas)){
			for(ClassificacaoProducao c : classificacoesSelecionadas){
				calculaNotaComissao(c);
				sugereNotasCoordenador(c);
				if(ValidatorUtil.isNotEmpty(classificacoesBanco) && classificacoesBanco.contains(c)){
					classificacoesBanco.get(classificacoesBanco.indexOf(c)).setEstrato(c.getEstrato().clone());
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoes))
			for(ClassificacaoProducao c : classificacoes)
				sugereNotasCoordenador(c);
		
		processador.salvarClassificacoes(classificacoesSelecionadas);
		
		if(isSubtipoSelecionado())
			addMensagemInformacao("As classificações de " + getDescricaoSubtipo() + " sugeridas pela comissão foram salvas com sucesso.");
		else
			addMensagemInformacao("As classificações sugeridas pela comissão foram salvas com sucesso.");
		
		return null;
	}
	
	/**
	 * Sugere uma nota para o coordenador de área avaliar, desde que apenas um consultor tenha classificado o veículo.
	 */
	private void sugereNotasCoordenador(ClassificacaoProducao c){
		if(ValidatorUtil.isNotEmpty(c.getSugestoesClassificacao()) && ValidatorUtil.isNotEmpty(c.getNotasComissao()) && c.getNotasComissao().size() == 1){
			for(SugestaoClassificacaoProducao s : c.getSugestoesClassificacao()){
				if(isSubtipoSelecionado()){
					if(c.getSubtipoProducao().getId() == subtipoProducao.getId()){
						if(ValidatorUtil.isNotEmpty(s.getEstrato())){
							c.setEstrato(s.getEstrato().clone());
							break;
						}
						else
							c.setEstrato(new Estrato());
					}
				}else{
					if(ValidatorUtil.isNotEmpty(s.getEstrato())){
						c.setEstrato(s.getEstrato().clone());
						break;
					}
					else
						c.setEstrato(new Estrato());
				}
			}
		}		
		
	}
	
	public void calculaIndices(){
		estatistica = new CalculoEstatisticaProducaoQualis(classificacoesBanco);
	}
	
	/**
	 * Responsável por salvar as classificações de veículos informadas pelo coordenador de área.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String salvar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			if(ValidatorUtil.isNotEmpty(classificacoesImportadas)){
				processador.salvarClassificacoes(classificacoesImportadas);
				
				if(ValidatorUtil.isNotEmpty(classificacoesImportadas) && ValidatorUtil.isNotEmpty(classificacoes)){
					for(ClassificacaoProducao c : classificacoesImportadas)
						if(classificacoes.contains(c))
							classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
				}
				
				if(ValidatorUtil.isNotEmpty(classificacoesBanco) && ValidatorUtil.isNotEmpty(classificacoesImportadas)){
					for(ClassificacaoProducao c : classificacoesImportadas)
						if(classificacoesBanco.contains(c))
							classificacoesBanco.get(classificacoesBanco.indexOf(c)).setEstrato(c.getEstrato().clone());
				}
				
				classificacoesImportadas = new ArrayList<ClassificacaoProducao>();
			}
			else if(ValidatorUtil.isNotEmpty(classificacoes)){
				processador.salvarClassificacoes(classificacoes);
				
				if(ValidatorUtil.isNotEmpty(classificacoesBanco) && ValidatorUtil.isNotEmpty(classificacoes)){
					for(ClassificacaoProducao c : classificacoes)
						if(classificacoesBanco.contains(c))
							classificacoesBanco.get(classificacoesBanco.indexOf(c)).setEstrato(c.getEstrato().clone());
				}
			}
			
			addMensagemInformacao(MensagensArquitetura.INFORMACOES_SALVAS_COM_SUCESSO);
			
			return null;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por homologar as classificações de veículos informadas pelo coordenador de área.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			for(ClassificacaoProducao c : classificacoesBanco)
				if( ValidatorUtil.isEmpty(c.getEstrato()))
					throw new NegocioException("É necessário preencher todos os estratos das produções do evento.");
			
			if(criteriosAvaliacao == null){
				addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Critérios de Avaliação");
				return null;
			}
			
			processador.homologarClassificacoes(classificacoesBanco);
			
			addMensagemInformacao("Homologação das classificações de produção foi realizada com sucesso.");
			
			finalizarOperacao();
			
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
		estratos = getDao(EstratoDao.class).findListBySubtipos((long)e.getNewValue());
	}
	
	public List<SelectItem> getEstratosBySubtipoProducao(Long idSubTipoProducao) throws DAOException {
		if(idSubTipoProducao == null || idSubTipoProducao == 0)
			return new ArrayList<SelectItem>();
		
		if(ValidatorUtil.isEmpty(mapaEstratosBySubtipoProducao))
			preencherMapasDeEstratos();
		
		return mapaEstratosBySubtipoProducao.get(idSubTipoProducao);
	}
	
	/**
	 * Preenche os mapas de estratos e subtipos
	 */
	private void preencherMapasDeEstratos() {
		mapaEstratoById = new HashMap<Long,Estrato>();
		mapaEstratosBySubtipoProducao = new HashMap<Long,List<SelectItem>>();
		
		Map<SubtipoProducao, List<Estrato>> mapaSubtipoEstrato = getDao(EstratoDao.class).findBySubtipos(
																							SubtipoProducao.ARTES_CENICAS, 
																							SubtipoProducao.ARTES_VISUAIS, 
																							SubtipoProducao.MUSICA, 
																							SubtipoProducao.OUTRA_PRODUCAO_CULTURAL);
		
		for(Entry<SubtipoProducao, List<Estrato>> entry : mapaSubtipoEstrato.entrySet()){
			List<Estrato> listaEstrato = entry.getValue();
			for(Estrato estrato : listaEstrato){
				mapaEstratoById.put(estrato.getId(), estrato);
			}
			mapaEstratosBySubtipoProducao.put(entry.getKey().getId(), toSelectItens(listaEstrato, "id", "sigla"));
		}
	}
	
	/**
	 * 
	 * @param c
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaEstrato(ClassificacaoProducao c) throws DAOException, ConfiguracaoAmbienteException{
		inicializaArquivos();
		
		if(ValidatorUtil.isEmpty(c.getEstrato())){
			c.setEstrato(new Estrato());
		}		
		else{
			for(Long key : mapaEstratoById.keySet()){
				if(key.longValue() == c.getEstrato().getId()){
					c.setEstrato(mapaEstratoById.get(key).clone());
					break;
				}
			}
		}		
		
		classificacoesBanco.get(classificacoesBanco.indexOf(c)).setEstrato(CloneUtil.cloneCloneable(c.getEstrato()));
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
		dataDocumentoXls = new String();
		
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
			addMensagemErro("É necessário informar um arquivo para importar.");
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
		
		anexarArquivoXls();
		
		Map<Long, String> dados = getConteudoRelatorioProducao();
		
		if(isExisteMensagensErro())
			return null;
		
		if(ValidatorUtil.isEmpty(dados)) {
			addMensagemErro("Este não é um arquivo válido para realizar a importação das classificações.");
			return null;
		}
		
		if(ValidatorUtil.isEmpty(classificacoesImportadas)){
			classificacoesImportadas = new ArrayList<ClassificacaoProducao>();
			classificacoesImportadas = getDao(ClassificacaoProducaoDao.class).findGeral(null, null, area.getId(), evento.getId(), idSubTipoProducaoConsulta, getSituacoes(), null, null);
		}
		
		for(ClassificacaoProducao c : classificacoesImportadas){
			if(dados.containsKey(c.getProducao().getId())){
				String estrato = dados.get(c.getProducao().getId());
				
				if(ValidatorUtil.isEmpty(estrato))
					c.setEstrato(new Estrato());
				else{
					for(Estrato e : estratosBySubtipoProducao.get(c.getSubtipoProducao().getId())){
						if(StringUtil.trim(e.getSigla()).equals(estrato)){
							c.setEstrato(e.clone());
							break;
						}
					}
					
					if(ValidatorUtil.isEmpty(c.getEstrato()))
						c.setEstrato(new Estrato());
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesImportadas))
			for(ClassificacaoProducao c : classificacoesImportadas)
				calculaNotaComissao(c);
		
		if(ValidatorUtil.isNotEmpty(classificacoesImportadas) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoProducao c : classificacoesImportadas)
				if(classificacoes.contains(c))
					classificacoes.get(classificacoes.indexOf(c)).setEstrato(c.getEstrato().clone());
		}
		
		if(ValidatorUtil.isNotEmpty(classificacoesImportadas) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoProducao c : classificacoesImportadas)
				if(classificacoesBanco.contains(c))
					classificacoesBanco.get(classificacoesBanco.indexOf(c)).setEstrato(c.getEstrato().clone());
		}
		
		addMensagemAviso("Atenção: confira os dados abaixo e clique em salvar, antes de prosseguir.");
		
		return redirect(HOMOLOGAR);
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	private String anexarArquivoXls() throws Exception, ArqException{
		if(!validaArquivo())
			return null;
		
		documentoXls = new Arquivo(anexoArquivoXls);
		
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
	 */
	public String exportarArquivo() throws Exception{
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		if(ValidatorUtil.isNotEmpty(classificacoesBanco) && ValidatorUtil.isNotEmpty(classificacoes)){
			for(ClassificacaoProducao c : classificacoes)
				if(classificacoesBanco.contains(c))
					classificacoesBanco.set(classificacoesBanco.indexOf(c), c);
		}
		
		
		for(ClassificacaoProducao c : classificacoesBanco){
			if (c.getProducao().getTransientsQualis() == null)
				c.getProducao().setTransientsQualis(new HashMap<String, Object>());
			
			c.getProducao().getTransientsQualis().put("classificacao", c);
			c.getProducao().setDataProducao(c.getDataProducao());
			
			if(!producoes.contains(c.getProducao()))
				producoes.add(c.getProducao());
		}
		
		setRelatorioCoordenador();
		preencherAutoresRelatorio();
		gerarRelatorioProducao(evento, area, subtipoProducao, producoes);
		
		return redirect(HOMOLOGAR);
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
		return toSelectItens(getDao(EstratoDao.class).findListBySubtipos(SubtipoProducao.ARTES_CENICAS), "id", "sigla");
	}
	
	private boolean isSubtipoSelecionado(){
		return checkSubTipoProducao && subtipoProducao.getId() > 0;
	}
	
	private String getDescricaoSubtipo(){
		if(subtipoProducao.getId() == SubtipoProducao.ARTES_CENICAS)
			return "ARTES CÊNICAS";
		else if(subtipoProducao.getId() == SubtipoProducao.ARTES_VISUAIS)
			return "ARTES VISUAIS";
		else if(subtipoProducao.getId() == SubtipoProducao.MUSICA)
			return "MÚSICA";
		else if(subtipoProducao.getId() == SubtipoProducao.OUTRA_PRODUCAO_CULTURAL)
			return "OUTRA PRODUÇÃO CULTURAL";
		else
			return "";
	}
	
	public String getMensagemAlertaSugestao(){
		if(isSubtipoSelecionado())
			return "Todas as classificações de " + getDescricaoSubtipo() + " informadas até o momento serão sobrescritas por àquelas " +
			"sugeridas pelos consultores. Deseja realmente aceitar as classificações de " + getDescricaoSubtipo() + " sugeridas pela comissão?";
		else
			return "Todas as classificações informadas até o momento serão sobrescritas por àquelas " +
				"sugeridas pelos consultores. Deseja realmente aceitar as classificações sugeridas pela comissão?";
	}
	
	public String getDescricaoDocumentoXls(){
		return "Última importação do Arquivo de Classificação realizada em " + dataDocumentoXls;
	}
	
	public boolean isExisteDocumentoXls(){
		return existeDocumentoXls;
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

	

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public List<ClassificacaoProducao> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoProducao> classificacoes) {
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

	public List<ClassificacaoProducao> getClassificacoesImportadas() {
		return classificacoesImportadas;
	}

	public void setClassificacoesImportadas(
			List<ClassificacaoProducao> classificacoesImportadas) {
		this.classificacoesImportadas = classificacoesImportadas;
	}

	public List<ClassificacaoProducao> getClassificacoesBanco() {
		return classificacoesBanco;
	}

	public void setClassificacoesBanco(
			List<ClassificacaoProducao> classificacoesBanco) {
		this.classificacoesBanco = classificacoesBanco;
	}

	public CalculoEstatisticaProducaoQualis getEstatistica() {
		return estatistica;
	}

	public void setEstatistica(CalculoEstatisticaProducaoQualis estatistica) {
		this.estatistica = estatistica;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
	}	

	public Arquivo getDocumentoXls() {
		return documentoXls;
	}

	public void setDocumentoXls(Arquivo documentoXls) {
		this.documentoXls = documentoXls;
	}

	public boolean isCheckSubTipoProducao() {
		return checkSubTipoProducao;
	}

	public void setCheckSubTipoProducao(boolean checkSubTipoProducao) {
		this.checkSubTipoProducao = checkSubTipoProducao;
	}

	public Long getAno() {
		return ano;
	}

	public void setAno(Long ano) {
		this.ano = ano;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}
	
	
	
	
	
	
}