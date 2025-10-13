package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ItemProducaoRelatorioDto;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ParticipanteProducaoRelatorioDto;
import br.gov.capes.sucupira.coletaonline.relatorios.util.ProducaoRelatorioDto;
import br.gov.capes.sucupira.coletaonline.relatorios.util.TipoParticipacaoParticipanteRelatorioDto;

/**
 * DAO para consultas sobre {@link ParticipanteProducaoRelatorioDto}
 * @author Jusabe Samuel
 */
@Named
public class ParticipanteProducaoRelatorioDtoDao extends GenericDao{

	/**
	 * Retorna os participantes externos vinculados a produções
	 * @param idInstituicao
	 * @param idPrograma
	 * @param ano
	 * @param idTipoParticipacao
	 * @return
	 */
	public List<ParticipanteProducaoRelatorioDto> findParticipantesExternos(long idInstituicao, long idPrograma, int ano, long idTipoParticipacao){
		
		String sql =

				" SELECT DISTINCT ppIes.ID_PARTICIPANTE_PPG_IES, pessoaAutor.nm_pessoa, " +
				" tp_participacao.id_tp_participacao, tp_participacao.NM_TP_PARTICIPACAO " +
				
				//Produção
				" FROM ppg_online.producao producao " +	
				
				//Autor
				" JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
				" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = autor.ID_REL_AUTOR " +
				" JOIN CORPORATIVO.PAPEL_PESSOA subpapel ON subpapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				" JOIN CORPORATIVO.PESSOA pessoaAutor ON pessoaAutor.id_pessoa = subpapel.id_pessoa " +
				
				//Participante Externo e tipos de participação
				" JOIN ppg_online.participante_ppg_ies ppIes on ppIes.id_relacionamento = rel.id_relacionamento " +
				" JOIN ppg_gestao.programa_instituicao_ensino pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO = ppIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
				
				//Tipo de Participação
				" LEFT JOIN ppg_online.TP_PARTICIPACAO_PARTICIPANTE tipos_part_part ON tipos_part_part.ID_PARTICIPANTE_PPG_IES = ppIes.ID_PARTICIPANTE_PPG_IES " +
				" LEFT JOIN ppg_online.tp_participacao tp_participacao ON tp_participacao.id_tp_participacao = tipos_part_part.id_tp_participacao " +
				
				" WHERE producao.dh_exclusao IS NULL ";
		
		if(ano > 0){
			sql += " AND EXTRACT ( YEAR FROM producao.dt_producao ) = :ano ";
		}
			
		if( idPrograma > 0){
			sql += 	" AND producao.id_programa = :idPrograma " +
					" AND pies.id_programa = :idPrograma ";
		}
		
		if( idInstituicao > 0){
			sql += 	" AND producao.id_instituicao_ensino = :idInstituicao " +
					" AND pies.id_instituicao_ensino = :idInstituicao ";
		}
		
		if( idTipoParticipacao > 0 ) {
			sql +=  " AND ppIes.ID_PARTICIPANTE_PPG_IES IN ( " +
					"	SELECT TP_PARTICIPACAO_PARTICIPANTE.ID_PARTICIPANTE_PPG_IES " +
					"	FROM ppg_online.TP_PARTICIPACAO_PARTICIPANTE TP_PARTICIPACAO_PARTICIPANTE " +
					"	WHERE TP_PARTICIPACAO_PARTICIPANTE.ID_TP_PARTICIPACAO = :idTipoParticipacao " +
					" ) ";
		}
		
		sql += " ORDER BY pessoaAutor.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(idInstituicao > 0){
			q.setParameter("idInstituicao", idInstituicao);
		}
		if(idTipoParticipacao > 0) {
			q.setParameter("idTipoParticipacao", idTipoParticipacao);
		}
		
		List<ParticipanteProducaoRelatorioDto> participantesExternos = new ArrayList<ParticipanteProducaoRelatorioDto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			ParticipanteProducaoRelatorioDto participanteProducao = new ParticipanteProducaoRelatorioDto();
			
			participanteProducao.participante.id = parseLong(obj[i++]);
			participanteProducao.participante.nome = (String)obj[i++];
			
			TipoParticipacaoParticipanteRelatorioDto tpp = new TipoParticipacaoParticipanteRelatorioDto();
			tpp.idTipoParticipacao = parseLong(obj[i++]);
			tpp.nome = (String)obj[i++];
			
