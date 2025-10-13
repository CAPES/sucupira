package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;


/**
 * Responsável pelas consultas públicas de Coordenadores de Programa
 * 
 * @author Rafael Amorim
 *
 */

@Named
@ViewScoped
public class CoordenadorProgramaPublicoMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica{

	private static final String LISTA = "/public/consultas/coleta/coordenadorPrograma/listaCoordenadorPrograma";
	
	private boolean checkCoordenador;
	
	/** Indica o coordenador de programa */
	private CoordenadorPrograma coordenador;
	
	/** Indica o nome de coordenador de programa para a consulta */
	private String nomeCoordenadorConsulta;
	
	/** Indica uma lista de coordenador de programas */
	private List<HashMap<String, Object>> coordenadoresPrograma;
	
	/** Indica o coordenador de programa visualizado */
	private HashMap<String, Object> coordenadorVisualizado;
	
	/** Indica os telefones associado a Instituição de Ensino */
	private List<HashMap<String, Object>> telefones;
	
	/** Indica o CEP formatado */
	private String cepFormatado;
	
	/**Indica o email do programa*/
	private String emailPrograma;
	/**
	 * Construtor padrão
	 */
	public CoordenadorProgramaPublicoMBean() throws Exception{
		reset();
		setExibeAno(false);
	}

	@Override
	public String entrarConsultaPublica() throws Exception {
		reset();
		return LISTA;
	}

	@Override
	public void reset() throws Exception{
		coordenador = new CoordenadorPrograma();
		coordenadoresPrograma = new ArrayList<HashMap<String, Object>>();
		checkCoordenador = false;
		nomeCoordenadorConsulta = "";
		cepFormatado = "";
		coordenadorVisualizado = new HashMap<String, Object>();
		telefones = new ArrayList<HashMap<String, Object>>();
		
		resetCamposBase();
		setExibeAno(false);
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
		
	}

	@Override
	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if (checkCoordenador)
			ValidatorUtil.validateRequired(coordenador.getNome(), "Coordenador", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws IOException, SQLException{
		coordenadoresPrograma = getDao(CoordenadorProgramaDao.class).consultaPUBLICO(instituicaoEnsino.getId(), programa.getId(), nomeCoordenadorConsulta, getPaginacao());
	}

	@Override
	public String consultar() throws Exception {
		
		if (!validate())
			return null;
		
		nomeCoordenadorConsulta = "";
		
		
		if (checkCoordenador)
			nomeCoordenadorConsulta = coordenador.getNome();
		
		carregarDadosListagem();
		
		if(coordenadoresPrograma.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTA;
	}

	@Override
	public String visualizar() throws Exception {
		long idCoordenadorPrograma = getParameterLong("idCoordenadorPrograma");
		long idPrograma = getParameterLong("idPrograma");
		long idIes = getParameterLong("idIes");
		long idEmail = getParameterLong("idEmail");
		long idRelProgIes = getParameterLong("idRelProgIes");
		
		
		coordenadorVisualizado = new HashMap<String, Object>();
		telefones = new ArrayList<HashMap<String, Object>>();
		
		coordenadorVisualizado = getDao(CoordenadorProgramaDao.class).findCoordenadorProgramaPUBLICO(idCoordenadorPrograma, idPrograma, idIes, idEmail, idRelProgIes);
		if(ValidatorUtil.isEmpty(coordenadorVisualizado))
			throw new ContentNotFoundException("Coordenador não encontrado");
		
		emailPrograma =  getDao(CoordenadorProgramaDao.class).findEmailProgramaPUBLICO(idPrograma, idIes);
		telefones = getDao(CoordenadorProgramaDao.class).findTelefonesPUBLICO(idPrograma,idIes);
		
		cepFormatado = (String) coordenadorVisualizado.get("cep");
		if (cepFormatado != null && cepFormatado.length() == 8)
			cepFormatado = cepFormatado.substring(0, 5) + "-" + cepFormatado.substring(5, 8);
		
		return null;
	}

	public boolean isCheckCoordenador() {
		return checkCoordenador;
	}

	public void setCheckCoordenador(boolean checkCoordenador) {
		this.checkCoordenador = checkCoordenador;
	}

	public CoordenadorPrograma getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(CoordenadorPrograma coordenador) {
		this.coordenador = coordenador;
	}

	public List<HashMap<String, Object>> getCoordenadoresPrograma() {
		return coordenadoresPrograma;
	}

	public void setCoordenadoresPrograma(
			List<HashMap<String, Object>> coordenadoresPrograma) {
		this.coordenadoresPrograma = coordenadoresPrograma;
	}


	public HashMap<String, Object> getCoordenadorVisualizado() {
		return coordenadorVisualizado;
	}

	public void setCoordenadorVisualizado(
			HashMap<String, Object> coordenadorVisualizado) {
		this.coordenadorVisualizado = coordenadorVisualizado;
	}

	public List<HashMap<String, Object>> getTelefones() {
		return telefones;
	}

	public void setTelefones(List<HashMap<String, Object>> telefones) {
		this.telefones = telefones;
	}

	public String getCepFormatado() {
		return cepFormatado;
	}

	public void setCepFormatado(String cepFormatado) {
		this.cepFormatado = cepFormatado;
	}

	public String getEmailPrograma() {
		return emailPrograma;
	}

	public void setEmailPrograma(String emailPrograma) {
		this.emailPrograma = emailPrograma;
	}

	
	
	
}
