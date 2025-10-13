package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoDetalhe;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * Responsável por conter as consultas referentes a associação da documentação ao programa
 * 
 * @author taeko
 *
 */
public class DocumentacaoProgramaDao extends GenericDao {

	/**
	 * Responsável por recuperar as associações com programa do detalhe informado.
	 * 
	 * @param idDetalhe
	 * @return
	 */
	public List<DocumentacaoPrograma> findByDocumentacaoDetalhe(long idDetalhe){
		String sql = "SELECT docPrograma.ID_DOCUMENTACAO_PROGRAMA, " +
					 "		 docPrograma.ID_DOCUMENTACAO_DETALHE, " +
					 "		 programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
				 	 "		 pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
				 	 "		 modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
				 	 "		 tpSituacao.NM_TIPO_SITUACAO " +
					 " FROM PPG_GESTAO.DOCUMENTACAO_PROGRAMA docPrograma " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = docPrograma.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA" +
					 "	WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 "		AND docPrograma.ID_DOCUMENTACAO_DETALHE = :detalhe";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("detalhe", idDetalhe);
		q.setParameter("principal", Boolean.TRUE);
		
		List<Object[]> lista = q.getResultList();
		List<DocumentacaoPrograma> resultado = new ArrayList<DocumentacaoPrograma>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DocumentacaoPrograma programa = new DocumentacaoPrograma();
			programa.setId(parseLong(obj[i++]));
			programa.setDetalhe(new DocumentacaoDetalhe());
			programa.getDetalhe().setId(parseLong(obj[i++]));
			
			programa.setPrograma(new Programa(parseLong(obj[i++])));
			programa.getPrograma().setNome(parseString(obj[i++]));
			programa.getPrograma().setCodigo(parseString(obj[i++]));
			
			programa.getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			programa.getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			programa.getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			programa.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			programa.getPrograma().getAreaConhecimento().setNome(parseString(obj[i++]));
			programa.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			programa.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			programa.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			programa.getPrograma().setSituacaoPrograma(new SituacaoPrograma());
			programa.getPrograma().getSituacaoPrograma().setId(parseLong(obj[i++]));
			programa.getPrograma().getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			programa.getPrograma().getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			resultado.add(programa);
			
		}
		
		return resultado;
	}
	
	/**
	 * Responsável por recuperar os programa associados no detalhe informado.
	 * 
	 * @param idDetalhe
	 * @return
	 */
	public List<Programa> findProgramaByDocumentacaoDetalhe(long idDetalhe){
		String sql = "SELECT programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
				 	 "		   pessoaIes.NM_PESSOA, areaC.ID_AREA_CONHECIMENTO, areaC.NM_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, " +
				 	 "		   modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, situacao.ID_PROGRAMA_SITUACAO, tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA, " +
				 	 "		   tpSituacao.NM_TIPO_SITUACAO " +
					 " FROM PPG_GESTAO.DOCUMENTACAO_PROGRAMA docPrograma " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = docPrograma.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN PPG_GESTAO.PROGRAMA_SITUACAO situacao ON situacao.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
					 "	JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tpSituacao ON tpSituacao.ID_TP_SITUACAO_CURSO_PROGRAMA = situacao.ID_TP_SITUACAO_PROGRAMA" +
					 "	WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 "		AND docPrograma.ID_DOCUMENTACAO_DETALHE = :detalhe";
	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("detalhe", idDetalhe);
		q.setParameter("principal", Boolean.TRUE);
		
		List<Object[]> lista = q.getResultList();
		List<Programa> resultado = new ArrayList<Programa>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Programa ppg = new Programa();
			ppg.setId(parseLong(obj[i++]));
			ppg.setNome(parseString(obj[i++]));
			ppg.setCodigo(parseString(obj[i++]));
			
			ppg.setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			ppg.getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			ppg.getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			
			ppg.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			ppg.getAreaConhecimento().setNome(parseString(obj[i++]));
			ppg.getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			
			ppg.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			ppg.getModalidade().setNome(parseString(obj[i++]));
			
			ppg.setSituacaoPrograma(new SituacaoPrograma());
			ppg.getSituacaoPrograma().setId(parseLong(obj[i++]));
			ppg.getSituacaoPrograma().setTipoSituacao(new TipoSituacao(parseLong(obj[i++])));
			ppg.getSituacaoPrograma().getTipoSituacao().setDenominacao(parseString(obj[i++]));
			
			resultado.add(ppg);
			
		}
		
		return resultado;
	}
}
