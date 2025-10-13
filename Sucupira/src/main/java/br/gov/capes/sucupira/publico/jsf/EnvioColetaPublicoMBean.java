package br.gov.capes.sucupira.publico.jsf;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;

/**
 * Bean criado para a consulta pública de Envio Coleta
 * 
 * @author Rafael Amorim
 *
 */
@Named
@ViewScoped
public class EnvioColetaPublicoMBean extends BaseConsultaPublicaMBean<AddPrograma> {

	private static final String LISTA = "/public/consultas/coleta/envioColeta/dadosFotoEnvioColeta";
	
	@Inject
	private AddProgramaDao addProgramaDao;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/**
	 * Construtor padrão
	 */
	public EnvioColetaPublicoMBean() throws Exception{
		reset();
	}

	public void reset() throws Exception{
		resetCamposBase();
		setExibeCalendario(true);
		setExibeAno(false);
	}

	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		validateCamposBase(lista);
		
		addMensagens(lista);
		return lista.isEmpty();
	}
	
	
	public void atualizarProgramas(AjaxBehaviorEvent a) throws Exception {
		executarConsultaProgramas(false);
	}
	
	
	/**
	 * Método responsável por recuperar os filtros inseridos na tela inicial do portal público através de sessão
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	public void recuperaFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			ano = filtroConsulta.recuperaAno();
			calendario.setId(getDao(CalendarioColetaDadosDao.class).findIdByAnoBase(ano));
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(calendario) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}

	public String consultar() throws Exception {
		
		if (!validate())
			return null;
		
		calendario = getGenericDao().findByPrimaryKey(calendario);
		
		objView = addProgramaDao.findByProgramaCalendarioPUBLICO(getPrograma().getId(), calendario.getId());
		
		if(objView == null){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTA;
	}

	public String visualizar() throws Exception {
		return null;
	}
	
	/**
	 * Retorna se existe um envio baseado na consulta
	 * @return
	 */
	public boolean isExisteEnvio(){
		return objView != null && objView.getId() > 0; 
	}
	
	public void preencherComboCalendario() throws Exception{
		calendarios = toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeralAPartir2013(), "id", "denominacao");
	}

}
