package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.relatoriopautactc.dao.RelatorioPautaCTCDao;
import br.gov.capes.sucupira.pcn.relatoriopautactc.dto.FiltroRelatorioPautaCTCDTO;
import br.gov.capes.sucupira.pcn.relatoriopautactc.dto.RegistroRelatorioPautaCTCDTO;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.AgrupadoresCamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador.CamposRelatorioPautaCTCEnum;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * 
 * Responsável por gerenciar o caso de uso para geração de relatório das reuniões do CTC-ES
 *
 */
@Named
@SucupiraScoped
public class RelatorioPautaCTCMBean extends AbstractSucupiraMBean {

	private static final long serialVersionUID = -4871073661704288844L;

	private static final String TRANSACAO = "cursosNovos_relatorioPautaCTC_relatorio";
	
	private static final String CONSULTA = "/avaliacao/pautaCtc/consultaPautaCtc";
	
	private FiltroRelatorioPautaCTCDTO filtro;
	
	private List<TipoSituacaoProposta> tiposSituacoes;
	
	private Collection<AreaAvaliacao> areas;
	
	protected ListaMensagens erros;
	
	public RelatorioPautaCTCMBean() {

	}
	
	public String iniciarConsulta(){
		checkTransacao(TRANSACAO);
		return CONSULTA;
	}
	
	public String consultar() throws IOException, DAOException, ConfiguracaoAmbienteException, SQLException{
		checkTransacao(TRANSACAO);

		if(!isFiltrosDePesquisaValidos()){
			return CONSULTA;
		} else {
			return gerarXLS();
		}
	}
	
