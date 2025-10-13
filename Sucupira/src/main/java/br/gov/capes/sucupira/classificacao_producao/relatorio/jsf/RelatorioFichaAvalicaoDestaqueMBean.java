package br.gov.capes.sucupira.classificacao_producao.relatorio.jsf;

import java.awt.event.ActionEvent;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaqueSituacaoDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ItemFichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ItemFichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ParecerFichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.QuesitoFichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaqueAreaDto;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaqueSituacaoDto;
import br.gov.capes.sucupira.classificacao_producao.helper.RelatorioFichaAvalicaoDestaqueHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável pela geração do relatório de Pendências de Solicitações
 * 
 * @author Ubiratan Marques
 *
 */
@Named
@SessionScoped
public class RelatorioFichaAvalicaoDestaqueMBean extends SucupiraMBean<FichaAvaliacaoDestaque> {
	private static final long serialVersionUID = 7880529013686778469L;

	public final static String TRANSACAO = "sucupira_acompanhamentoFichaDestaques_consultar";

	private static final String LISTA = "/classificacao_producao/relatorio_ficha_destaque/listaRelatorioFichaDestaque";
	private static final String LISTA_SITUACAO = "/classificacao_producao/relatorio_ficha_destaque/listaSituacaoFichaDestaque";
	private static final String VIEW_FICHA_DESTAQUE_PREENCHIDA = "/classificacao_producao/relatorio_ficha_destaque/viewFichaAvaliacaoDestaquePreenchida";
	public final static String RELATORIO = "/classificacao_producao/relatorio_ficha_destaque/relatorio";
	public final static String RELATORIO_XLS = "xls";
	
	@Inject
	private FichaDestaqueSituacaoDao dao;

    @Inject
    private FichaDestaqueAreaDao fichaDestaqueAreaDao;    
	
    @Inject
    private FichaDestaquePreenchidaDao fichaDestaquePreenchidaDao;	
	
    @Inject
    private AgendaAvaliacaoDestaqueDao agendaDao;
    
    @Inject
    private ControladorPaginacaoListagem componentePaginacao;
	
    private List<FichaDestaquePreenchidaDto> fichasPreenchidas;
	private List<FichaDestaqueSituacaoDto> fichasDestaque;
	private List<FichaDestaqueSituacaoDto> fichasDestaqueComplemento;
	
	private FichaDestaquePreenchida fichaDestaquePreenchida;

	private long idEventoConsulta;
	private long idAreaAvaliacaoConsulta;
    private long idConsultorConsulta;
    private long idSituacaoConsulta;
	
    private long filtroIdEvento;
    private long filtroIdArea;
    private long filtroIdConsultor;
    
    private String descricaoColunaTitulo;
    
    private boolean checkEvento;
    private boolean checkArea;
    private boolean checkConsultor;    
    
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	private String tipoExibicaoRelatorioXls;

	/**
	 * Inicializa os objetos
	 */
	public void reset() {

		checkEvento = false;
		checkArea = false;
		checkConsultor = false;
		descricaoColunaTitulo = "";
		
		idEventoConsulta = 0;
		idAreaAvaliacaoConsulta = 0;
	    idConsultorConsulta = 0;
	    idSituacaoConsulta = 0;
		
	    filtroIdEvento = 0;
	    filtroIdArea = 0;
	    filtroIdConsultor = 0;		
		
		fichasDestaque = new ArrayList<FichaDestaqueSituacaoDto>();

		tipoExibicaoRelatorio = "html";
		tipoExibicaoRelatorioXls = "S";
	}

	public String iniciar() {
		checkTransacao(TRANSACAO);

		reset();

		return redirect(LISTA);
	}
	
	public String consultar() {
		if (validaConsulta()) {

            carregarDadosListagem();

            if (ValidatorUtil.isEmpty(fichasDestaque)) 
            	addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
            
            return redirect(LISTA); 
        }
		
        return redirect(LISTA);		
	}
	
