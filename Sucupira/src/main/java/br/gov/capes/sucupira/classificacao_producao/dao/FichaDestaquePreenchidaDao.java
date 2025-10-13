package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EstornoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

public class FichaDestaquePreenchidaDao extends GenericDao {


    public static final String ORDER_BY = " ORDER BY addProducao.NM_PRODUCAO ";

    public List<FichaDestaquePreenchidaDto> findGeralByEventoEgresso(long idEvento,
                                                                     long idArea,
                                                                     long idSituacao,
                                                                     long idPessoaConsultor,
                                                                     long idPrograma,
                                                                     long iesId,
                                                                     long idModalidade,
                                                                     long idAreaBasica,
                                                                     List<Long> idsFichas,
                                                                     PaginacaoListagem paginacao) {
        return this.findByEventoEgresso(idEvento, idArea, idSituacao, idPessoaConsultor, idPrograma, iesId, idModalidade, idAreaBasica,
        		idsFichas, false, false, paginacao);
    }
   
    public List<FichaDestaquePreenchidaDto> findGeralByEventoEgresso(long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId, 
            long idModalidade,
            long idAreaBasica,
            List<Long> idsFichas,
            PaginacaoListagem paginacao,
            int indexColunaOrdenacao, List<Integer> anoBase) {
    	return this.findByEventoEgresso(idEvento, idArea, idSituacao, idPessoaConsultor, idPrograma, iesId, idModalidade, idAreaBasica,
    			idsFichas, false, false, paginacao, indexColunaOrdenacao, anoBase);
	}

    public List<FichaDestaquePreenchidaDto> findElegiveisEstornoByEventoEgresso(long idEvento,
                                                                                long idArea,
                                                                                long idSituacao,
                                                                                long idPessoaConsultor,
                                                                                List<Long> idsFichas,
                                                                                PaginacaoListagem paginacao) {
        return this.findByEventoEgresso(idEvento, idArea, idSituacao, idPessoaConsultor, 0, 0, 0, 0, idsFichas,
                true, false, paginacao);
    }

    public List<FichaDestaquePreenchidaDto> findComSolicitacaoEstornoByEventoEgresso(long idEvento,
                                                                                     long idArea,
                                                                                     long idSituacao,
                                                                                     long idPessoaConsultor,
                                                                                     List<Long> idsFichas,
                                                                                     PaginacaoListagem paginacao) {
        return this.findByEventoEgresso(idEvento, idArea, idSituacao, idPessoaConsultor, 0, 0, 0, 0, idsFichas,
                false, true, paginacao);
    }

    private List<FichaDestaquePreenchidaDto> findByEventoEgresso(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId,
            long idModalidade, 
            long idAreaBasica, 
            List<Long> idsFichas,
            boolean somenteElegiveisEstorno,
            boolean somenteEstornoPendente,
            PaginacaoListagem paginacao
    ) {
    	return findByEventoEgresso(
                idEvento,
                idArea,
                idSituacao,
                idPessoaConsultor,
                idPrograma,
                iesId,
                idModalidade, 
                idAreaBasica, 
                idsFichas,
                somenteElegiveisEstorno,
                somenteEstornoPendente,
                paginacao,
                0, null);
    }

