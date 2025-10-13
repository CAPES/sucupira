package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dao.helper.DaoHelper;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacaoTcc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;

public class AddProducaoDao extends GenericDao {

	/**
	 * Consulta responsável por pesquisar por trabalhos de conclusão na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddProducao> findGeralTrabalhoConlusao(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
						 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addProducao.id_add_producao_intelectual, addProducao.nm_producao, " +
						 " addProducao.nm_subtipo_producao, addProducao.dt_defesa, addProducao.in_orient_participou_banca, " +
						 
						 " addAutor.id_add_autor_producao, " +
						 " addDiscente.id_add_discente, addDiscente.NM_DISCENTE as nm_discent_autor " ;
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
						 
		sql.append(  //Produçao, Autor
					 " JOIN ppg_coleta.add_producao_intelectual addProducao ON addProducao.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addProducao.id_add_foto_programa_ies " +
					 " JOIN ppg_coleta.add_producao_autor addAutor ON addAutor.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
					 " JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addAutor.id_add_discente " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 
					 " WHERE addProducao.id_tipo_producao = :idTipoTrabalho ");
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" AND addPrograma.tp_situacao = :idTipoSituacao ");
		}
					 
		if(isNotEmpty(idsIes)){
			sql.append(" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
					"	WHERE filtro.id_add_foto_programa = addPrograma.id_add_foto_programa " + 
					"	AND " + SQLUtil.gerarStringIn("filtro.id_ies", idsIes) +
					" ) ");
		}
		
		if(isNotEmpty(idsPrograma))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_programa", idsPrograma));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));

		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addProducao.nm_producao ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addProducao.id_add_producao_intelectual)  " + sql);
			count.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddProducao> trabalhos = new ArrayList<AddProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddProducao addTrabalho = new AddProducao();
			addTrabalho.setAddPrograma(new AddPrograma());
			addTrabalho.setAddProgramaIes(new AddProgramaIes());
			addTrabalho.setBanca(new ArrayList<AddBancaProducao>());
			addTrabalho.setAutores(new ArrayList<AddAutorProducao>());
			
			addTrabalho.getAddPrograma().setId(parseLong(obj[i++]));
			addTrabalho.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addTrabalho.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addTrabalho.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addTrabalho.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addTrabalho.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addTrabalho.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addTrabalho.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addTrabalho.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addTrabalho.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addTrabalho.setId(parseLong(obj[i++]));
			addTrabalho.setNome(parseString(obj[i++]));
			addTrabalho.setSubtipoProducao(parseString(obj[i++]));
			addTrabalho.setDataDefesa(parseDate(obj[i++]));
			addTrabalho.setOrienPrincipalPartBanca(parseBoolean(obj[i++]));

			addTrabalho.setAddAutorPrincipal(new AddAutorProducao());
			addTrabalho.getAddAutorPrincipal().setId(parseLong(obj[i++]));
			addTrabalho.getAddAutorPrincipal().setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addTrabalho.getAddAutorPrincipal().getAddDiscente().setNome(parseString(obj[i++]));
			addTrabalho.getAddAutorPrincipal().getAddDiscente().setOrientadores(new ArrayList<AddOrientacao>());

			trabalhos.add(addTrabalho);
		}
			
		return trabalhos;
	}
	
	/**
	 * Consulta responsável por pesquisar por produções intelectuais na foto
	 * @param idCalendario
	 * @param idsIes
	 * @param idsPrograma
	 * @param idsAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AddProducao> findGeralProducaoIntelectual(long idCalendario, long[] idsIes, long[] idsPrograma, long[] idsAreaAvaliacao, long[] idsAreaConhecimento, long idTipoSituacao, PaginacaoListagem paginacao) {
		
		String select =	 " SELECT DISTINCT addPrograma.id_add_foto_programa, addPrograma.dh_foto, " +
				 		 " calendario.id_calendario_evento, calendario.ds_calendario, calendario.an_base, " +
						 " addPrograma.cd_programa, addPrograma.nm_programa, addPrograma.nm_area_avaliacao, " +
						 " addProgramaIes.sg_ies, addProgramaIes.nm_ies, " +
						 
						 " addProducao.id_add_producao_intelectual, addProducao.nm_producao, addProducao.in_glosa, " +
						 " addProducao.nm_tipo_producao, addProducao.nm_subtipo_producao, " +
						 " addProducao.dt_producao, " +

						 " addContexto.nm_area_concentracao, addContexto.nm_linha_pesquisa, addContexto.nm_projeto ";
		
		StringBuilder sql = new StringBuilder();
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma ");
		}else{
			sql.append(" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma ");
		}
		
		sql.append(	 " JOIN ppg_coleta.add_producao_intelectual addProducao ON addProducao.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addProducao.id_add_foto_programa_ies " +
					 " LEFT JOIN ppg_coleta.add_contexto addContexto ON addContexto.id_add_contexto = addProducao.id_add_contexto " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 
					 " WHERE addProducao.id_tipo_producao <> :idTipoTrabalho ");
		
		if(isNotEmpty(idTipoSituacao)){
			sql.append(" AND addPrograma.tp_situacao = :idTipoSituacao ");
		}
	
		if(isNotEmpty(idsIes)){
			sql.append(" AND EXISTS ( " +
					"	SELECT 1 " +
					"	FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES filtro " +
					"	WHERE filtro.id_add_foto_programa = addPrograma.id_add_foto_programa " + 
					"	AND " + SQLUtil.gerarStringIn("filtro.id_ies", idsIes) +
					" ) ");
		}
		
		if(isNotEmpty(idsPrograma))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_programa", idsPrograma));
		
		if(isNotEmpty(idsAreaAvaliacao))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area_avaliacao", idsAreaAvaliacao));
		
		if(isNotEmpty(idsAreaConhecimento))
			sql.append(" AND " + SQLUtil.gerarStringIn("addPrograma.id_area", idsAreaConhecimento));
		
		if(isNotEmpty(idCalendario))
			sql.append(" AND addPrograma.id_calendario_evento = :idCalendario ");
		
		sql.append(" ORDER BY addPrograma.nm_programa, addPrograma.cd_programa, addProducao.nm_producao ");
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		if(isNotEmpty(idTipoSituacao))
			q.setParameter("idTipoSituacao", idTipoSituacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT addProducao.id_add_producao_intelectual)  " + sql);
			count.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);

			if(isNotEmpty(idCalendario))
				count.setParameter("idCalendario", idCalendario);
			
			if(isNotEmpty(idTipoSituacao))
				count.setParameter("idTipoSituacao", idTipoSituacao);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<AddProducao> producoes = new ArrayList<AddProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			AddProducao addProducao = new AddProducao();
			addProducao.setAddPrograma(new AddPrograma());
			addProducao.setAddProgramaIes(new AddProgramaIes());
			addProducao.setAddContexto(new AddContexto());
			addProducao.setAutores(new ArrayList<AddAutorProducao>());
			
			addProducao.getAddPrograma().setId(parseLong(obj[i++]));
			addProducao.getAddPrograma().setDataFoto(parseDate(obj[i++]));
			
			addProducao.getAddPrograma().setCalendario(new CalendarioEvento(parseLong(obj[i++])));
			addProducao.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
			addProducao.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));
			
			addProducao.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addProducao.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			addProducao.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
			addProducao.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addProducao.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addProducao.setId(parseLong(obj[i++]));
			addProducao.setNome(parseString(obj[i++]));
			addProducao.setGlosa(parseBoolean(obj[i++]));
			addProducao.setTipoProducao(parseString(obj[i++]));
			addProducao.setSubtipoProducao(parseString(obj[i++]));
			addProducao.setDataProducao(parseDate(obj[i++]));

			addProducao.getAddContexto().setNomeAreaConcentracao(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeLinhaPesquisa(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeProjeto(parseString(obj[i++]));
			
			producoes.add(addProducao);
		}
		
		return producoes;
	}
	
	public List<AddProducao> findTCCByIds(List<Long> idsProducao) {
		String sql = " SELECT addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL, addTrabalho.NM_PRODUCAO, addTrabalho.NM_SUBTIPO_PRODUCAO, addTrabalho.DT_PRODUCAO, " +
			" addTrabalho.TX_RESUMO, addTrabalho.TX_PALAVRA_CHAVE, addTrabalho.TX_ABSTRACT, addTrabalho.TX_KEYWORD, addTrabalho.NR_VOLUME, " +
			" addTrabalho.QT_PAGINA, addTrabalho.DS_IDIOMA, addTrabalho.DS_BIBLIOTECA_DEPOSITARIA, addTrabalho.NM_TP_VINCULO, addTrabalho.NM_TP_ENTIDADE, " +
			" addTrabalho.NM_EXPECTATIVA_ATUACAO, addTrabalho.IN_ORIENT_PARTICIPOU_BANCA, addTrabalho.IN_TRABALHO_MESMA_AREA, " +
			" addContexto.ID_ADD_CONTEXTO, addContexto.NM_AREA_CONCENTRACAO, addContexto.NM_LINHA_PESQUISA, addContexto.NM_PROJETO, " +
			" addAutor.ID_ADD_AUTOR_PRODUCAO, " +
			" addDiscenteAutor.ID_ADD_DISCENTE AS ID_DISCENTE_AUTOR, addDiscenteAutor.NM_DISCENTE AS NM_DISCENTE_AUTOR, addDiscenteAutor.NM_ABNT AS NM_ABNT_DISCENTE, " +
			" addDocenteAutor.ID_ADD_DOCENTE AS ID_DOCENTE_AUTOR, addDocenteAutor.NM_DOCENTE AS NM_DOCENTE_AUTOR, addDocenteAutor.NM_ABNT AS NM_ABNT_DOCENTE, " +
			" addParticipanteAutor.ID_ADD_PARTICIPANTE_EXTERNO AS ID_PARTICIPANTE_AUTOR, addParticipanteAutor.NM_PARTICIPANTE_EXTERNO AS NM_PARTICIPANTE_AUTOR, addParticipanteAutor.NM_ABNT AS NM_ABNT_PARTICIPANTE, " +
			" addPosDocAutor.ID_ADD_POS_DOC AS ID_POS_DOC_AUTOR, addPosDocAutor.NM_PESSOA_POS_DOC AS NM_POS_DOC_AUTOR, addPosDocAutor.NM_ABNT AS NM_ABNT_POS_DOC, " +

                " addEgressoAutor.ID_ADD_EGRESSO AS ID_EGRESSO_AUTOR, addEgressoAutor.NM_PESSOA AS NM_EGRESSO_AUTOR, addEgressoAutor.NM_ABNT AS NM_ABNT_EGRESSO, " +

			" addOrientador.ID_ADD_ORIENTACAO_TCC, addOrientacao.ID_ORIENTACAO, addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE, " +
			" addParticipante.ID_ADD_PARTICIPANTE_EXTERNO AS ID_PARTICIPANTE, addParticipante.NM_PARTICIPANTE_EXTERNO AS NM_PARTICIPANTE, " +
			" addPosDoc.ID_ADD_POS_DOC AS ID_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC AS NM_POS_DOC, " +
			" addFinanciadorProducao.ID_ADD_AGENCIA_FOMENTO, addFinanciadorProducao.QT_MES, addFinanciador.ID_ADD_AGENCIA_FOMENTO AS ID_FINANCIADOR, addFinanciador.NR_DOCUMENTO_AGENCIA, " +
			" addFinanciador.NM_AGENCIA, addFinanciador.NM_PROGRAMA_FOMENTO, " +
			" addBanca.ID_ADD_PRODUCAO_BANCA, addDiscenteBanca.ID_ADD_DISCENTE, addDiscenteBanca.NM_DISCENTE, " +
			" addDocenteBanca.ID_ADD_DOCENTE AS ID_DOCENTE_BANCA, addDocenteBanca.NM_DOCENTE AS NM_DOCENTE_BANCA, " +
			" addParticipanteBanca.ID_ADD_PARTICIPANTE_EXTERNO, addParticipanteBanca.NM_PARTICIPANTE_EXTERNO, " +
			" addPosDocBanca.ID_ADD_POS_DOC, addPosDocBanca.NM_PESSOA_POS_DOC, " +
            " addEgressoBanca.ID_ADD_EGRESSO, addEgressoBanca.NM_PESSOA, " +
			" addTrabalhoProducao.ID_ADD_TRABALHO_PRODUCAO, addProducaoAssociada.ID_ADD_PRODUCAO_INTELECTUAL AS ID_PRODUCAO_ASSOCIADA, addProducaoAssociada.NM_PRODUCAO AS NM_PRODUCAO_ASSOCIADA, " +
			" addProducaoAssociada.NM_TIPO_PRODUCAO AS NM_TP_PROD_ASSOCIADA, addProducaoAssociada.NM_SUBTIPO_PRODUCAO AS NM_SUBTP_PROD_ASSOCIADA " +
			" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addTrabalho " +
			" LEFT JOIN PPG_COLETA.ADD_CONTEXTO addContexto ON addContexto.ID_ADD_CONTEXTO = addTrabalho.ID_ADD_CONTEXTO " +
			" LEFT JOIN PPG_COLETA.ADD_PRODUCAO_AUTOR addAutor ON addAutor.ID_ADD_PRODUCAO_INTELECTUAL = addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL " +
			" LEFT JOIN PPG_COLETA.ADD_DISCENTE addDiscenteAutor ON addDiscenteAutor.ID_ADD_DISCENTE = addAutor.ID_ADD_DISCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocenteAutor ON addDocenteAutor.ID_ADD_DOCENTE = addAutor.ID_ADD_DOCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipanteAutor ON addParticipanteAUtor.ID_ADD_PARTICIPANTE_EXTERNO = addAutor.ID_ADD_PARTICIPANTE_EXTERNO " +
			" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDocAutor ON addPosDocAutor.ID_ADD_POS_DOC = addAutor.ID_ADD_POS_DOC " +
            " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgressoAutor ON addEgressoAutor.ID_ADD_EGRESSO = addAutor.ID_ADD_EGRESSO " +
			" LEFT JOIN PPG_COLETA.ADD_ORIENTACAO_TCC addOrientador ON addOrientador.ID_ADD_PRODUCAO_INTELECTUAL = addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL " +
			" LEFT JOIN PPG_COLETA.ADD_ORIENTACAO addOrientacao ON addOrientacao.ID_ADD_ORIENTACAO = addOrientador.ID_ADD_ORIENTACAO " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = addOrientacao.ID_ADD_DOCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addOrientacao.ID_ADD_PARTICIPANTE_EXTERNO " +
			" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addOrientacao.ID_ADD_POS_DOC " +
			" LEFT JOIN PPG_COLETA.ADD_PRODUCAO_AGENCIA addFinanciadorProducao ON addFinanciadorProducao.ID_ADD_PRODUCAO_INTELECTUAL = addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL " +
			" LEFT JOIN PPG_COLETA.ADD_PROGRAMA_AGENCIA_FOMENTO addFinanciador ON addFinanciador.ID_ADD_AGENCIA_FOMENTO = addFinanciadorProducao.ID_ADD_AGENCIA_FOMENTO " +
			" LEFT JOIN PPG_COLETA.ADD_PRODUCAO_BANCA addBanca ON addBanca.ID_ADD_PRODUCAO_INTELECTUAL = addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL " +
			" LEFT JOIN PPG_COLETA.ADD_DISCENTE addDiscenteBanca ON addDiscenteBanca.ID_ADD_DISCENTE = addBanca.ID_ADD_DISCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocenteBanca ON addDocenteBanca.ID_ADD_DOCENTE = addBanca.ID_ADD_DOCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipanteBanca ON addParticipanteBanca.ID_ADD_PARTICIPANTE_EXTERNO = addBanca.ID_ADD_PARTICIPANTE_EXTERNO " +
			" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDocBanca ON addPosDocBanca.ID_ADD_POS_DOC = addBanca.ID_ADD_POS_DOC " +
            " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgressoBanca ON addEgressoBanca.ID_ADD_EGRESSO = addBanca.ID_ADD_EGRESSO " +
			" LEFT JOIN PPG_COLETA.ADD_TRABALHO_PRODUCAO addTrabalhoProducao ON addTrabalhoProducao.ID_ADD_PRODUCAO_INTELECTUAL = addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL " +
			" LEFT JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducaoAssociada ON addProducaoAssociada.ID_ADD_PRODUCAO_INTELECTUAL = addTrabalhoProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
			" WHERE " + SQLUtil.gerarStringIn("addTrabalho.ID_ADD_PRODUCAO_INTELECTUAL", idsProducao) +
			" ORDER BY addTrabalho.NM_PRODUCAO, addTrabalho.NM_SUBTIPO_PRODUCAO, COALESCE(addDiscenteBanca.NM_DISCENTE, COALESCE(addDocenteBanca.NM_DOCENTE, addParticipanteBanca.NM_PARTICIPANTE_EXTERNO)) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddProducao> resultados = new ArrayList<AddProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddProducao addProducao = new AddProducao(parseLong(obj[i++]));
			addProducao.setNome(parseString(obj[i++]));
			addProducao.setSubtipoProducao(parseString(obj[i++]));
			addProducao.setDataProducao(parseDate(obj[i++]));
			addProducao.setResumo(parseString(obj[i++]));
			addProducao.setPalavrasCrave(parseString(obj[i++]));
			addProducao.setTextoAbstract(parseString(obj[i++]));
			addProducao.setKeywords(parseString(obj[i++]));
			addProducao.setVolume(parseString(obj[i++]));
			addProducao.setPaginas(parseLong(obj[i++]));
			addProducao.setIdioma(parseString(obj[i++]));
			addProducao.setBibliotecaDepositaria(parseString(obj[i++]));
			addProducao.setTipoVinculo(parseString(obj[i++]));
			addProducao.setTipoEntidade(parseString(obj[i++]));
			addProducao.setExpectativaAtuacao(parseString(obj[i++]));
			addProducao.setOrienPrincipalPartBanca(parseBoolean(obj[i++]));
			addProducao.setTrabalhoMesmaArea(parseBoolean(obj[i++]));
			
			addProducao.setAddContexto(new AddContexto(parseLong(obj[i++])));
			addProducao.getAddContexto().setNomeAreaConcentracao(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeLinhaPesquisa(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeProjeto(parseString(obj[i++]));
			
			addProducao.setAddAutorPrincipal(new AddAutorProducao());
			addProducao.getAddAutorPrincipal().setId(parseLong(obj[i++]));
			addProducao.getAddAutorPrincipal().setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addProducao.getAddAutorPrincipal().getAddDiscente().setNome(parseString(obj[i++]));
			addProducao.getAddAutorPrincipal().getAddDiscente().setAbreviatura(parseString(obj[i++]));

			addProducao.getAddAutorPrincipal().setAddDocente(new AddDocente(parseLong(obj[i++])));
			addProducao.getAddAutorPrincipal().getAddDocente().setNome(parseString(obj[i++]));
			addProducao.getAddAutorPrincipal().getAddDocente().setNomeAbnt(parseString(obj[i++]));

			addProducao.getAddAutorPrincipal().setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addProducao.getAddAutorPrincipal().getAddParticipante().setNome(parseString(obj[i++]));
			addProducao.getAddAutorPrincipal().getAddParticipante().setAbreviatura(parseString(obj[i++]));

			addProducao.getAddAutorPrincipal().setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addProducao.getAddAutorPrincipal().getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));
			addProducao.getAddAutorPrincipal().getAddPosDoc().setAbreviatura(parseString(obj[i++]));

            addProducao.getAddAutorPrincipal().setAddEgresso(new AddEgresso());
            addProducao.getAddAutorPrincipal().getAddEgresso().setId(parseLong(obj[i++]));
            addProducao.getAddAutorPrincipal().getAddEgresso().setNome(parseString(obj[i++]));
            addProducao.getAddAutorPrincipal().getAddEgresso().setAbreviatura(parseString(obj[i++]));

			
			addProducao.setAddOrientacaoTcc(new AddOrientacaoTcc());
			addProducao.getAddOrientacaoTcc().setId(parseLong(obj[i++]));
			
			addProducao.getAddOrientacaoTcc().setAddOrientacao(new AddOrientacao(parseLong(obj[i++])));
			addProducao.getAddOrientacaoTcc().getAddOrientacao().setAddDocente(new AddDocente(parseLong(obj[i++])));
			addProducao.getAddOrientacaoTcc().getAddOrientacao().getAddDocente().setNome(parseString(obj[i++]));
			addProducao.getAddOrientacaoTcc().getAddOrientacao().setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addProducao.getAddOrientacaoTcc().getAddOrientacao().getAddParticipante().setNome(parseString(obj[i++]));
			addProducao.getAddOrientacaoTcc().getAddOrientacao().setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addProducao.getAddOrientacaoTcc().getAddOrientacao().getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));
			
			AddFinanciadorProducao addFinanciadorProducao = new AddFinanciadorProducao();
			addFinanciadorProducao.setId(parseLong(obj[i++]));
			addFinanciadorProducao.setQtdMeses(parseLong(obj[i++]));
			addFinanciadorProducao.setAddFinanciador(new AddFinanciador(parseLong(obj[i++])));
			addFinanciadorProducao.getAddFinanciador().setNumeroDocumento(parseString(obj[i++]));
			addFinanciadorProducao.getAddFinanciador().setNome(parseString(obj[i++]));
			addFinanciadorProducao.getAddFinanciador().setNomeProgramaFomento(parseString(obj[i++]));
			
			if (ValidatorUtil.isNotEmpty(addFinanciadorProducao)) {
				if (!resultados.contains(addProducao)) {
					addProducao.setFinanciadores(new ArrayList<AddFinanciadorProducao>());
					addProducao.getFinanciadores().add(addFinanciadorProducao);
					resultados.add(addProducao);
				} else if (!resultados.get(resultados.indexOf(addProducao)).getFinanciadores().contains(addFinanciadorProducao))
					resultados.get(resultados.indexOf(addProducao)).getFinanciadores().add(addFinanciadorProducao);
			}
			
			AddBancaProducao addBanca = new AddBancaProducao();
			addBanca.setId(parseLong(obj[i++]));
			addBanca.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addBanca.getAddDiscente().setNome(parseString(obj[i++]));
			addBanca.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addBanca.getAddDocente().setNome(parseString(obj[i++]));
			addBanca.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addBanca.getAddParticipante().setNome(parseString(obj[i++]));

			addBanca.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addBanca.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

			addBanca.setAddEgresso(new AddEgresso());
			addBanca.getAddEgresso().setId(parseLong(obj[i++]));
            addBanca.getAddEgresso().setNome(parseString(obj[i++]));
			
			if (!resultados.contains(addProducao)) {
				addProducao.setBanca(new ArrayList<AddBancaProducao>());
				addProducao.getBanca().add(addBanca);
				resultados.add(addProducao);
			} else if (ValidatorUtil.isEmpty(resultados.get(resultados.indexOf(addProducao)).getBanca())) {
				addProducao.setBanca(new ArrayList<AddBancaProducao>());
				addProducao.getBanca().add(addBanca);
			} else if (!resultados.get(resultados.indexOf(addProducao)).getBanca().contains(addBanca))
				resultados.get(resultados.indexOf(addProducao)).getBanca().add(addBanca);
			
			AddTrabalhoProducao addTrabalhoAssociado = new AddTrabalhoProducao();
			addTrabalhoAssociado.setId(parseLong(obj[i++]));
			addTrabalhoAssociado.setAddProducao(new AddProducao(parseLong(obj[i++])));
			addTrabalhoAssociado.getAddProducao().setNome(parseString(obj[i++]));
			addTrabalhoAssociado.getAddProducao().setTipoProducao(parseString(obj[i++]));
			addTrabalhoAssociado.getAddProducao().setSubtipoProducao(parseString(obj[i++]));
			
			if (ValidatorUtil.isNotEmpty(addTrabalhoAssociado)) {
				if (ValidatorUtil.isEmpty(addProducao.getProducoesAssociadas())) {
					addProducao.setProducoesAssociadas(new ArrayList<AddTrabalhoProducao>());
					addProducao.getProducoesAssociadas().add(addTrabalhoAssociado);
				} else
					resultados.get(resultados.indexOf(addProducao)).getProducoesAssociadas().add(addTrabalhoAssociado);
			}
		}
		
		return resultados;
	}
	
	public List<AddProducao> findProducoesByIds(List<Long> idsProducao) {
		String sql = " SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, addProducao.DT_PRODUCAO, addProducao.NM_PRODUCAO, addProducao.NM_TIPO_PRODUCAO, " +
			" addProducao.NM_SUBTIPO_PRODUCAO, addProducao.IN_TRABALHO_VINCULADO, addProducao.IN_GLOSA, addIes.ID_ADD_FOTO_PROGRAMA_IES, addIes.SG_IES, addIes.NM_IES, " +
			" addPrograma.ID_ADD_FOTO_PROGRAMA, addPrograma.CD_PROGRAMA, addPrograma.NM_PROGRAMA, addContexto.ID_ADD_CONTEXTO, addContexto.NM_AREA_CONCENTRACAO, " +
			" addContexto.NM_LINHA_PESQUISA, addContexto.NM_PROJETO, addAutor.ID_ADD_AUTOR_PRODUCAO, addAutor.NR_ORDEM, addAutor.NM_AUTOR, " +
			" addDiscente.ID_ADD_DISCENTE, addDiscente.NM_DISCENTE, addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE, " +
			" addParticipante.ID_ADD_PARTICIPANTE_EXTERNO, addParticipante.NM_PARTICIPANTE_EXTERNO, " +
			" addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
            " addEgresso.ID_ADD_EGRESSO, addEgresso.NM_PESSOA as nm_egresso " +
			" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES " +
			" LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma ON addPrograma.ID_ADD_FOTO_PROGRAMA = addProducao.ID_ADD_FOTO_PROGRAMA " +
			" LEFT JOIN PPG_COLETA.ADD_CONTEXTO addContexto ON addContexto.ID_ADD_CONTEXTO = addProducao.ID_ADD_CONTEXTO " +
			" LEFT JOIN PPG_COLETA.ADD_PRODUCAO_AUTOR addAutor ON addAutor.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
			" LEFT JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON addDiscente.ID_ADD_DISCENTE = addAutor.ID_ADD_DISCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = addAutor.ID_ADD_DOCENTE " +
			" LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addAutor.ID_ADD_PARTICIPANTE_EXTERNO " +
			" LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addAutor.ID_ADD_POS_DOC " +
            " LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addAutor.ID_ADD_EGRESSO " +
			" WHERE " + SQLUtil.gerarStringIn("addProducao.ID_ADD_PRODUCAO_INTELECTUAL", idsProducao) +
			" ORDER BY addProducao.NM_PRODUCAO, addAutor.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<AddProducao> resultados = new ArrayList<AddProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddProducao addProducao = new AddProducao(parseLong(obj[i++]));
			addProducao.setDataProducao(parseDate(obj[i++]));
			addProducao.setNome(parseString(obj[i++]));
			addProducao.setTipoProducao(parseString(obj[i++]));
			addProducao.setSubtipoProducao(parseString(obj[i++]));
			addProducao.setTrabalhoVinculado(parseBoolean(obj[i++]));
			addProducao.setGlosa(parseBoolean(obj[i++]));
			
			addProducao.setAddProgramaIes(new AddProgramaIes(parseLong(obj[i++])));
			addProducao.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addProducao.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addProducao.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addProducao.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addProducao.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			
			addProducao.setAddContexto(new AddContexto(parseLong(obj[i++])));
			addProducao.getAddContexto().setNomeAreaConcentracao(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeLinhaPesquisa(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeProjeto(parseString(obj[i++]));
			
			AddAutorProducao addAutor = new AddAutorProducao();
			addAutor.setId(parseLong(obj[i++]));
			addAutor.setNumeroOrdem(parseLong(obj[i++]));
			addAutor.setNomeAutor(parseString(obj[i++]));
			addAutor.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addAutor.getAddDiscente().setNome(parseString(obj[i++]));
			addAutor.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addAutor.getAddDocente().setNome(parseString(obj[i++]));
			addAutor.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addAutor.getAddParticipante().setNome(parseString(obj[i++]));

			addAutor.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addAutor.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

            addAutor.setAddEgresso(new AddEgresso());
            addAutor.getAddEgresso().setId(parseLong(obj[i++]));
            addAutor.getAddEgresso().setNome(parseString(obj[i++]));
			
			if (!resultados.contains(addProducao)) {
				addProducao.setAutores(new ArrayList<AddAutorProducao>());
				addProducao.getAutores().add(addAutor);
				resultados.add(addProducao);
			} else
				resultados.get(resultados.indexOf(addProducao)).getAutores().add(addAutor);
			
		}
		
		return resultados;
	}
	
	public List<AddProducao> findProducoesByIdFoto(long idAddPrograma) {
		String sql = " SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, addProducao.DT_PRODUCAO, addProducao.NM_PRODUCAO, addProducao.NM_TIPO_PRODUCAO, " +
			" 	addProducao.NM_SUBTIPO_PRODUCAO, addProducao.IN_TRABALHO_VINCULADO, addProducao.IN_GLOSA, addIes.ID_ADD_FOTO_PROGRAMA_IES, addIes.SG_IES, addIes.NM_IES, " +
			" 	addPrograma.ID_ADD_FOTO_PROGRAMA, addPrograma.CD_PROGRAMA, addPrograma.NM_PROGRAMA, addContexto.ID_ADD_CONTEXTO, addContexto.NM_AREA_CONCENTRACAO, " +
			" 	addContexto.NM_LINHA_PESQUISA, addContexto.NM_PROJETO, addAutor.ID_ADD_AUTOR_PRODUCAO, addAutor.NR_ORDEM, addAutor.NM_AUTOR, " +
			" 	addDiscente.ID_ADD_DISCENTE, addDiscente.NM_DISCENTE, addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE, " +
			" 	addParticipante.ID_ADD_PARTICIPANTE_EXTERNO, addParticipante.NM_PARTICIPANTE_EXTERNO, " +
			" 	addPosDoc.ID_ADD_POS_DOC, addPosDoc.NM_PESSOA_POS_DOC, " +
            " 	addEgresso.ID_ADD_EGRESSO, addEgresso.NM_PESSOA " +
			" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " +
			" 	LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES " +
			" 	LEFT JOIN PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma ON addPrograma.ID_ADD_FOTO_PROGRAMA = addProducao.ID_ADD_FOTO_PROGRAMA " +
			" 	LEFT JOIN PPG_COLETA.ADD_CONTEXTO addContexto ON addContexto.ID_ADD_CONTEXTO = addProducao.ID_ADD_CONTEXTO " +
			" 	LEFT JOIN PPG_COLETA.ADD_PRODUCAO_AUTOR addAutor ON addAutor.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
			" 	LEFT JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON addDiscente.ID_ADD_DISCENTE = addAutor.ID_ADD_DISCENTE " +
			" 	LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = addAutor.ID_ADD_DOCENTE " +
			" 	LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO addParticipante ON addParticipante.ID_ADD_PARTICIPANTE_EXTERNO = addAutor.ID_ADD_PARTICIPANTE_EXTERNO " +
			"	LEFT JOIN PPG_COLETA.ADD_POS_DOC addPosDoc ON addPosDoc.ID_ADD_POS_DOC = addAutor.ID_ADD_POS_DOC " +
            "	LEFT JOIN PPG_COLETA.ADD_EGRESSO addEgresso ON addEgresso.ID_ADD_EGRESSO = addAutor.ID_ADD_EGRESSO " +
			" WHERE addProducao.ID_TIPO_PRODUCAO <> :trabalhoConclusao " +
			"	AND addPrograma.ID_ADD_FOTO_PROGRAMA = :idAddPrograma " +
			" ORDER BY addProducao.NM_PRODUCAO, addAutor.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("idAddPrograma", idAddPrograma);
		
		List<AddProducao> resultados = new ArrayList<AddProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			AddProducao addProducao = new AddProducao(parseLong(obj[i++]));
			addProducao.setDataProducao(parseDate(obj[i++]));
			addProducao.setNome(parseString(obj[i++]));
			addProducao.setTipoProducao(parseString(obj[i++]));
			addProducao.setSubtipoProducao(parseString(obj[i++]));
			addProducao.setTrabalhoVinculado(parseBoolean(obj[i++]));
			addProducao.setGlosa(parseBoolean(obj[i++]));
			
			addProducao.setAddProgramaIes(new AddProgramaIes(parseLong(obj[i++])));
			addProducao.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
			addProducao.getAddProgramaIes().setNomeIes(parseString(obj[i++]));
			
			addProducao.setAddPrograma(new AddPrograma(parseLong(obj[i++])));
			addProducao.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
			addProducao.getAddPrograma().setNomePrograma(parseString(obj[i++]));
			
			addProducao.setAddContexto(new AddContexto(parseLong(obj[i++])));
			addProducao.getAddContexto().setNomeAreaConcentracao(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeLinhaPesquisa(parseString(obj[i++]));
			addProducao.getAddContexto().setNomeProjeto(parseString(obj[i++]));
			
			AddAutorProducao addAutor = new AddAutorProducao();
			addAutor.setId(parseLong(obj[i++]));
			addAutor.setNumeroOrdem(parseLong(obj[i++]));
			addAutor.setNomeAutor(parseString(obj[i++]));
			addAutor.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			addAutor.getAddDiscente().setNome(parseString(obj[i++]));
			addAutor.setAddDocente(new AddDocente(parseLong(obj[i++])));
			addAutor.getAddDocente().setNome(parseString(obj[i++]));
			addAutor.setAddParticipante(new AddParticipanteExterno(parseLong(obj[i++])));
			addAutor.getAddParticipante().setNome(parseString(obj[i++]));
			addAutor.setAddPosDoc(new AddPosDoc(parseLong(obj[i++])));
			addAutor.getAddPosDoc().setNomePessoaPosDoc(parseString(obj[i++]));

            addAutor.setAddEgresso(new AddEgresso());
            addAutor.getAddEgresso().setId(parseLong(obj[i++]));
            addAutor.getAddEgresso().setNome(parseString(obj[i++]));
			
			if (!resultados.contains(addProducao)) {
				addProducao.setAutores(new ArrayList<AddAutorProducao>());
				addProducao.getAutores().add(addAutor);
				resultados.add(addProducao);
			} else
				resultados.get(resultados.indexOf(addProducao)).getAutores().add(addAutor);
			
		}
		
		return resultados;
	}
	
	public AddProducao findAddTrabalhoConlusaoById(long idTrabalho) {
		
		String sql = " SELECT DISTINCT " +
					 
					 " addProducao.id_add_producao_intelectual, addProducao.nm_producao, " +
					 " addProducao.nm_subtipo_producao, addProducao.dt_defesa, addProducao.in_orient_participou_banca " +
					 
					 " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addPrograma " + 
	
					 " JOIN ppg_coleta.add_producao_intelectual addProducao ON addProducao.id_add_foto_programa = addPrograma.id_add_foto_programa " +
					 " JOIN ppg_coleta.add_foto_programa_ies addProgramaIes ON addProgramaIes.id_add_foto_programa_ies = addProducao.id_add_foto_programa_ies " +
					 " JOIN ppg_coleta.add_producao_autor addAutor ON addAutor.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
					 " JOIN ppg_coleta.add_discente addDiscente ON addDiscente.id_add_discente = addAutor.id_add_discente " +
					 " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = addPrograma.ID_CALENDARIO_EVENTO " +
					 
					 " WHERE addProducao.id_tipo_producao = :idTipoTrabalho " +
					 " AND addProducao.ID_PRODUCAO_INTELECTUAL = :idTrabalho ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		q.setParameter("idTrabalho", idTrabalho);
		
		AddProducao addTrabalho = new AddProducao();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			addTrabalho.setId(parseLong(obj[i++]));
			addTrabalho.setNome(parseString(obj[i++]));
			addTrabalho.setSubtipoProducao(parseString(obj[i++]));
			addTrabalho.setDataDefesa(parseDate(obj[i++]));
			addTrabalho.setOrienPrincipalPartBanca(parseBoolean(obj[i++]));

		}
			
		return addTrabalho;
	}
	
	public List<AddProducao> findProducoesByAddDiscente(long idAddDiscente){
		
		String sql = 	" SELECT producao.NM_PRODUCAO, producao.NM_TIPO_PRODUCAO, producao.NM_SUBTIPO_PRODUCAO, producao.DT_PRODUCAO " + 
						" FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
						" JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao ON producao.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL " + 
						" WHERE autor.ID_ADD_DISCENTE = :idAddDiscente ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idAddDiscente", idAddDiscente);
		
		List<Object[]> lista = q.getResultList();
		List<AddProducao> producoes = new ArrayList<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			AddProducao producao = new AddProducao();
			
			producao.setNome(parseString(obj[i++]));
			producao.setTipoProducao(parseString(obj[i++]));
			producao.setSubtipoProducao(parseString(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			
			producoes.add(producao);
		}
		
		return producoes;
	}

	
	
	public List<Map<String, Object>> findProducaoByProgramaInstituicaoAnoBase(long programaId, List<Long> programasOrigemMigracao, long iesId, List<Integer> anos, 
			String titulo, List<Long> idsDocente, List<Long> tiposId, List<Long> subtiposId, long areaConcentracaoId, long linhaPesquisaId,
			long projetoPesquisaId, List<Long> addProgramaIdsExclusao, long eventoIndicacaoId, PaginacaoListagem paginacao, boolean filtrarIes){
		
		List <Long> ids = null;
		if(ValidatorUtil.isNotEmpty(programasOrigemMigracao)) {
			ids = new ArrayList<Long>(programasOrigemMigracao);
			ids.add(programaId);
		}
		
		String sql =
				"			SELECT " +
				"					addProducao.ID_ADD_PRODUCAO_INTELECTUAL," + 
				"					addProducao.ID_ADD_FOTO_PROGRAMA,"+
				"					addProducao.ID_ADD_FOTO_PROGRAMA_IES, " +
				"					addProducao.NM_PRODUCAO," + 
				"					addProducao.ID_SUBTIPO_PRODUCAO," + 
				"					addProducao.NM_SUBTIPO_PRODUCAO," + 
				"					addProducao.ID_TIPO_PRODUCAO," + 
				"					addProducao.NM_TIPO_PRODUCAO," + 
				"					addProducao.data_producao AS data_producao," + 
				"					addProducao.id_add_docente AS id_add_docente," + 
				"					addProducao.id_docente as id_docente,	"+
				"					addProducao.nm_docente AS nm_docente," + 
				"					addProducao.ID_AREA_CONCENTRACAO AS id_area_concentracao," + 
				"					addProducao.id_linha_pesquisa AS id_linha_pesquisa," + 
				"					addProducao.ID_PROJETO AS id_projeto," +
				"					addProducao.id_programa As id_programa," +
				"					addProducao.ID_DOCUMENTO AS id_documento " +
				"			FROM (" + 
				"				SELECT" + 
				"					addProducao.ID_ADD_PRODUCAO_INTELECTUAL," +
				"					addProducao.ID_ADD_FOTO_PROGRAMA, " +
				"					addProducao.ID_ADD_FOTO_PROGRAMA_IES, " +
				"					addProducao.NM_PRODUCAO," + 
				"					addProducao.ID_SUBTIPO_PRODUCAO," + 
				"					addProducao.NM_SUBTIPO_PRODUCAO," + 
				"					addProducao.ID_TIPO_PRODUCAO," + 
				"					addProducao.NM_TIPO_PRODUCAO," + 
				"					addProducao.dt_producao AS data_producao," + 
				"					autorPrincipal.id_add_docente AS id_add_docente," + 
				"					autorPrincipal.id_docente as id_docente,	"+
				"					autorPrincipal.nm_autor AS nm_docente," + 
				"					contexto.ID_AREA_CONCENTRACAO AS id_area_concentracao," + 
				"					contexto.id_linha_pesquisa AS id_linha_pesquisa," + 
				"					contexto.ID_PROJETO AS id_projeto," +
				"					addIes.ID_PROGRAMA  AS id_programa," +
				" 					addProducao.id_documento AS id_documento " +
				"				FROM" + 
				"					PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd " + 
				"    				JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA = maiorAdd.ID_ADD_FOTO_PROGRAMA " +
				"    				JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO    = maiorAdd.ID_CALENDARIO_EVENTO " + 
				"    				JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON maiorAdd.ID_ADD_FOTO_PROGRAMA = addProducao.ID_ADD_FOTO_PROGRAMA " +
				"					AND addProducao.id_add_foto_programa_ies = addIes.id_add_foto_programa_ies " +
				"				INNER JOIN ( " + 
				"					SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL," + 
				"						docente.ID_ADD_DOCENTE, " + 
				"						docente.id_docente, "+
				"						docente.NM_DOCENTE AS NM_AUTOR " + 
				"					FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
				"					inner JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE" + 
				"					WHERE EXISTS (SELECT 1 FROM PPG_COLETA.ADD_CATEGORIA_DOCENTE cat " +
				"								WHERE ID_ADD_DOCENTE = docente.ID_ADD_DOCENTE " +
				"								AND cat.NM_CATEGORIA_DOCENTE = :categoriaPermanente )" +
				"				) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL AND addProducao.ID_TIPO_PRODUCAO <> 4" + 
				"				LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = addProducao.ID_ADD_CONTEXTO" + 
				"				WHERE maiorAdd.ID_ADD_FOTO_PROGRAMA   = addProducao.ID_ADD_FOTO_PROGRAMA " + 
				"    			AND (addIes.IN_PRINCIPAL_PROGRAMA_IES = 1 OR addIes.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES) ";
		if(iesId > 0)
			sql += "  			AND addIes.ID_IES                     = :ies ";
		
		if(ValidatorUtil.isNotEmpty(ids)) 
			sql += "    AND " + SQLUtil.gerarStringIn("maiorAdd.id_programa", ids);
		else
			sql += "    			AND maiorAdd.ID_PROGRAMA              = :programa " ;
				
		sql +=  "    			AND calendario.AN_BASE               IN :anos " + 
				"    			AND maiorAdd.TP_SITUACAO              = :homologado " +
				"				" + 
				"				UNION ALL" + 
				"	" + 
				"				SELECT" + 
				"					addProducao.ID_ADD_PRODUCAO_INTELECTUAL," +
				"					addProducao.ID_ADD_FOTO_PROGRAMA, " +
				"					addProducao.ID_ADD_FOTO_PROGRAMA_IES, " +
				"					addProducao.NM_PRODUCAO," + 
				"					addProducao.ID_SUBTIPO_PRODUCAO, " + 
				"					addProducao.NM_SUBTIPO_PRODUCAO," + 
				"					addProducao.ID_TIPO_PRODUCAO," + 
				"					addProducao.NM_TIPO_PRODUCAO," + 
				"					addProducao.dt_producao AS data_producao," + 
				"					orientadorPrincipal.id_add_docente AS id_add_docente," + 
				"					orientadorPrincipal.id_docente as id_docente,	"+
				"					orientadorPrincipal.NM_ORIENTADOR AS nm_docente," + 
				"					contexto.ID_AREA_CONCENTRACAO AS id_area_concentracao," + 
				"					contexto.id_linha_pesquisa AS id_linha_pesquisa," + 
				"					contexto.ID_PROJETO AS id_projeto," +
				"					addIes.ID_PROGRAMA  AS id_programa, " +
				"					addProducao.id_documento  AS id_documento " +
				"				FROM" + 
				"					PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd " + 
				"    				JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA = maiorAdd.ID_ADD_FOTO_PROGRAMA " +
				"    				JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO    = maiorAdd.ID_CALENDARIO_EVENTO " + 
				"    				JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON maiorAdd.ID_ADD_FOTO_PROGRAMA = addProducao.ID_ADD_FOTO_PROGRAMA " +
				"				INNER JOIN ( " + 
				"					SELECT " + 
				"						orientadorTcc.ID_ADD_PRODUCAO_INTELECTUAL, " + 
				"						orientadorTcc.IN_PRINCIPAL, " + 
				"						docente.ID_ADD_DOCENTE," + 
				"						docente.id_docente, "+
				"						docente.NM_DOCENTE AS NM_ORIENTADOR " + 
				"					FROM PPG_COLETA.ADD_ORIENTACAO_TCC orientadorTcc " + 
				"						JOIN PPG_COLETA.ADD_ORIENTACAO orientador ON orientador.ID_ADD_ORIENTACAO = orientadorTcc.ID_ADD_ORIENTACAO " + 
				"						JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = orientador.ID_ADD_DOCENTE AND orientadorTcc.IN_PRINCIPAL = 1 " +
				"						WHERE EXISTS (SELECT 1 FROM PPG_COLETA.ADD_CATEGORIA_DOCENTE cat " +
				"										WHERE ID_ADD_DOCENTE = docente.ID_ADD_DOCENTE " +
				"										AND cat.NM_CATEGORIA_DOCENTE = :categoriaPermanente )" +
				"				) orientadorPrincipal ON orientadorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL AND addPRoducao.ID_TIPO_PRODUCAO = 4" + 
				"				LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = addProducao.ID_ADD_CONTEXTO " +
				"				WHERE maiorAdd.ID_ADD_FOTO_PROGRAMA   = addProducao.ID_ADD_FOTO_PROGRAMA " + 
				"    			AND (addIes.IN_PRINCIPAL_PROGRAMA_IES = 1 OR addIes.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES) ";
		if(iesId > 0)
			sql += " AND addIes.ID_IES                     = :ies ";
		
		if(ValidatorUtil.isNotEmpty(ids))
			sql += "    AND " + SQLUtil.gerarStringIn("maiorAdd.id_programa", ids);
		else
			sql += "    			AND maiorAdd.ID_PROGRAMA              = :programa " ;
		
		sql+=	"    			AND calendario.AN_BASE               IN :anos " + 
				"    			AND maiorAdd.TP_SITUACAO              = :homologado " +
				"			)addProducao" +
				" WHERE 1= 1 "+
				" AND NOT EXISTS " + 
				"  (SELECT 1 " + 
				"  		FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO ind " + 
				"  		JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producaoIndicada ON producaoIndicada.ID_ADD_PRODUCAO_INTELECTUAL = ind.ID_ADD_PRODUCAO_INTELECTUAL " + 
				"  		WHERE ind.ID_EVENTO_INDICACAO = :evento " + 
				"  		AND ind.ID_ADD_PRODUCAO_INTELECTUAL = addPRoducao.ID_ADD_PRODUCAO_INTELECTUAL " + 
				"  		AND ind.ID_ADD_DOCENTE = addProducao.id_add_docente ";
		
				if(ValidatorUtil.isNotEmpty(ids))
					sql += "    AND " + SQLUtil.gerarStringIn("ind.id_programa", ids);
				else
					sql += "    			AND ind.ID_PROGRAMA              = :programa " ;
		
		sql += "  ) ";
		
		if (ValidatorUtil.isNotEmpty(titulo)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("addProducao.NM_PRODUCAO", ":titulo");
		}
		if (ValidatorUtil.isNotEmpty(idsDocente)) {
			sql += " AND "+SQLUtil.gerarStringIn("addProducao.ID_DOCENTE", idsDocente);
		}
		if (ValidatorUtil.isNotEmpty(tiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("addProducao.ID_TIPO_PRODUCAO", tiposId);
		}
		if (ValidatorUtil.isNotEmpty(subtiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("addProducao.ID_SUBTIPO_PRODUCAO", subtiposId);
		}
		if (ValidatorUtil.isNotEmpty(areaConcentracaoId)) {
			sql += "	AND addProducao.ID_AREA_CONCENTRACAO = :areaConcentracao ";
		}
		if (ValidatorUtil.isNotEmpty(linhaPesquisaId)) {
			sql += "	AND addProducao.ID_LINHA_PESQUISA = :linhaPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(projetoPesquisaId)) {
			sql += "	AND addProducao.ID_PROJETO = :projetoPesquisa ";
		}
		
		if (ValidatorUtil.isNotEmpty(addProgramaIdsExclusao)) {
			sql += "	AND "+SQLUtil.gerarStringNotIn("addProducao.ID_ADD_PRODUCAO_INTELECTUAL", addProgramaIdsExclusao);
		}
		
		sql += " ORDER BY addProducao.NM_PRODUCAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, ValidatorUtil.isNotEmpty(programasOrigemMigracao) ? 0 : programaId, iesId, anos, filtrarIes,null);
		
		String sqlCount = "SELECT COUNT(1) FROM ("+sql+")";
		
		Query count = getEntityManager().createNativeQuery(sqlCount);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(count, ValidatorUtil.isNotEmpty(programasOrigemMigracao) ? 0 : programaId, iesId, anos, filtrarIes,null);
		
		q.setParameter("categoriaPermanente", "PERMANENTE");
		count.setParameter("categoriaPermanente", "PERMANENTE");
		
		if (ValidatorUtil.isNotEmpty(titulo)) {
			q.setParameter("titulo", "%"+titulo+"%");
			count.setParameter("titulo", "%"+titulo+"%");
		}
		if (ValidatorUtil.isNotEmpty(areaConcentracaoId)) {
			q.setParameter("areaConcentracao", areaConcentracaoId);
			count.setParameter("areaConcentracao", areaConcentracaoId);
		}
		if (ValidatorUtil.isNotEmpty(linhaPesquisaId)) {
			q.setParameter("linhaPesquisa", linhaPesquisaId);
			count.setParameter("linhaPesquisa", linhaPesquisaId);
		}
		if (ValidatorUtil.isNotEmpty(projetoPesquisaId)) {
			q.setParameter("projetoPesquisa", projetoPesquisaId);
			count.setParameter("projetoPesquisa", projetoPesquisaId);
		}
		
		if (ValidatorUtil.isNotEmpty(eventoIndicacaoId)) {
			q.setParameter("evento", eventoIndicacaoId);
			count.setParameter("evento", eventoIndicacaoId);
		}
		
		
		
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		Integer total = parseInteger(count.getSingleResult());
		paginacao.setTotalRegistros(total);

		q.setFirstResult(paginacao.getFirstResult());
		q.setMaxResults(paginacao.getMaxResult());
		List<Object[]> list = q.getResultList();
		
		List<Map<String, Object>> mapa = new ArrayList<Map<String, Object>>();
		
		for (Object[] obj : list) {
			int i = 0;

			Map<String, Object> map = new HashMap<String, Object>();
			map.put("idAddProducao", obj[i++]);
			map.put("idAddFotoPrograma", obj[i++]);
			map.put("idAddFotoProgramaIes", obj[i++]);
			map.put("nomeProducao", obj[i++]);
			map.put("idSubtipoProducao", obj[i++]);
			map.put("nomeSubtipoProducao", obj[i++]);
			map.put("idTipoProducao", obj[i++]);
			map.put("nomeTipoProducao", obj[i++]);
			map.put("dataProducao", obj[i++]);
			map.put("idAddDocente", obj[i++]);
			map.put("idDocente", obj[i++]);
			map.put("nomeDocente", obj[i++]);
			map.put("idAreaConcentracao", obj[i++]);
			map.put("idLinhaPesquisa", obj[i++]);
			map.put("idProjeto", obj[i++]);
			map.put("idPrograma", obj[i++]);
			map.put("idDocumento", obj[i++]);

			mapa.add(map);
		}
		
		return mapa;
	}
	
	public List<AddProducao> findProducaoByProgramaInstituicaoAnoBase(long programaId,List<Long> programasOrigemMigracao, long iesId, List<Integer> anos, 
			String titulo, String nomeAutor, List<Long> tiposId, List<Long> subtiposId, long areaConcentracaoId, long linhaPesquisaId,
			long projetoPesquisaId, List<Long> addProgramaIdsExclusao, PaginacaoListagem paginacao){
		
		
		String sql =" SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		addProducao.NM_PRODUCAO, " + 
					"		addProducao.ID_TIPO_PRODUCAO, " +
					"		addProducao.NM_SUBTIPO_PRODUCAO, " + 
					"		addProducao.DT_DEFESA, " + 
					"		addProducao.DT_PRODUCAO, " +
					"		autorPrincipal.NM_AUTOR, " + 
					//Novos campos
					//"		addProducao.ID_DOCUMENTO AS id_documento, " +
					"		maioradd.id_programa, "+
					" 		REPLACE(detalheProducao.vl_item_formulario, '-', '')"+	
					//
					" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " + 
					"	JOIN ( " + 
					"		SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		COALESCE(discente.NM_DISCENTE, " + 
					"			COALESCE(docente.NM_DOCENTE, " + 
					"				COALESCE(participante.NM_PARTICIPANTE_EXTERNO, " + 
					"					COALESCE(posDoc.NM_PESSOA_POS_DOC , " + 
					"							COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR " + 
						
					"		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
					"		LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE " + 
					"		LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE " + 
					"		LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO " + 
					"		LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC " + 
					"		LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO " + 
					"		WHERE autor.NR_ORDEM = ( " + 
					"			SELECT MIN(autorPrincipal.NR_ORDEM) " + 
					"			FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal " + 
					"			WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL " + 
					"		)" + 
					"	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					"	LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = addProducao.ID_ADD_CONTEXTO " +
					//Novo join para buscar detalhes do arquivo
					" 	LEFT JOIN PPG_COLETA.ADD_PRODUCAO_DETALHE detalheProducao ON detalheProducao.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
					" 	AND detalheProducao.id_tipo_dado = :tipoDadoUpload "; 
					
					
		
		sql +=		DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("addProducao.ID_ADD_FOTO_PROGRAMA", null, iesId > 0, programasOrigemMigracao);
		sql +=		" AND addies.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES ";
		
		if (ValidatorUtil.isNotEmpty(programasOrigemMigracao) && programasOrigemMigracao != null) {
			List<Long> ids = new ArrayList<>(programasOrigemMigracao);
			ids.add(programaId);
			
			sql += "	AND "+SQLUtil.gerarStringIn("maiorAdd.ID_PROGRAMA", ids);
		} 
		
		if (ValidatorUtil.isNotEmpty(titulo)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("addProducao.NM_PRODUCAO", ":titulo");
		}
		if (ValidatorUtil.isNotEmpty(nomeAutor)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("autorPrincipal.NM_AUTOR", ":autor");
		}
		if (ValidatorUtil.isNotEmpty(tiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("addProducao.ID_TIPO_PRODUCAO", tiposId);
		}
		if (ValidatorUtil.isNotEmpty(subtiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("addProducao.ID_SUBTIPO_PRODUCAO", subtiposId);
		}
		if (ValidatorUtil.isNotEmpty(areaConcentracaoId)) {
			sql += "	AND contexto.ID_AREA_CONCENTRACAO = :areaConcentracao ";
		}
		if (ValidatorUtil.isNotEmpty(linhaPesquisaId)) {
			sql += "	AND contexto.ID_LINHA_PESQUISA = :linhaPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(projetoPesquisaId)) {
			sql += "	AND contexto.ID_PROJETO = :projetoPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(addProgramaIdsExclusao)) {
			sql += "	AND "+SQLUtil.gerarStringNotIn("addProducao.ID_ADD_PRODUCAO_INTELECTUAL", addProgramaIdsExclusao);
		}
		
		sql += " ORDER BY addProducao.NM_PRODUCAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, programaId, iesId, anos, iesId > 0,programasOrigemMigracao);
		
		String sqlCount = "SELECT COUNT(1) FROM ("+sql+")";
		Query count = getEntityManager().createNativeQuery(sqlCount);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(count, programaId, iesId, anos, iesId > 0,programasOrigemMigracao);
		
		q.setParameter("tipoDadoUpload", TipoDadoItemFormulario.UPLOAD);
		count.setParameter("tipoDadoUpload", TipoDadoItemFormulario.UPLOAD);
		
		if (ValidatorUtil.isNotEmpty(titulo)) {
			q.setParameter("titulo", "%"+titulo+"%");
			count.setParameter("titulo", "%"+titulo+"%");
		}
		if (ValidatorUtil.isNotEmpty(nomeAutor)) {
			q.setParameter("autor", "%"+nomeAutor+"%");
			count.setParameter("autor", "%"+nomeAutor+"%");
		}
		if (ValidatorUtil.isNotEmpty(areaConcentracaoId)) {
			q.setParameter("areaConcentracao", areaConcentracaoId);
			count.setParameter("areaConcentracao", areaConcentracaoId);
		}
		if (ValidatorUtil.isNotEmpty(linhaPesquisaId)) {
			q.setParameter("linhaPesquisa", linhaPesquisaId);
			count.setParameter("linhaPesquisa", linhaPesquisaId);
		}
		if (ValidatorUtil.isNotEmpty(projetoPesquisaId)) {
			q.setParameter("projetoPesquisa", projetoPesquisaId);
			count.setParameter("projetoPesquisa", projetoPesquisaId);
		}
//		if (programaId > 0 && programasOrigemMigracao.size() == 0) {
//			q.setParameter("programaId", programaId);
//			count.setParameter("programaId", programaId);
//		}
		
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		Integer total = parseInteger(count.getSingleResult());
		paginacao.setTotalRegistros(total);

		q.setFirstResult(paginacao.getFirstResult());
		q.setMaxResults(paginacao.getMaxResult());
		List<Object[]> list = q.getResultList();
		List<AddProducao> result = new ArrayList<AddProducao>();
		
		for (Object[] obj : list) {
			int i = 0;
			
			AddProducao producao = new AddProducao(parseLong(obj[i++]));
			producao.setNome(parseString(obj[i++]));
			producao.setIdTipoProducao(parseLong(obj[i++]));
			producao.setSubtipoProducao(parseString(obj[i++]));
			producao.setDataDefesa(parseDate(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			producao.setAddAutorPrincipal(new AddAutorProducao());
			producao.getAddAutorPrincipal().setNomeAutor(parseString(obj[i++]));
			//Redmine 64567 novas colunas
			long idPrograma = parseLong(obj[i++]);
			if(programasOrigemMigracao.contains(idPrograma))
				producao.setIdProgramaOrigemMigracao(idPrograma);
			
			String idArquivo = parseString(obj[i++]);
			if( ValidatorUtil.isNotEmpty(idArquivo)) {
				producao.setIdArquivo(new Long(idArquivo));
			}
			
			result.add(producao);
		}
		
		return result;
	}
	
	public List<AddProducao> findTrabalhoConclusaoProducaoByProgramaInstituicaoAnoBase(long programaId, List<Long> programasOrigem, long iesId, List<Integer> anos, 
			String titulo, String nomeAutor, String nomeOrientador, boolean isTcc, List<Long> tiposId, List<Long> subtiposId, long areaConcentracaoId, long linhaPesquisaId,
			long projetoPesquisaId, Date inicio, Date fim, List<Long> addProgramaIdsExclusao, boolean iesPrincipal, PaginacaoListagem paginacao){
		
		String sql =" SELECT distinct addProducao.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"  		maioradd.id_programa, " +
					"		addProducao.NM_PRODUCAO, " + 
					"		addProducao.NM_SUBTIPO_PRODUCAO, " + 
					"		addProducao.DT_DEFESA, " + 
					"		addProducao.DT_PRODUCAO, " +
					"		autorPrincipal.NM_AUTOR, " + 
					//" 		addProducao.ID_DOCUMENTO "	 +
					" 		REPLACE(detalheProducao.vl_item_formulario, '-', '')"+	
					" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " + 
					"	JOIN ( " + 
					"		SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		COALESCE(discente.NM_DISCENTE, " + 
					"			COALESCE(docente.NM_DOCENTE, " + 
					"				COALESCE(participante.NM_PARTICIPANTE_EXTERNO, " + 
					"					COALESCE(posDoc.NM_PESSOA_POS_DOC , " + 
					"							COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR " + 
					"		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
					"		LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE " + 
					"		LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE " + 
					"		LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO " + 
					"		LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC " + 
					"		LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO " + 
					"		WHERE autor.NR_ORDEM = ( " + 
					"			SELECT MIN(autorPrincipal.NR_ORDEM) " + 
					"			FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal " + 
					"			WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL " + 
					"		)" + 
					"	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					"	LEFT JOIN ( " + 
					"		SELECT orientadorTcc.ID_ADD_PRODUCAO_INTELECTUAL, orientadorTcc.IN_PRINCIPAL, " + 
					"			COALESCE(docente.NM_DOCENTE, " + 
					"					COALESCE(participante.NM_PARTICIPANTE_EXTERNO, " + 
					"						posDoc.NM_PESSOA_POS_DOC)) AS NM_ORIENTADOR " + 
					"		FROM PPG_COLETA.ADD_ORIENTACAO_TCC orientadorTcc " + 
					"			JOIN PPG_COLETA.ADD_ORIENTACAO orientador ON orientador.ID_ADD_ORIENTACAO = orientadorTcc.ID_ADD_ORIENTACAO " + 
					"			LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = orientador.ID_ADD_DOCENTE " + 
					"			LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = orientador.ID_ADD_PARTICIPANTE_EXTERNO " + 
					"			LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = orientador.ID_ADD_POS_DOC " + 
					"	) orientadorPrincipal ON orientadorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					"		AND orientadorPrincipal.IN_PRINCIPAL = :orientadorPrincipal " + 
					"	LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = addProducao.ID_ADD_CONTEXTO "+
					" 	LEFT JOIN PPG_COLETA.ADD_PRODUCAO_DETALHE detalheProducao ON detalheProducao.id_add_producao_intelectual = addProducao.id_add_producao_intelectual " +
					" 	AND detalheProducao.id_tipo_dado = :tipoDadoUpload ";
					
		sql +=		DaoHelper.getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase("addProducao.ID_ADD_FOTO_PROGRAMA", null, !iesPrincipal, programasOrigem);
		sql +=		" AND addProducao.ID_TIPO_PRODUCAO " + (isTcc ? "" : "!") + "= :tipoTcc ";
		
		if (ValidatorUtil.isNotEmpty(programasOrigem) && programasOrigem != null) {
			List<Long> ids = new ArrayList<>(programasOrigem);
			ids.add(programaId);
			
			sql += "	AND "+SQLUtil.gerarStringIn("maiorAdd.ID_PROGRAMA", ids);
		}

		if (!iesPrincipal)
			sql +=	"	AND EXISTS ( " + 
					"		SELECT 1 FROM PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes " + 
					"		WHERE addIes.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES " + 
					"			AND addIes.ID_IES = :ies)";
		
					
		
		if (ValidatorUtil.isNotEmpty(titulo)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("addProducao.NM_PRODUCAO", ":titulo");
		}
		if (ValidatorUtil.isNotEmpty(nomeAutor)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("autorPrincipal.NM_AUTOR", ":autor");
		}
		if (ValidatorUtil.isNotEmpty(nomeOrientador)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("orientadorPrincipal.NM_ORIENTADOR", ":orientador");
		}
		if (ValidatorUtil.isNotEmpty(tiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("addProducao.ID_TIPO_PRODUCAO", tiposId);
		}
		if (ValidatorUtil.isNotEmpty(subtiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("addProducao.ID_SUBTIPO_PRODUCAO", subtiposId);
		}
		if (ValidatorUtil.isNotEmpty(areaConcentracaoId)) {
			sql += "	AND contexto.ID_AREA_CONCENTRACAO = :areaConcentracao ";
		}
		if (ValidatorUtil.isNotEmpty(linhaPesquisaId)) {
			sql += "	AND contexto.ID_LINHA_PESQUISA = :linhaPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(projetoPesquisaId)) {
			sql += "	AND contexto.ID_PROJETO = :projetoPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(inicio)) {
			sql += "	AND addProducao.DT_DEFESA >= :inicio ";
		}
		if (ValidatorUtil.isNotEmpty(fim)) {
			sql += "	AND addProducao.DT_DEFESA <= :fim";
		}
		if (ValidatorUtil.isNotEmpty(addProgramaIdsExclusao)) {
			sql += "	AND "+SQLUtil.gerarStringNotIn("addProducao.ID_ADD_PRODUCAO_INTELECTUAL", addProgramaIdsExclusao);
		}
		
		sql += " ORDER BY addProducao.NM_PRODUCAO ASC ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoDadoUpload", TipoDadoItemFormulario.UPLOAD);
		
		q.setParameter("orientadorPrincipal", Boolean.TRUE);
		q.setParameter("tipoTcc", TipoProducao.TRABALHO_CONCLUSAO);
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(q, ValidatorUtil.isNotEmpty(programasOrigem) ? 0l : programaId, iesId, anos, !iesPrincipal, programasOrigem);
		
		String sqlCount = "SELECT COUNT(1) FROM ("+sql+")";
		Query count = getEntityManager().createNativeQuery(sqlCount);
		count.setParameter("orientadorPrincipal", Boolean.TRUE);
		count.setParameter("tipoTcc", TipoProducao.TRABALHO_CONCLUSAO);
		count.setParameter("tipoDadoUpload", TipoDadoItemFormulario.UPLOAD);
		
		DaoHelper.setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(count, ValidatorUtil.isNotEmpty(programasOrigem) ? 0l : programaId, iesId, anos, !iesPrincipal,programasOrigem);
		
		if (ValidatorUtil.isNotEmpty(titulo)) {
			q.setParameter("titulo", "%"+titulo+"%");
			count.setParameter("titulo", "%"+titulo+"%");
		}
		if (ValidatorUtil.isNotEmpty(nomeAutor)) {
			q.setParameter("autor", "%"+nomeAutor+"%");
			count.setParameter("autor", "%"+nomeAutor+"%");
		}
		if (ValidatorUtil.isNotEmpty(nomeOrientador)) {
			q.setParameter("orientador", "%"+nomeOrientador+"%");
			count.setParameter("orientador", "%"+nomeOrientador+"%");
		}
		if (ValidatorUtil.isNotEmpty(areaConcentracaoId)) {
			q.setParameter("areaConcentracao", areaConcentracaoId);
			count.setParameter("areaConcentracao", areaConcentracaoId);
		}
		if (ValidatorUtil.isNotEmpty(linhaPesquisaId)) {
			q.setParameter("linhaPesquisa", linhaPesquisaId);
			count.setParameter("linhaPesquisa", linhaPesquisaId);
		}
		if (ValidatorUtil.isNotEmpty(projetoPesquisaId)) {
			q.setParameter("projetoPesquisa", projetoPesquisaId);
			count.setParameter("projetoPesquisa", projetoPesquisaId);
		}
		if (ValidatorUtil.isNotEmpty(inicio)) {
			q.setParameter("inicio", inicio, TemporalType.DATE);
			count.setParameter("inicio", inicio, TemporalType.DATE);
		}
		if (ValidatorUtil.isNotEmpty(fim)) {
			q.setParameter("fim", fim, TemporalType.DATE);
			count.setParameter("fim", fim, TemporalType.DATE);
		}
		
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		Integer total = parseInteger(count.getSingleResult());
		paginacao.setTotalRegistros(total);

		q.setFirstResult(paginacao.getFirstResult());
		q.setMaxResults(paginacao.getMaxResult());
		List<Object[]> list = q.getResultList();
		List<AddProducao> result = new ArrayList<AddProducao>();
		
		for (Object[] obj : list) {
			int i = 0;
			
			AddProducao producao = new AddProducao(parseLong(obj[i++]));
			
			long idPrograma = parseLong(obj[i++]);
			if(programasOrigem.contains(idPrograma))
				producao.setIdProgramaOrigemMigracao(idPrograma);
			
			producao.setNome(parseString(obj[i++]));
			producao.setSubtipoProducao(parseString(obj[i++]));
			producao.setDataDefesa(parseDate(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			producao.setAddAutorPrincipal(new AddAutorProducao());
			producao.getAddAutorPrincipal().setNomeAutor(parseString(obj[i++]));
			//producao.setIdArquivo(parseLong(obj[i++]));
			String idArquivo = parseString(obj[i++]);
			if( ValidatorUtil.isNotEmpty(idArquivo)) {
				producao.setIdArquivo(new Long(idArquivo));
			}
			
			
			result.add(producao);
		}
		
		return result;
	}
	
	public AddProducao findTrabalhoConclusaoProducaoById(long addProgramaId) {
		
		String sql =" SELECT addProducao.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		addProducao.NM_PRODUCAO, " + 
					"		addProducao.ID_TIPO_PRODUCAO, " +
					"		addProducao.NM_TIPO_PRODUCAO, " +
					"		addProducao.NM_SUBTIPO_PRODUCAO, " + 
					"		addProducao.DT_DEFESA, " +
					"		addProducao.DT_PRODUCAO, " +
					"		autorPrincipal.NM_AUTOR " + 
					" FROM PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao " + 
					"	JOIN ( " + 
					"		SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					"		COALESCE(discente.NM_DISCENTE, " + 
					"			COALESCE(docente.NM_DOCENTE, " + 
					"				COALESCE(participante.NM_PARTICIPANTE_EXTERNO, " + 
					"					COALESCE(posDoc.NM_PESSOA_POS_DOC , " + 
					"							COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR " + 
					"		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
					"		LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE " + 
					"		LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE " + 
					"		LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO " + 
					"		LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC " + 
					"		LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO " + 
					"		WHERE autor.NR_ORDEM = ( " + 
					"			SELECT MIN(autorPrincipal.NR_ORDEM) " + 
					"			FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal " + 
					"			WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL " + 
					"		)" + 
					"	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					" WHERE addProducao.ID_ADD_PRODUCAO_INTELECTUAL = :id ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", addProgramaId);
		
		
		try {
			int i = 0;
			Object[] obj = (Object[]) q.getSingleResult();
			
			AddProducao producao = new AddProducao(parseLong(obj[i++]));
			producao.setNome(parseString(obj[i++]));
			producao.setIdTipoProducao(parseLong(obj[i++]));
			producao.setTipoProducao(parseString(obj[i++]));
			producao.setSubtipoProducao(parseString(obj[i++]));
			producao.setDataDefesa(parseDate(obj[i++]));
			producao.setDataProducao(parseDate(obj[i++]));
			producao.setAddAutorPrincipal(new AddAutorProducao());
			producao.getAddAutorPrincipal().setNomeAutor(parseString(obj[i++]));
				
			return producao;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public Long findIdDocumentoByProducao(long producaoId) {
		
		String sqlTipoArquivo = "SELECT detalheProducao.VL_ITEM_FORMULARIO as valor "
				+ " FROM PPG_COLETA.ADD_PRODUCAO_DETALHE detalheProducao "
				+ " WHERE 1=1 "
				+ " AND detalheProducao.id_tipo_dado = :tipoItemFormulario "
				+ " AND detalheProducao.id_add_producao_intelectual = :idProducao ";
		
		Query q = getEntityManager().createNativeQuery(sqlTipoArquivo);
		q.setParameter("idProducao", producaoId);
		q.setParameter("tipoItemFormulario", TipoDadoItemFormulario.UPLOAD);
		
		List<Object> results = q.getResultList();
		Long idDocumento = 0l;
		if(!results.isEmpty()) {
			Object result = results.get(0);
			if (result instanceof String) {
		        String strResult = (String) result;
		        if (!strResult.isEmpty()) {
		            try {
		                idDocumento = Long.valueOf(strResult);
		            } catch (NumberFormatException e) {
		                System.err.println("Erro ao converter para Long: " + strResult);
		            }
		        }
		    }
		}
		
		
		return  idDocumento;

		
	}
}
