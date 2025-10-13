package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaqueAreaDto;

public class FichaDestaqueAreaDao extends GenericDao {
	
	private static final long serialVersionUID = 4215591748410714454L;

	public List<FichaDestaqueAreaDto> findFichaDestaqueAreaProducao(long idEvento, long idArea, long idConsultorAssociado) {
		
		StringBuilder select = new StringBuilder();
		select.append("select add_foto_programa.nm_area, "); 
		select.append("    add_foto_programa.cd_area, ");
		select.append("    add_foto_programa_ies.sg_ies, ");
		select.append("    add_foto_programa.cd_programa, ");
		select.append("    add_foto_programa.nm_programa, ");
		select.append("    add_producao_intelectual.nm_producao, ");
		select.append("    tp_sit_ficha_dest_preenchida.ds_tp_sit_fic_dest_preenchida, ");
		select.append("    estorno_ficha_destaque.st_estorno_ficha, ");
		select.append("    pessoa.nm_pessoa, responsavelHomologacao.nm_pessoa as responsavelHomologacao, ");
		select.append("    ficha_destaque_preenchida.dh_ultima_alteracao, ");
		select.append("    ficha_destaque_preenchida.tx_justificativa, ");
		select.append("    parecer.ds_parecer_ficha_area, ");
		select.append("    ficha_destaque_preenchida.tx_justificativa_homologacao, ");
		select.append("    CONCAT(CONCAT( " + 
				"            (SELECT    " + 
				"				(SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/')  " + 
				"                  WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)    " + 
				"                  FROM CURSO.CURSO_PPG curso   " + 
				"                  JOIN PPG_GESTAO.CURSO_SITUACAO st  " + 
				"                  ON st.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL  " + 
				"                  JOIN CORPORATIVO.GRAU_ACADEMICO grau  " + 
				"                  ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " + 
				"                  WHERE curso.ID_PROGRAMA      = ppg.ID_PROGRAMA  " + 
				"                  AND st.ID_TIPO_SITUACAO  <> 3  " + 
				"                ) AS NM_NIVEL    " + 
				"		FROM PPG_GESTAO.PROGRAMA_PPG ppg   " + 
				"		WHERE ppg.ID_PROGRAMA = add_foto_programa.ID_PROGRAMA), ' '), add_foto_programa.NM_MODALIDADE) AS NIVEL_MODALIDADE ");
		select.append("from ppg_classificacao_producao.indicacao_destaque_producao "); 
		select.append("join ppg_coleta.add_producao_intelectual on add_producao_intelectual.id_add_producao_intelectual = indicacao_destaque_producao.id_add_producao_intelectual "); 
		select.append("join ppg_coleta.add_foto_programa_ies on add_foto_programa_ies.id_add_foto_programa_ies = add_producao_intelectual.id_add_foto_programa_ies ");
		select.append("join ppg_coleta.add_foto_programa on add_foto_programa.id_add_foto_programa = add_foto_programa_ies.id_add_foto_programa and add_foto_programa.in_programa_formacao = 0 "); 
		select.append("left join ppg_classificacao_producao.ficha_destaque_preenchida on ficha_destaque_preenchida.id_indicacao_destaque_producao = indicacao_destaque_producao.id_indicacao_destaque_producao "); 
		select.append("left join ppg_classificacao_producao.parecer_ficha_destaque_area parecer on parecer.id_parecer_ficha_destaque_area = ficha_destaque_preenchida.id_parecer_ficha_destaque_area ");
		select.append("left join ppg_classificacao_producao.tp_sit_ficha_dest_preenchida on tp_sit_ficha_dest_preenchida.id_tp_sit_fic_dest_preenchida = ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida ");
		select.append("left join ppg_classificacao_producao.estorno_ficha_destaque on estorno_ficha_destaque.id_ficha_destaque_preenchida = ficha_destaque_preenchida.id_ficha_destaque_preenchida ");
		select.append("left join ppg_classificacao_producao.consultor_agenda_destaque on consultor_agenda_destaque.id_consultor_agenda_destaque = ficha_destaque_preenchida.id_consultor_agenda_destaque ");
		select.append("left join corporativo.pessoa on consultor_agenda_destaque.id_pessoa_sae = pessoa.id_pessoa ");
		select.append("LEFT JOIN corporativo.pessoa responsavelHomologacao ON responsavelHomologacao.DS_IDENTIFICADOR_REGISTRADO = ficha_destaque_preenchida.DS_USUARIO_ULTIMA_ALTERACAO  ");
		select.append("where indicacao_destaque_producao.id_evento_indicacao = :idEvento ");
		if(idArea>0){
			select.append("    and add_foto_programa.id_area_avaliacao = :idArea ");
		}	
		if(idConsultorAssociado>0){
			select.append("	and consultor_agenda_destaque.id_pessoa_sae = :idConsultorAssociado ");
		}
		select.append("    and exists (select ficha_destaque_area.id_ficha_destaque_area ");
		select.append("        from ppg_classificacao_producao.ficha_destaque_area ");
		select.append("        join ppg_classificacao_producao.ficha_avaliacao_destaque on ficha_avaliacao_destaque.id_ficha_avaliacao_destaque = ficha_destaque_area.id_ficha_destaque ");
		select.append("        where ficha_avaliacao_destaque.id_evento_indicacao = indicacao_destaque_producao.id_evento_indicacao ");
		select.append("            and ficha_destaque_area.id_area_avaliacao = add_foto_programa.id_area_avaliacao) ");
		select.append("order by add_producao_intelectual.nm_producao, add_foto_programa.nm_area");
		
		Query q = getEntityManager().createNativeQuery(select.toString());
        
        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }
        if(idConsultorAssociado>0){
            q.setParameter("idConsultorAssociado", idConsultorAssociado);
        }
              
