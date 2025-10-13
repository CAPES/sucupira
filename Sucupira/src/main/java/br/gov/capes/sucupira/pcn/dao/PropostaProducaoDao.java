package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;

/**
 * Responsável realizar as consultas que diz respeito às produções intelectuais vinculadas às propostas
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaProducaoDao extends GenericDao{

	/**
	 * Método que retorna as produções associadas com a proposta
	 * 
	 * @param idPropostaPrograma
	 * @return
	 */
	public List<PropostaProducao> findProducoesProjetadoByProposta(long idPropostaPrograma){
		try{
			String sql = " select "+ 
						"  prop_producao_docente.id_prop_producao_docente, "+
						"  prop_producao_docente.nm_producao, "+
						"  prop_producao_docente.dt_producao, "+
						"  prop_producao_docente.in_destaque, "+
						"  prop_docente.id_prop_docente, "+
						"  pessoa.id_pessoa, "+
						"  pessoa.nm_pessoa, " +
						"  categ.id_categoria_docente, " +
						"  categ.nm_categoria_docente, " +
						"  tp_producao.id_tp_producao, "+
						"  tp_producao.NM_TP_PRODUCAO, "+
						"  tp_subtp_producao.ID_TP_SUBTP_PRODUCAO, "+
						"  tp_subtp_producao.NM_TP_SUBTP_PRODUCAO "+
				
						"  from ppg_pcn.prop_producao_docente prop_producao_docente "+
						"  join ppg_online.tp_producao tp_producao on tp_producao.id_tp_producao = prop_producao_docente.id_tp_producao "+
						"  join ppg_online.tp_subtp_producao tp_subtp_producao on tp_subtp_producao.id_tp_subtp_producao = prop_producao_docente.id_tp_subtp_producao "+
						"  join ppg_pcn.prop_docente prop_docente on prop_docente.id_prop_docente = prop_producao_docente.id_prop_docente "+
						"  join corporativo_pre.pessoa pessoa on pessoa.id_pessoa = prop_docente.id_pessoa_fisica " +
						"  join ppg_online.categoria_docente categ on categ.id_categoria_docente = prop_docente.id_categoria_docente " +
						"  where prop_docente.id_prop_programa = :idPropostaPrograma ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPropostaPrograma", idPropostaPrograma);
			
			List<Object[]> result = q.getResultList();
			List<PropostaProducao> producoes = new ArrayList<PropostaProducao>();
			
			for(Object[] obj:result){
				
				int i = 0;
				
				PropostaProducao producao = new PropostaProducao();
				producao.setId(((BigDecimal)obj[i++]).longValue());
				producao.setNome((String)obj[i++]);
				producao.setData((Date)obj[i++]);
				
				Long inDestaque = ((BigDecimal)obj[i++]).longValue();
				
				
				producao.setDestaque(inDestaque==1);
				
				producao.setDocente(new PropostaDocente());
				producao.getDocente().setId(((BigDecimal)obj[i++]).longValue());
				
				PessoaFisicaPre p = new PessoaFisicaPre();
				p.setId(((BigDecimal)obj[i++]).longValue());
				p.setNome((String)obj[i++]);
				
				CategoriaDocente categ = new CategoriaDocente();
				categ.setId(((BigDecimal)obj[i++]).longValue());
				categ.setDenominacao((String)obj[i++]);
				
				producao.getDocente().setPessoa(p);
				producao.getDocente().setCategoria(categ);
				
				TipoProducao tpProducao = new TipoProducao();
				
				tpProducao.setId(((BigDecimal)obj[i++]).longValue());
				tpProducao.setNome((String)obj[i++]);
				producao.setTipo(tpProducao);
				
				SubtipoProducao subtipo = new SubtipoProducao();
				subtipo.setId(((BigDecimal)obj[i++]).longValue());
				subtipo.setNome((String)obj[i++]);
				subtipo.setTipo(tpProducao);
				producao.setSubtipo(subtipo);
				
				producoes.add(producao);
			}
			
			return producoes;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	
	/**
	 * Verifica se existe produção intelectual com mesmo nome, tipo e subtipo
	 * 
	 * @param idProducao
	 * @param nome
	 * @param idTipo
	 * @param idSubtipo
	 * @return
	 */
	public boolean existeProducao(long idProducao, String nome, long idTipo, long idSubtipo){
		try {
			String hql = "SELECT COUNT(producao.id) " +
					"FROM PropostaProducao producao " +
					"WHERE producao.nome = :nome " +
					"AND producao.tipo.id = :idTipo " +
					"AND producao.subtipo.id = :idSubtipo ";
			
			if(idProducao > 0)
				hql += "AND producao.id != :idProducao";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("nome", nome);
			q.setParameter("idTipo", idTipo);
			q.setParameter("idSubtipo", idSubtipo);
			
			if(idProducao > 0)
				q.setParameter("idProducao", idProducao);
			
			Long producoes = (Long)q.getSingleResult();
			
			if(producoes > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Método que retorna as produções com base no docente passado como parâmetro. Pode-se utilizar na consulta paginada
	 * 
	 * @param idDocenteProposta
	 * @param paginacao
	 * @return
	 */
	public List<PropostaProducao> findProducoesByDocente(long idDocenteProposta, PaginacaoListagem paginacao){
		
		String select = " SELECT producao ";
		String hql = " FROM PropostaProducao producao WHERE producao.docente.id = :idDocenteProposta " +
				     " ORDER BY producao.nome";
		
		Query q = getEntityManager().createQuery(select + hql);
		q.setParameter("idDocenteProposta", idDocenteProposta);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(producao.id) "+hql);
			count.setParameter("idDocenteProposta", idDocenteProposta);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		return q.getResultList();
	}
	
	public Map<PropostaDocente, List<PropostaProducao>> findProjetadoProducoesByProposta(long idPropostaPrograma){
		
		String hql = " SELECT propDocente.ID_PROP_DOCENTE, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA, " +
					 "		  propProducao.ID_PROP_PRODUCAO_DOCENTE, " +
					 "		  propProducao.NM_PRODUCAO " +
					 " FROM PPG_PCN.PROP_DOCENTE propDocente " +
					 "	JOIN CORPORATIVO_PRE.PESSOA pessoa ON pessoa.ID_PESSOA = propDocente.ID_PESSOA_FISICA " +
					 "	LEFT JOIN PPG_PCN.PROP_PRODUCAO_DOCENTE propProducao ON propProducao.ID_PROP_DOCENTE = propDocente.ID_PROP_DOCENTE " +
					 " WHERE propDocente.ID_PROP_PROGRAMA = :proposta ";
		
		Query q = getEntityManager().createNativeQuery(hql);
		q.setParameter("proposta", idPropostaPrograma);
		
		List<Object[]> result = q.getResultList();
		
		Map<PropostaDocente, List<PropostaProducao>> mapaProducoes = new HashMap<PropostaDocente, List<PropostaProducao>>();
		
		for(Object[] obj: result){
			int i = 0;
			
			PropostaDocente docente = new PropostaDocente();
			docente.setId(parseLong(obj[i++]));
			docente.setPessoa(new PessoaFisicaPre());
			docente.getPessoa().setId(parseLong(obj[i++]));
			docente.getPessoa().setNome(parseString(obj[i++]));
			
			PropostaProducao producao = new PropostaProducao();
			producao.setId(parseLong(obj[i++]));
			producao.setNome(parseString(obj[i++]));
			
			if (!mapaProducoes.containsKey(docente))
				mapaProducoes.put(docente, new ArrayList<PropostaProducao>());
			
			if (ValidatorUtil.isNotEmpty(producao) && !mapaProducoes.get(docente).contains(producao))
				mapaProducoes.get(docente).add(producao);
		}
		
		return mapaProducoes;
	}
	
	/**
	 * Responsável por recuperar todos os itens do formulário de produção
	 * 
	 * @param idProducao
	 * @return
	 */
	public Map<Long, PropostaItemValorProducao> findItens(long idProducao){
		String hql = "SELECT item " +
				"FROM PropostaItemValorProducao item " +
				"WHERE item.producao.id = :idProducao " +
				"ORDER BY item.itemFormulario.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);
		
		@SuppressWarnings("unchecked")
		List<PropostaItemValorProducao> itens = q.getResultList();
		
		Map<Long, PropostaItemValorProducao> mapaValor = new HashMap<Long,PropostaItemValorProducao>();
		
		for(PropostaItemValorProducao i : itens){
			mapaValor.put(i.getItemFormulario().getId(), i);
		}
		
		return mapaValor;
	}
	
	/**
	 * Responsável em recuperar os valores de item de formulário de produção
	 * 
	 * @param idProducao
	 * @return
	 */
	public List<PropostaItemValorProducao> findValoresItens(long idProducao){
		String hql = "SELECT item " +
				"FROM PropostaItemValorProducao item " +
				"WHERE item.producao.id = :idProducao " +
				"ORDER BY item.itemFormulario.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProducao", idProducao);
		
		@SuppressWarnings("unchecked")
		List<PropostaItemValorProducao> itens = q.getResultList();
		
		return itens;
	}
	
	/**
	 * Responsável em recuperar os valores de itens de produção pelas propostas passadas como parâmetro
	 * 
	 * @param producoes
	 * @return
	 */
	public Map<Long, List<PropostaItemValorProducao>> findValoresItensByidsProducoes(List<PropostaProducao> producoes){
		
		String hql = "SELECT item " +
				" FROM PropostaItemValorProducao item " +
				" WHERE " + SQLUtil.gerarStringInPersistDB("item.producao.id",producoes) +
				" ORDER BY item.itemFormulario.numeroOrdem";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<PropostaItemValorProducao> itens = q.getResultList();
		
		Map<Long,List<PropostaItemValorProducao>> resultado = new HashMap<Long,List<PropostaItemValorProducao>>();
		
		for(PropostaItemValorProducao i : itens){
			
			if (!resultado.containsKey(i.getProducao().getId()))
				resultado.put(i.getProducao().getId(), new ArrayList<PropostaItemValorProducao>());
			
			if (!resultado.get(i.getProducao().getId()).contains(i))
				resultado.get(i.getProducao().getId()).add(i);
			
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por recuperar o número de propostas de produções pelos docentes e a modalidade sendo
	 * passados como parâmetro
	 * 
	 * @param idsDocentes
	 * @param idModalidade
	 * @return
	 */
	public Map<Long, List<PropostaQuantProducaoDocente>> findQuantProducaoRealByDocentes(List<Long> idsDocentes, Long idModalidade){
		
		String sql = "Select COUNT(qtProducao.ID_PROP_PRODUCAO_DOCENTE), qtProducao.ID_TP_SUBTP_PRODUCAO, qtProducao.ID_TP_PRODUCAO, qtProducao.ID_PROP_DOCENTE " +
					" from PPG_PCN.PROP_PRODUCAO_DOCENTE qtProducao " +
					" JOIN PPG_PCN.PROP_DOCENTE propDoc ON propDoc.ID_PROP_DOCENTE = qtProducao.ID_PROP_DOCENTE " +
					" JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = propDoc.ID_PROP_PROGRAMA " +
					" where "+ SQLUtil.gerarStringIn("qtProducao.ID_PROP_DOCENTE", idsDocentes);
		
		
		if( ValidatorUtil.isNotEmpty(idModalidade) && (idModalidade == ProgramaModalidade.ACADEMICO || idModalidade == ProgramaModalidade.PROFISSIONAL ) ) {
			if (idModalidade == ProgramaModalidade.ACADEMICO)
				sql += " and EXTRACT (year from qtProducao.DT_PRODUCAO) >= (prop.AN_SOLICITACAO - " + PropostaProducao.ANO_LIMITE_ACADEMICO + ") ";
			else
				sql += " and EXTRACT (year from qtProducao.DT_PRODUCAO) >= (prop.AN_SOLICITACAO - " + PropostaProducao.ANO_LIMITE_PROFISSIONAL + ") ";
		}
		
		sql += " group by qtProducao.ID_TP_SUBTP_PRODUCAO,  qtProducao.ID_PROP_DOCENTE, qtProducao.ID_TP_PRODUCAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);		
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, List<PropostaQuantProducaoDocente>> resultado = new HashMap<Long, List<PropostaQuantProducaoDocente>>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			PropostaQuantProducaoDocente qntProdDoc = new PropostaQuantProducaoDocente();
			qntProdDoc.setQtdProducoes(((BigDecimal) obj[i++]).longValue());
			qntProdDoc.setSubtipo(new SubtipoProducao(((BigDecimal) obj[i++]).longValue()));
			qntProdDoc.getSubtipo().setTipo(new TipoProducao(((BigDecimal) obj[i++]).longValue()));
			
			long idPropDocente = ((BigDecimal) obj[i++]).longValue();
			
			if(!resultado.containsKey(idPropDocente))
				resultado.put(idPropDocente, new ArrayList<PropostaQuantProducaoDocente>());
			
			resultado.get(idPropDocente).add(qntProdDoc);
			
		}
		
		return resultado;
	}
	
	/**
	 * Busca todas as solicitações de cadastro de veículos de uma proposta
	 * @param idProposta
	 * @return
	 */
	public List<SolicitacaoCadastroVeiculo> findSolicitacoesCadastroVeiculoByProposta(long idProposta){
		
		String sql = " SELECT solVei.id_sol_cadastro_veiculo, sol.nr_solicitacao, sol.an_solicitacao, sol.dh_solicitacao, status.st_solicitacao_alteracao, programa.nm_programa " +
					 " FROM PPG_ONLINE.sol_cadastro_veiculo solVei" +
					 " JOIN PPG_GESTAO.solicitacao_alteracao sol " +
					 " ON solvei.id_solicitacao = sol.id_solicitacao " +
					 " JOIN PPG_GESTAO.sol_alteracao_situacao status " +
					 " ON sol.id_sol_alt_situacao_atual = status.id_sol_alteracao_situacao " +
					 " LEFT JOIN PPG_PCN.prop_programa propProg " +
					 " ON solvei.id_prop_programa = propprog.id_prop_programa " +
					 " LEFT JOIN PPG_GESTAO.programa_ppg programa " + 
					 " ON propprog.id_programa = programa.id_programa " +
					 " WHERE solvei.id_prop_programa = :idProposta" +
					 " ORDER BY sol.dh_solicitacao DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProposta", idProposta);
		
		List<Object[]> lista = q.getResultList();
		List<SolicitacaoCadastroVeiculo> solicitacoes = new ArrayList<SolicitacaoCadastroVeiculo>();
		
		for (Object[] obj : lista){
			SolicitacaoCadastroVeiculo sol = new SolicitacaoCadastroVeiculo();
			int i = 0;
			sol.setId(((BigDecimal)obj[i++]).longValue());
			sol.getSolicitacao().setNumero(((BigDecimal) obj[i++]).longValue());
			sol.getSolicitacao().setAno(((BigDecimal) obj[i++]).intValue());
			sol.getSolicitacao().setDataSolicitacao((Date) obj[i++]);
			sol.setStatus(new StatusSolicitacao(((BigDecimal) obj[i++]).intValue()));
			String nmProg = (String) obj[i++];
			if (nmProg != null && !nmProg.equals("")){
				sol.getSolicitacao().setPrograma(new Programa());
				sol.getSolicitacao().getPrograma().setNome(nmProg);
			}
				
			
			solicitacoes.add(sol);
		}
		
		return solicitacoes;
	}
	
	/**
	 * Responsável por recuperar os dados de todas as produções de todos os docente de uma proposta.
	 * 
	 * @param producoes
	 * @return
	 */
	public Map<Long, Map<String,String>> recuperaDadosProducoes(Long idProposta){
		String sql = "SELECT p.ID_PROP_PRODUCAO_DOCENTE, " +
				"			 ifp.DS_TITULO_ITEM, " +
				"			 coalesce(li.DS_VALOR_ITEM_LISTA,i.TX_VALOR), " +
				"			 ifp.TX_CAMPO_LATTES " +
				"	  FROM PPG_PCN.PROP_PRODUCAO_DOCENTE p " +
				"		JOIN PPG_PCN.PROP_DOCENTE pd ON pd.ID_PROP_DOCENTE = p.ID_PROP_DOCENTE " +
				"		JOIN PPG_PCN.PROP_PROGRAMA pp ON pp.ID_PROP_PROGRAMA = pd.ID_PROP_PROGRAMA " +
				"		JOIN PPG_PCN.PROP_ITEM_FORM_PROD_DOCENTE i ON p.ID_PROP_PRODUCAO_DOCENTE = i.ID_PROP_PRODUCAO_DOCENTE " +
				"		JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO ifp ON ifp.ID_ITEM_FORMULARIO_PRODUCAO = i.ID_ITEM_FORMULARIO_PRODUCAO " +
				"		LEFT JOIN PPG_ONLINE.LISTA_ITEM li ON (li.ID_LISTA_ITEM = i.ID_VALOR_CLASSE AND li.ID_LISTA = i.ID_LISTA)" +
				"	  WHERE pp.ID_PROP_PROGRAMA = :idProposta " +
				"	  GROUP BY p.ID_PROP_PRODUCAO_DOCENTE, " +
				"			   ifp.DS_TITULO_ITEM, " +
				"			   li.DS_VALOR_ITEM_LISTA, " +
				"			   i.TX_VALOR, " +
				"			   ifp.TX_CAMPO_LATTES " +
				"	  ORDER BY p.ID_PROP_PRODUCAO_DOCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Long, Map<String,String>> result = new HashMap<Long, Map<String,String>>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			long idProducao = parseLong(obj[i++]);
			
			if (!result.containsKey(idProducao))
				result.put(idProducao, new HashMap<String,String>());
			
			String campo = parseString(obj[i++]);
			String valor = parseString(obj[i++]);
			String campoLates = parseString(obj[i++]);
			
			if(ValidatorUtil.isNotEmpty(campoLates))
				if(!result.get(idProducao).containsKey(campoLates))
					result.get(idProducao).put(campoLates, valor);
			else
				if(!result.get(idProducao).containsKey(campo))
					result.get(idProducao).put(campo, valor);
		}
		
		return result;
	}
	
}