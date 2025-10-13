package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDocumento;

/**
 * Responsável por conter as consultas referentes ao detalhamento da documentação de programa
 * 
 * @author taeko
 *
 */
public class DocumentacaoDetalheDao extends GenericDao {

	/** 
	 * Verifica se existe outra documentação com o mesmo assunto e ano base
	 * 
	 * @param idDetalhe - Identificador para ser excluido da verificação
	 * @param assunto
	 * @param anoBase
	 * @return
	 */
	public boolean existeDocumentacaoDetalhe(long idDetalhe, String assunto, long anoBase){
		String sql = " SELECT COUNT(detalhe.ID_DOCUMENTACAO_DETALHE) "+
					 " FROM PPG_GESTAO.DOCUMENTACAO_DETALHE detalhe "+
					 " WHERE detalhe.ID_DOCUMENTACAO_DETALHE <> :idDetalhe " +
					 "	AND detalhe.AN_BASE = :anoBase "+
					 "	AND "+SQLUtil.gerarLikeSemAcentos("detalhe.DS_ASSUNTO", ":assunto");
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDetalhe", idDetalhe);
		q.setParameter("anoBase", anoBase);
		q.setParameter("assunto", assunto);
		
		return parseInteger(q.getSingleResult()) > 0;
	}
	
	/**
	 * Consulta geral utilizada na listagem do caso de uso
	 * 
	 * @param assunto
	 * @param anoBase
	 * @param paginacao
	 * @return
	 */
	public List<DocumentacaoDetalhe> findGeral(String assunto, int anoBase, String programa, String nomeDocumento, Long idTipoDocumento, Boolean avaliacao, List<Long> idsAraeaAvaliacao, PaginacaoListagem paginacao){
		
		boolean whereAssunto = isNotEmpty(assunto);
		boolean whereAnoBase = isNotEmpty(anoBase);
		boolean wherePrograma = ValidatorUtil.isNotEmpty(programa);
		boolean whereNomeDocumento = ValidatorUtil.isNotEmpty(nomeDocumento);
		boolean whereTipoDocumento = ValidatorUtil.isNotEmpty(idTipoDocumento);
		boolean whereAvaliacao = ValidatorUtil.isNotEmpty(avaliacao);
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idsAraeaAvaliacao);
		
		String projecao = " SELECT DISTINCT detalhe.ID_DOCUMENTACAO_DETALHE, " +
						 "		  detalhe.DS_ASSUNTO, " +
						 "		  detalhe.AN_BASE ";
		String sql = " FROM PPG_GESTAO.DOCUMENTACAO_DETALHE detalhe " +
						" JOIN PPG_GESTAO.DOCUMENTACAO_PROGRAMA docProg ON docProg.ID_DOCUMENTACAO_DETALHE = detalhe.ID_DOCUMENTACAO_DETALHE " +
						" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = docProg.ID_PROGRAMA " +
						" JOIN PPG_GESTAO.DOCUMENTACAO_DOCUMENTO doc ON doc.ID_DOCUMENTACAO_DETALHE = detalhe.ID_DOCUMENTACAO_DETALHE " +
						" JOIN CORPORATIVO.TIPO_DOCUMENTO tpDoc ON tpDoc.ID_TIPO_DOCUMENTO = doc.ID_TIPO_DOCUMENTO " +
						" JOIN DOC.DOCUMENTO d ON d.ID_DOCUMENTO = doc.ID_DOCUMENTO " +
						" JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = programa.id_area_conhecimento_atual " +
						" JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao " +
						" WHERE 1 = 1 ";
		
		if (whereAnoBase)
			sql += "	AND detalhe.AN_BASE = :anoBase ";
		
		if (whereAssunto)
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("detalhe.DS_ASSUNTO", ":assunto");
		
