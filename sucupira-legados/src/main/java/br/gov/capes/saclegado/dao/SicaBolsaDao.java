package br.gov.capes.saclegado.dao;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.saclegado.dominio.SicaDadosPessoais;

/**
 * DAO responsável pelas consultas sobre a entidade {@link SicaBolsa} 
 * @author Jusabe Samuel
 */
public class SicaBolsaDao extends GenericDao{

	/**
	 * Retorna a bolsa com base no documento
	 * @param doc
	 * @return
	 */
	public SicaBolsa findByDocumento(String doc){
		
		String hql = 	" SELECT bolsa.identificador, bolsa.tipoBolsa, bolsa.categoria, " +
						" bolsa.inicioBolsa, bolsa.fimBolsa, dadosPessoais.documento " +
						" FROM SicaBolsa bolsa " +
						" JOIN bolsa.sicaDadosPessoais dadosPessoais " +
						" WHERE UPPER(bolsa.modalidade) = UPPER(:modalidade) " +
						" AND dadosPessoais.documento = :doc " + 
						" ORDER BY bolsa.inicioBolsa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("modalidade", SicaBolsa.MODALIDADE_PRODUTIVIDADE_PESQUISA);
		q.setParameter("doc", doc);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SicaBolsa bolsa = new SicaBolsa();
			bolsa.setIdentificador((Long)obj[i++]);
			bolsa.setTipoBolsa((String)obj[i++]);
			bolsa.setCategoria((String)obj[i++]);
			bolsa.setInicioBolsa((String)obj[i++]);
			bolsa.setFimBolsa((String)obj[i++]);
			
			bolsa.setSicaDadosPessoais(new SicaDadosPessoais(bolsa.getIdentificador()));
			bolsa.getSicaDadosPessoais().setDocumento((String)obj[i++]);
			
			return bolsa;
		}
		
		return null;
	}
	
	/**
	 * Retorna as bolsas de acordo com a pessoa
	 * @param idsPessoa
	 * @return
	 */
	public HashMap<Pessoa, SicaBolsa> findByPessoa(Collection<Long> idsPessoa){
		
		String hql = 	" SELECT DISTINCT ident.id_pessoa, " +
						" bolsa.identificador, bolsa.tipoBolsa, bolsa.categoria, " +
						" bolsa.inicioBolsa, bolsa.fimBolsa, dadosPessoais.documento " +
						" FROM sac_legado.sica_bolsa bolsa " +
						" JOIN sac_legado.sica_dados_pessoais dadosPessoais ON dadosPessoais.IDENTIFICADOR = bolsa.IDENTIFICADOR " +
						" JOIN corporativo.identificador_registrado ident ON ident.ds_identificador_registrado = dadosPessoais.DOCUMENTO " +
						" WHERE UPPER(bolsa.modalidade) = UPPER(:modalidade) " +
						" AND ident.id_tipo_identificador IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF, 
								TipoIdentificadorRegistrado.PASSAPORTE, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES) +
						" AND " + SQLUtil.gerarStringIn("ident.id_pessoa", idsPessoa) + 
						" ORDER BY bolsa.inicioBolsa ";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("modalidade", SicaBolsa.MODALIDADE_PRODUTIVIDADE_PESQUISA);
		
		HashMap<Pessoa, SicaBolsa> mapBolsa = new HashMap<Pessoa, SicaBolsa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Pessoa pessoa = new PessoaFisica(parseLong(obj[i++]));
			
			SicaBolsa bolsa = new SicaBolsa();
			bolsa.setIdentificador(parseLong(obj[i++]));
			bolsa.setTipoBolsa((String)obj[i++]);
			bolsa.setCategoria((String)obj[i++]);
			bolsa.setInicioBolsa((String)obj[i++]);
			bolsa.setFimBolsa((String)obj[i++]);
			
			bolsa.setSicaDadosPessoais(new SicaDadosPessoais(bolsa.getIdentificador()));
			bolsa.getSicaDadosPessoais().setDocumento((String)obj[i++]);
			
			if(!mapBolsa.containsKey(pessoa) && isNotEmpty(bolsa.getIdentificador())){
				mapBolsa.put(pessoa, bolsa);
			}
		}
		
		return mapBolsa;
	}
	
	/**
	 * Retorna todas as categorias de {@link SicaBolsa}
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<String> findAllCategorias(){
		String sql = 	" SELECT DISTINCT CATEGORIA " + 
						" FROM sac_legado.sica_bolsa  " +
						" WHERE TRIM(categoria) IS NOT NULL " +
						" AND UPPER(MODALIDADE) = UPPER(:modalidade) " +
						" ORDER BY CATEGORIA ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("modalidade", SicaBolsa.MODALIDADE_PRODUTIVIDADE_PESQUISA);
		
		return q.getResultList();
	}
	
}