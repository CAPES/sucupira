package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;

import com.google.gson.Gson;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueEgressoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dto.EgressoIndicacaoDto;
import br.gov.capes.sucupira.classificacao_producao.dto.FiltroIndicacaoDestaqueEgressoDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorIndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao.MigracaoProgramaDao;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.helper.MigracaoProgramaHelper;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class FormularioIndicacaoDestaqueEgressoMBean extends SucupiraMBean<IndicacaoDestaqueEgresso>
		implements TabButtonMBean {

	
	private static final long serialVersionUID = 1L;

	private static final String TRANSACAO = "sucupira_indicacaoEgressoDestaque_gerenciar";

	private static final String FORM = "/classificacao_producao/indicacao_egresso/formIndicacaoEgresso.xhtml";
	private static final String FORM_JUSTIFICATIVA = "/classificacao_producao/indicacao_egresso/formJustificativaIndicacaoEgresso.xhtml";

	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	private Programa programa;

	private EventoIndicacaoDestaque evento;

	private List<EventoIndicacaoAno> anos;
	
	private List<EgressoIndicacaoDto> egressos;
	
	private List<EgressoIndicacaoDto> allEgressosProgramaAno;
	
	private List<Long> allPeriodos;

	private boolean checkAnoBase;
	private List<Integer> anosBaseSelecionados;

	private boolean checkEgressos;
	private List<Long> idsEgressosSelecionados;
	
	private boolean checkAnoTitulacao;
	private Integer anoTitulacao;

	private boolean checkNivel;
	private Long nivel;
	
	private boolean checkPeriodo;
	private Long periodo;
	
	private List<Long> periodosIndicacoes;
	
	private List<EgressoIndicacaoDto> egressosIndicados;
	
	private EgressoIndicacaoDto egresso;
	
	private String filtroUsado;
	private FiltroIndicacaoDestaqueEgressoDto filtroIndecacaoDestatqueEgressoDto;
	
	@Inject
	private InfoUsuarioBean infoUsuario;

	@Inject
	private IndicacaoDestaqueEgressoDao dao;

	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;

	@Inject
	private IndicacaoEgressoMBean indicacaoMBean;

	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private ClientelaDetalhePeriodoDao clientelaDao;
	
	@EJB
	private ProcessadorIndicacaoDestaqueEgresso processador;
	
	private List<Long> programasOrigemMigracao;
	
	private boolean programaDestinoMigracao;

	@PostConstruct
	public void init() throws NegocioException {

		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		allPeriodos = new ArrayList<>();
		allEgressosProgramaAno = new ArrayList<>();
		

		programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes) || ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException(
					"É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		setFiltroUsado(getCurrentRequest().getParameter("filtroUsado"));


		programa = dao.findByPrimaryKey(Programa.class, programaIes.getPrograma().getId());
		long eventoId = indicacaoMBean.getAbaAtual();
		
		programasOrigemMigracao = getDao(MigracaoProgramaDao.class).findProgramaOrigemByDestino(programaIes.getPrograma().getId());
		programaDestinoMigracao = MigracaoProgramaHelper.isDestinoMigracao(programa);

		if (eventoId > 0) {
			evento = daoEvento.findByPrimaryKey(EventoIndicacaoDestaque.class, eventoId);
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(eventoId);
			
			List<Integer> anosBase = getAnosEvento();

			allEgressosProgramaAno = dao.findAllByProgramaAnos(programaIes.getPrograma().getId(), anosBase);
			allPeriodos = daoEvento.findPeriodosByEvento(eventoId);

			carregaDadosIndicados();
			
			if(StringUtils.isNotBlank(this.filtroUsado))
				carregaDados();
				

		} else {
			evento = new EventoIndicacaoDestaque();
		}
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

	public String consulta() {
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));

		ListaMensagens erros = new ListaMensagens();

		if (checkAnoBase && ValidatorUtil.isEmpty(anosBaseSelecionados)) 
			erros.addErro("Ano base: Campo selecionado deve ser de preenchimento obrigatório.");

		if (checkEgressos && ValidatorUtil.isEmpty(idsEgressosSelecionados)) 
			erros.addErro("Egresso: Campo selecionado deve ser de preenchimento obrigatório.");
		
		if (checkAnoTitulacao)
			ValidatorUtil.validateRequiredFiltroBusca(anoTitulacao, "Ano da Titulação", erros);

		if (checkNivel) 
			ValidatorUtil.validateRequiredFiltroBusca(nivel, "Nível", erros);
		
		if (checkPeriodo)
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período", erros);
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
				
		
		carregaDados();

		if (egressos.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}

		return null;
	}

	public void carregaDados() {
		
		if(StringUtils.isNotBlank(this.filtroUsado)) 
			atualizaFiltrosRetorno();
			
		List<Integer> anosBusca = getAnosFiltros(evento.getId());
		
		List<EventoIndicacaoAno> periodos = dao.findByField(EventoIndicacaoAno.class, "eventoDestaqueId", evento.getId());
		

		egressos = dao.findGeral(	evento.getId(),
									programa.getId(), 
									anosBusca, 
									checkNivel ? nivel : 0, 
									checkEgressos ? idsEgressosSelecionados : null, 
									controladorPaginacao.getPaginacao(),
									programasOrigemMigracao);
		
		for (EgressoIndicacaoDto dto : egressos) {
			for (EventoIndicacaoAno p : periodos) {
				if (dto.getAnoTitulacao() == p.getAnoBase())
					dto.setPeriodo(p.getPeriodo());
			}
		}
		
		filtrosUsados();

	}
	


	private List<Integer> getAnosFiltros(Long eventoId){
		
		List<Integer> anos = new ArrayList<>();
		
		List<Integer> anosPeriodoSelecionado = new ArrayList<>();
		if (checkPeriodo && ValidatorUtil.isNotEmpty(periodo))
			anosPeriodoSelecionado = daoEvento.findAnosByEventoPeriodo(eventoId, periodo);
		
		for (EventoIndicacaoAno ano : this.anos) {
			boolean noAnosBase = true;
			boolean noAnoTitulacao = true;
			boolean noPeriodos = true;
			
			if (checkAnoBase && ValidatorUtil.isNotEmpty(anosBaseSelecionados)) {
				noAnosBase = false;
				for (Object anoBase : anosBaseSelecionados) {
					if (anoBase.toString().equals(String.valueOf(ano.getAnoBase())))
						noAnosBase = true;
				}
			}
			
			if (checkAnoTitulacao && ValidatorUtil.isNotEmpty(anoTitulacao)) {
				noAnoTitulacao = anoTitulacao.intValue() == ano.getAnoBase();
			}
			
			if (checkPeriodo && ValidatorUtil.isNotEmpty(periodo)) {
				noPeriodos = false;
				for (Integer anoPeriodo : anosPeriodoSelecionado) {
					if (anoPeriodo.intValue() == ano.getAnoBase())
						noPeriodos = true;
				}					
			}
			
			if (noAnosBase && noAnoTitulacao && noPeriodos)
				anos.add(ano.getAnoBase());
		}
		
		return anos;
	}
	
	public String preIndicar() {
		
		long idAddDiscente = getParameterLong("idAddDiscente");
		
		if (idAddDiscente <= 0)
			return null;
		
		AddDiscente addDiscente = dao.findByPrimaryKey(AddDiscente.class, idAddDiscente);
		
		egresso = new EgressoIndicacaoDto();
		egresso.dominioToDto(addDiscente);
		
		return FORM_JUSTIFICATIVA;
	}
	
	public void atualizaIndicados(ValueChangeEvent v) {
		periodosIndicacoes = (List<Long>) v.getNewValue();
		carregaDadosIndicados();

	}

	public void carregaDadosIndicados() {
		egressosIndicados = dao.findIndicados(evento.getId(), programa.getId(), periodosIndicacoes, null, null, null, programasOrigemMigracao, 0);
	}

	public String removeIndicacao(long indicacaoId) throws NegocioException, DAOException {

		IndicacaoDestaqueEgresso indicacao = dao.findById(indicacaoId);
				
		//dao.findByPrimaryKey(IndicacaoDestaqueEgresso.class, indicacaoId);
		
		processador.remover(indicacao);

		carregaDadosIndicados();
		carregaDados();

		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Indicação de Destaque do Egresso"));
		return null;
	}

	@Override
	public boolean valida() {
		return false;
	}

	@Override
	public String iniciaAba() {
		return FORM;
	}

	@Override
	public void carregaObj() {

	}

	public List<SelectItem> getAnos() {
		List<Integer> anosCombo = new ArrayList<Integer>();

		if (ValidatorUtil.isNotEmpty(anos)) {
			for (EventoIndicacaoAno ano : anos) {
				anosCombo.add(ano.getAnoBase());
			}
		}

		return ComboBoxUtil.toSelectItens(anosCombo);
	}
	
	public List<SelectItem> getEgressosCombo() {
		return toSelectItens(allEgressosProgramaAno, "idAddDiscente", "nome");
	}
	
	public List<SelectItem> getGrausAcademicos() {
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();
		graus.add(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO, "Mestrado"));
		graus.add(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL, "Mestrado Profissional"));
		graus.add(new GrauAcademico(GrauAcademico.DOUTORADO, "Doutorado"));
		graus.add(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL, "Doutorado Profissional"));
				
		return toSelectItens(graus, "id", "nome");
	}
	
	public String entrarFormJustificativa() {
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();
		
		String idAddDiscente = request.getParameter("idAddDiscente");
				
				
		if (clientelaDao.isClientelaDeDiscenteVigente(Long.parseLong(idAddDiscente))){
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.INDICACAO_COLETA_ABERTO, "destacados egressos"));
			return null;
		}
		
		return FORM_JUSTIFICATIVA;
	}
	
	public List<SelectItem> getPeriodosCombo() {
		return toSelectItens(allPeriodos);
	}

	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = programaIes;
	}

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}

	public List<Long> getPeriodosIndicacoes() {
		return periodosIndicacoes;
	}

	public void setPeriodosIndicacoes(List<Long> periodosIndicacoes) {
		this.periodosIndicacoes = periodosIndicacoes;
	}

	public List<EgressoIndicacaoDto> getEgressosIndicados() {
		return egressosIndicados;
	}

	public void setEgressosIndicados(List<EgressoIndicacaoDto> egressosIndicados) {
		this.egressosIndicados = egressosIndicados;
	}

	public List<EgressoIndicacaoDto> getEgressos() {
		return egressos;
	}

	public void setEgressos(List<EgressoIndicacaoDto> egressos) {
		this.egressos = egressos;
	}

	public boolean isCheckAnoBase() {
		return checkAnoBase;
	}

	public void setCheckAnoBase(boolean checkAnoBase) {
		this.checkAnoBase = checkAnoBase;
	}
	
	
	public List<Integer> getAnosBaseSelecionados() {
		return anosBaseSelecionados;
	}

	public void setAnosBaseSelecionados(List<Integer> anosBaseSelecionados) {
		this.anosBaseSelecionados = anosBaseSelecionados;
	}

	public boolean isCheckEgressos() {
		return checkEgressos;
	}

	public void setCheckEgressos(boolean checkEgressos) {
		this.checkEgressos = checkEgressos;
	}

	public List<Long> getIdsEgressosSelecionados() {
		return idsEgressosSelecionados;
	}

	public void setIdsEgressosSelecionados(List<Long> idsEgressosSelecionados) {
		this.idsEgressosSelecionados = idsEgressosSelecionados;
	}

	public boolean isCheckAnoTitulacao() {
		return checkAnoTitulacao;
	}

	public void setCheckAnoTitulacao(boolean checkAnoTitulacao) {
		this.checkAnoTitulacao = checkAnoTitulacao;
	}

	public Integer getAnoTitulacao() {
		return anoTitulacao;
	}

	public void setAnoTitulacao(Integer anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public Long getNivel() {
		return nivel;
	}

	public void setNivel(Long nivel) {
		this.nivel = nivel;
	}

	public InfoUsuarioBean getInfoUsuario() {
		return infoUsuario;
	}

	public void setInfoUsuario(InfoUsuarioBean infoUsuario) {
		this.infoUsuario = infoUsuario;
	}

	public IndicacaoDestaqueEgressoDao getDao() {
		return dao;
	}

	public void setDao(IndicacaoDestaqueEgressoDao dao) {
		this.dao = dao;
	}

	public EventoIndicacaoDestaqueDao getDaoEvento() {
		return daoEvento;
	}

	public void setDaoEvento(EventoIndicacaoDestaqueDao daoEvento) {
		this.daoEvento = daoEvento;
	}

	public IndicacaoEgressoMBean getIndicacaoMBean() {
		return indicacaoMBean;
	}

	public void setIndicacaoMBean(IndicacaoEgressoMBean indicacaoMBean) {
		this.indicacaoMBean = indicacaoMBean;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public void setAnos(List<EventoIndicacaoAno> anos) {
		this.anos = anos;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public Long getPeriodo() {
		return periodo;
	}

	public void setPeriodo(Long periodo) {
		this.periodo = periodo;
	}

	public EgressoIndicacaoDto getEgresso() {
		return egresso;
	}

	public void setEgresso(EgressoIndicacaoDto egresso) {
		this.egresso = egresso;
	}
	
	public boolean isExisteIndicados() {
		if (evento == null || evento.getId() == 0)
			return false;
		
		return dao.countByField(IndicacaoDestaqueEgresso.class, "eventoIndicacao.id", evento.getId()) > 0;
	}


	public String getFiltroUsado() {
		return filtroUsado;
	}


	public void setFiltroUsado(String filtroUsadoTemp) {
		this.filtroUsado = "";
		if(filtroUsadoTemp != null) {
			Gson gson = new Gson();
			this.filtroIndecacaoDestatqueEgressoDto = gson.fromJson(filtroUsadoTemp, FiltroIndicacaoDestaqueEgressoDto.class);
			this.filtroUsado = filtroUsadoTemp;
	
		}
	}


	public void filtrosUsados(){
		
       Gson gson = new Gson();
       FiltroIndicacaoDestaqueEgressoDto filtro = new FiltroIndicacaoDestaqueEgressoDto();

       if (this.filtroUsado != null)
    	   this.filtroUsado = "";
       
		if (checkAnoBase) {
			filtro.setCheckAnoBase(checkAnoBase);
			filtro.setAnosBaseSelecionados(anosBaseSelecionados);
		}
		
		if (checkEgressos) {
			filtro.setCheckEgressos(checkEgressos);
			filtro.setIdsEgressosSelecionados(idsEgressosSelecionados);
		}
		
		if (checkAnoTitulacao) {
			filtro.setCheckAnoTitulacao(checkAnoTitulacao);
			filtro.setAnoTitulacao(anoTitulacao);
		}

		if (checkNivel) {
			filtro.setCheckNivel(checkNivel);
			filtro.setNivel(nivel);
		}
		
		if (checkPeriodo) {
			filtro.setCheckPeriodo(checkPeriodo);
			filtro.setPeriodo(periodo);
		}
		 
		this.filtroUsado =  gson.toJson(filtro);
		
	}
	private void atualizaFiltrosRetorno() {
		if(filtroIndecacaoDestatqueEgressoDto != null) {
			if (filtroIndecacaoDestatqueEgressoDto.isCheckAnoBase()) {
				setCheckAnoBase(filtroIndecacaoDestatqueEgressoDto.isCheckAnoBase());
				setAnosBaseSelecionados(filtroIndecacaoDestatqueEgressoDto.getAnosBaseSelecionados());
			}
			
			if (filtroIndecacaoDestatqueEgressoDto.isCheckEgressos()) {
				setCheckEgressos(filtroIndecacaoDestatqueEgressoDto.isCheckEgressos());
				setIdsEgressosSelecionados(filtroIndecacaoDestatqueEgressoDto.getIdsEgressosSelecionados());
			}
			
			if (filtroIndecacaoDestatqueEgressoDto.isCheckAnoTitulacao()) {
				setCheckAnoTitulacao(filtroIndecacaoDestatqueEgressoDto.isCheckAnoTitulacao());
				setAnoTitulacao(filtroIndecacaoDestatqueEgressoDto.getAnoTitulacao());
			}

			if (filtroIndecacaoDestatqueEgressoDto.isCheckNivel()) {
				setCheckNivel(filtroIndecacaoDestatqueEgressoDto.isCheckNivel());
				setNivel(filtroIndecacaoDestatqueEgressoDto.getNivel());
			}
			
			if (filtroIndecacaoDestatqueEgressoDto.isCheckPeriodo()) {
				setCheckPeriodo(filtroIndecacaoDestatqueEgressoDto.isCheckPeriodo());
				setPeriodo(filtroIndecacaoDestatqueEgressoDto.getPeriodo());
			}
			
		}
	}


	public boolean isProgramaDestinoMigracao() {
		return programaDestinoMigracao;
	}


	public void setProgramaDestinoMigracao(boolean programaDestinoMigracao) {
		this.programaDestinoMigracao = programaDestinoMigracao;
	}

		
}
