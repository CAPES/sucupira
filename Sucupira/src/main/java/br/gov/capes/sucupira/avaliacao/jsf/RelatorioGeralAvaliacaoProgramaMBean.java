package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.StatusJuridicoIes;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.RelatorioGeralAvaliacaoProgramaDTODao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.RelatorioGeralAvaliacaoProgramaDTO;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Named
@SessionScoped
public class RelatorioGeralAvaliacaoProgramaMBean extends AbstractPreenchimentoFichaMBean {
	
	public final static String LISTAGEM = "/avaliacao/relatorio/relatorioGeralAvaliacaoPrograma";
	
	public final static String TRANSACAO = "avaliacaoPrograma_relatorioGeral_consultar";
	
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkModalidade;
	private boolean checkArea;
	private boolean checkPeriodo;
	private boolean checkEtapa;
	private boolean checkSituacaoAvaliacao;
	private boolean checkSituacaoFicha;
	private boolean checkTipoEtapa;
	private boolean checkFase;
	private boolean checkNotaAvaliacao;
	
	private boolean disableArea;
	
	private InstituicaoEnsino instituicaoEnsino;
	private Programa programa;
	private ProgramaModalidade modalidade;
	private AreaAvaliacao areaAvaliacao;
	private List<AreaAvaliacao> listaAreas;
	private PeriodoAvaliacao periodo;
	private EtapaAvaliacao etapa;
	private SituacaoAvaliacaoPrograma situacaoAvaliacao;
	private SituacaoFichaPreenchida situacaoFicha;
	private TipoEtapa tipoEtapa;
	private SubtipoEtapa fase;
	private String notaAvaliacao;
	private List<String> listaNotasAvaliacao;
	
	private long idInstituicaoEnsinoConsulta;
	private String codigoNomePrograma;

	private long idModalidadeConsulta;
	private List<Long> listaIdsAreasConsulta;
	private long idPeriodoConsulta;
	private long idEtapaConsulta;
	private long idSituacaoAvaliacaoConsulta;
	private long idSituacaoFichaConsulta;
	private long idTipoEtapaConsulta;
	private long idFaseConsulta;
	private List<String> listaNotasAvaliacaoConsulta;
	
	private List<TipoSituacaoFichaPreenchida> situacaoCombo;
	
	private List<RelatorioGeralAvaliacaoProgramaDTO> listaRelatorioGeral;
	
	private void reset() {
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = false;
		checkPeriodo = true;
		checkEtapa = false;
		checkSituacaoAvaliacao = false;
		checkSituacaoFicha = false;
		checkTipoEtapa = false;
		checkFase = false;
		checkNotaAvaliacao = false;
		
		disableArea = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		listaAreas = new ArrayList<AreaAvaliacao>();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacaoAvaliacao = new SituacaoAvaliacaoPrograma();
		situacaoFicha = new SituacaoFichaPreenchida();
		tipoEtapa = new TipoEtapa();
		fase = new SubtipoEtapa();
		notaAvaliacao = "1";
		listaNotasAvaliacao = new ArrayList<String>();
		
		listaRelatorioGeral = new ArrayList<RelatorioGeralAvaliacaoProgramaDTO>();
		
		resetVariaveisConsulta();
	}
	
	private void resetVariaveisConsulta() {
		idInstituicaoEnsinoConsulta = 0;
		codigoNomePrograma = "";
		idModalidadeConsulta = 0;
		listaIdsAreasConsulta = new ArrayList<Long>();
		idPeriodoConsulta = 0;
		idEtapaConsulta = 0;
		idSituacaoAvaliacaoConsulta = 0;
		idSituacaoFichaConsulta = 0;
		idTipoEtapaConsulta = 0;
		idFaseConsulta = 0;
		listaNotasAvaliacaoConsulta = new ArrayList<String>();
	}
	
	public String acessarDav() {
		checkTransacao(TRANSACAO);
		reset();
		
		return LISTAGEM;
	}
	
	public String acessarCoordenadorArea() {
		checkTransacao(TRANSACAO);
		reset();
		
		listaAreas = getUsuarioLogado().getCoordenadorArea().getAreas();
		disableArea = true;
		checkArea = true;
		
		return LISTAGEM;
	}
	