	private String gerarXLS() throws IOException, DAOException, ConfiguracaoAmbienteException, SQLException {
		getFiltro().getAgrupadoresSelecionados().add(AgrupadoresCamposRelatorioPautaCTCEnum.DADOS_PROPOSTA);
		
		List<RegistroRelatorioPautaCTCDTO> registros = getDao(RelatorioPautaCTCDao.class).consultarRelatorioDePautaCTC(getFiltro());
		List<String[]> linhas = gerarLinhasDeRelatorioGeralDePropostas(getFiltro(), registros);
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	private List<String[]> gerarLinhasDeRelatorioGeralDePropostas(FiltroRelatorioPautaCTCDTO filtro, List<RegistroRelatorioPautaCTCDTO> registros) {
		List<String[]> linhas = new ArrayList<>();
		linhas.add(montarCabecalhoDeRelatorioGeralDePropostas(filtro));
		linhas.addAll(montarLinhasDeRegistrosDeRelatorioGeralDePropostas(registros, filtro));
		return linhas;
	}

	private List<String[]> montarLinhasDeRegistrosDeRelatorioGeralDePropostas(List<RegistroRelatorioPautaCTCDTO> registros, FiltroRelatorioPautaCTCDTO filtro) {
		List<CamposRelatorioPautaCTCEnum> campos = filtro.getColunasUtilizadasParaRelatorio();
		List<String[]> linhas = new ArrayList<>();
		List<String> celulas = null;
		
		Long count = 1L;
		for (RegistroRelatorioPautaCTCDTO registro : registros) {
			registro.setSequencial(count++);
			celulas = new ArrayList<>();
			for (CamposRelatorioPautaCTCEnum campo : campos) {
				try {
					Method get = ReflectionUtil.getMethod(registro.getClass(), "get" + campo.getCampoDTO().substring(0, 1).toUpperCase() + campo.getCampoDTO().substring(1));
					Object valor = get.invoke(registro);
					celulas.add(valor == null ? "-" : valor.toString());
				} catch (Exception e) {
					e.printStackTrace();
					throw new RuntimeException(e);
				}
			}	
			linhas.add(celulas.toArray(new String[celulas.size()]));
		}
		return linhas;
	}

	private String[] montarCabecalhoDeRelatorioGeralDePropostas(FiltroRelatorioPautaCTCDTO filtro) {
		List<CamposRelatorioPautaCTCEnum> campos = filtro.getColunasUtilizadasParaRelatorio();
		List<String> titulos = new ArrayList<>();
		for (CamposRelatorioPautaCTCEnum campo : campos) {
			titulos.add(campo.getNomeColuna());
		}
		return titulos.toArray(new String[titulos.size()]); 
	}
	
	private boolean isFiltrosDePesquisaValidos(){
		ListaMensagens linhaErro = new ListaMensagens();
		
		if(getFiltro().isCheckNumeroAno()) {
			if(ValidatorUtil.isEmpty(getFiltro().getNumero()) && ValidatorUtil.isEmpty(getFiltro().getAno())){
				linhaErro.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número ou Ano");
			}
		}

		if(getFiltro().isCheckIes()){
			ValidatorUtil.validateRequiredFiltroBusca(getFiltro().getIes(), "Instituição de Ensino", linhaErro);
		}

		if(getFiltro().isCheckPrograma()){
			ValidatorUtil.validateRequiredFiltroBusca(getFiltro().getPrograma(), "Programa", linhaErro);
		}

		if(getFiltro().isCheckModalidade()){
			ValidatorUtil.validateRequiredFiltroBusca(getFiltro().getModalidade(), "Modalidade", linhaErro);
		}
		
		if(getFiltro().isCheckModalidadeEnsino()){
			ValidatorUtil.validateRequiredFiltroBusca(getFiltro().getModalidadeEnsino(), "Modalidade de Ensino", linhaErro);
		}

		if(getFiltro().isCheckCalendario()){
			ValidatorUtil.validateRequiredFiltroBuscaAdd(getFiltro().getCalendarioAdicionados(), "Calendário", linhaErro);
		}

		if(getFiltro().isCheckSituacao()){
			ValidatorUtil.validateRequiredFiltroBuscaAdd(getFiltro().getSituacoesAdicionadas(), "Situação", linhaErro);
		}

		if(getFiltro().isCheckAreaAvaliacao()){
			ValidatorUtil.validateRequiredFiltroBuscaAdd(getFiltro().getAreaAdicionadas(), "Área de Avaliação", linhaErro);
		}

		if(getFiltro().isCheckPeriodo()){
			if(ValidatorUtil.validateCampoDate(getFiltro().getDataInicial(), "Data Inicial", linhaErro) && ValidatorUtil.validateCampoDate(getFiltro().getDataFinal(), "Data Final", linhaErro)){
				ValidatorUtil.validaDatasNoPeriodoInformado(getFiltro().getDataInicial(), getFiltro().getDataFinal(), "Período da Solicitação", linhaErro);
				ValidatorUtil.validaOrdemTemporalDatas(getFiltro().getDataInicial(), getFiltro().getDataFinal(), true, "Período da Solicitação", linhaErro);
			}
		}

		addMensagens(linhaErro);
		
		erros = linhaErro;
		return erros.isEmpty();
	}
	
	public void addCalendario(AjaxBehaviorEvent e){
		
		if(ValidatorUtil.isEmpty(getFiltro().getCalendario())){
			addMensagemErroAjax("Selecione um Calendário para Adicioná-lo.", e.getComponent().getClientId());
			return;
		}
		
		if(getFiltro().getCalendarioAdicionados().contains(getFiltro().getCalendario())){
			addMensagemErroAjax("Este calendário já foi adicionado.", e.getComponent().getClientId());
			return;
		} else {
			getFiltro().getCalendarioAdicionados().add(getDao(CalendarioCursosNovosDao.class).findByCalendario(getFiltro().getCalendario().getId()));
			getFiltro().setCalendario(null);
			getFiltro().setCheckCalendario(true);
		} 
	}
	
	public void removerCalendario(CalendarioCursosNovos cal){
		if (getFiltro().getCalendarioAdicionados().contains(cal)){
			getFiltro().getCalendarioAdicionados().remove(cal);
		}
	}
	
	public void addSituacao(AjaxBehaviorEvent e) throws DAOException{
		
		if(ValidatorUtil.isEmpty(getFiltro().getSituacao())){
			addMensagemErroAjax("Selecione uma Situação para Adicioná-la.", e.getComponent().getClientId());
			return;
		}
		
		if(getFiltro().getSituacoesAdicionadas().contains(getFiltro().getSituacao())){
			addMensagemErroAjax("Esta Situação já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			getFiltro().getSituacoesAdicionadas().add(getGenericDao().findByPrimaryKey(getFiltro().getSituacao()));
			getFiltro().setSituacao(null);
			getFiltro().setCheckSituacao(true);
		} 
	}
	
	public void removerSituacao(TipoSituacaoProposta tipo) throws Exception{
		if (getFiltro().getSituacoesAdicionadas().contains(tipo)){
			getFiltro().getSituacoesAdicionadas().remove(tipo);
		}
	}
	
	public void addArea(AjaxBehaviorEvent e){
		
		if(ValidatorUtil.isEmpty(getFiltro().getAreaAvaliacao())){
			addMensagemErroAjax("Selecione uma Área de Avaliação para Adicioná-la.", e.getComponent().getClientId());
			return;
		}
		
		if(getFiltro().getAreaAdicionadas().contains(getFiltro().getAreaAvaliacao())){
			addMensagemErroAjax("Esta área de avaliação já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			getFiltro().getAreaAdicionadas().add(getDao(AreaAvaliacaoDao.class).findProjetadoById(getFiltro().getAreaAvaliacao().getId()));
			getFiltro().setAreaAvaliacao(null);
			getFiltro().setCheckAreaAvaliacao(true);
		} 
	}
	
	public void removerArea(AreaAvaliacao area){
		if (getFiltro().getAreaAdicionadas().contains(area)){
			getFiltro().getAreaAdicionadas().remove(area);
		}
	}

	public FiltroRelatorioPautaCTCDTO getFiltro() {
		if (filtro == null) {
			filtro = new FiltroRelatorioPautaCTCDTO();
		}
		return filtro;
	}

	public void setFiltro(FiltroRelatorioPautaCTCDTO filtro) {
		this.filtro = filtro;
	}
	
	public Collection<SelectItem> getEtapas() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findGeral(null, null, null, null, 
				null, null, null, null), "id", "nmEtapaAvaliacao");
	}
	
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	public Collection<SelectItem> getModalidadesEnsino() throws Exception {
		return toSelectItens(getGenericDao().findAll(ModalidadeEnsino.class, "nome", "ASC"), "id", "nome");
	}
	
	public Collection<SelectItem> getCalendarios() throws Exception {
		return toSelectItens(getDao(CalendarioCursosNovosDao.class).findGeral(null,0,null,null,null), "id", "denominacao");
	}
	
	public Collection<SelectItem> getSituacoes() throws DAOException {
		List<TipoSituacaoProposta> selectSituacao = null;
		
		if((getUsuarioLogado().coordenadorArea() && getModuloObjAtual().isPortalCoordenadorArea())) {
			tiposSituacoes = getGenericDao().findAll(TipoSituacaoProposta.class, "nome", "ASC");
			tiposSituacoes.removeAll(TipoSituacaoProposta.getSituacoesNaoEncaminhadas());
		}
				
		if (ValidatorUtil.isNotEmpty(tiposSituacoes)) {
			selectSituacao = new ArrayList<TipoSituacaoProposta>(tiposSituacoes);
		}  else {
			selectSituacao = getGenericDao().findAll(TipoSituacaoProposta.class, "nome", "ASC");
		}
		
		selectSituacao.removeAll(getFiltro().getSituacoesAdicionadas());
		
		return toSelectItens(selectSituacao, "id", "nome");
	}
	
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		List<AreaAvaliacao> selectArea = null;
		
		if (ValidatorUtil.isNotEmpty(areas))
			selectArea = CollectionUtil.toList(areas);
		else 
			selectArea = getDao(AreaAvaliacaoDao.class).findAllAtivos();
		
		
		selectArea.removeAll(getFiltro().getAreaAdicionadas());
		
		return toSelectItens(selectArea, "id", "nome");
	}
	
}
