package br.gov.capes.sucupira.coletaonline.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ConsolidacaoProgramaDTO;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Managedbean que controla a consolidação do programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class RelConsolidacaoProgramaMBean extends ProgramaIesMBean<Programa>{
	
	/** Páginas de consulta e relatório */
	private static final String TRANSACAO = "coletaOnline.relatorio.consolidacaoProgramaPeloCoordenador";
	private static final String TRANSACAO_DAV = "coletaOnline.relatorio.consolidacaoProgramaPelaDAV";
	
	private static final String REL_CONSOLIDACAO = "/coleta_online/relConsolidacaoPrograma/relConsolidacaoPrograma";
	private final static String REL = "/coleta_online/relConsolidacaoPrograma/gerarRelatorio";
	private static final String FORM_CONSULTA = "/coleta_online/relConsolidacaoPrograma/formRelConsolidacaoPrograma";
	
	/** Ano filtro da consulta */
	private int ano;
	
	/** Programa filtro da consulta */
	private Programa programa;
	
	/** Intituição de Ensino filtro da consulta */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;
	
	/** Indica o tipo de Relatório que será gerado (HTML, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Objeto consolidado com o relatório de consolidação  */
	private ConsolidacaoProgramaDTO consolidacaoProgramaDTO;
	
	public String entrarRelatorio(){
		checkTransacaoRelatorio();
		resetFiltros();
		return redirect(FORM_CONSULTA);
	}

	/**
	 * Limpa todos os filtros
	 */
	private void resetFiltros() {
		ano = CalendarUtil.getAnoAtual();
		instituicaoEnsino = new InstituicaoEnsino();
		programa = new Programa();
		tipoExibicaoRelatorio = "html";
	}

	/**
	 * Valida os filtros do relatorio
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano Referência", lista);
		
		if(isShowFiltroProgramaIes()){
			ValidatorUtil.validateRequired(instituicaoEnsino, "Instituição de Ensino", lista);
			ValidatorUtil.validateRequired(programa, "Programa", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por gerar o relatório baseado nos filtros
	 * @return
	 * @throws IOException 
	 */
	public String gerarRelatorio() throws IOException{
		checkTransacaoRelatorio();
		
		if(!validate())
			return null;

		long idProgramaConsulta = 0, idIesConsulta = 0;
		boolean allIesPrograma = false;
		
		if(isShowFiltroProgramaIes()){
			idProgramaConsulta = programa.getId();
			idIesConsulta = instituicaoEnsino.getId();
		}else{
			idProgramaConsulta = getProgramaAtual().getId();
			idIesConsulta = getProgramaIesAtual().getInstituicaoEnsino().getId();
			allIesPrograma = getProgramaIesAtual().getPrincipal(); 
		}
		
		Date dataInicio = getDao(ProgramaDao.class).findDataInicioFuncionamento(idProgramaConsulta);
		
		if(ano > getAnoAtual()){
			addMensagemErro("Não existem dados cadastrados para a pesquisa realizada.");
			return null;
		}
					
		if (CalendarUtil.getAno(dataInicio) >  ano){
			addMensagemErro("O ano de referência informado é anterior ao ano de início do programa ("+CalendarUtil.getAno(dataInicio)+").");
			return null;
		}
			
		RelConsolidacaoProgramaBuilder builder = new RelConsolidacaoProgramaBuilder();
		consolidacaoProgramaDTO = builder.buildRelatorio(ano, idProgramaConsulta, idIesConsulta, allIesPrograma);
		
		if(tipoExibicaoRelatorio.equalsIgnoreCase("xls"))
			return gerarXLS(consolidacaoProgramaDTO);
		
		return redirect(REL_CONSOLIDACAO);
	}

	/**
	 * Responsável por gerar o relatório em XLS
	 * @throws IOException 
	 */
	private String gerarXLS(ConsolidacaoProgramaDTO consolidacao) throws IOException {
		RelConsolidacaoProgramaXLSBuilder builder = new RelConsolidacaoProgramaXLSBuilder();
		List<String[]> linhas = builder.gerarLinhas(consolidacao);
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	/**
	 * Verifica se está sendo acessado via usuário DAV
	 * @return
	 */
	public boolean isShowFiltroProgramaIes(){
		return isModuloColetaOnline() || isPortalGestorCapes();
	}
	
	/**
	 * Verifica a transação do relatório
	 */
	private void checkTransacaoRelatorio() {
		if(isShowFiltroProgramaIes())
			checkTransacao(TRANSACAO_DAV);
		else
			checkTransacao(TRANSACAO);
	}
	
	/**
	 * Método responsável por atualizar o programa referente a pós-graduação via ajax
	 * 
	 * @param a
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		if(ValidatorUtil.isNotEmpty(instituicaoEnsino))
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId(), null, false), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public ConsolidacaoProgramaDTO getConsolidacaoProgramaDTO() {
		return consolidacaoProgramaDTO;
	}

	public void setConsolidacaoProgramaDTO(
			ConsolidacaoProgramaDTO consolidacaoProgramaDTO) {
		this.consolidacaoProgramaDTO = consolidacaoProgramaDTO;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}
}
