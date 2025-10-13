package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.arq.util.XlsUtil;
import br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueDocenteDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ItemFichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ItemFichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.ParecerFichaDestaqueAreaDao;
import br.gov.capes.sucupira.classificacao_producao.dao.QuesitoFichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.relatorio.RelatorioFichaClassificacaoDestaque;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddContextoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;


@SucupiraScoped
public class PreenchimentoFichaAvaliacaoDestaqueMBean extends SucupiraMBean<FichaDestaquePreenchida> {

    private static final String FORM = "/classificacao_producao/preencher_ficha_destaque/formPreencherFichaDestaque";
    private static final String CONSULTAR = "/classificacao_producao/preencher_ficha_destaque/listarFichasDestaque";
    private static final String LISTA = "/classificacao_producao/preencher_ficha_destaque/listaPreencherFichaDestaque.xhtml";
    private static final String LISTA_HOMOLOGACAO = "/classificacao_producao/preencher_ficha_destaque/listaHomologarFichaDestaque";

    private static final String TRANSACAO = "sucupira_preencherFichaAvaliacaoDestaque_gerenciar";
    
    private ProgramaInstituicaoEnsinoAdapter programaIes;

    @Inject
    private AgendaAvaliacaoDestaqueDao agendaDao;

    @Inject
    private FichaDestaquePreenchidaDao dao;

    @Inject
    private ControladorPaginacaoListagem componentePaginacao;
    
    @Inject
	private EventoIndicacaoDestaqueDao daoEvento;
    
    @Inject
	private AddContextoDao daoAddContexto;

	@Inject
	private EventoIndicacaoDestaqueDao eventoDestaqueDao;
	
    @EJB
    private ProcessadorFichaDestaquePreenchida processador;

    /**
     * Responsável pelas validações de de dados de CPF e senha
     */
    @Inject
    private ConfirmacaoCpfSenha confirm;

    private boolean checkEvento;
    private boolean checkArea;
    private boolean checkSituacao;
    private boolean checkConsultor;
    private boolean checkPrograma;
    private boolean checkInstituicao;
    private boolean checkModalidade;
    private boolean checkAreaBasica;
    private boolean checkTitulo;
    private boolean checkDocente;
    private boolean checkTipoEvento;
    private boolean temFichaParaHomologar;
    private boolean habilitaBotaoHomologarTodas;

    private long filtroIdEvento;
    private long filtroIdArea;
    private long filtroIdSituacao;
    private long filtroIdPessoaConsultor;
    private long filtroIdDocente;
    private long filtroIdModalidade;
    private String filtroTituloObra;
    private long filtroIdTipoEvento;
    
