package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.helper.AreaConhecimentoHelper;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar as operações que envolvem o relatório de 
 * alteração da situação do programa/curso
 * 
 * @author Anelisa Diógenes 
 */

@Named("relatorioProgramaRedeMBean")
@SessionScoped
public class RelatorioProgramaRedeMBean extends SucupiraMBean<RelatorioProgramaRedeMBean>{
	
	public final static String TRANSACAO = "gestaoppg_consultas_RelatorioProgramasRede";
	public final static String FORM = "/coleta_online/relatorios/relatorioProgramaRede/formRelatorioProgramaRede";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioProgramaRede/relatorioProgramaRede";
	
	/** Atributos usados no auxílio da consulta */
	private boolean checkIesPrincipal, checkIesAssociada, checkPrograma, checkCoordenador, checkArea, checkAnoInicial, checkProgramaEmFuncionamento, checkProgramaMultiCampi;
	
	/** Representa a Insituição de principal */
	private InstituicaoEnsino iesPrincipal;
	
	/** Representa uma Instituição de Ensino associada ao programa */
	private InstituicaoEnsino iesAssociada;
	
	/** Representa um programa de pós-graduação */
	private Programa programa;
	
	/** Represent uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Representa o nome do coordenador de programa */
	private String nomeCoordenador;
	
	/** Representa a área de avaliação */
	private long idAreaAvaliacao;
	
	/** Representa o ano de início do programa */
	private int anoInicio;
	
	/** HashMap de Instituições de Ensino */
	private HashMap<Programa, List<ProgramaInstituicaoEnsino>> mapaProgramaProgramaIes;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		checkIesPrincipal = false;
		checkIesAssociada = false;
		checkPrograma = false;
		checkCoordenador = false;
		checkArea = false;
		checkAnoInicial = false;
		checkProgramaEmFuncionamento = false;
		checkProgramaMultiCampi = false;
		
		iesPrincipal = new InstituicaoEnsino();
		iesAssociada = new InstituicaoEnsino();
		programa = new Programa();
		nomeCoordenador = "";
		idAreaAvaliacao = 0;
		anoInicio = 0;
		
