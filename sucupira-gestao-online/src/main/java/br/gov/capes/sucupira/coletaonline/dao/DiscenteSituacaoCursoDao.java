package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;

/**
 * Dao responsável pelas consultas da situação do discente no curso
 * 
 * @author Jusabe Samuel
 *
 */
public class DiscenteSituacaoCursoDao extends GenericDao{
	
	
	public List<DiscenteSituacaoCurso> findByTipoSituacaoDiscente(long idDiscente, long idTipoDiscenteSituacao, Long idDiscenteSituacaoCurso){
		
		String hql = "SELECT sitCurso.id, sitCurso.data FROM DiscenteSituacaoCurso sitCurso " +
					" WHERE sitCurso.discente.id = :idDiscente " +
					" AND sitCurso.discenteSituacao.id = :idTipoDiscenteSituacao ";

        if(idDiscenteSituacaoCurso > 0) {
            hql += " AND  sitCurso.id <> :idDiscenteSituacaoCurso ";
        }


		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("idTipoDiscenteSituacao", idTipoDiscenteSituacao);

        if(idDiscenteSituacaoCurso > 0) {
            q.setParameter("idDiscenteSituacaoCurso", idDiscenteSituacaoCurso);
        }




        List<Object[]> result = q.getResultList();




		
		List<DiscenteSituacaoCurso> situacoes = new ArrayList<DiscenteSituacaoCurso>();
		
		for(Object[] obj: result){
			int i = 0;
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setId((Long)obj[i++]);
			dsc.setData((Date)obj[i++]);
			
			situacoes.add(dsc);
		}

		return situacoes;
	}
	
	
	/**
	 * Retorna a data da ultima matricula do {@link Discente}
	 * 
	 * @param idDiscente
	 * @return
	 */
	public Date findDataMatriculaDiscente(Long idDiscente){		
		String hql = 	" SELECT situacaoCurso.data " +
				
						" FROM DiscenteSituacaoCurso situacaoCurso " +
						" WHERE situacaoCurso.discenteSituacao.id = :idMatricula  " +
						" AND situacaoCurso.discente.id = :idDiscente " +
						" ORDER BY situacaoCurso.dataCadastro DESC ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idMatricula", DiscenteSituacao.MATRICULADO);
		q.setParameter("idDiscente", idDiscente);
		
		@SuppressWarnings("unchecked")
		List<Date> lista = q.getResultList();
		
		if(!lista.isEmpty())
			return lista.get(0);
		
