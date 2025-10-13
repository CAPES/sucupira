package br.gov.capes.sucupira.gestaoppg.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dto.MudancaAreaBasicaDTO;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
/**
 * MBean responsável por gerar relatório sintetizado de mudança de área básica
 * 
 * @author Luciano Santos
 *
 */
@Named("relatorioMudancaAreaBasicaMBean")
@SessionScoped
public class RelatorioMudancaAreaBasicaMBean extends SucupiraMBean<Programa>{

	public final static String TRANSACAO = "gestaoppg_relatorios_relatorioSintetizadoProgramasCursos";
	public final static String FORM = "/gestaoppg/relatorios/sintetizadoProgramaCurso/formRelatorioMudancaAreaBasica";
	public final static String RELATORIO = "/gestaoppg/relatorios/sintetizadoProgramaCurso/relatorio";
	public final static String RELATORIOXLS = "xls";
	public final static String RELATORIOHTML = "html";
	
	private List<MudancaAreaBasicaDTO> programas;
	
	private List<SelectItem> autoCompleteProgramas;
	
	/** Booleanos para indicar a ativação dos filtros no relatório */
	private boolean checkIes, checkPrograma, checkNrSolicitacao, checkDataHom, checkAreaOrigem, checkAreaDestino;
	
	/** Variáveis usadas na consulta do relatório */
	private long idIes, idAreaOrigem, idAreaDestino;
	private long numeroSolicitacao;
	private Date dataHomoProReitoria;
	private AreaConhecimento areaConhecimentoOrigem;
	private AreaConhecimento areaConhecimentoDestino;
	private String tipoExibicaoRelatorio;
	private Programa programa;
	private long ano;
	
	
	

	

	/** Indica a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	@Inject
	private AreaConhecimentoDao dao;

	
	/** Combos dos filtros*/
	private List<SelectItem> comboAreaConhecimento;
	/**
	 * Inicia o caso de uso do relatório
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	
	public String iniciar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		reset();
		
		comboAreaConhecimento = toSelectItens(getDao(AreaConhecimentoDao.class).findAllProjetado(), "id", "codigoNome");
		
		return redirect(FORM);
	}
	
	public List<SelectItem> autocomplete(String codigoNome) throws Exception{
		//Long id = getParameterLong("id");
		return toSelectItens(dao.findByAreaConhecimentoTipo(codigoNome, null, null), "id", "codigoNome");
		
	}
	
	
	/**
	 * Limpa os dados do relatório
	 */
	private void reset() {
		checkNrSolicitacao = false;
		checkIes = false;
		checkPrograma = false;
		checkAreaOrigem = false;
		checkAreaDestino = false;
		checkDataHom = false;
		dataHomoProReitoria = null;
		instituicaoEnsino = new InstituicaoEnsino();
		areaConhecimentoOrigem = new AreaConhecimento();
		areaConhecimentoDestino = new AreaConhecimento();
		tipoExibicaoRelatorio = "xls";
		numeroSolicitacao = 0;
		ano = 0;
		//numeroSolicitacao = 0;
		idAreaOrigem = 0;
		idAreaDestino = 0;
		programa = new Programa();

		idIes = 0;
		
	}
	
	
	public void carregarProgramas(AjaxBehaviorEvent a) throws Exception {
		checkTransacao(TRANSACAO);
		
		checkIes = true;
		
		if(instituicaoEnsino != null && instituicaoEnsino.getId() != 0)
			autoCompleteProgramas = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id", "descricao");
		else
			autoCompleteProgramas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}
	
	/**
	 * Retorna o relatório no formato Html
	 * @return
	 * @throws IOException
	 */
	public String gerarRelatorioHtml() throws IOException {
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		

		if(isEmpty(programas)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
}
		return RELATORIO;
		
	}
	
	
	public String getNomeColuna(String nome){
		
		if (nome.length() > 10){
			return nome.substring(0,10).concat("...");
		} 
		
		return nome;
	}
	

