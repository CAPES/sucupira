package br.gov.capes.sucupira.lattes.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.lattes.dominio.AssociacaoPessoa;
import br.gov.capes.sucupira.lattes.util.LattesUtil;

/**
 * Consultas utilizadas nos casos de uso de associação de produção e autor na importação do Lattes
 * 
 * @author Rafael Amorim
 *
 */
public class AssociacaoPessoaDao extends GenericDao{
	
	/**
	 * Retorna uma associação com uma determinada pessoa e seus dados
	 * @param idPessoa
	 * @param nomeAbreviatura
	 * @param cnpq
	 * @return
	 */
	public AssociacaoPessoa findByIdDados(long idPessoa, String nome, String abreviatura, Long cnpq, long idPrograma){
		try {
			String hql = " SELECT a FROM AssociacaoPessoa a " +
					" WHERE a.pessoa.id = :idPessoa " + 
					"AND a.programa.id = :idPrograma ";
			
			if (ValidatorUtil.isNotEmpty(cnpq))
				hql +=  " AND a.numCNPQ = :cnpq ";
			else
				hql +=  " AND (" +
						"	(a.nomeAbreviatura = :nome AND a.tipoDicionario = :tipoNome) " +
						"	OR " +
						"	(a.nomeAbreviatura = :abreviatura AND a.tipoDicionario = :tipoAbreviatura)" +
						")";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPessoa", idPessoa);
			q.setParameter("idPrograma", idPrograma);
			
			if (ValidatorUtil.isNotEmpty(cnpq))
				q.setParameter("cnpq", cnpq);
			else {
				q.setParameter("nome", LattesUtil.getNomeFormatado(nome));
				q.setParameter("tipoNome", AssociacaoPessoa.DICIONARIO_NOME);
				q.setParameter("abreviatura", LattesUtil.getAbreviaturaFormatada(abreviatura));
				q.setParameter("tipoAbreviatura", AssociacaoPessoa.DICIONARIO_ABREVIATURA);
			}
			
			q.setMaxResults(1);
			
			AssociacaoPessoa a = (AssociacaoPessoa) q.getSingleResult();
			
			return a;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera as associações de autores ativas da produção selecionada
	 * 
	 * @param ano
	 * @param idTipo
	 * @param idSubtipo
	 * @param nome
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<AssociacaoPessoa> findAssociacaoPessoaAtivas(Long idPrograma, List<String> nomes, List<String> abreviaturas, List<Long> cnpqs){
		List<AssociacaoPessoa> associacoes = new ArrayList<AssociacaoPessoa>();
		
		if(ValidatorUtil.isEmpty(nomes) && ValidatorUtil.isEmpty(abreviaturas) && ValidatorUtil.isEmpty(cnpqs))
			return associacoes;
		
		List<String> nomesFormatadosLattes = new ArrayList<String>();
		for(String nome : nomes)
			nomesFormatadosLattes.add(LattesUtil.getAbreviaturaFormatada(nome));
		
		List<String> abreviaturasFormatadasLattes = new ArrayList<String>();
		for(String abreviatura : abreviaturas)
			abreviaturasFormatadasLattes.add(LattesUtil.getNomeFormatado(abreviatura));
		
		String hql = "SELECT a " +
				"FROM AssociacaoPessoa a " +
				"WHERE a.historicoAtual.ativo = :ativo " +
				"AND a.programa.id = :idPrograma ";
		
		if(ValidatorUtil.isNotEmpty(nomes) || ValidatorUtil.isNotEmpty(abreviaturas) || ValidatorUtil.isNotEmpty(cnpqs))
			hql += " AND ( 1=2 ";
		
		if(ValidatorUtil.isNotEmpty(nomes))
			hql += " OR (" + SQLUtil.gerarStringInAsString("a.nomeAbreviatura", StringUtil.geraStringConsultaSql(nomes)) + " AND a.tipoDicionario = :tipoNome)";
		
		if(ValidatorUtil.isNotEmpty(abreviaturas))
			hql += " OR (" + SQLUtil.gerarStringInAsString("a.nomeAbreviatura", StringUtil.geraStringConsultaSql(abreviaturas)) + " AND a.tipoDicionario = :tipoAbreviatura)";
		
		if(ValidatorUtil.isNotEmpty(cnpqs))
			hql += " OR " + SQLUtil.gerarStringIn("a.numCNPQ", cnpqs);
		
		if(ValidatorUtil.isNotEmpty(nomes) || ValidatorUtil.isNotEmpty(abreviaturas) || ValidatorUtil.isNotEmpty(cnpqs))
			hql += " ) ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("idPrograma", idPrograma);
		
		if(ValidatorUtil.isNotEmpty(nomes))
			q.setParameter("tipoNome", AssociacaoPessoa.DICIONARIO_NOME);
		
		if(ValidatorUtil.isNotEmpty(abreviaturas))
			q.setParameter("tipoAbreviatura", AssociacaoPessoa.DICIONARIO_ABREVIATURA);
		
		associacoes = q.getResultList();
		
		return associacoes;
	}
	
	@SuppressWarnings("unchecked")
	public List<AssociacaoPessoa> findAssociacaoPessoa(Long idPrograma, List<String> nomes, List<String> abreviaturas, List<Long> cnpqs){
		List<String> nomesFormatadosLattes = new ArrayList<String>();
		if(ValidatorUtil.isNotEmpty(nomes))
			for(String nome : nomes)
				nomesFormatadosLattes.add(LattesUtil.getNomeFormatado(nome));
		
		List<String> abreviaturasFormatadasLattes = new ArrayList<String>();
		if(ValidatorUtil.isNotEmpty(abreviaturas))
			for(String abreviatura : abreviaturas)
				abreviaturasFormatadasLattes.add(LattesUtil.getAbreviaturaFormatada(abreviatura));
		
		String hql = " SELECT a FROM AssociacaoPessoa a " +
					 " JOIN a.historicoAtual h " +
					 " WHERE a.programa.id = :idPrograma ";
		
		if(ValidatorUtil.isNotEmpty(nomesFormatadosLattes) || ValidatorUtil.isNotEmpty(abreviaturasFormatadasLattes) || ValidatorUtil.isNotEmpty(cnpqs))
			hql += " AND ( 1=2 ";
		
		if(ValidatorUtil.isNotEmpty(nomesFormatadosLattes))
			hql += " OR " + SQLUtil.gerarStringInAsString("a.nomeAbreviatura", StringUtil.geraStringConsultaSql(nomesFormatadosLattes));
		
		if(ValidatorUtil.isNotEmpty(abreviaturasFormatadasLattes))
			hql += " OR " + SQLUtil.gerarStringInAsString("a.nomeAbreviatura", StringUtil.geraStringConsultaSql(abreviaturasFormatadasLattes));
		
		if(ValidatorUtil.isNotEmpty(cnpqs))
			hql += " OR " + SQLUtil.gerarStringIn("a.numCNPQ", cnpqs);
		
		if(ValidatorUtil.isNotEmpty(nomesFormatadosLattes) || ValidatorUtil.isNotEmpty(abreviaturasFormatadasLattes) || ValidatorUtil.isNotEmpty(cnpqs))
			hql += " ) ";
		
		hql += " order by a.dhUltimaAlteracao DESC, a.nomeAbreviatura DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		return q.getResultList();
	}
	
}