	public boolean validate() {
		resetVariaveisConsulta();
		
		ListaMensagens erros = new ListaMensagens();
		
		if (checkIes)
			if (ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino Superior", erros))
				idInstituicaoEnsinoConsulta = instituicaoEnsino.getId();
		
		if (checkPrograma)
			if (ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", erros))
				codigoNomePrograma = programa.getNome();
		
		if (checkModalidade)
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
				idModalidadeConsulta = modalidade.getId();
		
		if (checkArea) {
			if (!listaAreas.isEmpty())
				listaIdsAreasConsulta.addAll(SucupiraUtil.getIdsObjetos(listaAreas));
			else
				erros.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
		}
		
		if (checkPeriodo)
			if (ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período de Avaliação", erros))
				idPeriodoConsulta = periodo.getId();
		
		if (checkEtapa)
			if (ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", erros))
				idEtapaConsulta = etapa.getId();
		
		if (checkSituacaoAvaliacao)
			if (ValidatorUtil.validateRequiredFiltroBusca(situacaoAvaliacao, "Situação da Avaliação", erros))
				idSituacaoAvaliacaoConsulta = situacaoAvaliacao.getId();
		
		if (checkSituacaoFicha)
			if (ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", erros))
				idSituacaoFichaConsulta = situacaoFicha.getId();
		
		if (checkTipoEtapa)
			if (ValidatorUtil.validateRequiredFiltroBusca(tipoEtapa, "Tipo da Etapa da Avaliação", erros))
				idTipoEtapaConsulta = tipoEtapa.getId();
		
		if (checkFase)
			if (ValidatorUtil.validateRequiredFiltroBusca(fase, "Fase da Avaliação", erros))
				idFaseConsulta = fase.getId();
		
		if (checkNotaAvaliacao)
			if (ValidatorUtil.validateRequiredFiltroBusca(listaNotasAvaliacao, "Nota da Avaliação", erros))
				listaNotasAvaliacaoConsulta.addAll(listaNotasAvaliacao);
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		return true;
	}
	
	public String gerarXls() throws IOException {
		if(!validate())
			return null;
		
		listaRelatorioGeral = getDao(RelatorioGeralAvaliacaoProgramaDTODao.class).findFichasRelatorioGeral(idInstituicaoEnsinoConsulta, codigoNomePrograma, idModalidadeConsulta, listaIdsAreasConsulta, idPeriodoConsulta,
				idEtapaConsulta, idSituacaoAvaliacaoConsulta, idSituacaoFichaConsulta, idTipoEtapaConsulta, idFaseConsulta, listaNotasAvaliacaoConsulta);
		
		if(ValidatorUtil.isEmpty(listaRelatorioGeral)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[] {"Código do Programa", "Nome do Programa", "Instituição de Ensino", "Sigla Instituição de Ensino", "Área de Avaliação", "Colégio",
				"Área Básica", "Código do Curso", "Nome do Curso", "Modalidade", "Nível", "Ano de Ínicio Mestrado", "Ano de Ínicio Doutorado", "Forma Associativa?",
				"UF", "Região", "Status Jurídico", "Período da Avaliação", "Etapa da Avaliação", "Tipo da Etapa de Avaliação", "Fase da Avaliação", 
				"Situação da Avaliação", "Situação da Ficha", "Nota Anterior Mestrado", "Nota Anterior Doutorado", "Nota CA", "Descredenciar o Doutorado - CA", 
				"Nota CTC-ES", "Descredenciar Doutorado - CTC-ES",  "Recomenda Visita", "Justificativa", "Recomenda Mudança de Área", "Área de Destino", 
				"Recomenda Mudança de Modalidade", "Justificativa", "Recomenda fusão com outro Programa", "Justificativa", "Solicitado Reconsideração", 
				"Nota CA - Reconsideração", "Descredenciar o Doutorado - CA Reconsideração", "Nota CTC-ES - Reconsideração", 
				"Descredenciar o Doutorado - CTC-ES - Reconsideração", "Data da Publicação do Resultado Final", "Programa teve Recurso?", 
				"Programa teve alteração de nota?", "Nota atribuída", "Nota Final", "Data da conclusão do processo"});
		
		for (RelatorioGeralAvaliacaoProgramaDTO r : listaRelatorioGeral) {
			  String notaFinal;
			   
			    String descredenciarDoutoradoCA = (r.getNotaCA() != null && r.getNotaCA() == 3) ? "SIM" : "NÃO";
			    String descredenciarDoutoradoCTC = (r.getNotaCTC() != null && r.getNotaCTC() == 3) ? "SIM" : "NÃO";
			    String descredenciarDoutoradoCaReconsideracao = (r.getNotaCAReconsideracao() != null && r.getNotaCAReconsideracao() == 3) ? "SIM" : "NÃO";
			    String descredescredenciarDoutoradoCtcReconsideracao = (r.getNotaCTCReconsideracao() != null && r.getNotaCTCReconsideracao() == 3) ? "SIM" : "NÃO";

			    Integer notaRecurso = null;

			    boolean hasNotaCTC = ValidatorUtil.isNotEmpty(r.getNotaCTC());
			    boolean hasNotaCTCRecons = ValidatorUtil.isNotEmpty(r.getNotaCTCReconsideracao());
			    boolean hasIdRecurso = ValidatorUtil.isNotEmpty(r.getIdRecursoAvalPrograma());

			    if (hasNotaCTC && !hasNotaCTCRecons && !hasIdRecurso) {
			        notaFinal = String.valueOf(r.getNotaCTC());
			    } else if (hasNotaCTCRecons && !hasIdRecurso) {
			        notaFinal = String.valueOf(r.getNotaCTCReconsideracao());
			    } else if (r.isAlteraNota()) {
			        notaFinal = String.valueOf(r.getNotaRecurso());
			    } else if (!r.isAlteraNota() && r.getNotaCTCReconsideracao() == null) {
			        notaFinal = String.valueOf(r.getNotaCTC());
			        notaRecurso = (r.getNotaCTC() != null) ? r.getNotaCTC().intValue() : null;
			        r.setNotaRecurso(notaRecurso);
			    } else {
			        notaFinal = String.valueOf(r.getNotaCTCReconsideracao());
			        notaRecurso = (r.getNotaCTCReconsideracao() != null) ? r.getNotaCTCReconsideracao().intValue() : null;
			        r.setNotaRecurso(notaRecurso);
			    }


			if (r.isPossuiReconsideracao()) {
				linhas.add(new String[] {r.getCodigoPrograma(), r.getNomePrograma(), r.getNomeIes(), r.getSiglaIes(), r.getNomeAreaAvaliacao(), r.getNomeColegio(), r.getNomeAreaBasica(),
					r.getCodigoCurso(), r.getNomeCurso(), r.getNomeModalidade(), r.getNomeGrauAcademico(), r.isPossuiMestrado() ? String.valueOf(r.getAnoInicioMestrado()) 
					: "-", r.isPossuiDoutorado() ? String.valueOf(r.getAnoInicioDoutorado()) : "-", r.isFormaAssociativa() ? "Sim" : "Não", r.getUf(), r.getRegiao(),  
					StatusJuridicoIes.getStatusCorporativo(r.getStatusJuridico()).getDescricao(), r.getPeriodoAvaliacao(), r.getEtapaAvaliacao(), r.getTipoEtapa(), 
					r.getFase(), r.getSituacaoAvaliacao(), r.getSituacaoFicha(), r.isPossuiMestrado() ? r.getNotaMestrado() : "-", r.isPossuiDoutorado() ? 
					r.getNotaDoutorado() : "-", String.valueOf(r.getNotaCA()), descredenciarDoutoradoCA, 
					String.valueOf(r.getNotaCTC()), descredenciarDoutoradoCTC, r.isRecomendaVisita() ?
					"Sim" : "Não", r.getJustificativaMudancaVisita(), r.isRecomendaMudancaArea() ? "Sim" : "Não", r.getAreaDestino(), 
					r.isRecomendaMudancaModalidade() ? "Sim" : "Não", r.getJustificativaMudancaModalidade(), r.isRecomendaFusaoComOutroPrograma() ? "Sim" : "Não",
					r.getJustificativaFusao(), "Sim", ValidatorUtil.isNotEmpty(r.getNotaCAReconsideracao()) ?
					String.valueOf(r.getNotaCAReconsideracao()) : "-",descredenciarDoutoradoCaReconsideracao, ValidatorUtil.isNotEmpty(r.getNotaCTCReconsideracao()) ? String.valueOf(r.getNotaCTCReconsideracao()) : "-", 
					descredescredenciarDoutoradoCtcReconsideracao, r.isPossuiResultadoPublicado() ?
					String.valueOf(r.getDataPublicacaoResultado()) : "-", r.getIdRecursoAvalPrograma() != null && r.getIdRecursoAvalPrograma() > 0 ? "Sim" : "Não",
				    r.isAlteraNota() ? "Sim" : "Não", r.getIdRecursoAvalPrograma() != null && r.getIdRecursoAvalPrograma() > 0 ? String.valueOf(r.getNotaRecurso()) : "-", 
				    notaFinal==null?"-":notaFinal, r.getDataConclusao()== null ? "-": String.valueOf(r.getDataConclusao())
				});
			} else {
				linhas.add(new String[] {r.getCodigoPrograma(), r.getNomePrograma(), r.getNomeIes(), r.getSiglaIes(), r.getNomeAreaAvaliacao(), r.getNomeColegio(), r.getNomeAreaBasica(), 
					r.getCodigoCurso(), r.getNomeCurso(), r.getNomeModalidade(), r.getNomeGrauAcademico(), r.isPossuiMestrado() ? String.valueOf(r.getAnoInicioMestrado())
					: "-", r.isPossuiDoutorado() && ValidatorUtil.isNotEmpty(r.getAnoInicioDoutorado()) ? String.valueOf(r.getAnoInicioDoutorado()) : "-", r.isFormaAssociativa() ? "Sim" : "Não", r.getUf(), 
					r.getRegiao(), StatusJuridicoIes.getStatusCorporativo(r.getStatusJuridico()).getDescricao(), r.getPeriodoAvaliacao(), r.getEtapaAvaliacao(),
					r.getTipoEtapa(), r.getFase(), r.getSituacaoAvaliacao(), r.getSituacaoFicha(), r.isPossuiMestrado() ? r.getNotaMestrado() : "-", 
					r.isPossuiDoutorado() ? r.getNotaDoutorado() : "-", String.valueOf(r.getNotaCA()),descredenciarDoutoradoCA , String.valueOf(r.getNotaCTC()), descredenciarDoutoradoCTC,
					r.isRecomendaVisita() ? "Sim" : "Não", r.getJustificativaMudancaVisita(), r.isRecomendaMudancaArea() ? "Sim" : "Não", r.getAreaDestino(),  
					r.isRecomendaMudancaModalidade() ? "Sim" : "Não", r.getJustificativaMudancaModalidade(), r.isRecomendaFusaoComOutroPrograma() ? "Sim" : "Não",
					r.getJustificativaFusao(), "Não", "", "", "", "", r.isPossuiResultadoPublicado() ?
					String.valueOf(r.getDataPublicacaoResultado()) : "-", r.getIdRecursoAvalPrograma() != null && r.getIdRecursoAvalPrograma() > 0 ? "Sim" : "Não",
					r.isAlteraNota() ? "Sim" : "Não", r.getIdRecursoAvalPrograma() != null && r.getIdRecursoAvalPrograma() > 0 ? String.valueOf(r.getNotaRecurso()) : "-", notaFinal==null?"-":notaFinal,
					r.getDataConclusao()== null ? "-": String.valueOf(r.getDataConclusao())
				});
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	public void addNotaAvaliacao(ActionEvent e) {
		if (listaNotasAvaliacao.contains(notaAvaliacao)) {
			addMensagemErroAjax("A nota da avaliação do programa já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		listaNotasAvaliacao.add(notaAvaliacao);
	}
	
	public void addAreaAvaliacao(ActionEvent e) {
		
		if(areaAvaliacao.getId() <= 0)
			return;
		
		if (listaAreas.contains(areaAvaliacao)) {
			addMensagemErroAjax("A Área de Avaliação já foi adicionada anteriormente.", e.getComponent().getClientId());
			return;
		}
		
		AreaAvaliacao area = getDao(AreaAvaliacaoDao.class).findAreaAvaliacao(areaAvaliacao.getId());
		
		listaAreas.add(area);
	}
	
	public void removeNotaAvaliacao(ActionEvent e) {
		if (!isExisteParametro("nAvaliacaoAdicionada")) {
			addMensagemErroAjax("Não foi possível identificar a nota da avaliação para remoção.", e.getComponent().getClientId());
			return;
		}
		
		String notaAvaliacaoRemove = getParameter("nAvaliacaoAdicionada");
		if (!listaNotasAvaliacao.contains(notaAvaliacaoRemove)) {
			addMensagemErroAjax("A nota atual do programa não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		
		listaNotasAvaliacao.remove(notaAvaliacaoRemove);
	}
	
	public void removeAreaAvaliacao(ActionEvent e) {
		if (!isExisteParametro("aAvaliacaoAdicionada")) {
			addMensagemErroAjax("Não foi possível identificar a Área de Avaliação para remoção.", e.getComponent().getClientId());
			return;
		}
		
		Long idAreaAvaliacaoRemove = getParameterLong("aAvaliacaoAdicionada");
		AreaAvaliacao areaRem = new AreaAvaliacao(idAreaAvaliacaoRemove);
		if (!listaAreas.contains(areaRem)) {
			addMensagemErroAjax("A Área de Avaliação não está presente entre as adicionadas.", e.getComponent().getClientId());
			return;
		}
		
		listaAreas.remove(areaRem);
	}
	
	/**
	 * Responsável por recuperar as situações das fichas preenchidas dependendo do módulo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoesFichas() throws DAOException{
		if (ValidatorUtil.isNotEmpty(situacaoCombo))
			return toSelectItens(situacaoCombo, "id", "descricao");
		
		return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"id","ASC"), "id", "descricao");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0), "id", "nmEtapaAvaliacao");
	}
	
	public List<SelectItem> getSituacoesAvaliacao() throws DAOException{
		return toSelectItens(getGenericDao().findAll(TipoSituacaoAvaliacaoPrograma.class,"id","ASC"), "id", "descricao");
	}
	
	/**
	 * Retorna os valores possíveis para conceito do programa
	 * 
	 * @return
	 */
	public List<SelectItem> getComboCursoConceito() {
		return CursoConceito.getComboCursoConceitoAvaliacao();
	}
	
	public List<SelectItem> getTiposEtapa() {
		return TipoEtapa.getTiposEtapaAvaliacaoPrograma();
	}
	
	public List<SelectItem> getFasesAvaliacao() {
		return SubtipoEtapa.getSubtiposEtapaAvaliacaoPrograma();
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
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

	public boolean isCheckSituacaoAvaliacao() {
		return checkSituacaoAvaliacao;
	}

	public void setCheckSituacaoAvaliacao(boolean checkSituacaoAvaliacao) {
		this.checkSituacaoAvaliacao = checkSituacaoAvaliacao;
	}

	public boolean isCheckSituacaoFicha() {
		return checkSituacaoFicha;
	}

	public void setCheckSituacaoFicha(boolean checkSituacaoFicha) {
		this.checkSituacaoFicha = checkSituacaoFicha;
	}

	public boolean isCheckFase() {
		return checkFase;
	}

	public void setCheckFase(boolean checkFase) {
		this.checkFase = checkFase;
	}

	public boolean isCheckNotaAvaliacao() {
		return checkNotaAvaliacao;
	}

	public void setCheckNotaAvaliacao(boolean checkNotaAvaliacao) {
		this.checkNotaAvaliacao = checkNotaAvaliacao;
	}

	public boolean isDisableArea() {
		return disableArea;
	}

	public void setDisableArea(boolean disableArea) {
		this.disableArea = disableArea;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public List<AreaAvaliacao> getListaAreas() {
		return listaAreas;
	}

	public void setListaAreas(List<AreaAvaliacao> listaAreas) {
		this.listaAreas = listaAreas;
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

	public SituacaoAvaliacaoPrograma getSituacaoAvaliacao() {
		return situacaoAvaliacao;
	}

	public void setSituacaoAvaliacao(SituacaoAvaliacaoPrograma situacaoAvaliacao) {
		this.situacaoAvaliacao = situacaoAvaliacao;
	}

	public SituacaoFichaPreenchida getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(SituacaoFichaPreenchida situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}

	public String getNotaAvaliacao() {
		return notaAvaliacao;
	}

	public void setNotaAvaliacao(String notaAvaliacao) {
		this.notaAvaliacao = notaAvaliacao;
	}

	public List<String> getListaNotasAvaliacao() {
		return listaNotasAvaliacao;
	}

	public void setListaNotasAvaliacao(List<String> listaNotasAvaliacao) {
		this.listaNotasAvaliacao = listaNotasAvaliacao;
	}

	public long getIdInstituicaoEnsinoConsulta() {
		return idInstituicaoEnsinoConsulta;
	}

	public void setIdInstituicaoEnsinoConsulta(long idInstituicaoEnsinoConsulta) {
		this.idInstituicaoEnsinoConsulta = idInstituicaoEnsinoConsulta;
	}
	
	public String getCodigoNomePrograma() {
		return codigoNomePrograma;
	}

	public void setCodigoNomePrograma(String codigoNomePrograma) {
		this.codigoNomePrograma = codigoNomePrograma;
	}

	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}

	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}

	public List<Long> getListaIdsAreasConsulta() {
		return listaIdsAreasConsulta;
	}

	public void setListaIdsAreasConsulta(List<Long> listaIdsAreasConsulta) {
		this.listaIdsAreasConsulta = listaIdsAreasConsulta;
	}

	public long getIdPeriodoConsulta() {
		return idPeriodoConsulta;
	}

	public void setIdPeriodoConsulta(long idPeriodoConsulta) {
		this.idPeriodoConsulta = idPeriodoConsulta;
	}

	public long getIdEtapaConsulta() {
		return idEtapaConsulta;
	}

	public void setIdEtapaConsulta(long idEtapaConsulta) {
		this.idEtapaConsulta = idEtapaConsulta;
	}

	public long getIdSituacaoAvaliacaoConsulta() {
		return idSituacaoAvaliacaoConsulta;
	}

	public void setIdSituacaoAvaliacaoConsulta(long idSituacaoAvaliacaoConsulta) {
		this.idSituacaoAvaliacaoConsulta = idSituacaoAvaliacaoConsulta;
	}

	public long getIdSituacaoFichaConsulta() {
		return idSituacaoFichaConsulta;
	}

	public void setIdSituacaoFichaConsulta(long idSituacaoFichaConsulta) {
		this.idSituacaoFichaConsulta = idSituacaoFichaConsulta;
	}

	public long getIdFaseConsulta() {
		return idFaseConsulta;
	}

	public void setIdFaseConsulta(long idFaseConsulta) {
		this.idFaseConsulta = idFaseConsulta;
	}

	public List<String> getListaNotasAvaliacaoConsulta() {
		return listaNotasAvaliacaoConsulta;
	}

	public void setListaNotasAvaliacaoConsulta(List<String> listaNotasAvaliacaoConsulta) {
		this.listaNotasAvaliacaoConsulta = listaNotasAvaliacaoConsulta;
	}

	public List<TipoSituacaoFichaPreenchida> getSituacaoCombo() {
		return situacaoCombo;
	}

	public void setSituacaoCombo(List<TipoSituacaoFichaPreenchida> situacaoCombo) {
		this.situacaoCombo = situacaoCombo;
	}

	public List<RelatorioGeralAvaliacaoProgramaDTO> getListaRelatorioGeral() {
		return listaRelatorioGeral;
	}

	public void setListaFichaAvaliacao(List<RelatorioGeralAvaliacaoProgramaDTO> listaRelatorioGeral) {
		this.listaRelatorioGeral = listaRelatorioGeral;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public SubtipoEtapa getFase() {
		return fase;
	}

	public void setFase(SubtipoEtapa fase) {
		this.fase = fase;
	}

	public boolean isCheckTipoEtapa() {
		return checkTipoEtapa;
	}

	public void setCheckTipoEtapa(boolean checkTipoEtapa) {
		this.checkTipoEtapa = checkTipoEtapa;
	}

}