package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.StatusJuridicoIes;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Responsável por gerar o relatório de propostas de novos cursos enviadas para avaliação.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ConversationScoped
public class RelatorioPropostasEnviadasMBean extends ProgramaIesMBean<PropostaPrograma>{
	
	private final static String CONSULTA = "/cursos_novos/relatorios/propostasEnviadas/formRelatorioPropostasEnviadas";
	
	private final static String RELATORIO = "/cursos_novos/relatorios/propostasEnviadas/relatorioPropostasEnviadas";
	
	@Inject
	private PropostaProgramaDao propostaProgramaDao;
	
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkNivel;
	private boolean checkAreaAvaliacao;
	private boolean checkPeriodo;
	private boolean apenasHomologados;
	
	private InstituicaoEnsino ies;
	private Programa programa;
	private GrauAcademico grauAcademico;
	private AreaAvaliacao areaAvaliacao;
	private Date dataInicial;
	private Date dataFinal;
	
	private long idIesConsulta;
	private String nomeProgramaConsulta;
	private long idGrauConsulta;
	private long idAreaConsulta;
	private Date dataInicialConsulta;
	private Date dataFinalConsulta;
	
	private String tipoExibicaoRelatorio;
	private Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas;
	private int qteTotalPropostas;
	
	//28/10/21 - Novo filtro
	private boolean checkStatusJuridico;
		
	private String statusJuridico;
	private String idStatusJuridico;
	
	public RelatorioPropostasEnviadasMBean() {
		reset();
	}
	
	private void reset(){
		mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		
		checkIes = false;
		checkPrograma = false;
		checkNivel = false;
		checkAreaAvaliacao = false;
		checkPeriodo = false;
		apenasHomologados = false;
		checkStatusJuridico = false;
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		grauAcademico = new GrauAcademico();
		areaAvaliacao = new AreaAvaliacao();
		dataInicial = null;
		dataFinal = null;
		
		resetVariaveisConsulta();
		
		tipoExibicaoRelatorio = "html";
	}

	private void resetVariaveisConsulta() {
		idIesConsulta = 0;
		nomeProgramaConsulta = null;
		idGrauConsulta = 0;
		idAreaConsulta = 0;
		dataInicialConsulta = null;
		dataFinalConsulta = null;
		
		qteTotalPropostas = 0;
		
		
	}
	
	public String iniciar(){
		iniciarOperacao();
		reset();
		return redirect(CONSULTA);
	}
	
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
		
