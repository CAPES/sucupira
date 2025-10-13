package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.relatorios.dao.RelatorioSintetizadoMinterDinterTFSDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.FiltroRelatorioSintetizadoMinterDinterTFSDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RegistroRelatorioSintetizadoMinterDinterTFSDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * MBean responsável por gerar o relatório sintetizado de programas Minter/Dinter/Turma fora de sede 
 * 
 * @author Cayo Prado 
 */
@SucupiraScoped
public class RelatorioSintetizadoMinterDinterTFSMBean extends AbstractSucupiraMBean {

	private static final long serialVersionUID = 3420863725967057010L;
	
	public final static String OPERACAO_CONSULTA = "sucupira_relatorioSintetizadoMinter_gerenciar";
	
	public final static String FORMULARIO_CONSULTA = "/coleta_online/relatorios/relatorioSintetizadoMinterDinterTFS/formularioConsulta";
	
	@Inject
	private RelatorioSintetizadoMinterDinterTFSDao relatorioDao;
	
	private FiltroRelatorioSintetizadoMinterDinterTFSDTO filtro;
	
	private List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> registros;
	
	@PostConstruct
	public String carregarFormularioDeConsulta() {
		checkTransacao(OPERACAO_CONSULTA);
		return FORMULARIO_CONSULTA;
	}
	
	public String gerarRelatorioXLS() throws SQLException, IOException {
		checkTransacao(OPERACAO_CONSULTA);
		if (isFiltrosDePesquisaValidos()) {
			setRegistros(relatorioDao.findDadosRelatorioSintetizadoMinterDinterTFS(getFiltro()));
			
			if (getRegistros().isEmpty()) {
				addMensagemAviso("Não foram encontrados dados para o relatório.");
			} else {
				gerarXLS(getRegistros());
			}
		}
		return null;
	}
	
	private void gerarXLS(List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> registros) throws IOException {
		List<String[]> linhas = new ArrayList<>();
		
		linhas.add(RegistroRelatorioSintetizadoMinterDinterTFSDTO.getCabecalhoRelatorio());
		for (RegistroRelatorioSintetizadoMinterDinterTFSDTO registro : registros) {
				linhas.add(registro.getLinhaParaRelatorio());
		}
		
		SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	private boolean isFiltrosDePesquisaValidos() {
		ListaMensagens lista = new ListaMensagens();
		
		addMensagemObrigatoriedade(lista, getFiltro().getCheckTipoProjeto(), getFiltro().getIdTipoProjeto(), "Tipo do Projeto");
		addMensagemObrigatoriedade(lista, getFiltro().getCheckIESPromotora(), getFiltro().getIdIESPromotora(), "Instituição de Ensino Promotora");
		addMensagemObrigatoriedade(lista, getFiltro().getCheckPrograma(), getFiltro().getNomePrograma(), "Programa");
		addMensagemObrigatoriedade(lista, getFiltro().getCheckIESReceptora(), getFiltro().getIdIESReceptora(), "Instituição de Ensino Receptora");
		addMensagemObrigatoriedade(lista, getFiltro().getCheckAreaAvaliacao(), getFiltro().getIdAreaAvaliacao(), "Área de Avaliação");
		addMensagemObrigatoriedadePeriodo(lista, getFiltro().getPeriodoVigenciaInicial(), getFiltro().getPeriodoVigenciaFinal(), "Período de Vigência");
		
		addMensagens(lista);
		return lista.isEmpty();
	}

	private void addMensagemObrigatoriedadePeriodo(ListaMensagens lista, Date periodoInicial, Date periodoFinal, String label) {
		if(getFiltro().getCheckPeriodo()){
			ValidatorUtil.validaDatasNoPeriodoInformado(periodoInicial, periodoFinal, label, lista);
			ValidatorUtil.validaOrdemTemporalDatas(periodoInicial, periodoFinal, true, label, lista);
		}
	}

	private void addMensagemObrigatoriedade(ListaMensagens lista, Boolean check, Object campo, String label) {
		if(check){
			ValidatorUtil.validateRequiredFiltroBusca(campo, label, lista);
		}
	}
	
	/* GETTERS & SETTERS */

	public FiltroRelatorioSintetizadoMinterDinterTFSDTO getFiltro() {
		if (filtro == null) {
			filtro = new FiltroRelatorioSintetizadoMinterDinterTFSDTO();
		}
		return filtro;
	}

	public void setFiltro(FiltroRelatorioSintetizadoMinterDinterTFSDTO filtro) {
		this.filtro = filtro;
	}

	public List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> getRegistros() {
		if (registros == null) {
			registros = new ArrayList<RegistroRelatorioSintetizadoMinterDinterTFSDTO>();
		}
		return registros;
	}

	public void setRegistros(List<RegistroRelatorioSintetizadoMinterDinterTFSDTO> registros) {
		this.registros = registros;
	}
	
	public List<SelectItem> getTiposProjeto() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}

	public Boolean getIsCoordenadorDeAreaOuAdjunto() {
		return getModuloObjAtual().isPortalCoordenadorArea() && getUsuarioLogado().coordenadorArea();
	}

}
