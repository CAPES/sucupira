package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DiscenteParticipantePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DisciplinaDocentePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DocenteParticipantePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ProducaoIntelectualDiscentePCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.ProjetoPesquisaPCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.RegistroRelatorioConsolidadoPCIDTO;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.TrabalhoConclusaoDiscentePCIDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Classe responsável por consultar os dados para o relatório de Consolidação de Projetos de Cooperação entre instituições - CPI

 * 
 * @author César Awawdeh
 */
public class RelatorioConsolidadoPCIDao extends GenericDao {

	private static final long serialVersionUID = -2323814992604264720L;
	

	
	public List<RegistroRelatorioConsolidadoPCIDTO> findCabecalhoRelatorioConsolidadoPCI(long ano, long idPrograma, long idTipoProjeto,long idIesReceptora,Date periodoInicial, Date periodoFinal) {
		
		boolean wherePeriodo = ( !ValidatorUtil.isEmpty(periodoInicial) && !ValidatorUtil.isEmpty(periodoFinal));
		
		String sql = "SELECT DISTINCT  "
				+ "	   minterdinter.CD_PROPOSTA AS NUMERO_ANO, "
				//+ "    sol.NR_SOLICITACAO AS NUMERO_ANO,"
				+ "	   tpMd.DS_TIPO_MINTER_DINTER , "
				+ "	   instituicao.sg_instituicao_ensino AS SIGLA_IES_PROMOTORA, "
				+ "	   pessoaIes.nm_pessoa AS NOME_IES_PROMOTORA,  "
				+ "	   peCoordProm.NM_PESSOA AS NM_COORD_PROMOTORA,	    "
				+ "	   ufIesRecp.sg_uf AS SIGLA_IES_RECPTORA, "
				+ "	   pessoaIesReceptora.nm_pessoa AS NOME_IES_RECEPTORA,  "
				+ "	   peCoordRecep.NM_PESSOA AS NM_COORD_RECEPTORA,	    "
				+ "	   minterdinter.DT_INICIO, "
				+ "	   minterdinter.DT_FIM, "
				+ "	   mDDet.NR_VAGA_PREVISTO , "
				+ "	   municipioIesRecep.NM_MUNICIPIO , "
				+ "    ufIesRecp.SG_UF, "
				+"   minterdinter.id_minter_dinter "
				+ "  FROM PPG_GESTAO.MINTER_DINTER minterdinter  "
				+ "  LEFT JOIN PPG_GESTAO.TIPO_MINTER_DINTER tpMd ON tpMd.ID_TIPO_MINTER_DINTER = minterdinter.ID_TIPO_MINTER_DINTER  "
				+ "  LEFT JOIN PPG_GESTAO.MINTER_DINTER_DETALHAMENTO mDDet ON mDDet.ID_MINTER_DINTER = minterdinter.ID_MINTER_DINTER  "
				//+ "  LEFT JOIN PPG_MINTER_DINTER.SOL_PROGRAMA_MINTER_DINTER solProgMinterDinter on solProgMinterDinter.ID_SOL_PROGRAMA_MINTER_DINTER =  minterdinter.ID_SOL_PROGRAMA_MINTER_DINTER   "
				+ "  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO = minterdinter.ID_PROGRAMA_INSTITUICAO_ENSINO   "
				+ "  LEFT JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO sol on sol.ID_PROGRAMA_INSTITUICAO_ENSINO =  pies.ID_PROGRAMA_INSTITUICAO_ENSINO   "
				+ "  JOIN PPG_GESTAO.PROGRAMA_PPG prog on prog.ID_PROGRAMA  = pies.ID_PROGRAMA   "
				+ "  JOIN CORPORATIVO.INSTITUICAO_ENSINO instituicao on instituicao.ID_INSTITUICAO_ENSINO  = pies.ID_INSTITUICAO_ENSINO   "
				+ "  LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesPromResidencial ON endIesPromResidencial.ID_PESSOA = instituicao.ID_INSTITUICAO_ENSINO 		 "
				+ "	  AND endIesPromResidencial.ID_FINALIDADE_ENDERECO = 2 		 "
				+ "	  AND endIesPromResidencial.IN_PRINCIPAL_FINALIDADE = 'S' 	 "
				+ "  JOIN CORPORATIVO.AREA_CONHECIMENTO areac on areac.ID_AREA_CONHECIMENTO = prog.ID_AREA_CONHECIMENTO_ATUAL  "
				+ "  JOIN CORPORATIVO.AREA_AVALIACAO areaa on areaa.ID_AREA_AVALIACAO  = areac.ID_AREA_AVALIACAO   "
				+ "  JOIN CORPORATIVO.PESSOA pessoaIes on pessoaIes.ID_PESSOA = instituicao.ID_INSTITUICAO_ENSINO   "
				+ "  JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO minterDinterIes on minterDinterIes.ID_MINTER_DINTER = minterdinter.ID_MINTER_DINTER   "
				+ "  JOIN CORPORATIVO.PESSOA_JURIDICA iesreceptora on iesreceptora.ID_PESSOA_JURIDICA = minterDinterIes.ID_PESSOA_JURIDICA "
				+ "  LEFT JOIN CORPORATIVO.ENDERECO_FISICO endIesRecepContato ON endIesRecepContato.ID_PESSOA = iesreceptora.ID_PESSOA_JURIDICA   "
				+ "	  AND endIesRecepContato.ID_FINALIDADE_ENDERECO = 5  "
				+ "	  AND endIesRecepContato.IN_PRINCIPAL_FINALIDADE = 'S'  "
				+ "  LEFT JOIN CORPORATIVO.MUNICIPIO municipioIesRecep ON municipioIesRecep.ID_MUNICIPIO = endIesRecepContato.ID_MUNICIPIO "
				+ "  LEFT JOIN CORPORATIVO.UF ufIesRecp ON ufIesRecp.ID_UF = municipioIesRecep.ID_UF   				 "
				+ "  JOIN CORPORATIVO.PESSOA pessoaIesReceptora on pessoaIesReceptora.id_pessoa = iesreceptora.ID_PESSOA_JURIDICA   "
				+ "  LEFT JOIN PPG_GESTAO.MINTER_DINTER_COORD_RECEP mdcr ON mdcr.ID_MINTER_DINTER_INSTITUICAO = minterDinterIes.ID_MINTER_DINTER_INSTITUICAO   "
				+ "  LEFT JOIN CORPORATIVO.PESSOA peCoordRecep ON peCoordRecep.ID_PESSOA = mdcr.ID_PESSOA_FISICA   "
				+ "  LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pessoaIesReceptora.ID_PESSOA   "
				+ "  LEFT JOIN PPG_GESTAO.MINTER_DINTER_COORD_PROMO mdcp ON mdcp.ID_MINTER_DINTER = minterdinter.ID_MINTER_DINTER  "
				+ "  LEFT JOIN CORPORATIVO.PESSOA peCoordProm ON peCoordProm.ID_PESSOA = mdcp.ID_PESSOA_FISICA "
				+ " WHERE minterdinter.dt_inicio IS NOT NULL ";
				
			if(idPrograma > 0) {
				sql+=" AND prog.ID_PROGRAMA = :idPrograma ";
			}
		
			if(ano > 0 ) {
				sql += 	" AND EXTRACT(YEAR FROM minterdinter.dt_inicio) <= :ano " +
	                    " AND ( " +
	                    "   minterdinter.dt_fim IS NULL " +
	                    "   OR EXTRACT(YEAR FROM minterdinter.dt_fim) >= :ano " +
	                    " ) ";
			}
			
			if(idTipoProjeto > 0 ) {
				sql +=" and tpMd.id_tipo_minter_dinter = :idTipoProjeto "; 
			}
			if(idIesReceptora > 0 ) {
				sql +=" and iesreceptora.id_pessoa_juridica = :idIesReceptora "; 
			}
			
			if(wherePeriodo){
				sql += " AND (minterdinter.DT_INICIO BETWEEN :periodoInicial AND :periodoFinal) ";
				sql += " AND (minterdinter.DT_FIM BETWEEN :periodoInicial AND :periodoFinal) ";
			} else if(!ValidatorUtil.isEmpty(periodoInicial))
				sql += " AND minterdinter.DT_INICIO >= :periodoInicial ";
			else if(!ValidatorUtil.isEmpty(periodoFinal))
				sql += " AND minterdinter.DT_FIM <= :periodoFinal ";			
			
			sql+=" order by minterdinter.CD_PROPOSTA ";

			Query q = getEntityManager().createNativeQuery(sql);
			
			if(idPrograma > 0) {
				q.setParameter("idPrograma", idPrograma);
			}
			if(ano > 0 ) {
				q.setParameter("ano", ano); 
			}
			if(idTipoProjeto > 0 ) {
				q.setParameter("idTipoProjeto", idTipoProjeto); 
			}
			if(idIesReceptora > 0 ) {
				q.setParameter("idIesReceptora", idIesReceptora); 
			}
			if(periodoInicial != null) {
				q.setParameter("periodoInicial", periodoInicial); 
			}
			if(periodoFinal != null) {
				q.setParameter("periodoFinal", periodoFinal); 
			}

			
			List<RegistroRelatorioConsolidadoPCIDTO> cabecalhoRelatorioPCI = new ArrayList<RegistroRelatorioConsolidadoPCIDTO>();
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			for (Object[] obj : lista) {
				int i = 0;
				RegistroRelatorioConsolidadoPCIDTO registro = new RegistroRelatorioConsolidadoPCIDTO();
				Object codigoProposta = obj[i++];
				if(codigoProposta!= null) {
					String numeroAno = (String) codigoProposta;
					registro.setCodigoProposta(numeroAno);
				}
				TipoSolicitacao tipo = new TipoSolicitacao();
				tipo.setDescricao((String)obj[i++]);
				registro.setTipoSolicitacao(tipo);
				
				registro.setSiglaIesPromotora((String)obj[i++]);
				//registro.setNomeCoordenadorProgramaPromotor((String)obj[i++]);
				registro.setInstituicaoEnsinoPromotora((String)obj[i++]);
				registro.setNomeCoordenadorProjetoInstituicaoPromotora((String)obj[i++]);
				registro.setNomeCoordenadorProgramaPromotor(registro.getNomeCoordenadorProjetoInstituicaoPromotora());
				
				registro.setSiglaIesReceptora((String)obj[i++]);
				registro.setInstituicaoEnsinoReceptora((String)obj[i++]);
				registro.setNomeCoordenadorProjetoInstituicaoReceptora((String)obj[i++]);
				
				
				Date dataInicio = parseDate(obj[i++]);
				if(dataInicio != null) {
					registro.setDataInicio(CalendarUtil.formatDate(dataInicio));
				}
				
				Date dataFim = parseDate(obj[i++]);
				if(dataFim != null) {
					registro.setDataFim(CalendarUtil.formatDate(dataFim));
				}
				
				Object numeroVagasTemp =obj[i++];
				if(numeroVagasTemp != null) {
					registro.setNumeroVagas(((BigDecimal)numeroVagasTemp).longValue());
				}

				String nomeMunicipio = (String)obj[i++];
				String siglaMunicipio = (String)obj[i++];
				registro.setLocalExecucao(nomeMunicipio+"/"+siglaMunicipio);
				BigDecimal idMinter = (BigDecimal)obj[i++];
				registro.setIdMinterDinter(idMinter.longValue());
				cabecalhoRelatorioPCI.add(registro);
				
			}
			
		return cabecalhoRelatorioPCI;
	}
	
