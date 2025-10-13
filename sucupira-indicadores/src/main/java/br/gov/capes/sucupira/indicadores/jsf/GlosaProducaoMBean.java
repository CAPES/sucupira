package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.indicadores.dao.AnoEventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.GlosaProducaoDao;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.HistoricoGlosaProducao;
import br.gov.capes.sucupira.indicadores.dominio.ProducaoAmbigua;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.TipoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoFaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorGlosaProducao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddAutorProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoSemelhante;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável pelas operações relacionadas à glosa de produções
 * 
 * @author Rafael Amorim / Alysson Lima
 *
 */
@Named
@SessionScoped
public class GlosaProducaoMBean extends SucupiraMBean<HistoricoGlosaProducao> {
	
	private static final String TRANSACAO = "indicadores_glosarProducoes_gerenciar";
	
	private final static String LISTAGEM_GLOSA = "/indicadores/glosa_producoes/listaGlosaProducoes";
	
	private final static String LISTAGEM_ESTORNAR = "/indicadores/glosa_producoes/listaEstornaProducoes";
	
	private final static String GLOSAR = "/indicadores/glosa_producoes/glosarProducoes";
		
	private InstituicaoEnsino iesConsulta;	
	private Programa programaConsulta;
	
	/** Id do evento de glosa usado na consulta */
	private long idEventoGlosa;
	
	/** Tipo da produção usado na consulta */
	private long idTipoProducao;
	
	/** Subtipo de produção usado na consulta */
	private long idSubTipoProducao;
	
	/** Titulo utilizado na consulta */
	private String tituloProducao;
	
	/* Variáveis para a consulta */	
	private Long idIesConsulta;
	private Long idProgramaConsulta;
	private List<SelectItem> programas;	
	private Long idTipoConsulta;
	private Long idSubtipoConsulta;
	private String tituloConsulta;
	private List<Integer> anosConsulta;
			
	/** Checks utilizados na consulta */
	private boolean checkInstituicao, checkPrograma, checkTipo, checkSubTipo, checkTitulo, checkApenasConteudo;
					
	private List<ProducaoAmbigua> producoesTotais;
	
	private List<ProducaoAmbigua> producoes;
		
	private Map<AddProducao, ArrayList<AddDetalheProducao>> diferencas;
	
	private Map<Long, HistoricoGlosaProducao> historicos;

	private List<ProducaoAmbigua> producoesAmbiguas;
	
	private List<AddProducao> prodTodosProgramas;
			
	/** Evento de Glosa da operação */
	private EventoGlosa eventoGlosa;
	
	/** Indica se a operação é de glosar ou estornar produções */
	private boolean glosar;
			
	private boolean isConsultor;
	
	/** Produção a ser visualizada */
	private AddProducao producaoView;
	
	private AddProducao producaoGlosa;
			
	/** Representa um conjunto com os principais dados de autores de produção intelectual */
	private Collection<AddAutorProducao> autoresView;
	
	/** Representa um conjunto com os principais dados do formulário de produção intelectual */
	private Collection<AddDetalheProducao> detalhesView;
	
	/** Variável utilizada para considerar ou não o programa na busca pelas produções ambíguas */
	private boolean consideraPrograma;
	private boolean exibePopup;
	
	/** Armazena os ids das áreas de avaliação */
	private List<Long> idsAreaAvaliacao;
	
	/** Armazena os ids dos tipos de situação da fase do evento considerado. */
	private List<Long> idsTiposSituacaoFase;
	
	private List<Programa> programasAcesso;
	
	@EJB
	private ProcessadorGlosaProducao processador;
	
	@Inject
	private GlosaProducaoDao dao;

	public GlosaProducaoMBean(){
		reset();
	}
	