			if(!participantesExternos.contains(participanteProducao)){
				participanteProducao.participante.tiposParticipacao = new ArrayList<TipoParticipacaoParticipanteRelatorioDto>();
				participantesExternos.add(participanteProducao);
			}

			int index = participantesExternos.indexOf(participanteProducao);
			
			if(tpp.idTipoParticipacao > 0){
				participantesExternos.get(index).participante.tiposParticipacao.add(tpp);
			}
		}
		
		return participantesExternos;
	}
	
	/**
	 * Preenche as produções dos participantes externos
	 * @param idInstituicao
	 * @param idPrograma
	 * @param ano
	 * @param participantesExternos
	 */
	public void fillProducoesParticipantesExternos(long idInstituicao, long idPrograma, int ano, List<ParticipanteProducaoRelatorioDto> participantesExternos){
		
		List<Long> idsParticipantes = SucupiraUtil.getPropertyValueFromList(participantesExternos, "participante.id");
		
		String sql = 	" SELECT DISTINCT producao.ID_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, producao.DT_PRODUCAO, " + 
						" tipo.NM_TP_PRODUCAO, subtipo.NM_TP_SUBTP_PRODUCAO, producao.IN_TRAB_VINCULADO, " +
						" COALESCE(relevante.ID_RELEVANCIA_PRODUCAO, 0) as id_prod_relevante, " +
						" area.NM_AREA_CONCENTRACAO_PROGRAMA, linha.NM_LINHA_PESQUISA, projeto.NM_PROJETO, " +
						" ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa as nm_ies, " +
						" programa.nm_programa, programa.cd_programa_ppg, " +
						" idVeiculo.cd_identificador_veiculo as issn, " +
						" COALESCE(item.ID_ITEM_FORMULARIO_PRODUCAO, 0) as id_tem, item.DS_TITULO_ITEM, valor.TX_VALOR, item.NR_ORDEM as nr_ordem_item, " +
		
						" participante.ID_PARTICIPANTE_PPG_IES " +
						
						//Producao, tipo, subtipo
						" FROM ppg_online.producao producao " +
						" JOIN PPG_ONLINE.TP_PRODUCAO tipo ON tipo.ID_TP_PRODUCAO = producao.ID_TP_PRODUCAO " +
						" JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO subtipo ON subtipo.ID_TP_SUBTP_PRODUCAO = producao.ID_TP_SUBTP_PRODUCAO " +
						
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = producao.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = producao.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
		
						//Contexto
						" LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA area ON area.ID_AREA_CONCENTRACAO_PROGRAMA = producao.ID_AREA_CONCENTRACAO_PROGRAMA " +
						" LEFT JOIN PPG_ONLINE.LINHA_PESQUISA linha ON linha.ID_LINHA_PESQUISA = producao.ID_LINHA_PESQUISA " +
						" LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA projeto ON projeto.ID_PROJETO_PESQUISA = producao.ID_PROJETO_PESQUISA " +
		
						//Metadados de formulario
						" LEFT JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR valor ON valor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" LEFT JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO item ON item.ID_ITEM_FORMULARIO_PRODUCAO = valor.ID_ITEM_FORMULARIO_PRODUCAO " +
						" LEFT JOIN PPG_ONLINE.TIPO_DADO_ITEM_FORMULARIO tipo_dado ON tipo_dado.ID_TIPO_DADO_ITEM_FORMULARIO = item.ID_TIPO_DADO_ITEM_FORMULARIO " +
						" LEFT JOIN ppg_online.lista lista_valor ON lista_valor.id_lista = item.id_lista " + 
						" LEFT JOIN ppg_online.LISTA_ITEM lista_item ON lista_item.ID_LISTA = lista_valor.ID_LISTA " +
						//ISSN da Produção
						" LEFT JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON veiculo.ID_veiculo_publicacao = valor.ID_VALOR_CLASSE AND valor.ID_ITEM_FORMULARIO_PRODUCAO = 975 " +	
						" LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO idVeiculo ON idVeiculo.ID_IDENTIFICADOR_VEICULO = veiculo.ID_IDENTIFICADOR_VEICULO " +
						
						
						//Autor Participante Externo
						" JOIN PPG_ONLINE.AUTOR autor ON autor.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						" JOIN ppg_online.participante_ppg_ies participante ON participante.id_relacionamento = autor.id_rel_autor " +
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = participante.id_programa_instituicao_ensino " +
						
						//Produção Relevante
						" LEFT JOIN ppg_online.RELEVANCIA_PRODUCAO relevante ON relevante.ID_PRODUCAO_INTELECTUAL = producao.ID_PRODUCAO_INTELECTUAL " +
						
						" WHERE tipo.ID_TP_PRODUCAO <> :idTipoTrabalho " +
						" AND producao.dh_exclusao IS NULL " +
						" AND " + SQLUtil.gerarStringIn("participante.ID_PARTICIPANTE_PPG_IES", idsParticipantes);
		
		if(idPrograma > 0){
			sql +=  " AND producao.id_programa = :idPrograma " +
					" AND pies.id_programa = :idPrograma ";
		}
		if(idInstituicao > 0){
			sql +=  " AND producao.id_instituicao_ensino = :idInstituicao " +
					" AND pies.id_instituicao_ensino = :idInstituicao ";
		}
		if(ano > 0){
			sql += " AND EXTRACT(YEAR FROM producao.DT_PRODUCAO) = :ano ";
		}
		
		sql += " ORDER BY producao.NM_PRODUCAO, item.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoTrabalho", TipoProducao.TRABALHO_CONCLUSAO);
		
		if(idPrograma > 0){
			q.setParameter("idPrograma", idPrograma);
		}
		if(idInstituicao > 0){
			q.setParameter("idInstituicao", idInstituicao);
		}
		if(ano > 0){
			q.setParameter("ano", ano);
		}
		
		HashMap<Long, LinkedHashMap<Long, ProducaoRelatorioDto>> mapa = new HashMap<Long, LinkedHashMap<Long, ProducaoRelatorioDto>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
		
			ProducaoRelatorioDto p = new ProducaoRelatorioDto();
			p.itens = new ArrayList<ItemProducaoRelatorioDto>();
			
			p.id = parseLong(obj[i++]);
			p.nome = (String)obj[i++];
			p.dataProducao = (Date)obj[i++];
			p.tipo = (String)obj[i++];
			p.subTipo = (String)obj[i++];
			p.possuiTrabalhoVinculado = parseLong(obj[i++]) == 1;
			p.relevante = parseLong(obj[i++]) > 1;
			
			p.area = (String)obj[i++];
			p.linhaPesquisa = (String)obj[i++];
			p.projetoPesquisa = (String)obj[i++];
			
			p.siglaIes = (String)obj[i++];
			p.nomeIes = (String)obj[i++];
			
			p.nomePrograma = (String)obj[i++];
			p.codigoPrograma = (String)obj[i++];
			
			ItemProducaoRelatorioDto item = new ItemProducaoRelatorioDto();
			Object issn = obj[i++];
			
			item.id = parseLong(obj[i++]);
			item.nome = (String)obj[i++];
			item.valor = (String)obj[i++];
			
			if(issn!=null)
				item.valor = issn + " / " + item.valor;
			
			item.numeroOrdem = parseLong(obj[i++]);
			
			long idParticipante = parseLong(obj[i++]);
			
			if(!mapa.containsKey(idParticipante)){
				LinkedHashMap<Long, ProducaoRelatorioDto> mapaProducao = new LinkedHashMap<Long, ProducaoRelatorioDto>();
				mapa.put(idParticipante, mapaProducao);
			}
			
			if(!mapa.get(idParticipante).containsKey(p.getId())){
				mapa.get(idParticipante).put(p.getId(), p);
			}
			
			if(item.id > 0 && !mapa.get(idParticipante).get(p.getId()).getItens().contains(item)){
				mapa.get(idParticipante).get(p.getId()).getItens().add(item);
			}
		}
		
		for(ParticipanteProducaoRelatorioDto participanteProducao : participantesExternos){
			LinkedHashMap<Long, ProducaoRelatorioDto> mapaProducao = mapa.get(participanteProducao.participante.id);
			if(mapaProducao != null && !mapaProducao.isEmpty()){
				participanteProducao.producoes.addAll(mapaProducao.values());
			}
		}
		
	}
	
}