		tipoExibicaoRelatorio = "html";
	}
	
	/**
	 * Ponto de entrada para o relatório
	 * @return
	 */
	public String entrarRelatorioProgramaRede(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM);
	}
	
	/**
	 * Redireciona para a página do relatorio
	 * @return
	 */
	public String irPaginaRelatorio(){
		consultar(false);
		if(ValidatorUtil.isEmpty(mapaProgramaProgramaIes)) {
			addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return redirect(FORM);
			
		}

		return redirect(RELATORIO);
	}
	
	/**
	 * Método responsável pela geração de relatórios
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ParseException
	 * @throws IOException
	 */
	public void gerarRelatorio(AjaxBehaviorEvent e) throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(valitate(e)){
			consultar(false);
			
			if(ValidatorUtil.isEmpty(mapaProgramaProgramaIes))
				addMensagemErroAjax(MensagensArquitetura.BUSCA_SEM_RESULTADOS, e.getComponent().getClientId());
		}
	}
	
	/**
	 * Responsável por gerar o relatório em XLS
	 * @return
	 * @throws IOException
	 * @throws ParseException
	 */
	public String gerarRelatorioXls() throws IOException, ParseException {
		checkTransacao(TRANSACAO);
		
		if(valitate(null)){
			consultar(true);

			if(ValidatorUtil.isEmpty(mapaProgramaProgramaIes))
				addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			else
				gerarXLS();
		}
		
		return null;
	}

	/**
	 * Consulta os dados no banco de dados
	 */
	private void consultar(boolean isXls) {
		long idIesPrincipalConsulta = 0;
		long idIesAssociadaConsulta = 0;
		long idProgConsulta = 0;
		long idAreaConsulta = 0;
		int anoInicioConsulta = 0;
		String nomeCoordenadorConsulta = null;
		
		if(checkIesPrincipal)
			idIesPrincipalConsulta = iesPrincipal.getId();
		
		if(checkPrograma)
			idProgConsulta = programa.getId();
		
		if(checkIesAssociada)
			idIesAssociadaConsulta = iesAssociada.getId();
		
		if(checkCoordenador)
			nomeCoordenadorConsulta = nomeCoordenador;
		
		if(checkArea)
			idAreaConsulta = idAreaAvaliacao;
		
		if(checkAnoInicial)
			anoInicioConsulta = anoInicio;

		mapaProgramaProgramaIes = getDao(ProgramaDao.class).findProgramaProgramaInstituicaoEnsino(
				idIesPrincipalConsulta, idIesAssociadaConsulta, idProgConsulta, nomeCoordenadorConsulta, idAreaConsulta,
				anoInicioConsulta, checkProgramaEmFuncionamento, checkProgramaMultiCampi, isXls);
		
	}
	
	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 * @throws ParseException 
	 */
	private void gerarXLS() throws IOException, ParseException {
		
		if(ValidatorUtil.isNotEmpty(mapaProgramaProgramaIes)) {

			List<String[]> linhas = new ArrayList<String[]>();

			linhas.add(new String[] {"Código do Programa", "Nome do Programa", "Área de Avaliação", "Grande Área", "Modalidade de ensino","Nível do Programa", "Modalidade",
					"Nota do Programa","Situação do Programa","Ano de Início","Ano de inclusão" ,"Coordenador Principal", "Coordenador Associada","E-mail", "Código IES", "Nome IES", "Sigla IES", "UF IES", "Município IES", "Categoria da IES",
					"Tipo da IES", "Data de Início da Vinculação", "Data de Fim da Vinculação","Multicampi"});

			for (Programa p : mapaProgramaProgramaIes.keySet()) {
				for (ProgramaInstituicaoEnsino pIes : mapaProgramaProgramaIes.get(p)) {
					linhas.add(new String[] { p.getCodigo(), p.getNome(), p.getAreaConhecimento().getAreaAvaliacao().getNome(), 
							AreaConhecimentoHelper.getGrandeArea(p.getAreaConhecimento().getId()).getNome(), p.getModalidadeEnsino().getNome(), 
							//
							p.getNivelPrograma(),
							p.getModalidade().getNome(),p.getNotaPrograma(),
							p.getSituacaoPrograma().getTipoSituacao().getDenominacao(),
							//
							p.getDataInicioFuncionamento() != null ? String.valueOf(CalendarUtil.getAno(p.getDataInicioFuncionamento())) : "-",
							pIes.getPeriodoAtual() != null && pIes.getPeriodoAtual().getDataInclusao() != null ? String.valueOf(CalendarUtil.getAno(pIes.getPeriodoAtual().getDataInclusao())) : "-",
							p.getCoordenadorPrograma().getNome() != null ? String.valueOf(p.getCoordenadorPrograma().getNome()) : "-",
							pIes.getCoordenadorPrograma().getNome() != null ? String.valueOf(pIes.getCoordenadorPrograma().getNome()) : "-",
							pIes.getCorreioEletronico() != null ? pIes.getCorreioEletronico().getDsCorreioEletronico() : "-",
							pIes.getInstituicaoEnsino().getCdInstituicaoEnsino(), pIes.getInstituicaoEnsino().getNmPessoa(),
							pIes.getInstituicaoEnsino().getSgInstituicaoEnsino(), 
							pIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getUf().getNmUf() + "/" + pIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getUf().getSgUf(),
							pIes.getInstituicaoEnsino().getEnderecoFisico().getMunicipio().getNmMunicipio(), pIes.getPrincipal() ? "Coordenadora" : "Associada",
							pIes.getInstituicaoEnsino().getTipoInstituicao().getDescricao(),
							pIes.getPeriodoAtual().getDataInclusao() != null ? StringUtil.formataData(pIes.getPeriodoAtual().getDataInclusao()) : "-",
							pIes.getPeriodoAtual().getDataExclusao() != null ? StringUtil.formataData(pIes.getPeriodoAtual().getDataExclusao()) : "-",
							p.isMulticamp() == true ? "Sim" : "Não"		
					});
				}
			}		
			
			SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean valitate(AjaxBehaviorEvent e) {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkIesPrincipal)
			ValidatorUtil.validateRequiredFiltroBusca(iesPrincipal, "Instituição de Ensino Principal", lista);
		
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		
		if(checkIesAssociada)
			ValidatorUtil.validateRequiredFiltroBusca(iesAssociada, "Instituição de Ensino Associada", lista);
		
		if(checkCoordenador)
			ValidatorUtil.validateRequiredFiltroBusca(nomeCoordenador, "Coordenador", lista);
		
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(idAreaAvaliacao, "Área de Avaliação", lista);
		
		if(checkAnoInicial)
			ValidatorUtil.validateRequiredFiltroBusca(anoInicio, "Ano de Início", lista);		
		
		if(e != null)
			addMensagensAjax(lista, e.getComponent().getClientId());
		else
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkTransacao(TRANSACAO);
		
		checkIesPrincipal = true;
		
		if(iesPrincipal != null && iesPrincipal.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(iesPrincipal.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	public boolean isTipoExibicaoHtml(){
		return tipoExibicaoRelatorio.equals("html");
	}
	
	public List<SelectItem> getAllAreaAvaliacao() throws Exception{	
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao(), "id", "nome");
	}

	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public InstituicaoEnsino getIesPrincipal() {
		return iesPrincipal;
	}

	public void setIesPrincipal(InstituicaoEnsino iesPrincipal) {
		this.iesPrincipal = iesPrincipal;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isCheckIesPrincipal() {
		return checkIesPrincipal;
	}

	public void setCheckIesPrincipal(boolean checkIesPrincipal) {
		this.checkIesPrincipal = checkIesPrincipal;
	}

	public boolean isCheckIesAssociada() {
		return checkIesAssociada;
	}

	public void setCheckIesAssociada(boolean checkIesAssociada) {
		this.checkIesAssociada = checkIesAssociada;
	}

	public boolean isCheckCoordenador() {
		return checkCoordenador;
	}

	public void setCheckCoordenador(boolean checkCoordenador) {
		this.checkCoordenador = checkCoordenador;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckAnoInicial() {
		return checkAnoInicial;
	}

	public void setCheckAnoInicial(boolean checkAnoInicial) {
		this.checkAnoInicial = checkAnoInicial;
	}

	public InstituicaoEnsino getIesAssociada() {
		return iesAssociada;
	}

	public void setIesAssociada(InstituicaoEnsino iesAssociada) {
		this.iesAssociada = iesAssociada;
	}

	public Integer getAnoInicio() {
		return anoInicio;
	}

	public void setAnoInicio(Integer anoInicio) {
		this.anoInicio = anoInicio;
	}

	public boolean isCheckProgramaEmFuncionamento() {
		return checkProgramaEmFuncionamento;
	}

	public void setCheckProgramaEmFuncionamento(boolean checkProgramaEmFuncionamento) {
		this.checkProgramaEmFuncionamento = checkProgramaEmFuncionamento;
	}

	public boolean isCheckProgramaMultiCampi() {
		return checkProgramaMultiCampi;
	}

	public void setCheckProgramaMultiCampi(boolean checkProgramaMultiCampi) {
		this.checkProgramaMultiCampi = checkProgramaMultiCampi;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public HashMap<Programa, List<ProgramaInstituicaoEnsino>> getMapaProgramaProgramaIes() {
		return mapaProgramaProgramaIes;
	}

	public void setMapaProgramaProgramaIes(
			LinkedHashMap<Programa, List<ProgramaInstituicaoEnsino>> mapaProgramaProgramaIes) {
		this.mapaProgramaProgramaIes = mapaProgramaProgramaIes;
	}

	public void setAnoInicio(int anoInicio) {
		this.anoInicio = anoInicio;
	}
}