        List<Object[]> lista = q.getResultList();
        List<FichaDestaqueAreaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaqueAreaDto dto = new FichaDestaqueAreaDto();
            
            dto.setNomeAreaAvaliacao(parseString(obj[i++]));
            dto.setCodigoAreaAvaliacao(parseString(obj[i++]));
            dto.setSiglaIES(parseString(obj[i++]));
            dto.setCodigoPPG(parseString(obj[i++]));
            dto.setNomePPG(parseString(obj[i++]));
            dto.setTituloProducao(parseString(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setFichaEstornada(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));
            dto.setResponsavelHomologacao(parseString(obj[i++]));
            dto.setDataPreenchimento(parseDate(obj[i++]));
            dto.setParecerPreenchimento(parseString(obj[i++]));
            dto.setConceito(parseString(obj[i++]));
            dto.setParecerHomologacao(parseString(obj[i++]));
            dto.setNivel(parseString(obj[i++]));
            
            if (dto.getFichaEstornada() != null && dto.getFichaEstornada().equals("E")) {
            	dto.setFichaEstornada("Sim");
            }else {
            	dto.setFichaEstornada("Não");
            }
            
            fichas.add(dto);
        }		
		
		return fichas;
	}
	
public List<FichaDestaqueAreaDto> findFichaDestaqueAreaEgresso(long idEvento, long idArea, long idConsultorAssociado) {
		
		StringBuilder select = new StringBuilder();
		select.append("select add_foto_programa.nm_area, ");
		select.append("    add_foto_programa.cd_area, ");
		select.append("    add_foto_programa_ies.sg_ies, ");
		select.append("    add_foto_programa.cd_programa, ");
		select.append("    add_foto_programa.nm_programa, ");
		select.append("    add_discente.nm_discente, ");
		select.append("    tp_sit_ficha_dest_preenchida.ds_tp_sit_fic_dest_preenchida, ");
		select.append("    estorno_ficha_destaque.st_estorno_ficha, ");
		select.append("    pessoa.nm_pessoa, responsavelHomologacao.nm_pessoa as responsavelHomologacao, ");
		select.append("    ficha_destaque_preenchida.dh_ultima_alteracao, ");
		select.append("    ficha_destaque_preenchida.tx_justificativa, ");
		select.append("    ficha_destaque_preenchida.tx_justificativa_homologacao, ");
		select.append("    parecer.ds_parecer_ficha_area, ");
		select.append("    CONCAT(CONCAT( " + 
				"            (SELECT    " + 
				"				(SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/')  " + 
				"                  WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)    " + 
				"                  FROM CURSO.CURSO_PPG curso   " + 
				"                  JOIN PPG_GESTAO.CURSO_SITUACAO st  " + 
				"                  ON st.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL  " + 
				"                  JOIN CORPORATIVO.GRAU_ACADEMICO grau  " + 
				"                  ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " + 
				"                  WHERE curso.ID_PROGRAMA      = ppg.ID_PROGRAMA  " + 
				"                  AND st.ID_TIPO_SITUACAO  <> 3  " + 
				"                ) AS NM_NIVEL    " + 
				"		FROM PPG_GESTAO.PROGRAMA_PPG ppg   " + 
				"		WHERE ppg.ID_PROGRAMA = add_foto_programa.ID_PROGRAMA), ' '), add_foto_programa.NM_MODALIDADE) AS NIVEL_MODALIDADE ");
		select.append("from ppg_classificacao_producao.indicacao_destaque_egresso ");
		select.append("join ppg_coleta.add_discente                                      on add_discente.id_add_discente = indicacao_destaque_egresso.id_add_discente ");
		select.append("join ppg_coleta.add_foto_programa_ies                             on add_foto_programa_ies.id_add_foto_programa_ies = add_discente.id_add_foto_programa_ies ");
		select.append("join ppg_coleta.add_foto_programa                                 on add_foto_programa.id_add_foto_programa = add_foto_programa_ies.id_add_foto_programa and add_foto_programa.in_programa_formacao = 0 ");
		select.append("join corporativo.area_avaliacao                                   on area_avaliacao.id_area_avaliacao = add_foto_programa.id_area_avaliacao ");
		select.append("left join ppg_classificacao_producao.ficha_destaque_preenchida    on ficha_destaque_preenchida.id_indicacao_destaque_egresso = indicacao_destaque_egresso.id_indicacao_destaque_egresso ");
		select.append("left join ppg_classificacao_producao.parecer_ficha_destaque_area parecer on parecer.id_parecer_ficha_destaque_area = ficha_destaque_preenchida.id_parecer_ficha_destaque_area ");
		select.append("left join ppg_classificacao_producao.consultor_agenda_destaque    on consultor_agenda_destaque.id_consultor_agenda_destaque = ficha_destaque_preenchida.id_consultor_agenda_destaque ");
		select.append("left join ppg_classificacao_producao.estorno_ficha_destaque       on estorno_ficha_destaque.id_ficha_destaque_preenchida = ficha_destaque_preenchida.id_ficha_destaque_preenchida ");
		select.append("left join corporativo.pessoa                                      on consultor_agenda_destaque.id_pessoa_sae = pessoa.id_pessoa ");
		select.append("left join ppg_classificacao_producao.tp_sit_ficha_dest_preenchida on tp_sit_ficha_dest_preenchida.id_tp_sit_fic_dest_preenchida = ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida ");
		select.append("LEFT JOIN corporativo.pessoa responsavelHomologacao ON responsavelHomologacao.DS_IDENTIFICADOR_REGISTRADO = ficha_destaque_preenchida.DS_USUARIO_ULTIMA_ALTERACAO ");
		select.append("where indicacao_destaque_egresso.id_evento_indicacao = :idEvento ");
		if(idArea>0){
			select.append("and add_foto_programa.id_area_avaliacao = :idArea ");
		}	
		if(idConsultorAssociado>0){
			select.append("	and consultor_agenda_destaque.id_pessoa_sae = :idConsultorAssociado ");
		}		
		select.append("and exists ");
		select.append("    (select ficha_destaque_area.id_ficha_destaque_area ");
		select.append("       from ppg_classificacao_producao.ficha_destaque_area ");
		select.append("       join ppg_classificacao_producao.ficha_avaliacao_destaque on ficha_avaliacao_destaque.id_ficha_avaliacao_destaque = ficha_destaque_area.id_ficha_destaque ");
		select.append("      where ficha_avaliacao_destaque.id_evento_indicacao = indicacao_destaque_egresso.id_evento_indicacao ");
		select.append("        and ficha_destaque_area.id_area_avaliacao = add_foto_programa.id_area_avaliacao) ");
		select.append("order by add_discente.nm_discente, add_foto_programa.nm_area ");
		
		Query q = getEntityManager().createNativeQuery(select.toString());
        
        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }
        if(idConsultorAssociado>0){
            q.setParameter("idConsultorAssociado", idConsultorAssociado);
        }
              
        List<Object[]> lista = q.getResultList();
        List<FichaDestaqueAreaDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaqueAreaDto dto = new FichaDestaqueAreaDto();
            
            dto.setNomeAreaAvaliacao(parseString(obj[i++]));
            dto.setCodigoAreaAvaliacao(parseString(obj[i++]));
            dto.setSiglaIES(parseString(obj[i++]));
            dto.setCodigoPPG(parseString(obj[i++]));
            dto.setNomePPG(parseString(obj[i++]));
            dto.setTituloProducao(parseString(obj[i++]));
            dto.setSituacaoFicha(parseString(obj[i++]));
            dto.setFichaEstornada(parseString(obj[i++]));
            dto.setResponsavelPreenchimento(parseString(obj[i++]));
            dto.setResponsavelHomologacao(parseString(obj[i++]));
            dto.setDataPreenchimento(parseDate(obj[i++]));
            dto.setParecerPreenchimento(parseString(obj[i++]));
            dto.setParecerHomologacao(parseString(obj[i++]));
            dto.setConceito(parseString(obj[i++]));
            dto.setNivel(parseString(obj[i++]));
            
            if (dto.getFichaEstornada() != null && dto.getFichaEstornada().equals("E")) {
            	dto.setFichaEstornada("Sim");
            }else {
            	dto.setFichaEstornada("Não");
            }
            
            fichas.add(dto);
        }		
		
		return fichas;
	}	
}