	public Date parseDate(Object obj){
		return obj != null ? ((Date)obj) : null;
	}
	
	public List<DisciplinaDocentePCIDTO> findDisciplinasPorProjeto(long idMinterDinter) {
	
		String sql = " select * from ( select distinct   "
				+ " TO_CHAR(regimeleti11_.CD_REGIME_LETIVO) || '/' || TO_CHAR(turma0_.AN_TURMA) AS \"PERIODO_ANO\","
				+ " disciplina1_.nm_disciplina as col_5_0_,  "
				+ " CASE WHEN docentestu7_.IN_RESPONSAVEL = 1 THEN pessoa10_.NM_PESSOA || ' - Docente (Responsável)' "
				+ " ELSE pessoa10_.NM_PESSOA || ' - Docente' END AS DOCENTE, "
				+ " curso6_.NM_CURSO  || ' - ' || grauCr.NM_GRAU_ACADEMICO AS CURSO " 
				+ " from ppg_online.turma turma0_  "
				+ " inner join ppg_online.disciplina disciplina1_ on turma0_.id_disciplina=disciplina1_.id_disciplina  "
				+ " inner join ppg_gestao.programa_instituicao_ensino programain2_ on turma0_.id_programa_instituicao_ensino=programain2_.ID_PROGRAMA_INSTITUICAO_ENSINO  "
				+ " inner join corporativo.instituicao_ensino instituica3_ on programain2_.id_instituicao_ensino=instituica3_.id_instituicao_ensino  "
				+ " inner join corporativo.pessoa_juridica instituica3_1_ on instituica3_.id_instituicao_ensino=instituica3_1_.id_pessoa_juridica  "
				+ " inner join corporativo.pessoa instituica3_2_ on instituica3_.id_instituicao_ensino=instituica3_2_.id_pessoa  "
				+ " inner join ppg_online.TURMA_DISCIPLINA_CURSO turmadisci4_ on turma0_.id_turma=turmadisci4_.id_turma  "
				+ " inner join ppg_online.disciplina_curso disciplina5_ on turmadisci4_.id_disciplina_curso=disciplina5_.id_disciplina_curso  "
				+ " inner join curso.curso_ppg curso6_ on disciplina5_.id_curso=curso6_.id_curso  "
				+ " inner JOIN CORPORATIVO.GRAU_ACADEMICO grauCr ON grauCr.ID_GRAU_ACADEMICO = curso6_.ID_GRAU_ACADEMICO "
				+ " inner join curso.curso curso6_1_ on curso6_.id_curso=curso6_1_.id_curso  "
				+ " inner join ppg_online.docente_turma docentestu7_ on turma0_.id_turma=docentestu7_.id_turma  "
				+ " inner join corporativo.relacionamento_pessoa relacionam8_ on docentestu7_.id_relacionamento=relacionam8_.id_relacionamento  "
				+ " inner join corporativo.papel_pessoa papelpesso9_ on relacionam8_.id_sub_papel=papelpesso9_.id_papel_pessoa  "
				+ " inner join corporativo.pessoa pessoa10_ on papelpesso9_.id_pessoa=pessoa10_.id_pessoa  "
				+ " inner join PPG_GESTAO.REGIME_LETIVO regimeleti11_ on turma0_.id_tipo_regime_letivo=regimeleti11_.ID_TIPO_REGIME_LETIVO  "
				+ " and turma0_.cd_regime_letivo=regimeleti11_.CD_REGIME_LETIVO  "
				+ " left outer join ppg_gestao.minter_dinter programami12_ on turma0_.id_minter_dinter=programami12_.id_minter_dinter  "
				+ " where (turma0_.DH_FIM is null)  "
				+ " and programami12_.id_minter_dinter = :idMinterDinter "
				+ " order by PERIODO_ANO, disciplina1_.nm_disciplina  "
				+ ") ";
		
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idMinterDinter",idMinterDinter); 
			
			List<DisciplinaDocentePCIDTO> disciplinas = new ArrayList<DisciplinaDocentePCIDTO>();
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			for (Object[] obj : lista) {
				int i = 0;
				
				DisciplinaDocentePCIDTO disciplina = new DisciplinaDocentePCIDTO();
				disciplina.setPeriodoAno((String)obj[i++]);
				disciplina.setDisciplina((String)obj[i++]);
				disciplina.setDocente((String)obj[i++]);
				disciplina.setCurso((String)obj[i++]);
				disciplinas.add(disciplina);
			}
			
		return disciplinas;
		
	}
	
	
	public List<DocenteParticipantePCIDTO> findDocentesPorProjeto(long idPrograma, long idMinterDinter) {
		
		String sql = "SELECT DISTINCT " 
			       +"peDo.NM_PESSOA AS NM_DOCENTE, "
			       +"catDo.NM_CATEGORIA_DOCENTE, "
			       +"TO_CHAR(doCat.DT_INICIO, 'DD/MM/YYY')||' a '||TO_CHAR(doCat.DT_FIM, 'DD/MM/YYY') AS \"PERIODO_ATUACAO\", "
			       +"peDo.ds_identificador_registrado "
				   +" FROM PPG_GESTAO.MINTER_DINTER md"
				   +" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes ON ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO" 
				   +" JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = ppgIes.ID_PROGRAMA"
				   +" JOIN PPG_ONLINE.DOCENTE_MINTER_DINTER dmd ON dmd.ID_MINTER_DINTER = md.ID_MINTER_DINTER" 
				   +" JOIN PPG_ONLINE.DOCENTE do ON do.ID_DOCENTE = dmd.ID_DOCENTE  "
				   +" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDo ON relDo.ID_RELACIONAMENTO = do.ID_RELACIONAMENTO"  
				   +" JOIN CORPORATIVO.PAPEL_PESSOA ppDo ON ppDo.ID_PAPEL_PESSOA = relDo.ID_SUB_PAPEL"
				   +" JOIN CORPORATIVO.PESSOA peDo ON peDo.ID_PESSOA = ppDo.ID_PESSOA  "
				   +" JOIN PPG_ONLINE.DOCENTE_CATEGORIA doCat ON doCat.ID_DOCENTE = do.ID_DOCENTE" 
				   +" JOIN PPG_ONLINE.CATEGORIA_DOCENTE catDo ON catDo.ID_CATEGORIA_DOCENTE = doCat.ID_CATEGORIA_DOCENTE" 
				   +" WHERE 1=1"
				   +" AND ppg.ID_PROGRAMA = :idPrograma"
				   +" AND md.id_minter_dinter = :idMinterDinter"
				   +" ORDER BY peDo.NM_PESSOA";    
		

		Query q = getEntityManager().createNativeQuery(sql);
	
		q.setParameter("idPrograma", idPrograma);
		
		q.setParameter("idMinterDinter", idMinterDinter);
		
		List<DocenteParticipantePCIDTO> docentes = new ArrayList<DocenteParticipantePCIDTO>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			DocenteParticipantePCIDTO docente =  new DocenteParticipantePCIDTO();
			docente.setNomeDocente((String)obj[i++]);
			docente.setCategoriaDocente((String)obj[i++]);
			docente.setPeriodoAtuacao((String)obj[i++]);
			docente.setCpfDocente(parseString(obj[i++]));
			docentes.add(docente);
			
		}
		
