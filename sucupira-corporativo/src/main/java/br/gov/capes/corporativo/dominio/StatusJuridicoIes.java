package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.cadastropessoas.modelo.StatusJuridico;

/**
 * Representa a situação jurídica da Instituição de Ensino
 * 
 * @author Thalisson Muriel
 *
 */
public class StatusJuridicoIes {
	
	/** Constante que indica o status de Privada */
	public final static Character PRIVADA = 'P';
	
	/** Constante que indica o status de Pública */
	public final static Character PUBLICA = 'U';
	
	/** Constante que indica o status de Pública Estadual */
	public final static Character PUBLICA_ESTADUAL = 'E';
	
	/** Constante que indica o status de Pública Federal */
	public final static Character PUBLICA_FEDERAL = 'F';
	
	/** Constante que indica o status de Pública Municipal */
	public final static Character PUBLICA_MUNICIPAL = 'M';
	
	/** Constante que indica o status de Pública Municipal */
	public final static Character NENHUM = 'N';
	
	/** Constante que indica o status de Pública Municipal */
	public final static Character EXTERIOR = 'X';
	
	/**
	 * Indica o status da Instituição de Ensino
	 */
	private static Map<Character, StatusJuridico> statusMapa;
	
	
	static{
		statusMapa = new HashMap<Character, StatusJuridico>();
		statusMapa.put(PRIVADA, StatusJuridico.PARTICULAR);
		statusMapa.put(PUBLICA, StatusJuridico.PUBLICA);
		statusMapa.put(PUBLICA_ESTADUAL, StatusJuridico.ESTADUAL);
		statusMapa.put(PUBLICA_FEDERAL, StatusJuridico.FEDERAL);
		statusMapa.put(PUBLICA_MUNICIPAL, StatusJuridico.MUNICIPAL);
		statusMapa.put(NENHUM, StatusJuridico.NENHUM);
		statusMapa.put(EXTERIOR, StatusJuridico.EXTERIOR);
		
	}
	
	
	/** Indica a situação jurídica da instituição de ensino */
	private Character status;
	
	/** Indica o status jurídico da insituição de ensino */
	public StatusJuridicoIes(Character status){
		this.status = Character.toUpperCase(status);
	}
	
	/**
	 * Responsável por retornar todas as situações jurídicas das instituições de ensino
	 * 
	 * @return
	 */
	public static List<StatusJuridicoIes> getSituacoes(){
		List<StatusJuridicoIes> situacoes = new ArrayList<StatusJuridicoIes>();
		situacoes.add(new StatusJuridicoIes(PRIVADA));
		situacoes.add(new StatusJuridicoIes(PUBLICA));
		situacoes.add(new StatusJuridicoIes(PUBLICA_ESTADUAL));
		situacoes.add(new StatusJuridicoIes(PUBLICA_FEDERAL));
		situacoes.add(new StatusJuridicoIes(PUBLICA_MUNICIPAL));
		return situacoes;
	}
	
	/**
	 * Indica a descrição da situação jurídica da instituição de ensino
	 * 
	 * @return
	 */
	public String getDescricao() {
		if(status.equals(PRIVADA))
			return "Privada";
		else if(status.equals(PUBLICA))
			return "Pública";
		else if(status.equals(PUBLICA_ESTADUAL))
			return "Pública Estadual";
		else if(status.equals(PUBLICA_FEDERAL))
			return "Pública Federal";
		else if(status.equals(PUBLICA_MUNICIPAL))
			return "Pública Municipal";
		else
			return "";
	}
	
	/**
	 * Indica se a Instituição de Ensino é privada
	 * 
	 * @return
	 */
	public boolean isPrivada(){
		return status.equals(PRIVADA);
	}
	
	/**
	 * Indica se a Instituição de Ensino é pública
	 * 
	 * @return
	 */
	public boolean isPublica(){
		return status.equals(PUBLICA);
	}
	
	/**
	 * Indica se a Instituição de Ensino é pública estadual
	 * 
	 * @return
	 */
	public boolean isPublicaEstadual(){
		return status.equals(PUBLICA_ESTADUAL);
	}
	
	/**
	 * Indica se a Instituição de Ensino é pública federal
	 * 
	 * @return
	 */
	public boolean isPublicaFederal(){
		return status.equals(PUBLICA_FEDERAL);
	}
	
	/**
	 * Indica se a Instituição de Ensino é pública municipal
	 * 
	 * @return
	 */
	public boolean isPublicaMunicipal(){
		return status.equals(PUBLICA_MUNICIPAL);
	}
	
	/**
	 * Retorna o status da Instituição de Ensino
	 * 
	 * @return
	 */
	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = Character.toUpperCase(status);
	}

	public static StatusJuridico getStatusCorporativo(Character c){
		return statusMapa.get(c);
	}
}