		if (checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
		
		if (checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(grauAcademico, "Grau Acadêmico", lista);
		
		if (checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área Avaliação", lista);
		
		if (checkPeriodo) {
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período de Envio", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período de Envio", lista);
		}
		if (!checkStatusJuridico) {
			ValidatorUtil.validateRequiredFiltroBusca(statusJuridico, "Status Jurídico", lista);
		}
		
		if (!lista.isEmpty()) {
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	private void atribuirValoresConsulta() {
		resetVariaveisConsulta();
		
		if (checkIes)
			idIesConsulta = ies.getId();
		
		if (checkPrograma)
			nomeProgramaConsulta = programa.getNome();
		
		if (checkNivel)
			idGrauConsulta = grauAcademico.getId();
		
		if (checkAreaAvaliacao)
			idAreaConsulta = areaAvaliacao.getId();
		
		if (checkPeriodo) {
			dataInicialConsulta = dataInicial;
			dataFinalConsulta = dataFinal;
		}
		if(checkStatusJuridico)
			idStatusJuridico = statusJuridico;
		
	}

	public String gerarRelatorio() throws IOException{	
		if (!validateConsulta())
			return null;
		
		atribuirValoresConsulta();
		
		mapaPropostas = propostaProgramaDao.findEnviadas(idIesConsulta, nomeProgramaConsulta, idGrauConsulta, idAreaConsulta, dataInicialConsulta, dataFinalConsulta, apenasHomologados,idStatusJuridico);
		
		if(mapaPropostas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		for(InstituicaoEnsino ies : mapaPropostas.keySet()){
			qteTotalPropostas += mapaPropostas.get(ies).size();
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return RELATORIO;
	}

	/**
	 * Responsável por montar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		
		for(InstituicaoEnsino keyIes : mapaPropostas.keySet()){
			
			linhas.add(new String[]{keyIes.getNomeSigla()});
			
			linhas.add(new String[]{"Número/Ano","Status Jurídico" , "Programa", "Cursos", "Data da Solicitação", "Data de Homologação pela Pró-Reitoria"});
			for(PropostaPrograma pP : mapaPropostas.get(keyIes)){
				
				String cursos = "";
				for(PropostaCurso pC : pP.getPropostasCurso())
					cursos += pC.getDescricaoCurso() + " ";
				Character descStatus = keyIes.getCsStatusJuridico();
				
				linhas.add(new String[]{pP.getNumeroAno(), StatusJuridicoIes.getStatusCorporativo(descStatus).getDescricao(),pP.getDescricaoPrograma(), cursos, CalendarUtil.format(pP.getDataCadastro(), "dd/MM/yyyy"), 
					pP.getSituacaoAnterior().getDataCadastro() != null ? CalendarUtil.format(pP.getSituacaoAnterior().getDataCadastro(), "dd/MM/yyyy") : "-"});
			}
			
			linhas.add(new String[]{});
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	/**
	 * Retorna o combo com os status jurídico
	 * 
	 * @return
	 */
	public List<SelectItem> getComboStatusJuridico(){
		return InstituicaoEnsino.getComboStatusJuridico();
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

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public Map<InstituicaoEnsino, List<PropostaPrograma>> getMapaPropostas() {
		return mapaPropostas;
	}

	public void setMapaPropostas(
			Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas) {
		this.mapaPropostas = mapaPropostas;
	}

	public int getQteTotalPropostas() {
		return qteTotalPropostas;
	}

	public void setQteTotalPropostas(int qteTotalPropostas) {
		this.qteTotalPropostas = qteTotalPropostas;
	}

	public boolean isApenasHomologados() {
		return apenasHomologados;
	}

	public void setApenasHomologados(boolean apenasHomologados) {
		this.apenasHomologados = apenasHomologados;
	}

	public long getIdIesConsulta() {
		return idIesConsulta;
	}

	public void setIdIesConsulta(long idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}

	public long getIdGrauConsulta() {
		return idGrauConsulta;
	}

	public void setIdGrauConsulta(long idGrauConsulta) {
		this.idGrauConsulta = idGrauConsulta;
	}

	public long getIdAreaConsulta() {
		return idAreaConsulta;
	}

	public void setIdAreaConsulta(long idAreaConsulta) {
		this.idAreaConsulta = idAreaConsulta;
	}

	public String getNomeProgramaConsulta() {
		return nomeProgramaConsulta;
	}

	public void setNomeProgramaConsulta(String nomeProgramaConsulta) {
		this.nomeProgramaConsulta = nomeProgramaConsulta;
	}

	public Date getDataInicialConsulta() {
		return dataInicialConsulta;
	}

	public void setDataInicialConsulta(Date dataInicialConsulta) {
		this.dataInicialConsulta = dataInicialConsulta;
	}

	public Date getDataFinalConsulta() {
		return dataFinalConsulta;
	}

	public void setDataFinalConsulta(Date dataFinalConsulta) {
		this.dataFinalConsulta = dataFinalConsulta;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public boolean isCheckStatusJuridico() {
		return checkStatusJuridico;
	}

	public void setCheckStatusJuridico(boolean checkStatusJuridico) {
		this.checkStatusJuridico = checkStatusJuridico;
	}

	public String getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(String statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public String getIdStatusJuridico() {
		return idStatusJuridico;
	}

	public void setIdStatusJuridico(String idStatusJuridico) {
		this.idStatusJuridico = idStatusJuridico;
	}
	
	
}