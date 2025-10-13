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
import br.gov.capes.eleicao.dominio.Eleitor;
import br.gov.capes.eleicao.dominio.GrupoEleitor;
import scala.collection.mutable.StringBuilder;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class DefinirPublicoDao extends GenericDao {
	
	public List<Eleitor> findPublicoByIdGruposEvento(List<Long> idsGrupos, long idEvento){
		
		String sql = " SELECT eleitor.id_pessoa_eleitor, eleitor.dh_cadastro, eleitor.id_grupo_eleitor, pessoa.id_pessoa, pessoa.nm_pessoa " +
					 " FROM ppg_eleicao.pessoa_eleitor eleitor " +
					 " JOIN CORPORATIVO.PESSOA pessoa ON eleitor.id_pessoa_fisica = pessoa.id_pessoa " +
					 " WHERE eleitor.id_evento_indicacao = :idEvento " +
					 " AND eleitor.IN_ATIVO = :true AND " + SQLUtil.gerarStringIn("eleitor.id_grupo_eleitor", idsGrupos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("true", Boolean.TRUE);
		q.setParameter("idEvento", idEvento);
		
		List<Eleitor> eleitores = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			Eleitor e = new Eleitor();
			
			int i = 0;
			
			e.setId(((BigDecimal) obj[i++]).longValue());
			e.setDataCadastro((Date) obj[i++]);
			e.setGrupo(new GrupoEleitor());
			e.getGrupo().setId(((BigDecimal) obj[i++]).longValue());
			e.setPessoa(new PessoaFisica(((BigDecimal) obj[i++]).longValue()));
			e.getPessoa().setNmPessoa((String) obj[i++]);
			
			eleitores.add(e);
			
		}
		
		return eleitores;
	}
	
	public List<GrupoEleitor> findGruposEleitoresByIdEvento(long idEvento){
		
		String sql = " SELECT distinct ID_GRUPO_ELEITOR, NM_GRUPO_ELEITOR " +
					 " FROM PPG_ELEICAO.GRUPO_ELEITOR " +
					 " WHERE ID_GRUPO_ELEITOR IN ( " +
					 "SELECT ID_GRUPO_ELEITOR FROM PPG_ELEICAO.PESSOA_ELEITOR WHERE ID_EVENTO_INDICACAO = :idEvento AND IN_ATIVO = :true) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("true", Boolean.TRUE);
		
		List<GrupoEleitor> grupos = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			GrupoEleitor g = new GrupoEleitor();
			
			g.setId(((BigDecimal) obj[i++]).longValue());
			g.setNome((String) obj[i++]);
			
			grupos.add(g);
			
		}
		
		return grupos;
		
	}

	
	public List<GrupoEleitor> findAll(GrupoEleitor objConsulta, PaginacaoListagem paginacao){
		
		StringBuilder select = new StringBuilder("select id_grupo_eleitor,nm_grupo_eleitor,ds_grupo_eleitor, ds_consulta,qt_min_indicacoes,  ");
		select.append(" qt_max_indicacoes, qt_docente_mesmo_programa , ds_usuario_ultima_alteracao , dh_cadastro , dh_ultima_alteracao ");
		
		StringBuilder from = new StringBuilder(" from  PPG_ELEICAO.GRUPO_ELEITOR where IN_ATIVO = :true  ");
		
		if(objConsulta.getNome() != null && objConsulta.getNome().trim().compareToIgnoreCase("") != 0)
			from.append(" and UPPER(nm_grupo_eleitor) like UPPER(:nomeGrupo) ");
		
		if(objConsulta.getDescricao() != null && objConsulta.getDescricao().trim().compareToIgnoreCase("") != 0)
			from.append(" and UPPER(ds_grupo_eleitor) like UPPER(:descGrupo) ");
		
		
		from.append(" order by nm_grupo_eleitor asc");
		
		Query q = getEntityManager().createNativeQuery(select.toString() + from.toString());
		
		q.setParameter("true", Boolean.TRUE);
		
		if(objConsulta.getNome() != null && objConsulta.getNome().trim().compareToIgnoreCase("") != 0)
			q.setParameter("nomeGrupo","%"+objConsulta.getNome().toUpperCase()+"%");
		
		if(objConsulta.getDescricao() != null && objConsulta.getDescricao().trim().compareToIgnoreCase("") != 0)
			q.setParameter("descGrupo","%"+objConsulta.getDescricao().toUpperCase()+"%");
		
		
		
		
		List<GrupoEleitor> grupos = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			GrupoEleitor g = new GrupoEleitor();
			
			g.setId(((BigDecimal) obj[i++]).longValue());
			g.setNome((String) obj[i++]);
			g.setDescricao((String) obj[i++]);
			g.setConsulta((String) obj[i++]);
			
			BigDecimal qtMin = ((BigDecimal) obj[i++]);
			g.setQtdMinIndicacoes(qtMin != null ? qtMin.intValue() : 0);
			
			
			BigDecimal qtMax = ((BigDecimal) obj[i++]);
			g.setQtdMaxIndicacoes(qtMax != null ? qtMax.intValue() : 0);
			
			BigDecimal qtDoc = ((BigDecimal) obj[i++]);
			g.setQtdMaxDocenteMesmoPrograma(qtDoc != null ? qtDoc.intValue() : 0);
			
			g.setDsUsuarioUltimaAlteracao((String) obj[i++]);
			g.setDataCadastro((Date) obj[i++]);
			g.setDhUltimaAlteracao((Date) obj[i++]);
			
			grupos.add(g);
			
		}
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery(" SELECT count( distinct id_grupo_eleitor) " + from.toString());
			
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
