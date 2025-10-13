package br.gov.capes.sucupira.pcn.dominio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa o histórico da proposta na Capes
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoHistoricoCurso implements Serializable{
	
	public final static int DESMEMBRAMENTO_CURSO = 1;
	
	public final static int FUSAO_CURSO = 2;
	
	public final static int NOVA_PROPOSTA = 3;
	
	public final static int REAPRESENTACAO_PROPOSTA = 4;
	
	private int id;
	
	public TipoHistoricoCurso(int id){
		this.id = id;
	}
	
	/**
	 * Responsável por retornar todos os tipos de históricos
	 * 
	 * @return
	 */
	public static List<TipoHistoricoCurso> getTipos(){
		List<TipoHistoricoCurso> tipos = new ArrayList<TipoHistoricoCurso>();
		tipos.add(new TipoHistoricoCurso(DESMEMBRAMENTO_CURSO));
		tipos.add(new TipoHistoricoCurso(FUSAO_CURSO));
		tipos.add(new TipoHistoricoCurso(NOVA_PROPOSTA));
		tipos.add(new TipoHistoricoCurso(REAPRESENTACAO_PROPOSTA));
		return tipos;
	}
	
	/**
	 * Indica a descrição do histórico da proposta
	 * 
	 * @return
	 */
	public String getDescricao() {
		switch (id) {
		case DESMEMBRAMENTO_CURSO:
			return "Desmembramento de Curso Existente";
		case FUSAO_CURSO:
			return "Fusão de Curso Existente";
		case NOVA_PROPOSTA:
			return "Nova Proposta de Curso";
		case REAPRESENTACAO_PROPOSTA:
			return "Reapresentação da Proposta de Curso";
		default:
			return "";
		}
	}
	
	/**
	 * Indica que é uma nova proposta
	 * 
	 * @return
	 */
	public boolean isNovaProposta(){
		return id == NOVA_PROPOSTA;
	}
	
	/**
	 * Indica que é uma reapresentação de proposta
	 * 
	 * @return
	 */
	public boolean isReapresentacaoProposta(){
		return id == REAPRESENTACAO_PROPOSTA;
	}
	
	/**
	 * Indica que é um desmembramento de curso existente
	 * 
	 * @return
	 */
	public boolean isDesmembramentoCurso(){
		return id == DESMEMBRAMENTO_CURSO;
	}
	
	/**
	 * Indica que é uma fusão de curso existente
	 * 
	 * @return
	 */
	public boolean isFusaoCurso(){
		return id == FUSAO_CURSO;
	}
	
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

}