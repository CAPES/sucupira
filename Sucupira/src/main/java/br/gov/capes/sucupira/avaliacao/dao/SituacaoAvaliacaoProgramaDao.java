package br.gov.capes.sucupira.avaliacao.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;

public class SituacaoAvaliacaoProgramaDao extends GenericDao {
	
	public SituacaoAvaliacaoPrograma findAtualByAvaliacaoPrograma(long idAvaliacaoPrograma){
		
		String sql = " SELECT situacao.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					 "		  tpSituacao.ID_TP_SITUACAO_AVAL_PROG, " +
					 "		  tpSituacao.DS_TP_SITUACAO_AVAL_PROG, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA, " +
					 "		  situacao.DH_CADASTRO, " +
					 "		  situacao.DS_SITUACAO_AVALIACAO_PROGRAMA," +
					 "		  situacao.ID_AVALIACAO_PROGRAMA " +
					 " FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_AVAL_PROG = situacao.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = situacao.ID_PESSOA_FISICA " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma ON avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA = situacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " WHERE avalPrograma.ID_AVALIACAO_PROGRAMA = :avaliacaoPrograma";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("avaliacaoPrograma", idAvaliacaoPrograma);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;

			SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
			situacao.setId(parseLong(obj[i++]));
			situacao.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			situacao.setPessoaFisica(new PessoaFisica(parseLong(obj[i++])));
			situacao.getPessoaFisica().setNmPessoa(parseString(obj[i++]));
			situacao.setDataCadastro(parseDate(obj[i++]));
			situacao.setDescricao(parseString(obj[i++]));
			situacao.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));

			return situacao;
		} catch (NoResultException nre) {
			return null;
		}
		
	}
	
	public Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> findAtualByAvaliacaoPrograma(List<AvaliacaoPrograma> avaliacaoPrograma){
		
		String sql = " SELECT avalPrograma.ID_AVALIACAO_PROGRAMA, " +
					 "		  situacao.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					 "		  tpSituacao.ID_TP_SITUACAO_AVAL_PROG, " +
					 "		  tpSituacao.DS_TP_SITUACAO_AVAL_PROG, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA, " +
					 "		  situacao.DH_CADASTRO, " +
					 "		  situacao.DS_SITUACAO_AVALIACAO_PROGRAMA " +
					 " FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_AVAL_PROG = situacao.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = situacao.ID_PESSOA_FISICA " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma ON avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA = situacao.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " WHERE "+SQLUtil.gerarStringInPersistDB("avalPrograma.ID_AVALIACAO_PROGRAMA", avaliacaoPrograma);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> resultado = new HashMap<AvaliacaoPrograma, SituacaoAvaliacaoPrograma>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			AvaliacaoPrograma programa = new AvaliacaoPrograma(parseLong(obj[i++]));
			if (!resultado.containsKey(programa)){
				
				SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
				situacao.setId(parseLong(obj[i++]));
				situacao.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
				situacao.setPessoaFisica(new PessoaFisica(parseLong(obj[i++])));
				situacao.getPessoaFisica().setNmPessoa(parseString(obj[i++]));
				situacao.setDataCadastro(parseDate(obj[i++]));
				situacao.setDescricao(parseString(obj[i++]));
				
				resultado.put(programa, situacao);
			}
			
		}
		
		return resultado;
		
	}
	
	public SituacaoAvaliacaoPrograma findAnteriorByAvaliacaoPrograma(Long idAvaliacaoPrograma){
		
		String sql = " SELECT situacao.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					 "		  tpSituacao.ID_TP_SITUACAO_AVAL_PROG, " +
					 "		  tpSituacao.DS_TP_SITUACAO_AVAL_PROG, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA, " +
					 "		  situacao.DH_CADASTRO, " +
					 "		  situacao.DS_SITUACAO_AVALIACAO_PROGRAMA, " +
					 "		  situacao.ID_AVALIACAO_PROGRAMA " +
					 " FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_AVAL_PROG = situacao.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = situacao.ID_PESSOA_FISICA " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma ON avalPrograma.ID_AVALIACAO_PROGRAMA = situacao.ID_AVALIACAO_PROGRAMA " +
					 " WHERE avalPrograma.ID_AVALIACAO_PROGRAMA = :avaliacaoPrograma "+
					 "	AND situacao.ID_SITUACAO_AVALIACAO_PROGRAMA <> avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " ORDER BY situacao.DH_CADASTRO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("avaliacaoPrograma", idAvaliacaoPrograma);
		q.setMaxResults(1);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			int i = 0;

			SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
			situacao.setId(parseLong(obj[i++]));
			situacao.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
			situacao.setPessoaFisica(new PessoaFisica(parseLong(obj[i++])));
			situacao.getPessoaFisica().setNmPessoa(parseString(obj[i++]));
			situacao.setDataCadastro(parseDate(obj[i++]));
			situacao.setDescricao(parseString(obj[i++]));
			situacao.setAvaliacaoPrograma(new AvaliacaoPrograma(parseLong(obj[i++])));

			return situacao;
		} catch (NoResultException nre) {
			return null;
		}
		
	}
	
	public Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> findAnteriorByAvaliacaoPrograma(List<AvaliacaoPrograma> avaliacaoPrograma){
		
		String sql = " SELECT avalPrograma.ID_AVALIACAO_PROGRAMA, " +
					 "		  situacao.ID_SITUACAO_AVALIACAO_PROGRAMA, " +
					 "		  tpSituacao.ID_TP_SITUACAO_AVAL_PROG, " +
					 "		  tpSituacao.DS_TP_SITUACAO_AVAL_PROG, " +
					 "		  pessoa.ID_PESSOA, " +
					 "		  pessoa.NM_PESSOA, " +
					 "		  situacao.DH_CADASTRO, " +
					 "		  situacao.DS_SITUACAO_AVALIACAO_PROGRAMA " +
					 " FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA situacao " +
					 "	JOIN PPG_AVALIACAO.TP_SITUACAO_AVALIACAO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_AVAL_PROG = situacao.ID_TP_SITUACAO_AVAL_PROG " +
					 "	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = situacao.ID_PESSOA_FISICA " +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA avalPrograma ON avalPrograma.ID_AVALIACAO_PROGRAMA = situacao.ID_AVALIACAO_PROGRAMA " +
					 " WHERE "+SQLUtil.gerarStringInPersistDB("avalPrograma.ID_AVALIACAO_PROGRAMA", avaliacaoPrograma)+
					 "	AND situacao.ID_SITUACAO_AVALIACAO_PROGRAMA <> avalPrograma.ID_SITUACAO_AVALIACAO_PROGRAMA " +
					 " ORDER BY situacao.DH_CADASTRO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<AvaliacaoPrograma, SituacaoAvaliacaoPrograma> resultado = new HashMap<AvaliacaoPrograma, SituacaoAvaliacaoPrograma>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			AvaliacaoPrograma programa = new AvaliacaoPrograma(parseLong(obj[i++]));
			if (!resultado.containsKey(programa)){
				
				SituacaoAvaliacaoPrograma situacao = new SituacaoAvaliacaoPrograma();
				situacao.setId(parseLong(obj[i++]));
				situacao.setTipo(new TipoSituacaoAvaliacaoPrograma(parseLong(obj[i++]), parseString(obj[i++])));
				situacao.setPessoaFisica(new PessoaFisica(parseLong(obj[i++])));
				situacao.getPessoaFisica().setNmPessoa(parseString(obj[i++]));
				situacao.setDataCadastro(parseDate(obj[i++]));
				situacao.setDescricao(parseString(obj[i++]));
				
				resultado.put(programa, situacao);
			}
			
		}
		
		return resultado;
		
	}
	
	public boolean isExisteSituacaoHistorico(long idPrograma, long idPeriodo, long idTpSituacao){
		
		String sql = " SELECT COUNT(sit.ID_SITUACAO_AVALIACAO_PROGRAMA) " +
					 " FROM PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sit" +
					 "	JOIN PPG_AVALIACAO.AVALIACAO_PROGRAMA aval ON aval.ID_AVALIACAO_PROGRAMA = sit.ID_AVALIACAO_PROGRAMA" +
					 " WHERE aval.ID_PROGRAMA = :idPrograma " +
					 "	AND aval.ID_PERIODO_AVALIACAO = :idPeriodo " +
					 "	AND sit.ID_TP_SITUACAO_AVAL_PROG = :tpSituacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idPeriodo", idPeriodo);
		q.setParameter("tpSituacao", idTpSituacao);
		
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public Map<AvaliacaoPrograma, Boolean> isExisteSituacaoHistorico(List<Long> idsAvaliacao, long idTpSituacao){
		
		String sql = " SELECT aval.ID_AVALIACAO_PROGRAMA, sit.ID_SITUACAO_AVALIACAO_PROGRAMA  " +
					 " FROM PPG_AVALIACAO.AVALIACAO_PROGRAMA aval" +
					 "	LEFT JOIN PPG_AVALIACAO.SITUACAO_AVALIACAO_PROGRAMA sit ON aval.ID_AVALIACAO_PROGRAMA = sit.ID_AVALIACAO_PROGRAMA" +
					 " WHERE " + SQLUtil.gerarStringIn("aval.ID_AVALIACAO_PROGRAMA", idsAvaliacao) +
					 "	AND sit.ID_TP_SITUACAO_AVAL_PROG = :tpSituacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpSituacao", idTpSituacao);
		
		List<Object[]> lista = q.getResultList();
		Map<AvaliacaoPrograma, Boolean> resultado = new HashMap<AvaliacaoPrograma, Boolean>();
		
		for (Object[] obj : lista){
			resultado.put(new AvaliacaoPrograma(parseLong(obj[0])), ValidatorUtil.isNotEmpty(obj[1]) ? true : false);
		}
		
		return resultado;
	}
}
