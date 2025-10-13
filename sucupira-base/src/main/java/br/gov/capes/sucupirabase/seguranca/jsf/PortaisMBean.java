package br.gov.capes.sucupirabase.seguranca.jsf;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_mbean.facade.FacadeFabricaMBean;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorPortaria;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
/**
 * MBean responsável por centralizar as ações referente aos portais do Sucupira
 * 
 * @author Mário Melo
 *
 */
@Named
@SessionScoped
public class PortaisMBean extends AbstractSucupiraMBean{
	
	public static final String INDEX = "/portais/menu_portal";
	
	@EJB
	private IProcessadorPortaria processadorPortaria;
	
	/** Responsável pelas consultas referente ao portal coleta */
	@Inject
	private PortalColetaOnlineMBean portalColeta;
	
	private HttpServletRequest request;
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão de Programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoPpg() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_PPG);
	}
	
	/**
	 * Método responsável por realizar a entrada no Coleta Online
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarColetaOnline() throws Exception{
		setAbaPadrao();
		
		return setModuloAtual(Modulo.COLETA_ONLINE);
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão de Planejamento de Avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoPlanejamento() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_PLANEJAMENTO);
	}
	
	/**
	 * Método reponsável por realizar a entrada no Portal do Coordenador de Programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public String entrarPortalCoordenador() throws DAOException, ConfiguracaoAmbienteException, NegocioException{
		setAbaPadrao();
		
		portalColeta.reset();
		portalColeta.setDadosInUsuarioLogado();
		
		if(getInfoUsuario().getAcesso().isCoordenadorPrograma()) {
			String alerta = processadorPortaria.verificarPortariaInicioCurso();
			if(ValidatorUtil.isNotEmpty(alerta))
				addMensagemAviso(alerta);
		}
		
		portalColeta.validatePermissaoColeta();
		
		if(FacadeFabricaMBean.getFabricaOnline().getEnquenteColetaMBean().exibirEnqueteCoordenador())
			return FacadeFabricaMBean.getFabricaOnline().getEnquenteColetaMBean().iniciarEnquete();
		
		return setModuloAtual(Modulo.PORTAL_COORDENADOR_PPG);
	}
	
	@Override
	public String setModuloAtual(long idModulo) {
		
		if(getCurrentSession() == null){
			Modulo moduloAtual = Modulo.getModulo(idModulo);

			if(moduloAtual != null){
				request.getSession().setAttribute("moduloAtual", moduloAtual);
				return moduloAtual.getPagina();
			}

			throw new ConfiguracaoAmbienteException("Não existe nenhum módulo com o identificador igual a "+idModulo);
		}else{
			return super.setModuloAtual(idModulo);
		}
		
	}
	
	/**
	 * Método reponsável por realizar a entrada no Portal do Coordenador de Agência Fomento
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPortalCoordenadorAgenciaFomento() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_COORDENADOR_AGENCIA_FOMENTO);
	}
	
	/**
	 * Método responsável por realizar a entrada no Portal Coordenador de Área
	 * 
	 * @return
	 * @throws Exception
	 */	
	public String entrarPortalCoordenadorArea() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_COORDENADOR_AREA);
	}
	
	/**
	 * Método responsável por realizar a entrada no Portal da Instituição de Ensino
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPortalIes() throws Exception{
		setAbaPadrao();
		
		portalColeta.reset();
		portalColeta.setDadosProReitorInUsuarioLogado();
		portalColeta.validatePermissaoColeta();
		
		return setModuloAtual(Modulo.PORTAL_PRO_REITOR);
	}
	
	/**
	 * Método responsável por realizar a entrada no Portal Gestor da Capes
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPortalGestorCAPES() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_GESTOR_CAPES);
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão de Cursos Novos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoCursosNovos() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_CURSOS_NOVOS);
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo de Gestão Qualis.
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoQualis() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_QUALIS);
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão Minter/Dinter
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoMinterDinter() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_MINTER_DINTER);
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão Gerente DTI
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoGerenteDTI() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_GERENTE_DTI);
	}
	
	/**
	 * Responsável por realizar a entrada no módulo de Indicadores.
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarModuloIndicadores() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.MODULO_INDICADORES);
	}
	
	/**
	 * Responsável por realizar a entrada no módulo de Integração Ies.
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarModuloIntegracaoIes() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.MODULO_INTEGRACAO_IES);
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão
	 * Avaliação de Programas
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoAvaliacaoProgramas() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.AVALIACAO_PROGRAMAS);
	}
	
	/**
	 * Método responsável por realizar a entrada Portal do Consultor
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPortalConsultor() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_CONSULTOR);
	}
	
	/**
	 * Método responsável por realizar a entrada no Portal CTC
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPortalCTC() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_CTC);
	}
	
	/**
	 * Método responsável por realizar a entrada no Painel de Módulos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPainelModulos() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_MODULOS);
	}
	
	/**
	 * Método responsável pra entrar no módulo Administração
	 * 
	 * @return
	 */
	public String entrarAdministracao(){
		setAbaPadrao();
		return setModuloAtual(Modulo.ADMINISTRACAO);
	}
	
	public String entrarEleicao(){
		setAbaPadrao();
		return setModuloAtual(Modulo.ELEICAO);
	}
	
	public String entrarPortalSociedades(){
		setAbaPadrao();
		return setModuloAtual(Modulo.PORTAL_SOCIEDADES);
	}
	
	private void setAbaPadrao(){
		if(getCurrentSession() == null){
			request.getSession().setAttribute("aba", "aba1");
		}else
			getCurrentSession().setAttribute("aba", "aba1");
	}

	public void setRequest(HttpServletRequest request) {
		this.request = request;
	}	
	
	public boolean isPortalModulosAtualmente(){
		if(getModuloObjAtual() == null){
			setModuloAtual(Modulo.PORTAL_MODULOS);
		}
		return getModuloObjAtual().isPortalModulos();
	}
	
	/**
	 * Método responsável por realizar a entrada no módulo Gestão
	 * de Recursos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarGestaoRecursos() throws Exception{
		setAbaPadrao();
		return setModuloAtual(Modulo.GESTAO_RECURSOS);
	}

	public boolean isCoordenadorArea() {
		if (getInfoUsuario().getAcesso().isCoordenadorArea() || getInfoUsuario().getAcesso().isCoordenadorAreaAdjunto() || getInfoUsuario().getAcesso().isCoordenadorAreaAdjuntoProfissional())
			return true;
		return false;
	}
}