    private List<FichaDestaquePreenchidaDto> findByEventoEgresso(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId,
            long idModalidade, 
            long idAreaBasica, 
            List<Long> idsFichas,
            boolean somenteElegiveisEstorno,
            boolean somenteEstornoPendente,
            PaginacaoListagem paginacao,
            int indexColunaOrdenacao,  List<Integer> anoBase
    ) {
        String select = " SELECT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO , addDiscente.NM_DISCENTE, fotoProgIes.SG_IES, foto.CD_PROGRAMA, ltrim(foto.NM_PROGRAMA) as NM_PROGRAMA, consultor.ID_PESSOA_SAE, " +
                " fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA, fichaPreenchida.TX_JUSTIFICATIVA_HOMOLOGACAO,  " +
        		" foto.nm_modalidade, foto.nm_area_avaliacao";

        StringBuilder from = new StringBuilder()
                .append("    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao ")
                .append("    JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE ")
                .append("    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addDiscente.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES ")
                .append("    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA ")
				.append("    JOIN PPG_GESTAO.programa_ppg ppg on ppg.id_programa = foto.id_programa ")
                .append("    JOIN corporativo.area_conhecimento ac ON ac.id_area_conhecimento = ppg.id_area_conhecimento_atual ")
                .append("    JOIN corporativo.area_avaliacao aa ON aa.id_area_avaliacao = ac.id_area_avaliacao ")
                .append("    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_EGRESSO = indicacao.ID_INDICACAO_DESTAQUE_EGRESSO ")
                .append("    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA ")
                .append("    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE ")
                .append("    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA ")
                .append("	INNER JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = foto.ID_CALENDARIO_EVENTO ");

        StringBuilder where = new StringBuilder()
                .append("    WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento ");
                if(idArea>0){
                where.append("    AND aa.ID_AREA_AVALIACAO = :idArea ");
                }
          where.append("    AND (0=:idSituacao OR fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = :idSituacao OR ( ")
                .append("																				fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA IS NULL AND :idSituacao=:idSituacaoNaoPreenchida ) ")
                .append("																			) ")
                .append("    AND (0=:idPessoaConsultor OR consultor.ID_PESSOA_SAE = :idPessoaConsultor) ");

        if (!idsFichas.isEmpty()) {
            where.append("   AND ")
                    .append(SQLUtil.gerarStringIn("fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA", idsFichas));
        }

        if (somenteElegiveisEstorno) {
            where.append(" AND not exists ( ");
            where.append("      select null from PPG_CLASSIFICACAO_PRODUCAO.estorno_ficha_destaque estorno ");
            where.append("      where estorno.id_ficha_destaque_preenchida = fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA ");
            where.append("      and estorno.st_estorno_ficha = :situacaoEstorno");
            where.append(" ) ");
        }

        if (somenteEstornoPendente) {
            where.append(" AND exists ( ");
            where.append("      select null from PPG_CLASSIFICACAO_PRODUCAO.estorno_ficha_destaque estorno ");
            where.append("      where estorno.id_ficha_destaque_preenchida = fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA ");
            where.append("      and estorno.st_estorno_ficha = :situacaoEstorno");
            where.append(" ) ");
        }

        if(idPrograma > 0) 
        	where.append(" AND foto.id_programa = :idPrograma ");
        
        if(iesId > 0) 
        	where.append(" AND fotoProgIes.id_ies = :iesId ");
        
        if(idModalidade > 0) 
        	where.append(" AND foto.id_modalidade = :idModalidade");
        
        if(idAreaBasica > 0) 
        	where.append(" AND ac.id_area_conhecimento = :idAreaBasica ");
        
        if(anoBase != null && !anoBase.isEmpty())
        	where.append(" AND " + SQLUtil.gerarStringIn("calendario.AN_BASE ", anoBase));
        
        String orderBy = " ORDER BY addDiscente.NM_DISCENTE ";
        if(indexColunaOrdenacao != 0) {
        	orderBy = " ORDER BY " + indexColunaOrdenacao;
        }

        Query q = getEntityManager().createNativeQuery(select +
                from +
                where +
                orderBy);

        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }

