package br.gov.capes.sucupirabase.jsf;

import javax.faces.application.ProjectStage;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.acesso.DadosAcesso;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public abstract class AbstractSucupiraMBean extends AbstractMBean{
	
	public String setModuloAtual(long idModulo){
		Modulo moduloAtual = Modulo.getModulo(idModulo);

		if(moduloAtual != null){
			getCurrentSession().setAttribute("moduloAtual", moduloAtual);
			return moduloAtual.getPagina();
		}

		throw new ConfiguracaoAmbienteException("Não existe nenhum módulo com o identificador igual a "+idModulo);
	}

	public long getModuloAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		if(moduloAtual != null){
			return moduloAtual.getId();
		}

		return 0;
	}

	public Modulo getModuloObjAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		return moduloAtual;
	}

	public String getPaginaModuloAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		if(moduloAtual != null){
			return moduloAtual.getPagina();
		}

		return null;
	}

	public boolean isModuloGestaoPPG(){
		return getModuloAtual() == Modulo.GESTAO_PPG;
	}
	
	public boolean isModuloCoordenadorPrograma(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_PPG;
	}
	
	public boolean isModuloProReitor(){
		return getModuloAtual() == Modulo.PORTAL_PRO_REITOR;
	}
	
	public boolean isModuloColetaOnline(){
		return getModuloAtual() == Modulo.COLETA_ONLINE;
	}
	
	public boolean isModuloGestaoCursosNovos(){
		return getModuloAtual() == Modulo.GESTAO_CURSOS_NOVOS;
	}
	
	public boolean isModuloGestaoMinterDinter(){
		return getModuloAtual() == Modulo.GESTAO_MINTER_DINTER;
	}
	
	public boolean isModuloConsultor(){
		return getModuloAtual() == Modulo.PORTAL_CONSULTOR;
	}
	
	public boolean isModuloCoordenadorArea(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public InfoUsuarioBean getInfoUsuario(){
		return BeanUtil.getBean(InfoUsuarioBean.class);
	}

	public UsuarioSucupira getUsuarioLogado(){
		return getInfoUsuario().getUsuario();
	}
	
	public UsuarioSucupira getUsuarioPublico(){
		return getInfoUsuario().getUsuarioPublico();
	}
	
	public boolean existeUsuarioPublicoLogado(){
		return getInfoUsuario().existeUsuarioPublicoLogado();
	}
	
	/**
	 * Método responsável por cancelar uma operação
	 * 
	 * @return
	 */
	public String cancelar(){

		finalizarOperacao();

		if(getModuloObjAtual() != null)
			return getModuloObjAtual().getPagina();

		return null;
	}
	
	public void checkTransacao(String operacao) throws SegurancaException{
		if(getFacesContext() != null && (getFacesContext().isProjectStage(ProjectStage.Development) && (getUsuarioLogado().getId() == null || getUsuarioLogado().getId() != 0))
				|| (!getFacesContext().isProjectStage(ProjectStage.Development))){
			SegurancaUtil.checkTransaction(operacao, getUsuarioLogado());
		}

	}

	public void checkTransacao(String... operacoes) throws SegurancaException{
		if((getFacesContext().isProjectStage(ProjectStage.Development) && (getUsuarioLogado().getId() == null || getUsuarioLogado().getId() != 0))
				|| (!getFacesContext().isProjectStage(ProjectStage.Development))){		
			SegurancaUtil.checkTransaction(getUsuarioLogado(), operacoes);
		}
	}

	public DadosAcesso getDadosAcesso(){
		return (DadosAcesso) getCurrentSession().getAttribute("acesso");
	}

}