	private boolean validaConsulta() {
        erros = new ListaMensagens();
        
        if (filtroIdEvento <= 0) {
            erros.addErro("Evento de indicação de destaques: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (filtroIdArea <= 0 && !isGestorDAV()) {
            erros.addErro("Área de avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (!erros.isEmpty())
            addMensagens(erros);

        return erros.isEmpty();
    }	
	
    public void carregarDadosListagem() {

    	fichasDestaque.clear();
        EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);

        idEventoConsulta = filtroIdEvento;
        idAreaAvaliacaoConsulta = filtroIdArea;
        idConsultorConsulta = filtroIdConsultor;	        
        
        if (!evento.getTipoEvento().isEventoIndicacaoEgresso()) {
        	descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
        	fichasDestaque = dao.findComplementoTotalizacaoAreaProducao(filtroIdEvento, filtroIdArea, filtroIdConsultor, 
        			dao.findTotalizacaoAreaProducao(filtroIdEvento, filtroIdArea, filtroIdConsultor));
        }else {
        	descricaoColunaTitulo = "Nome do egresso";
        	fichasDestaque = dao.findComplementoTotalizacaoAreaEgresso(filtroIdEvento, filtroIdArea, filtroIdConsultor, 
        			dao.findTotalizacaoAreaEgresso(filtroIdEvento, filtroIdArea, filtroIdConsultor));        	
        }
    }
    
    public void carregarDadosListagemSituacao() {

        EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, idEventoConsulta);
        List<Long> idsFichasPreenchidas = new ArrayList<>();

        if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
            fichasPreenchidas = fichaDestaquePreenchidaDao.findGeralByEventoEgresso(
            		idEventoConsulta,
            		idAreaAvaliacaoConsulta,
            		idSituacaoConsulta,
                    idConsultorConsulta,
                    0,
            		0,
					0,
					0,
                    idsFichasPreenchidas,
                    componentePaginacao.getPaginacao());
        } else {
            fichasPreenchidas = fichaDestaquePreenchidaDao.findGeralByEventoProducao(
            		idEventoConsulta,
            		idAreaAvaliacaoConsulta,
            		idSituacaoConsulta,
            		idConsultorConsulta,
                    0,
    				0,
					null,
					0,
					0,
					0,
                    idsFichasPreenchidas,
                    componentePaginacao.getPaginacao());
        }
    }    

	public String gerarRelatorio() throws Exception {
		checkTransacao(TRANSACAO);
		if (validaConsulta())
			return gerarXLS();
		else
			return LISTA;
		
	}

