package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.ConfiguracaoAvaliacao;

/**
 * Entidade responsável pela centralização de consultas referentes a configuração de 
 * avaliação
 * 
 * @author Breno Pessoa
 *
 */
public class ConfiguracaoAvaliacaoDao extends GenericDao {

	/**
	 * Método responsável em recuperar as {@link ConfiguracaoAvaliacao}
	 * 
	 * @param nome
	 * @param descricao
	 * @param paginacao
	 * @return
	 */
	public List<ConfiguracaoAvaliacao> findConfiguracaoAvaliacao(String nome , String descricao , PaginacaoListagem paginacao ){
		
		String proj = new String(" select ca.ID_CONFIGURACAO_AVALIACAO , ca.NM_CONFIGURACAO_AVALIACAO , ca.DS_VALOR_CONFIGURACAO , ca.IN_ATIVO , ca.DS_CONFIGURACAO_AVALIACAO , ca.DS_USUARIO_ULTIMA_ALTERACAO , ca.DH_ULTIMA_ALTERACAO  ");
		String projCount = new String("  select count ( distinct  ca.ID_CONFIGURACAO_AVALIACAO )  ");
		
		
		StringBuilder from = new StringBuilder(" from PPG_AVALIACAO.CONFIGURACAO_AVALIACAO  ca where 1=1 ");
		
		if(ValidatorUtil.isNotEmpty(nome)){
			from.append(" and ( " + SQLUtil.gerarLikeSemAcentos("ca.NM_CONFIGURACAO_AVALIACAO", ":nomeUpper") + " or " + SQLUtil.gerarLikeSemAcentos("ca.NM_CONFIGURACAO_AVALIACAO", ":nome") + " ) " );
		}
		
		if(ValidatorUtil.isNotEmpty(descricao)){
			from.append(" and ( " + SQLUtil.gerarLikeSemAcentos("ca.DS_CONFIGURACAO_AVALIACAO", ":descricaoUpper") + " or " + SQLUtil.gerarLikeSemAcentos("ca.DS_CONFIGURACAO_AVALIACAO", ":descricao") + " ) ");
		}
		
		Query q = getEntityManager().createNativeQuery(proj + from.toString());
		Query qCount = getEntityManager().createNativeQuery(projCount + from.toString());
		
		if(ValidatorUtil.isNotEmpty(nome)){
			q.setParameter("nomeUpper",new String (nome.toUpperCase() + "%"));
			qCount.setParameter("nomeUpper",new String (nome.toUpperCase() + "%"));
			
			q.setParameter("nome",new String (nome + "%"));
			qCount.setParameter("nome",new String (nome + "%"));
		}
		
		if(ValidatorUtil.isNotEmpty(descricao)){
			q.setParameter("descricaoUpper",new String (descricao.toUpperCase() + "%"));
			qCount.setParameter("descricaoUpper",new String (descricao.toUpperCase() + "%"));
			
			q.setParameter("descricao",new String (descricao + "%"));
			qCount.setParameter("descricao",new String (descricao + "%"));
		}
		
		if (paginacao != null){
			
			paginacao.setTotalRegistros(((BigDecimal) qCount.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Object[]> resultList = q.getResultList();
		
		List<ConfiguracaoAvaliacao> resultado = new ArrayList<ConfiguracaoAvaliacao>();
		
		for(Object[] obj : resultList ){
			
			int i = 0;
			
			ConfiguracaoAvaliacao configuracaoAvaliacao = new ConfiguracaoAvaliacao();
			configuracaoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			configuracaoAvaliacao.setNome((String )obj[i++]);
			configuracaoAvaliacao.setValor((String) obj[i++]);
			
			BigDecimal ativo = (BigDecimal) obj[i++];
			configuracaoAvaliacao.setAtivo( ativo.intValue() > 0 ? true : false);
			configuracaoAvaliacao.setDescricao((String)obj[i++]);
			configuracaoAvaliacao.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			configuracaoAvaliacao.setDhUltimaAlteracao((Date)obj[i++]);
			
			resultado.add(configuracaoAvaliacao);
		}
		
		Collections.sort(resultado);
		
		return resultado;
	}
	
	/**
	 * Método responsável em recuperar as {@link ConfiguracaoAvaliacao} de acordo com o
	 * nome da configuração de avaliação
	 * 
	 * @param nome
	 * @return
	 * @throws NegocioException
	 */
	public ConfiguracaoAvaliacao findbyNomeExato(String nome) throws NegocioException{
		String hql = new String(" Select c from ConfiguracaoAvaliacao c where c.nome = :nome ");
		TypedQuery<ConfiguracaoAvaliacao> query = getEntityManager().createQuery(hql,ConfiguracaoAvaliacao.class);
		
		query.setParameter("nome",nome);
		
		ConfiguracaoAvaliacao singleResult = new ConfiguracaoAvaliacao();
		
		try{
			singleResult = query.getSingleResult();
		}
		catch(NonUniqueResultException e){
			throw new NegocioException("Existem mais de uma configuração de avaliação com o mesmo nome , por favor contante o suporte para resolução deste problema. ");
		}
		catch (NoResultException  e) {
			return singleResult;
		}
		return singleResult;
		
	}
	
	/**
	 * Método responsável em recuperar as {@link ConfiguracaoAvaliacao} de acordo com o
	 * nome da configuração de avaliação
	 * 
	 * @param nome
	 * @return
	 * @throws DAOException
	 */
	public ConfiguracaoAvaliacao findByNome(String nome) throws DAOException{
		return findByExactField(ConfiguracaoAvaliacao.class, "nome", nome);
	}
}