	/**
	 * Responsável por realizar a consulta e gerar o relatóriocheckNumeroAno
	 * 
	 * @return
	 * @throws IOException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String gerarRelatorio() throws IOException, ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		if(checkAreaOrigem)
			idAreaOrigem = areaConhecimentoOrigem.getId();
		
		if(checkAreaDestino)
			idAreaDestino = areaConhecimentoDestino.getId();
		
		programas = getDao(ProgramaDao.class).
				relatorioSintetizadoMudancaAreaBasica( 
														checkNrSolicitacao ? numeroSolicitacao : 0,
														checkNrSolicitacao ? ano : 0,		
														checkIes ? instituicaoEnsino.getId() : 0, 
														checkPrograma ? programa.getId() : 0, 
														checkAreaOrigem ? idAreaOrigem : 0, 
														checkAreaDestino ? idAreaDestino :0,
														checkDataHom? dataHomoProReitoria : null);
		
		if(isEmpty(programas)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOHTML))
		  return gerarRelatorioHtml();
		
		if(getTipoExibicaoRelatorio().equals(RELATORIOXLS))
			  return gerarXLS();
		
		return null;
		
	}
	
	/**
	 * Responsável por validar os filtros do relatório
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		
		if(checkNrSolicitacao)
			ValidatorUtil.validateRequiredFiltroBusca(numeroSolicitacao, " Número/Ano", lista);
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
		if(checkAreaOrigem)
			ValidatorUtil.validateRequiredFiltroBusca(areaConhecimentoOrigem, "Área de Origem", lista);
		if(checkAreaDestino)
			ValidatorUtil.validateRequiredFiltroBusca(areaConhecimentoDestino, "Área de Destino", lista);
		if(checkDataHom)
			ValidatorUtil.validateRequiredFiltroBusca(dataHomoProReitoria, " Data da Homologação da Pró-Reitoria", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Responsável por gerar o relatório em xls
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		
		linhas.add(new String[]{"Código do Programa", "Nome do Programa", "Sigla da IES", " Nome da IES", "Modalidade", "Número da Solicitação", "Ano da Solicitação", "Motivo da Solicitação", "Área de Origem", 
				"Área de Destino", "Resultado da Área de Origem", "  Resultado da Área de Destino", "Resultado Final", "Situação",  "Data da Solicitação", "Data da Homologação do Pró-Reitor"});
		
		boolean vazia;
		
		for(MudancaAreaBasicaDTO pr : programas){
			
			vazia =  pr.getDataHomolog() == null;
			String dataHomolog = "-";
			
			if(!vazia)
				dataHomolog = StringUtil.formataData(pr.getDataHomolog());
			
			linhas.add(new String[]{    
										(String) pr.getCodigoPPG(), 
										(String) pr.getNomePPG(),
										(String) pr.getSiglaIes(),
										(String) pr.getNomeIes(),
										(String) pr.getModalidade(),
										 String.valueOf(pr.getNrSolicitacao()),
										 String.valueOf(pr.getAnoSoliciatacao()),
										pr.getIdOrigemSolicitacao() == 0 ? "-" : pr.getNmOrigemSolicitacao(),
										(String) pr.getAreaOrigem(),
										(String) pr.getAreaDestino(),
										(String) pr.getResultadoAreaOrigem(),
										(String) pr.getResultadoAreaDestino(),
										(String) pr.getResultadoFinal(),
										(String) pr.getSituacao(),
										StringUtil.formataData(pr.getDataSolicitacao()),
										dataHomolog 
										
			} );
		}
		
				return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		
	}
	
	
	public List<SelectItem> getComboStatusJuridico(){
		return InstituicaoEnsino.getComboStatusJuridico();
	}
	
	public Collection<SelectItem> getComboAreaConhecimento() {
		return comboAreaConhecimento;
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


	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}


	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}


	public boolean isCheckNrSolicitacao() {
		return checkNrSolicitacao;
	}

	public void setCheckNrSolicitacao(boolean checkNrSolicitacao) {
		this.checkNrSolicitacao = checkNrSolicitacao;
	}
	public boolean isCheckAreaOrigem() {
		return checkAreaOrigem;
	}

	public void setCheckAreaOrigem(boolean checkAreaOrigem) {
		this.checkAreaOrigem = checkAreaOrigem;
	}

	public boolean isCheckAreaDestino() {
		return checkAreaDestino;
	}

	public void setCheckAreaDestino(boolean checkAreaDestino) {
		this.checkAreaDestino = checkAreaDestino;
	}

	public Date getDataHomoProReitoria() {
		return dataHomoProReitoria;
	}

	public void setDataHomoProReitoria(Date dataHomoProReitoria) {
		this.dataHomoProReitoria = dataHomoProReitoria;
	}

	public boolean isCheckDataHom() {
		return checkDataHom;
	}

	public void setCheckDataHom(boolean checkDataHom) {
		this.checkDataHom = checkDataHom;
	}

	public long getIdAreaOrigem() {
		return idAreaOrigem;
	}

	public void setIdAreaOrigem(long idAreaOrigem) {
		this.idAreaOrigem = idAreaOrigem;
	}

	public long getIdAreaDestino() {
		return idAreaDestino;
	}

	public void setIdAreaDestino(long idAreaDestino) {
		this.idAreaDestino = idAreaDestino;
	}

	public long getNumeroSolicitacao() {
		return numeroSolicitacao;
	}

	public void setNumeroSolicitacao(long numeroSolicitacao) {
		this.numeroSolicitacao = numeroSolicitacao;
	}

	public AreaConhecimento getAreaConhecimentoOrigem() {
		return areaConhecimentoOrigem;
	}

	public void setAreaConhecimentoOrigem(AreaConhecimento areaConhecimentoOrigem) {
		this.areaConhecimentoOrigem = areaConhecimentoOrigem;
	}

	public AreaConhecimento getAreaConhecimentoDestino() {
		return areaConhecimentoDestino;
	}

	public void setAreaConhecimentoDestino(AreaConhecimento areaConhecimentoDestino) {
		this.areaConhecimentoDestino = areaConhecimentoDestino;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<MudancaAreaBasicaDTO> getProgramas() {
		return programas;
	}

	public void setProgramas(List<MudancaAreaBasicaDTO> programas) {
		this.programas = programas;
	}

	public List<SelectItem> getAutoCompleteProgramas() {
		return autoCompleteProgramas;
	}

	public void setAutoCompleteProgramas(List<SelectItem> autoCompleteProgramas) {
		this.autoCompleteProgramas = autoCompleteProgramas;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}

	
	

}
