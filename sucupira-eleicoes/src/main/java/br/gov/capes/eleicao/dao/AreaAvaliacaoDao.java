package br.gov.capes.eleicao.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class AreaAvaliacaoDao extends GenericDao{
	
	/**
	 * Recupera a área de avaliação do programa.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<AreaAvaliacao> findByPessoa(long idPessoa){
		String sql = "SELECT DISTINCT area.id_area_avaliacao, area.nm_area_avaliacao " +
				"FROM corporativo.pessoa pessoa " +
				"JOIN corporativo.papel_pessoa papel " +
				"	ON papel.id_pessoa = pessoa.id_pessoa " +
				"JOIN corporativo.relacionamento_pessoa relPessoa " +
				"	ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
				"JOIN ppg_online.docente docente " +
				"	ON relPessoa.id_relacionamento = docente.id_relacionamento " +
				"JOIN ppg_online.docente_categoria dc " +
				"	ON dc.id_docente = docente.id_docente " +
				"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
				"	ON programaIes.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
				"JOIN ppg_gestao.programa_ppg programa " +
				"	ON programa.id_programa = programaIes.id_programa " +
				"JOIN corporativo.area_conhecimento areaConhecimento " +
				"	ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " +
				"JOIN corporativo.area_avaliacao area " +
				"	ON areaConhecimento.id_area_avaliacao = area.id_area_avaliacao " +
				"WHERE pessoa.id_pessoa = :idPessoa " +
				"ORDER BY area.nm_area_avaliacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera a área de avaliação do programa.
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<AreaAvaliacao> findAreasBySociedade(long idPessoa){
		String sql = "SELECT DISTINCT area.id_area_avaliacao, area.nm_area_avaliacao "+
				" FROM corporativo.pessoa pessoa "+
				" JOIN corporativo.papel_pessoa papel "+ 
				"	ON papel.id_pessoa = pessoa.id_pessoa "+
                " JOIN corporativo.relacionamento_pessoa rel "+
                " ON rel.id_sub_papel = papel.id_papel_pessoa "+
				" JOIN instituicao.sociedade_cientifica s "+ 
				" 	ON rel.id_super_papel = s.id_papel_pessoa "+ 
				" JOIN instituicao.sociedade_cientifica_area_aval sa "+ 
				"	ON sa.id_sociedade_cientifica = s.id_sociedade_cientifica "+ 
				" JOIN corporativo.area_avaliacao area "+ 
				"	ON sa.id_area_avaliacao = area.id_area_avaliacao "+ 
				" WHERE pessoa.id_pessoa = :idPessoa "+ 
				" ORDER BY area.nm_area_avaliacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			areas.add(area);
		}
		
		return areas;
	}
	
	public List<AreaAvaliacao> findAreaCoordProgramaByIdPessoa(long idPessoa){
		
		String sql = " select distinct areaAval.ID_AREA_AVALIACAO, areaAval.NM_AREA_AVALIACAO " +
					 " FROM corporativo.relacionamento_programa_ies cp " + 
					 " JOIN ppg_gestao.programa_ppg programa 	ON cp.id_programa_snpg = programa.id_programa " + 
					 " JOIN corporativo.area_conhecimento areaConhecimento 	ON programa.id_area_conhecimento_atual = areaConhecimento.id_area_conhecimento " + 
					 " JOIN corporativo.relacionamento_pessoa relacionamento 	ON cp.id_relacionamento = relacionamento.id_relacionamento " + 
					 " JOIN corporativo.relacionamento_ocorrencia ocorrencia 	ON relacionamento.id_relacionamento = ocorrencia.id_relacionamento " + 
					 " JOIN corporativo.papel_pessoa subPapel 	ON relacionamento.id_sub_papel = subPapel.id_papel_pessoa " +
					 " JOIN corporativo.pessoa pessoa 	ON subPapel.id_pessoa = pessoa.id_pessoa " +
					 " JOIN corporativo.tipo_papel_pessoa tipoPapel 	ON subPapel.id_tipo_papel = tipoPapel.id_tipo_papel " + 
					 " JOIN CORPORATIVO.AREA_AVALIACAO areaAval ON areaConhecimento.ID_AREA_AVALIACAO = areaAval.ID_AREA_AVALIACAO " +
					 " JOIN corporativo.papel_pessoa superPapel ON relacionamento.id_super_papel = superPapel.id_papel_pessoa " + 
					 " JOIN corporativo.pessoa pessoaIes  ON superPapel.id_pessoa = pessoaIes.id_pessoa " + 
					 " JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON (progIes.ID_PROGRAMA = programa.id_programa AND progIes.ID_INSTITUICAO_ENSINO = pessoaIes.ID_PESSOA ) " +
					 " WHERE pessoa.id_pessoa = :idPessoa "+
					 " AND progIes.IN_IES_PRINCIPAL = :ativo " +
					 " AND cp.dt_inicio_vigencia <= :data " + 
					 " AND ( 	cp.dt_fim_vigencia >= :data 	OR cp.dt_fim_vigencia IS NULL  ) " +  
					 " AND " + SQLUtil.gerarStringIn("tipoPapel.id_tipo_papel", 	TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA, 
								TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("ativo", true);
		q.setParameter("data", new Date());
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			areas.add(area);
		}
		
		return areas;
		
	}
	
}