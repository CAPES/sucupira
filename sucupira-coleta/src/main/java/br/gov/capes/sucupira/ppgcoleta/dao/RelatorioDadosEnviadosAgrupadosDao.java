package br.gov.capes.sucupira.ppgcoleta.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.RelatorioDadosEnviadosDto;

/**
 * Responsável por conter as consultas utilizadas no caso de uso 'Relatório de dados enviados Agrupados'
 * @author taekob
 *
 */
public class RelatorioDadosEnviadosAgrupadosDao extends GenericDao {

	public List<InstituicaoEnsino> findInstituicaoEnsinoVinculadaPrograma(long idCalendario, long idIes, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String sql = " SELECT DISTINCT ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA," +
					 " 		  contatoProReitor.ID_TELEFONE, contatoProReitor.CD_AREA, contatoProReitor.NR_TELEFONE, contatoProReitor.DS_RAMAL, " +
					 "		  contatoProReitor.ID_CORREIO_ELETRONICO, contatoProReitor.DS_CORREIO_ELETRONICO " +
					 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO" +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL" +
					 "  JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
				 	 "		FROM CURSO.CURSO_PPG curso" +
				 	 "		GROUP BY curso.ID_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 "	LEFT JOIN (" +
					 "		SELECT superPapel.ID_PESSOA AS ID_IES, tel.ID_TELEFONE, tel.CD_AREA, tel.NR_TELEFONE, tel.DS_RAMAL, " +
					 "			   email.ID_CORREIO_ELETRONICO, email.DS_CORREIO_ELETRONICO" +
					 "		FROM CORPORATIVO.RELACIONAMENTO_PESSOA proReitor" +
					 "			JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA ocorrencia ON ocorrencia.ID_RELACIONAMENTO = proReitor.ID_RELACIONAMENTO" +
					 "			JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = proReitor.ID_SUB_PAPEL" +
					 "			JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEl_PESSOA = proReitor.ID_SUPER_PAPEL" +
					 "			LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = subPapel.ID_PESSOA " +
					 "				AND email.ID_FINALIDADE_ENDERECO = :contato " +
					 "				AND email.IN_PRINCIPAL_FINALIDADE = :finalidade " +
					 "			LEFT JOIN CORPORATIVO.TELEFONE tel ON tel.ID_PESSOA = subPapel.ID_PESSOA " +
					 "				AND tel.ID_FINALIDADE_ENDERECO = :contato " +
					 "				AND tel.IN_PRINCIPAL_FINALIDADE = :finalidade " +
					 "				AND tel.CS_TIPO_FISICO = :fixo" +
					 "		WHERE proReitor.ID_TIPO_RELACIONAMENTO = :tpProReitor" +
					 "			AND (ocorrencia.DT_FIM_RELACIONAMENTO >= :hoje OR ocorrencia.DT_FIM_RELACIONAMENTO IS NULL)" +
					 "	) contatoProReitor ON contatoProReitor.ID_IES = pessoaIes.ID_PESSOA " +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal" +
					 "	AND clientela.ID_CALENDARIO_EVENTO = :idCalendario";
		
		if (isNotEmpty(idIes))
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :idIes ";

		if (isNotEmpty(idArea))
			sql += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sql += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " ORDER BY pessoaIes.NM_PESSOA";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
		q.setParameter("finalidade", new Character('S'));
		q.setParameter("fixo", new Character('F'));
		q.setParameter("tpProReitor", TipoRelacionamentoPessoa.TIPO_PRO_REITOR);
		q.setParameter("hoje", new Date(),TemporalType.TIMESTAMP);
		
		if (ValidatorUtil.isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		List<InstituicaoEnsino> resultado = new ArrayList<InstituicaoEnsino>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(parseLong(obj[i++]));
			ies.setSgInstituicaoEnsino(parseString(obj[i++]));
			ies.setNmPessoa(parseString(obj[i++]));
			
			ies.setTelefone(new Telefone());
			ies.getTelefone().setId(parseLong(obj[i++]));
			ies.getTelefone().setCdArea(parseString(obj[i++]));
			ies.getTelefone().setNrTelefone(parseString(obj[i++]));
			ies.getTelefone().setDsRamal(parseString(obj[i++]));
			
			ies.setCorreioEletronico(new CorreioEletronico());
			ies.getCorreioEletronico().setId(parseLong(obj[i++]));
			ies.getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
			
			if (!resultado.contains(ies))
				resultado.add(ies);
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de programas esperados na coleta de dados agrupados por instituição de ensino
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<InstituicaoEnsino, Integer> qntProgramasEsperadosIes(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		
		String sql = " SELECT programaIes.ID_INSTITUICAO_ENSINO, COUNT(DISTINCT clientela.ID_PROGRAMA) " +
					 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL" +
					 "  JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
				 	 "		FROM CURSO.CURSO_PPG curso" +
				 	 "		GROUP BY curso.ID_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 " WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario" +
					 "	AND programaIes.IN_IES_PRINCIPAL = :principal ";
					 
		if (isNotEmpty(idIes))
			sql += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sql += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sql += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " GROUP BY programaIes.ID_INSTITUICAO_ENSINO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<InstituicaoEnsino, Integer> resultado = new HashMap<InstituicaoEnsino, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[0]));
			resultado.put(ies, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de programas esperados na coleta de dados agrupados por área de avaliação
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<AreaAvaliacao, Integer> qntProgramasEsperadosArea(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		
		String sql = " SELECT areaConhecimento.ID_AREA_AVALIACAO, COUNT(DISTINCT clientela.ID_PROGRAMA) " +
					 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL" +
					 "  JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
				 	 "		FROM CURSO.CURSO_PPG curso" +
				 	 "		GROUP BY curso.ID_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 " WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario" +
					 "	AND programaIes.IN_IES_PRINCIPAL = :principal ";
					 
		if (isNotEmpty(idIes))
			sql += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sql += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sql += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " GROUP BY areaConhecimento.ID_AREA_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<AreaAvaliacao, Integer> resultado = new HashMap<AreaAvaliacao, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[0]));
			resultado.put(area, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Busca os programas esperados na coleta de dados
	 * @param idClientelaDetalhe
	 * @param paginacao
	 * @return
	 */
	public List<RelatorioDadosEnviadosDto> findProgramasEsperados(long idCalendario, long idIes, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal, PaginacaoListagem paginacao){
		
		String projecao = " SELECT DISTINCT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA, " +
					 	  "		   modalidade.NM_PROGRAMA_MODALIDADE, areaAvaliacao.NM_AREA_AVALIACAO, pessoaIes.NM_PESSOA," +
					 	  "		   ies.SG_INSTITUICAO_ENSINO, tpSituacao.NM_TIPO_SITUACAO, emailPrograma.DS_CORREIO_ELETRONICO," +
					 	  "		   inicioPrograma.DATA_INICIO ";
		String relacao = " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientelaPrograma " +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientelaPrograma.ID_PROGRAMA " +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 	 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA" +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 	 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 	 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 	 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 	 "	JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacao ON areaAvaliacao.ID_AREA_AVALIACAO = areaConhecimento.ID_AREA_AVALIACAO " +
					 	 "  JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
					 	 "		FROM CURSO.CURSO_PPG curso" +
					 	 "		GROUP BY curso.ID_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 	 "	LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO emailPrograma ON emailPrograma.ID_CORREIO_ELETRONICO = programaIes.ID_CORREIO_ELETRONICO ";
		String condicao = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 	 "	  AND clientelaPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";
		
		String ordem = " ORDER BY programa.NM_PROGRAMA ";
		
		if (isNotEmpty(idIes))
			condicao += "	AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idArea))
			condicao += "	AND areaAvaliacao.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			condicao += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			condicao += "	AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			condicao += "	AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		Query q = getEntityManager().createNativeQuery(projecao + relacao + condicao + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idCalendario", idCalendario);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ relacao + condicao);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("idCalendario", idCalendario);
			
			if (isNotEmpty(idIes))
				qCount.setParameter("idIes", idIes);
			
			if (isNotEmpty(idArea))
				qCount.setParameter("idArea", idArea);
			
			if (isNotEmpty(idSituacao))
				qCount.setParameter("idSituacao",idSituacao);
			
			if (isNotEmpty(dataInicial))
				qCount.setParameter("dataInicial",dataInicial);
			
			if (isNotEmpty(dataFinal))
				qCount.setParameter("dataFinal",dataFinal);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<RelatorioDadosEnviadosDto> resultado = new ArrayList<RelatorioDadosEnviadosDto>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			RelatorioDadosEnviadosDto p = new RelatorioDadosEnviadosDto();
			p.setIdPrograma(parseLong(obj[i++]));
			p.setCodigoPrograma(parseString(obj[i++]));
			p.setNomePrograma(parseString(obj[i++]));
			p.setNomeModalidade(parseString(obj[i++]));
			p.setNomeAreaAvaliacao(parseString(obj[i++]));
			p.setNomeInstituicao(parseString(obj[i++]));
			p.setSiglaInstituicao(parseString(obj[i++]));
			p.setSituacao(parseString(obj[i++]));
			p.setEmailPrograma(parseString(obj[i++]));
			p.setDataInicio(parseDate(obj[i++]));
			
			resultado.add(p);
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados realizados agrupados por instituição de ensino
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<InstituicaoEnsino, Integer> qntEnviosRealizadosIes(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String sql = " SELECT addProgramaIes.ID_IES, COUNT(addPrograma.ID_ADD_FOTO_PROGRAMA) " +
				 	 " FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma " +
				 	 "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
				 	 "	JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
				 	 "		FROM PPG_COLETA.ADD_CURSO curso " +
				 	 "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
					 " WHERE addProgramaIes.IN_PRINCIPAL_PROGRAMA_IES = :principal " +
					 "	AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";
		
		if (isNotEmpty(idIes))
			sql += " AND addProgramaIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sql += " AND addPrograma.ID_AREA_AVALIACAO = :idArea";
		
		if (isNotEmpty(idSituacao))
			sql += " AND addPrograma.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " GROUP BY addProgramaIes.ID_IES ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<InstituicaoEnsino, Integer> resultado = new HashMap<InstituicaoEnsino, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[0]));
			resultado.put(ies, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados realizados agrupados por área de avaliação
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<AreaAvaliacao, Integer> qntEnviosRealizadosArea(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String sql = " SELECT addPrograma.ID_AREA_AVALIACAO, COUNT(addPrograma.ID_ADD_FOTO_PROGRAMA) " +
				 	 " FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma " +
				 	 "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
				 	 "	JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
				 	 "		FROM PPG_COLETA.ADD_CURSO curso " +
				 	 "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
					 " WHERE addProgramaIes.IN_PRINCIPAL_PROGRAMA_IES = :principal " +
					 "	AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";
		
		if (isNotEmpty(idIes))
			sql += " AND addProgramaIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sql += " AND addPrograma.ID_AREA_AVALIACAO = :idArea";
		
		if (isNotEmpty(idSituacao))
			sql += " AND addPrograma.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " GROUP BY addPrograma.ID_AREA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<AreaAvaliacao, Integer> resultado = new HashMap<AreaAvaliacao, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[0]));
			resultado.put(area, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Busca os envios realizados pelos programas na clientela
	 * @param idClientelaDetalhe
	 * @return
	 */
	public List<RelatorioDadosEnviadosDto> findEnviosRealizados(long idCalendario, long ies, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal, PaginacaoListagem paginacao){
		
		String projecao = " SELECT DISTINCT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA, " +
					 	  "		   modalidade.NM_PROGRAMA_MODALIDADE, areaAvaliacao.NM_AREA_AVALIACAO, pessoaIes.NM_PESSOA," +
					 	  "		   ies.SG_INSTITUICAO_ENSINO, tpSituacao.NM_TIPO_SITUACAO, emailPrograma.DS_CORREIO_ELETRONICO," +
					 	  "		   inicioPrograma.DATA_INICIO ";
		String relacao = " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientelaPrograma " +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientelaPrograma.ID_PROGRAMA " +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 	 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA" +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 	 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 	 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 	 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 	 "	JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacao ON areaAvaliacao.ID_AREA_AVALIACAO = areaConhecimento.ID_AREA_AVALIACAO " +
					 	 "  JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
					 	 "		FROM CURSO.CURSO_PPG curso" +
					 	 "		GROUP BY curso.ID_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 	 "	LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO emailPrograma ON emailPrograma.ID_CORREIO_ELETRONICO = programaIes.ID_CORREIO_ELETRONICO ";
		String condicao = " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 	 "	  AND clientelaPrograma.ID_CALENDARIO_EVENTO = :idCalendario " +
					 	 "	  AND EXISTS(SELECT 1 FROM PPG_COLETA.ADD_FOTO_PROGRAMA foto " +
					 	 "				 WHERE foto.ID_CALENDARIO_EVENTO = :idCalendario " +
					 	 "					AND foto.ID_PROGRAMA = programa.ID_PROGRAMA )";
		
		String ordem = " ORDER BY programa.NM_PROGRAMA ";
		
		if (isNotEmpty(ies))
			condicao += "	AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idArea))
			condicao += "	AND areaAvaliacao.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			condicao += "	AND tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			condicao += "	AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			condicao += "	AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		Query q = getEntityManager().createNativeQuery(projecao + relacao + condicao + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idCalendario", idCalendario);
		
		if (isNotEmpty(ies))
			q.setParameter("idIes", ies);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ relacao + condicao);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("idCalendario", idCalendario);
			
			if (isNotEmpty(ies))
				qCount.setParameter("idIes", ies);
			
			if (isNotEmpty(idArea))
				qCount.setParameter("idArea", idArea);
			
			if (isNotEmpty(idSituacao))
				qCount.setParameter("idSituacao",idSituacao);
			
			if (isNotEmpty(dataInicial))
				qCount.setParameter("dataInicial",dataInicial);
			
			if (isNotEmpty(dataFinal))
				qCount.setParameter("dataFinal",dataFinal);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<RelatorioDadosEnviadosDto> resultado = new ArrayList<RelatorioDadosEnviadosDto>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			RelatorioDadosEnviadosDto p = new RelatorioDadosEnviadosDto();
			p.setIdPrograma(parseLong(obj[i++]));
			p.setCodigoPrograma(parseString(obj[i++]));
			p.setNomePrograma(parseString(obj[i++]));
			p.setNomeModalidade(parseString(obj[i++]));
			p.setNomeAreaAvaliacao(parseString(obj[i++]));
			p.setNomeInstituicao(parseString(obj[i++]));
			p.setSiglaInstituicao(parseString(obj[i++]));
			p.setSituacao(parseString(obj[i++]));
			p.setEmailPrograma(parseString(obj[i++]));
			p.setDataInicio(parseDate(obj[i++]));
			
			resultado.add(p);
		}
		
		return resultado;
	}
	
	public Map<Long,Map<Long,Integer>> qntEnviosRealizadosPorClientela(long idCalendario, long ies, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String projecao = " SELECT addPrograma.ID_PROGRAMA, addPrograma.ID_CLIENTELA_DETALHE_PERIODO, COUNT(DISTINCT addPrograma.ID_ADD_FOTO_PROGRAMA)";
		String relacao = " FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma " +
					 	 "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
					 	 "	JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
					 	 "		FROM PPG_COLETA.ADD_CURSO curso " +
					 	 "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" ;
		String condicao = " WHERE addProgramaIes.IN_PRINCIPAL_PROGRAMA_IES = :principal " +
					 	  "		AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";
		String agrupamento = " GROUP BY addPrograma.ID_PROGRAMA, addPrograma.ID_CLIENTELA_DETALHE_PERIODO";
		
		if (isNotEmpty(ies))
			condicao += " AND addProgramaIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idArea))
			condicao += " AND addPrograma.ID_AREA_AVALIACAO = :idArea";
		
		if (isNotEmpty(idSituacao))
			condicao += " AND addPrograma.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			condicao += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			condicao += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		Query q = getEntityManager().createNativeQuery(projecao + relacao + condicao + agrupamento);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idCalendario", idCalendario);
		
		if (isNotEmpty(ies))
			q.setParameter("idIes", ies);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<Long,Map<Long,Integer>> resultado = new HashMap<Long,Map<Long,Integer>>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			long idPrograma = parseLong(obj[0]);
			long idClientela = parseLong(obj[1]);
			int qnt = parseInteger(obj[2]);
			
			if (!resultado.containsKey(idPrograma))
				resultado.put(idPrograma, new HashMap<Long,Integer>());
			
			if (!resultado.get(idPrograma).containsKey(idClientela))
				resultado.get(idPrograma).put(idClientela, qnt);
			
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados recebidos (ultimo envio homologado pela pro-reitoria) agrupados por instituição de ensino
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<InstituicaoEnsino, Integer> qntEnviosRecebidosIes(long idCalendario, long idIes, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal){
		
		String sql = " SELECT addProgramaIes.ID_IES, COUNT(addPrograma.ID_PROGRAMA) " +
				 	 " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				 	 "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
				 	 "	JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
				 	 "		FROM PPG_COLETA.ADD_CURSO curso " +
				 	 "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
					 " WHERE addProgramaIes.IN_PRINCIPAL_PROGRAMA_IES = :principal " +
					 "	AND addPrograma.TP_SITUACAO = :homologada " +
					 "	AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";
		
		if (isNotEmpty(idIes))
			sql += " AND addProgramaIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idArea))
			sql += " AND addPrograma.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sql += " AND addPrograma.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " GROUP BY addProgramaIes.ID_IES";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<InstituicaoEnsino, Integer> resultado = new HashMap<InstituicaoEnsino, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[0]));
			resultado.put(ies, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados recebidos (ultimo envio homologado pela pro-reitoria) agrupados por área de avaliação
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<AreaAvaliacao, Integer> qntEnviosRecebidosArea(long idCalendario, long idIes, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String sql = " SELECT addPrograma.ID_AREA_AVALIACAO, COUNT(addPrograma.ID_PROGRAMA) " +
				 	 " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
				 	 "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
				 	 "	JOIN (" +
				 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
				 	 "		FROM PPG_COLETA.ADD_CURSO curso " +
				 	 "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
				 	 "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA" +
					 " WHERE addProgramaIes.IN_PRINCIPAL_PROGRAMA_IES = :principal " +
					 "	AND addPrograma.TP_SITUACAO = :homologada " +
					 "	AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario ";
		
		if (isNotEmpty(idIes))
			sql += " AND addProgramaIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idArea))
			sql += " AND addPrograma.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sql += " AND addPrograma.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			sql += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sql += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sql += " GROUP BY addPrograma.ID_AREA_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<AreaAvaliacao, Integer> resultado = new HashMap<AreaAvaliacao, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[0]));
			resultado.put(area, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Busca os envios dos programas recebidos (ultimo envio homologado pela pro-reitoria)
	 * @param idClientelaDetalhe
	 * @return
	 */
	public List<RelatorioDadosEnviadosDto> findEnviosRecebidos(long idCalendario, long ies, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal, PaginacaoListagem paginacao){
		
		String projecao = " SELECT addPrograma.ID_PROGRAMA, addPrograma.CD_PROGRAMA, addPrograma.NM_PROGRAMA, addPrograma.NM_MODALIDADE, " +
					 	  "		  addPrograma.NM_AREA_AVALIACAO, addProgramaIes.NM_IES, addProgramaIes.SG_IES, addPrograma.DS_SITUACAO_PROGRAMA, " +
					 	  "		  addProgramaIes.DS_EMAIL_PROGRAMA_IES, inicioPrograma.DATA_INICIO ";
		String relacao = " FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT addPrograma " +
					 	 "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addProgramaIes ON addProgramaIes.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA " +
					 	 "	JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
					 	 "		FROM PPG_COLETA.ADD_CURSO curso " +
					 	 "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addPrograma.ID_ADD_FOTO_PROGRAMA ";
		String condicao = " WHERE addProgramaIes.IN_PRINCIPAL_PROGRAMA_IES = :principal " +
					 	  "		AND addPrograma.ID_CALENDARIO_EVENTO = :idCalendario " +
					 	  "		AND addPrograma.TP_SITUACAO = :homologada ";
		String ordem = " ORDER BY addPrograma.NM_PROGRAMA ";
		
		if (isNotEmpty(ies))
			condicao += " AND addProgramaIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idArea))
			condicao += " AND addPrograma.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			condicao += " AND addPrograma.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			condicao += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			condicao += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		Query q = getEntityManager().createNativeQuery(projecao + relacao + condicao + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (isNotEmpty(ies))
			q.setParameter("idIes", ies);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(addPrograma.ID_ADD_FOTO_PROGRAMA) "+ relacao + condicao);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("idCalendario", idCalendario);
			qCount.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			
			if (isNotEmpty(ies))
				qCount.setParameter("idIes", ies);
			
			if (isNotEmpty(idArea))
				qCount.setParameter("idArea", idArea);
			
			if (isNotEmpty(idSituacao))
				qCount.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
			
			if (isNotEmpty(dataInicial))
				qCount.setParameter("dataInicial",dataInicial);
			
			if (isNotEmpty(dataFinal))
				qCount.setParameter("dataFinal",dataFinal);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<RelatorioDadosEnviadosDto> resultado = new ArrayList<RelatorioDadosEnviadosDto>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			RelatorioDadosEnviadosDto p = new RelatorioDadosEnviadosDto();
			p.setIdPrograma(parseLong(obj[i++]));
			p.setCodigoPrograma(parseString(obj[i++]));
			p.setNomePrograma(parseString(obj[i++]));
			p.setNomeModalidade(parseString(obj[i++]));
			p.setNomeAreaAvaliacao(parseString(obj[i++]));
			p.setNomeInstituicao(parseString(obj[i++]));
			p.setSiglaInstituicao(parseString(obj[i++]));
			p.setSituacao(parseString(obj[i++]));
			p.setEmailPrograma(parseString(obj[i++]));
			p.setDataInicio(parseDate(obj[i++]));
			
			resultado.add(p);
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados com cancelamento agrupados por instituição de ensino 
	 * (envio com erro de processamento ou retornado/recusado pelo Pró-Reitor)
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<InstituicaoEnsino, Integer> qntEnviosCanceladosIes(long idCalendario, long idIes, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String sqlColeta = " SELECT addIes.ID_IES AS ID_IES, COUNT(DISTINCT addFoto.ID_PROGRAMA) AS COUNT_ITENS" +
						   " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela" +
						   "	JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addFoto ON addFoto.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						   "		AND addFoto.ID_CLIENTELA_PROGRAMA = clientela.ID_CLIENTELA_PROGRAMA" +
						   "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA = addFoto.ID_ADD_FOTO_PROGRAMA" +
						   "		AND addIes.IN_PRINCIPAL_PROGRAMA_IES = :principal" +
						   "	JOIN (" +
						   "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
						   "		FROM PPG_COLETA.ADD_CURSO curso " +
						   "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
						   "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addFoto.ID_ADD_FOTO_PROGRAMA " +
						   " WHERE addFoto.TP_SITUACAO IN (:retornado,:recusado)" +
						   "	AND clientela.ID_CALENDARIO_EVENTO = :idCalendario" +
						   "	AND addFoto.ID_PROGRAMA NOT IN (" +
						   "		SELECT fila.ID_PROGRAMA " +
						   "		FROM (" +
						   "				SELECT fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO, MAX(fila.DH_ULTIMA_ALTERACAO) AS DH_FILA" +
						   "				FROM PPG_COLETA.FILA_PROCESSAMENTO fila" +
						   "					JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_PROGRAMA = fila.ID_CLIENTELA_PROGRAMA" +
						   "				WHERE fila.SITUACAO = :erroProcessamento" +
						   "				GROUP BY fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO" +
						   "			) fila " +
						   "		WHERE fila.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "			AND fila.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						   "			AND fila.DH_FILA > addFoto.DH_SITUACAO" +
						   "	)";
		
		if (isNotEmpty(idIes))
			sqlColeta += " AND addIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idArea))
			sqlColeta += " AND addFoto.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sqlColeta += " AND addFoto.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			sqlColeta += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sqlColeta += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sqlColeta += " GROUP BY addIes.ID_IES ";
		
		String sqlFila = " SELECT programaIes.ID_INSTITUICAO_ENSINO AS ID_IES, COUNT(DISTINCT fila.ID_PROGRAMA) AS COUNT_ITENS" +
						 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela" +
						 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "		AND programaIes.IN_IES_PRINCIPAL = :principal " +
						 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
						 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL" +
						 "  JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
					 	 "		FROM CURSO.CURSO_PPG curso" +
					 	 "		GROUP BY curso.ID_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
						 "	JOIN (" +
						 "		SELECT fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO, MAX(fila.DH_ULTIMA_ALTERACAO) AS DH_FILA" +
						 "		FROM PPG_COLETA.FILA_PROCESSAMENTO fila" +
						 "			JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_PROGRAMA = fila.ID_CLIENTELA_PROGRAMA" +
						 "		WHERE fila.SITUACAO = :erroProcessamento" +
						 "		GROUP BY fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO" +
						 "	) fila ON fila.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "		AND fila.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 " WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario " +
						 "	AND fila.ID_PROGRAMA NOT IN (" +
						 "		SELECT addFoto.ID_PROGRAMA" +
						 "		FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addFoto " +
						 "		WHERE addFoto.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "			AND addFoto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 "			AND addFoto.DH_SITUACAO > fila.DH_FILA" +
						 "	)" ;
		
		if (isNotEmpty(idIes))
			sqlFila += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idArea))
			sqlFila += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sqlFila += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sqlFila += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sqlFila += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sqlFila += " GROUP BY programaIes.ID_INSTITUICAO_ENSINO ";
		
		Query q = getEntityManager().createNativeQuery(sqlColeta + " UNION ALL " + sqlFila);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("retornado", ETipoSituacaoAddPrograma.RETORNADA.getId());
		q.setParameter("recusado", ETipoSituacaoAddPrograma.NEGADA.getId());
		q.setParameter("erroProcessamento", FilaProcessamento.ERRO_PROCESSAMENTO);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao)){
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
			q.setParameter("idSituacao",idSituacao);
		}
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<InstituicaoEnsino, Integer> resultado = new HashMap<InstituicaoEnsino, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[0]));
			if (!resultado.containsKey(ies)){
				resultado.put(ies, parseInteger(obj[1]));
			} else {
				resultado.put(ies, resultado.get(ies) + parseInteger(obj[1]));
			}
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados com cancelamento agrupados por área de avaliação 
	 * (envio com erro de processamento ou retornado/recusado pelo Pró-Reitor)
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<AreaAvaliacao, Integer> qntEnviosCanceladosArea(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		
		String sqlColeta = " SELECT addFoto.ID_AREA_AVALIACAO AS ID_AREA, COUNT(DISTINCT addFoto.ID_PROGRAMA) AS COUNT_ITENS" +
						   " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela" +
						   "	JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addFoto ON addFoto.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						   "		AND addFoto.ID_CLIENTELA_PROGRAMA = clientela.ID_CLIENTELA_PROGRAMA" +
						   "	JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA = addFoto.ID_ADD_FOTO_PROGRAMA" +
						   "		AND addIes.IN_PRINCIPAL_PROGRAMA_IES = :principal" +
						   "	JOIN (" +
						   "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_ADD_FOTO_PROGRAMA " +
						   "		FROM PPG_COLETA.ADD_CURSO curso " +
						   "		GROUP BY curso.ID_ADD_FOTO_PROGRAMA" +
						   "	) inicioPrograma ON inicioPrograma.ID_ADD_FOTO_PROGRAMA = addFoto.ID_ADD_FOTO_PROGRAMA " +
						   " WHERE addFoto.TP_SITUACAO IN (:retornado,:recusado)" +
						   "	AND clientela.ID_CALENDARIO_EVENTO = :idCalendario" +
						   "	AND addFoto.ID_PROGRAMA NOT IN (" +
						   "		SELECT fila.ID_PROGRAMA " +
						   "		FROM (" +
						   "				SELECT fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO, MAX(fila.DH_ULTIMA_ALTERACAO) AS DH_FILA" +
						   "				FROM PPG_COLETA.FILA_PROCESSAMENTO fila" +
						   "					JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_PROGRAMA = fila.ID_CLIENTELA_PROGRAMA" +
						   "				WHERE fila.SITUACAO = :erroProcessamento" +
						   "				GROUP BY fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO" +
						   "			) fila " +
						   "		WHERE fila.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "			AND fila.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						   "			AND fila.DH_FILA > addFoto.DH_SITUACAO" +
						   "	)";
		
		if (isNotEmpty(idIes))
			sqlColeta += " AND addIes.ID_IES = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sqlColeta += " AND addFoto.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sqlColeta += " AND addFoto.DS_SITUACAO_PROGRAMA = :situacao ";
		
		if (isNotEmpty(dataInicial))
			sqlColeta += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sqlColeta += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sqlColeta += " GROUP BY addFoto.ID_AREA_AVALIACAO ";
		
		String sqlFila = " SELECT areaConhecimento.ID_AREA_AVALIACAO AS ID_AREA, COUNT(DISTINCT fila.ID_PROGRAMA) AS COUNT_ITENS" +
						 " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela" +
						 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "		AND programaIes.IN_IES_PRINCIPAL = :principal " +
						 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
						 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL" +
						 "  JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
					 	 "		FROM CURSO.CURSO_PPG curso" +
					 	 "		GROUP BY curso.ID_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
						 "	JOIN (" +
						 "		SELECT fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO, MAX(fila.DH_ULTIMA_ALTERACAO) AS DH_FILA" +
						 "		FROM PPG_COLETA.FILA_PROCESSAMENTO fila" +
						 "			JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_PROGRAMA = fila.ID_CLIENTELA_PROGRAMA" +
						 "		WHERE fila.SITUACAO = :erroProcessamento" +
						 "		GROUP BY fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO" +
						 "	) fila ON fila.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "		AND fila.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 " WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario " +
						 "	AND fila.ID_PROGRAMA NOT IN (" +
						 "		SELECT addFoto.ID_PROGRAMA" +
						 "		FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addFoto " +
						 "		WHERE addFoto.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "			AND addFoto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 "			AND addFoto.DH_SITUACAO > fila.DH_FILA" +
						 "	)" ;
		
		if (isNotEmpty(idIes))
			sqlFila += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sqlFila += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sqlFila += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sqlFila += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sqlFila += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sqlFila += " GROUP BY areaConhecimento.ID_AREA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sqlColeta + " UNION ALL " + sqlFila);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("retornado", ETipoSituacaoAddPrograma.RETORNADA.getId());
		q.setParameter("recusado", ETipoSituacaoAddPrograma.NEGADA.getId());
		q.setParameter("erroProcessamento", FilaProcessamento.ERRO_PROCESSAMENTO);
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao)){
			q.setParameter("situacao",TipoSituacao.getDescricaoById(idSituacao));
			q.setParameter("idSituacao",idSituacao);
		}
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<AreaAvaliacao, Integer> resultado = new HashMap<AreaAvaliacao, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[0]));
			if (!resultado.containsKey(area)){
				resultado.put(area, parseInteger(obj[1]));
			} else {
				resultado.put(area, resultado.get(area) + parseInteger(obj[1]));
			}
		}
		
