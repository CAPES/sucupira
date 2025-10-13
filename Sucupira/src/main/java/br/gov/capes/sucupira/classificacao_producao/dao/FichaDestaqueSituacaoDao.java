package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaqueSituacaoDto;

public class FichaDestaqueSituacaoDao extends GenericDao {
	
	private static final long serialVersionUID = 4215591748410714454L;

	public List<FichaDestaqueSituacaoDto> findTotalizacaoAreaProducao(long idEvento, long idArea, long idConsultorAssociado) {
		
		StringBuilder select = new StringBuilder();
		select.append("select area_avaliacao.id_area_avaliacao, ");
		select.append("area_avaliacao.nm_area_avaliacao, ");
		select.append("count(*) total_fichas ");
		select.append("from ppg_classificacao_producao.indicacao_destaque_producao ");
		select.append("join ppg_coleta.add_producao_intelectual on add_producao_intelectual.id_add_producao_intelectual = indicacao_destaque_producao.id_add_producao_intelectual ");
		select.append("join ppg_coleta.add_foto_programa_ies on add_foto_programa_ies.id_add_foto_programa_ies = add_producao_intelectual.id_add_foto_programa_ies ");
		select.append("join ppg_coleta.add_foto_programa on add_foto_programa.id_add_foto_programa = add_foto_programa_ies.id_add_foto_programa ");
		select.append("left join ppg_classificacao_producao.ficha_destaque_preenchida on ficha_destaque_preenchida.id_indicacao_destaque_producao = indicacao_destaque_producao.id_indicacao_destaque_producao ");
		select.append("left join ppg_classificacao_producao.consultor_agenda_destaque on consultor_agenda_destaque.id_consultor_agenda_destaque = ficha_destaque_preenchida.id_consultor_agenda_destaque ");
		select.append("join corporativo.area_avaliacao on area_avaliacao.id_area_avaliacao = add_foto_programa.id_area_avaliacao ");
		select.append("where indicacao_destaque_producao.id_evento_indicacao = :idEvento");
		if(idArea>0){
			select.append("	and area_avaliacao.id_area_avaliacao = :idArea ");
		}
		if(idConsultorAssociado>0){
			select.append("	and consultor_agenda_destaque.id_pessoa_sae = :idConsultorAssociado ");
		}
		select.append("	and exists (select ficha_destaque_area.id_ficha_destaque_area ");
		select.append("   	from ppg_classificacao_producao.ficha_destaque_area ");
		select.append("       join ppg_classificacao_producao.ficha_avaliacao_destaque on ficha_avaliacao_destaque.id_ficha_avaliacao_destaque = ficha_destaque_area.id_ficha_destaque ");
		select.append("		where ficha_avaliacao_destaque.id_evento_indicacao =  indicacao_destaque_producao.id_evento_indicacao ");
		select.append("			and ficha_destaque_area.id_area_avaliacao = add_foto_programa.id_area_avaliacao) ");
		select.append("group by area_avaliacao.nm_area_avaliacao, ");
		select.append("    area_avaliacao.id_area_avaliacao ");
		select.append("order by area_avaliacao.nm_area_avaliacao");
		
		Query q = getEntityManager().createNativeQuery(select.toString());
        
        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }
        if(idConsultorAssociado>0){
            q.setParameter("idConsultorAssociado", idConsultorAssociado);
        }        
        
        List<Object[]> lista = q.getResultList();
        List<FichaDestaqueSituacaoDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaqueSituacaoDto dto = new FichaDestaqueSituacaoDto();
            
            dto.setIdAreaAvaliacao(parseLong(obj[i++]));
            dto.setNomeAreaAvaliacao(parseString(obj[i++]));
            dto.setTotalFichas(parseLong(obj[i++]));