	public void reset(){
		eventoGlosa = new EventoGlosa();
		idsAreaAvaliacao = new ArrayList<Long>();
		idsTiposSituacaoFase = new ArrayList<Long>();
		iesConsulta = new InstituicaoEnsino();
		programaConsulta = new Programa();
		programas = new ArrayList<SelectItem>();
		idEventoGlosa = 0;
		idIesConsulta = 0L;
		idTipoProducao = 0;
		idSubTipoProducao = 0;
		tituloProducao = "";
		glosar = true;		
		checkInstituicao = false;
		checkPrograma = false;
		checkSubTipo = false;
		checkTipo = false;
		checkTitulo = false;
		checkApenasConteudo = false;
		producoesTotais = new ArrayList<ProducaoAmbigua>();
		producoes = new ArrayList<ProducaoAmbigua>();		
		producaoView = new AddProducao();		
		producaoGlosa = new AddProducao();		
		diferencas = new HashMap<AddProducao, ArrayList<AddDetalheProducao>>();
		historicos = new HashMap<Long, HistoricoGlosaProducao>();
		consideraPrograma = true;
		exibePopup = false;		
		producoesAmbiguas = new ArrayList<ProducaoAmbigua>();
		prodTodosProgramas = new ArrayList<AddProducao>();
		programasAcesso = new ArrayList<Programa>();				
	}
	
