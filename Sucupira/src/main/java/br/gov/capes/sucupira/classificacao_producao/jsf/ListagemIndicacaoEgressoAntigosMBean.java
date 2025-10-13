package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.NegocioException;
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
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.EgressoIndicacaoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDiscenteDao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class ListagemIndicacaoEgressoAntigosMBean extends SucupiraMBean<IndicacaoDestaqueEgresso> implements TabButtonMBean {
	

	private static final String TRANSACAO = "sucupira_indicacaoEgressoDestaque_gerenciar";

	private static final String FORM = "/classificacao_producao/indicacao_producao_egresso/listaIndicacaoEgressoAntigos.xhtml";

	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	private Programa programa;

	private long idEvento;

	private List<EventoIndicacaoAno> anos;

	private List<EgressoIndicacaoDto> allEgressosProgramaAno;
	
	private List<Long> allPeriodos;
	
	private List<EventoIndicacaoDestaque> eventos;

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

	@Inject
	private InfoUsuarioBean infoUsuario;

	@Inject
	private IndicacaoDestaqueEgressoDao dao;

	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;

	@Inject
	private AddDiscenteDao daoAddDiscente;

	@Inject
	private IndicacaoEgressoMBean indicacaoMBean;

	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;

	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;

	@PostConstruct
	public void init() throws NegocioException {

		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());

		programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes) || ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException(
					"É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}

		programa = dao.findByPrimaryKey(Programa.class, programaIes.getPrograma().getId());
		resetFiltros();
		eventos = daoEvento.findAnteriorByTipoEvento(TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO);
		

	}
	
	private void carregarFiltros(ValueChangeEvent e) {
		idEvento = (long) e.getNewValue();
		
		if (idEvento > 0) {
			anos = daoEvento.findEventoIndicacaoAnoByEventoIndicacaoId(idEvento);
			allEgressosProgramaAno = dao.findAllByProgramaAnos(programaIes.getPrograma().getId(), getAnosEvento());
			allPeriodos = daoEvento.findPeriodosByEvento(idEvento);
		} else {
			resetFiltros();
		}
	}
	
	private void resetFiltros() {
		anos = new ArrayList<EventoIndicacaoAno>();
		allEgressosProgramaAno = new ArrayList<EgressoIndicacaoDto>();
		allPeriodos = new ArrayList<Long>();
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

	public List<SelectItem> getGrausAcademicos() {
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();
		graus.add(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO, "Mestrado"));
		graus.add(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL, "Mestrado Profissional"));
		graus.add(new GrauAcademico(GrauAcademico.DOUTORADO, "Doutorado"));
		graus.add(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL, "Doutorado Profissional"));
			
		return toSelectItens(graus, "id", "nome");
	}
	
	public List<SelectItem> getPeriodosCombo() {
		return toSelectItens(allPeriodos);
	}
	
	public List<SelectItem> getEgressosCombo() {
		return toSelectItens(allEgressosProgramaAno, "idAddDiscente", "nome");
	}
	
	public List<SelectItem> getEventosCombo(){
		return toSelectItens(eventos, "id", "nome");
	}

	public String consulta() {

		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(idEvento, "Evento de indicação de egressos de destaque", erros);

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

		if (egressosIndicados.isEmpty()) {
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}

		return null;
	}

	public void carregaDados() {

		List<Integer> anosBusca = getAnosFiltros(idEvento);
		
		egressosIndicados = dao.findIndicados(	idEvento, 
												programa.getId(), 
												periodosIndicacoes, 
												anosBusca, 
												checkNivel ? nivel : 0, 
												checkEgressos ? idsEgressosSelecionados : null,
														null, 0);
		
	}
	
	public void atualizaIndicados(ValueChangeEvent v) {
		periodosIndicacoes = (List<Long>) v.getNewValue();
		
		carregaDados();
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

	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = programaIes;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<EgressoIndicacaoDto> getAllEgressosProgramaAno() {
		return allEgressosProgramaAno;
	}

	public void setAllEgressosProgramaAno(List<EgressoIndicacaoDto> allEgressosProgramaAno) {
		this.allEgressosProgramaAno = allEgressosProgramaAno;
	}

	public List<Long> getAllPeriodos() {
		return allPeriodos;
	}

	public void setAllPeriodos(List<Long> allPeriodos) {
		this.allPeriodos = allPeriodos;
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

	public void setAnos(List<EventoIndicacaoAno> anos) {
		this.anos = anos;
	}

	public List<EventoIndicacaoDestaque> getEventos() {
		return eventos;
	}

	public void setEventos(List<EventoIndicacaoDestaque> eventos) {
		this.eventos = eventos;
	}

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}
	
	public boolean isExisteIndicados() {
		if (idEvento == 0)
			return false;
		
		return dao.countByField(IndicacaoDestaqueEgresso.class, "eventoIndicacao.id", idEvento) > 0;
	}	
	
}