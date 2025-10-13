package br.gov.capes.sucupira.avaliacao.dao;

import static br.gov.capes.arq.util.ParserUtil.parseBoolean;
import static br.gov.capes.arq.util.ParserUtil.parseDate;
import static br.gov.capes.arq.util.ParserUtil.parseInteger;
import static br.gov.capes.arq.util.ParserUtil.parseLong;
import static br.gov.capes.arq.util.ParserUtil.parseString;
import static br.gov.capes.arq.util.ValidatorUtil.isNotEmpty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import org.hibernate.Session;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@Stateless
public class RecursoAvaliacaoPropostaDao {

	@Inject
	private EntityManager em;
	
	public RecursoAvaliacaoProposta findByPeriodoProposta(long idPeriodo, long idPropostaPrograma){
		String sql = "SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA," +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA," +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 proposta.ID_PROP_PROGRAMA," +
					 "		 proposta.NR_SOLICITACAO," +
					 "		 proposta.AN_SOLICITACAO," +
					 "		 recurso.NR_RECURSO," +
					 "		 recurso.AN_RECURSO," +
					 "		 recurso.ID_PERIODO_AVALIACAO," +
					 "		 recurso.ID_TP_AVALIACAO," +
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.ST_RECURSO " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
					 "WHERE recurso.ID_PERIODO_AVALIACAO = :idPeriodo " +
					 "	AND proposta.ID_PROP_PROGRAMA = :idPropostaPrograma";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idPeriodo", idPeriodo);
		q.setParameter("idPropostaPrograma", idPropostaPrograma);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.setId(parseLong(obj[i++]));
			rap.setFichaProposta(new FichaAvaliacaoProposta());
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().setProposta(new PropostaPrograma(parseLong(obj[i++])));
			rap.getFichaProposta().getProposta().setNumero(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setAno(parseLong(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			
			return rap;
		}
		
		return null;
	}
	
	public List<Recurso> findGeral(long num, int ano, StatusRecurso status, String processoSei,long ies, long idPrograma, String programa, 
			long area, long modalidade, int notaRecurso, boolean alteraNota, long idPessoaCoordenador, PaginacaoListagem paginacao){
		
		String sql = "SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
					 "		 recursoProposta.IN_ALTERA_NOTA_MESTRADO, " +
					 "		 recursoProposta.VL_NOTA_MESTRADO_RECURSO, " +
					 "		 recursoProposta.IN_ALTERA_NOTA_DOUTORADO, " +
					 "		 recursoProposta.VL_NOTA_DOUTORADO_RECURSO, " +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA, " +
					 "		 proposta.ID_PROP_PROGRAMA, " +
					 "		 proposta.NR_SOLICITACAO, " +
					 "		 proposta.AN_SOLICITACAO, " +
					 "		 proposta.NM_PROGRAMA AS NM_PROPOSTA, " +
					 "		 programa.ID_PROGRAMA, " +
					 "		 programa.NM_PROGRAMA, " +
					 "		 programa.CD_PROGRAMA_PPG, " +
					 "		 propIes.ID_PROP_PROGRAMA_IES, " +
					 "		 ies.ID_INSTITUICAO_ENSINO, " +
					 "		 ies.SG_INSTITUICAO_ENSINO, " +
					 "		 pessoaIes.NM_PESSOA, " +
					 "		 modalidade.ID_PROGRAMA_MODALIDADE, " +
					 "		 modalidade.NM_PROGRAMA_MODALIDADE, " +
					 "		 areaA.ID_AREA_AVALIACAO, " +
					 "		 areaA.NM_AREA_AVALIACAO, " +
					 "		 recurso.NR_RECURSO, " +
					 "		 recurso.AN_RECURSO, " +
					 "		 recurso.ST_RECURSO, " +
					 "		 recurso.ID_PERIODO_AVALIACAO, " +
					 "		 recurso.ID_TP_AVALIACAO, " +
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.DT_RECURSO, " +
					 "		 recurso.TX_PARECER_COMISSAO, " +
					 "		 recurso.TX_PARECER_FINAL " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
					 "	LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = proposta.ID_PROGRAMA " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
					 "		AND propIes.IN_IES_PRINCIPAL = :principal " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = proposta.ID_AREA_AVALIACAO " +
					 "WHERE 1 = 1";
		
		if (isNotEmpty(num))
			sql += "	AND recurso.NR_RECURSO = :num ";
		if (isNotEmpty(ano))
			sql += "	AND recurso.AN_RECURSO = :ano ";
		if (isNotEmpty(status))
			sql += "	AND recurso.ST_RECURSO = :status ";
		if (isNotEmpty(ies))
			sql += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (isNotEmpty(area))
			sql += "	AND areaA.ID_AREA_AVALIACAO = :area ";
		if (isNotEmpty(modalidade))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		if (isNotEmpty(notaRecurso))
			sql += "	AND (recursoProposta.VL_NOTA_MESTRADO_RECURSO = :notaRecurso OR recursoProposta.VL_NOTA_DOUTORADO_RECURSO = :notaRecurso )";
		if (alteraNota)
			sql += "	AND (recursoProposta.IN_ALTERA_NOTA_MESTRADO = :alteraNota OR recursoProposta.IN_ALTERA_NOTA_DOUTORADO = :alteraNota )";
		if (ValidatorUtil.isNotEmpty(programa))
			sql += " AND (" +
					"		(" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":programa")+
					"			OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":programa")+
					"		)" +
					"		OR " +
					"		(" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", ":programa")+")" +
					"	 )";
		if (ValidatorUtil.isNotEmpty(idPrograma))
			sql += " AND programa.ID_PROGRAMA = :idPrograma ";
		if (ValidatorUtil.isNotEmpty(processoSei))
			sql += " AND recurso.CD_PROCESSO_SEI LIKE :processoSei ";
		if (ValidatorUtil.isNotEmpty(idPessoaCoordenador))
			sql += " AND proposta.ID_PESSOA_FISICA_COORDENADOR = :idPessoaCoordenador ";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("principal", Boolean.TRUE);
		
		if (ValidatorUtil.isNotEmpty(num))
			q.setParameter("num", num);
		if (ValidatorUtil.isNotEmpty(ano))
			q.setParameter("ano", ano);
		if (ValidatorUtil.isNotEmpty(status))
			q.setParameter("status", status.name());
		if (ValidatorUtil.isNotEmpty(ies))
			q.setParameter("ies", ies);
		if (ValidatorUtil.isNotEmpty(area))
			q.setParameter("area", area);
		if (ValidatorUtil.isNotEmpty(modalidade))
			q.setParameter("modalidade", modalidade);
		if (ValidatorUtil.isNotEmpty(notaRecurso))
			q.setParameter("notaRecurso", notaRecurso);
		if (alteraNota)
			q.setParameter("alteraNota", Boolean.TRUE);
		if (ValidatorUtil.isNotEmpty(programa))
			q.setParameter("programa", "%"+programa+"%");
		if (ValidatorUtil.isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		if (ValidatorUtil.isNotEmpty(processoSei))
			q.setParameter("processoSei", "%"+processoSei+"%");
		if (ValidatorUtil.isNotEmpty(idPessoaCoordenador))
			q.setParameter("idPessoaCoordenador", idPessoaCoordenador);
		
		if (paginacao != null){
			
			Query count = em.createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			
			count.setParameter("principal", Boolean.TRUE);
			
			if (ValidatorUtil.isNotEmpty(num))
				count.setParameter("num", num);
			if (ValidatorUtil.isNotEmpty(ano))
				count.setParameter("ano", ano);
			if (ValidatorUtil.isNotEmpty(status))
				count.setParameter("status", status.name());
			if (ValidatorUtil.isNotEmpty(ies))
				count.setParameter("ies", ies);
			if (ValidatorUtil.isNotEmpty(area))
				count.setParameter("area", area);
			if (ValidatorUtil.isNotEmpty(modalidade))
				count.setParameter("modalidade", modalidade);
			if (ValidatorUtil.isNotEmpty(notaRecurso))
				count.setParameter("notaRecurso", notaRecurso);
			if (alteraNota)
				count.setParameter("alteraNota", Boolean.TRUE);
			if (ValidatorUtil.isNotEmpty(programa))
				count.setParameter("programa", programa);
			if (ValidatorUtil.isNotEmpty(idPrograma))
				count.setParameter("idPrograma", idPrograma);
			if (ValidatorUtil.isNotEmpty(processoSei))
				count.setParameter("processoSei", "%"+processoSei+"%");
			if (ValidatorUtil.isNotEmpty(idPessoaCoordenador))
				count.setParameter("idPessoaCoordenador", idPessoaCoordenador);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		List<Recurso> resultado = new ArrayList<Recurso>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setAlteraNotaMestrado(parseBoolean(obj[i++]));
			rap.setNotaMestradoRecurso(parseLong(obj[i++]));
			rap.setAlteraNotaDoutorado(parseBoolean(obj[i++]));
			rap.setNotaDoutoradoRecurso(parseLong(obj[i++]));
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setNumero(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setAno(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setNomePrograma(parseString(obj[i++]));
			rap.getFichaProposta().getProposta().getPrograma().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().getPrograma().setNome(parseString(obj[i++]));
			rap.getFichaProposta().getProposta().getPrograma().setCodigo(parseString(obj[i++]));
			rap.getFichaProposta().getProposta().setIntituicaoEnsino(new PropostaInstituicaoEnsino());
			rap.getFichaProposta().getProposta().getIntituicaoEnsino().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino(parseLong(obj[i++])));
			rap.getFichaProposta().getProposta().getIntituicaoEnsino().getInstituicao().setSgInstituicaoEnsino(parseString(obj[i++]));
			rap.getFichaProposta().getProposta().getIntituicaoEnsino().getInstituicao().setNmPessoa(parseString(obj[i++]));
			rap.getFichaProposta().getProposta().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			rap.getFichaProposta().getProposta().getModalidade().setNome(parseString(obj[i++]));
			rap.getFichaProposta().getProposta().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setDataRecurso(parseDate(obj[i++]));
			rap.setParecerComissaoRecurso(parseString(obj[i++]));
			rap.setParecerFinalMerito(parseString(obj[i++]));
			
			resultado.add(rap);
			
		}
		
		return resultado;
	}
	
	public RecursoAvaliacaoProposta findById(long id){
		String sql = "SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
					 "		 tipo.ID_TP_AVALIACAO, " +
					 "		 tipo.NM_TP_AVALIACAO," +
					 "		 recursoProposta.IN_ALTERA_NOTA_MESTRADO, " +
					 "		 recursoProposta.VL_NOTA_MESTRADO_RECURSO, " +
					 "		 recursoProposta.IN_ALTERA_NOTA_DOUTORADO, " +
					 "		 recursoProposta.VL_NOTA_DOUTORADO_RECURSO, " +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
					 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA, " +
					 "		 proposta.ID_PROP_PROGRAMA, " +
					 "		 recurso.NR_RECURSO, " +
					 "		 recurso.AN_RECURSO, " +
					 "		 recurso.ST_RECURSO, " +
					 "		 recurso.ID_PERIODO_AVALIACAO, " +
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.DT_RECURSO, " +
					 "		 recurso.TX_PARECER_COMISSAO, " +
					 "		 recurso.TX_PARECER_FINAL," +
					 "		 recurso.DT_PUBLICACAO " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
					 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
					 "WHERE recurso.ID_RECURSO = :id ";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("id", id);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setAlteraNotaMestrado(parseBoolean(obj[i++]));
			rap.setNotaMestradoRecurso(parseLong(obj[i++]));
			rap.setAlteraNotaDoutorado(parseBoolean(obj[i++]));
			rap.setNotaDoutoradoRecurso(parseLong(obj[i++]));
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setId(parseLong(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setDataRecurso(parseDate(obj[i++]));
			rap.setParecerComissaoRecurso(parseString(obj[i++]));
			rap.setParecerFinalMerito(parseString(obj[i++]));
			rap.setDataPublicacao(parseDate(obj[i++]));
			
			return rap;
		}
		
		return null;
	}
	
	public RecursoAvaliacaoProposta findByPropostaPrograma(long idPropostaPrograma){
		
		String sql = "SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
				 "		 tipo.ID_TP_AVALIACAO, " +
				 "		 tipo.NM_TP_AVALIACAO," +
				 "		 recursoProposta.IN_ALTERA_NOTA_MESTRADO, " +
				 "		 recursoProposta.VL_NOTA_MESTRADO_RECURSO, " +
				 "		 recursoProposta.IN_ALTERA_NOTA_DOUTORADO, " +
				 "		 recursoProposta.VL_NOTA_DOUTORADO_RECURSO, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 "		 proposta.ID_PROP_PROGRAMA, " +
				 "		 recurso.NR_RECURSO, " +
				 "		 recurso.AN_RECURSO, " +
				 "		 recurso.ST_RECURSO, " +
				 "		 recurso.ID_PERIODO_AVALIACAO, " +
				 "		 recurso.CD_PROCESSO_SEI, " +
				 "		 recurso.DT_RECURSO, " +
				 "		 recurso.TX_PARECER_COMISSAO, " +
				 "		 recurso.TX_PARECER_FINAL " +
				 "FROM PPG_AVALIACAO.RECURSO recurso " +
				 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
				 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
				 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
				 "WHERE proposta.ID_PROP_PROGRAMA = :id ";
	
		Query q = em.createNativeQuery(sql);
		q.setParameter("id", idPropostaPrograma);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setAlteraNotaMestrado(parseBoolean(obj[i++]));
			rap.setNotaMestradoRecurso(parseLong(obj[i++]));
			rap.setAlteraNotaDoutorado(parseBoolean(obj[i++]));
			rap.setNotaDoutoradoRecurso(parseLong(obj[i++]));
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setId(parseLong(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setDataRecurso(parseDate(obj[i++]));
			rap.setParecerComissaoRecurso(parseString(obj[i++]));
			rap.setParecerFinalMerito(parseString(obj[i++]));
			
			return rap;
		}
		
		return null;
	}
	
	public RecursoAvaliacaoProposta findByFichaAvaliacaoProposta(Long idFichaAvaliacaoProposta) {
		
		Map<Long, RecursoAvaliacaoProposta> recurso = findByFichasAvaliacaoProposta(Arrays.asList(idFichaAvaliacaoProposta));
		if(recurso == null || recurso.isEmpty())
			return null;
		
		return recurso.get(idFichaAvaliacaoProposta);
	}
	
	
	public Map<Long, RecursoAvaliacaoProposta> findByFichasAvaliacaoProposta(List<Long> idsFichaAvaliacaoProposta){
		
		String sql = "SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
				 "		 tipo.ID_TP_AVALIACAO, " +
				 "		 tipo.NM_TP_AVALIACAO," +
				 "		 recursoProposta.IN_ALTERA_NOTA_MESTRADO, " +
				 "		 recursoProposta.VL_NOTA_MESTRADO_RECURSO, " +
				 "		 recursoProposta.IN_ALTERA_NOTA_DOUTORADO, " +
				 "		 recursoProposta.VL_NOTA_DOUTORADO_RECURSO, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 "		 proposta.ID_PROP_PROGRAMA, " +
				 "		 recurso.NR_RECURSO, " +
				 "		 recurso.AN_RECURSO, " +
				 "		 recurso.ST_RECURSO, " +
				 "		 recurso.ID_PERIODO_AVALIACAO, " +
				 "		 recurso.CD_PROCESSO_SEI, " +
				 "		 recurso.DT_RECURSO, " +
				 "		 recurso.TX_PARECER_COMISSAO, " +
				 "		 recurso.TX_PARECER_FINAL " +
				 "FROM PPG_AVALIACAO.RECURSO recurso " +
				 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
				 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
				 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
				 "WHERE " + SQLUtil.gerarStringIn("recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA", idsFichaAvaliacaoProposta);
	
		Query q = em.createNativeQuery(sql);
		
		Map<Long, RecursoAvaliacaoProposta> mapa = new HashMap<Long, RecursoAvaliacaoProposta>();
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setAlteraNotaMestrado(parseBoolean(obj[i++]));
			rap.setNotaMestradoRecurso(parseLong(obj[i++]));
			rap.setAlteraNotaDoutorado(parseBoolean(obj[i++]));
			rap.setNotaDoutoradoRecurso(parseLong(obj[i++]));
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setId(parseLong(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setDataRecurso(parseDate(obj[i++]));
			rap.setParecerComissaoRecurso(parseString(obj[i++]));
			rap.setParecerFinalMerito(parseString(obj[i++]));
			
			mapa.put(rap.getFichaProposta().getId(), rap);
			
		}
		
		return mapa;
	}
	
	public void delete(RecursoAvaliacaoProposta recurso){
		Session s = em.unwrap(Session.class);
		String sql = "DELETE FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA WHERE ID_RECURSO_AVALIACAO_PROPOSTA = :id";
		s.createSQLQuery(sql).setParameter("id", recurso.getId()).executeUpdate();
		
	}
	
	public List<RecursoAvaliacaoProposta> findRecursoPrograma(long idPrograma){
		
		String sql = "SELECT DISTINCT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
				 "		 tipo.ID_TP_AVALIACAO, " +
				 "		 tipo.NM_TP_AVALIACAO," +
				 "		 recursoProposta.IN_ALTERA_NOTA_MESTRADO, " +
				 "		 recursoProposta.VL_NOTA_MESTRADO_RECURSO, " +
				 "		 recursoProposta.IN_ALTERA_NOTA_DOUTORADO, " +
				 "		 recursoProposta.VL_NOTA_DOUTORADO_RECURSO, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 "		 proposta.ID_PROP_PROGRAMA, " +
				 "		 recurso.NR_RECURSO, " +
				 "		 recurso.AN_RECURSO, " +
				 "		 recurso.ST_RECURSO, " +
				 "		 recurso.ID_PERIODO_AVALIACAO, " +
				 "		 recurso.CD_PROCESSO_SEI, " +
				 "		 recurso.DT_RECURSO, " +
				 " 		 periodo.NM_PERIODO_AVALIACAO " +
				 "FROM PPG_AVALIACAO.RECURSO recurso " +
				 "  JOIN ppg_avaliacao.periodo_avaliacao periodo on periodo.id_periodo_avaliacao = recurso.id_periodo_avaliacao " +
				 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
				 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
				 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
				 "  LEFT JOIN curso.curso_ppg curso on curso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				 "  LEFT JOIN ppg_gestao.programa_ppg ppg on ppg.id_programa = curso.id_programa " +
				 " WHERE proposta.id_programa = :idPrograma or curso.id_programa = :idPrograma ";
	
		Query q = em.createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		List<RecursoAvaliacaoProposta> res = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setAlteraNotaMestrado(parseBoolean(obj[i++]));
			rap.setNotaMestradoRecurso(parseLong(obj[i++]));
			rap.setAlteraNotaDoutorado(parseBoolean(obj[i++]));
			rap.setNotaDoutoradoRecurso(parseLong(obj[i++]));
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setId(parseLong(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setDataRecurso(parseDate(obj[i++]));
			rap.getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			
			res.add(rap);
		}
		
		return res;
	}
	
	public List<RecursoAvaliacaoProposta> findByPrograma(long idPrograma){
		
		String sql = "SELECT recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA, " +
				 "		 tipo.ID_TP_AVALIACAO, " +
				 "		 tipo.NM_TP_AVALIACAO," +
				 "		 recursoProposta.IN_ALTERA_NOTA_MESTRADO, " +
				 "		 recursoProposta.VL_NOTA_MESTRADO_RECURSO, " +
				 "		 recursoProposta.IN_ALTERA_NOTA_DOUTORADO, " +
				 "		 recursoProposta.VL_NOTA_DOUTORADO_RECURSO, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA, " +
				 "		 fichaProposta.ID_FICHA_AVALIACAO_PREENCHIDA, " +
				 "		 proposta.ID_PROP_PROGRAMA, " +
				 "		 recurso.NR_RECURSO, " +
				 "		 recurso.AN_RECURSO, " +
				 "		 recurso.ST_RECURSO, " +
				 "		 recurso.ID_PERIODO_AVALIACAO, " +
				 "		 recurso.CD_PROCESSO_SEI, " +
				 "		 recurso.DT_RECURSO, " +
				 "		 recurso.TX_PARECER_COMISSAO, " +
				 "		 recurso.TX_PARECER_FINAL, " +
				 " 		 periodo.NM_PERIODO_AVALIACAO " +
				 "FROM PPG_AVALIACAO.RECURSO recurso " +
				 "  JOIN ppg_avaliacao.periodo_avaliacao periodo on periodo.id_periodo_avaliacao = recurso.id_periodo_avaliacao " +
				 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROPOSTA recursoProposta ON recursoProposta.ID_RECURSO_AVALIACAO_PROPOSTA = recurso.ID_RECURSO " +
				 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaProposta ON fichaProposta.ID_FICHA_AVALIACAO_PROPOSTA = recursoProposta.ID_FICHA_AVALIACAO_PROPOSTA " +
				 "	JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PROP_PROGRAMA = fichaProposta.ID_PROP_PROGRAMA " +
				 "  LEFT JOIN curso.curso_ppg curso on curso.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
				 "  LEFT JOIN ppg_gestao.programa_ppg ppg on ppg.id_programa = curso.id_programa " +
				 " WHERE proposta.id_programa = :idPrograma or curso.id_programa = :idPrograma ";
	
		Query q = em.createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		List<RecursoAvaliacaoProposta> res = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoProposta rap = new RecursoAvaliacaoProposta();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setAlteraNotaMestrado(parseBoolean(obj[i++]));
			rap.setNotaMestradoRecurso(parseLong(obj[i++]));
			rap.setAlteraNotaDoutorado(parseBoolean(obj[i++]));
			rap.setNotaDoutoradoRecurso(parseLong(obj[i++]));
			rap.getFichaProposta().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaProposta().getProposta().setId(parseLong(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setDataRecurso(parseDate(obj[i++]));
			rap.setParecerComissaoRecurso(parseString(obj[i++]));
			rap.setParecerFinalMerito(parseString(obj[i++]));
			rap.getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			
			res.add(rap);
		}
		
		return res;
	}	
}