	private String gerarXLS() throws IOException {
		
		EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
		List<String[]> linhasPorSituacao = new ArrayList<String[]>();
		List<String[]> linhasPorArea = new ArrayList<String[]>();
		
		if (!evento.getTipoEvento().isEventoIndicacaoEgresso())
        	descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
        else 
        	descricaoColunaTitulo = "Nome do egresso";
					
		adicionarColunas(linhasPorSituacao, linhasPorArea);
				
		List<FichaDestaqueAreaDto> listaFichaDestaqueArea = new ArrayList<FichaDestaqueAreaDto>();
		List<FichaDestaqueSituacaoDto> listaFichaDestaqueSituacao = new ArrayList<>();
		
		if (!evento.getTipoEvento().isEventoIndicacaoEgresso()) {
        	listaFichaDestaqueArea = fichaDestaqueAreaDao.findFichaDestaqueAreaProducao(filtroIdEvento, filtroIdArea, filtroIdConsultor);
        	listaFichaDestaqueSituacao = dao.findComplementoTotalizacaoAreaProducao(filtroIdEvento, filtroIdArea, filtroIdConsultor, 
        			dao.findTotalizacaoAreaProducao(filtroIdEvento, filtroIdArea, filtroIdConsultor));
        }else {
        	listaFichaDestaqueArea = fichaDestaqueAreaDao.findFichaDestaqueAreaEgresso(filtroIdEvento, filtroIdArea, filtroIdConsultor);
        	listaFichaDestaqueSituacao = dao.findComplementoTotalizacaoAreaEgresso(filtroIdEvento, filtroIdArea, filtroIdConsultor, 
        			dao.findTotalizacaoAreaEgresso(filtroIdEvento, filtroIdArea, filtroIdConsultor));   
        }
		
		if(listaFichaDestaqueArea.isEmpty() || listaFichaDestaqueSituacao.isEmpty()) {
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
        
        adicionarLinhas(evento, linhasPorSituacao, linhasPorArea, listaFichaDestaqueArea, listaFichaDestaqueSituacao);
		
		if(ValidatorUtil.isNotEmpty(linhasPorSituacao) && ValidatorUtil.isNotEmpty(linhasPorSituacao)) {
			RelatorioFichaAvalicaoDestaqueHelper bean = BeanUtil.getBean(RelatorioFichaAvalicaoDestaqueHelper.class);
			
			bean.gerarXls(linhasPorSituacao, "Fichas_por_situacao");
			bean.gerarXls(linhasPorArea, "Fichas_por_area");
			SucupiraTempFile temFile = bean.finish();
			
			realizarDownloadArquivo(temFile, "xlsx", "relatório_ficha_avaliacao_destaques");
		}
			
		return null;
	}

	private void adicionarLinhas(EventoIndicacaoDestaque evento, List<String[]> linhasPorSituacao,
			List<String[]> linhasPorArea, List<FichaDestaqueAreaDto> listaFichaDestaqueArea,
			List<FichaDestaqueSituacaoDto> listaFichaDestaqueSituacao) {
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
        for (FichaDestaqueAreaDto fichaDestaqueArea: listaFichaDestaqueArea) {
        	linhasPorArea.add(new String[] {
					evento.getNome(),
					evento.getTipoEvento().getNome(),
					fichaDestaqueArea.getNomeAreaAvaliacao(),
					fichaDestaqueArea.getCodigoAreaAvaliacao(),
					fichaDestaqueArea.getSiglaIES(),
					fichaDestaqueArea.getCodigoPPG(),
					fichaDestaqueArea.getNomePPG(),
					fichaDestaqueArea.getNivel(),
					fichaDestaqueArea.getTituloProducao(),
					fichaDestaqueArea.getSituacaoFicha() != null ? !fichaDestaqueArea.getSituacaoFicha().isEmpty() ? fichaDestaqueArea.getSituacaoFicha() : "NÃO PREENCHIDA" : "NÃO PREENCHIDA",
					fichaDestaqueArea.getFichaEstornada(),
					fichaDestaqueArea.getResponsavelPreenchimento(),
					fichaDestaqueArea.getDataPreenchimento() != null? df.format(fichaDestaqueArea.getDataPreenchimento()): null,
					fichaDestaqueArea.getConceito(),
					fichaDestaqueArea.getParecerPreenchimento(),
					fichaDestaqueArea.getSituacaoFicha() != null ? fichaDestaqueArea.getSituacaoFicha().equalsIgnoreCase("homologada") ? fichaDestaqueArea.getResponsavelHomologacao() : "" : "",
					fichaDestaqueArea.getSituacaoFicha() != null ? fichaDestaqueArea.getSituacaoFicha().equalsIgnoreCase("homologada") ? df.format(fichaDestaqueArea.getDataPreenchimento()) : null : null,
					fichaDestaqueArea.getParecerHomologacao()
			});	
		}
        
        for (FichaDestaqueSituacaoDto fichaAvaliacaoDestaqueSituacaoDto: listaFichaDestaqueSituacao) {
			linhasPorSituacao.add(new String[] {
					evento.getNome(),
					evento.getTipoEvento().getNome(),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getNomeAreaAvaliacao()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalFichas()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalNaoPreenchida()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalIncompleta()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalFinalizada()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalDisponibilizadoHomologacao()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalPendenteIncompleta()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalPendenteFinalizada()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalHomologada()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalRetornada()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalEstornada()),
					String.valueOf(fichaAvaliacaoDestaqueSituacaoDto.getTotalDesbloqueada())
			});	
		}
	}

	private void adicionarColunas(List<String[]> linhasPorSituacao, List<String[]> linhasPorArea) {
		linhasPorSituacao.add(new String[] {"EVENTO", "TIPO EVENTO ", "ÁREAS DE AVALIAÇÃO",
				"TOTAL DE FICHAS", "NÃO PREENCHIDA", "INCOMPLETA", "FINALIZADA",
				"DISPONIBILIZADA PARA HOMOLOGAÇÃO", "PENDENTE HOMOLOGAÇÃO/INCOMPLETA",
				"PENDENTE HOMOLOGAÇÃO/FINALIZADA", "HOMOLOGADA", "RETORNADA",
				"ESTORNADA", "DESBLOQUEADA"});
		
		linhasPorArea.add(new String[] {"EVENTO", "TIPO EVENTO ", "ÁREA DE AVALIAÇÃO",
				"CÓDIGO DE ÁREA", "IES", "CÓDIGO PPG", "PROGRAMA",
				"NIVEL", descricaoColunaTitulo.toUpperCase(),
				"SITUAÇÃO DA FICHA", "ESTORNADA?", "RESPONSÁVEL PELO PREENCHIMENTO",
				"DATA PREENCHIMENTO", "CONCEITO", "PARECER PARA A ".concat(descricaoColunaTitulo.toUpperCase()),
				"RESPONSÁVEL PELA HOMOLOGAÇÃO", "DATA HOMOLOGAÇÃO", 
				"PARECER PARA A ".concat(descricaoColunaTitulo.toUpperCase()).concat(" NA HOMOLOGAÇÃO")});
	}
	
