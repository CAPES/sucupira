package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.TipoAreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;

/**
 * Responsável pela consulta pública de Área de Conhecimento
 * 
 * @author Rafael Amorim
 *
 */

@Named
@ViewScoped
public class AreaConhecimentoPublicaMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica{

	/** Página da consulta pública de Área de Conhecimento */
	public static final String LISTA = "/public/consultas/coleta/areaConhecimento/listaAreaConhecimento";
	
	/**Página mostrar apenas a árvore das áreas*/
	public static final String LISTAARVORE ="/public/consultas/coleta/areaConhecimento/listaAreaAvalicaoOuConhecimento";
	
	/** Indica as áreas de conhecimento */
	private List<HashMap<String, Object>> areas;
	
	private boolean checkNomeArea;
	
	private boolean checkAbrangencia;
	
	/** Indica o nome da área de conhecimento */
	private String nomeArea;
	
	/** Indica o nome da área de conhecimento para a consulta */
	private String nomeAreaConsulta;
	
	/** Indica uma abragência */
	private long abrangencia;
	
	/** Indica a abragência para a consulta */
	private long abrangenciaConsulta;
	
	/**
	 * Construtor padrão
	 */
	public AreaConhecimentoPublicaMBean() {
		reset();
	}

	@Override
	public String entrarConsultaPublica() throws Exception {
		reset();
		return LISTAARVORE;
	}

	@Override
	public void reset() {
		
		checkNomeArea = false;
		checkAbrangencia = false;
		nomeArea = "";
		nomeAreaConsulta = "";
		abrangencia = 0;
		abrangenciaConsulta = 0;
		
		areas = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAARVORE);
	}

	@Override
	public boolean validate() {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNomeArea)
			ValidatorUtil.validateRequiredFiltroBusca(nomeArea, "Área de Conhecimento", lista);
		
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	@Override
	public String consultar() throws Exception {
		
		if (!validate())
			return null;
		
		nomeAreaConsulta = "";
		
		if (checkNomeArea)
			nomeAreaConsulta = nomeArea;
		
		if (checkAbrangencia)
			abrangenciaConsulta = abrangencia;
			
		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(areas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(getPaginacao() == null)
			setPaginacao(new PaginacaoListagem(1));
		
		return LISTA;
	}
	
	@Override
	public String cancelar(){
		finalizarOperacao();
		return CONSULTAS;
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem(){
		
		areas = getDao(AreaConhecimentoDao.class).consultaPublica(nomeAreaConsulta, abrangenciaConsulta, getPaginacao());
		nomeAreaConsulta = "";
		abrangenciaConsulta = 0;
		
	}

	@Override
	public String visualizar() {
		// TODO Auto-generated method stub
		return null;
	}

	public List<HashMap<String, Object>> getAreas() {
		return areas;
	}

	public void setAreas(List<HashMap<String, Object>> areas) {
		this.areas = areas;
	}

	public boolean isCheckNomeArea() {
		return checkNomeArea;
	}

	public void setCheckNomeArea(boolean checkNomeArea) {
		this.checkNomeArea = checkNomeArea;
	}

	public String getNomeArea() {
		return nomeArea;
	}

	public void setNomeArea(String nomeArea) {
		this.nomeArea = nomeArea;
	}

	public String getNomeAreaConsulta() {
		return nomeAreaConsulta;
	}

	public void setNomeAreaConsulta(String nomeAreaConsulta) {
		this.nomeAreaConsulta = nomeAreaConsulta;
	}

	public boolean isCheckAbrangencia() {
		return checkAbrangencia;
	}

	public void setCheckAbrangencia(boolean checkAbrangencia) {
		this.checkAbrangencia = checkAbrangencia;
	}
	
	public long getAbrangencia() {
		return abrangencia;
	}

	public void setAbrangencia(long abrangencia) {
		this.abrangencia = abrangencia;
	}

	public List<SelectItem> getComboAbrangencia() throws DAOException, ConfiguracaoAmbienteException, Exception{
		return toSelectItens(getDao(TipoAreaConhecimentoDao.class).getAll(TipoAreaConhecimento.class), "id", "denominacao");
	}
	

}
