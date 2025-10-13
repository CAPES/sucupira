package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.minter_dinter.dao.AreaConcentracaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DisciplinaAreaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.LinhaPesquisaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DisciplinaAreaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.LinhaPesquisaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorAreasConcentracaoProjetoMinterDinter;


/**
 * MBean responsável pelas informações das áreas de concentração do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class AreasConcentracaoProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formAreasConcentracaoMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formAreasConcentracaoMinterDinter";
	
	private final static String FORM_ALTERAR_AREA = "/gestao_minter_dinter/cadastro/areaConcentracao/formAlterarArea";
	
	private final static String FORM_ALTERAR_LINHA = "/gestao_minter_dinter/cadastro/areaConcentracao/formAlterarLinha";
	
	private final static String FORM_PUBLICO_ALTERAR_AREA = "/public/minter_dinter/areaConcentracao/formAlterarArea";
	
	private final static String FORM_PUBLICO_ALTERAR_LINHA = "/public/minter_dinter/areaConcentracao/formAlterarLinha";
	
	@EJB
	private ProcessadorAreasConcentracaoProjetoMinterDinter processador;
	
	/** Lista com as áreas de concentração do Projeto Minter Dinter */
	private List<AreaConcentracaoMinterDinter> areasConcentracaoMinterDinter;
		
	/** Área de concentração a ser visualizada */
	private AreaConcentracaoMinterDinter areaConcentracaoView;
	
	/** Mapa com os ids das áreas de concentração e suas respectivas linhas de pesquisa */
	private Map<Long,List<LinhaPesquisaMinterDinter>> areasLinhasPesquisa;
	
	/** Lista com as linhas de pesquisa do Projeto Minter/Dinter */
	private List<LinhaPesquisaMinterDinter> linhasPesquisaMinterDinter;
	
	/** Linha de Pesquisa a ser visualizada */
	private LinhaPesquisaMinterDinter linhaView;
	
	/** Indica quais AreaConcentracaoPrograma possuem vínculos com disciplina(s) */
	private List<Long> idsPossuiVinculo;
	
	/** Área de concentração em alteração */
	private AreaConcentracaoMinterDinter areaConcentracao;
	
	/** Linha de Pesquisa em alteração */
	private LinhaPesquisaMinterDinter linhaPesquisa;
	
	public void reset(){
		
		areasConcentracaoMinterDinter = new ArrayList<AreaConcentracaoMinterDinter>();
		areaConcentracaoView = new AreaConcentracaoMinterDinter();
		idsPossuiVinculo = new ArrayList<Long>();
		areasLinhasPesquisa = new HashMap<Long, List<LinhaPesquisaMinterDinter>>();
		linhasPesquisaMinterDinter = new ArrayList<LinhaPesquisaMinterDinter>();
		linhaView = new LinhaPesquisaMinterDinter();
		areaConcentracao = new AreaConcentracaoMinterDinter();
		linhaPesquisa = new LinhaPesquisaMinterDinter();
	}
	
	@Override
	public String getTitulo() {
		return "Áreas de Concentração e Linhas de Pesquisa";
	}

	@Override
	public String iniciar() throws ArqException, ConfiguracaoAmbienteException{

		reset();
		
		// Áreas de concentração já vinculadas ao projeto Minter/Dinter
		areasConcentracaoMinterDinter = getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projeto.getId());
		
		// Áreas de concentração da base online, exceto as que já estão associadas ao projeto
		List<Long> areasSelecionadas = SucupiraUtil.getIdsObjetos(areasConcentracaoMinterDinter, "idAreaConcentracao");
		
		List<AreaConcentracaoPrograma> areasConcentracao = baseOnlineDao.findAreaConcentracaoByProgramaExcludeAreasBaseOnline(projeto.getPrograma().getId(), areasSelecionadas);
		
		
		
		// Criando objetos AreaConcentracaoMinterDinter das área vindas da base online
		if (ValidatorUtil.isNotEmpty(areasConcentracao)){
			for (AreaConcentracaoPrograma areaPrograma : areasConcentracao){
				AreaConcentracaoMinterDinter areaMD = new AreaConcentracaoMinterDinter(areaPrograma);
				areasConcentracaoMinterDinter.add(areaMD);
			}
		}

		// Associações entre área de concentração e disciplina já presentes no projeto
		List<DisciplinaAreaMinterDinter> disciplinaArea = getDao(DisciplinaAreaMinterDinterDao.class).findByProjetoMinterDinter(projeto.getId());
		
		// Armazenando as área que já possuem vinculo para impedir sua edição
		if (!ValidatorUtil.isEmpty(disciplinaArea)){
			for (DisciplinaAreaMinterDinter da : disciplinaArea){
				for (AreaConcentracaoMinterDinter areaMD : areasConcentracaoMinterDinter){
					if (da.getAreaConcentracao().getId() == areaMD.getId())
						idsPossuiVinculo.add(areaMD.getId());
				}
			}
		}
		
		if (!ValidatorUtil.isEmpty(idsPossuiVinculo))
			addMensagemAviso("Algum(as) área(s) de concentração possui(em) vínculo(s) com disciplina(s) e não pode(m) ser alterada(s) até que esse(s) vínculo(s) seja(m) desfeito(s)");   
		
		// Carrega linhas de pesquisa vinculadas ao projeto
		linhasPesquisaMinterDinter = getDao(LinhaPesquisaMinterDinterDao.class).findByProjeto(projeto.getId());
		
		// Busca as linhas de pesquisa da base online do programa, exceto as que já foram vinculadas ao projeto
		List<Long> linhasSelecionadas = SucupiraUtil.getIdsObjetos(linhasPesquisaMinterDinter, "idLinhaPesquisa");
		List<LinhaPesquisa> linhas = baseOnlineDao.findLinhaPesquisaByProgramaExcludeLinhasBaseOnline(projeto.getPrograma().getId(),linhasSelecionadas);
		
		// Cria objetos LinhaPesquisaMinterDinter das linhas vindas da base online
		if (ValidatorUtil.isNotEmpty(linhas)) {
			for (LinhaPesquisa l : linhas){
				LinhaPesquisaMinterDinter linhaMD = new LinhaPesquisaMinterDinter(l);
				linhasPesquisaMinterDinter.add(linhaMD);
			}
		}
		
		agruparAreasLinhas();
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	/**
	 * Monta o mapa das associações entre linhas de pesquisa e áreas de concentração
	 * 
	 */
	private void agruparAreasLinhas() {
		areasLinhasPesquisa = new HashMap<Long, List<LinhaPesquisaMinterDinter>>();
		for (LinhaPesquisaMinterDinter linhaMD : linhasPesquisaMinterDinter){
			for (AreaConcentracaoMinterDinter areaMD : areasConcentracaoMinterDinter){
				if (!areasLinhasPesquisa.containsKey(areaMD.getIdAreaConcentracao()))
					areasLinhasPesquisa.put(areaMD.getIdAreaConcentracao(), new ArrayList<LinhaPesquisaMinterDinter>());
				
				if (areaMD.getIdAreaConcentracao() == linhaMD.getAreaConcentracao().getIdAreaConcentracao()){
					if (areaMD.getId() != 0)
						linhaMD.setAreaConcentracao(areaMD);
					if (!areasLinhasPesquisa.get(areaMD.getIdAreaConcentracao()).contains(linhaMD))
						areasLinhasPesquisa.get(areaMD.getIdAreaConcentracao()).add(linhaMD);
				}
			}
		}
	}

	@Override
	public ListaMensagens validate() throws ArqException, ConfiguracaoAmbienteException{
		
		erros = new ListaMensagens();

		List<AreaConcentracaoMinterDinter> areas = getDao(AreaConcentracaoMinterDinterDao.class).findByProjeto(projetoMBean.getObj().getId());
		if (ValidatorUtil.isEmpty(areas))
			erros.addErro("É necessário informar pelo menos uma Área de Concentração");
		else{
			
			for (AreaConcentracaoMinterDinter area : areas){
				if (area.getDataInicio() == null)
					erros.addErro("A área de Concetração "+area.getNome().toUpperCase()+" não possui a data de início de vigência.");
				if (area.getDataFim() != null && CalendarUtil.getAno(area.getDataFim()) < CalendarUtil.getAnoAtual())
					erros.addErro("A área de Concetração "+area.getNome().toUpperCase()+" não está vigente para o ano atual.");
			}
			
			List<LinhaPesquisaMinterDinter> linhas = getDao(LinhaPesquisaMinterDinterDao.class).findByProjeto(projetoMBean.getObj().getId());
			for (LinhaPesquisaMinterDinter linha : linhas) {
				if (linha.getDataInicio() == null)
					erros.addErro("A linha de pesquisa "+linha.getNome().toUpperCase()+" não possui a data de início de vigência.");
				if (linha.getDataFim() != null && CalendarUtil.getAno(linha.getDataFim()) < CalendarUtil.getAnoAtual())
					erros.addErro("A linha de pesquisa "+linha.getNome().toUpperCase()+" não está vigente para o ano atual.");
			}
		}
		return erros;
	}

	private boolean validarCadastroArea(AreaConcentracaoMinterDinter area){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area.getDataInicio(), "Data de Início"+" ("+area.getNome()+")", lista);
		if (ValidatorUtil.isNotEmpty(area.getDataFim())){
			ValidatorUtil.validateCampoDate(area.getDataFim(), "Data de Fim"+" ("+area.getNome()+")", lista);
			ValidatorUtil.validaOrdemTemporalDatas(area.getDataInicio(), area.getDataFim(),false, "Data de Início e Fim"+" ("+area.getNome()+")", lista);
		}
		
		if (!lista.isEmpty()){
			addMensagemAviso("Alguma(s) área(s) de concentração apresenta(m) incosistência(s). Clique no botão 'Alterar' para realizar a correção necessária.");
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	private boolean validarCadastroLinha(LinhaPesquisaMinterDinter linha){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(linha.getDataInicio(), "Data de Início"+" ("+linha.getNome()+")", lista);
		if (ValidatorUtil.isNotEmpty(linha.getDataFim())){
			ValidatorUtil.validateCampoDate(linha.getDataFim(), "Data de Fim"+" ("+linha.getNome()+")", lista);
			ValidatorUtil.validaOrdemTemporalDatas(linha.getDataInicio(), linha.getDataFim(),false, "Data de Início e Fim"+" ("+linha.getNome()+")", lista);
		}
		
		if (!lista.isEmpty()){
			addMensagemAviso("Alguma(s) linha(s) de pesquisa apresenta(m) incosistência(s). Clique no botão 'Alterar' para realizar a correção necessária.");
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	@Override
	public String proximo() throws ArqException {
		
		boolean prosseguirCadastro = true;
		for (AreaConcentracaoMinterDinter area : areasConcentracaoMinterDinter) {
			if (area.isSelecionada() && !validarCadastroArea(area))
				prosseguirCadastro = false;
		}
		
		for (LinhaPesquisaMinterDinter linha : linhasPesquisaMinterDinter) {
			if (linha.isSelecionada() && !validarCadastroLinha(linha))
				prosseguirCadastro = false;
		}
		
		if (!prosseguirCadastro)
			return null;
			
		return super.proximo();
	}
	
	@Override
	public String cadastrar() throws ArqException{

		processador.cadastrar(projeto, areasConcentracaoMinterDinter, linhasPesquisaMinterDinter);
		
		return null;
	}
	
	public String preAlterarArea(AreaConcentracaoMinterDinter area){
		areaConcentracao = CloneUtil.clone(area);
		if (getUsuarioLogado() != null)
			return redirect(FORM_ALTERAR_AREA);
		else
			return redirect(FORM_PUBLICO_ALTERAR_AREA);
	}
	
	public String alterarArea(){
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(areaConcentracao.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(areaConcentracao.getDataInicio(), "Data de Início", lista);
		if (ValidatorUtil.isNotEmpty(areaConcentracao.getDataFim())){
			ValidatorUtil.validateCampoDate(areaConcentracao.getDataFim(), "Data de Fim", lista);
			ValidatorUtil.validaOrdemTemporalDatas(areaConcentracao.getDataInicio(), areaConcentracao.getDataFim(),false, "Data de Início e Fim", lista);
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		for (AreaConcentracaoMinterDinter area : areasConcentracaoMinterDinter){
			if (area.getIdAreaConcentracao() == areaConcentracao.getIdAreaConcentracao()){
				area.setNome(areaConcentracao.getNome());
				area.setDataInicio(areaConcentracao.getDataInicio());
				area.setDataFim(areaConcentracao.getDataFim());
				break;
			}
		}
		
		addMensagemInformacao("Área de Concentração alterada com sucesso.");
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public String preAlterarLinha(LinhaPesquisaMinterDinter linha){
		linhaPesquisa = CloneUtil.clone(linha);
		if (getUsuarioLogado() != null)
			return redirect(FORM_ALTERAR_LINHA);
		else
			return redirect(FORM_PUBLICO_ALTERAR_LINHA);
	}
	
	public String alterarLinha(){
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(linhaPesquisa.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(linhaPesquisa.getDataInicio(), "Data de Início", lista);
		if (ValidatorUtil.isNotEmpty(linhaPesquisa.getDataFim())){
			ValidatorUtil.validateCampoDate(linhaPesquisa.getDataFim(), "Data de Fim", lista);
			ValidatorUtil.validaOrdemTemporalDatas(linhaPesquisa.getDataInicio(), linhaPesquisa.getDataFim(),false, "Data de Início e Fim", lista);
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		for (LinhaPesquisaMinterDinter linha : linhasPesquisaMinterDinter){
			if (linha.getIdLinhaPesquisa() == linhaPesquisa.getIdLinhaPesquisa()){
				linha.setNome(linhaPesquisa.getNome());
				linha.setDataInicio(linhaPesquisa.getDataInicio());
				linha.setDataFim(linhaPesquisa.getDataFim());
				linha.setDescricao(linhaPesquisa.getDescricao());
				break;
			}
		}
		agruparAreasLinhas();
		
		addMensagemInformacao("Linha de Pesquisa alterada com sucesso.");
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}
	
	public String cancelarAlteracao(){
		areaConcentracao = new AreaConcentracaoMinterDinter();
		linhaPesquisa = new LinhaPesquisaMinterDinter();
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	public void visualizar(AreaConcentracaoMinterDinter area) throws DAOException{
		areaConcentracaoView = area;
	}

	public void visualizarLinha(LinhaPesquisaMinterDinter linha) throws DAOException{
		linhaView = linha;
	}
	
	public List<AreaConcentracaoMinterDinter> getAreasConcentracaoMinterDinter() {
		return areasConcentracaoMinterDinter;
	}

	public void setAreasConcentracaoMinterDinter(
			List<AreaConcentracaoMinterDinter> areasConcentracaoMinterDinter) {
		this.areasConcentracaoMinterDinter = areasConcentracaoMinterDinter;
	}

	public AreaConcentracaoMinterDinter getAreaConcentracaoView() {
		return areaConcentracaoView;
	}

	public void setAreaConcentracaoView(
			AreaConcentracaoMinterDinter areaConcentracaoView) {
		this.areaConcentracaoView = areaConcentracaoView;
	}

	public List<Long> getIdsPossuiVinculo() {
		return idsPossuiVinculo;
	}

	public void setIdsPossuiVinculo(List<Long> idsPossuiVinculo) {
		this.idsPossuiVinculo = idsPossuiVinculo;
	}

	public Map<Long, List<LinhaPesquisaMinterDinter>> getAreasLinhasPesquisa() {
		return areasLinhasPesquisa;
	}

	public void setAreasLinhasPesquisa(
			Map<Long, List<LinhaPesquisaMinterDinter>> areasLinhasPesquisa) {
		this.areasLinhasPesquisa = areasLinhasPesquisa;
	}

	public List<LinhaPesquisaMinterDinter> getLinhasPesquisaMinterDinter() {
		return linhasPesquisaMinterDinter;
	}

	public void setLinhasPesquisaMinterDinter(
			List<LinhaPesquisaMinterDinter> linhasPesquisaMinterDinter) {
		this.linhasPesquisaMinterDinter = linhasPesquisaMinterDinter;
	}

	public LinhaPesquisaMinterDinter getLinhaView() {
		return linhaView;
	}

	public void setLinhaView(LinhaPesquisaMinterDinter linhaView) {
		this.linhaView = linhaView;
	}

	public AreaConcentracaoMinterDinter getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(AreaConcentracaoMinterDinter areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public LinhaPesquisaMinterDinter getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(LinhaPesquisaMinterDinter linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}
	
}