	public String redirecionarListaFichaPorSituacao(FichaDestaqueSituacaoDto ficha, long idSituacao) {
		
		idSituacaoConsulta = idSituacao;
		idAreaAvaliacaoConsulta = ficha.getIdAreaAvaliacao();
		
		carregarDadosListagemSituacao();
		
		return redirect(LISTA_SITUACAO);
	}
	
	public String atualizarValoresTipoRelatorio() {
		return LISTA;
	}

	public List<SelectItem> getAllAreaAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}
	
    public Collection<SelectItem> getAreasAvaliacao() throws Exception {
        if (isGestorDAV()) 
            return toSelectItens(getDao(FichaAvaliacaoDestaqueAreaDao.class).findAreasByFichaDestaqueArea(filtroIdEvento, new ArrayList<Long>()), "id", "nome");
        
        if (getUsuarioLogado().coordenadorArea()) {
        	return toSelectItens(getDao(FichaAvaliacaoDestaqueAreaDao.class)
        			.findAreasByFichaDestaqueArea(filtroIdEvento, SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas())), "id", "nome");
        }
    	
        return new ArrayList<>();
    }
	
    public Collection<SelectItem> getEventosIndicacao() {
        return toSelectItens(
            getDao(EventoIndicacaoDestaqueDao.class).findAllEventosComFichaValidada(),
            "id",
            "nome");
    }
    
    public Collection<SelectItem> getConsultores() {
        if (filtroIdEvento == 0 || filtroIdArea == 0)
            return new ArrayList<>();

        return toSelectItens(agendaDao.findConsultoresByEventoIndicacaoAreaComAgendasAtivas(filtroIdEvento, filtroIdArea), "id", "nmPessoa");
    }
    
    public String carregarFichaDestquePreenchida(ActionEvent event) {
    	System.out.println("carregarFichaDestquePreenchida()");
    	
    	return redirect(VIEW_FICHA_DESTAQUE_PREENCHIDA);
    }
    
    private void populaFichaDestaque(long idIndicacao, long idEvento, long idArea, boolean isIndicacaoEgresso, boolean existeFicha) {
        if (!existeFicha) {
            FichaAvaliacaoDestaqueArea fichaArea = getDao(FichaAvaliacaoDestaqueAreaDao.class).findFichaAreaByEventoArea(idEvento, idArea);
            carregarQuesitosItensPareceres();
            if (fichaDestaquePreenchida == null) {
            	fichaDestaquePreenchida = new FichaDestaquePreenchida();
            	fichaDestaquePreenchida.setParecer(new ParecerFichaDestaqueArea());
            	fichaDestaquePreenchida.setQuesitos(new ArrayList<QuesitoFichaDestaquePreenchida>());

                if (ValidatorUtil.isNotEmpty(fichaArea.getQuesitos())) {
                    for (QuesitoFichaDestaqueArea quesitoArea : fichaArea.getQuesitos()) {

                        QuesitoFichaDestaquePreenchida quesito = new QuesitoFichaDestaquePreenchida();
                        quesito.setQuesitoArea(quesitoArea);
                        quesito.setParecerArea(new ParecerFichaDestaqueArea());

                        for (ItemFichaDestaqueArea itemArea : quesitoArea.getItens()) {
                            ItemFichaDestaquePreenchida item = new ItemFichaDestaquePreenchida();
                            item.setParecerArea(new ParecerFichaDestaqueArea());
                            item.setItemArea(itemArea);
                        }
                    }
                }
            }

            if (isIndicacaoEgresso)
            	fichaDestaquePreenchida.setIndicacaoEgresso(getGenericDao().findByPrimaryKey(IndicacaoDestaqueEgresso.class, idIndicacao));
            else
            	fichaDestaquePreenchida.setIndicacaoProducao(getGenericDao().findByPrimaryKey(IndicacaoDestaqueProducao.class, idIndicacao));

        } else {
            carregarDadosFichaPreenchida(isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0, null);
        }
    }    
	
    private void carregarDadosFichaPreenchida(long idIndicacaoEgresso, long idIndicacaoProducao, ConsultorAgendaDestaque consultor) {
        if (idIndicacaoEgresso > 0) {
        	fichaDestaquePreenchida = getGenericDao().findByExactField(FichaDestaquePreenchida.class, "indicacaoEgresso.id", idIndicacaoEgresso);
        } else if (idIndicacaoProducao > 0) {
        	fichaDestaquePreenchida = getGenericDao().findByExactField(FichaDestaquePreenchida.class, "indicacaoProducao.id", idIndicacaoProducao);
        }

        if (fichaDestaquePreenchida.getConsultor() == null && consultor != null) {
        	fichaDestaquePreenchida.setConsultor(consultor);
        }
        carregarQuesitosItensPareceres();
    }
    
    private void carregarQuesitosItensPareceres() {
        if (fichaDestaquePreenchida != null) {
        	fichaDestaquePreenchida.setQuesitos(getDao(QuesitoFichaDestaquePreenchidaDao.class).findByFichaPreenchida(obj.getId()));

            for (QuesitoFichaDestaquePreenchida quesito : fichaDestaquePreenchida.getQuesitos()) {
                if (quesito.getParecerArea() == null)
                    quesito.setParecerArea(new ParecerFichaDestaqueArea());

                quesito.setItens(getDao(ItemFichaDestaquePreenchidaDao.class).findByQuesitoFichaPreenchida(quesito.getId()));
                for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
                    if (item.getParecerArea() == null)
                        item.setParecerArea(new ParecerFichaDestaqueArea());
                }

                quesito.getQuesitoArea().setItens(getDao(ItemFichaDestaqueAreaDao.class).findByQuesitoArea(quesito.getQuesitoArea().getId()));
                quesito.getQuesitoArea().setPareceres(getDao(ParecerFichaDestaqueAreaDao.class).findByQuesito(quesito.getQuesitoArea().getId()));
            }

            fichaDestaquePreenchida.getFichaArea().setPareceres(getDao(ParecerFichaDestaqueAreaDao.class).findByFicha(fichaDestaquePreenchida.getFichaArea().getId()));

            if (fichaDestaquePreenchida.getParecer() == null)
            	fichaDestaquePreenchida.setParecer(new ParecerFichaDestaqueArea());
        }
    }    
    
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}
	
	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
	
	public boolean isCheckEvento() {
		return this.checkEvento;
	}
	
	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}
	
	public boolean isCheckArea() {
		return checkArea;
	}
	
	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}
	
	public boolean isCheckConsultor() {
		return checkConsultor;
	}
	
	public void setCheckConsultor(boolean checkConsultor) {
		this.checkConsultor = checkConsultor;
	}

	public List<FichaDestaqueSituacaoDto> getFichasDestaque() {
		return fichasDestaque;
	}
	
	public void setFichasDestaque(List<FichaDestaqueSituacaoDto> fichasDestaque) {
		this.fichasDestaque = fichasDestaque;
	}
	
	public long getFiltroIdArea() {
		return filtroIdArea;
	}
	
	public void setFiltroIdArea(long filtroIdArea) {
		this.filtroIdArea = filtroIdArea;
	}
	
	public long getFiltroIdEvento() {
		return filtroIdEvento;
	}
	
	public void setFiltroIdEvento(long filtroIdEvento) {
		this.filtroIdEvento = filtroIdEvento;
	}
	
	public long getFiltroIdConsultor() {
		return filtroIdConsultor;
	}
	
	public void setFiltroIdConsultor(long filtroIdConsultor) {
		this.filtroIdConsultor = filtroIdConsultor;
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
	
	public String getTipoExibicaoRelatorioXls() {
		return tipoExibicaoRelatorioXls;
	}
	
	public void setTipoExibicaoRelatorioXls(String tipoExibicaoRelatorioXls) {
		this.tipoExibicaoRelatorioXls = tipoExibicaoRelatorioXls;
	}
	
	public FichaDestaquePreenchida getFichaDestaquePreenchida() {
		return fichaDestaquePreenchida;
	}
	
	public void setFichaDestaquePreenchida(FichaDestaquePreenchida fichaDestaquePreenchida) {
		this.fichaDestaquePreenchida = fichaDestaquePreenchida;
	}
}
