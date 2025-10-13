package br.gov.capes.eleicao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.eleicao.dominio.Elegivel;
import br.gov.capes.eleicao.dominio.GrupoElegivel;
import scala.collection.mutable.StringBuilder;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class DefinirIndicaveisDao extends GenericDao {
	
	public List<Elegivel> findElegiveisByIdGruposEvento(List<Long> idsGrupos, long idEvento){
		
		String sql = " SELECT elegivel.ID_PESSOA_ELEGIVEL, elegivel.DH_CADASTRO, elegivel.id_grupo_elegivel, pessoa.id_pessoa, pessoa.nm_pessoa " +		
					 " FROM PPG_ELEICAO.PESSOA_ELEGIVEL elegivel " +
					 " JOIN CORPORATIVO.PESSOA pessoa ON elegivel.id_pessoa_fisica = pessoa.id_pessoa " +
					 " WHERE elegivel.id_evento_indicacao = :idEvento " +
					 " AND elegivel.IN_ATIVO = :true AND " + SQLUtil.gerarStringIn("elegivel.id_grupo_elegivel", idsGrupos);
	
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("true", Boolean.TRUE);
		q.setParameter("idEvento", idEvento);
		
		List<Elegivel> elegiveis = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			Elegivel e = new Elegivel();
			
			int i = 0;
			
			e.setId(((BigDecimal) obj[i++]).longValue());
			e.setDataCadastro((Date) obj[i++]);
			e.setGrupo(new GrupoElegivel());
			e.getGrupo().setId(((BigDecimal) obj[i++]).longValue());
			e.setPessoa(new PessoaFisica(((BigDecimal) obj[i++]).longValue()));
			e.getPessoa().setNmPessoa((String) obj[i++]);
			
			elegiveis.add(e);
			
		}
	
		return elegiveis;
	}
	
	public List<GrupoElegivel> findGruposElegiveisByIdEvento(long idEvento){
		
		String sql = " SELECT distinct ID_GRUPO_ELEGIVEL, NM_GRUPO_ELEGIVEL " +
					 " FROM PPG_ELEICAO.GRUPO_ELEGIVEL " +
					 " WHERE ID_GRUPO_ELEGIVEL IN ( " +
					 "SELECT ID_GRUPO_ELEGIVEL FROM PPG_ELEICAO.PESSOA_ELEGIVEL WHERE ID_EVENTO_INDICACAO = :idEvento AND IN_ATIVO = :true) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("true", Boolean.TRUE);
		
		List<GrupoElegivel> grupos = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			GrupoElegivel g = new GrupoElegivel();
			
			g.setId(((BigDecimal) obj[i++]).longValue());
			g.setNome((String) obj[i++]);
			
			grupos.add(g);
			
		}
		
		return grupos;
		
	}

	public List<GrupoElegivel> findAll(GrupoElegivel objConsulta,PaginacaoListagem paginacao){
		
		StringBuilder sql = new StringBuilder("select id_grupo_elegivel,nm_grupo_elegivel,ds_grupo_elegivel, ds_consulta, ");
		sql.append(" ds_usuario_ultima_alteracao , dh_cadastro , dh_ultima_alteracao ");

		StringBuilder from = new StringBuilder(" from  PPG_ELEICAO.GRUPO_ELEGIVEL where IN_ATIVO = :true  ");
		
		if(objConsulta.getNome() != null && objConsulta.getNome().trim().compareToIgnoreCase("") != 0)
			from.append(" and UPPER(nm_grupo_elegivel) like UPPER(:nomeGrupo) ");
		
		
		if(objConsulta.getDescricao() != null && objConsulta.getDescricao().trim().compareToIgnoreCase("") != 0)
			from.append(" and UPPER(ds_grupo_elegivel) like UPPER(:descGrupo) ");
		
		
		from.append(" order by nm_grupo_elegivel asc ");
		
		
		Query q = getEntityManager().createNativeQuery(sql.toString() + from.toString());
		q.setParameter("true", Boolean.TRUE);
		
		if(objConsulta.getNome() != null && objConsulta.getNome().trim().compareToIgnoreCase("") != 0)
			q.setParameter("nomeGrupo","%"+objConsulta.getNome().toUpperCase()+"%");
		
		if(objConsulta.getDescricao() != null && objConsulta.getDescricao().trim().compareToIgnoreCase("") != 0)
			q.setParameter("descGrupo","%"+objConsulta.getDescricao().toUpperCase()+"%");
		
		List<GrupoElegivel> grupos = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			GrupoElegivel g = new GrupoElegivel();
			
			g.setId(((BigDecimal) obj[i++]).longValue());
			g.setNome((String) obj[i++]);
			g.setDescricao((String) obj[i++]);
			g.setConsulta((String) obj[i++]);
			g.setDsUsuarioUltimaAlteracao((String) obj[i++]);
			g.setDataCadastro((Date) obj[i++]);
			g.setDhUltimaAlteracao((Date) obj[i++]);
			
			grupos.add(g);
			
		}
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery(" SELECT count( distinct id_grupo_elegivel) "  + from.toString());
			
			count.setParameter("true", Boolean.TRUE);
			
			if(objConsulta.getNome() != null && objConsulta.getNome().trim().compareToIgnoreCase("") != 0)
				count.setParameter("nomeGrupo",objConsulta.getNome().toUpperCase());
			
			if(objConsulta.getDescricao() != null && objConsulta.getDescricao().trim().compareToIgnoreCase("") != 0)
				count.setParameter("descGrupo",objConsulta.getDescricao().toUpperCase());
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		return grupos;
	}




}
