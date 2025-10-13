package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * 
 * Responsável por manter as consultas necessárias para o fluxo de visita de acompanhamento de programas.
 * 
 * @author Taeko
 *
 */

public class ClientelaVisitaAcompanhamentoDao extends GenericDao {

	public List<Programa> findProgramasAcompanhamento(String nomeCodigo, Long areaAvaliacao, Long modalidade, Long ies){
		
		boolean whereNomeCodigo = ValidatorUtil.isNotEmpty(nomeCodigo) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereArea = (areaAvaliacao != null && areaAvaliacao !=0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereModalidade = (modalidade != null && modalidade !=0) ? Boolean.TRUE : Boolean.FALSE;
		boolean whereIes = (ies != null && ies !=0) ? Boolean.TRUE : Boolean.FALSE;
		
		String sql = "SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG " +
				"	  FROM PPG_GESTAO.PROGRAMA_PPG programa " +
				"		JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON programa.ID_PROGRAMA = progIes.ID_PROGRAMA AND progIes.IN_IES_PRINCIPAL = :principal " +
				"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaCon ON areaCon.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
				"	  WHERE 1 = 1 ";
		
		if (whereNomeCodigo)
			sql += "		AND (programa.CD_PROGRAMA_PPG LIKE '%'||:nomeCodigo||'%' " +
				"		OR programa.NM_PROGRAMA LIKE '%'||:nomeCodigo||'%' )";
		if (whereArea)
			sql += "		AND areaCon.ID_AREA_AVALIACAO = :area ";
		if (whereModalidade)
			sql += "		AND programa.ID_PROGRAMA_MODALIDADE = :modalidade " ;
		if (whereIes)
			sql += "		AND progIes.ID_INSTITUICAO_ENSINO = :ies ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		
		if (whereNomeCodigo)
			q.setParameter("nomeCodigo", nomeCodigo.toUpperCase());
		if (whereArea)
			q.setParameter("area", areaAvaliacao);
		if (whereModalidade)
			q.setParameter("modalidade", modalidade);
		if (whereIes)
			q.setParameter("ies", ies);
		
		List<Object[]> lista = q.getResultList();
		
		List<Programa> resultado = new ArrayList<Programa>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			Programa p = new Programa();
			p.inicializarVariaveis();
			
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setNome((String) obj[i++]);
			p.setCodigo((String) obj[i++]);
			
			resultado.add(p);
		}
		
		return resultado;
	}
	
	public Programa findProgramaByPrograma (Long idPrograma){
		String sql = "SELECT programa.ID_PROGRAMA, " +
				"			 programa.CD_PROGRAMA_PPG, " +
				"			 programa.NM_PROGRAMA, " +
				"			 areaConhecimento.ID_AREA_CONHECIMENTO, " +
				"			 areaConhecimento.NM_AREA_CONHECIMENTO, " +
				"			 areaAvaliacao.ID_AREA_AVALIACAO, " +
				"			 areaAvaliacao.NM_AREA_AVALIACAO, " +
				"			 situacao.ID_PROGRAMA_SITUACAO, " +
				"			 tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
				"			 tpSituacao.NM_TIPO_SITUACAO, " +
				"			 modalidade.ID_PROGRAMA_MODALIDADE, " +
				"			 modalidade.NM_PROGRAMA_MODALIDADE, " +
				"			 ies.ID_INSTITUICAO_ENSINO, " +
				"			 ies.SG_INSTITUICAO_ENSINO, " +
				"			 pessoaIes.NM_PESSOA " +
				"	  FROM PPG_GESTAO.PROGRAMA_PPG programa " +
				"		JOIN CORPORATIVO.AREA_CONHECIMENTO areaConhecimento ON areaConhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
				"		JOIN CORPORATIVO.AREA_AVALIACAO areaAvaliacao ON areaConhecimento.ID_AREA_AVALIACAO = areaAvaliacao.ID_AREA_AVALIACAO " +
				"		JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON programa.ID_PROGRAMA_SITUACAO_ATUAL = situacao.ID_PROGRAMA_SITUACAO " +
				"		JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON situacao.ID_TP_SITUACAO_PROGRAMA = tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA " +
				"		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE " +
				"		JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA  " +
				"		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON programaIes.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				"		JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"			AND pessoaIes.TP_PESSOA = :tipoIes " +
				"	  WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
				"		AND programa.ID_PROGRAMA = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoIes", new Character('I'));
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("idPrograma", idPrograma);
		
		q.setMaxResults(1);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			Programa p = new Programa();
			p.setId(((BigDecimal) obj[i++]).longValue());
			p.setCodigo((String) obj[i++]);
			p.setNome((String) obj[i++]);
			
			p.setAreaConhecimento(new AreaConhecimento());
			p.getAreaConhecimento().setId(((BigDecimal) obj[i++]).longValue());
			p.getAreaConhecimento().setNome((String) obj[i++]);
			p.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(((BigDecimal) obj[i++]).longValue()));
			p.getAreaConhecimento().getAreaAvaliacao().setNome((String) obj[i++]);
			
			p.setSituacaoPrograma(new SituacaoPrograma());
			p.getSituacaoPrograma().setId(((BigDecimal) obj[i++]).longValue());
			p.getSituacaoPrograma().setTipoSituacao(new TipoSituacao());
			p.getSituacaoPrograma().getTipoSituacao().setId(((BigDecimal) obj[i++]).longValue());
			p.getSituacaoPrograma().getTipoSituacao().setDenominacao((String) obj[i++]);
			
			p.setModalidade(new ProgramaModalidade(((BigDecimal) obj[i++]).longValue()));
			p.getModalidade().setNome((String) obj[i++]);
			
			p.setIesPrincipal(new InstituicaoEnsino());
			p.getIesPrincipal().setId(((BigDecimal) obj[i++]).longValue());
			p.getIesPrincipal().setSgInstituicaoEnsino((String) obj[i++]);
			p.getIesPrincipal().setNmPessoa((String) obj[i++]);
			
			return p;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
}
