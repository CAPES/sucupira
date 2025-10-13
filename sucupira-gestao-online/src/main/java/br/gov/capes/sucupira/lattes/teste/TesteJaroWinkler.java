package br.gov.capes.sucupira.lattes.teste;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.lattes.util.LattesUtil;

/**
 * 
 * 
 * @author Thalisson Muriel
 *
 */
public class TesteJaroWinkler extends GenericDao{
	
	public List<Object[]> testeSimilaridade(String nomePessoa){
		return executaConsulta(createConsultaSimilaridade(nomePessoa, null));
	}
	
	public List<Object[]> testeSimilaridade(String nomePessoa, double grauSimilaridade){
		return executaConsulta(createConsultaSimilaridade(nomePessoa, grauSimilaridade));
	}
	
	public List<Object[]> testeSimilaridade(String nomePessoa, String nomeComparado){
		return executaConsulta(createConsultaSimilaridade(nomePessoa, nomeComparado, null));
	}
	
	public List<Object[]> testeSimilaridade(String nomePessoa, String nomeComparado, double grauSimilaridade){
		return executaConsulta(createConsultaSimilaridade(nomePessoa, nomeComparado, grauSimilaridade));
	}
	
	private List<String> createConsultaSimilaridade(String nomePessoa, Double grauSimilaridade){
		List<String> nomes = LattesUtil.getNomesByAbreviatura(nomePessoa);
		
		List<String> sqls = new ArrayList<String>();
		
		for(String nome : nomes){
			String nome1 = nomePessoa.toUpperCase().trim();
			String nome2 = nome.toUpperCase().trim();
			sqls.add(createSQL(nome1, nome2, grauSimilaridade));
		}
		
		return sqls;
	}
	
	private List<String> createConsultaSimilaridade(String nomePessoa, String nomeComparado, Double grauSimilaridade){
		List<String> nomes = LattesUtil.getNomesByAbreviatura(nomePessoa);
		
		List<String> sqls = new ArrayList<String>();
		
		for(String nome : nomes){
			String nome1 = nomeComparado.toUpperCase().trim();
			String nome2 = nome.toUpperCase().trim();
			sqls.add(createSQL(nome1, nome2, grauSimilaridade));
		}
		
		return sqls;
	}
	
	private String createSQL(String nome1, String nome2, Double grauSimilaridade){
		String jaro_winkler = "ROUND(UTL_MATCH.JARO_WINKLER('" + nome1 + "','" + nome2 + "'),2)";
		
		String sql = "SELECT '" + nome1 + "' AS NOME1, '" + nome2 + "' AS NOME2, " + jaro_winkler + " FROM DUAL ";
		
		if(ValidatorUtil.isNotEmpty(grauSimilaridade))
			sql += "WHERE " + jaro_winkler + " >= " + grauSimilaridade;
		
		return sql;
	}
	
	private List<Object[]> executaConsulta(List<String> sqls){
		List<Object[]> lista = new ArrayList<Object[]>();
		
		if(ValidatorUtil.isNotEmpty(sqls)){
			for(String sql : sqls){
				Query q = getEntityManager().createNativeQuery(sql);
				
				try {
					Object[] resultado = (Object[]) q.getSingleResult();
					lista.add(resultado);
				} catch (NoResultException e) {
					
				}
			}
		}
		
		showResults(lista);
		
		return lista;
	}
	
	private void showResults(List<Object[]> lista){
		if(ValidatorUtil.isNotEmpty(lista)){
			for(Object[] obj : lista){
				int i = 0;
				System.out.println("| " + obj[i++] + " | " + obj[i++] + " | " + obj[i++] + " |");
			}
		}else{
			System.out.println("Não há nenhuma similaridade.");
		}
	}
	
}