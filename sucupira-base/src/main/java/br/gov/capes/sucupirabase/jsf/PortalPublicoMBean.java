package br.gov.capes.sucupirabase.jsf;


/**
 * Responsável por agrupar o comportamento comum à todos os MBean do portal público.
 * 
 * @author Thalisson Muriel
 *
 * @param <T>
 */
public abstract class PortalPublicoMBean<T> extends SucupiraMBean<T>{
	
	public final static String INDEX = "/public/index";
	
	public final static String CONSULTAS = "/public/consultas/index_consultas";
	
	private static final String CAMINHO_TEMPLATE_BASE_VIEW = "/layout/public/base_publica_view.xhtml";
	
	private static final String CAMINHO_TEMPLATE_BASE_RELATORIO = "/layout/base_relatorio.xhtml";
	
	@Override
	public String cancelar(){
		finalizarOperacao();
		return INDEX;
	}
	
	@Override
	public String getTemplateBase(){
		if(getParameterBoolean("relatorio")){
			return CAMINHO_TEMPLATE_BASE_RELATORIO;
		}
		else{
			return CAMINHO_TEMPLATE_BASE_VIEW;
		}
	}
	
	public String redirectConsultas(){
		return CONSULTAS;
	}
	
	public String redirectInformacoesPrograma(){
		return INDEX;
	}

}