		return 	null;
	}

	/**
	 * Retorna o status de matricula do {@link Discente}
	 * 
	 * @param idDiscente
	 * @return
	 */
	public DiscenteSituacaoCurso findSituacaoMatricula(long idDiscente){
		String hql = 	" SELECT situacaoCurso.id, situacaoCurso.data, situacaoCurso.discente.id, situacaoCurso.dataCadastro, " +
						" discenteSituacao.id, discenteSituacao.denominacao, " +
						" discenteSituacao.codigoValor, discenteSituacao.inPossuiTrabalhoAssociado, " +
						" discenteSituacao.inAssociadoMatricula " +
						
						" FROM DiscenteSituacaoCurso situacaoCurso " +
						" JOIN situacaoCurso.discenteSituacao discenteSituacao " +
						" WHERE discenteSituacao.id = :idMatricula " +
						" AND situacaoCurso.discente.id = :idDiscente " +
						" ORDER BY situacaoCurso.dataCadastro DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idMatricula", DiscenteSituacao.MATRICULADO);
		q.setParameter("idDiscente", idDiscente);
		
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista =  q.getResultList();
		
		if(lista.isEmpty())
			return null;
		
		Object[] obj = lista.get(0);
		
		int i = 0;
		
		DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
		dsc.setDiscenteSituacao(new DiscenteSituacao());
		dsc.setDiscente(new Discente());
		
		dsc.setId((Long)obj[i++]);
		dsc.setData((Date)obj[i++]);
		
		dsc.getDiscente().setId((Long)obj[i++]);
		dsc.setDataCadastro((Date)obj[i++]);

		dsc.getDiscenteSituacao().setId((Long)obj[i++]);
		dsc.getDiscenteSituacao().setDenominacao((String)obj[i++]);
		dsc.getDiscenteSituacao().setCodigoValor((Character)obj[i++]);
		dsc.getDiscenteSituacao().setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
		dsc.getDiscenteSituacao().setInAssociadoMatricula((Boolean)obj[i++]);
		
		return dsc;
	}
	
	/**
	 * Retorna a situação atual do {@link Discente} baseado no id da pessoa e no grau academico
	 * @param idPessoa
	 * @param igual
	 * @param idGrauAcademico
	 * @param idPrograma
	 * @return
	 */
	public List<DiscenteSituacaoCurso> findAtualByPessoaGrauPrograma(long idPessoa, boolean igual, long idGrauAcademico, long idPrograma){
		String hql = 	" SELECT DISTINCT situacaoAtual.id, situacaoAtual.data, " +
						" discenteSituacao.id, discenteSituacao.denominacao, " +
						" discenteSituacao.codigoValor, discenteSituacao.inPossuiTrabalhoAssociado, " +
						" discenteSituacao.inAssociadoMatricula, " +
						" discente.id, discente.dataCadastro, discente.dataExclusao " +
						" FROM Discente discente " +
						" JOIN discente.situacaoAtual situacaoAtual " +
						" JOIN situacaoAtual.discenteSituacao discenteSituacao " +
						" JOIN discente.associacaoIesDiscenteAtual.relacionamento relacionamentoPessoa " +
						" JOIN relacionamentoPessoa.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" WHERE	pessoa.id = :idPessoa " +
						" AND discente.dataExclusao IS NULL " +
						" AND discente.programa.id = :idPrograma " +
						" AND discente.grauAcademico.id " + (igual ? "=" : "<>") + " :idGrauAcademico ";
		
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idGrauAcademico", idGrauAcademico);
		q.setParameter("idPrograma", idPrograma);
		
		List<DiscenteSituacaoCurso> listaDsc = new ArrayList<DiscenteSituacaoCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setDiscenteSituacao(new DiscenteSituacao());
			dsc.setDiscente(new Discente());
			
			dsc.setId((Long)obj[i++]);
			dsc.setData((Date)obj[i++]);
			dsc.getDiscenteSituacao().setId((Long)obj[i++]);
			dsc.getDiscenteSituacao().setDenominacao((String)obj[i++]);
			dsc.getDiscenteSituacao().setCodigoValor((Character)obj[i++]);
			dsc.getDiscenteSituacao().setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
			dsc.getDiscenteSituacao().setInAssociadoMatricula((Boolean)obj[i++]);
			dsc.getDiscente().setId((Long)obj[i++]);
			dsc.getDiscente().setDataCadastro((Date)obj[i++]);
			dsc.getDiscente().setDataExclusao((Date)obj[i++]);
			
			listaDsc.add(dsc);
		}
		
		return listaDsc;
	}
	
	/**
	 * Retorna a situação atual do {@link Discente} baseado no id o discente
	 * @param idDiscente
	 * @return
	 */
	public DiscenteSituacaoCurso findAtualByDiscente(long idDiscente){

		String hql = " SELECT  " +
						" dsc.id, " +
						" dsc.data, " +
						" dsc.dataCadastro, " +
						" dsc.dsEvidenciaAlteracao, "+
						" discenteSituacao.id, " +
						" discenteSituacao.denominacao, " +
						" discenteSituacao.codigoValor, " +
						" discenteSituacao.inPossuiTrabalhoAssociado, " +
						" discenteSituacao.inAssociadoMatricula, " +
						" discente.id, discente.dataCadastro, discente.dataExclusao " +
				 	 " FROM DiscenteSituacaoCurso dsc " +
					 " JOIN dsc.discente discente " +
					 " JOIN dsc.discenteSituacao discenteSituacao " +
					 " WHERE discente.id = :idDiscente " +
					 " ORDER BY dsc.dataCadastro DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		q.setMaxResults(1);
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setDiscenteSituacao(new DiscenteSituacao());
			dsc.setDiscente(new Discente());
			
			dsc.setId((Long)obj[i++]);
			dsc.setData((Date)obj[i++]);
			dsc.setDataCadastro((Date)obj[i++]);
			dsc.setDsEvidenciaAlteracao((String)obj[i++]);
			
			dsc.getDiscenteSituacao().setId((Long)obj[i++]);
			dsc.getDiscenteSituacao().setDenominacao((String)obj[i++]);
			dsc.getDiscenteSituacao().setCodigoValor((Character)obj[i++]);
			dsc.getDiscenteSituacao().setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
			dsc.getDiscenteSituacao().setInAssociadoMatricula((Boolean)obj[i++]);
			dsc.getDiscente().setId((Long)obj[i++]);
			dsc.getDiscente().setDataCadastro((Date)obj[i++]);
			dsc.getDiscente().setDataExclusao((Date)obj[i++]);
			
			return dsc;
		}
		
		return null;
	}
	
	/**
	 * Retorna a situação atual do {@link Discente} baseado no id da pessoa e no ano passados como parâmetro.
	 * @param idDiscente
	 * @param ano
	 * @return
	 */
	public DiscenteSituacaoCurso findByDiscenteAno(long idDiscente, Long ano){

		String hql = " SELECT  " +
						" dsc.id, " +
						" dsc.data, " +
						" dsc.dataCadastro, " +
						" dsc.dsEvidenciaAlteracao, "+
						" discenteSituacao.id, " +
						" discenteSituacao.denominacao, " +
						" discenteSituacao.codigoValor, " +
						" discenteSituacao.inPossuiTrabalhoAssociado, " +
						" discenteSituacao.inAssociadoMatricula, " +
						" discente.id, discente.dataCadastro, discente.dataExclusao " +
				 	 " FROM DiscenteSituacaoCurso dsc " +
					 " JOIN dsc.discente discente " +
					 " JOIN dsc.discenteSituacao discenteSituacao " +
					 " WHERE discente.id = :idDiscente and ( Extract (year from dsc.data) <= :ano)" +
					 " ORDER BY dsc.dataCadastro DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("ano", Integer.parseInt(""+ano));
		q.setMaxResults(1);
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setDiscenteSituacao(new DiscenteSituacao());
			dsc.setDiscente(new Discente());
			
			dsc.setId((Long)obj[i++]);
			dsc.setData((Date)obj[i++]);
			dsc.setDataCadastro((Date)obj[i++]);
			dsc.setDsEvidenciaAlteracao((String)obj[i++]);
			
			dsc.getDiscenteSituacao().setId((Long)obj[i++]);
			dsc.getDiscenteSituacao().setDenominacao((String)obj[i++]);
			dsc.getDiscenteSituacao().setCodigoValor((Character)obj[i++]);
			dsc.getDiscenteSituacao().setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
			dsc.getDiscenteSituacao().setInAssociadoMatricula((Boolean)obj[i++]);
			dsc.getDiscente().setId((Long)obj[i++]);
			dsc.getDiscente().setDataCadastro((Date)obj[i++]);
			dsc.getDiscente().setDataExclusao((Date)obj[i++]);
			
			return dsc;
		}
		
		return null;
	}
	
	public int qtSituacoesByDiscente(long idDiscente){
		String hql = " Select count(dsc.id) from DiscenteSituacaoCurso dsc where dsc.discente.id = :idDiscente ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		return ((Long)q.getSingleResult()).intValue(); 
	}
	
	
	public DiscenteSituacaoCurso findUltimaDataSaidaDiscente(long idDiscente){
		String hql = " SELECT DISTINCT dsc.id, dsc.dataCadastro, " +
				" dsc.data, dsc.dsEvidenciaAlteracao, " +
				
				" situacao.id, situacao.denominacao, " +
				" situacao.sigla, situacao.descricao, " +
				" situacao.dataInicio, situacao.dataFim," +
				" situacao.codigoValor, situacao.inPossuiTrabalhoAssociado, " +
				" situacao.inAssociadoMatricula " +
				
				" FROM DiscenteSituacaoCurso dsc " +
				" JOIN dsc.discenteSituacao situacao " +
				
				" WHERE dsc.discente.id = :idDiscente " +
				" AND situacao.codigoValor = :codigoSaida " +
				" ORDER BY dsc.dataCadastro DESC ";
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("codigoSaida", '-');
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setDiscente(new Discente());
			dsc.setDiscenteSituacao(new DiscenteSituacao());
			
			dsc.setId((Long)obj[i++]);
			dsc.setDataCadastro((Date)obj[i++]);
			dsc.setData((Date)obj[i++]);
			dsc.setDsEvidenciaAlteracao((String)obj[i++]);
			dsc.getDiscente().setId(idDiscente);
			dsc.getDiscenteSituacao().setId((Long)obj[i++]);
			dsc.getDiscenteSituacao().setDenominacao((String)obj[i++]);
			dsc.getDiscenteSituacao().setSigla((String)obj[i++]);
			dsc.getDiscenteSituacao().setDescricao((String)obj[i++]);
			dsc.getDiscenteSituacao().setDataInicio((Date)obj[i++]);
			dsc.getDiscenteSituacao().setDataFim((Date)obj[i++]);
			dsc.getDiscenteSituacao().setCodigoValor((Character)obj[i++]);
			dsc.getDiscenteSituacao().setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
			dsc.getDiscenteSituacao().setInAssociadoMatricula((Boolean)obj[i++]);
			return dsc;
		}
		return null;
	}
	
	/**
	 * Verifica se no hitórico de solitação do discente existe a situação indicada.
	 * 
	 * @param idDiscente
	 * @param tipoSituacao
	 * @return
	 */
	public boolean findSituacaoDiscente(long idDiscente, long idTipoSituacao){
		String hql = 	" SELECT count(DISTINCT dsc.id) " +
						
						" FROM DiscenteSituacaoCurso dsc " +
						" JOIN dsc.discenteSituacao situacao " +
						
						" WHERE dsc.discente.id = :idDiscente " +
						" AND situacao.id = :idTipoSituacao " +
						" ORDER BY dsc.dataCadastro DESC ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("idTipoSituacao", idTipoSituacao);
		
		long result = ((Long)q.getSingleResult()).intValue();
		
		if(ValidatorUtil.isNotEmpty(result))
			return true;
		
		return false;
	}
	
	
	/**
	 * Retorna das as situações do {@link Discente} de forma projetada
	 * 
	 * @param idDiscente
	 * @return
	 */
	public List<DiscenteSituacaoCurso> findAllProjetadoByDiscente(long idDiscente){
		
		String hql = 	" SELECT DISTINCT dsc.id, dsc.dataCadastro, " +
						" dsc.data, dsc.dsEvidenciaAlteracao, " +
						
						" situacao.id, situacao.denominacao, " +
						" situacao.sigla, situacao.descricao, " +
						" situacao.dataInicio, situacao.dataFim," +
						" situacao.codigoValor, situacao.inPossuiTrabalhoAssociado, " +
						" situacao.inAssociadoMatricula " +
						
						" FROM DiscenteSituacaoCurso dsc " +
						" JOIN dsc.discenteSituacao situacao " +
						
						" WHERE dsc.discente.id = :idDiscente " +
						" ORDER BY dsc.dataCadastro DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		
		List<DiscenteSituacaoCurso> situacoes = new ArrayList<DiscenteSituacaoCurso>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setDiscente(new Discente());
			dsc.setDiscenteSituacao(new DiscenteSituacao());
			
			dsc.setId((Long)obj[i++]);
			dsc.setDataCadastro((Date)obj[i++]);
			dsc.setData((Date)obj[i++]);
			dsc.setDsEvidenciaAlteracao((String)obj[i++]);
			dsc.getDiscente().setId(idDiscente);
			dsc.getDiscenteSituacao().setId((Long)obj[i++]);
			dsc.getDiscenteSituacao().setDenominacao((String)obj[i++]);
			dsc.getDiscenteSituacao().setSigla((String)obj[i++]);
			dsc.getDiscenteSituacao().setDescricao((String)obj[i++]);
			dsc.getDiscenteSituacao().setDataInicio((Date)obj[i++]);
			dsc.getDiscenteSituacao().setDataFim((Date)obj[i++]);
			dsc.getDiscenteSituacao().setCodigoValor((Character)obj[i++]);
			dsc.getDiscenteSituacao().setInPossuiTrabalhoAssociado((Boolean)obj[i++]);
			dsc.getDiscenteSituacao().setInAssociadoMatricula((Boolean)obj[i++]);
			
			situacoes.add(dsc);
		}
		
		return situacoes;
	}
	