    /** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	private String tipoExibicaoRelatorioXls;

    
    private long idAreaConsulta;
    private long idEventoConsulta;
    
    private AreaConhecimento area;
    private Programa programa;
    private InstituicaoEnsino ies;
    private List<SelectItem> programas;
    private EventoIndicacaoDestaque evento;
	private boolean isRealizarConsulta;
   
    private String descricaoColunaTitulo;
    private boolean exibeColunaAutor;
    private boolean exibeColunaDocente;

    private List<FichaDestaquePreenchidaDto> fichasPreenchidas;
    private List<FichaDestaquePreenchidaDto> fichasSelecionadasParaHomologacao;
    private List<Long> idsFichasPreenchidas = new ArrayList<>();

    private String justificativaHomologacaoEmBloco;

    private boolean homologar;
    
    private boolean isConsultar;
    
    private int ordenacaoColuna;
    
    private List<EventoIndicacaoDestaque> eventos;
	
	private List<EventoIndicacaoAno> anos;
	
	private List<TipoProducao> allTipo;
	
	private List<EventoIndicacaoSubtipo> subtipos;
	
	private List<SubtipoProducao> allSubtipo;
	
	private List<AddContexto> allContexto;
	
	private List<IndicacaoDestaqueTrabalhoConclusao> indicados;
	
	private boolean checkAnoBase;
	private List<Integer> anoBase;
	
	private boolean eventoTCC;
	
	private boolean isTcc;
	private boolean isProducao;
	private boolean isEgresso;

    @PostConstruct
    public void init() throws Exception {
    	
    	if(!isUsuarioDAV())
    		checkTransacao(TRANSACAO);

        if (isExisteParametro("homologar")) {
            this.homologar = getParameterBoolean("homologar");
        }
        
        if (isExisteParametro("isConsultar")) {
            this.isConsultar = getParameterBoolean("isConsultar");
        }

        if (isExisteParametro("filtroIdEvento") || isExisteParametro("filtroIdArea") 
        		|| isExisteParametro("filtroIdSituacao") || isExisteParametro("filtroIdPessoaConsultor")
        			|| isExisteParametro("filtroIdDocente") || isExisteParametro("filtroIdModalidade")
        				|| isExisteParametro("filtroTituloObra") || isExisteParametro("programaId")
        					|| isExisteParametro("iesId") || isExisteParametro("areaBasicaId")
        						|| isExisteParametro("programaNome") || isExisteParametro("iesNome")
        							|| isExisteParametro("areaBasicaNome") || isExisteParametro("isRealizarConsulta")) {

            filtroIdEvento = isExisteParametro("filtroIdEvento") ? getParameterLong("filtroIdEvento") : 0;
            filtroIdArea = isExisteParametro("filtroIdArea") ? getParameterLong("filtroIdArea") : 0;
            filtroIdSituacao = isExisteParametro("filtroIdSituacao") ? getParameterLong("filtroIdSituacao") : 0;
            filtroIdPessoaConsultor = isExisteParametro("filtroIdPessoaConsultor") ? getParameterLong("filtroIdPessoaConsultor") : 0;
            
            filtroIdDocente = isExisteParametro("filtroIdDocente") ? getParameterLong("filtroIdDocente") : 0;
            filtroIdModalidade = isExisteParametro("filtroIdModalidade") ? getParameterLong("filtroIdModalidade") : 0;
            filtroTituloObra = isExisteParametro("filtroTituloObra") ? getParameter("filtroTituloObra") : "";
            ordenacaoColuna = isExisteParametro("ordenacaoColuna") ? getParameterInt("ordenacaoColuna") : 0;
            
            long programaId = isExisteParametro("programaId") ? getParameterLong("programaId") : 0;
            long iesId = isExisteParametro("iesId") ? getParameterLong("iesId") : 0;
            long areaBasicaId = isExisteParametro("areaBasicaId") ? getParameterLong("areaBasicaId") : 0;
            String nomePrograma = isExisteParametro("programaNome") ? getParameter("programaNome") : "";
            String nomeIes = isExisteParametro("iesNome") ? getParameter("iesNome") : "";
            String nomeArea = isExisteParametro("areaBasicaNome") ? getParameter("areaBasicaNome") : "";
            
            isRealizarConsulta = isExisteParametro("isRealizarConsulta") ? getParameterBoolean("isRealizarConsulta"): false;
            
            programa = new Programa();
            ies = new InstituicaoEnsino();
            area = new AreaConhecimento();

            programa.setId(programaId);
            programa.setNome(nomePrograma);
            
            ies.setId(iesId);
            ies.setNmPessoa(nomeIes);
            
            area.setId(areaBasicaId);
            area.setNome(nomeArea);
            
            checkEvento = true;
            checkArea = true;
            checkTipoEvento = true;
            checkSituacao = filtroIdSituacao > 0;
            checkConsultor = filtroIdPessoaConsultor > 0;

            checkDocente = filtroIdDocente > 0;
            checkModalidade = filtroIdModalidade > 0;
            checkTitulo = ValidatorUtil.isNotEmpty(filtroTituloObra);
            checkPrograma = programaId > 0;
            checkInstituicao = iesId > 0;
            checkAreaBasica = areaBasicaId > 0;
            
            
            atualizaTipoEvento();
            atualizarProgramasListagem(null);
            
           setTipoExibicaoRelatorio("html");
            
            if (isRealizarConsulta)
                consultar();


        } else {
            checkEvento = true;
            checkArea = true;
            checkTipoEvento = true;

            checkSituacao = false;
            checkConsultor = false;
            
            checkDocente = false;
            checkModalidade = false;
            checkTitulo = false;
            checkPrograma = false;
            checkInstituicao = false;
            checkAreaBasica = false;

            filtroIdEvento = 0;
            filtroIdArea = 0;
            filtroIdSituacao = 0;
            filtroIdPessoaConsultor = 0;
            descricaoColunaTitulo = "";
            
            filtroIdDocente = 0;
            filtroIdModalidade = 0;
            filtroTituloObra = "";
            
            programa = new Programa();
            ies = new InstituicaoEnsino();
            area = new AreaConhecimento();
            
            tipoExibicaoRelatorio = "html";

            fichasPreenchidas = new ArrayList<>();
        }

        if (isExisteParametro("idIndicacaoSelecionar"))
            selecionarFicha();

        if (isExisteParametro("idIndicacaoVisualizar"))
            visualizarFicha();

        //fichasSelecionadasParaHomologacao = new ArrayList<>();
    }
    
    private List<Integer> getAnosEvento() {
		List<Integer> anosBase = new ArrayList<Integer>();
		if (ValidatorUtil.isNotEmpty(anos)) {
			for (EventoIndicacaoAno ano : anos) {
				anosBase.add(ano.getAnoBase());
			}
		}
		return anosBase;
	}    

    public void consultar() {

        if (validaConsulta()) {
        	
        	if(isConsultar)
        		if(!validaPeriodoIndicacao()) {
        			redirect(LISTA);
        			return;
        		}
            componentePaginacao.setPaginacao(new PaginacaoListagem(1));

            idAreaConsulta = filtroIdArea;
            idEventoConsulta = filtroIdEvento;
            
            if (getTipoExibicaoRelatorio().equals("xlsx")) {
            	try {
					gerarXLS();
				} catch (IOException e) {
					e.printStackTrace();
				}
            } else {
            	carregarDadosListagem();


            	if (ValidatorUtil.isEmpty(fichasPreenchidas))
            		addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
            }
        } else redirect(LISTA);
    }
    
    private boolean validaPeriodoIndicacao() {
    	erros = new ListaMensagens();

    	EventoIndicacaoDestaque evento = getGenericDao().findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
    	
    	if(!evento.getFimIndicacao().before(CalendarUtil.descartarHoras(new Date())))
    		erros.addErro(" A consulta dos destaques indicados pelos programas só pode ser realizada após o encerramento do período de indicação.");
    	
    	if (!erros.isEmpty())
            addMensagens(erros);

        return erros.isEmpty();
	}

	public int indexColunaTipoEvento(int colunaIndex) {
    	Map<Integer, Integer> colunasMap = new HashMap<Integer, Integer>();
    	
    	if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
    		colunasMap.put(0, 2);
    		colunasMap.put(1, 2);
    		colunasMap.put(2, 2);
    		colunasMap.put(3, 3);
    		colunasMap.put(4, 5);
    		colunasMap.put(5, 7);
    		colunasMap.put(6, 10);
    	}else {
    		colunasMap.put(0, 2);
    		colunasMap.put(1, 3);
    		colunasMap.put(2, 4);
    		colunasMap.put(3, 5);
    		colunasMap.put(4, 7);
    		colunasMap.put(5, 9);
    		colunasMap.put(6, 12);
    	}
    	
    	return colunasMap.get(colunaIndex);
    }
    
    public String linkPaginaOrdenacao() {
    	return LISTA;
    }    

    public String preparaFichasParaHomologacao(boolean homologarTodas) throws Exception {

        if(homologarTodas) {

            return redirect(LISTA_HOMOLOGACAO + "?homologar=" + idsFichasPreenchidas + "&idEvento=" + filtroIdEvento + "&idArea=" + filtroIdArea + "&idModalidade=" + filtroIdModalidade + "&homologarTodas=true&");

        } else {
            if(ValidatorUtil.isEmpty(idsFichasPreenchidas)) {
                addMensagemAviso("É necessário selecionar pelo menos uma ficha para homologação.");
                return null;
            }

            return redirect(LISTA_HOMOLOGACAO + "?homologar=" + idsFichasPreenchidas + "&idEvento=" + filtroIdEvento + "&idArea=" + filtroIdArea + "&homologarTodas=false&");
        }

    	
    }

    public void carregarDadosListagem() {

        EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);

        exibeColunaDocente = evento.getTipoEvento().isEventoIndicacaoDocente();
        exibeColunaAutor = !evento.getTipoEvento().isEventoIndicacaoEgresso() && !isConsultar;

        if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
            descricaoColunaTitulo = "Nome do egresso";
            fichasPreenchidas = dao.findGeralByEventoEgresso(
                    filtroIdEvento,
                    filtroIdArea,
                    checkSituacao ? filtroIdSituacao : 0,
                    checkConsultor ? filtroIdPessoaConsultor : 0,
                    checkPrograma ? programa.getId() : 0,
            		checkInstituicao ? ies.getId() : 0,
					checkModalidade ? filtroIdModalidade : 0,
					checkAreaBasica ? area.getId() : 0,
                    idsFichasPreenchidas,
                    componentePaginacao.getPaginacao(),
                    ordenacaoColuna,
                    checkAnoBase ? anoBase : null);
        } else {
            descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
            fichasPreenchidas = dao.findGeralByEventoProducao(
                    filtroIdEvento,
                    filtroIdArea,
                    checkSituacao ? filtroIdSituacao : 0,
                    checkConsultor ? filtroIdPessoaConsultor : 0,
            		checkPrograma ? programa.getId() : 0,
    				checkInstituicao ? ies.getId() : 0,
					checkTitulo ? filtroTituloObra : null,
					checkModalidade ? filtroIdModalidade : 0,
					checkDocente ? filtroIdDocente : 0,
					checkAreaBasica ? area.getId() : 0,
                    idsFichasPreenchidas,
                    componentePaginacao.getPaginacao(),
                    ordenacaoColuna,
                    checkAnoBase ? anoBase : null, isConsultar);
        }

        carregarValoresBotoesDaListagem();
    }

    private void carregarValoresBotoesDaListagem() {
        int countDisponivelParaHomolocacao = 0;
        if (ValidatorUtil.isNotEmpty(fichasPreenchidas)) {
            for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
                if(dto.getIdSituacaoFicha() == 4 )
                    countDisponivelParaHomolocacao ++;

            	if(this.homologar) {
            		if (dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.DISPONIBILIZADA_PARA_HOMOLOGACAO ||
                            	dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.ESTORNADA) {
            			dto.setExibeBotaoSelecionar(true);
            			dto.setExibeCheckBox(true);
            		}
            	} else {
            		
	                if (dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA 
	                		|| dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.DESBLOQUEADA
	                			|| ValidatorUtil.isEmpty(dto.getIdPessoaConsultor()))
	                    dto.setExibeBotaoSelecionar(true);
	
	                if (getUsuarioLogado().getPessoaFisica().getId() == dto.getIdPessoaConsultor()) {
	
	                    if (dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.INCOMPLETA ||
	                            dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.FINALIZADA ||
	                            dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_FINALIZADA ||
	                            dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_INCOMPLETA ||
	                            dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.RETORNADA)
	                        dto.setExibeBotaoSelecionar(true);
	
	
	                    if (dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.FINALIZADA ||
	                            dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_FINALIZADA)
	                        dto.setExibeCheckBox(true);
	
	                }
	                
	                if (dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.HOMOLOGADA ||
	                        dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.DISPONIBILIZADA_PARA_HOMOLOGACAO ||
	                        	dto.getIdSituacaoFicha() == TipoSituacaoFichaDestaquePreenchida.ESTORNADA)
	                    dto.setDesabilitaBotaoSelecionar(true);
	
	                if (dto.getIdSituacaoFicha() != TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA)
	                    dto.setExibeBotaoRelatorio(true);
            	}
            }
            setTemFichaParaHomologar(countDisponivelParaHomolocacao > 0 );
            setHabilitaBotaoHomologarTodas(isTemFichaParaHomologar() && isCoordenadorAreaListagem());
        }
    }

    private boolean validaConsulta() {
        erros = new ListaMensagens();
        
        if (filtroIdEvento <= 0)
            erros.addErro("Evento de indicação de destaques: Campo selecionado deve ser de preenchimento obrigatório.");

        if (filtroIdArea <= 0)
            erros.addErro("Área de avaliação: Campo selecionado deve ser de preenchimento obrigatório.");

        if (checkSituacao && filtroIdSituacao <= 0)
            erros.addErro("Situação da ficha: Campo selecionado deve ser de preenchimento obrigatório.");

        if (checkConsultor && filtroIdPessoaConsultor <= 0)
            erros.addErro("Consultor associado: Campo selecionado deve ser de preenchimento obrigatório.");

        if (filtroIdEvento > 0 && filtroIdArea > 0 && !isConsultar) {
            ConsultorAgendaDestaque consultor = agendaDao.findConsultorByEventoAreaPessoa(filtroIdEvento, filtroIdArea, getUsuarioLogado().getPessoaFisica().getId());
            if (consultor == null)
                erros.addErro("Não existe evento de indicação de destaques associado ao consultor/coordenador.");
        }
        
        if (checkPrograma && programa.getId() <= 0) {
        	erros.addErro("Programa: Campo selecionado deve ser de preenchimento obrigatório.");
        }
        
        if (checkInstituicao && ies.getId() <= 0) {
        	erros.addErro("Instituição de Ensino: Campo selecionado deve ser de preenchimento obrigatório.");
        }
        
        if (checkAreaBasica && area.getId() <= 0) {
        	erros.addErro("Área Básica: Campo selecionado deve ser de preenchimento obrigatório.");
        }
        
        if (checkDocente && filtroIdDocente <= 0) {
        	erros.addErro("Docente Permanente: Campo selecionado deve ser de preenchimento obrigatório.");
        }
        
        if (checkTitulo && ValidatorUtil.isEmpty(filtroTituloObra)) {
        	erros.addErro("Titulo da obra: Campo selecionado deve ser de preenchimento obrigatório.");
        }
        
        if (checkModalidade && filtroIdModalidade <= 0) {
        	erros.addErro("Modalidade: Campo selecionado deve ser de preenchimento obrigatório.");
        }

        if (!erros.isEmpty())
            addMensagens(erros);

        return erros.isEmpty();
    }

    public void visualizarFicha() {
        long idIndicacao = getParameterLong("idIndicacaoVisualizar");
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
        boolean isIndicacaoEgresso = getParameterBoolean("isIndicacaoEgresso");
        boolean existeFicha = getParameterBoolean("isExisteFicha");

        populaFichaDestaque(idIndicacao, idEvento, idArea, isIndicacaoEgresso, existeFicha);
    }

    private void populaFichaDestaque(long idIndicacao, long idEvento, long idArea, boolean isIndicacaoEgresso, boolean existeFicha) {
        if (!existeFicha) {
            FichaAvaliacaoDestaqueArea fichaArea = getDao(FichaAvaliacaoDestaqueAreaDao.class).findFichaAreaByEventoArea(idEvento, idArea);
            carregarQuesitosItensPareceres();
            if (obj == null) {
                obj = new FichaDestaquePreenchida();
                obj.setParecer(new ParecerFichaDestaqueArea());
                obj.setQuesitos(new ArrayList<QuesitoFichaDestaquePreenchida>());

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
                obj.setIndicacaoEgresso(getGenericDao().findByPrimaryKey(IndicacaoDestaqueEgresso.class, idIndicacao));
            else
                obj.setIndicacaoProducao(getGenericDao().findByPrimaryKey(IndicacaoDestaqueProducao.class, idIndicacao));

        } else {
            carregarDadosFichaPreenchida(isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0, null);
        }
    }

    public String selecionarFicha() throws DAOException {
        iniciarConversacao();

        long idIndicacao = getParameterLong("idIndicacaoSelecionar");
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
//        long idFicha = getParameterLong("idFicha");
        boolean isIndicacaoEgresso = getParameterBoolean("isIndicacaoEgresso");
        boolean existeFicha = getParameterBoolean("isExisteFicha");

        ConsultorAgendaDestaque consultor = agendaDao.findConsultorByEventoAreaPessoa(idEvento, idArea, getUsuarioLogado().getPessoaFisica().getId());
        if (!existeFicha) {
            FichaAvaliacaoDestaqueArea fichaArea = getDao(FichaAvaliacaoDestaqueAreaDao.class).findFichaAreaByEventoArea(idEvento, idArea);

            if (fichaArea != null) {
                obj = processador.criarFichaPreenchimento(fichaArea, consultor, isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0);
            }

            carregarQuesitosItensPareceres();

            if (isIndicacaoEgresso)
                obj.setIndicacaoEgresso(getGenericDao().findByPrimaryKey(IndicacaoDestaqueEgresso.class, idIndicacao));
            else
                obj.setIndicacaoProducao(getGenericDao().findByPrimaryKey(IndicacaoDestaqueProducao.class, idIndicacao));


        } else {
            carregarDadosFichaPreenchida(isIndicacaoEgresso ? idIndicacao : 0, !isIndicacaoEgresso ? idIndicacao : 0, consultor);
        }

        return redirect(FORM);
    }

    private void carregarDadosFichaPreenchida(long idIndicacaoEgresso, long idIndicacaoProducao, ConsultorAgendaDestaque consultor) {
        if (idIndicacaoEgresso > 0) {
            obj = getGenericDao().findByExactField(FichaDestaquePreenchida.class, "indicacaoEgresso.id", idIndicacaoEgresso);
            isEgresso = true;
        } else if (idIndicacaoProducao > 0) {
            obj = dao.getFichaByIndicacao(idIndicacaoProducao);
            
            if(obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
            	isTcc = true;
            else
            	isProducao = true;
        }

        if (obj.getConsultor() == null && consultor != null) {
            obj.setConsultor(consultor);
        }
        carregarQuesitosItensPareceres();
    }

    private void carregarQuesitosItensPareceres() {
        if (obj != null) {
            obj.setQuesitos(getDao(QuesitoFichaDestaquePreenchidaDao.class).findByFichaPreenchida(obj.getId()));

            for (QuesitoFichaDestaquePreenchida quesito : obj.getQuesitos()) {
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

            obj.getFichaArea().setPareceres(getDao(ParecerFichaDestaqueAreaDao.class).findByFicha(obj.getFichaArea().getId()));

            if (obj.getParecer() == null)
                obj.setParecer(new ParecerFichaDestaqueArea());
        }
    }

    public String homologarFicha() throws Exception {

        if (!validarFichaCompleta())
            return null;

        processador.homologarFicha(obj);

        addMensagemInformacao("Ficha de avaliação homologada com sucesso");

        return redirect(LISTA + "?homologar=" + homologar + "&filtroIdEvento=" + filtroIdEvento + "&filtroIdArea=" 
				+ filtroIdArea + "&filtroIdSituacao=" + filtroIdSituacao + "&filtroIdPessoaConsultor=" + filtroIdPessoaConsultor 
				+ "&filtroIdDocente=" + filtroIdDocente + "&filtroIdModalidade=" + filtroIdModalidade + "&filtroTituloObra=" + filtroTituloObra
					+ "&programaId=" + programa.getId() + "&iesId=" + ies.getId() + "&areaBasicaId=" + area.getId()
						+ "&programaNome=" + programa.getNome() + "&iesNome=" + ies.getNmPessoa() + "&isRealizarConsulta=" + true + "&");
    }

    public String disponibilizarFichaParaHomologacao() throws Exception {

        if (!validarFichaCompleta())
            return null;

        processador.disponibilizarFichaParaHomologacao(obj);

        addMensagemInformacao("Ficha de avaliação disponibilizada para homologação com sucesso");

        return redirect(LISTA + "?homologar=" + homologar + "&filtroIdEvento=" + filtroIdEvento + "&filtroIdArea=" 
				+ filtroIdArea + "&filtroIdSituacao=" + filtroIdSituacao + "&filtroIdPessoaConsultor=" + filtroIdPessoaConsultor 
				+ "&filtroIdDocente=" + filtroIdDocente + "&filtroIdModalidade=" + filtroIdModalidade + "&filtroTituloObra=" + filtroTituloObra
					+ "&programaId=" + programa.getId() + "&iesId=" + ies.getId() + "&areaBasicaId=" + area.getId()
						+ "&programaNome=" + programa.getNome() + "&iesNome=" + ies.getNmPessoa() + "&isRealizarConsulta=" + true + "&");
        		
        		
    }

    public void selecionarFichasParaListaDeHomologacao() throws Exception {
        idsFichasPreenchidas.clear();

        for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
            if (dto.isSelecionado()) {
                idsFichasPreenchidas.add(dto.getIdFichaDestaquePreenchida());
            }
        }
    }

    public String disponibilizarFichasSelecionadasParaHomologacao() throws Exception {

        if (!validaFichasSelecionadas())
            return null;

        List<Long> idsFichasPreenchidas = new ArrayList<>();
        for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {
            if (dto.isSelecionado())
                idsFichasPreenchidas.add(dto.getIdFichaDestaquePreenchida());
        }
        processador.disponibilizarFichasSelecionadasParaHomologacao(idsFichasPreenchidas);

        addMensagemInformacao("Ficha(s) de avaliação disponibilizada(s) para homologação com sucesso");

        return redirect(LISTA + "?homologar=" + homologar + "&filtroIdEvento=" + filtroIdEvento + "&filtroIdArea=" + filtroIdArea + "&filtroIdSituacao=" + filtroIdSituacao + "&filtroIdPessoaConsultor=" + filtroIdPessoaConsultor + "&");
    }

    private boolean validaFichasSelecionadas() {
        erros = new ListaMensagens();

        boolean existeFichaSelecionada = false;

        for (FichaDestaquePreenchidaDto dto : fichasPreenchidas) {

            if (dto.isSelecionado()) {
                existeFichaSelecionada = true;

                if (dto.getIdSituacaoFicha() != TipoSituacaoFichaDestaquePreenchida.FINALIZADA &&
                        dto.getIdSituacaoFicha() != TipoSituacaoFichaDestaquePreenchida.PENDENTE_HOMOLOGACAO_FINALIZADA) {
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

    public void salvarContinuar() throws Exception {

        processador.salvarFicha(obj, isCoordenadorArea(), this.filtroIdEvento, this.filtroIdArea, false);

        carregarDadosFichaPreenchida(obj.getIndicacaoEgresso() != null ? obj.getIndicacaoEgresso().getId() : 0,
                obj.getIndicacaoProducao() != null ? obj.getIndicacaoProducao().getId() : 0, null);

        addMensagemInformacao("Dados salvos com sucesso");
    }

    public String salvarFechar() throws Exception {

        processador.salvarFicha(obj, isCoordenadorArea(), this.filtroIdEvento, this.filtroIdArea, true);

        addMensagemInformacao("Dados salvos com sucesso");

        return redirect(LISTA + "?homologar=" + homologar + "&filtroIdEvento=" + filtroIdEvento + "&filtroIdArea=" 
        					+ filtroIdArea + "&filtroIdSituacao=" + filtroIdSituacao + "&filtroIdPessoaConsultor=" + filtroIdPessoaConsultor 
        						+ "&filtroIdDocente=" + filtroIdDocente + "&filtroIdModalidade=" + filtroIdModalidade + "&filtroTituloObra=" + filtroTituloObra
        							+ "&programaId=" + programa.getId() + "&iesId=" + ies.getId() + "&areaBasicaId=" + area.getId()
        								+ "&programaNome=" + programa.getNome() + "&iesNome=" + ies.getNmPessoa() + "&isRealizarConsulta=" + true + "&");
    }

    public String retornarAoConsultor() throws Exception {

        if (!validarRetornoFichaConsultor())
            return null;


        processador.retornarAoConsultor(obj);

        addMensagemInformacao("Ficha de avaliação retornada com sucesso.");

        return redirect(LISTA + "?homologar=" + homologar + "&filtroIdEvento=" + filtroIdEvento + "&filtroIdArea=" 
				+ filtroIdArea + "&filtroIdSituacao=" + filtroIdSituacao + "&filtroIdPessoaConsultor=" + filtroIdPessoaConsultor 
					+ "&filtroIdDocente=" + filtroIdDocente + "&filtroIdModalidade=" + filtroIdModalidade + "&filtroTituloObra=" + filtroTituloObra
						+ "&programaId=" + programa.getId() + "&iesId=" + ies.getId() + "&areaBasicaId=" + area.getId()
							+ "&programaNome=" + programa.getNome() + "&iesNome=" + ies.getNmPessoa() + "&isRealizarConsulta=" + true + "&");
    }


    public boolean validarFichaCompleta() {

        erros = new ListaMensagens();

        ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa/observações", erros);
        ValidatorUtil.validateRequired(obj.getParecer(), "Parecer", erros);

        for (QuesitoFichaDestaquePreenchida quesito : obj.getQuesitos()) {
            if (quesito.getQuesitoArea().isExibeParecer() && ValidatorUtil.isEmpty(quesito.getParecerArea()))
                erros.addErro(quesito.getQuesitoArea().getNome() + " - Parecer: Campo de preenchimento obrigatório");

            for (ItemFichaDestaquePreenchida item : quesito.getItens()) {
                if (ValidatorUtil.isEmpty(item.getParecerArea()))
                    erros.addErro(item.getItemArea().getTitulo() + " - Parecer: Campo de preenchimento obrigatório");
            }
        }

        if (isCoordenadorArea())
            confirm.validate(erros);

        if (!erros.isEmpty())
            addMensagens(erros);

        return erros.isEmpty();
    }


    public boolean validarRetornoFichaConsultor() {

        erros = new ListaMensagens();

        ValidatorUtil.validateRequired(obj.getJustificativaHomologacao(), "Justificativa/observações", erros);


        if (isCoordenadorArea())
            confirm.validate(erros);

        if (!erros.isEmpty())
            addMensagens(erros);

        return erros.isEmpty();
    }


    public Collection<SelectItem> getAreasAvaliacao() throws Exception {

    	if (isGestorDAV()) 
            return toSelectItens(getDao(FichaAvaliacaoDestaqueAreaDao.class).findAreasByFichaDestaqueArea(filtroIdEvento, new ArrayList<Long>()), "id", "nome");
    	
    	if (getUsuarioLogado().consultor() && isModuloConsultor()) {
            return toSelectItens(agendaDao.findAreasDeAgendasAtivasByConsultor(getUsuarioLogado().getConsultor().getPessoa().getId()), "id", "nome");
        }

        if (getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea())
            return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
        else
        	return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");

    }

    public Collection<SelectItem> getEventosIndicacao() throws Exception {

        List<AreaAvaliacao> areas = new ArrayList<>();

        if (getUsuarioLogado().consultor() && isModuloConsultor())
            areas = agendaDao.findAreasDeAgendasAtivasByConsultor(getUsuarioLogado().getConsultor().getPessoa().getId());
        else if (getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea())
            areas = getUsuarioLogado().getCoordenadorArea().getAreas();
        else
        	areas = getDao(AreaAvaliacaoDao.class).findAllAtivos();

        if (ValidatorUtil.isNotEmpty(filtroIdTipoEvento))
            return toSelectItens(getDao(EventoIndicacaoDestaqueDao.class).findByTipoEvento(filtroIdTipoEvento), "id", "nome");
        else if (ValidatorUtil.isEmpty(filtroIdTipoEvento) && checkEvento)
            return toSelectItens(getDao(EventoIndicacaoDestaqueDao.class).findEventosSemDataExpirada(areas), "id", "nome");

        return new ArrayList<>();
    }

    public Collection<SelectItem> getComboSituacoes() throws Exception {
        return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaDestaquePreenchida.class, "id", "ASC"), "id", "descricao");
    }

    public Collection<SelectItem> getConsultores() throws Exception {
        if (filtroIdEvento == 0 || filtroIdArea == 0)
            return new ArrayList<>();

        return toSelectItens(agendaDao.findConsultoresByEventoIndicacaoAreaComAgendasAtivas(filtroIdEvento, filtroIdArea), "id", "nmPessoa");
    }
    
    public Collection<SelectItem> getDocentes() throws Exception {
        if (filtroIdEvento == 0 || filtroIdArea == 0)
            return new ArrayList<>();

        return toSelectItens(getDao(IndicacaoDestaqueDocenteDao.class).findDocentesComIndicacaoByEventoArea(filtroIdEvento, filtroIdArea), "id", "nome");
    }
    
    public void atualizaTipoEvento() throws Exception {
        if (filtroIdEvento != 0)
        	evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
    }
    
    public Collection<SelectItem> getModalidades() throws Exception {
        return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "id", "ASC"), "id", "nome");
    }
    
	public List<SelectItem> autocompleteAreaBasica(String nome) throws Exception {
		return toSelectItens(getDao(AreaConhecimentoDao.class).findAutoCompleteAreaConhecimento(nome), "id", "nome") ;
	}

    public boolean isCheckEvento() {
        return checkEvento;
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

    public boolean isCheckSituacao() {
        return checkSituacao;
    }

    public void setCheckSituacao(boolean checkSituacao) {
        this.checkSituacao = checkSituacao;
    }

    public boolean isCheckConsultor() {
        return checkConsultor;
    }

    public void setCheckConsultor(boolean checkConsultor) {
        this.checkConsultor = checkConsultor;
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

    public long getFiltroIdSituacao() {
        return filtroIdSituacao;
    }

    public void setFiltroIdSituacao(long filtroIdSituacao) {
        this.filtroIdSituacao = filtroIdSituacao;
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

    public long getFiltroIdPessoaConsultor() {
        return filtroIdPessoaConsultor;
    }

    public void setFiltroIdPessoaConsultor(long filtroIdPessoaConsultor) {
        this.filtroIdPessoaConsultor = filtroIdPessoaConsultor;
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

    public String getTituloProducao() {
        if (obj == null)
            return "";

        if (obj.getIndicacaoEgresso() != null)
            return "Egresso de Destaque";

        if (obj.getIndicacaoProducao() != null && obj.getIndicacaoProducao().getAddProducao() != null) {
            if (obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO)
                return "Trabalho de Conclusão de Destaque";
            else
                return "Produção Intelectual de Destaque";
        }

        return "";
    }

    public boolean isIndicacaoEgresso() {
        return obj != null && obj.getIndicacaoEgresso() != null;
    }

    public boolean isIndicacaoProducao() {
        return obj != null &&
                obj.getIndicacaoProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() != TipoProducao.TRABALHO_CONCLUSAO;
    }
    
    public boolean renderizarIndicacaoProducao(FichaDestaquePreenchidaDto destaquePreenchidaDto) {
        return destaquePreenchidaDto.getIdTipoProducao() != TipoProducao.TRABALHO_CONCLUSAO && !destaquePreenchidaDto.isEventoEgresso();
    }    

    public boolean isIndicacaoTrabalhoConclusao() {
        return obj != null &&
                obj.getIndicacaoProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao() != null &&
                obj.getIndicacaoProducao().getAddProducao().getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO;
    }
    
    public boolean renderizarIndicacaoTrabalhoConclusao(FichaDestaquePreenchidaDto destaquePreenchidaDto) {
        return destaquePreenchidaDto.getIdTipoProducao() == TipoProducao.TRABALHO_CONCLUSAO && !destaquePreenchidaDto.isEventoEgresso();
    }    

    public Collection<SelectItem> getComboPareceres(List<ParecerFichaDestaqueArea> pareceres) throws Exception {
        return toSelectItens(CloneUtil.clone(pareceres), "id", "descricao");
    }

    public boolean isCoordenadorArea() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (obj.getFichaArea() == null || obj.getFichaArea().getArea().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;

    }
    
    public boolean isCoordenadorAreaHomologacao() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (obj.getFichaArea() == null || obj.getFichaArea().getArea().getId() == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA && this.homologar;

    }

    public boolean isCoordenadorAreaListagem() {
        return getUsuarioLogado().getCoordenadorArea() != null &&
                (idAreaConsulta > 0 && idAreaConsulta == getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId()) &&
                getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
    }
    
	public void limparProgramaConsulta(AjaxBehaviorEvent a){
		programa = new Programa();
	}
	
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{		
		
		if(ies != null && ies.getId() > 0) {
			checkInstituicao = true;
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId()), "id", "descricao");
		}
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public String getTipoEvento() {
		if(filtroIdTipoEvento > 0) {
			TipoEventoIndicacaoDestaque tipo = getGenericDao().findByPrimaryKey(TipoEventoIndicacaoDestaque.class, filtroIdTipoEvento);
			return tipo.getNome();
		}
		
		return "";
		
	}
	
	public String getNomeEvento() {
		if(idEventoConsulta > 0) {
			EventoIndicacaoDestaque evento = getGenericDao().findByPrimaryKey(EventoIndicacaoDestaque.class, idEventoConsulta);
			return evento.getNome();
		}
		
		return "";
		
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

    public List<FichaDestaquePreenchidaDto> getFichasSelecionadasParaHomologacao() {
        return fichasSelecionadasParaHomologacao;
    }

    public void setFichasSelecionadasParaHomologacao(List<FichaDestaquePreenchidaDto> fichasSelecionadasParaHomologacao) {
        this.fichasSelecionadasParaHomologacao = fichasSelecionadasParaHomologacao;
    }

    public List<Long> getIdsFichasPreenchidas() {
        return idsFichasPreenchidas;
    }

    public void setIdsFichasPreenchidas(List<Long> idsFichasPreenchidas) {
        this.idsFichasPreenchidas = idsFichasPreenchidas;
    }

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckAreaBasica() {
		return checkAreaBasica;
	}

	public void setCheckAreaBasica(boolean checkAreaBasica) {
		this.checkAreaBasica = checkAreaBasica;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public boolean isCheckDocente() {
		return checkDocente;
	}

	public void setCheckDocente(boolean checkDocente) {
		this.checkDocente = checkDocente;
	}

	public long getFiltroIdDocente() {
		return filtroIdDocente;
	}

	public void setFiltroIdDocente(long filtroIdDocente) {
		this.filtroIdDocente = filtroIdDocente;
	}

	public long getFiltroIdModalidade() {
		return filtroIdModalidade;
	}

	public void setFiltroIdModalidade(long filtroIdModalidade) {
		this.filtroIdModalidade = filtroIdModalidade;
	}

	public String getFiltroTituloObra() {
		return filtroTituloObra;
	}

	public void setFiltroTituloObra(String filtroTituloObra) {
		this.filtroTituloObra = filtroTituloObra;
	}

	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
	}

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public boolean isRealizarConsulta() {
		return isRealizarConsulta;
	}

	public void setRealizarConsulta(boolean isRealizarConsulta) {
		this.isRealizarConsulta = isRealizarConsulta;
	}

    public synchronized void gerarRelatorio(FichaDestaquePreenchidaDto fichaDestaquePreenchidaDTO) throws Exception {

        long idIndicacao = getParameterLong("idIndicacaoVisualizar");
        long idEvento = getParameterLong("idEvento");
        long idArea = getParameterLong("idArea");
        boolean isIndicacaoEgresso = getParameterBoolean("isIndicacaoEgresso");
        boolean existeFicha = getParameterBoolean("isExisteFicha");

        populaFichaDestaque(idIndicacao, idEvento, idArea, isIndicacaoEgresso, existeFicha);
        FichaDestaquePreenchida fichaDestaquePreenchida = obj;

        SucupiraTempFile retorno = new RelatorioFichaClassificacaoDestaque()
                .gerar(fichaDestaquePreenchidaDTO,
                fichaDestaquePreenchida,
                getTituloParecerFicha(),
                getUsuarioRequisicao(false),
                new String[]{"FICHA DE AVALIAÇÃO DE DESTAQUE",
                        getTituloProducao()
        });
        SucupiraTempFile relatorioComMarca = SucupiraPdfReportIText.adicionaMarcaDagua(retorno, getUsuarioRequisicao(false), false);

        realizarDownloadNewTab(relatorioComMarca,"pdf","RelatorioFichaAvaliacaoDestaque");

        relatorioComMarca.delete();
        retorno.delete();
    }

    public String realizarDownloadNewTab(File arquivo, String extensao, String nomeArquivo)  throws Exception{
        try(InputStream is = new FileInputStream(arquivo)){
            OutputStream out = getCurrentResponse().getOutputStream();
            int c = 0;
            byte[] buf = new byte[8192];
            while((c = is.read(buf, 0, buf.length)) > 0){
                out.write(buf, 0, c);
                out.flush();
            }
            getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nomeArquivo + "." + extensao + "\"");
            getFacesContext().responseComplete();
        }
        return null;
    }

    protected String getUsuarioRequisicao(boolean publico){

        String identificador = "", nome = "", logadoComo = "";
        if (publico && ValidatorUtil.isNotEmpty(getUsuarioPublico())){
            IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(getUsuarioPublico().getId(), TipoIdentificadorRegistrado.CPF.getId());
            if (ValidatorUtil.isNotEmpty(ir))
                identificador = "("+ir.getNumeroIdentificadorRegistrado().substring(0, 3)+".XXX.XXX-XX)";
            else
                identificador = "(CPF NÃO ENCONTRADO)";
            nome = "USUÁRIO PÚBLICO";
        } else if (ValidatorUtil.isNotEmpty(getModuloObjAtual()) && ValidatorUtil.isNotEmpty(getUsuarioLogado())){

            Usuario pessoaLogada;
            if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getUsuarioLogado())){
                pessoaLogada = getUsuarioLogado().getUsuarioLogado();
                logadoComo = " - LOGADO COMO: "+getUsuarioLogado().getNome();
            } else {
                pessoaLogada = getUsuarioLogado();
            }

            IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaLogada.getId(), TipoIdentificadorRegistrado.CPF.getId());
            if (ValidatorUtil.isNotEmpty(ir))
                identificador = "("+ir.getNumeroIdentificadorRegistrado().substring(0, 3)+".XXX.XXX-XX)";
            else
                identificador = "(CPF NÃO ENCONTRADO)";
            nome = "GERADO POR: " + pessoaLogada.getNome().toUpperCase();
        }

        return nome + " " + identificador + " " + logadoComo;
    }

	public List<SelectItem> getEventos(){
		List<EventoIndicacaoDestaque> eventoCombo = new ArrayList<EventoIndicacaoDestaque>();
		
		if (ValidatorUtil.isNotEmpty(eventos)) {
			for (EventoIndicacaoDestaque ev : eventos) {
				if (!CalendarUtil.isContidoPeriodo(new Date(), ev.getInicioIndicacao(), ev.getFimIndicacao(), true)) {
					eventoCombo.add(ev);
				}
			}
		}
		
		return ComboBoxUtil.toSelectItens(eventoCombo, "id", "nome");
	}
	
	public List<SelectItem> getAnos(){
		List<Integer> anosCombo = new ArrayList<Integer>();
		
		if (ValidatorUtil.isNotEmpty(anos)) {
			for (EventoIndicacaoAno ano : anos) {
				anosCombo.add(ano.getAnoBase());
			}
		}
		
		return ComboBoxUtil.toSelectItens(anosCombo);
	}


	public void selecionaEvento() {
		
		if (ValidatorUtil.isNotEmpty(filtroIdTipoEvento)) {
			eventos =  getDao(EventoIndicacaoDestaqueDao.class).findByTipoEvento(filtroIdTipoEvento);
		}
	}
	public void selecionaAnosBase() {
		anos = new ArrayList<EventoIndicacaoAno>();
		subtipos = new ArrayList<EventoIndicacaoSubtipo>();
		allContexto = new ArrayList<AddContexto>();
		if (ValidatorUtil.isNotEmpty(filtroIdEvento)) {
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(filtroIdEvento);
			subtipos = daoEvento.findEventoIndicacaoSubtipoByEventoIndicacaoId(filtroIdEvento);
			
			getAnos();
		/*	
			if (ValidatorUtil.isNotEmpty(subtipos))
				eventoTCC = subtipos.get(0).getTipoProducao().isTrabalhoConclusao();
			
			List<Integer> anosBase = getAnosEvento();
			
		//	allContexto = daoAddContexto.findByProgramaInstituicaoAnoBase(programaIes.getPrograma().getId(), 
				//	programaIes.getInstituicaoEnsino().getId(), anosBase);*/

		}
	}	

	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}

	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}

	public List<Integer> getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(List<Integer> anoBase) {
		this.anoBase = anoBase;
	}

	public boolean isEventoTCC() {
		return eventoTCC;
	}

	public void setEventoTCC(boolean eventoTCC) {
		this.eventoTCC = eventoTCC;
	}

	public boolean isCheckTipoEvento() {
		return checkTipoEvento;
	}

	public void setCheckTipoEvento(boolean checkTipoEvento) {
		this.checkTipoEvento = checkTipoEvento;
	}

	public long getFiltroIdTipoEvento() {
		return filtroIdTipoEvento;
	}

	public void setFiltroIdTipoEvento(long filtroIdTipoEvento) {
		this.filtroIdTipoEvento = filtroIdTipoEvento;
	}
	
	public Collection<SelectItem> getAllTiposEventoIndicacao() throws Exception {
		return toSelectItens(eventoDestaqueDao.findAll(TipoEventoIndicacaoDestaque.class, "nome","ASC" ), "id", "nome");
	}
	
	private String gerarXLS() throws IOException {
		
		EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);

        exibeColunaDocente = evento.getTipoEvento().isEventoIndicacaoDocente();
        exibeColunaAutor = !evento.getTipoEvento().isEventoIndicacaoEgresso() && !isConsultar;

        if (evento.getTipoEvento().isEventoIndicacaoEgresso()) {
            descricaoColunaTitulo = "Nome do egresso";
            fichasPreenchidas = dao.findGeralByEventoEgresso(
                    filtroIdEvento,
                    filtroIdArea,
                    checkSituacao ? filtroIdSituacao : 0,
                    checkConsultor ? filtroIdPessoaConsultor : 0,
                    checkPrograma ? programa.getId() : 0,
            		checkInstituicao ? ies.getId() : 0,
					checkModalidade ? filtroIdModalidade : 0,
					checkAreaBasica ? area.getId() : 0,
                    idsFichasPreenchidas,
                    null,
                    ordenacaoColuna, checkAnoBase ? anoBase : null);
        } else {
            descricaoColunaTitulo = "Título da produção/trabalho de conclusão";
            fichasPreenchidas = dao.findGeralByEventoProducao(
                    filtroIdEvento,
                    filtroIdArea,
                    checkSituacao ? filtroIdSituacao : 0,
                    checkConsultor ? filtroIdPessoaConsultor : 0,
            		checkPrograma ? programa.getId() : 0,
    				checkInstituicao ? ies.getId() : 0,
					checkTitulo ? filtroTituloObra : null,
					checkModalidade ? filtroIdModalidade : 0,
					checkDocente ? filtroIdDocente : 0,
					checkAreaBasica ? area.getId() : 0,
                    idsFichasPreenchidas,
                    null,
                    ordenacaoColuna, checkAnoBase ? anoBase : null, isConsultar);
        }
		
		if (fichasPreenchidas.isEmpty()) {
			addMensagemAviso("Não existem dados cadastrados para a pesquisa realizada.");		
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		String nome = "";
		String nomeColuna = "";
		
		if(exibeColunaDocente)
			nomeColuna = "Docente";
		else
			nomeColuna = "Autor principal";
		
			linhas.add(new String[] {descricaoColunaTitulo, nomeColuna, "IES ", "PROGRAMA", "SITUACAO"});

			for (FichaDestaquePreenchidaDto fichaAvaliacaoDestaquePreenchidaDto: fichasPreenchidas) {
				if(exibeColunaDocente)
					nome = String.valueOf(fichaAvaliacaoDestaquePreenchidaDto.getNomeDocente());
				else
					nome = String.valueOf(fichaAvaliacaoDestaquePreenchidaDto.getNomeAutorPrincipal());
				
				linhas.add(new String[] {
						String.valueOf(fichaAvaliacaoDestaquePreenchidaDto.getNomeProducaoEgresso()),
						nome,
						String.valueOf(fichaAvaliacaoDestaquePreenchidaDto.getSgIes()),
						String.valueOf(fichaAvaliacaoDestaquePreenchidaDto.getNomePrograma()),
						String.valueOf(fichaAvaliacaoDestaquePreenchidaDto.getSituacaoFicha())						
						
				});	
			}
			
			SucupiraTempFile temFile = XlsUtil.gerarXLSFile(linhas);
	        realizarDownloadArquivo(temFile, "xlsx", "relatório_fichas_avaliacao_destaques");
			
			return null;
		
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public String getTipoExibicaoRelatorioXls() {
		return tipoExibicaoRelatorioXls;
	}

	public void setTipoExibicaoRelatorioXls(String tipoExibicaoRelatorioXls) {
		this.tipoExibicaoRelatorioXls = tipoExibicaoRelatorioXls;
	}

	public boolean isConsultar() {
		return isConsultar;
	}

	public void setConsultar(boolean isConsultar) {
		this.isConsultar = isConsultar;
	}

	public boolean isTcc() {
		return isTcc;
	}

	public void setTcc(boolean isTcc) {
		this.isTcc = isTcc;
	}

	public boolean isProducao() {
		return isProducao;
	}

	public void setProducao(boolean isProducao) {
		this.isProducao = isProducao;
	}

	public boolean isEgresso() {
		return isEgresso;
	}

	public void setEgresso(boolean isEgresso) {
		this.isEgresso = isEgresso;
	}

    public boolean isTemFichaParaHomologar() {
        return temFichaParaHomologar;
    }

    public void setTemFichaParaHomologar(boolean temFichaParaHomologar) {
        this.temFichaParaHomologar = temFichaParaHomologar;
    }

   public boolean isHabilitaBotaoHomologarTodas() {
        return habilitaBotaoHomologarTodas;
    }

    public void setHabilitaBotaoHomologarTodas(boolean habilitaBotaoHomologarTodas) {
        this.habilitaBotaoHomologarTodas = habilitaBotaoHomologarTodas;
    }


}
