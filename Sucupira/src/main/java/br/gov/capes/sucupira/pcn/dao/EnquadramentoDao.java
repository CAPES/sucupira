package br.gov.capes.sucupira.pcn.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

public class EnquadramentoDao extends GenericDao {

	public List<AreaAvaliacao> findAreaAvaliacaoVinculadaProposta(){
		
		String sql = " SELECT DISTINCT area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO " +
					 " FROM PPG_PCN.PROP_PROGRAMA proposta" +
					 "	JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO" +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO" +
					 " WHERE situacao.ID_PROP_TP_SITUACAO IN (:homologada,:validada,:validadaPed)" +
					 "	AND NOT EXISTS(SELECT 1 FROM PPG_PCN.PROP_SITUACAO propSit " +
					 "				   WHERE propSit.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					 "					AND propSit.ID_PROP_TP_SITUACAO = :enquadrada)" +
					 " ORDER BY area.NM_AREA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("homologada", TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);
		q.setParameter("validada", TipoSituacaoProposta.VALIDADO_TECNICAMENTE);
		q.setParameter("validadaPed", TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS);
		q.setParameter("enquadrada", TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
		
		List<Object[]> lista = q.getResultList();
		List<AreaAvaliacao> resultado = new ArrayList<AreaAvaliacao>();
		for (Object[] obj : lista){
			resultado.add(new AreaAvaliacao(parseLong(obj[0]), parseString(obj[1])));
		}
		
		return resultado;
	}
	
	public List<PropostaPrograma> findPropostaEnquadramento(Long numero, Long ano, List<Long> listaIes, String nomePrograma, 
			Long idModalidade, List<Long> situacao, List<Long> idAreaAvaliacao, PaginacaoListagem paginacao){
		
		boolean whereNumero = (numero != null && numero > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		
		String sql =  "SELECT proposta.ID_PROP_PROGRAMA, " +
					  "		 proposta.NR_SOLICITACAO, " +
					  "		 proposta.AN_SOLICITACAO, " +
					  "		 proposta.NM_PROGRAMA AS NM_PROPOSTA," +
					  "		 programa.ID_PROGRAMA, " +
					  "		 programa.NM_PROGRAMA," +
					  "		 programa.CD_PROGRAMA_PPG," +
					  "		 ies.SG_INSTITUICAO_ENSINO, " +
					  "		 pessoaIes.NM_PESSOA AS NM_IES," +
					  "		 modalidade.NM_PROGRAMA_MODALIDADE," +
					  "		 areaA.NM_AREA_AVALIACAO," +
					  "		 areaC.NM_AREA_CONHECIMENTO, " +					  
					  "		 calendario.DS_CALENDARIO," +
					  "		 coord.ID_PESSOA AS ID_COORD," +
					  "		 coord.NM_PESSOA AS NM_COORD," +
					  "		 tpPropSit.NM_PROP_TP_SITUACAO " +
					  "FROM PPG_PCN.PROP_PROGRAMA proposta " +
					  "	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					  "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
					  "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					  "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
					  "	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = proposta.ID_CALENDARIO_EVENTO " +
					  "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " +
					  " JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = proposta.ID_AREA_CONHECIMENTO " +
					  "	JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR " +
					  "	JOIN PPG_PCN.PROP_SITUACAO propostaSit ON propostaSit.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO " +
					  "	JOIN PPG_PCN.PROP_TP_SITUACAO tpPropSit ON tpPropSit.ID_PROP_TP_SITUACAO = propostaSit.ID_PROP_TP_SITUACAO " +
					  "	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
					  "WHERE propIes.IN_IES_PRINCIPAL = :principal " +
					  "	AND NOT EXISTS(SELECT 1 FROM PPG_PCN.PROP_SITUACAO propSit " +
					  "				   WHERE propSit.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					  "					AND propSit.ID_PROP_TP_SITUACAO = :enquadrada)";
		
		
		if(whereNumero)
			sql += "	AND proposta.nr_solicitacao = :numero ";
		
		if(whereAno)
			sql += "	AND proposta.an_solicitacao = :ano ";
		
		if (isNotEmpty(idAreaAvaliacao))
			sql += "	AND " + SQLUtil.gerarStringIn("areaA.ID_AREA_AVALIACAO", idAreaAvaliacao);

		if(ValidatorUtil.isNotEmpty(listaIes))
			sql += "	AND " + SQLUtil.gerarStringIn("ies.id_instituicao_ensino", listaIes);
		
		if(ValidatorUtil.isNotEmpty(situacao))
			sql += "	AND "+SQLUtil.gerarStringIn("propostaSit.id_prop_tp_situacao", situacao);
		
		if(wherePrograma)
			sql += "	AND (" +
				   "	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
				   "	OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " " +
				   ") ";
		
		if(whereModalidade)
			sql += "	AND modalidade.id_programa_modalidade = :idModalidade ";
		
		sql += " ORDER BY proposta.NR_SOLICITACAO, proposta.AN_SOLICITACAO ";
		 
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("enquadrada", TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
		q.setParameter("principal", Boolean.TRUE);
		
		if(whereNumero)
			q.setParameter("numero", numero);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		if(wherePrograma)
			q.setParameter("nomePrograma", nomePrograma.toUpperCase());

		if(whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if (paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("enquadrada", TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
			
			if(whereNumero)
				count.setParameter("numero", numero);
			
			if(whereAno)
				count.setParameter("ano", ano);
			
			if(wherePrograma)
				count.setParameter("nomePrograma", nomePrograma.toUpperCase());

			if(whereModalidade)
				count.setParameter("idModalidade", idModalidade);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Object[]> lista = q.getResultList();
		List<PropostaPrograma> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			PropostaPrograma proposta = new PropostaPrograma(parseLong(obj[i++]));
			proposta.setNumero(parseLong(obj[i++]));
			proposta.setAno(parseLong(obj[i++]));
			proposta.setNomePrograma(parseString(obj[i++]));
			proposta.setPrograma(new Programa(parseLong(obj[i++])));
			proposta.getPrograma().setNome(parseString(obj[i++]));
			proposta.getPrograma().setCodigo(parseString(obj[i++]));
			proposta.setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			proposta.getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino());
			proposta.getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			proposta.getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			proposta.setModalidade(new ProgramaModalidade());
			proposta.getModalidade().setNome(parseString(obj[i++]));
			proposta.setAreaAvaliacao(new AreaAvaliacao(0, parseString(obj[i++])));
			proposta.setAreaConhecimento(new AreaConhecimento());
			proposta.getAreaConhecimento().setNome(parseString(obj[i++]));
			proposta.setCalendario(new CalendarioEvento());
			proposta.getCalendario().setDenominacao(parseString(obj[i++]));
			proposta.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			proposta.getPessoa().setNmPessoa(parseString(obj[i++]));
			proposta.setSituacao(new PropostaSituacao());
			proposta.getSituacao().setTipo(new TipoSituacaoProposta(0, parseString(obj[i++])));
			
			resultado.add(proposta);
		}
		
		return resultado;
	}
	
}
