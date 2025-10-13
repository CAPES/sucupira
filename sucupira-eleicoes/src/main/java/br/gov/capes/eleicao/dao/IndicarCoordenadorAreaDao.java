package br.gov.capes.eleicao.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.eleicao.dominio.Indicacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por realizar as consultas que diz respeito às indicações de coordenador de área.
 *
 * @author Thalisson Muriel
 *
 */
public class IndicarCoordenadorAreaDao extends GenericDao{
	
	/**
	 * Verifica se um determinado eleitor já realizou sua indicação.
	 * 
	 * @param idEleitor
	 * @return
	 */
	public boolean existeIndicacaoByEleitor(long idEleitor){
		try {
			String sql = "SELECT COUNT(indicacao.id_indicacao) " +
					" FROM ppg_eleicao.indicacao indicacao " +
					" WHERE indicacao.id_pessoa_eleitor = :idEleitor";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idEleitor", idEleitor);
			
			Long indicacoes = parseLong(q.getSingleResult());
			
			return indicacoes > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se um determinado eleitor já realizou sua indicação.
	 * 
	 * @param idEleitor
	 * @return
	 */
	public Indicacao findByEventoEleitor(long idEvento, long idEleitor, long idElegivel){
		try {
			String hql = "SELECT indicacao " +
					"FROM Indicacao indicacao " +
					"WHERE indicacao.eventoIndicacao.id = :idEvento " +
					"AND indicacao.eleitor.id = :idEleitor " +
					"AND indicacao.elegivel.id = :idElegivel";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			q.setParameter("idEleitor", idEleitor);
			q.setParameter("idElegivel", idElegivel);
			
			Indicacao indicacao = (Indicacao) q.getSingleResult();
			
			return indicacao;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public List<Long> findIdsByEleitores(List<Long> idsEleitores){
		
		String sql = " SELECT ID_INDICACAO " +
					 " FROM PPG_ELEICAO.INDICACAO " +
					 " WHERE " + SQLUtil.gerarStringIn("id_pessoa_eleitor", idsEleitores);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		return q.getResultList();
		
	}
	
	public List<Programa> findProgramasByIdPessoaCoordenador(long idPessoa){
		
		String sql = " select distinct programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, areaAval.ID_AREA_AVALIACAO, areaAval.NM_AREA_AVALIACAO " +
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
		
		List<Programa> programas = new ArrayList<Programa>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			Programa p = new Programa();
			p.setAreaConhecimento(new AreaConhecimento());
			p.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			
			p.setId(parseLong(obj[i++]));
			p.setNome(parseString(obj[i++]));
			p.setCodigo(parseString(obj[i++]));
			p.getAreaConhecimento().getAreaAvaliacao().setId(parseLong(obj[i++]));
			p.getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			programas.add(p);
		}
		
		return programas;
		
	}
	
}