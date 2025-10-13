package br.gov.capes.sucupira.qualis.helper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.webservice.ServicoPeriodicos;
import br.gov.capes.sucupira.webservice.qualis.dominio.Target;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class PeriodicosHelper {
	
	private static final String QUALIS = "QUALIS_LCL";
	
	private static final String TIPO_SERVICE_FULL_TXT = "getFullTxt";
	
	private static final String TIPO_SERVICE_CITED_JOURNAL = "getCitedJournal";
	
	private static ServicoPeriodicos servicePeriodicos = new ServicoPeriodicos();
	
	public static List<BaseIndexadora> getBasesIndexadoras(String codigo) throws Exception{
		List<Target> listaTargets = servicePeriodicos.buscaTargetsByIdentificador(codigo);
		
		List<BaseIndexadora> bases = new ArrayList<BaseIndexadora>();
		
		for(Target t : listaTargets)
			if(ValidatorUtil.isNotEmpty(t.getNote()) && isTipoServicoRelevante(t.getServiceType()) && !isQualis(t.getName()))
				bases.add(parseTargetToBaseIndexadora(t));
		
		return bases;
	}
	
	public static String getIndices(String codigo) throws Exception{
		List<Target> listaTargets = servicePeriodicos.buscaTargetsByIdentificador(codigo);
		
		String indices = new String();
		
		for(Target t : listaTargets){
			if(ValidatorUtil.isNotEmpty(t.getNote()) && isTipoServicoRelevante(t.getServiceType()) && !isQualis(t.getName())){
				indices += t.getPublicName() + " - " + getValorNota(t.getNote()) + " / ";
			}
		}
		
		return indices;
	}
	
	public static Map<String, String> getMapaIndices(String codigo) throws Exception{
		List<Target> listaTargets = servicePeriodicos.buscaTargetsByIdentificador(codigo);
		
		Map<String, String> indices = new HashMap<String, String>();
		
		for(Target t : listaTargets){
			if(ValidatorUtil.isNotEmpty(t.getNote()) && isTipoServicoRelevante(t.getServiceType()) && !isQualis(t.getName())){
				if(isJcr(t.getPublicName())){
					indices.put(getNomeTarget(t.getPublicName()), ValidatorUtil.isNotEmpty(getValorNota(t.getNote())) ? "SIM" : "NÃO");
					indices.put("Fator de Impacto", getValorNota(t.getNote()));
				}else
					indices.put(getNomeTarget(t.getPublicName()), getValorNota(t.getNote()));
			}
		}
		
		return indices;
	}
	
	public static BaseIndexadora parseTargetToBaseIndexadora(Target target){
		BaseIndexadora base = new BaseIndexadora();
		
		if(target == null)
			return null;
		
		base.setNome(getNomeTarget(target.getPublicName()));
		base.setDescricao(target.getName());
		base.setTipo(target.getServiceType());
		base.setValor(getValorNota(target.getNote()));
		
		return base;
	}
	
	private static String getNomeTarget(String nomeTarget){
		if(nomeTarget.toUpperCase().equals("ACESSO AO JCR"))
			return "JCR";
		else
			return nomeTarget;
	}
	
	private static boolean isJcr(String nomeTarget){
		return getNomeTarget(nomeTarget).equals("JCR");
	}
	
	protected static boolean isTipoServicoRelevante(String tipoServicoRelevante){
		return tipoServicoRelevante.equals(TIPO_SERVICE_FULL_TXT) || tipoServicoRelevante.equals(TIPO_SERVICE_CITED_JOURNAL);
	}
	
	protected static boolean isQualis(String nome){
		return nome.equals(QUALIS);
	}
	
	protected static String getValorNota(String nota){
		if(ValidatorUtil.isEmpty(nota))
			return nota;
		
		String obj[] = StringUtil.split(nota, ":");
		
		return obj[obj.length-1].trim();
	}

}