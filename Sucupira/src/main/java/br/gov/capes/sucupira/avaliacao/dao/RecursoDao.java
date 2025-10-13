package br.gov.capes.sucupira.avaliacao.dao;

import static br.gov.capes.arq.util.ParserUtil.parseDate;
import static br.gov.capes.arq.util.ParserUtil.parseInteger;
import static br.gov.capes.arq.util.ParserUtil.parseLong;
import static br.gov.capes.arq.util.ParserUtil.parseString;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.hibernate.SQLQuery;
import org.hibernate.Session;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;

@Stateless
public class RecursoDao {

	@Inject
	private EntityManager em;
	
	public long findMaxNumeroSolicitacaoRecursoByAno(int ano){
		
		String sql = "SELECT MAX(NR_RECURSO) FROM PPG_AVALIACAO.RECURSO";
		
		return parseLong(em.createNativeQuery(sql).getSingleResult());
	}

	public List<AreaAvaliacao> findAreaAvaliacaoRecursos(){
		
		String sql = "SELECT " +
					 "		 area.ID_AREA_AVALIACAO, " +
					 "		 area.NM_AREA_AVALIACAO " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	LEFT JOIN (" +
					 "		SELECT recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA, " +
					 "			   areaC.ID_AREA_AVALIACAO " +
					 "		FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma " +
					 "			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +
					 "			JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA" +
					 "			JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
					 "	) recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO" +
					 "	LEFT JOIN (" +
					 "		SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
					 "			   proposta.ID_AREA_AVALIACAO" +
					 "		FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta" +
					 "			JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA" +
					 "			JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA" +
					 "	) recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO" +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON (area.ID_AREA_AVALIACAO = recursoPrograma.ID_AREA_AVALIACAO OR area.ID_AREA_AVALIACAO = recursoProposta.ID_AREA_AVALIACAO) " +
					 "WHERE recurso.ST_RECURSO = :consistente ";
		
		Query q = em.createNativeQuery(sql);
		
		q.setParameter("consistente", StatusRecurso.CONSISTENTE.getTitulo());
		
		List<Object[]> lista = q.getResultList();
		List<AreaAvaliacao> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++]));
			
			if (!resultado.contains(area))
				resultado.add(area);
		}
		
		return resultado;
	}
	
	public List<Recurso> findById(List<Long> ids){
		String sql = "SELECT  recurso.ID_TP_AVALIACAO," +
					 "		  recurso.ID_RECURSO," +
					 "		  recurso.NR_RECURSO," +
					 "		  recurso.AN_RECURSO," +
					 "		  recurso.ID_PERIODO_AVALIACAO," +
					 "		  recurso.CD_PROCESSO_SEI, " +
					 "		  recurso.ST_RECURSO, " +
					 "		  recurso.DT_PUBLICACAO " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "WHERE "+SQLUtil.gerarStringIn("recurso.ID_RECURSO", ids);
		
		Query q = em.createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<Recurso> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			long idTipo = parseLong(obj[i++]);
			
			Recurso r = null;
			
			if (idTipo == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS)
				r = new RecursoAvaliacaoPrograma();
			else if (idTipo == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS)
				r = new RecursoAvaliacaoProposta();
			else
				continue;
			
			r.setTipoAvaliacao(new TipoAvaliacao(idTipo));
			r.setId(parseLong(obj[i++]));
			r.setNumero(parseLong(obj[i++]));
			r.setAno(parseInteger(obj[i++]));
			r.setPeriodoAvaliacao(new PeriodoAvaliacao());
			r.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			r.setNumeroProcessoSei(parseString(obj[i++]));
			r.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			r.setDataPublicacao(parseDate(obj[i++]));
			
			resultado.add(r);
		}
		
		return resultado;
	}
	
	public void update(Recurso recurso, String[] campos, Object[] valores) throws DAOException{
		try{
			String query = "UPDATE PPG_AVALIACAO.RECURSO SET ";

			for ( int i = 0; i < campos.length; i++ ) {
				query += " " + campos[i] + " = :campo" + i + " " ;
				if(i<(campos.length - 1))
					query+=" , ";
			}
			
			query += " WHERE ID_RECURSO = :id ";
			
			Session s = em.unwrap(Session.class);
			SQLQuery q = s.createSQLQuery(query);
			
			for ( int i = 0; i < valores.length; i++ ) {
				q.setParameter("campo"+i, valores[i]);
			}
			
			q.setParameter("id", recurso.getId());
			q.executeUpdate();
			
		}catch(Exception e){
			throw new DAOException(e);
		}
	}
	
	public void delete(Recurso recurso){
		Session s = em.unwrap(Session.class);
		String sql = "DELETE FROM PPG_AVALIACAO.RECURSO WHERE ID_RECURSO = :id";
		s.createSQLQuery(sql).setParameter("id", recurso.getId()).executeUpdate();
		
	}
	
}
