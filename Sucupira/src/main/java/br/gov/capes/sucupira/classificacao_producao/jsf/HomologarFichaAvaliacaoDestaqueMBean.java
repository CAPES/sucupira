package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorFichaDestaquePreenchida;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@SucupiraScoped
public class HomologarFichaAvaliacaoDestaqueMBean extends SucupiraMBean<FichaDestaquePreenchida> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -8642215219042242853L;
	
	private static final String FORM = "/classificacao_producao/preencher_ficha_destaque/formPreencherFichaDestaque";
	private static final String LISTA = "/classificacao_producao/preencher_ficha_destaque/listaPreencherFichaDestaque";
	private static final String LISTA_HOMOLOGACAO = "/classificacao_producao/preencher_ficha_destaque/listaHomologarFichaDestaque";

	private static final String TRANSACAO = "sucupira_homologarFichaAvaliacaoDestaque_gerenciar";

	@Inject
	private AgendaAvaliacaoDestaqueDao agendaDao;
	
	@Inject
	private FichaDestaquePreenchidaDao dao;
	
	@Inject
    private ControladorPaginacaoListagem componentePaginacao;
	
	@EJB
	private ProcessadorFichaDestaquePreenchida processador;
	
	/** Responsável pelas validações de de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
		
	private long filtroIdEvento;
	private long filtroIdArea;
	private long filtroIdModalidade;

	private boolean homologarTodas;
	
	private long idAreaConsulta;
	private long idEventoConsulta;
	private long idModalidade;
	
	private String descricaoColunaTitulo;
	private boolean exibeColunaAutor;
	private boolean exibeColunaDocente;
	
	private List<FichaDestaquePreenchidaDto> fichasPreenchidas;
	private List<FichaDestaquePreenchida> fichasSelecionadasParaHomologacao;
	List<Long> idsFichasPreenchidas = new ArrayList<>();
	List<String> idsFichasParam = new ArrayList<>();


	
	private boolean homologar;
	private String justificativaHomologacaoEmBloco;
	
	

	@PostConstruct
	public void init() throws DAOException {
		
		checkTransacao(TRANSACAO);
				
		if(isExisteParametro("homologar")) {
			String[] strParam = getParameter("homologar").replace("[","").replace("]", "").replace("?", "").split(",");
			if(isExisteParametro("idEvento"))
				filtroIdEvento = getParameterLong("idEvento");
			if(isExisteParametro("idArea"))
				filtroIdArea = Long.parseLong(getParameter("idArea").replace("?",""));
			if(isExisteParametro("idModalidade"))
				filtroIdModalidade = Long.parseLong(getParameter("idModalidade").replace("?",""));
			if(isExisteParametro("homologarTodas"))
				homologarTodas = Boolean.parseBoolean(getParameter("homologarTodas").replace("?",""));
			if(homologarTodas)
				consultar();
			else
				carregaFichasParaHomologacao(strParam);
		}

	}
	
	private void carregaFichasParaHomologacao(String[] strParam) {
		for (String id : strParam) {
			idsFichasPreenchidas.add(Long.parseLong(id.trim()));
		}
		consultar();
		
	}

	public void consultar() {
		
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));

		idAreaConsulta = filtroIdArea;
		idEventoConsulta = filtroIdEvento;
		idModalidade = filtroIdModalidade;
		
        carregarDadosListagem();

        if (ValidatorUtil.isEmpty(fichasPreenchidas))
        	addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	
	
	public void carregarDadosListagem() {
		
		EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
		
		exibeColunaDocente = evento.getTipoEvento().isEventoIndicacaoDocente();
		exibeColunaAutor = !evento.getTipoEvento().isEventoIndicacaoEgresso();
		long idSituacaoFicha = TipoSituacaoFichaDestaquePreenchida.DISPONIBILIZADA_PARA_HOMOLOGACAO;

		if (this.homologarTodas) {
			if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
				descricaoColunaTitulo = "Nome do egresso";
				fichasPreenchidas = dao.findGeralEventoEgressoByIdSituacaoFicha(filtroIdEvento,
						filtroIdArea,
						idSituacaoFicha,
						idModalidade,
						componentePaginacao.getPaginacao());
			} else {
				descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
				fichasPreenchidas = dao.findGeralEventoProducaoByIdSituacaoFicha(	filtroIdEvento,
						filtroIdArea,
						idSituacaoFicha,
						idModalidade,
						componentePaginacao.getPaginacao());
			}
		} else {
			if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
				descricaoColunaTitulo = "Nome do egresso";
				fichasPreenchidas = dao.findGeralEventoEgressoByIds(	filtroIdEvento,
						filtroIdArea,
						idsFichasPreenchidas,
						componentePaginacao.getPaginacao());
			} else {
				descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
				fichasPreenchidas = dao.findGeralEventoProducaoByIds(	filtroIdEvento,
						filtroIdArea,
						idsFichasPreenchidas,
						componentePaginacao.getPaginacao());
			}

		}

	}
	
	
	public String homologarFichasSelecionadas() throws Exception {
		
		if(fichasSelecionadasParaHomologacao != null)
			fichasSelecionadasParaHomologacao.clear();
		else 
			fichasSelecionadasParaHomologacao = new ArrayList<>();
		
		for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
			if (dto.isSelecionado()) {
				FichaDestaquePreenchida fichaPreenchida = getGenericDao().findByPrimaryKey(FichaDestaquePreenchida.class, dto.getIdFichaDestaquePreenchida());
				fichaPreenchida.setTipoSituacao(new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA)); 
				fichaPreenchida.setJustificativaHomologacao(justificativaHomologacaoEmBloco);
				fichasSelecionadasParaHomologacao.add(fichaPreenchida);
				idsFichasPreenchidas.add(dto.getIdFichaDestaquePreenchida());
			}
		}
		
		if(!validarFichaCompleta(fichasSelecionadasParaHomologacao))
			return null;
		
		processador.homologarFichasSelecionadas(fichasSelecionadasParaHomologacao);
		
		addMensagemInformacao("Ficha(s) de avaliação homologada(s) com sucesso");

		return redirect(LISTA);
	}

	public String homologarTodasFichas() throws Exception {

		if(fichasSelecionadasParaHomologacao != null)
			fichasSelecionadasParaHomologacao.clear();
		else
			fichasSelecionadasParaHomologacao = new ArrayList<>();

		System.out.println("Fichas Preenchidas:" + fichasPreenchidas.size());
		for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
			//if (dto.isSelecionado()) {
				FichaDestaquePreenchida fichaPreenchida = getGenericDao().findByPrimaryKey(FichaDestaquePreenchida.class, dto.getIdFichaDestaquePreenchida());
				fichaPreenchida.setTipoSituacao(new TipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA));
				fichaPreenchida.setJustificativaHomologacao(justificativaHomologacaoEmBloco);
				fichasSelecionadasParaHomologacao.add(fichaPreenchida);
				idsFichasPreenchidas.add(dto.getIdFichaDestaquePreenchida());
			//}
		}

		if(!validarFichaCompleta(fichasSelecionadasParaHomologacao))
			return null;

		processador.homologarFichasSelecionadas(fichasSelecionadasParaHomologacao);

		addMensagemInformacao("Ficha(s) de avaliação homologada(s) com sucesso");

		return redirect(LISTA);
	}
	

	private boolean validaFichasSelecionadas() {
		erros = new ListaMensagens();

		boolean existeFichaSelecionada = false;
		
		for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
			
			if (dto.isSelecionado()) {
				existeFichaSelecionada =true;
				
				if (dto.getIdSituacaoFicha() != TipoSituacaoFichaDestaquePreenchida.FINALIZADA && 
					dto.getIdSituacaoFicha() != TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_FINALIZADA ) {
					erros.addErro("Somente fichas com situação finalizada ou pendente homologação/finalizada poderão ser disponibilizadas para homologação");
				}
				
			}
		}
		
		if (!agendaDao.existeAgendaAtivaByAreaEvento(idEventoConsulta, idAreaConsulta))
			erros.addErro("Não existe agenda ativa para avaliação de destaques");
		
		if (!existeFichaSelecionada)
			erros.addErro("Selecione pelo menos um registro");

        if (!erros.isEmpty())
            addMensagens(erros);
		
		return erros.isEmpty();	
	}
	

	public boolean validarFichaCompleta(List<FichaDestaquePreenchida> fichasSelecionadasParaHomologacao) {
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(fichasSelecionadasParaHomologacao.size() > 0, "Fichas Selecionadas", erros);
		
		for (FichaDestaquePreenchida fichaDestaquePreenchida : fichasSelecionadasParaHomologacao) {
			
			ValidatorUtil.validateRequired(fichaDestaquePreenchida.getJustificativa(), "Justificativa/observações", erros);
			ValidatorUtil.validateRequired(fichaDestaquePreenchida.getParecer(), "Parecer", erros);
			
			for (QuesitoFichaDestaquePreenchida quesito : fichaDestaquePreenchida.getQuesitos()) {
				if (quesito.getQuesitoArea().isExibeParecer() && ValidatorUtil.isEmpty(quesito.getParecerArea()))
					erros.addErro(quesito.getQuesitoArea().getNome() + " - Parecer: Campo de preenchimento obrigatório");
				
				for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
					if (ValidatorUtil.isEmpty(item.getParecerArea()))
						erros.addErro(item.getItemArea().getTitulo() + " - Parecer: Campo de preenchimento obrigatório");
				}
			}
			
		}

		confirm.validate(erros);

        if (!erros.isEmpty())
            addMensagens(erros);
		
		return erros.isEmpty();
	}

	public long getFiltroIdEvento() {
		return filtroIdEvento;
	}

	public void setFiltroIdEvento(long filtroIdEvento) {
		this.filtroIdEvento = filtroIdEvento;
	}

	public long getFiltroIdArea() {
		return filtroIdArea;
	}

	public void setFiltroIdArea(long filtroIdArea) {
		this.filtroIdArea = filtroIdArea;
	}

	public List<FichaDestaquePreenchidaDto> getFichasPreenchidas() {
		return fichasPreenchidas;
	}

	public void setFichasPreenchidas(List<FichaDestaquePreenchidaDto> fichasPreenchidas) {
		this.fichasPreenchidas = fichasPreenchidas;
	}
	
	public ControladorPaginacaoListagem getComponentePaginacao() {
        return componentePaginacao;
    }

    public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
        this.componentePaginacao = componentePaginacao;
    }

	public String getDescricaoColunaTitulo() {
		return descricaoColunaTitulo;
	}

	public void setDescricaoColunaTitulo(String descricaoColunaTitulo) {
		this.descricaoColunaTitulo = descricaoColunaTitulo;
	}

	public boolean isExibeColunaAutor() {
		return exibeColunaAutor;
	}

	public void setExibeColunaAutor(boolean exibeColunaAutor) {
		this.exibeColunaAutor = exibeColunaAutor;
	}

	public boolean isExibeColunaDocente() {
		return exibeColunaDocente;
	}

	public void setExibeColunaDocente(boolean exibeColunaDocente) {
		this.exibeColunaDocente = exibeColunaDocente;
	}

	public String getTituloTipoDestaque() {
		if (obj == null)
			return "";
		
		if (obj.getIndicacaoEgresso() != null)
			return "Egresso de destaque";
		
		if (obj.getIndicacaoProducao() != null && obj.getIndicacaoProducao().getAddProducao() != null) {
			if (obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
				return "Trabalho de conclusão de destaque";
			else
				return "Produção intelectual de destaque";
		}
		
		return "";
	}
	
	public String getTituloParecerFicha() {
		if (obj == null)
			return "";
		
		if (obj.getIndicacaoEgresso() != null)
			return "Parecer para o egresso";
		
		if (obj.getIndicacaoProducao() != null && obj.getIndicacaoProducao().getAddProducao() != null) {
			if (obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
				return "Parecer para o trabalho de conclusão";
			else
				return "Parecer para a produção intelectual";
		}
		
		return "";
	}
	
	public boolean isIndicacaoEgresso() {
		return obj != null && obj.getIndicacaoEgresso() != null;
	}
	
	public boolean isIndicacaoProducao() {
		return 	obj != null && 
				obj.getIndicacaoProducao() != null && 
				obj.getIndicacaoProducao().getAddProducao() != null &&
				obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() != TipoProducao.TRABALHO_CONCLUSAO;				
	}
	
	public boolean isIndicacaoTrabalhoConclusao() {
		return 	obj != null && 
				obj.getIndicacaoProducao() != null && 
				obj.getIndicacaoProducao().getAddProducao() != null &&
				obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO;				
	}
	
	public boolean isCoordenadorArea() {
		return getUsuarioLogado().getCoordenadorArea() != null && 
				(obj.getFichaArea() == null || obj.getFichaArea().getArea().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
	}
	
	public boolean isCoordenadorAreaListagem() {
		return getUsuarioLogado().getCoordenadorArea() != null && 
				(idAreaConsulta > 0 && idAreaConsulta == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
	}
	
	public boolean isHomologar() {
		return homologar;
	}

	public void setHomologar(boolean homologar) {
		this.homologar = homologar;
	}

	public String getJustificativaHomologacaoEmBloco() {
		return justificativaHomologacaoEmBloco;
	}

	public void setJustificativaHomologacaoEmBloco(String justificativaHomologacaoEmBloco) {
		this.justificativaHomologacaoEmBloco = justificativaHomologacaoEmBloco;
	}

	public List<FichaDestaquePreenchida> getFichasSelecionadasParaHomologacao() {
		return fichasSelecionadasParaHomologacao;
	}

	public void setFichasSelecionadasParaHomologacao(List<FichaDestaquePreenchida> fichasSelecionadasParaHomologacao) {
		this.fichasSelecionadasParaHomologacao = fichasSelecionadasParaHomologacao;
	}

	public List<Long> getIdsFichasPreenchidas() {
		return idsFichasPreenchidas;
	}

	public void setIdsFichasPreenchidas(List<Long> idsFichasPreenchidas) {
		this.idsFichasPreenchidas = idsFichasPreenchidas;
	}
}