public DiscenteSituacaoCurso findMaxSituacaoAtualByPessoaPrograma(Long idpessoa, Long idPrograma){
		
		String sql = 	"SELECT MAX(d.ID_DISCENTE) AS ID_DISCENTE_MAX,"+ 
			       "	grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO, "+
			       "	st.ID_TP_DISCENTE_SITUACAO, tp.NM_TP_DISCENTE_SITUACAO"+
			       "	FROM PPG_ONLINE.DISCENTE d"+
			       "	JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = d.ID_PROGRAMA"+
			       "	JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO st ON st.ID_DISCENTE_SITUACAO_CURSO = d.ID_DISCENTE_SIT_CURSO_ATUAL"+
			       "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = d.ID_GRAU_ACADEMICO"+
			       "	JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tp  ON tp.ID_TP_DISCENTE_SITUACAO = st.ID_TP_DISCENTE_SITUACAO"+
			       "	JOIN PPG_ONLINE.DISCENTE_IES dies ON dies.ID_DISCENTE_IES = d.ID_DISCENTE_IES_ATUAL"+ 
			       "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = dies.ID_RELACIONAMENTO"+
			       "	JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL"+
			       "	JOIN CORPORATIVO.PESSOA pd ON pd.ID_PESSOA = papel.ID_PESSOA"+
			       "	WHERE pd.ID_PESSOA = :idpessoa "+
			       "	AND ppg.ID_PROGRAMA = :idPrograma "+
			       "	AND st.ID_TP_DISCENTE_SITUACAO = 1 "+
			       "	GROUP BY grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO,"+ 
			       "	 st.ID_TP_DISCENTE_SITUACAO, tp.NM_TP_DISCENTE_SITUACAO ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idpessoa", idpessoa);
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		DiscenteSituacaoCurso sit = new DiscenteSituacaoCurso();
		for (Object[] obj : lista){
			
			int i = 0;
			
			Long idDiscente = parseLong(obj[i++]);
			sit = new DiscenteSituacaoCurso();
			sit.setDiscente(new Discente());
			sit.getDiscente().setId(idDiscente);
			
			sit.setDiscenteSituacao(new DiscenteSituacao(parseLong(obj[i++])));
			//sit.getDiscenteSituacao().setgrCodigoValor(parseCharacter(obj[i++]));
			sit.getDiscenteSituacao().setDescricao(parseString(obj[i++]));

		}
		
		return sit;
	}
	


	public DiscenteSituacaoCurso findMaximaSituacaoAtualByPessoaPrograma(Long idpessoa, Long idPrograma) {

		String sql = "SELECT MAX(d.ID_DISCENTE) AS ID_DISCENTE_MAX,"
				+ "	grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO, "
				+ "	st.ID_TP_DISCENTE_SITUACAO, tp.NM_TP_DISCENTE_SITUACAO" + "	FROM PPG_ONLINE.DISCENTE d"
				+ "	JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = d.ID_PROGRAMA"
				+ "	JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO st ON st.ID_DISCENTE_SITUACAO_CURSO = d.ID_DISCENTE_SIT_CURSO_ATUAL"
				+ "	JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = d.ID_GRAU_ACADEMICO"
				+ "	JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tp  ON tp.ID_TP_DISCENTE_SITUACAO = st.ID_TP_DISCENTE_SITUACAO"
				+ "	JOIN PPG_ONLINE.DISCENTE_IES dies ON dies.ID_DISCENTE_IES = d.ID_DISCENTE_IES_ATUAL"
				+ "	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = dies.ID_RELACIONAMENTO"
				+ "	JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL"
				+ "	JOIN CORPORATIVO.PESSOA pd ON pd.ID_PESSOA = papel.ID_PESSOA" + "	WHERE pd.ID_PESSOA = :idpessoa "
				+ "	AND ppg.ID_PROGRAMA = :idPrograma " + "	AND st.ID_TP_DISCENTE_SITUACAO = 1 "
				+ "	GROUP BY grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO,"
				+ "	 st.ID_TP_DISCENTE_SITUACAO, tp.NM_TP_DISCENTE_SITUACAO ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idpessoa", idpessoa);
		q.setParameter("idPrograma", idPrograma);

		List<Object[]> lista = q.getResultList();
		DiscenteSituacaoCurso sit = new DiscenteSituacaoCurso();
		for (Object[] obj : lista) {

			

			Long idDiscente = parseLong(obj[0]);
			sit = new DiscenteSituacaoCurso();
			sit.setDiscente(new Discente());
			sit.getDiscente().setId(idDiscente);
			sit.getDiscente().setGrauAcademico(new GrauAcademico());
			sit.getDiscente().getGrauAcademico().setId(parseLong(obj[1]));
			sit.getDiscente().getGrauAcademico().setNome(parseString(obj[2]));
			sit.setDiscenteSituacao(new DiscenteSituacao());
			sit.getDiscenteSituacao().setId(parseLong(obj[3]));
			sit.getDiscenteSituacao().setDescricao(parseString(obj[4]));

		}

		return sit;
	}

}
