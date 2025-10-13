package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dao;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.TipoMigracaoPrograma;

@Stateless
public class MigracaoProgramaDao extends GenericDao {

	@Inject
	private EntityManager em;
	
	public List<MigracaoPrograma> findGeral(long idIesOrigem, long idProgramaOrigem, long idCursoOrigem, long idIesDestino, long idProgramaDestino, 
			TipoMigracaoPrograma tipo, long idAreaAvaliacaoDestino, long idAreaAvaliacaoOrigem, PaginacaoListagem paginacao){

		return findGeral(0, idIesOrigem, idProgramaOrigem, idCursoOrigem, idIesDestino, idProgramaDestino, tipo, idAreaAvaliacaoDestino, idAreaAvaliacaoOrigem, paginacao);
	}
	
	private List<MigracaoPrograma> findGeral(long idMigracao, long idIesOrigem, long idProgramaOrigem, long idCursoOrigem, long idIesDestino, long idProgramaDestino, 
			TipoMigracaoPrograma tipo, long idAreaAvaliacaoDestino, long idAreaAvaliacaoOrigem, PaginacaoListagem paginacao){
		String projecao = " SELECT m ";
		String base = " FROM MigracaoPrograma m " +
					  " join m.programaOrigem ppgOrigem " +
					  " join ppgOrigem.areaConhecimento aco " +
					  " join aco.areaAvaliacao aao " +
					  " join m.programaDestino ppgDestino" +
					  " join ppgOrigem.areaConhecimento acd " +
					  " join acd.areaAvaliacao aad " +
					  " WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(idMigracao))
			base += "	AND m.id != :idMigracao ";
		
		if (ValidatorUtil.isNotEmpty(idIesOrigem))
			base += "	AND m.iesOrigem.id = :idIesOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idProgramaOrigem))
			base += "	AND m.programaOrigem.id = :idProgramaOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idIesDestino))
			base += "	AND m.iesDestino.id = :idIesDestino ";
		
		if (ValidatorUtil.isNotEmpty(tipo))
			base += "	AND m.tipo = :tipo ";
		
		if (ValidatorUtil.isNotEmpty(idCursoOrigem))
			base += " AND m.cursoOrigem.id = :idCursoOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idProgramaDestino))
			base += " AND m.programaDestino.id = :idProgramaDestino ";
		
		if(idAreaAvaliacaoDestino > 0)
			base += " AND aad.id = :idAreaAvaliacaoDestino ";
		
		if(idAreaAvaliacaoOrigem > 0)
			base += " AND aao.id = :idAreaAvaliacaoOrigem ";
		
		base += " ORDER BY m.iesOrigem.nmPessoa, ppgOrigem.nome ";
		
		Query q = em.createQuery(projecao+base);
		
		if (ValidatorUtil.isNotEmpty(idMigracao))
			q.setParameter("idMigracao", idMigracao);
		
		if (ValidatorUtil.isNotEmpty(idIesOrigem))
			q.setParameter("idIesOrigem", idIesOrigem);
		
		if (ValidatorUtil.isNotEmpty(idProgramaOrigem))
			q.setParameter("idProgramaOrigem", idProgramaOrigem);
		
		if (ValidatorUtil.isNotEmpty(idIesDestino))
			q.setParameter("idIesDestino", idIesDestino);
		
		if (ValidatorUtil.isNotEmpty(tipo))
			q.setParameter("tipo", tipo);
		
		if (ValidatorUtil.isNotEmpty(idCursoOrigem))
			q.setParameter("idCursoOrigem", idCursoOrigem);
		
		if (ValidatorUtil.isNotEmpty(idProgramaDestino))
			q.setParameter("idProgramaDestino", idProgramaDestino);
		
		if(idAreaAvaliacaoDestino > 0)
			q.setParameter("idAreaAvaliacaoDestino", idAreaAvaliacaoDestino);
		
		if(idAreaAvaliacaoOrigem > 0)
			q.setParameter("idAreaAvaliacaoOrigem", idAreaAvaliacaoOrigem);
		
		if (paginacao != null) {
			
			paginacao.setTotalRegistros(quantidadeMigracao(idMigracao, idIesOrigem, idProgramaOrigem, idCursoOrigem, idIesDestino, idProgramaDestino, tipo, idAreaAvaliacaoDestino, idAreaAvaliacaoOrigem));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		return q.getResultList();
	}
	/**
	 * Verifica se existe alguma migração realizada para os parametros informados.
	 * @param idMigracao - Identificador da migração para exclusão
	 * @param idIesOrigem
	 * @param idProgramaOrigem
	 * @param idCursoOrigem
	 * @param idIesDestino
	 * @param idProgramaDestino
	 * @param tipo
	 * @return
	 */
	public boolean existeMigracao(long idMigracao, long idIesOrigem, long idProgramaOrigem, long idCursoOrigem, long idIesDestino, 
			long idProgramaDestino, TipoMigracaoPrograma tipo){
		return quantidadeMigracao(idMigracao,idIesOrigem, idProgramaOrigem, idCursoOrigem, idIesDestino, idProgramaDestino, tipo, 0l, 0l) > 0;
	}
	
	public Integer quantidadeMigracao(long idIesOrigem, long idProgramaOrigem, long idCursoOrigem, long idIesDestino, long idProgramaDestino, TipoMigracaoPrograma tipo){
		return quantidadeMigracao(0,idIesOrigem, idProgramaOrigem, idCursoOrigem, idIesDestino, idProgramaDestino, tipo, 0l, 0l);
	}
	
	private Integer quantidadeMigracao(long idMigracao, long idIesOrigem, long idProgramaOrigem, long idCursoOrigem, long idIesDestino, 
			long idProgramaDestino, TipoMigracaoPrograma tipo, long idAreaAvaliacaoDestino, long idAreaAvaliacaoOrigem){
		String projecao = " SELECT COUNT(m) "; 
		String base = " FROM MigracaoPrograma m " +
					  " join m.programaOrigem ppgOrigem " +
					  " join ppgOrigem.areaConhecimento aco " +
					  " join aco.areaAvaliacao aao " +
					  " join m.programaDestino ppgDestino" +
					  " join ppgOrigem.areaConhecimento acd " +
					  " join acd.areaAvaliacao aad " +
					  " WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(idMigracao))
			base += "	AND m.id != :idMigracao ";
		
		if (ValidatorUtil.isNotEmpty(idIesOrigem))
			base += "	AND m.iesOrigem.id = :idIesOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idProgramaOrigem))
			base += "	AND m.programaOrigem.id = :idProgramaOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idIesDestino))
			base += "	AND m.iesDestino.id = :idIesDestino ";
		
		if (ValidatorUtil.isNotEmpty(tipo))
			base += "	AND m.tipo = :tipo ";
		
		if (ValidatorUtil.isNotEmpty(idCursoOrigem))
			base += " AND m.cursoOrigem.id = :idCursoOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idProgramaDestino))
			base += " AND m.programaDestino.id = :idProgramaDestino ";
		
		if(idAreaAvaliacaoDestino > 0)
			base += " AND aad.id = :idAreaAvaliacaoDestino ";
		
		if(idAreaAvaliacaoOrigem > 0)
			base += " AND aao.id = :idAreaAvaliacaoOrigem ";
		
		Query q = em.createQuery(projecao+base);
		
		if (ValidatorUtil.isNotEmpty(idMigracao))
			q.setParameter("idMigracao", idMigracao);
		
		if (ValidatorUtil.isNotEmpty(idIesOrigem))
			q.setParameter("idIesOrigem", idIesOrigem);
		
		if (ValidatorUtil.isNotEmpty(idProgramaOrigem))
			q.setParameter("idProgramaOrigem", idProgramaOrigem);
		
		if (ValidatorUtil.isNotEmpty(idIesDestino))
			q.setParameter("idIesDestino", idIesDestino);
		
		if (ValidatorUtil.isNotEmpty(tipo))
			q.setParameter("tipo", tipo);
		
		if (ValidatorUtil.isNotEmpty(idCursoOrigem))
			q.setParameter("idCursoOrigem", idCursoOrigem);
		
		if (ValidatorUtil.isNotEmpty(idProgramaDestino))
			q.setParameter("idProgramaDestino", idProgramaDestino);
		
		if(idAreaAvaliacaoDestino > 0)
			q.setParameter("idAreaAvaliacaoDestino", idAreaAvaliacaoDestino);
		
		if(idAreaAvaliacaoOrigem > 0)
			q.setParameter("idAreaAvaliacaoOrigem", idAreaAvaliacaoOrigem);
		
		return ParserUtil.parseInteger(q.getSingleResult());
	}
	
	public List<MigracaoPrograma> findAllProjetada() {
		String sql = "SELECT "
				+ " m.ID_MIGRACAO_PROGRAMA,"
				+ " m.ID_INSTITUICAO_ENSINO_ORIGEM, "
				+ " m.ID_PROGRAMA_ORIGEM, "
				+ " m.ID_CURSO_ORIGEM, "
				+ " m.ID_INSTITUICAO_ENSINO_DESTINO, "
				+ " m.ID_PROGRAMA_DESTINO, "
				+ " m.TX_DETALHE_MIGRACAO "
				+ "FROM PPG_GESTAO.MIGRACAO_PROGRAMA m";
		
		Query q = em.createNativeQuery(sql);
		List<Object[]> result = q.getResultList();
		List<MigracaoPrograma> retorno = new ArrayList<MigracaoPrograma>();
		
		for (Object[] obj : result) {
			int i = 0;
			
			MigracaoPrograma m = new MigracaoPrograma(ParserUtil.parseLong(obj[i++]));
			
			m.iniciaDadosGerais();
			m.getIesOrigem().setId(ParserUtil.parseLong(obj[i++]));
			m.getProgramaOrigem().setId(ParserUtil.parseLong(obj[i++]));
			m.getCursoOrigem().setId(ParserUtil.parseLong(obj[i++]));
			m.getIesDestino().setId(ParserUtil.parseLong(obj[i++]));
			m.getProgramaDestino().setId(ParserUtil.parseLong(obj[i++]));
			m.setDetalheMigracao(ParserUtil.parseString(obj[i++]));
			
			retorno.add(m);
		}
		
		return retorno;
	}
	
	public List<MigracaoPrograma> findGeralView(long idProgramaOrigem, long idProgramaDestino) {
		
		String sql = " SELECT   " + 
				"		m.id_migracao_programa,  " + 
				" 		m.DT_REFERENCIA, " +
				"		m.dh_migracao,   " + 
				"		m.tp_migracao,  " +
				"		iesoriegem.id_instituicao_ensino as idIesOrigem, " +
				"		iesoriegem.sg_instituicao_ensino as sgIesOrigem,  " + 
				"		piesoriegem.nm_pessoa as nmIesOrigem,  " + 
				"		ppgOrigem.id_programa as idppgOrigem, "	+
				"		ppgOrigem.cd_programa_ppg as cdPpgOrigem,  " + 
				"		ppgOrigem.nm_programa as nmPpgOrigem,  " + 
				"       iesdestino.id_instituicao_ensino as idIesDestino, " +
				"		iesdestino.sg_instituicao_ensino as sgIesDestino,  " + 
				"		piesDestino.nm_pessoa as nmIesDestino,   " + 
				"		ppgdestino.id_programa as idppgDestino," +
				"		ppgdestino.cd_programa_ppg as cdPpgDestino,  " + 
				"		ppgdestino.nm_programa as nmPpgDestino " + 
				" FROM PPG_GESTAO.MIGRACAO_PROGRAMA m    " + 
				" LEFT JOIN curso.curso_ppg cursoOrigem ON cursoOrigem.id_curso = m.ID_CURSO_ORIGEM " +
				" JOIN corporativo.instituicao_ensino iesOriegem ON iesOriegem.id_instituicao_ensino = m.ID_INSTITUICAO_ENSINO_ORIGEM  " + 
				" JOIN corporativo.pessoa piesOriegem ON piesOriegem.id_pessoa = iesOriegem.id_instituicao_ensino  " + 
				" JOIN PPG_GESTAO.PROGRAMA_PPG ppgOrigem ON ppgOrigem.ID_PROGRAMA = m.ID_PROGRAMA_ORIGEM  " + 
				" JOIN corporativo.area_conhecimento aco ON aco.id_area_conhecimento = ppgOrigem.ID_AREA_CONHECIMENTO_ATUAL  " + 
				" JOIN corporativo.area_avaliacao aao ON aao.id_area_avaliacao = aco.id_area_avaliacao   " + 
				" JOIN corporativo.instituicao_ensino iesDestino ON iesDestino.id_instituicao_ensino = m.ID_INSTITUICAO_ENSINO_DESTINO  " + 
				" JOIN corporativo.pessoa piesDestino ON piesDestino.id_pessoa = iesDestino.id_instituicao_ensino  " + 
				" JOIN PPG_GESTAO.PROGRAMA_PPG ppgDestino ON ppgDestino.ID_PROGRAMA = m.id_programa_destino  " + 
				" JOIN corporativo.area_conhecimento acd  ON acd.id_area_conhecimento = ppgDestino.ID_AREA_CONHECIMENTO_ATUAL  " + 
				" JOIN corporativo.area_avaliacao aad  ON aad.id_area_avaliacao = acd.id_area_avaliacao  " + 
				" WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(idProgramaOrigem))
			sql += "	AND m.ID_PROGRAMA_ORIGEM = :idProgramaOrigem ";
		
		if (ValidatorUtil.isNotEmpty(idProgramaDestino))
			sql += "   AND m.id_programa_destino = :idProgramaDestino ";
		
		Query q = em.createNativeQuery(sql);
		if (ValidatorUtil.isNotEmpty(idProgramaOrigem))
			q.setParameter("idProgramaOrigem", idProgramaOrigem);
		
		if (ValidatorUtil.isNotEmpty(idProgramaDestino))
			q.setParameter("idProgramaDestino", idProgramaDestino);
		
		List<Object[]> result = q.getResultList();
		List<MigracaoPrograma> migracoes = new ArrayList<>();
		
		for(Object[] obj : result) {
			int i = 0;
			
			MigracaoPrograma m = new MigracaoPrograma(parseLong(obj[i++]));
			m.setDataReferencia(parseDate(obj[i++]));
			m.setDataMigracao(parseDate(obj[i++]));
			
			int tpMig = parseInteger(obj[i++]);
			
			m.setTipo(tpMig == TipoMigracaoPrograma.DESMEMBRAMENTO.getId() ? TipoMigracaoPrograma.DESMEMBRAMENTO : tpMig == TipoMigracaoPrograma.FUSAO.getId() ? TipoMigracaoPrograma.FUSAO : TipoMigracaoPrograma.NOVO_PROGRAMA);
			m.setIesOrigem(new InstituicaoEnsino(parseLong(obj[i++])));
			m.getIesOrigem().setSgInstituicaoEnsino(parseString(obj[i++]));
			m.getIesOrigem().setNmPessoa(parseString(obj[i++]));
			m.setProgramaOrigem(new Programa(parseLong(obj[i++])));
			m.getProgramaOrigem().setCodigo(parseString(obj[i++]));
			m.getProgramaOrigem().setNome(parseString(obj[i++]));
			m.setIesDestino(new InstituicaoEnsino(parseLong(obj[i++])));
			m.getIesDestino().setSgInstituicaoEnsino(parseString(obj[i++]));
			m.getIesDestino().setNmPessoa(parseString(obj[i++]));
			m.setProgramaDestino(new Programa(parseLong(obj[i++])));
			m.getProgramaDestino().setCodigo(parseString(obj[i++]));
			m.getProgramaDestino().setNome(parseString(obj[i++]));
			
			migracoes.add(m);
			
		}
		
		return migracoes;
	}
	
	public List<Long> findProgramaOrigemByDestino(long idProgramaDestino) {
		
		String sql = " SELECT m.id_migracao_programa, " + 
				"	   m.ID_PROGRAMA_ORIGEM  " + 
				" FROM PPG_GESTAO.MIGRACAO_PROGRAMA m    " + 
				" WHERE m.ID_PROGRAMA_DESTINO = :idProgramaDestino ";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idProgramaDestino", idProgramaDestino);
		
		List<Object[]> result = q.getResultList();
		
		List<Long> ids = new ArrayList<>();
		
		for(Object[] obj : result) {
			
			ids.add(parseLong(obj[1]));
		}
		
		return ids;
		
	}
}