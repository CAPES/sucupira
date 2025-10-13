package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;

/**
* Responsável por realizar as consultas projetadas dos projetos de pesquisa no 
* envio do coleta
* 
* @author Thalisson Muriel
*
*/
public class ProjetoPesquisaColetaDao extends GenericDao{
	
	/**
	 * Recupera todos os {@link ProjetoPesquisa} de acordo com o {@link Programa}
	 * 
	 * @see ProjetoPesquisaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<ProjetoPesquisa> findByPrograma(long idPrograma, int ano, boolean trazerAssociadasProducao) throws SQLException {
		String sql = " SELECT projeto.id_projeto_pesquisa, projeto.nm_projeto, projeto.ds_projeto, " +  
					" (" +
					"	SELECT MIN(ps.DT_SITUACAO) " +
					"	FROM ppg_online.projeto_pesquisa_situacao ps " +
					"	WHERE ps.ID_PROJETO_PESQUISA = projeto.id_projeto_pesquisa " +
					"	AND ps.ID_TIPO_SITUACAO_PROJETO = :idTipoAndamento " +
					" ) as DT_INICIO_PROJETO, " +
					" projeto.dt_fim, projeto.qt_aluno_especializacao,   " +
					" natureza.id_natureza_projeto, natureza.nm_natureza_projeto,   " +
					" COALESCE(projsituacao.dt_situacao, projeto.dt_inicio), COALESCE(tipoSituacao.id_tipo_situacao_projeto, :idTipoAndamento), " +  
					" COALESCE(tipoSituacao.nm_tipo_situacao_projeto, 'EM ANDAMENTO')   " +
	
					" FROM ppg_online.projeto_pesquisa projeto " +
						
					" JOIN ppg_online.natureza_projeto natureza ON projeto.id_natureza_projeto = natureza.id_natureza_projeto " +
						
					" JOIN ppg_online.projeto_pesquisa_situacao projsituacao ON projsituacao.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
					" JOIN ppg_online.tipo_situacao_projeto tipoSituacao ON projsituacao.id_tipo_situacao_projeto = tipoSituacao.id_tipo_situacao_projeto " +  
						
					" WHERE projeto.id_programa = :idPrograma   " +
					" AND projeto.dt_fim IS NULL " +
					" AND ( " +
					" 	(	" +
					"		projsituacao.id_projeto_pesquisa_situacao = ( " +
								ProjetoPesquisaDao.SITUACAO_ANO +
					"	 	) " +
					" 		AND ( " +
					" 			tipoSituacao.id_tipo_situacao_projeto NOT IN (:idTipoDesativado, :idTipoConcluido) " +  
					" 			OR EXTRACT(YEAR FROM projsituacao.dt_situacao) = :ano " +  
					" 		) " +
					" 	) ";
		
		if(trazerAssociadasProducao){
			sql += 	" OR ( " +
					"	EXISTS ( " +
					"		SELECT 1 " +
					"		FROM ppg_online.producao producao " +
					"		WHERE producao.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
					"		AND EXTRACT(YEAR FROM producao.dt_producao) = :ano " +
					"	) " +
					" ) ";
		}
		
		sql += " ) ";
		
		sql += " ORDER BY projeto.nm_projeto ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);			
		q.setParameter("idTipoAndamento", SituacaoProjeto.EM_ANDAMENTO);
		q.setParameter("idTipoDesativado", SituacaoProjeto.DESATIVADO);
		q.setParameter("idTipoConcluido", SituacaoProjeto.CONCLUIDO);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ProjetoPesquisa> projetos = new ArrayList<ProjetoPesquisa>();
		
		for(Object[] obj : lista){
			ProjetoPesquisa projeto = new ProjetoPesquisa();
			
			int j = 0;
			
			projeto.setId(((BigDecimal)obj[j++]).longValue());
			projeto.setNome((String)obj[j++]);
			projeto.setDescricao(parseString(obj[j++]));
			projeto.setDataInicio((Date)obj[j++]);
			projeto.setDataFim((Date)obj[j++]);
			projeto.setQtdAlunosEspecializacao(((BigDecimal)obj[j++]).longValue());
			projeto.getNatureza().setId(((BigDecimal)obj[j++]).longValue());
			projeto.getNatureza().setNome((String)obj[j++]);
			projeto.getSituacaoAtual().setDataSituacao((Date)obj[j++]);
			projeto.getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			projeto.getSituacao().setNome((String)obj[j++]);
			
			if(!projetos.contains(projeto))
				projetos.add(projeto);
		}
		
		return projetos;
	}


    public List<ProjetoPesquisa> findProjetosAssociadosProducaoByPrograma(long idPrograma, int ano) throws SQLException {
        String sql = "	 " +
                "SELECT projeto.id_projeto_pesquisa, " +
                "        projeto.nm_projeto, " +
                "        projeto.ds_projeto, " +
                "        (SELECT Min(ps.dt_situacao) " +
                "FROM   ppg_online.projeto_pesquisa_situacao ps " +
                "WHERE  ps.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
                "AND ps.id_tipo_situacao_projeto = :idTipoAndamento) AS DT_INICIO_PROJETO, " +
                "projeto.dt_fim, " +
                "        projeto.qt_aluno_especializacao, " +
                "        natureza.id_natureza_projeto, " +
                "        natureza.nm_natureza_projeto, " +
                "        Coalesce(projsituacao.dt_situacao, projeto.dt_inicio), " +
                "        Coalesce(tipoSituacao.id_tipo_situacao_projeto, :idTipoAndamento), " +
                "        Coalesce(tipoSituacao.nm_tipo_situacao_projeto, 'EM ANDAMENTO') " +
                "FROM  ppg_online.producao producao " +
                "inner join ppg_online.projeto_pesquisa projeto on projeto.id_projeto_pesquisa = producao.id_projeto_pesquisa " +

                "join ppg_online.natureza_projeto natureza  ON projeto.id_natureza_projeto = natureza.id_natureza_projeto " +
                "join ppg_online.projeto_pesquisa_situacao projsituacao  ON projsituacao.id_projeto_pesquisa_situacao = projeto.id_projeto_pesquisa_situacao " +
                "join ppg_online.tipo_situacao_projeto tipoSituacao  ON projsituacao.id_tipo_situacao_projeto = tipoSituacao.id_tipo_situacao_projeto " +

                "WHERE producao.dh_exclusao IS NULL " +
                "AND producao.id_projeto_pesquisa IS NOT NULL " +
                "AND producao.id_programa = :idPrograma " +
                "AND Extract( year FROM producao.dt_producao) = :ano " +
                "AND producao.id_tp_producao <> :trabalhoConclusao ";

        sql += " ORDER BY 1 ";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("ano", ano);
        q.setParameter("idTipoAndamento", SituacaoProjeto.EM_ANDAMENTO);
        q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);


        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        List<ProjetoPesquisa> projetos = new ArrayList<ProjetoPesquisa>();

        for(Object[] obj : lista){
            ProjetoPesquisa projeto = new ProjetoPesquisa();

            int j = 0;

            projeto.setId(((BigDecimal)obj[j++]).longValue());
            projeto.setNome((String)obj[j++]);
            projeto.setDescricao(parseString(obj[j++]));
            projeto.setDataInicio((Date)obj[j++]);
            projeto.setDataFim((Date)obj[j++]);
            projeto.setQtdAlunosEspecializacao(((BigDecimal)obj[j++]).longValue());
            projeto.getNatureza().setId(((BigDecimal)obj[j++]).longValue());
            projeto.getNatureza().setNome((String)obj[j++]);
            projeto.getSituacaoAtual().setDataSituacao((Date)obj[j++]);
            projeto.getSituacao().setId(((BigDecimal)obj[j++]).longValue());
            projeto.getSituacao().setNome((String)obj[j++]);

            if(!projetos.contains(projeto))
                projetos.add(projeto);
        }

        return projetos;
    }
	
	/**
	 * Responsável por recuperar todos os {@link MembroProjeto} informados
	 * 
	 * @see ProjetoPesquisaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsProjeto
	 * @return
	 * @throws DAOException
	 */
	public Map<ProjetoPesquisa, List<MembroProjeto>> findMembros(Collection<Long> idsProjeto, int ano) {
		String sql = 	" SELECT DISTINCT membro.id_membro_projeto,membro.dt_inicio,membro.dt_fim, " +
						" membro.tp_responsabilidade_membro, membro.id_projeto_pesquisa, " +
						" membro.id_relacionamento, relPessoa.id_tipo_relacionamento, pessoa.id_pessoa, pessoa.nm_pessoa, " +
						" tipoPapel.id_tipo_papel, tipoPapel.ds_tipo_papel, " +
						
						" membro.id_docente, membro.ID_PARTICIPANTE_PPG_IES, membro.ID_POS_DOC, " +
						" membro.id_discente, discente.id_programa as id_prog_discente, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" membro.id_egresso, egresso.an_egresso, discenteEgresso.ID_DISCENTE as ID_DISCENTE_EGRESSO, " +
						" discenteEgresso.ID_GRAU_ACADEMICO as GRAU_EGRESSO , grauEgresso.NM_GRAU_ACADEMICO as NOME_GRAU_EGRESSO " +
						
						"FROM ppg_online.membro_projeto membro " +
						"JOIN corporativo.relacionamento_pessoa relPessoa ON membro.id_relacionamento = relPessoa.id_relacionamento " +
						"JOIN corporativo.papel_pessoa papel ON relPessoa.id_sub_papel = papel.id_papel_pessoa " +
						"JOIN corporativo.tipo_papel_pessoa tipoPapel ON papel.id_tipo_papel = tipoPapel.id_tipo_papel " +
						"JOIN corporativo.pessoa pessoa ON papel.id_pessoa = pessoa.id_pessoa " +
						
						" LEFT JOIN ppg_online.discente discente ON discente.id_discente = membro.id_discente " +
						" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
						" LEFT JOIN ppg_online.egresso egresso ON egresso.id_egresso = membro.id_egresso " +
						" LEFT JOIN ppg_online.discente discenteEgresso ON discenteEgresso.ID_DISCENTE = egresso.ID_DISCENTE " +
						" LEFT JOIN corporativo.grau_academico grauEgresso ON grauEgresso.id_grau_academico = discenteEgresso.id_grau_academico " +
						
						" WHERE " + SQLUtil.gerarStringIn("membro.id_projeto_pesquisa",idsProjeto);
				
		if(ano > 0){
			sql += 	" AND ( " +
					"	EXTRACT(YEAR FROM membro.dt_inicio) <= :ano " +
					"	AND ( " +
					"		EXTRACT(YEAR FROM membro.dt_fim) >= :ano " +
					"		OR membro.dt_fim IS NULL " +
					"	) " +
					" ) ";
		}
		
		sql += " ORDER BY pessoa.nm_pessoa ASC, membro.tp_responsabilidade_membro DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<ProjetoPesquisa, List<MembroProjeto>> mapa = new HashMap<ProjetoPesquisa, List<MembroProjeto>>();
		
		for(int i = 0; i < lista.size(); i++){
			MembroProjeto membro = new MembroProjeto();
			membro.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			
			Object[] obj = (Object[])lista.get(i);
			int j = 0;
			
			membro.setId(((BigDecimal)obj[j++]).longValue());
			membro.setDataInicio((Date) obj[j++]);
			membro.setDataFim((Date) obj[j++]);
			membro.setResponsavelProjeto(((BigDecimal)obj[j++]).longValue() > 0 ? true : false);
			membro.getProjeto().setId(((BigDecimal)obj[j++]).longValue());
			membro.getRelacionamento().setId(((BigDecimal)obj[j++]).longValue());
			membro.getRelacionamento().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));
			membro.getRelacionamento().getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
			membro.getRelacionamento().getPessoaFisica().setNmPessoa((String)obj[j++]);
			membro.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
			membro.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[j++]);
			
			membro.setDocente(new Docente(parseLong(obj[j++])));

			membro.setPartExterno(new ParticipanteProgramaIes(parseLong(obj[j++])));
			membro.setPosDoc(new PosDoc(parseLong(obj[j++])));
			membro.setDiscente(new Discente(parseLong(obj[j++])));

			membro.getDiscente().setPrograma(new Programa(parseLong(obj[j++])));
			membro.getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[j++])));
			membro.getDiscente().getGrauAcademico().setNome(parseString(obj[j++]));
			
			membro.setEgresso(new Egresso(parseLong(obj[j++])));
            membro.getEgresso().setAno(parseInteger(obj[j++]));
            membro.getEgresso().setDiscente(new Discente(parseLong(obj[j++])));
            membro.getEgresso().getDiscente().setGrauAcademico(new GrauAcademico(parseLong(obj[j++])));
            membro.getEgresso().getDiscente().getGrauAcademico().setNome(parseString(obj[j++]));
			
			if(!mapa.containsKey(membro.getProjeto())){
				mapa.put(membro.getProjeto(), new ArrayList<MembroProjeto>());
			}
			
			mapa.get(membro.getProjeto()).add(membro);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar todos os {@link FinanciadorProjeto}
	 * 
	 * @see ProjetoPesquisaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsProjeto
	 * @return
	 * @throws DAOException
	 */
	public Map<ProjetoPesquisa, List<FinanciadorProjeto>> findFinanciadores(Collection<Long> idsProjeto,int ano) {
		String sql = 	" SELECT fp.id_financiador_projeto, fp.DH_INICIO, fp.DH_FIM, " +
						" fp.id_projeto_pesquisa, natureza.id_natureza_financiamento, " +
						" natureza.nm_natureza_financiamento, programaFinanciador.id_programa_financiador, programaFinanciador.dt_fim, " +
						" financiador.id_agencia_fomento, financiador.dh_fim AS dataFimFinanciador, " +
						" COALESCE(programaCapes.id_programa_capes, 0), COALESCE(programaCapes.nm_programa_capes, ''), " +
						" COALESCE(progFomentoExt.id_programa_externo, 0), COALESCE(progFomentoExt.nm_programa_externo, ''), " +
						" progFomentoExt.dh_fim AS dataFimProgFomentoExt, pessoa.nm_pessoa " +
						
						" FROM ppg_online.agencia_fomento_projeto fp " +
						" JOIN ppg_online.natureza_financiamento natureza ON fp.id_natureza_financiamento = natureza.id_natureza_financiamento " +
						" JOIN ppg_online.agencia_fomento_programa programaFinanciador ON fp.id_programa_financiador = programaFinanciador.id_programa_financiador " +
						" JOIN ppg_gestao.agencia_fomento financiador ON programaFinanciador.id_agencia_fomento = financiador.id_agencia_fomento " +
						" JOIN corporativo.papel_pessoa papel ON financiador.id_agencia_fomento = papel.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON papel.id_pessoa = pessoa.id_pessoa " +
						" LEFT JOIN ppg_gestao.programa_fomento_externo progFomentoExt ON programaFinanciador.id_programa_externo = progFomentoExt.id_programa_externo " +
						" LEFT JOIN corporativo.programa_capes programaCapes ON programaFinanciador.id_programa_capes = programaCapes.id_programa_capes " +
						
						" WHERE " + SQLUtil.gerarStringIn("fp.id_projeto_pesquisa",idsProjeto);
				
		if(ano > 0){
			sql +=  " AND EXTRACT(YEAR FROM fp.DH_INICIO) <= :ano " +
					" AND ( " +
					"	fp.DH_FIM IS NULL " +
					"	OR EXTRACT(YEAR FROM fp.DH_FIM) >= :ano " +
					" ) "; 
		}
		
		sql += " ORDER BY pessoa.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		Map<ProjetoPesquisa, List<FinanciadorProjeto>> mapa = new HashMap<ProjetoPesquisa, List<FinanciadorProjeto>>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int j = 0;

			FinanciadorProjeto fp = new FinanciadorProjeto();
			fp.inicializaDados();
			fp.getProgramaFinanciador().setProgramaCapes(new ProgramaCapes());
			fp.getProgramaFinanciador().setProgramaExterno(new ProgramaFomentoExterno());
			
			fp.setId(((BigDecimal)obj[j++]).longValue());
			fp.setDataInicio((Date)obj[j++]);
			fp.setDataFim((Date)obj[j++]);
			fp.getProjeto().setId(((BigDecimal)obj[j++]).longValue());
			
			fp.getNatureza().setId(((BigDecimal)obj[j++]).longValue());
			fp.getNatureza().setDenominacao((String)obj[j++]);

			fp.getProgramaFinanciador().setId(((BigDecimal)obj[j++]).longValue());
			fp.getProgramaFinanciador().setDtFim((Date)obj[j++]);

			fp.getProgramaFinanciador().getFinanciador().setId(((BigDecimal)obj[j++]).longValue());
			fp.getProgramaFinanciador().getFinanciador().setDhFim((Date)obj[j++]);
			
			fp.getProgramaFinanciador().getProgramaCapes().setId(((BigDecimal)obj[j++]).longValue());
			fp.getProgramaFinanciador().getProgramaCapes().setNmProgramaCapes((String)obj[j++]);
			fp.getProgramaFinanciador().getProgramaExterno().setId(((BigDecimal)obj[j++]).longValue());
			fp.getProgramaFinanciador().getProgramaExterno().setNmProgramaExterno((String)obj[j++]);
			fp.getProgramaFinanciador().getProgramaExterno().setDataFim((Date)obj[j++]);

			fp.getProgramaFinanciador().getFinanciador().getPessoa().setNmPessoa((String)obj[j++]);
			
			if(!mapa.containsKey(fp.getProjeto())){
				mapa.put(fp.getProjeto(), new ArrayList<FinanciadorProjeto>());
			}
			
			mapa.get(fp.getProjeto()).add(fp);
		}
		
		return mapa;
	}
	
	/**
	 * Recupera todas as {@link NaturezaProjeto} ativas
	 * 
	 * @see ProjetoPesquisaHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @return
	 */
	public Map<Long, Boolean> findNaturezasAtivas(){
		String hql = "SELECT natureza.id " +
				"FROM NaturezaProjeto natureza " +
				"WHERE natureza.dataFim IS NULL";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Boolean> mapa = new HashMap<Long, Boolean>();
		
		for(int i = 0; i < lista.size(); i++){
			Object obj = (Object)lista.get(i);
			
			long idNatureza = (Long)obj;
			
			if(!mapa.containsKey(idNatureza))
				mapa.put(idNatureza, true);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link ProjetoPesquisa} do programa
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano){
		
		String sql = "SELECT COUNT(DISTINCT projeto.ID_PROJETO_PESQUISA) " + 
				" FROM ppg_online.projeto_pesquisa projeto " +

				//Situações ANO e Atual
				" JOIN ppg_online.projeto_pesquisa_situacao situacaoAno ON situacaoAno.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +
				" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipoAno ON tipoAno.ID_TIPO_SITUACAO_PROJETO = situacaoAno.ID_TIPO_SITUACAO_PROJETO " +
				" JOIN ppg_online.projeto_pesquisa_situacao situacaoAtual ON situacaoAtual.id_projeto_pesquisa = projeto.id_projeto_pesquisa " +

				" WHERE (1=1) " +
				
				" AND situacaoAno.id_projeto_pesquisa_situacao = ( " +
					ProjetoPesquisaDao.SITUACAO_ANO +
				" ) " +
				
				" __SITUACAO_ANO__ " +
				
				" AND situacaoAtual.id_projeto_pesquisa_situacao = ( " +
					ProjetoPesquisaDao.SITUACAO_ATUAL +
				" ) " ;
		
		if(ano > 0){
			sql = sql.replaceFirst("__SITUACAO_ANO__", 	" AND ( " +
														" 	tipoAno.id_tipo_situacao_projeto NOT IN ("+SituacaoProjeto.DESATIVADO+"," +SituacaoProjeto.CONCLUIDO+")  " +  
														" 	OR EXTRACT(YEAR FROM situacaoAno.dt_situacao) = :ano " +  
														" ) ");
		}else
			sql = sql.replaceFirst("__SITUACAO_ANO__", " ");
		
		if(idPrograma > 0)
			sql += "AND projeto.id_programa = :idPrograma ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);			
		
		BigDecimal count = (BigDecimal) q.getSingleResult();
		
		return count.longValue();
	}

}