            fichas.add(dto);
        }		
		
		return fichas;
	}
	
	public List<FichaDestaqueSituacaoDto> findComplementoTotalizacaoAreaProducao(long idEvento, long idArea, long idConsultorAssociado, List<FichaDestaqueSituacaoDto> listaFichaTotalAreaAvalicao) {
		
		StringBuilder select = new StringBuilder();
		select.append("select area_avaliacao.id_area_avaliacao, ");
		select.append("    ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida, ");
		select.append("    count(*) ");
		select.append("from ppg_classificacao_producao.indicacao_destaque_producao "); 
		select.append("join ppg_coleta.add_producao_intelectual on add_producao_intelectual.id_add_producao_intelectual = indicacao_destaque_producao.id_add_producao_intelectual "); 
		select.append("join ppg_coleta.add_foto_programa_ies on add_foto_programa_ies.id_add_foto_programa_ies = add_producao_intelectual.id_add_foto_programa_ies ");
		select.append("join ppg_coleta.add_foto_programa on add_foto_programa.id_add_foto_programa = add_foto_programa_ies.id_add_foto_programa "); 
		select.append("join corporativo.area_avaliacao on area_avaliacao.id_area_avaliacao = add_foto_programa.id_area_avaliacao ");
		select.append("left join ppg_classificacao_producao.ficha_destaque_preenchida on ficha_destaque_preenchida.id_indicacao_destaque_producao = indicacao_destaque_producao.id_indicacao_destaque_producao ");
		select.append("left join ppg_classificacao_producao.consultor_agenda_destaque on consultor_agenda_destaque.id_consultor_agenda_destaque = ficha_destaque_preenchida.id_consultor_agenda_destaque ");
		select.append("where indicacao_destaque_producao.id_evento_indicacao = :idEvento ");
		if(idArea>0){
			select.append("    and add_foto_programa.id_area_avaliacao = :idArea ");
		}
		if(idConsultorAssociado>0){
			select.append("	and consultor_agenda_destaque.id_pessoa_sae = :idConsultorAssociado ");
		}
		select.append("    and (ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida is null or ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida in (1,2,3,4,5,6,7,8,9,10)) ");
		select.append("    and exists (select ficha_destaque_area.id_ficha_destaque_area ");
		select.append("        from ppg_classificacao_producao.ficha_destaque_area ");
		select.append("        join ppg_classificacao_producao.ficha_avaliacao_destaque on ficha_avaliacao_destaque.id_ficha_avaliacao_destaque = ficha_destaque_area.id_ficha_destaque ");
		select.append("        where ficha_avaliacao_destaque.id_evento_indicacao = indicacao_destaque_producao.id_evento_indicacao ");
		select.append("            and ficha_destaque_area.id_area_avaliacao = add_foto_programa.id_area_avaliacao) ");
		select.append("group by area_avaliacao.id_area_avaliacao, ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida ");
		select.append("order by area_avaliacao.id_area_avaliacao, ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida ");
		
		Query q = getEntityManager().createNativeQuery(select.toString());
        
        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }
        if(idConsultorAssociado>0){
            q.setParameter("idConsultorAssociado", idConsultorAssociado);
        }

        List<Object[]> lista = q.getResultList();

        for (Object[] obj : lista) {
        	for (FichaDestaqueSituacaoDto fichaAvaliacaoDestaqueArea: listaFichaTotalAreaAvalicao) {
        		long idAreaAvalicao = parseLong(obj[0]);
        		long idSituacaoFicha = parseLong(obj[1]);
        		long quantidade = parseLong(obj[2]);
        		
				if(fichaAvaliacaoDestaqueArea.getIdAreaAvaliacao() == idAreaAvalicao) {
					if(idSituacaoFicha == 1 || idSituacaoFicha == 0) {
						fichaAvaliacaoDestaqueArea.setTotalNaoPreenchida(fichaAvaliacaoDestaqueArea.getTotalNaoPreenchida() + quantidade);
					}
					
					if(idSituacaoFicha == 2) {
						fichaAvaliacaoDestaqueArea.setTotalIncompleta(fichaAvaliacaoDestaqueArea.getTotalIncompleta() + quantidade);
					}					
					
					if(idSituacaoFicha == 3) {
						fichaAvaliacaoDestaqueArea.setTotalFinalizada(fichaAvaliacaoDestaqueArea.getTotalFinalizada() + quantidade);
					}
					
					if(idSituacaoFicha == 4) {
						fichaAvaliacaoDestaqueArea.setTotalDisponibilizadoHomologacao(fichaAvaliacaoDestaqueArea.getTotalDisponibilizadoHomologacao() + quantidade);
					}
					
					if(idSituacaoFicha == 5) {
						fichaAvaliacaoDestaqueArea.setTotalPendenteIncompleta(fichaAvaliacaoDestaqueArea.getTotalPendenteIncompleta() + quantidade);
					}					
					
					if(idSituacaoFicha == 6) {
						fichaAvaliacaoDestaqueArea.setTotalPendenteFinalizada(fichaAvaliacaoDestaqueArea.getTotalPendenteFinalizada() + quantidade);
					}
					
					if(idSituacaoFicha == 7) {
						fichaAvaliacaoDestaqueArea.setTotalHomologada(fichaAvaliacaoDestaqueArea.getTotalHomologada() + quantidade);
					}					
					
					if(idSituacaoFicha == 8) {
						fichaAvaliacaoDestaqueArea.setTotalRetornada(fichaAvaliacaoDestaqueArea.getTotalRetornada() + quantidade);
					}					
					
					if(idSituacaoFicha == 9) {
						fichaAvaliacaoDestaqueArea.setTotalEstornada(fichaAvaliacaoDestaqueArea.getTotalEstornada() + quantidade);
					}					
					
					if(idSituacaoFicha == 10) {
						fichaAvaliacaoDestaqueArea.setTotalDesbloqueada(fichaAvaliacaoDestaqueArea.getTotalDesbloqueada() + quantidade);
					}					
				}
			}
        }		
		
		return listaFichaTotalAreaAvalicao;
	}

	public List<FichaDestaqueSituacaoDto> findTotalizacaoAreaEgresso(long idEvento, long idArea, long idConsultorAssociado) {
		
		StringBuilder select = new StringBuilder();
		select.append("select aa.id_area_avaliacao, ");
		select.append("    aa.nm_area_avaliacao, ");
		select.append("    count(*) total_fichas ");
		
		select.append("from ppg_classificacao_producao.indicacao_destaque_egresso ");
		select.append("join ppg_coleta.add_discente                                      on add_discente.id_add_discente = indicacao_destaque_egresso.id_add_discente ");
		select.append("join ppg_coleta.add_foto_programa_ies                             on add_foto_programa_ies.id_add_foto_programa_ies = add_discente.id_add_foto_programa_ies ");
		select.append("join ppg_coleta.add_foto_programa                                 on add_foto_programa.id_add_foto_programa = add_foto_programa_ies.id_add_foto_programa ");
		select.append("left join ppg_classificacao_producao.ficha_destaque_preenchida    on ficha_destaque_preenchida.id_indicacao_destaque_egresso = indicacao_destaque_egresso.id_indicacao_destaque_egresso ");
		select.append("left join ppg_classificacao_producao.consultor_agenda_destaque on consultor_agenda_destaque.id_consultor_agenda_destaque = ficha_destaque_preenchida.id_consultor_agenda_destaque ");
		select.append("JOIN PPG_GESTAO.programa_ppg ppg ON ppg.id_programa = add_foto_programa.id_programa ");
		select.append("JOIN corporativo.area_conhecimento ac ON ac.id_area_conhecimento = ppg.id_area_conhecimento_atual ");
		select.append("JOIN corporativo.area_avaliacao aa ON aa.id_area_avaliacao = ac.id_area_avaliacao ");
		
		select.append("where indicacao_destaque_egresso.id_evento_indicacao = :idEvento ");
		if(idArea>0){
			select.append("	and aa.id_area_avaliacao = :idArea ");
		}
		if(idConsultorAssociado>0){
			select.append("	and consultor_agenda_destaque.id_pessoa_sae = :idConsultorAssociado ");
		}
		select.append(" and exists (select ficha_destaque_area.id_ficha_destaque_area "); 
		select.append("   	from ppg_classificacao_producao.ficha_destaque_area ");
		select.append("       join ppg_classificacao_producao.ficha_avaliacao_destaque on ficha_avaliacao_destaque.id_ficha_avaliacao_destaque = ficha_destaque_area.id_ficha_destaque "); 
		select.append("		where ficha_avaliacao_destaque.id_evento_indicacao =  indicacao_destaque_egresso.id_evento_indicacao ");
		select.append("			and ficha_destaque_area.id_area_avaliacao = aa.id_area_avaliacao) ");
		select.append("group by aa.nm_area_avaliacao, ");
		select.append("    aa.id_area_avaliacao ");
		select.append("order by aa.nm_area_avaliacao ");		
		
		Query q = getEntityManager().createNativeQuery(select.toString());
        
        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }
        if(idConsultorAssociado>0){
            q.setParameter("idConsultorAssociado", idConsultorAssociado);
        }

        List<Object[]> lista = q.getResultList();
        List<FichaDestaqueSituacaoDto> fichas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            FichaDestaqueSituacaoDto dto = new FichaDestaqueSituacaoDto();
            
            dto.setIdAreaAvaliacao(parseLong(obj[i++]));
            dto.setNomeAreaAvaliacao(parseString(obj[i++]));
            dto.setTotalFichas(parseLong(obj[i++]));

            fichas.add(dto);
        }		
		
		return fichas;
	}
	
	public List<FichaDestaqueSituacaoDto> findComplementoTotalizacaoAreaEgresso(long idEvento, long idArea, long idConsultorAssociado, List<FichaDestaqueSituacaoDto> listaFichaTotalAreaAvalicao) {
		
		StringBuilder select = new StringBuilder();
		select.append("select aa.id_area_avaliacao, ");
		select.append("    ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida, ");
		select.append("    count(*) ");
		select.append("from ppg_classificacao_producao.indicacao_destaque_egresso ");
		select.append("join ppg_coleta.add_discente                                   on add_discente.id_add_discente = indicacao_destaque_egresso.id_add_discente ");
		select.append("join ppg_coleta.add_foto_programa_ies                          on add_foto_programa_ies.id_add_foto_programa_ies = add_discente.id_add_foto_programa_ies ");
		select.append("join ppg_coleta.add_foto_programa                              on add_foto_programa.id_add_foto_programa = add_foto_programa_ies.id_add_foto_programa ");
		select.append("left join ppg_classificacao_producao.ficha_destaque_preenchida on ficha_destaque_preenchida.id_indicacao_destaque_egresso = indicacao_destaque_egresso.id_indicacao_destaque_egresso ");
		select.append("left join ppg_classificacao_producao.consultor_agenda_destaque on consultor_agenda_destaque.id_consultor_agenda_destaque = ficha_destaque_preenchida.id_consultor_agenda_destaque ");
		select.append("JOIN PPG_GESTAO.programa_ppg ppg ON ppg.id_programa = add_foto_programa.id_programa ");
		select.append("JOIN corporativo.area_conhecimento ac ON ac.id_area_conhecimento = ppg.id_area_conhecimento_atual ");
		select.append("JOIN corporativo.area_avaliacao aa ON aa.id_area_avaliacao = ac.id_area_avaliacao ");
		select.append("where indicacao_destaque_egresso.id_evento_indicacao = :idEvento ");
		if(idArea>0){
			select.append("    and aa.id_area_avaliacao = :idArea ");
		}		
		if(idConsultorAssociado>0){
			select.append("	and consultor_agenda_destaque.id_pessoa_sae = :idConsultorAssociado ");
		}		
		select.append("and (ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida is null or ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida in (1,2,3,4,5,6,7,8,9,10))  ");
		select.append("and exists (select ficha_destaque_area.id_ficha_destaque_area ");
		select.append("    from ppg_classificacao_producao.ficha_destaque_area ");
		select.append("    join ppg_classificacao_producao.ficha_avaliacao_destaque on ficha_avaliacao_destaque.id_ficha_avaliacao_destaque = ficha_destaque_area.id_ficha_destaque ");
		select.append("    where ficha_avaliacao_destaque.id_evento_indicacao = indicacao_destaque_egresso.id_evento_indicacao ");
		select.append("        and ficha_destaque_area.id_area_avaliacao = aa.id_area_avaliacao) ");
		select.append("group by aa.id_area_avaliacao,  ");
		select.append("    ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida ");
		select.append("order by aa.id_area_avaliacao, ");
		select.append("    ficha_destaque_preenchida.id_tp_sit_fic_dest_preenchida ");		

		Query q = getEntityManager().createNativeQuery(select.toString());
        
        q.setParameter("idEvento", idEvento);
        if(idArea>0){
            q.setParameter("idArea", idArea);
        }
        if(idConsultorAssociado>0){
            q.setParameter("idConsultorAssociado", idConsultorAssociado);
        }


        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
        	for (FichaDestaqueSituacaoDto fichaAvaliacaoDestaqueArea: listaFichaTotalAreaAvalicao) {
        		long idAreaAvalicao = parseLong(obj[0]);
        		long idSituacaoFicha = parseLong(obj[1]);
        		long quantidade = parseLong(obj[2]);
        		
				if(fichaAvaliacaoDestaqueArea.getIdAreaAvaliacao() == idAreaAvalicao) {
					if(idSituacaoFicha == 1 || idSituacaoFicha == 0) {
						fichaAvaliacaoDestaqueArea.setTotalNaoPreenchida(fichaAvaliacaoDestaqueArea.getTotalNaoPreenchida() + quantidade);
					}
					
					if(idSituacaoFicha == 2) {
						fichaAvaliacaoDestaqueArea.setTotalIncompleta(fichaAvaliacaoDestaqueArea.getTotalIncompleta() + quantidade);
					}					
					
					if(idSituacaoFicha == 3) {
						fichaAvaliacaoDestaqueArea.setTotalFinalizada(fichaAvaliacaoDestaqueArea.getTotalFinalizada() + quantidade);
					}
					
					if(idSituacaoFicha == 4) {
						fichaAvaliacaoDestaqueArea.setTotalDisponibilizadoHomologacao(fichaAvaliacaoDestaqueArea.getTotalDisponibilizadoHomologacao() + quantidade);
					}
					
					if(idSituacaoFicha == 5) {
						fichaAvaliacaoDestaqueArea.setTotalPendenteIncompleta(fichaAvaliacaoDestaqueArea.getTotalPendenteIncompleta() + quantidade);
					}					
					
					if(idSituacaoFicha == 6) {
						fichaAvaliacaoDestaqueArea.setTotalPendenteFinalizada(fichaAvaliacaoDestaqueArea.getTotalPendenteFinalizada() + quantidade);
					}
					
					if(idSituacaoFicha == 7) {
						fichaAvaliacaoDestaqueArea.setTotalHomologada(fichaAvaliacaoDestaqueArea.getTotalHomologada() + quantidade);
					}					
					
					if(idSituacaoFicha == 8) {
						fichaAvaliacaoDestaqueArea.setTotalRetornada(fichaAvaliacaoDestaqueArea.getTotalRetornada() + quantidade);
					}					
					
					if(idSituacaoFicha == 9) {
						fichaAvaliacaoDestaqueArea.setTotalEstornada(fichaAvaliacaoDestaqueArea.getTotalEstornada() + quantidade);
					}					
					
					if(idSituacaoFicha == 10) {
						fichaAvaliacaoDestaqueArea.setTotalDesbloqueada(fichaAvaliacaoDestaqueArea.getTotalDesbloqueada() + quantidade);
					}					
				}
			}
        }		
		
		return listaFichaTotalAreaAvalicao;
	}	
    
}