        q.setParameter("idSituacao", idSituacao);
        q.setParameter("idPessoaConsultor", idPessoaConsultor);
        q.setParameter("idSituacaoNaoPreenchida", TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
        
        if (somenteElegiveisEstorno || somenteEstornoPendente) {
            q.setParameter("situacaoEstorno", EstornoFichaDestaque.SOLICITADA);
        }
        
        if(idPrograma > 0) 
        	q.setParameter("idPrograma", idPrograma);
        
        if(iesId > 0) 
        	q.setParameter("iesId", iesId);
        
        if(idModalidade > 0) 
        	q.setParameter("idModalidade", idModalidade);

        if(idAreaBasica > 0) 
        	q.setParameter("idAreaBasica", idAreaBasica);
        
        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO) " +
                    from +
                    where);

            count.setParameter("idEvento", idEvento);
            if(idArea>0){
                count.setParameter("idArea", idArea);
            }
            count.setParameter("idSituacao", idSituacao);
            count.setParameter("idPessoaConsultor", idPessoaConsultor);
            count.setParameter("idSituacaoNaoPreenchida", TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
            
            if (somenteElegiveisEstorno || somenteEstornoPendente) {
                count.setParameter("situacaoEstorno", EstornoFichaDestaque.SOLICITADA);
            }
            
            if(idPrograma > 0) 
            	count.setParameter("idPrograma", idPrograma);
            
            if(iesId > 0) 
            	count.setParameter("iesId", iesId);
            
            if(idModalidade > 0) 
            	count.setParameter("idModalidade", idModalidade);

            if(idAreaBasica > 0) 
            	count.setParameter("idAreaBasica", idAreaBasica);

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdPessoaConsultor(parseLong(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setIdSituacaoFicha(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));
            dto.setTxJustificativa(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null) {
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);
                dto.setIdSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
            }

            dto.setEventoEgresso(true);
            dto.setIdEvento(idEvento);
            dto.setIdArea(idArea);
            dto.setModalidadePrograma(parseString(obj[i++]));
            dto.setNomeArea(parseString(obj[i++]));

            fichas.add(dto);
        }

        return fichas;
    }

    public List<FichaDestaquePreenchidaDto> findGeralByEventoProducao(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId,
            String titulo,
            long idModalidade,
            long idAddDocente,
            long idAreaBasica,
            List<Long> idsFichas,
            PaginacaoListagem paginacao
    ) {
        return findByEventoProducao(idEvento, idArea, idSituacao, idPessoaConsultor, idPrograma, iesId, titulo, idModalidade, idAddDocente, idAreaBasica, 
        		idsFichas, false,false, paginacao);
    }
    
    public List<FichaDestaquePreenchidaDto> findGeralByEventoProducao(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId,
            String titulo,
            long idModalidade,
            long idAddDocente,
            long idAreaBasica,
            List<Long> idsFichas,
            PaginacaoListagem paginacao,
            int indexColunaOredenacao,  
            List<Integer> anoBase, boolean isConsulta
    ) {
        return findByEventoProducao(idEvento, idArea, idSituacao, idPessoaConsultor, idPrograma, iesId, titulo, idModalidade, idAddDocente, idAreaBasica, 
        		idsFichas, false,false, paginacao, indexColunaOredenacao, anoBase, isConsulta);
    }    

    public List<FichaDestaquePreenchidaDto> findElegiveisEstornoByEventoProducao(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            List<Long> idsFichas,
            PaginacaoListagem paginacao
    ) {
        return findByEventoProducao(idEvento, idArea, idSituacao, idPessoaConsultor, 0, 0, null, 0, 0, 0, idsFichas,
                true,false, paginacao);
    }

    public List<FichaDestaquePreenchidaDto> findComSolicitacaoEstornoByEventoProducao(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            List<Long> idsFichas,
            PaginacaoListagem paginacao
    ) {
        return findByEventoProducao(idEvento, idArea, idSituacao, idPessoaConsultor, 0, 0, null, 0, 0, 0, idsFichas,
                false,true, paginacao);
    }


    public List<FichaDestaquePreenchidaDto> findByEventoProducao(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId,
            String titulo,
            long idModalidade, 
            long idAddDocente,
            long idAreaBasica,
            List<Long> idsFichas,
            boolean somenteElegiveisEstorno,
            boolean somenteEstornoPendente,
            PaginacaoListagem paginacao
            
    ){
    	return findByEventoProducao(
    			idEvento, 
    			idArea,
    			idSituacao,
                idPessoaConsultor,
                idPrograma,
                iesId,
                titulo,
                idModalidade, 
                idAddDocente,
                idAreaBasica,
                idsFichas,
                somenteElegiveisEstorno,
                somenteEstornoPendente,
                paginacao,
                0, null, false
    			);
    }
    
    public List<FichaDestaquePreenchidaDto> findByEventoProducao(
            long idEvento,
            long idArea,
            long idSituacao,
            long idPessoaConsultor,
            long idPrograma,
            long iesId,
            String titulo,
            long idModalidade, 
            long idAddDocente,
            long idAreaBasica,
            List<Long> idsFichas,
            boolean somenteElegiveisEstorno,
            boolean somenteEstornoPendente,
            PaginacaoListagem paginacao,
            int indexColunaOrdenacao,
            List<Integer> anoBase, boolean isConsulta
    ) {
    	  String select = " SELECT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, ltrim(indicacao.NM_PRODUCAO) as NM_PRODUCAO, indicacao.NM_DOCENTE, indicacao.NM_AUTOR , indicacao.SG_IES, indicacao.CD_PROGRAMA, indicacao.NM_PROGRAMA, " +
                  " consultor.ID_PESSOA_SAE, fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA, " +
                  " fichaPreenchida.TX_JUSTIFICATIVA_HOMOLOGACAO, indicacao.ID_TIPO_PRODUCAO, modalidade.NM_PROGRAMA_MODALIDADE, area.NM_AREA_AVALIACAO ";

          StringBuilder from = new StringBuilder()
                  .append("    FROM PPG_CLASSIFICACAO_PRODUCAO.VM_PRODUCAO_DESTAQUE indicacao ")                
                  .append("    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO ")
                  .append("    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA ")
                  .append("    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE ")
                  .append("    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA ")
                  .append(" 	INNER JOIN PPG_GESTAO.programa_modalidade modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = indicacao.ID_MODALIDADE ")
                  .append("		INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = indicacao.ID_AREA_AVALIACAO  ");
          
          if(isConsulta && anoBase != null && !anoBase.isEmpty()) {
        	  from.append(" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO destaque ON destaque.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO ")
        	  	  .append(" INNER JOIN ppg_coleta.add_producao_intelectual addp ON addp.ID_ADD_PRODUCAO_INTELECTUAL = destaque.ID_ADD_PRODUCAO_INTELECTUAL ")
        	  	.append(" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON foto.ID_ADD_FOTO_PROGRAMA = addp.ID_ADD_FOTO_PROGRAMA ")
        	  	.append(" INNER JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = foto.ID_CALENDARIO_EVENTO ");
          }
        	  

          StringBuilder where = new StringBuilder()
                  .append("    WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento ");
        if(idArea>0){
          where.append("    AND indicacao.ID_AREA_AVALIACAO = :idArea ");
        }
        
        if(!isConsulta) {
        	where.append("    AND (0=:idSituacao OR fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = :idSituacao OR ( ")
                  .append("	 fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA IS NULL AND :idSituacao=:idSituacaoNaoPreenchida ) ")
                  .append("																			) ")
                  .append("    AND (0=:idPessoaConsultor OR consultor.ID_PESSOA_SAE = :idPessoaConsultor) ");
        } else if(isConsulta && idSituacao > 0)
        	where.append(" AND fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = :idSituacao " );

          if (!idsFichas.isEmpty()) {
              where.append("   AND ")
                      .append(SQLUtil.gerarStringIn("fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA", idsFichas));
          }

          if (somenteElegiveisEstorno) {
              where.append(" AND not exists (");
              where.append("      select null from PPG_CLASSIFICACAO_PRODUCAO.estorno_ficha_destaque estorno ");
              where.append("      where estorno.id_ficha_destaque_preenchida = fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA ");
              where.append("      and estorno.st_estorno_ficha=:situacaoEstorno");
              where.append(") ");
          }

          if (somenteEstornoPendente) {
              where.append(" AND exists (");
              where.append("      select null from PPG_CLASSIFICACAO_PRODUCAO.estorno_ficha_destaque estorno ");
              where.append("      where estorno.id_ficha_destaque_preenchida = fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA ");
              where.append("      and estorno.st_estorno_ficha = :situacaoEstorno");
              where.append(" ) ");
          }
          
          if(idPrograma > 0) 
          	where.append(" AND indicacao.id_programa = :idPrograma ");
          
          if(iesId > 0) 
          	where.append(" AND indicacao.id_ies = :iesId ");
          
          if(idModalidade > 0) 
          	where.append(" AND indicacao.id_modalidade = :idModalidade");
          
          if(idAreaBasica > 0) 
          	where.append(" AND indicacao.id_area = :idAreaBasica ");
          
          if(idAddDocente > 0) 
          	where.append(" AND indicacao.ID_ADD_DOCENTE = :idAddDocente");
          
          if(ValidatorUtil.isNotEmpty(titulo)) {
          	where.append(" AND ");
          	where.append(SQLUtil.gerarLikeSemAcentos("indicacao.nm_producao", ":titulo"));
          }
          
          if(isConsulta && anoBase != null && !anoBase.isEmpty())
          	where.append(" AND " + SQLUtil.gerarStringIn("calendario.AN_BASE ", anoBase));

          String orderBy = " ORDER BY indicacao.NM_PRODUCAO ";
        if(indexColunaOrdenacao != 0) {
        	orderBy = " ORDER BY " + indexColunaOrdenacao;
        }

        Query q = getEntityManager().createNativeQuery(select +
                from +
                where +
                orderBy);

        q.setParameter("idEvento", idEvento);
        
        if(idSituacao > 0 || !isConsulta)
        	q.setParameter("idSituacao", idSituacao);

        if(idArea>0)
            q.setParameter("idArea", idArea);
        
        if(!isConsulta) {
	        q.setParameter("idPessoaConsultor", idPessoaConsultor);
	        q.setParameter("idSituacaoNaoPreenchida", TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
        }
        
        if (somenteElegiveisEstorno || somenteEstornoPendente)
            q.setParameter("situacaoEstorno", EstornoFichaDestaque.SOLICITADA);
        
        if(idPrograma > 0) 
        	q.setParameter("idPrograma", idPrograma);
        
        if(iesId > 0) 
        	q.setParameter("iesId", iesId);
        
        if(idModalidade > 0) 
        	q.setParameter("idModalidade", idModalidade);
        
        if(idAreaBasica > 0) 
        	q.setParameter("idAreaBasica", idAreaBasica);
        
        if(idAddDocente > 0) 
        	q.setParameter("idAddDocente", idAddDocente);
        
        if(ValidatorUtil.isNotEmpty(titulo)) 
        	q.setParameter("titulo", "%" + titulo + "%");

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO) " + from + where);

            count.setParameter("idEvento", idEvento);
            
            if(idSituacao > 0 || !isConsulta)
            	count.setParameter("idSituacao", idSituacao);
            
            if(idArea>0)
            	count.setParameter("idArea", idArea);
            
            if(!isConsulta) {
            	count.setParameter("idPessoaConsultor", idPessoaConsultor);
                count.setParameter("idSituacaoNaoPreenchida", TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
            }
            
            if (somenteElegiveisEstorno || somenteEstornoPendente) {
                count.setParameter("situacaoEstorno", EstornoFichaDestaque.SOLICITADA);
            }
            
            if(idPrograma > 0) 
            	count.setParameter("idPrograma", idPrograma);
            
            if(iesId > 0) 
            	count.setParameter("iesId", iesId);
            
            if(idModalidade > 0) 
            	count.setParameter("idModalidade", idModalidade);
            
            if(idAreaBasica > 0) 
            	count.setParameter("idAreaBasica", idAreaBasica);
            
            if(idAddDocente > 0) 
            	count.setParameter("idAddDocente", idAddDocente);
            
            if(ValidatorUtil.isNotEmpty(titulo)) 
            	count.setParameter("titulo", "%" + titulo + "%");

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setNomeDocente(parseString(obj[i++]));
            dto.setNomeAutorPrincipal(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdPessoaConsultor(parseLong(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setIdSituacaoFicha(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));
            dto.setTxJustificativa(parseString(obj[i++]));
            dto.setIdTipoProducao(parseLong(obj[i++]));


            if (dto.getSituacaoFicha() == null) {
                dto.setIdSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);
            }

            dto.setEventoEgresso(false);
            dto.setIdEvento(idEvento);
            dto.setIdArea(idArea);
            dto.setModalidadePrograma(parseString(obj[i++]));
            dto.setNomeArea(parseString(obj[i++]));

            fichas.add(dto);
        }

        return fichas;
    }

    public List<FichaDestaquePreenchidaDto> findGeralByEventoEgressoESituacaoParaDesbloqueio(long idEvento, long idArea, long idSituacao, long idPessoaConsultor, PaginacaoListagem paginacao) {

        String situacao = "";

        String select = " SELECT DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO , addDiscente.NM_DISCENTE, fotoProgIes.SG_IES, foto.CD_PROGRAMA, foto.NM_PROGRAMA, " +
                " fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA ";

        String fromWhere = "    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " +
                "    JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addDiscente.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
				"	 JOIN PPG_GESTAO.programa_ppg ppg on ppg.id_programa = foto.id_programa " +
                "	 JOIN corporativo.area_conhecimento ac ON ac.id_area_conhecimento = ppg.id_area_conhecimento_atual " +
                "	 JOIN corporativo.area_avaliacao aa ON aa.id_area_avaliacao = ac.id_area_avaliacao " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_EGRESSO = indicacao.ID_INDICACAO_DESTAQUE_EGRESSO " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
                "    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA " +
                "    WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento " +
                "    AND aa.ID_AREA_AVALIACAO = :idArea ";

        if (idSituacao > 0)
            situacao = "    AND fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = :idSituacao ";
        else
            situacao = " AND fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA in(2, 3, 4, 5, 6, 8) ";

        if (idPessoaConsultor > 0)
            situacao += "    AND consultor.ID_PESSOA_SAE = :idPessoaConsultor ";


        Query q = getEntityManager().createNativeQuery(select + fromWhere + situacao);

        q.setParameter("idEvento", idEvento);
        q.setParameter("idArea", idArea);
        if (idSituacao > 0)
            q.setParameter("idSituacao", idSituacao);
        if (idPessoaConsultor > 0)
            q.setParameter("idPessoaConsultor", idPessoaConsultor);

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO) " + fromWhere + situacao);

            count.setParameter("idEvento", idEvento);
            count.setParameter("idArea", idArea);
            if (idSituacao > 0)
                count.setParameter("idSituacao", idSituacao);
            if (idPessoaConsultor > 0)
                count.setParameter("idPessoaConsultor", idPessoaConsultor);

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null)
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);

            fichas.add(dto);
        }

        return fichas;
    }

    public List<FichaDestaquePreenchidaDto> findGeralByEventoProducaoESituacaoParaDesbloqueio(long idEvento, long idArea, long idSituacao, long idPessoaConsultor, PaginacaoListagem paginacao) {

        String situacao = "";

        String select = " SELECT DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, addProducao.NM_PRODUCAO, addDocente.NM_DOCENTE, autorPrincipal.NM_AUTOR , fotoProgIes.SG_IES, foto.CD_PROGRAMA, foto.NM_PROGRAMA, " +
                " fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA";

        String fromWhere = "    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " +
                "    JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON indicacao.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
                "	 LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = indicacao.ID_ADD_DOCENTE " +
                "    JOIN (    " +
                "      SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL,    " +
                "      COALESCE(discente.NM_DISCENTE,    " +
                "        COALESCE(docente.NM_DOCENTE,    " +
                "          COALESCE(participante.NM_PARTICIPANTE_EXTERNO,    " +
                "            COALESCE(posDoc.NM_PESSOA_POS_DOC ,    " +
                "                COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR    " +
                "      FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor    " +
                "      LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE    " +
                "      LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE    " +
                "      LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO    " +
                "      LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC    " +
                "      LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO    " +
                "      WHERE autor.NR_ORDEM = (    " +
                "        SELECT MIN(autorPrincipal.NR_ORDEM)    " +
                "        FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal    " +
                "        WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL    " +
                "      )   " +
                "    ) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL   " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addProducao.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
                "    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA " +
                "    WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento " +
                "    AND foto.ID_AREA_AVALIACAO = :idArea ";
        if (idSituacao > 0)
            situacao = "    AND fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = :idSituacao ";
        else
            situacao = " AND fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA in(2, 3, 4, 5, 6, 8) ";

        if (idPessoaConsultor > 0)
            situacao += "    AND consultor.ID_PESSOA_SAE = :idPessoaConsultor ";

        Query q = getEntityManager().createNativeQuery(select + fromWhere + situacao);

        q.setParameter("idEvento", idEvento);
        q.setParameter("idArea", idArea);

        if (idSituacao > 0)
            q.setParameter("idSituacao", idSituacao);
        if (idPessoaConsultor > 0)
            q.setParameter("idPessoaConsultor", idPessoaConsultor);

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO) " + fromWhere + situacao);

            count.setParameter("idEvento", idEvento);
            count.setParameter("idArea", idArea);
            if (idSituacao > 0)
                count.setParameter("idSituacao", idSituacao);
            if (idPessoaConsultor > 0)
                count.setParameter("idPessoaConsultor", idPessoaConsultor);

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setNomeDocente(parseString(obj[i++]));
            dto.setNomeAutorPrincipal(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null)
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);

            fichas.add(dto);
        }

        return fichas;
    }

    public List<FichaDestaquePreenchidaDto> findGeralEventoEgressoByIds(long idEvento, long idArea, List<Long> idsFichasPreenchidas, PaginacaoListagem paginacao) {

        String select = " SELECT DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO , addDiscente.NM_DISCENTE, fotoProgIes.SG_IES, foto.CD_PROGRAMA, foto.NM_PROGRAMA, consultor.ID_PESSOA_SAE, " +
                " fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA ";

        String fromWhere = "    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " +
                "    JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addDiscente.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_EGRESSO = indicacao.ID_INDICACAO_DESTAQUE_EGRESSO " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
                "    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA " +
                "    WHERE  " + SQLUtil.gerarStringIn("fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA", idsFichasPreenchidas) +
                " ORDER BY addDiscente.NM_DISCENTE ";

        Query q = getEntityManager().createNativeQuery(select + fromWhere);


        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO) " + fromWhere);


            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdPessoaConsultor(parseLong(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setIdSituacaoFicha(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null) {
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);
                dto.setIdSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
            }

            dto.setEventoEgresso(true);
            dto.setIdEvento(idEvento);
            dto.setIdArea(idArea);
            dto.setSelecionado(true);

            fichas.add(dto);
        }

        return fichas;
    }

    public List<FichaDestaquePreenchidaDto> findGeralEventoEgressoByIdSituacaoFicha(long idEvento, long idArea, long idSituacaoFicha, long idModalidade, PaginacaoListagem paginacao) {
        StringBuilder strSql = new StringBuilder();
        StringBuilder strSqlCount = new StringBuilder();

        String select = " SELECT DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO , addDiscente.NM_DISCENTE, fotoProgIes.SG_IES, foto.CD_PROGRAMA, foto.NM_PROGRAMA, consultor.ID_PESSOA_SAE, " +
                " fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA ";

        String from = "    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " +
                "    JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addDiscente.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_EGRESSO = indicacao.ID_INDICACAO_DESTAQUE_EGRESSO " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
                "    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA ";
        String where = "    WHERE  fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = " + idSituacaoFicha +
                "           AND indicacao.ID_EVENTO_INDICACAO = " + idEvento +
                "           AND consultor.ID_AREA_AVALIACAO = " + idArea;

        strSql.append(select);
        strSql.append(from);
        strSql.append(where);
        
        if(idModalidade > 0 )
            strSql.append(" AND foto.ID_MODALIDADE  = " + idModalidade);
        
        strSql.append(" ORDER BY adddiscente.nm_discente ");

        Query q = getEntityManager().createNativeQuery(strSql.toString());

        if (paginacao != null) {

            strSqlCount.append("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO) ");
            strSqlCount.append(from);
            strSqlCount.append(where);
            if(idModalidade > 0 )
                strSqlCount.append(" AND foto.ID_MODALIDADE  = " + idModalidade);
            strSqlCount.append(" ORDER BY adddiscente.nm_discente ");

            Query count = getEntityManager().createNativeQuery( strSqlCount.toString());


            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
            paginacao.setQuantidadeRegistrosPagina(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            //q.setMaxResults(parseInteger(count.getSingleResult()));
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdPessoaConsultor(parseLong(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setIdSituacaoFicha(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null) {
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);
                dto.setIdSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
            }

            dto.setEventoEgresso(true);
            dto.setIdEvento(idEvento);
            dto.setIdArea(idArea);
            dto.setSelecionado(true);

            fichas.add(dto);
        }

        return fichas;
    }

    public List<FichaDestaquePreenchidaDto> findGeralEventoProducaoByIds(long idEvento, long idArea, List<Long> idsFichasPreenchidas, PaginacaoListagem paginacao) {

        String select = " SELECT DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, addProducao.NM_PRODUCAO, addDocente.NM_DOCENTE, autorPrincipal.NM_AUTOR , fotoProgIes.SG_IES, foto.CD_PROGRAMA, foto.NM_PROGRAMA, " +
                " consultor.ID_PESSOA_SAE, fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA";

        String fromWhere = "    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " +
                "    JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON indicacao.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
                "	 LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = indicacao.ID_ADD_DOCENTE " +
                "    JOIN (    " +
                "      SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL,    " +
                "      COALESCE(discente.NM_DISCENTE,    " +
                "        COALESCE(docente.NM_DOCENTE,    " +
                "          COALESCE(participante.NM_PARTICIPANTE_EXTERNO,    " +
                "            COALESCE(posDoc.NM_PESSOA_POS_DOC ,    " +
                "                COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR    " +
                "      FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor    " +
                "      LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE    " +
                "      LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE    " +
                "      LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO    " +
                "      LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC    " +
                "      LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO    " +
                "      WHERE autor.NR_ORDEM = (    " +
                "        SELECT MIN(autorPrincipal.NR_ORDEM)    " +
                "        FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal    " +
                "        WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL    " +
                "      )   " +
                "    ) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL   " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addProducao.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
                "    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA " +
                "    WHERE " + SQLUtil.gerarStringIn("fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA", idsFichasPreenchidas) +
                ORDER_BY;

        Query q = getEntityManager().createNativeQuery(select + fromWhere);


        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO) " + fromWhere);

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setNomeDocente(parseString(obj[i++]));
            dto.setNomeAutorPrincipal(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdPessoaConsultor(parseLong(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setIdSituacaoFicha(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null) {
                dto.setIdSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);
            }

            dto.setEventoEgresso(false);
            dto.setIdEvento(idEvento);
            dto.setIdArea(idArea);
            dto.setSelecionado(true);

            fichas.add(dto);
        }

        return fichas;
    }
    public List<FichaDestaquePreenchidaDto> findGeralEventoProducaoByIdSituacaoFicha(long idEvento, long idArea, long idSituacaoFicha, long idModalidade, PaginacaoListagem paginacao) {
        StringBuilder strSql = new StringBuilder();
        StringBuilder strSqlCount = new StringBuilder();

        String select = " SELECT DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, addProducao.NM_PRODUCAO, addDocente.NM_DOCENTE, autorPrincipal.NM_AUTOR , fotoProgIes.SG_IES, foto.CD_PROGRAMA, foto.NM_PROGRAMA, " +
                " consultor.ID_PESSOA_SAE, fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, sit.DS_TP_SIT_FIC_DEST_PREENCHIDA, pessoa.NM_PESSOA";

        String from = "    FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " +
                "    JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON indicacao.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL " +
                "	 LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = indicacao.ID_ADD_DOCENTE " +
                "    JOIN (    " +
                "      SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL,    " +
                "      COALESCE(discente.NM_DISCENTE,    " +
                "        COALESCE(docente.NM_DOCENTE,    " +
                "          COALESCE(participante.NM_PARTICIPANTE_EXTERNO,    " +
                "            COALESCE(posDoc.NM_PESSOA_POS_DOC ,    " +
                "                COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR    " +
                "      FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor    " +
                "      LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE    " +
                "      LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE    " +
                "      LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO    " +
                "      LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC    " +
                "      LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO    " +
                "      WHERE autor.NR_ORDEM = (    " +
                "        SELECT MIN(autorPrincipal.NR_ORDEM)    " +
                "        FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal    " +
                "        WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL    " +
                "      )   " +
                "    ) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL   " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addProducao.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " +
                "    JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida ON fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA sit ON fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = sit.ID_TP_SIT_FIC_DEST_PREENCHIDA " +
                "    LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor ON fichaPreenchida.ID_CONSULTOR_AGENDA_DESTAQUE = consultor.ID_CONSULTOR_AGENDA_DESTAQUE " +
                "    LEFT JOIN CORPORATIVO.PESSOA pessoa ON consultor.ID_PESSOA_SAE = pessoa.ID_PESSOA ";
        String where
                = "    WHERE  fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA = " + idSituacaoFicha +
                "           AND indicacao.ID_EVENTO_INDICACAO = " + idEvento +
                "           AND consultor.ID_AREA_AVALIACAO = " + idArea;
        strSql.append(select);
        strSql.append(from);
        strSql.append(where);
        if(idModalidade > 0 )
            strSql.append(" AND foto.ID_MODALIDADE  = " + idModalidade);
        strSql.append(ORDER_BY);

        Query q = getEntityManager().createNativeQuery(strSql.toString());


        if (paginacao != null) {
            strSqlCount.append("SELECT COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO) ");
            strSqlCount.append(from);
            strSqlCount.append(where);
            if(idModalidade > 0 )
                strSqlCount.append(" AND foto.ID_MODALIDADE  = " + idModalidade);
            strSqlCount.append(ORDER_BY);

            Query count = getEntityManager().createNativeQuery( strSqlCount.toString());

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
            paginacao.setQuantidadeRegistrosPagina(parseInteger(count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            //q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaquePreenchidaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaquePreenchidaDto dto = new FichaDestaquePreenchidaDto();

            dto.setIdIndicacao(parseLong(obj[i++]));
            dto.setNomeProducaoEgresso(parseString(obj[i++]));
            dto.setNomeDocente(parseString(obj[i++]));
            dto.setNomeAutorPrincipal(parseString(obj[i++]));
            dto.setSgIes(parseString(obj[i++]));
            dto.setCodigoPrograma(parseString(obj[i++]));
            dto.setNomePrograma(parseString(obj[i++]));
            dto.setIdPessoaConsultor(parseLong(obj[i++]));
            dto.setIdFichaDestaquePreenchida(parseLong(obj[i++]));
            dto.setIdSituacaoFicha(parseLong(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));

            if (dto.getSituacaoFicha() == null) {
                dto.setIdSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA);
                dto.setSituacaoFicha(TipoSituacaoFichaDestaquePreenchida.NAO_PREENCHIDA_DESC);
            }

            dto.setEventoEgresso(false);
            dto.setIdEvento(idEvento);
            dto.setIdArea(idArea);
            dto.setSelecionado(true);

            fichas.add(dto);
        }

        return fichas;
    }
    
    public boolean existeFichaIndicacao(long idIndicacao) {
    	String sql = " SELECT ficha.id_ficha_destaque_preenchida " +
    			  	 " FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA ficha " +
    				 " WHERE ficha.ID_INDICACAO_DESTAQUE_PRODUCAO = :idIndicacao ";
    	
    	Query q = getEntityManager().createNativeQuery(sql);
    	q.setParameter("idIndicacao", idIndicacao);
    	
    	List<Object> result = q.getResultList();
    	
    	return !result.isEmpty();
    }
    
    public FichaDestaquePreenchida getFichaByIndicacao(long idIndicacao) {
    	String sql = " SELECT fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, " + 
    			" 		 fichaPreenchida.TX_JUSTIFICATIVA, " +
    			" 		 fichaPreenchida.ID_PARECER_FICHA_DESTAQUE_AREA, " +
    			"        parecer.ds_parecer_ficha_area, " + 
    			"        fichaPreenchida.ID_FICHA_DESTAQUE_AREA, " + 
    			" 		 fichaArea.ID_AREA_AVALIACAO, " +
    			"        fichaPreenchida.ID_TP_SIT_FIC_DEST_PREENCHIDA, " + 
    			"        fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO, " +
    			" 		 addp.ID_ADD_PRODUCAO_INTELECTUAL, " + 
    			"		 addp.NM_PRODUCAO, " +
    			"        addp.id_tipo_producao, " + 
    			"        fotoIes.id_add_foto_programa_ies, " + 
    			"        fotoIes.NM_IES, " + 
    			"        fotoIes.SG_IES, " + 
    			"        foto.id_ADD_FOTO_PROGRAMA, " + 
    			"        foto.CD_PROGRAMA, " + 
    			"        foto.NM_PROGRAMA "	+
    			" FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida " + 
    			" LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.PARECER_FICHA_DESTAQUE_AREA parecer ON parecer.ID_PARECER_FICHA_DESTAQUE_AREA = fichaPreenchida.ID_PARECER_FICHA_DESTAQUE_AREA " + 
    			" JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA fichaArea ON fichaArea.ID_FICHA_DESTAQUE_AREA = fichaPreenchida.ID_FICHA_DESTAQUE_AREA " +
    			" JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao ON indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO = fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO  " + 
    			" JOIN ppg_coleta.add_producao_intelectual addp ON addp.ID_ADD_PRODUCAO_INTELECTUAL = indicacao.ID_ADD_PRODUCAO_INTELECTUAL " + 
    			" JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON foto.ID_ADD_FOTO_PROGRAMA = addp.ID_ADD_FOTO_PROGRAMA " + 
    			" JOIN ppg_coleta.add_foto_programa_ies fotoIes ON fotoIes.id_add_foto_programa = foto.id_add_foto_programa " + 
    			" WHERE fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO = :idIndicacao";

    	Query q = getEntityManager().createNativeQuery(sql);
    	q.setParameter("idIndicacao", idIndicacao);
    	
    	List<Object[]> result = q.getResultList();
    	
    	FichaDestaquePreenchida ficha = new FichaDestaquePreenchida();
    	
    	for(Object[] obj : result) {
    		int i = 0;
    		ficha.setId(parseLong(obj[i++]));
    		ficha.setJustificativa(parseString(obj[i++]));
    		ficha.setParecer(new ParecerFichaDestaqueArea());
    		ficha.getParecer().setId(parseLong(obj[i++]));
    		ficha.getParecer().setDescricao(parseString(obj[i++]));
    		ficha.setFichaArea(new FichaAvaliacaoDestaqueArea());
    		ficha.getFichaArea().setId(parseLong(obj[i++]));
    		ficha.getFichaArea().setArea(new AreaAvaliacao(parseLong(obj[i++])));
    		ficha.setTipoSituacao(new TipoSituacaoFichaDestaquePreenchida(parseLong(obj[i++])));
    		ficha.setIndicacaoProducao(new IndicacaoDestaqueProducao(parseLong(obj[i++])));
    		ficha.getIndicacaoProducao().setAddProducao(new AddProducao(parseLong(obj[i++])));
    		ficha.getIndicacaoProducao().getAddProducao().setNome(parseString(obj[i++]));
    		ficha.getIndicacaoProducao().getAddProducao().setIdTipoProducao(parseLong(obj[i++]));
    		ficha.getIndicacaoProducao().getAddProducao().setAddProgramaIes(new AddProgramaIes(parseLong(obj[i++])));
    		ficha.getIndicacaoProducao().getAddProducao().getAddProgramaIes().setNomeIes(parseString(obj[i++]));
    		ficha.getIndicacaoProducao().getAddProducao().getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
    		ficha.getIndicacaoProducao().getAddProducao().setAddPrograma(new AddPrograma(parseLong(obj[i++])));
    		ficha.getIndicacaoProducao().getAddProducao().getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
    		ficha.getIndicacaoProducao().getAddProducao().getAddPrograma().setNomePrograma(parseString(obj[i++]));
    		
    	}
    	
    	return ficha;
    }

}