	public String iniciarGlosar() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM_GLOSA);	
		
		preencherDados();		
		
		if (getEventos().isEmpty()){
			addMensagemErro("Não existe Evento de glosa vigente.");
			return null;
		}
		
		glosar = true;		
		if(programasAcesso.isEmpty() && isConsultor){
			addMensagemAviso("Usuário não possui acesso cadastrado.");
			return null;
		}
		
		return LISTAGEM_GLOSA;
	}
	
	public String iniciarEstornar() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM_ESTORNAR);	
		
		preencherDados();
						
		if (getEventos().isEmpty()){
			addMensagemErro("Não existe Evento de Glosa vigente.");
			return null;
		}
		
		glosar = false;				
		if(programasAcesso.isEmpty() && isConsultor){
			addMensagemAviso("Usuário não possui acesso cadastrado.");
			return null;
		}
		
		return LISTAGEM_ESTORNAR;
	}
	
	private void preencherDados() throws DAOException, ConfiguracaoAmbienteException{
				
		isConsultor = (getUsuarioLogado().consultor() && isModuloConsultor()) ? true: false;
		
		if(isConsultor)
			programasAcesso = dao.findProgramasAcesso(getUsuarioLogado().getConsultor(), idEventoGlosa, idIesConsulta);
		
		idsTiposSituacaoFase = new ArrayList<Long>();		
		if(isConsultor){
			idsTiposSituacaoFase.add(TipoSituacaoFaseEventoGlosaArea.LIBERADO_CONSULTOR);
		}else {
			idsTiposSituacaoFase.add(TipoSituacaoFaseEventoGlosaArea.LIBERADO_COORDENADOR);
			idsTiposSituacaoFase.add(TipoSituacaoFaseEventoGlosaArea.LIBERADO_CONSULTOR);
			idsTiposSituacaoFase.add(TipoSituacaoFaseEventoGlosaArea.GLOSADO);
		}
			
	}
	
	
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO);		
		idIesConsulta = null;
		idProgramaConsulta = null;		
		idTipoConsulta = null;
		idSubtipoConsulta = null;
		tituloConsulta = null;
		anosConsulta = new ArrayList<Integer>();		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(idEventoGlosa, "Evento de Glosa", erros);
		
		if(!isConsultor)
			ValidatorUtil.validateRequired(iesConsulta, "Instituição de Ensino", erros);
		
		ValidatorUtil.validateRequired(programaConsulta, "Programa", erros);
		
		idIesConsulta = iesConsulta.getId();
		idProgramaConsulta = programaConsulta.getId();
		eventoGlosa = dao.findByPrimaryKey(EventoGlosa.class, idEventoGlosa);
		anosConsulta = getDao(AnoEventoGlosaDao.class).findAnosByEvento(idEventoGlosa);
						
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(tituloProducao, "Título da Produção", erros);
			tituloConsulta = (tituloProducao.trim());
		}
		
		if (checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(idTipoProducao, "Tipo de Produção", erros);
			idTipoConsulta = idTipoProducao;
		}
		
		if (checkSubTipo){
			ValidatorUtil.validateRequiredFiltroBusca(idSubTipoProducao, "Subtipo de Produção", erros);
			idSubtipoConsulta = idSubTipoProducao;
		}
		
		idsAreaAvaliacao = new ArrayList<Long>();		
		if(isConsultor){
			if(ValidatorUtil.isNotEmpty(eventoGlosa))
				idsAreaAvaliacao = dao.findAreaAvaliacaoGlosa(getUsuarioLogado().getConsultor().getId(), eventoGlosa.getId());
		
		} else{ 
			idsAreaAvaliacao.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		}
		
			
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
					
		getPaginacao().setPaginaAtual(1);
		producoesTotais.clear();
		carregarDadosListagem();
		
		if (producoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				
		if(!erros.isEmpty())
			addMensagens(erros);
		
		if(glosar)
			return LISTAGEM_GLOSA;
		else 
			return LISTAGEM_ESTORNAR;
	}
	
	public void carregarDadosListagem() {
		if(glosar){
			if(checkApenasConteudo){				
				producoes = dao.findProducoesSemAmbiguas(idsAreaAvaliacao, idIesConsulta, idProgramaConsulta, idTipoConsulta, 
						idSubtipoConsulta, tituloConsulta, anosConsulta, getPaginacao());
								
			} else{
			
				if(producoesTotais.isEmpty()){
					List<AddProducaoSemelhante> producoesSemelhantes = dao.findProducoesAmbiguas(idsAreaAvaliacao, idIesConsulta,
							idProgramaConsulta, idTipoConsulta, idSubtipoConsulta, tituloConsulta, anosConsulta);
					
					producoesTotais = organizarProducoes(producoesSemelhantes);
					Collections.sort(producoesTotais);
					getPaginacao().setTotalRegistros(producoesTotais.size());
				}
				
				producoes = new ArrayList<ProducaoAmbigua>();
				int inicio = getPaginacao().getFirstResult();
				int fim;
				if((getPaginacao().getFirstResult() + 50) < producoesTotais.size() )
					fim = getPaginacao().getFirstResult() + 50;
				else 
					fim = getPaginacao().getFirstResult() + (producoesTotais.size() - ((getPaginacao().getPaginaAtual() - 1) * 50)) ;
				
				if(inicio <= fim)
					producoes = producoesTotais.subList(inicio ,fim );
								
						
				
			}
		} else{
			producoes = dao.findProducoesEstornar(idsAreaAvaliacao, idIesConsulta, idProgramaConsulta, idTipoConsulta, 
					idSubtipoConsulta, tituloConsulta, anosConsulta, getPaginacao());
			
							
		}
		
		//Preencher os historicos das produções da pagina atual
		preencherHistoricos();
		jaVerificado();		
		
	}
	
	private void jaVerificado(){
		for(ProducaoAmbigua pa: producoes){
			for(Long l: pa.getIdsProducoes()){
				if(historicos.containsKey(l)){
					pa.setVerificado(true);
					break;
				}
			}
		}
	}
	
	private void preencherHistoricos(){		
		historicos = new HashMap<Long, HistoricoGlosaProducao>();
		List<Long> idsAddProducoes = new ArrayList<Long>();
		
		for(ProducaoAmbigua pa: producoes)
			idsAddProducoes.addAll(pa.getIdsProducoes());
		
		if(ValidatorUtil.isNotEmpty(idsAddProducoes))
			historicos = dao.findSituacaoByProducao(idsAddProducoes, eventoGlosa.getId());		
	}
	
	public List<ProducaoAmbigua> organizarProducoes(List<AddProducaoSemelhante> producoes){		
		List<ProducaoAmbigua> pa = new ArrayList<ProducaoAmbigua>();	
		HashMap<AddProducao, ArrayList<AddProducao>> mapa = new HashMap<AddProducao, ArrayList<AddProducao>>(); 
		TreeSet<Long> ids = new TreeSet<Long>();
		
		for(AddProducaoSemelhante a: producoes){
			
			//Verifica se a produção é chave
			if(mapa.containsKey(a.getProducao())){
				if(!ids.contains(a.getProducaoSemelhante().getId())){
					mapa.get(a.getProducao()).add(a.getProducaoSemelhante());
					ids.add(a.getProducaoSemelhante().getId());
				}
				
			//verifica se a produção semelhante é chave
			} else if(mapa.containsKey(a.getProducaoSemelhante())){ 
				if(!ids.contains(a.getProducao().getId())){
					mapa.get(a.getProducaoSemelhante()).add(a.getProducao());
					ids.add(a.getProducao().getId());
				}
				
			//Verifica se a produção já é valor em alguma chave e a recupera
			} else if(ids.contains(a.getProducao().getId())){
				AddProducao key = new AddProducao();
				for(AddProducao ap : mapa.keySet()){
					for(AddProducao p: mapa.get(ap)){
						if(p.getId() == a.getProducao().getId()){
							key = ap;
							break;
						}
					}
					if(key.getId() != 0)
						break;
				}
				
				if(ValidatorUtil.isNotEmpty(key)){
					if(!ids.contains(a.getProducaoSemelhante().getId())){
						mapa.get(key).add(a.getProducaoSemelhante());
						ids.add(a.getProducaoSemelhante().getId());
					}
				}
				
			// Verifica se a produção semelhante já é valor em alguma chave e a recupera
			} else if(ids.contains(a.getProducaoSemelhante().getId())){
				AddProducao key = new AddProducao();
				
				for(AddProducao ap : mapa.keySet()){
					for(AddProducao p: mapa.get(ap)){
						if(p.getId() == a.getProducaoSemelhante().getId()){
							key = ap;
							break;
						}
					}
					if(key.getId() != 0)
						break;
				}
				
				if(ValidatorUtil.isNotEmpty(key)){
					if(!ids.contains(a.getProducao().getId())){
						mapa.get(key).add(a.getProducao());
						ids.add(a.getProducao().getId());
					}
				}	
				
			//Adiciona a produção e a semelhante como item do mapa
			}else {
				mapa.put(a.getProducao(), new ArrayList<AddProducao>());
				if(!ids.contains(a.getProducaoSemelhante().getId()))
					mapa.get(a.getProducao()).add(a.getProducaoSemelhante());
				if(!ids.contains(a.getProducao().getId()))
					mapa.get(a.getProducao()).add(a.getProducao());
				ids.add(a.getProducao().getId());
				ids.add(a.getProducaoSemelhante().getId());
			}
		} 
		
		for(AddProducao a: mapa.keySet()){
			ProducaoAmbigua p = new ProducaoAmbigua(a);			
			p.setProdAmbiguas(mapa.get(a));
			p.setAmbiguas(p.getProdAmbiguas().size());
			
			pa.add(p);
		}		
				
		return pa;
	}
	
	
	/**
	 * Responsável por verificar se existe diferença entre os detalhes das produções.
	 * 
	 * @param producoes
	 */
	public void verificarDiferencaProducoes(ArrayList<AddProducao> producoes){		
		for(AddProducao p : producoes)	
			p.setDetalhes((List<AddDetalheProducao>) dao.findByField(AddDetalheProducao.class, "addProducao.id", p.getId(), "ordemItem", "asc"));
				
		diferencas = new HashMap<AddProducao, ArrayList<AddDetalheProducao>>();		
		
		for(AddProducao p : producoes){			
			for(AddDetalheProducao d: p.getDetalhes()){
				boolean diferente = false;
				for(AddProducao pa: producoes){
					for(AddDetalheProducao da: pa.getDetalhes()){
						if(ValidatorUtil.isNotEmpty(d.getValorItem()) && ValidatorUtil.isNotEmpty(da.getValorItem()))
							if(d.getItemFormulario().equals(da.getItemFormulario()) && !d.getValorItem().toUpperCase().equals(da.getValorItem().toUpperCase()))
								diferente = true;							
					}
				}
				if(diferente){
					if(diferencas.containsKey(p))
						diferencas.get(p).add(d);
					else{
						diferencas.put(p, new ArrayList<AddDetalheProducao>());
						diferencas.get(p).add(d);
					}					
				}
			}
		}
		
	}
	
	/**
	 * Verifica se todas as produções foram selecionadas antes de glosar, se sim faz uma busca por ambíguas em outros programas e exibe ao usuário.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String preGlosar() throws DAOException, NegocioException{		
		boolean todosSelecionados = true;
		List<Long> idsAmbiguas = new ArrayList<Long>();
		
		for(ProducaoAmbigua a: producoesAmbiguas){
			idsAmbiguas.add(a.getProducao().getId());
			if(!a.isSelecionado())
				todosSelecionados = false;
		}
							
		if(todosSelecionados){			
			prodTodosProgramas = new ArrayList<AddProducao>();
						
			List<Long> ids = new ArrayList<Long>();
			ids = dao.findIdsProducoesAmbiguas(idsAmbiguas);
						
			if(!ids.isEmpty())
				prodTodosProgramas = dao.findAmbiguasTodosProgramas(idsAreaAvaliacao, producaoGlosa, anosConsulta, ids);
			
			if(!prodTodosProgramas.isEmpty()){
				getDao(AddAutorProducaoDao.class).fillAutoresProducao(prodTodosProgramas);
				exibePopup = true;
				return null;
			}			
		}
		
		return glosar();
	}
	
	/**
	 * Inclui as produções ambíguas encontradas em outros programas na lista de produções a serem glosadas.
	 * 	
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String glosarTodosProgramas() throws DAOException, NegocioException{		
		for(AddProducao a: prodTodosProgramas){
			ProducaoAmbigua pa = new ProducaoAmbigua(a);
			pa.setSelecionado(true);
			producoesAmbiguas.add(pa);
		}
		exibePopup = false;		
		return glosar();
	}
	
	/**
	 * Realiza a operação de glosa de produção.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String glosar() throws DAOException, NegocioException{
		exibePopup = false;
		checkTransacao(TRANSACAO);
		if (ValidatorUtil.isEmpty(producoesAmbiguas)){
			addMensagemAviso("Nenhuma produção foi encontrada.");
			return null;
		}
		
		List<Long> ids = new ArrayList<Long>();
		// Mapa das produções com os programas
		Map<Long, Long> prodProg = new HashMap<Long, Long>();				 
		
		for(ProducaoAmbigua p : producoesAmbiguas){
			if (p.isSelecionado() && p.getProducao().isGlosa() != p.isSelecionado()){
				ids.add(p.getProducao().getId());
				prodProg.put(p.getProducao().getId(), p.getProducao().getAddPrograma().getIdPrograma());				
			}			
		}
		if(ids.isEmpty()){
			addMensagemAviso("É necessário selecionar pelo menos uma produção.");
			return null;			
		}
						
		for (Long id : ids){			
			HistoricoGlosaProducao historico = new HistoricoGlosaProducao();
			
			historico.setAdicionou(glosar);
			historico.setEventoGlosa(eventoGlosa);
			historico.setIdAddProducao(id);
			historico.setResponsavelGlosa(getUsuarioLogado().getPessoaFisica());
			historico.setIdPrograma(prodProg.get(id));
			historico.setTipoGlosa(new TipoGlosa(checkApenasConteudo ? TipoGlosa.RELEVANCIA : TipoGlosa.DUPLICIDADE));			
			historico.setSituacaoGlosa(new SituacaoGlosa(isConsultor ? SituacaoGlosa.GLOSA_ESTORNO_PENDENTE_HOMOLOGACAO : SituacaoGlosa.HOMOLOGADO_COORDENADOR));
			
			processador.cadastrar(historico);
		}		
		
		for(ProducaoAmbigua pa: producoes){
			for(AddProducao a: pa.getProdAmbiguas()){
				if(a.isGlosa()){
					pa.setVerificado(true);
					break;
				}
			}			
		}
		
		if(isConsultor)
			addMensagemInformacao("As solicitações de glosa foram enviadas com sucesso.");
		else
			addMensagemInformacao("As produções foram glosadas com sucesso.");
				
		return consultar();		
	}
	
	/**
	 * Responsável por realizar o estorno das produções.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String estornar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		if (ValidatorUtil.isEmpty(producoes)){
			addMensagemAviso("Nenhuma produção foi encontrada.");
			return null;
		}		
		
		List<Long> ids = new ArrayList<Long>();
		// Mapa das produções com os programas
		Map<Long, Long> prodProg = new HashMap<Long, Long>();
		
		for (ProducaoAmbigua p : producoes){
			if (p.isSelecionado()){
				ids.add(p.getProducao().getId());
				prodProg.put(p.getProducao().getId(), p.getProducao().getAddPrograma().getIdPrograma());					
			}			
		}		 
		
		if(ids.isEmpty()){
			addMensagemAviso("Nenhuma produção foi selecionada.");
			return null;			
		}
		
		for (Long id : ids){			
			HistoricoGlosaProducao historico = new HistoricoGlosaProducao();
			
			historico.setAdicionou(glosar);
			historico.setEventoGlosa(eventoGlosa);
			historico.setIdAddProducao(id);
			historico.setResponsavelGlosa(getUsuarioLogado().getPessoaFisica());
			historico.setIdPrograma(prodProg.get(id));
			historico.setTipoGlosa(new TipoGlosa(TipoGlosa.ESTORNO));			
			historico.setSituacaoGlosa(new SituacaoGlosa(isConsultor ? SituacaoGlosa.GLOSA_ESTORNO_PENDENTE_HOMOLOGACAO : SituacaoGlosa.HOMOLOGADO_COORDENADOR));
			
			processador.cadastrar(historico);
		}		
		
		if(isConsultor)
			addMensagemInformacao("As solicitações de estorno foram enviadas com sucesso.");
		else
			addMensagemInformacao("As produções foram estornadas com sucesso.");
		
		return consultar();
	}
	
	public boolean validate(){
		
		erros = new ListaMensagens();
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
		
	/**
	 * Responsável por buscar as produções ambíguas de uma produção intelectual.
	 * 
	 * @param p
	 * @return
	 */
	public String visualisarProducoesAmbiguas(ProducaoAmbigua pa){		
		producoesAmbiguas = new ArrayList<ProducaoAmbigua>();
		producaoGlosa = dao.findByPrimaryKey(AddProducao.class, pa.getProducao().getId());
		exibePopup = false;
		ArrayList<AddProducao> prods = new ArrayList<>(pa.getProdAmbiguas());
		if(checkApenasConteudo)
			prods.add(producaoGlosa);
		
		getDao(AddAutorProducaoDao.class).fillAutoresProducao(prods);	
		
		verificarDiferencaProducoes(prods);
		
		for(AddProducao a: prods)			
			producoesAmbiguas.add(new ProducaoAmbigua(a));
				
		return redirect(GLOSAR);
	}
					
	public String cancelarGlosar(){		
		return redirect(LISTAGEM_GLOSA);
	}
	
	public EventoGlosa getEventoGlosa() {
		return eventoGlosa;
	}

	public void setEventoGlosa(EventoGlosa eventoGlosa) {
		this.eventoGlosa = eventoGlosa;
	}

	public long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public long getIdSubTipoProducao() {
		return idSubTipoProducao;
	}

	public void setIdSubTipoProducao(long idSubTipoProducao) {
		this.idSubTipoProducao = idSubTipoProducao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}
	
	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSubTipo() {
		return checkSubTipo;
	}

	public void setCheckSubTipo(boolean checkSubTipo) {
		this.checkSubTipo = checkSubTipo;
	}

	/**
	 * Responsável por recuperar todos os eventos de glosa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws Exception {
		return toSelectItens(getDao(EventoGlosaDao.class).findGeral(null, null, null, null, true, idsAreaAvaliacao, idsTiposSituacaoFase), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de produção
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTipos() throws Exception {
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os subtipos de acordo com o tipo selecionado
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSubtipos() throws Exception {
		return toSelectItens(getDao(SubtipoProducaoDao.class).findProjetadoByTipoProducao(idTipoProducao), "id", "nome");
	}
	
	/**
	 * Limpa o programa da consulta
	 * 
	 * @param a
	 */
	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programaConsulta = new Programa();
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkInstituicao = true;
		programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
				
		idsAreaAvaliacao.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		
		if(ValidatorUtil.isNotEmpty(iesConsulta.getId()))
			programas = toSelectItens(getDao(GlosaProducaoDao.class).findByIesAreaAvaliacao(iesConsulta.getId(), null, true, idsAreaAvaliacao), "id", "descricao");						
		
	}
	
	public Collection<SelectItem> getProgramasAcessoCombo(){
		return toSelectItens(dao.findProgramasAcesso(getUsuarioLogado().getConsultor(), idEventoGlosa, iesConsulta.getId()), "id", "descricao");
	}
		
	public boolean isGlosar() {
		return glosar;
	}

	public void setGlosar(boolean glosar) {
		this.glosar = glosar;
	}

	public AddProducao getProducaoView() {
		return producaoView;
	}

	public void setProducaoView(AddProducao producaoView) {
		this.producaoView = producaoView;
	}

	public Collection<AddAutorProducao> getAutoresView() {
		return autoresView;
	}

	public void setAutoresView(Collection<AddAutorProducao> autoresView) {
		this.autoresView = autoresView;
	}

	public Collection<AddDetalheProducao> getDetalhesView() {
		return detalhesView;
	}

	public void setDetalhesView(Collection<AddDetalheProducao> detalhesView) {
		this.detalhesView = detalhesView;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public String getTituloProducao() {
		return tituloProducao;
	}

	public void setTituloProducao(String tituloProducao) {
		this.tituloProducao = tituloProducao;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckApenasConteudo() {
		return checkApenasConteudo;
	}

	public void setCheckApenasConteudo(boolean checkApenasConteudo) {
		this.checkApenasConteudo = checkApenasConteudo;
	}
	
	public Map<AddProducao, ArrayList<AddDetalheProducao>> getDiferencas() {
		return diferencas;
	}

	public void setDiferencas(Map<AddProducao, ArrayList<AddDetalheProducao>> diferencas) {
		this.diferencas = diferencas;
	}

	public AddProducao getProducaoGlosa() {
		return producaoGlosa;
	}

	public void setProducaoGlosa(AddProducao producaoGlosa) {
		this.producaoGlosa = producaoGlosa;
	}

	public Programa getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(Programa programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public InstituicaoEnsino getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(InstituicaoEnsino iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public boolean isExibePopup() {
		return exibePopup;
	}

	public void setExibePopup(boolean exibePopup) {
		this.exibePopup = exibePopup;
	}

	public List<ProducaoAmbigua> getProducoesAmbiguas() {
		return producoesAmbiguas;
	}

	public void setProducoesAmbiguas(List<ProducaoAmbigua> producoesAmbiguas) {
		this.producoesAmbiguas = producoesAmbiguas;
	}

	public List<AddProducao> getProdTodosProgramas() {
		return prodTodosProgramas;
	}

	public void setProdTodosProgramas(List<AddProducao> prodTodosProgramas) {
		this.prodTodosProgramas = prodTodosProgramas;
	}

	public List<ProducaoAmbigua> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<ProducaoAmbigua> producoes) {
		this.producoes = producoes;
	}

	public long getIdEventoGlosa() {
		return idEventoGlosa;
	}

	public void setIdEventoGlosa(long idEventoGlosa) {
		this.idEventoGlosa = idEventoGlosa;
	}

	public boolean isConsultor() {
		return isConsultor;
	}

	public void setConsultor(boolean isConsultor) {
		this.isConsultor = isConsultor;
	}

	public Map<Long, HistoricoGlosaProducao> getHistoricos() {
		return historicos;
	}

	public void setHistoricos(Map<Long, HistoricoGlosaProducao> historicos) {
		this.historicos = historicos;
	}
						
}