		return docentes;
	}
	
	public List<DiscenteParticipantePCIDTO> findDiscentesPorProjeto(long idPrograma, long idMinterDinter) {
		
		String sql = "SELECT DISTINCT  " 
				+ "  peDi.NM_PESSOA AS NM_DISCENTE,"
				+ "  peDi.ds_identificador_registrado, "
				+ "  di.id_discente, "
				+ "  CASE WHEN orientacao.IN_PRINCIPAL = 1 THEN peOri.NM_PESSOA || ' - (Principal)' "
				+ "  ELSE peOri.NM_PESSOA"
				+ "  END AS ORIENTADOR,"
				+ "  grauDi.NM_GRAU_ACADEMICO AS NIVEL,"
				+ "  tpSitDi.NM_TP_DISCENTE_SITUACAO AS SITUACAO"
				+ "  FROM PPG_GESTAO.MINTER_DINTER md"
				+ "  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes ON ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO "
				+ "  JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = ppgIes.ID_PROGRAMA"
				+ "  JOIN PPG_ONLINE.DISCENTE di ON di.ID_MINTER_DINTER = md.ID_MINTER_DINTER"
				+ "  JOIN CORPORATIVO.GRAU_ACADEMICO grauDi ON grauDi.ID_GRAU_ACADEMICO = di.ID_GRAU_ACADEMICO"
				
				+ "  JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO sitDi ON sitDi.ID_DISCENTE_SITUACAO_CURSO = di.ID_DISCENTE_SIT_CURSO_ATUAL "
				+ "  JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSitDi ON tpSitDi.ID_TP_DISCENTE_SITUACAO = sitDi.ID_TP_DISCENTE_SITUACAO "
				
				+ "  JOIN PPG_ONLINE.DISCENTE_IES diIes ON diIes.ID_DISCENTE_IES = di.ID_DISCENTE_IES_ATUAL "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDi ON relDi.ID_RELACIONAMENTO = diIes.ID_RELACIONAMENTO "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA ppDi ON ppDi.ID_PAPEL_PESSOA = relDi.ID_SUB_PAPEL"
				+ "  JOIN CORPORATIVO.PESSOA peDi ON peDi.ID_PESSOA = ppDi.ID_PESSOA"
				+ "  LEFT JOIN PPG_ONLINE.ORIENTACAO orientacao ON orientacao.ID_DISCENTE = di.ID_DISCENTE AND orientacao.DH_EXCLUSAO IS NULL"
				+ "  LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relOri ON relOri.ID_RELACIONAMENTO  = orientacao.ID_REL_ORIENTADOR "
				+ "  LEFT JOIN CORPORATIVO.PAPEL_PESSOA ppOri ON ppOri.ID_PAPEL_PESSOA = relOri.ID_SUB_PAPEL  "
				+ "  LEFT JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpPpOri ON tpPpOri.ID_TIPO_PAPEL = ppOri.ID_TIPO_PAPEL "
				+ "  LEFT JOIN CORPORATIVO.PESSOA peOri ON peOri.ID_PESSOA  = ppOri.ID_PESSOA "
				+ " WHERE 1=1"
				+ " AND ppg.ID_PROGRAMA = :idPrograma"
				 +" AND md.id_minter_dinter = :idMinterDinter"
				+ " ORDER BY peDi.NM_PESSOA ";

	
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idMinterDinter", idMinterDinter);
		
		List<DiscenteParticipantePCIDTO> discentesParticipantes = new ArrayList<DiscenteParticipantePCIDTO>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			DiscenteParticipantePCIDTO discenteParticipante = new DiscenteParticipantePCIDTO();
			discenteParticipante.setNomeDiscente((String)obj[i++]);
			discenteParticipante.setCpfDiscente(parseString(obj[i++]));
			discenteParticipante.setIdDiscente(parseLong(obj[i++]));
			discenteParticipante.setOrientador((String)obj[i++]);
			discenteParticipante.setNivel((String)obj[i++]);
			discenteParticipante.setSituacao((String)obj[i++]);
		
			discentesParticipantes.add(discenteParticipante);
		}
		
		return discentesParticipantes;
				
		
	}
	
	public List<ProjetoPesquisaPCIDTO> findProjetoPesquisaDiscentesPorProjeto(List<Long> idsDiscentes) {
		
		String sql = "SELECT DISTINCT " 
				+ "  projPesq.NM_PROJETO , "
				+ "  linhaPesq.NM_LINHA_PESQUISA ,  "
				+ "  areaConcPpg.NM_AREA_CONCENTRACAO_PROGRAMA AS NM_AREA_CONCENTRACAO, "
				+ "  natProjPesq.NM_NATUREZA_PROJETO AS NATUREZA_PROJETO,  "
				
				+ "  tpSitProjPesq.NM_TIPO_SITUACAO_PROJETO AS SITUACAO_ATUAL "
				+ "  FROM PPG_GESTAO.MINTER_DINTER md "
				+ "  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes ON ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO  "
				+ "  JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = ppgIes.ID_PROGRAMA  "
				+ "  JOIN PPG_ONLINE.DISCENTE di ON di.ID_MINTER_DINTER = md.ID_MINTER_DINTER  "
				+ "  JOIN CORPORATIVO.GRAU_ACADEMICO grauDi ON grauDi.ID_GRAU_ACADEMICO = di.ID_GRAU_ACADEMICO  "
			
				+ "  JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO sitDi ON sitDi.ID_DISCENTE_SITUACAO_CURSO = di.ID_DISCENTE_SIT_CURSO_ATUAL  "
				+ "  JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSitDi ON tpSitDi.ID_TP_DISCENTE_SITUACAO = sitDi.ID_TP_DISCENTE_SITUACAO  "

				+ "  JOIN PPG_ONLINE.DISCENTE_IES diIes ON diIes.ID_DISCENTE_IES = di.ID_DISCENTE_IES_ATUAL  "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDi ON relDi.ID_RELACIONAMENTO = diIes.ID_RELACIONAMENTO  "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA ppDi ON ppDi.ID_PAPEL_PESSOA = relDi.ID_SUB_PAPEL "
				+ "  JOIN CORPORATIVO.PESSOA peDi ON peDi.ID_PESSOA = ppDi.ID_PESSOA "

				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relMembroDi ON relMembroDi.ID_RELACIONAMENTO = diIes.ID_RELACIONAMENTO  "
				+ "  JOIN PPG_ONLINE.MEMBRO_PROJETO mp ON mp.ID_RELACIONAMENTO = relMembroDi.ID_RELACIONAMENTO   "
				+ "  JOIN PPG_ONLINE.PROJETO_PESQUISA projPesq ON projPesq.ID_PROJETO_PESQUISA = mp.ID_PROJETO_PESQUISA  "
				+ "  JOIN PPG_ONLINE.NATUREZA_PROJETO natProjPesq ON natProjPesq.ID_NATUREZA_PROJETO = projPesq.ID_NATUREZA_PROJETO    "
				+ "  JOIN PPG_ONLINE.PROJETO_PESQUISA_SITUACAO sitProjPesq ON sitProjPesq.ID_PROJETO_PESQUISA_SITUACAO = projPesq.ID_PROJETO_PESQUISA_SITUACAO    "
				+ "  JOIN PPG_ONLINE.TIPO_SITUACAO_PROJETO tpSitProjPesq ON tpSitProjPesq.ID_TIPO_SITUACAO_PROJETO = sitProjPesq.ID_TIPO_SITUACAO_PROJETO   "
				
				+ "  JOIN PPG_ONLINE.PROJETO_LINHA_PESQUISA projLinhaPesq ON projLinhaPesq.ID_PROJETO_PESQUISA = projPesq.ID_PROJETO_PESQUISA   "
				+ "  JOIN PPG_ONLINE.LINHA_PESQUISA linhaPesq ON linhaPesq.ID_LINHA_PESQUISA = projLinhaPesq.ID_LINHA_PESQUISA  "
				+ "  JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA areaConcPpg ON areaConcPpg.ID_AREA_CONCENTRACAO_PROGRAMA = linhaPesq.ID_AREA_CONCENTRACAO_PROGRAMA  "
				+ "  WHERE " + SQLUtil.gerarStringIn("di.id_discente", idsDiscentes)
				+ "  ORDER BY projPesq.NM_PROJETO  ";
		

		Query q = getEntityManager().createNativeQuery(sql);
		
		List<ProjetoPesquisaPCIDTO> projetosPesquisa = new ArrayList<ProjetoPesquisaPCIDTO>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			ProjetoPesquisaPCIDTO projetoPesquisa = new ProjetoPesquisaPCIDTO();
			projetoPesquisa.setNomeDoProjeto((String)obj[i++]);
			projetoPesquisa.setLinhaPesquisa((String)obj[i++]);
			projetoPesquisa.setAreaConcentracao((String)obj[i++]);
			projetoPesquisa.setNaturezaProjeto((String)obj[i++]);
			projetoPesquisa.setSituacaoAno((String)obj[i++]);
			
			projetosPesquisa.add(projetoPesquisa);
			
		}	
		
		return projetosPesquisa;
		
	}
	
	public List<TrabalhoConclusaoDiscentePCIDTO> findTrabalhoConclusaoDiscentesPorProjeto(List<Long> idsDiscentes) {
		String sql = "SELECT DISTINCT " 
				+ "  pdTcc.NM_PRODUCAO AS TITULO_TCC,"
				+ "  peDi.NM_PESSOA AS AUTOR, "
				+ "  tpTcc.NM_TP_SUBTP_PRODUCAO AS TIPO_TCC, "
				+ "  pdTcc.DT_PRODUCAO as DATA_DEFESA "
				+ "  FROM PPG_GESTAO.MINTER_DINTER md "
				+ "  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes ON ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO  "
				+ "  JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = ppgIes.ID_PROGRAMA  "
				+ "  JOIN PPG_ONLINE.DISCENTE di ON di.ID_MINTER_DINTER = md.ID_MINTER_DINTER  "
				+ "  JOIN CORPORATIVO.GRAU_ACADEMICO grauDi ON grauDi.ID_GRAU_ACADEMICO = di.ID_GRAU_ACADEMICO  "
				+ "  JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO sitDi ON sitDi.ID_DISCENTE_SITUACAO_CURSO = di.ID_DISCENTE_SIT_CURSO_ATUAL  "
				+ "  JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSitDi ON tpSitDi.ID_TP_DISCENTE_SITUACAO = sitDi.ID_TP_DISCENTE_SITUACAO  "
				+ "  JOIN PPG_ONLINE.DISCENTE_IES diIes ON diIes.ID_DISCENTE_IES = di.ID_DISCENTE_IES_ATUAL  "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDi ON relDi.ID_RELACIONAMENTO = diIes.ID_RELACIONAMENTO  "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA ppDi ON ppDi.ID_PAPEL_PESSOA = relDi.ID_SUB_PAPEL "
				+ "  JOIN CORPORATIVO.PESSOA peDi ON peDi.ID_PESSOA = ppDi.ID_PESSOA "
				+ "  JOIN PPG_ONLINE.AUTOR autorTcc ON autorTcc.ID_REL_AUTOR = diIes.ID_RELACIONAMENTO  "
				+ "  JOIN PPG_ONLINE.TRABALHO_CONCLUSAO tcc ON tcc.ID_TRABALHO_CONCLUSAO = autorTcc.ID_PRODUCAO_INTELECTUAL  "
				+ "  JOIN PPG_ONLINE.PRODUCAO pdTcc ON pdTcc.ID_PRODUCAO_INTELECTUAL = autorTcc.ID_PRODUCAO_INTELECTUAL  "
				+ "  JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO tpTcc ON tpTcc.ID_TP_SUBTP_PRODUCAO = pdTcc.ID_TP_SUBTP_PRODUCAO "
				+ "  JOIN PPG_ONLINE.TRABALHO_CONCLUSAO_ORIENTACAO tccOri ON tccOri.ID_TRABALHO_CONCLUSAO = tcc.ID_TRABALHO_CONCLUSAO   "
				+ "  JOIN PPG_ONLINE.ORIENTACAO orientacao ON orientacao.ID_DISCENTE = di.ID_DISCENTE AND orientacao.ID_ORIENTACAO = tccOri.ID_ORIENTACAO AND orientacao.DH_EXCLUSAO IS NULL "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relOri ON relOri.ID_RELACIONAMENTO  = orientacao.ID_REL_ORIENTADOR  "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA ppOri ON ppOri.ID_PAPEL_PESSOA = relOri.ID_SUB_PAPEL   "
				+ "  JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpPpOri ON tpPpOri.ID_TIPO_PAPEL = ppOri.ID_TIPO_PAPEL   "
				+ "  JOIN CORPORATIVO.PESSOA peOri ON peOri.ID_PESSOA  = ppOri.ID_PESSOA   "
				+ " WHERE md.dt_inicio IS NOT NULL "
				+ "   AND "  + SQLUtil.gerarStringIn("di.id_discente", idsDiscentes);
				
		sql += "  ORDER BY peDi.NM_PESSOA ";

		Query q = getEntityManager().createNativeQuery(sql);
		
		List<TrabalhoConclusaoDiscentePCIDTO> projetosPesquisa = new ArrayList<TrabalhoConclusaoDiscentePCIDTO>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			TrabalhoConclusaoDiscentePCIDTO trabalho = new TrabalhoConclusaoDiscentePCIDTO();
			trabalho.setTitulo((String)obj[i++]);
			trabalho.setAutor((String)obj[i++]);
			trabalho.setTipoTrabalhoConclusao((String)obj[i++]);
			Date dataDefesa = (Date)obj[i++];
			trabalho.setDataDefesa(CalendarUtil.formatDate(dataDefesa));
			projetosPesquisa.add(trabalho);

		}
		
		return projetosPesquisa;
				
				
	}
	
	public List<ProducaoIntelectualDiscentePCIDTO> findProducoesIntelectuaisDiscentesPorProjeto(List<Long> idsDiscentes) {
		
		String sql = "SELECT DISTINCT" 
				+ "       pd.NM_PRODUCAO AS TITULO, "
				+ "       peDi.NM_PESSOA AS NM_DISCENTE,  "
				+ "       tpPd.NM_TP_PRODUCAO AS TIPO_PRODUCAO,        "
				+ "       tpSubTpPd.NM_TP_SUBTP_PRODUCAO AS SUB_TIPO_PRODUCAO, "
				+ "       EXTRACT(YEAR FROM pd.DT_PRODUCAO) ANO_PRODUCAO "
				+ "  FROM PPG_GESTAO.MINTER_DINTER md "
				+ "  JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO ppgIes ON ppgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO  "
				+ "  JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = ppgIes.ID_PROGRAMA  "
				+ "  JOIN PPG_ONLINE.DISCENTE di ON di.ID_MINTER_DINTER = md.ID_MINTER_DINTER  "
				+ "  JOIN CORPORATIVO.GRAU_ACADEMICO grauDi ON grauDi.ID_GRAU_ACADEMICO = di.ID_GRAU_ACADEMICO  "
				+ "  JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO sitDi ON sitDi.ID_DISCENTE_SITUACAO_CURSO = di.ID_DISCENTE_SIT_CURSO_ATUAL  "
				+ "  JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSitDi ON tpSitDi.ID_TP_DISCENTE_SITUACAO = sitDi.ID_TP_DISCENTE_SITUACAO  "
				+ "  JOIN PPG_ONLINE.DISCENTE_IES diIes ON diIes.ID_DISCENTE_IES = di.ID_DISCENTE_IES_ATUAL  "
				+ "  JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relDi ON relDi.ID_RELACIONAMENTO = diIes.ID_RELACIONAMENTO  "
				+ "  JOIN CORPORATIVO.PAPEL_PESSOA ppDi ON ppDi.ID_PAPEL_PESSOA = relDi.ID_SUB_PAPEL "
				+ "  JOIN CORPORATIVO.PESSOA peDi ON peDi.ID_PESSOA = ppDi.ID_PESSOA "
				+ "  JOIN PPG_ONLINE.AUTOR autorPd ON autorPd.ID_REL_AUTOR = diIes.ID_RELACIONAMENTO  "
				+ "  JOIN PPG_ONLINE.PRODUCAO pd ON pd.ID_PRODUCAO_INTELECTUAL = autorPd.ID_PRODUCAO_INTELECTUAL AND pd.ID_TP_PRODUCAO <> 4 "
				+ "  JOIN PPG_ONLINE.TP_PRODUCAO tpPd ON tpPd.ID_TP_PRODUCAO = pd.ID_TP_PRODUCAO "
				+ "  JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO tpSubTpPd ON tpSubTpPd.ID_TP_SUBTP_PRODUCAO = pd.ID_TP_SUBTP_PRODUCAO   "
				+ " WHERE md.dt_inicio IS NOT NULL "
				+ "   AND " + SQLUtil.gerarStringIn("di.id_discente", idsDiscentes);
		
		sql += "  ORDER BY pd.NM_PRODUCAO";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<ProducaoIntelectualDiscentePCIDTO> producoesIntelectuais = new ArrayList<ProducaoIntelectualDiscentePCIDTO>();
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			ProducaoIntelectualDiscentePCIDTO producao = new ProducaoIntelectualDiscentePCIDTO();
			producao.setTitulo((String)obj[i++]);
			producao.setDiscente((String)obj[i++]);
			producao.setTipoProducao((String)obj[i++]);
			producao.setSubTipoProducao((String)obj[i++]);
			BigDecimal anoPublicacao = (BigDecimal)obj[i++];
			producao.setAnoPublicacao(String.valueOf(anoPublicacao));
			producoesIntelectuais.add(producao);
			
		}

		
		return producoesIntelectuais;
	}
	
}