		if (wherePrograma)
			sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":programa") +
						 " OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":programa") + " ) ";
		
		if (whereNomeDocumento)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("d.NM_ARQUIVO", ":nomeDocumento");
		
		if (whereTipoDocumento)
			sql += " AND doc.ID_TIPO_DOCUMENTO = :idTipoDocumento ";
		
		if (whereAvaliacao)
			sql += " AND doc.IN_DOCUMENTO_AVALIACAO = :avaliacao ";

		if(whereAreaAvaliacao)
			//sql += " AND areaav.id_area_avaliacao = :idAreaAvaliacao  ";
		    sql += " AND "+SQLUtil.gerarStringIn("areaav.ID_AREA_AVALIACAO", idsAraeaAvaliacao);
		
		Query q = getEntityManager().createNativeQuery(projecao+sql);
		
		if (whereAnoBase)
			q.setParameter("anoBase", anoBase);
		
		if (whereAssunto)
			q.setParameter("assunto", "%"+assunto+"%");
		
		if (wherePrograma)
			q.setParameter("programa", programa);
		
		if (whereNomeDocumento)
			q.setParameter("nomeDocumento", nomeDocumento);
		
		if (whereTipoDocumento)
			q.setParameter("idTipoDocumento", idTipoDocumento);
		
		if (whereAvaliacao)
			q.setParameter("avaliacao", avaliacao);

		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT detalhe.ID_DOCUMENTACAO_DETALHE) "+sql);
			
			if (whereAnoBase)
				count.setParameter("anoBase", anoBase);
			
			if (whereAssunto)
				count.setParameter("assunto", "%"+assunto+"%");
			
			if (wherePrograma)
				count.setParameter("programa", programa);
			
			if (whereNomeDocumento)
				count.setParameter("nomeDocumento", nomeDocumento);
			
			if (whereTipoDocumento)
				count.setParameter("idTipoDocumento", idTipoDocumento);
			
			if (whereAvaliacao)
				count.setParameter("avaliacao", avaliacao);


			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<DocumentacaoDetalhe> resultado = new ArrayList<DocumentacaoDetalhe>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentacaoDetalhe detalhe = new DocumentacaoDetalhe();
			detalhe.setId(parseLong(obj[i++]));
			detalhe.setAssunto(parseString(obj[i++]));
			detalhe.setAnoBase(parseInteger(obj[i++]));
			
			resultado.add(detalhe);
		}
		
		return resultado;
	}
	
	/**
	 * Recupera as documentações associadas ao programa nos anos bases.
	 * 
	 * @param idPrograma
	 * @param anosBase
	 * @return
	 */
	public List<DocumentacaoDetalhe> findByAvaliacaoPrograma(long idPrograma, List<Integer> anosBase){
		
		String sql = " SELECT detalhe.ID_DOCUMENTACAO_DETALHE, detalhe.DS_ASSUNTO, detalhe.AN_BASE," +
					 "		  detalheDocumento.ID_DOCUMENTACAO_DOCUMENTO, detalheDocumento.ID_DOCUMENTO," +
					 "		  tipoDocumento.ID_TIPO_DOCUMENTO, tipoDocumento.NM_TIPO_DOCUMENTO " +
					 " FROM PPG_GESTAO.DOCUMENTACAO_DETALHE detalhe " +
					 "	JOIN PPG_GESTAO.DOCUMENTACAO_PROGRAMA detalhePrograma ON detalhePrograma.ID_DOCUMENTACAO_DETALHE = detalhe.ID_DOCUMENTACAO_DETALHE" +
					 "	JOIN PPG_GESTAO.DOCUMENTACAO_DOCUMENTO detalheDocumento ON detalheDocumento.ID_DOCUMENTACAO_DETALHE = detalhe.ID_DOCUMENTACAO_DETALHE" +
					 "	JOIN CORPORATIVO.TIPO_DOCUMENTO tipoDocumento ON tipoDocumento.ID_TIPO_DOCUMENTO = detalheDocumento.ID_TIPO_DOCUMENTO" +
					 " WHERE detalheDocumento.IN_DOCUMENTO_AVALIACAO = :avaliacao " +
					 " 	AND detalhePrograma.ID_PROGRAMA = :idPrograma " +
					 "	AND "+SQLUtil.gerarStringIn("detalhe.AN_BASE", anosBase);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("avaliacao", Boolean.TRUE);
		q.setParameter("idPrograma", idPrograma);
		
		List<DocumentacaoDetalhe> resultado = new ArrayList<DocumentacaoDetalhe>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			DocumentacaoDetalhe detalhe = new DocumentacaoDetalhe();
			detalhe.setId(parseLong(obj[i++]));
			detalhe.setAssunto(parseString(obj[i++]));
			detalhe.setAnoBase(parseLong(obj[i++]));
			DocumentacaoDocumento documento = new DocumentacaoDocumento();
			documento.setId(parseLong(obj[i++]));
			documento.setIdDocumento(parseLong(obj[i++]));
			documento.setTipoDocumento(new TipoDocumento(parseLong(obj[i++])));
			detalhe.setNmTpDocumento(parseString(obj[i++]));
			
			detalhe.setDocumentacaoDocumento(new ArrayList<DocumentacaoDocumento>());
			detalhe.getDocumentacaoDocumento().add(documento);
			
			if (!resultado.contains(detalhe))
				resultado.add(detalhe);
			else {
				int index = resultado.indexOf(detalhe);
				if (!resultado.get(index).getDocumentacaoDocumento().contains(documento))
					resultado.get(index).getDocumentacaoDocumento().add(documento);
			}
			
		}
		
		return resultado;
	}
	
	/**
	 * Consulta utilizada na listagem de todos os documentos vínculados ao programa.
	 * 
	 * @param assunto
	 * @param anoBase
	 * @param paginacao
	 * @return
	 */
	public List<DocumentacaoDetalhe> findGeralDocumentacaoPrograma(String assunto, int anoBase, long programaId,String codigoPrograma, long idIes,String nomeDocumento, Long idTipoDocumento, Boolean avaliacao, long idAreaAvaliacao,String tipoVisualizacao, PaginacaoListagem paginacao){
		
		boolean whereAssunto = isNotEmpty(assunto);
		boolean whereAnoBase = isNotEmpty(anoBase);
		boolean wherePrograma = ValidatorUtil.isNotEmpty(programaId);
		boolean whereCodigoPrograma = ValidatorUtil.isNotEmpty(codigoPrograma);
		boolean whereNomeDocumento = ValidatorUtil.isNotEmpty(nomeDocumento);
		boolean whereTipoDocumento = ValidatorUtil.isNotEmpty(idTipoDocumento);
		boolean whereAvaliacao = avaliacao;
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		
		String projecao = " SELECT " +
						//" 	  tipoSolAlteracao.DS_TIPO_SOLICITACAO_ALTERACAO, "+
						//" 	  solAlteracao.NR_SOLICITACAO, " +
						//"	  solAlteracao.AN_SOLICITACAO, "+
						" 	  detalhe.ID_DOCUMENTACAO_DETALHE, " +
						 "	   detalhe.DS_ASSUNTO, " +
						 "	   detalhe.AN_BASE, "+
						 " 	   programa.NM_PROGRAMA, 	"+
						 "	   programa.CD_PROGRAMA_PPG,	" +
						 "	   pessoa.NM_PESSOA,	"+
						 " 	   ies.SG_INSTITUICAO_ENSINO, 	" +
						 "     modalidade.nm_modalidade_ensino, "+
						 
						 " (SELECT LISTAGG(grau.nm_grau_academico, ' | ')   " + 
						"    		WITHIN GROUP (ORDER BY grau.nm_grau_academico) AS grau  " + 
						"    		FROM curso.curso_ppg c1  " + 
						"    		JOIN corporativo.grau_academico grau ON c1.id_grau_academico = grau.id_grau_academico  " + 
						"    		WHERE c1.id_programa = programa.id_programa  " + 
						"		) AS NM_GRAU_PROGRAMA , " + 
						"  areaAv.nm_area_avaliacao , "   + 
						"  doc.IN_DOCUMENTO_AVALIACAO, "  + 
						"  d.nm_arquivo ," + 
						"  tpDoc.nm_tipo_documento "
						 ;
		String sql = " FROM PPG_GESTAO.DOCUMENTACAO_DETALHE detalhe " +
						" JOIN PPG_GESTAO.DOCUMENTACAO_PROGRAMA docProg ON docProg.ID_DOCUMENTACAO_DETALHE = detalhe.ID_DOCUMENTACAO_DETALHE " +
						" JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = docProg.ID_PROGRAMA " +
						" JOIN ppg_gestao.programa_instituicao_ensino pies on pies.id_programa = programa.id_programa"+
						" JOIN CORPORATIVO.instituicao_ensino ies on ies.id_instituicao_ensino = pies.id_instituicao_ensino "+
						" JOIN CORPORATIVO.PESSOA pessoa ON ies.ID_INSTITUICAO_ENSINO = pessoa.ID_PESSOA " +
						" JOIN corporativo.modalidade_ensino modalidade ON modalidade.id_modalidade_ensino = programa.id_modalidade_ensino " +
						" JOIN PPG_GESTAO.DOCUMENTACAO_DOCUMENTO doc ON doc.ID_DOCUMENTACAO_DETALHE = detalhe.ID_DOCUMENTACAO_DETALHE " +
						" JOIN CORPORATIVO.TIPO_DOCUMENTO tpDoc ON tpDoc.ID_TIPO_DOCUMENTO = doc.ID_TIPO_DOCUMENTO " +
						" JOIN DOC.DOCUMENTO d ON d.ID_DOCUMENTO = doc.ID_DOCUMENTO "+  
//						//03/12/24 novos campos	
//						" LEFT JOIN PPG_GESTAO.SOLICITACAO_DOCUMENTO sd ON sd.ID_DOCUMENTO = d.ID_DOCUMENTO "+
//						" LEFT JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO solAlteracao ON solAlteracao.ID_SOLICITACAO = sd.ID_SOLICITACAO "+ 
//						" JOIN PPG_GESTAO.TIPO_SOL_ALTERACAO tipoSolAlteracao ON tipoSolAlteracao.ID_TP_SOL_ALTERACAO = solAlteracao.ID_TIPO_SOLICITACAO_ALTERACAO "+
						" JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = programa.id_area_conhecimento_atual " +
						" JOIN corporativo.area_avaliacao areaAv on areaav.id_area_avaliacao = area.id_area_avaliacao " +
						" WHERE 1 = 1 ";
		
		if (whereAnoBase)
			sql += "	AND detalhe.AN_BASE = :anoBase ";
		
		if (whereAssunto)
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("detalhe.DS_ASSUNTO", ":assunto");
		
		if (wherePrograma)
			sql += " AND programa.ID_PROGRAMA = :idPrograma";
		
		if (whereCodigoPrograma)
			sql += " AND programa.CD_PROGRAMA_PPG = :codigoPrograma ";

		if (whereIes && idIes > 0)
			sql += " AND  pies.id_instituicao_ensino = :idIes";

		if (whereNomeDocumento)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("d.NM_ARQUIVO", ":nomeDocumento");
		
		if (whereTipoDocumento)
			sql += " AND doc.ID_TIPO_DOCUMENTO = :idTipoDocumento ";
		
		if (whereAvaliacao) 
			sql += " AND doc.IN_DOCUMENTO_AVALIACAO = :avaliacao ";
		
		if(whereAreaAvaliacao)
			sql += " AND areaav.id_area_avaliacao = :idAreaAvaliacao  ";
		
		sql +=" ORDER BY detalhe.AN_BASE , detalhe.DS_ASSUNTO ";
		
		Query q = getEntityManager().createNativeQuery(projecao+sql);
		
		if (whereAnoBase)
			q.setParameter("anoBase", anoBase);
		
		if (whereAssunto)
			q.setParameter("assunto", "%"+assunto+"%");
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if (wherePrograma)
			q.setParameter("idPrograma", programaId);
		
		if (whereCodigoPrograma)
			q.setParameter("codigoPrograma", codigoPrograma);
		
		if (whereNomeDocumento)
			q.setParameter("nomeDocumento", nomeDocumento);
		
		if (whereTipoDocumento)
			q.setParameter("idTipoDocumento", idTipoDocumento);
		
		if (whereAvaliacao)
			q.setParameter("avaliacao", avaliacao);
		
		if (whereAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);


		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(detalhe.ID_DOCUMENTACAO_DETALHE) "+sql);
			
			if (whereAnoBase)
				count.setParameter("anoBase", anoBase);
			
			if (whereAssunto)
				count.setParameter("assunto", "%"+assunto+"%");
			
			if (whereIes)
				count.setParameter("idIes", idIes);
			
			if (wherePrograma)
				count.setParameter("idPrograma", programaId);
			
			if (whereCodigoPrograma)
				count.setParameter("codigoPrograma", codigoPrograma);
			
			if (whereNomeDocumento)
				count.setParameter("nomeDocumento", nomeDocumento);
			
			if (whereTipoDocumento)
				count.setParameter("idTipoDocumento", idTipoDocumento);
			
			if (whereAvaliacao)
				count.setParameter("avaliacao", avaliacao);
			
			if (whereAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);


			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<DocumentacaoDetalhe> resultado = new ArrayList<DocumentacaoDetalhe>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentacaoDetalhe detalhe = new DocumentacaoDetalhe();
//			detalhe.setTipoSolicitacao(parseString(obj[i++]));
//			detalhe.setNumeroSolicitacao(parseInteger(obj[i++]));
//			detalhe.setAnoSolicitacao(parseLong(obj[i++]));
			
			detalhe.setId(parseLong(obj[i++]));
			detalhe.setAssunto(parseString(obj[i++]));
			detalhe.setAnoBase(parseInteger(obj[i++]));
			
			detalhe.setNomePrograma(parseString(obj[i++]));
			detalhe.setCodigoPrograma(parseString(obj[i++]));
			detalhe.setNomeIes(parseString(obj[i++]));
			detalhe.setSiglaIes(parseString(obj[i++]));
			detalhe.setNomeModalidade(parseString(obj[i++]));
			detalhe.setGrauAcademico(parseString(obj[i++]));
			detalhe.setAreaAvaliacao(parseString(obj[i++]));
			int flagDocutilizadoAvaliacao = parseInteger(obj[i++]);
			if(flagDocutilizadoAvaliacao == 1) {
				detalhe.setDocUtilizadoNaAvaliacao("Sim");	
			}else {
				detalhe.setDocUtilizadoNaAvaliacao("Não");
			}
			String nomeDocumentoAtual = parseString(obj[i++]);
			if(nomeDocumentoAtual != null && nomeDocumentoAtual.length() > 33 && tipoVisualizacao.equalsIgnoreCase("html")) {
				String extensao = getExtensao(nomeDocumentoAtual);
				detalhe.setNomeDocumento(nomeDocumentoAtual.substring(0,33)+"...."+extensao);	
			}else {
				detalhe.setNomeDocumento(nomeDocumentoAtual);
			}
			
			
			
			detalhe.setNmTpDocumento(parseString(obj[i++]));
			
			resultado.add(detalhe);
		}
		
		return resultado;
	}
	
	public static String getExtensao(String nomeArquivo) {
        if (nomeArquivo != null && nomeArquivo.contains(".")) {
            return nomeArquivo.substring(nomeArquivo.lastIndexOf(".") + 1);
        }
        return ""; // Retorna uma string vazia se não houver extensão
    }

}