		return resultado;
	}
	
	/**
	 * Busca os envios de dados com cancelamento (envio com erro de processamento ou retornado/recusado pelo Pró-Reitor)
	 * @param idClientelaDetalhe
	 * @return
	 */
	public List<RelatorioDadosEnviadosDto> findEnviosCancelados(long idCalendario, long ies, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal, PaginacaoListagem paginacao){
		
		String projecao = " SELECT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA, " +
						  "		   modalidade.NM_PROGRAMA_MODALIDADE, areaAvaliacao.NM_AREA_AVALIACAO," +
						  "		   pessoaIes.NM_PESSOA, ies.SG_INSTITUICAO_ENSINO, tpSituacao.NM_TIPO_SITUACAO, " +
						  "		   emailPrograma.DS_CORREIO_ELETRONICO, inicioPrograma.DATA_INICIO, " +
						  "		   uniao.RETORNADO, " +
						  "		   uniao.RECUSADO, " +
						  "		   uniao.ERRO ";
		String relacao = " FROM ( " +
						 "		SELECT clientela.ID_PROGRAMA AS  ID_PROGRAMA, addIes.ID_IES AS ID_IES, clientela.ID_CALENDARIO_EVENTO," +
						 "			   (CASE WHEN addFoto.TP_SITUACAO = :retornada THEN 1 ELSE 0 END) AS RETORNADO, " +
						 "			   (CASE WHEN addFoto.TP_SITUACAO = :recusada THEN 1 ELSE 0 END) AS RECUSADO, " +
						 "			   0 AS ERRO" +
						 "		FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela" +
						 "			JOIN PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addFoto ON addFoto.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "				AND addFoto.ID_CLIENTELA_PROGRAMA = clientela.ID_CLIENTELA_PROGRAMA" +
						 "			JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON addIes.ID_ADD_FOTO_PROGRAMA = addFoto.ID_ADD_FOTO_PROGRAMA" +
						 "				AND addIes.IN_PRINCIPAL_PROGRAMA_IES = :principal" +
						 "		WHERE addFoto.TP_SITUACAO IN (:retornada,:recusada) " +
						 "			AND addFoto.ID_PROGRAMA NOT IN (" +
						 "				SELECT fila.ID_PROGRAMA" +
						 "				FROM (" +
						 "					SELECT fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO, MAX(fila.DH_ULTIMA_ALTERACAO) AS DH_FILA" +
						 "					FROM PPG_COLETA.FILA_PROCESSAMENTO fila" +
						 "						JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_PROGRAMA = fila.ID_CLIENTELA_PROGRAMA" +
						 "					WHERE fila.SITUACAO = :erroProcessamento" +
						 "					GROUP BY fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO" +
						 "				) fila " +
						 "				WHERE fila.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "					AND fila.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 "					AND fila.DH_FILA > addFoto.DH_SITUACAO" +
						 "			) " +
						 "		UNION" +
						 "		SELECT DISTINCT clientela.ID_PROGRAMA AS ID_PROGRAMA, programaIes.ID_INSTITUICAO_ENSINO AS ID_IES, clientela.ID_CALENDARIO_EVENTO," +
						 "			   0 AS RETORNADO, 0 AS RECUSADO, 1 AS ERRO" +
						 "		FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela" +
						 "			JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "				AND programaIes.IN_IES_PRINCIPAL = :principal" +
						 "			JOIN (" +
						 "				SELECT fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO, MAX(fila.DH_ULTIMA_ALTERACAO) AS DH_FILA" +
						 "				FROM PPG_COLETA.FILA_PROCESSAMENTO fila" +
						 "					JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON clientela.ID_CLIENTELA_PROGRAMA = fila.ID_CLIENTELA_PROGRAMA" +
						 "				WHERE fila.SITUACAO = :erroProcessamento " +
						 "				GROUP BY fila.ID_PROGRAMA, clientela.ID_CALENDARIO_EVENTO" +
						 "			) fila ON fila.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "			AND fila.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 "		WHERE fila.ID_PROGRAMA NOT IN (" +
						 "			SELECT addFoto.ID_PROGRAMA" +
						 "			FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA addFoto " +
						 "			WHERE addFoto.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "				AND addFoto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						 "				AND addFoto.DH_SITUACAO > fila.DH_FILA" +
						 "		)" +
						 "	) uniao " +
						 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = uniao.ID_PROGRAMA" +
						 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
						 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
						 "	JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacao ON areaAvaliacao.ID_AREA_AVALIACAO = areaConhecimento.ID_AREA_AVALIACAO" +
						 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 	 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA" +
					 	 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 	 "		AND programaIes.IN_IES_PRINCIPAL = :principal " +
					 	 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 	 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 	 "  JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
					 	 "		FROM CURSO.CURSO_PPG curso" +
					 	 "		GROUP BY curso.ID_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
					 	 "	LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO emailPrograma ON emailPrograma.ID_CORREIO_ELETRONICO = programaIes.ID_CORREIO_ELETRONICO " ;
		String condicao = " WHERE uniao.ID_CALENDARIO_EVENTO = :idCalendario ";
		String ordem = " ORDER BY programa.NM_PROGRAMA ";
		
		if (isNotEmpty(ies))
			condicao += " AND uniao.ID_IES = :idIes ";
		
		if (isNotEmpty(idArea))
			condicao += " AND areaAvaliacao.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			condicao += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			condicao += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			condicao += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		Query q = getEntityManager().createNativeQuery(projecao + relacao + condicao + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("retornada", ETipoSituacaoAddPrograma.RETORNADA.getId());
		q.setParameter("recusada", ETipoSituacaoAddPrograma.NEGADA.getId());
		q.setParameter("erroProcessamento", FilaProcessamento.ERRO_PROCESSAMENTO);
		
		if (isNotEmpty(ies))
			q.setParameter("idIes", ies);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(programa.ID_PROGRAMA) "+ relacao + condicao);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("idCalendario", idCalendario);
			qCount.setParameter("retornada", ETipoSituacaoAddPrograma.RETORNADA.getId());
			qCount.setParameter("recusada", ETipoSituacaoAddPrograma.NEGADA.getId());
			qCount.setParameter("erroProcessamento", FilaProcessamento.ERRO_PROCESSAMENTO);
			
			if (isNotEmpty(ies))
				qCount.setParameter("idIes", ies);
			
			if (isNotEmpty(idArea))
				qCount.setParameter("idArea", idArea);
			
			if (isNotEmpty(idSituacao))
				qCount.setParameter("idSituacao",idSituacao);
			
			if (isNotEmpty(dataInicial))
				qCount.setParameter("dataInicial",dataInicial);
			
			if (isNotEmpty(dataFinal))
				qCount.setParameter("dataFinal",dataFinal);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<RelatorioDadosEnviadosDto> resultado = new ArrayList<RelatorioDadosEnviadosDto>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			RelatorioDadosEnviadosDto p = new RelatorioDadosEnviadosDto();
			p.setIdPrograma(parseLong(obj[i++]));
			p.setCodigoPrograma(parseString(obj[i++]));
			p.setNomePrograma(parseString(obj[i++]));
			p.setNomeModalidade(parseString(obj[i++]));
			p.setNomeAreaAvaliacao(parseString(obj[i++]));
			p.setNomeInstituicao(parseString(obj[i++]));
			p.setSiglaInstituicao(parseString(obj[i++]));
			p.setSituacao(parseString(obj[i++]));
			p.setEmailPrograma(parseString(obj[i++]));
			p.setDataInicio(parseDate(obj[i++]));
			p.setRetorno(parseBoolean(obj[i++]));
			p.setRecusa(parseBoolean(obj[i++]));
			p.setErroProcessamento(parseBoolean(obj[i++]));
			
			resultado.add(p);
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados pendentes agrupados por instituição de ensino
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<InstituicaoEnsino, Integer> qntEnviosPendentesIes(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		String sqlColeta = "  SELECT programaIes.ID_INSTITUICAO_ENSINO, COUNT(DISTINCT clientela.ID_PROGRAMA) " +
						   "  FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
						   "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "		AND programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
						   "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
						   "  	JOIN (" +
						   "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
						   "		FROM CURSO.CURSO_PPG curso" +
						   "		GROUP BY curso.ID_PROGRAMA" +
						   "		) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
						   "	LEFT JOIN (" +
						   "		SELECT DISTINCT addPrograma.ID_PROGRAMA, addPrograma.ID_CALENDARIO_EVENTO" +
						   "		FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma" +
						   "			JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_SITUACAO addSituacao ON addSituacao.ID_ADD_FOTO_PROGRAMA_SITUACAO = addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO" +
						   "		WHERE addSituacao.TP_SITUACAO IN (:enviada, :homologada)" +
						   "	) foto ON foto.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "		AND foto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						   "  WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario" +
						   "	AND foto.ID_PROGRAMA IS NULL ";
		
		if (isNotEmpty(idIes))
			sqlColeta += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sqlColeta += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sqlColeta += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sqlColeta += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sqlColeta += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sqlColeta += "  GROUP BY programaIes.ID_INSTITUICAO_ENSINO";
		
		Query q = getEntityManager().createNativeQuery(sqlColeta);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("enviada", ETipoSituacaoAddPrograma.ENVIADA.getId());
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<InstituicaoEnsino, Integer> resultado = new HashMap<InstituicaoEnsino, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[0]));
			resultado.put(ies, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Quantitativo de envios de dados pendentes agrupados por área de avaliação
	 * @param idClientelaDetalhe
	 * @return
	 */
	public Map<AreaAvaliacao, Integer> qntEnviosPendentesArea(long idCalendario, long idIes, long idAreaAvaliacao, long idSituacao, 
			Date dataInicial, Date dataFinal){
		
		String sqlColeta = "  SELECT areaConhecimento.ID_AREA_AVALIACAO, COUNT(DISTINCT clientela.ID_PROGRAMA) " +
						   "  FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
						   "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "		AND programaIes.IN_IES_PRINCIPAL = :principal " +
						   "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
						   "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
						   "  	JOIN (" +
						   "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
						   "		FROM CURSO.CURSO_PPG curso" +
						   "		GROUP BY curso.ID_PROGRAMA" +
						   "		) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA" +
						   "	LEFT JOIN (" +
						   "		SELECT DISTINCT addPrograma.ID_PROGRAMA, addPrograma.ID_CALENDARIO_EVENTO" +
						   "		FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma" +
						   "			JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_SITUACAO addSituacao ON addSituacao.ID_ADD_FOTO_PROGRAMA_SITUACAO = addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO" +
						   "		WHERE addSituacao.TP_SITUACAO IN (:enviada, :homologada)" +
						   "	) foto ON foto.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						   "		AND foto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO" +
						   "  WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario" +
						   "	AND foto.ID_PROGRAMA IS NULL ";
		
		if (isNotEmpty(idIes))
			sqlColeta += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sqlColeta += " AND areaConhecimento.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			sqlColeta += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			sqlColeta += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			sqlColeta += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		sqlColeta += "  GROUP BY areaConhecimento.ID_AREA_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(sqlColeta);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("enviada", ETipoSituacaoAddPrograma.ENVIADA.getId());
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if (isNotEmpty(idAreaAvaliacao))
			q.setParameter("idArea", idAreaAvaliacao);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		Map<AreaAvaliacao, Integer> resultado = new HashMap<AreaAvaliacao, Integer>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[0]));
			resultado.put(area, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	/**
	 * Busca os programas com envios de dados pendentes
	 * @param idClientelaDetalhe
	 * @return
	 */
	public List<RelatorioDadosEnviadosDto> findEnviosPendentes(long idCalendario, long ies, long idArea, long idSituacao, 
			Date dataInicial, Date dataFinal, PaginacaoListagem paginacao){
		
		String projecao = " SELECT DISTINCT programa.ID_PROGRAMA, programa.CD_PROGRAMA_PPG, programa.NM_PROGRAMA, " +
						  "		   modalidade.NM_PROGRAMA_MODALIDADE, areaAvaliacao.NM_AREA_AVALIACAO, " +
						  "		   pessoaIes.NM_PESSOA, ies.SG_INSTITUICAO_ENSINO, tpSituacao.NM_TIPO_SITUACAO," +
						  "		   emailPrograma.DS_CORREIO_ELETRONICO, inicioPrograma.DATA_INICIO ";
		String relacao = " FROM PPG_GESTAO.CLIENTELA_PROGRAMA clientela " +
						 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = clientela.ID_PROGRAMA" +
						 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
						 "		AND programaIes.IN_IES_PRINCIPAL = :principal" +
						 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE" +
						 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL" +
						 "	JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacao ON areaAvaliacao.ID_AREA_AVALIACAO = areaConhecimento.ID_AREA_AVALIACAO" +
						 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 	 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA" +
					 	 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 	 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 	 "  JOIN (" +
					 	 "		SELECT MIN(curso.DT_FUNCIONAMENTO_PREVISTA) AS DATA_INICIO, curso.ID_PROGRAMA " +
					 	 "		FROM CURSO.CURSO_PPG curso" +
					 	 "		GROUP BY curso.ID_PROGRAMA" +
					 	 "	) inicioPrograma ON inicioPrograma.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 	 "	LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO emailPrograma ON emailPrograma.ID_CORREIO_ELETRONICO = programaIes.ID_CORREIO_ELETRONICO " +
						 "	LEFT JOIN (" +
						 "		SELECT DISTINCT addPrograma.ID_PROGRAMA, addPrograma.ID_CALENDARIO_EVENTO" +
						 "		FROM PPG_COLETA.ADD_FOTO_PROGRAMA addPrograma" +
						 "			JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_SITUACAO addSituacao ON addSituacao.ID_ADD_FOTO_PROGRAMA_SITUACAO = addPrograma.ID_ADD_FOTO_PROGRAMA_SITUACAO" +
						 "		WHERE addSituacao.TP_SITUACAO IN (:enviada, :homologada)" +
						 "	) foto ON foto.ID_PROGRAMA = clientela.ID_PROGRAMA " +
						 "		AND foto.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO";
		String condicao = " WHERE clientela.ID_CALENDARIO_EVENTO = :idCalendario " +
					 	  "		AND foto.ID_PROGRAMA IS NULL ";
		String ordem = " ORDER BY programa.NM_PROGRAMA ";
		
		if (isNotEmpty(ies))
			condicao += " AND programaIes.ID_INSTITUICAO_ENSINO = :idIes ";
		
		if (isNotEmpty(idArea))
			condicao += " AND areaAvaliacao.ID_AREA_AVALIACAO = :idArea ";
		
		if (isNotEmpty(idSituacao))
			condicao += " AND situacao.ID_TP_SITUACAO_PROGRAMA = :idSituacao ";
		
		if (isNotEmpty(dataInicial))
			condicao += " AND inicioPrograma.DATA_INICIO >= :dataInicial ";
		
		if (isNotEmpty(dataFinal))
			condicao += " AND inicioPrograma.DATA_INICIO <= :dataFinal ";
		
		Query q = getEntityManager().createNativeQuery(projecao + relacao + condicao + ordem);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idCalendario", idCalendario);
		q.setParameter("enviada", ETipoSituacaoAddPrograma.ENVIADA.getId());
		q.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if (isNotEmpty(ies))
			q.setParameter("idIes", ies);
		
		if (isNotEmpty(idArea))
			q.setParameter("idArea", idArea);
		
		if (isNotEmpty(idSituacao))
			q.setParameter("idSituacao",idSituacao);
		
		if (isNotEmpty(dataInicial))
			q.setParameter("dataInicial",dataInicial);
		
		if (isNotEmpty(dataFinal))
			q.setParameter("dataFinal",dataFinal);
		
		if (paginacao != null){
			Query qCount = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT programa.ID_PROGRAMA) "+ relacao + condicao);
			
			qCount.setParameter("principal", Boolean.TRUE);
			qCount.setParameter("idCalendario", idCalendario);
			qCount.setParameter("enviada", ETipoSituacaoAddPrograma.ENVIADA.getId());
			qCount.setParameter("homologada", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
			
			if (isNotEmpty(ies))
				qCount.setParameter("idIes", ies);
			
			if (isNotEmpty(idArea))
				qCount.setParameter("idArea", idArea);
			
			if (isNotEmpty(idSituacao))
				qCount.setParameter("idSituacao",idSituacao);
			
			if (isNotEmpty(dataInicial))
				qCount.setParameter("dataInicial",dataInicial);
			
			if (isNotEmpty(dataFinal))
				qCount.setParameter("dataFinal",dataFinal);
			
			paginacao.setTotalRegistros(parseInteger(qCount.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<RelatorioDadosEnviadosDto> resultado = new ArrayList<RelatorioDadosEnviadosDto>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			RelatorioDadosEnviadosDto p = new RelatorioDadosEnviadosDto();
			p.setIdPrograma(parseLong(obj[i++]));
			p.setCodigoPrograma(parseString(obj[i++]));
			p.setNomePrograma(parseString(obj[i++]));
			p.setNomeModalidade(parseString(obj[i++]));
			p.setNomeAreaAvaliacao(parseString(obj[i++]));
			p.setNomeInstituicao(parseString(obj[i++]));
			p.setSiglaInstituicao(parseString(obj[i++]));
			p.setSituacao(parseString(obj[i++]));
			p.setEmailPrograma(parseString(obj[i++]));
			p.setDataInicio(parseDate(obj[i++]));
			
			resultado.add(p);
		}
		
		return resultado;
	}
}
