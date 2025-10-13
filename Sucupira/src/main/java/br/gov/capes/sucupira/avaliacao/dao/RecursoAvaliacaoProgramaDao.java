package br.gov.capes.sucupira.avaliacao.dao;

import static br.gov.capes.arq.util.ParserUtil.parseBoolean;
import static br.gov.capes.arq.util.ParserUtil.parseDate;
import static br.gov.capes.arq.util.ParserUtil.parseInteger;
import static br.gov.capes.arq.util.ParserUtil.parseLong;
import static br.gov.capes.arq.util.ParserUtil.parseString;

import java.util.ArrayList;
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
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecurso;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Stateless
public class RecursoAvaliacaoProgramaDao {

	@Inject
	private EntityManager em;
	
	public List<Recurso> findGeral(long num, int ano, StatusRecurso status, String processoSei, long ies, long idPrograma, String programa,
			long area, long modalidade, int nota, boolean altera, PaginacaoListagem paginacao){
		
		String sql = "SELECT recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA," +
					 "		 recursoPrograma.IN_ALTERA_NOTA," +
					 "		 recursoPrograma.VL_NOTA_RECURSO," +
					 "		 recursoPrograma.IN_DESCREDENCIA_DOUTORADO," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.NM_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG, " +
					 "		 ies.ID_INSTITUICAO_ENSINO," +
					 "		 ies.SG_INSTITUICAO_ENSINO," +
					 "		 pessoaIes.NM_PESSOA," +
					 "		 modalidade.ID_PROGRAMA_MODALIDADE," +
					 "		 modalidade.NM_PROGRAMA_MODALIDADE," +
					 "		 areaC.ID_AREA_CONHECIMENTO, " +
					 "		 areaA.ID_AREA_AVALIACAO, " +
					 "		 areaA.NM_AREA_AVALIACAO, " +
					 "		 recurso.NR_RECURSO, " +
					 "		 recurso.AN_RECURSO," +
					 "		 recurso.ST_RECURSO, " +
					 "		 recurso.ID_PERIODO_AVALIACAO, " +
					 "		 recurso.ID_TP_AVALIACAO, " +
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.DT_RECURSO, " +
					 "		 recurso.TX_PARECER_COMISSAO, " +
					 "		 recurso.TX_PARECER_FINAL, " +
					 "		 reconsideracao.VL_NOTA_MESTRADO_CTC " +
					 "   FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +
					 "  JOIN ppg_avaliacao.ficha_avaliacao_preenchida preenchimento ON fichaPrograma.id_ficha_avaliacao_preenchida = preenchimento.id_ficha_avaliacao_preenchida " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 "		AND programaIes.IN_IES_PRINCIPAL = :principal " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "  LEFT JOIN PPG_AVALIACAO.RECONSIDERACAO reconsideracao ON reconsideracao.ID_FICHA_AVALIACAO_PREENCHIDA = preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(num))
			sql += "	AND recurso.NR_RECURSO = :num ";
		if (ValidatorUtil.isNotEmpty(ano))
			sql += "	AND recurso.AN_RECURSO = :ano ";
		if (ValidatorUtil.isNotEmpty(status))
			sql += "	AND recurso.ST_RECURSO = :status ";
		if (ValidatorUtil.isNotEmpty(ies))
			sql += "	AND ies.ID_INSTITUICAO_ENSINO = :ies ";
		if (ValidatorUtil.isNotEmpty(area))
			sql += "	AND areaA.ID_AREA_AVALIACAO = :area ";
		if (ValidatorUtil.isNotEmpty(modalidade))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		if (ValidatorUtil.isNotEmpty(nota))
			sql += "	AND recursoPrograma.VL_NOTA_RECURSO = :nota ";
		if (altera)
			sql += "	AND recursoPrograma.IN_ALTERA_NOTA = :altera";
		if (ValidatorUtil.isNotEmpty(programa))
			sql += " AND  (" + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", ":programa")+
					"OR "+ SQLUtil.gerarLikeSemAcentos("programa.cd_programa_ppg", ":programa")+" )";
		if (ValidatorUtil.isNotEmpty(idPrograma))
			sql += " AND programa.ID_PROGRAMA = :idPrograma ";
		if (ValidatorUtil.isNotEmpty(processoSei))
			sql += " AND recurso.CD_PROCESSO_SEI LIKE :processoSei ";
		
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
		if (ValidatorUtil.isNotEmpty(nota))
			q.setParameter("nota", nota);
		if (altera)
			q.setParameter("altera", Boolean.TRUE);
		if (ValidatorUtil.isNotEmpty(programa))
			q.setParameter("programa", programa);
		if (ValidatorUtil.isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		if (ValidatorUtil.isNotEmpty(processoSei))
			q.setParameter("processoSei", "%"+processoSei+"%");
		
		if (paginacao != null){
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
				if (ValidatorUtil.isNotEmpty(nota))
					count.setParameter("nota", nota);
				if (altera)
					count.setParameter("altera", Boolean.TRUE);
				if (ValidatorUtil.isNotEmpty(programa))
					count.setParameter("programa", programa);
				if (ValidatorUtil.isNotEmpty(idPrograma))
					count.setParameter("idPrograma", idPrograma);
				if (ValidatorUtil.isNotEmpty(processoSei))
					count.setParameter("processoSei", "%"+processoSei+"%");
				
				paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
				q.setFirstResult(paginacao.getFirstResult());
				q.setMaxResults(paginacao.getMaxResult());
				
			}
		}
		
		List<Recurso> resultado = new ArrayList<Recurso>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoPrograma rap = new RecursoAvaliacaoPrograma();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setAlteraNota(parseBoolean(obj[i++]));
			rap.setNotaRecurso(parseLong(obj[i++]));
			rap.setDescredenciaDoutorado(parseBoolean(obj[i++]));
			rap.getFichaPrograma().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().getPrograma().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().getPrograma().setNome(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setCodigo(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setIesPrincipal(new InstituicaoEnsino(parseLong(obj[i++])));
			rap.getFichaPrograma().getPrograma().getIesPrincipal().setSgInstituicaoEnsino(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().getIesPrincipal().setNmPessoa(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			rap.getFichaPrograma().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			rap.getFichaPrograma().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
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
			rap.setVlNotaCtcMestrado(parseLong(obj[i++]));
			
			resultado.add(rap);
			
		}
		
		return resultado;
		
	}
	
	/**
	 * Retorna um mapa com o id da ficha como chave e o recurso da avaliação de programa na situação publicado, caso exista.
	 * @param idsFicha
	 * @return
	 */
	public Map<Long, RecursoAvaliacaoPrograma> findByFichas(List<Long> idsFicha){
		
		String sql = "SELECT recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA," +
					 "		 recursoPrograma.IN_ALTERA_NOTA," + 
					 "		 recursoPrograma.VL_NOTA_RECURSO," + 
					 "		 recursoPrograma.IN_DESCREDENCIA_DOUTORADO," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.NM_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG," +
					 "		 recurso.NR_RECURSO," +
					 "		 recurso.AN_RECURSO," +
					 "		 recurso.ID_PERIODO_AVALIACAO," +
					 "		 recurso.ID_TP_AVALIACAO," +
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.ST_RECURSO " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO" +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
					 "WHERE "+SQLUtil.gerarStringIn("recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA", idsFicha);
		
		Query q = em.createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		
		Map<Long, RecursoAvaliacaoPrograma> mapaRecurso = new HashMap<Long, RecursoAvaliacaoPrograma>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoPrograma rap = new RecursoAvaliacaoPrograma();
			rap.setId(parseLong(obj[i++]));
			rap.setAlteraNota(parseBoolean(obj[i++]));
			rap.setNotaRecurso(parseLong(obj[i++]));
			rap.setDescredenciaDoutorado(parseBoolean(obj[i++]));
			rap.setFichaPrograma(new FichaAvaliacaoPrograma());
			rap.getFichaPrograma().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			rap.getFichaPrograma().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().setPrograma(new Programa(parseLong(obj[i++])));
			rap.getFichaPrograma().getPrograma().setNome(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setCodigo(parseString(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			
			mapaRecurso.put(rap.getFichaPrograma().getId(), rap);
			
		}
		return mapaRecurso;
	}
	
	public RecursoAvaliacaoPrograma findByPeriodoPrograma(long idPeriodo, long idPrograma){
		String sql = "SELECT recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA," +
					 "       recursoPrograma.IN_ALTERA_NOTA, " + 
					 "       recursoPrograma.VL_NOTA_RECURSO, " +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.NM_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG," +
					 "		 recurso.NR_RECURSO," +
					 "		 recurso.AN_RECURSO," +
					 "		 recurso.ID_PERIODO_AVALIACAO," +
					 "		 recurso.ID_TP_AVALIACAO," +
					 "		 tpAvaliacao.nm_tp_avaliacao, "	+
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.ST_RECURSO " +
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO" +
					 "  JOIN PPG_AVALIACAO.tp_avaliacao tpAvaliacao ON tpAvaliacao.id_tp_avaliacao = recurso.ID_TP_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
					 "WHERE recurso.ID_PERIODO_AVALIACAO = :idPeriodo " +
					 "	AND programa.ID_PROGRAMA = :idPrograma";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idPeriodo", idPeriodo);
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoPrograma rap = new RecursoAvaliacaoPrograma();
			rap.setId(parseLong(obj[i++]));
			rap.setAlteraNota(parseBoolean(obj[i++]));
			rap.setNotaRecurso(parseLong(obj[i++]));
			rap.setFichaPrograma(new FichaAvaliacaoPrograma());
			rap.getFichaPrograma().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			rap.getFichaPrograma().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().setPrograma(new Programa(parseLong(obj[i++])));
			rap.getFichaPrograma().getPrograma().setNome(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setCodigo(parseString(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			
			return rap;
		}
		
		return null;
	}
	
	public RecursoAvaliacaoPrograma findById(long id){
		String sql = "SELECT recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA," +
				 "		 tipo.ID_TP_AVALIACAO, " +
				 "		 tipo.NM_TP_AVALIACAO," +
				 "		 recursoPrograma.IN_ALTERA_NOTA," +
				 "		 recursoPrograma.VL_NOTA_RECURSO," +
				 "		 recursoPrograma.IN_DESCREDENCIA_DOUTORADO," +
				 "		 fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
				 "		 fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA," +
				 "		 programa.ID_PROGRAMA," +
				 "		 recurso.NR_RECURSO, " +
				 "		 recurso.AN_RECURSO," +
				 "		 recurso.ST_RECURSO, " +
				 "		 recurso.ID_PERIODO_AVALIACAO, " +
				 "		 recurso.CD_PROCESSO_SEI, " +
				 "		 recurso.DT_RECURSO, " +
				 "		 recurso.TX_PARECER_COMISSAO, " +
				 "		 recurso.TX_PARECER_FINAL, " +
				 "		 recurso.DT_PUBLICACAO " +
				 "FROM PPG_AVALIACAO.RECURSO recurso " +
				 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tipo ON tipo.ID_TP_AVALIACAO = recurso.ID_TP_AVALIACAO " +
				 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO " +
				 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA " +
				 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
				 "WHERE recurso.ID_RECURSO = :id ";
	
		Query q = em.createNativeQuery(sql);
		q.setParameter("id", id);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoPrograma rap = new RecursoAvaliacaoPrograma();
			rap.inicializaDados();
			rap.setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setAlteraNota(parseBoolean(obj[i++]));
			rap.setNotaRecurso(parseLong(obj[i++]));
			rap.setDescredenciaDoutorado(parseBoolean(obj[i++]));
			rap.getFichaPrograma().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().getPrograma().setId(parseLong(obj[i++]));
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
	
	public void delete(RecursoAvaliacaoPrograma recurso){
		Session s = em.unwrap(Session.class);
		String sql = "DELETE FROM PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA WHERE ID_RECURSO_AVALIACAO_PROGRAMA = :id";
		s.createSQLQuery(sql).setParameter("id", recurso.getId()).executeUpdate();
		
	}
	
	
	public List<RecursoAvaliacaoPrograma> findByPrograma(long idPrograma) {
		String sql = "SELECT recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA," +
					 "       recursoPrograma.IN_ALTERA_NOTA, " + 
					 "       recursoPrograma.VL_NOTA_RECURSO, " +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA," +
					 "		 fichaPrograma.ID_FICHA_AVALIACAO_PREENCHIDA," +
					 "		 programa.ID_PROGRAMA," +
					 "		 programa.NM_PROGRAMA," +
					 "		 programa.CD_PROGRAMA_PPG," +
					 "		 recurso.NR_RECURSO," +
					 "		 recurso.AN_RECURSO," +
					 "		 recurso.ID_PERIODO_AVALIACAO," +
					 "		 recurso.ID_TP_AVALIACAO," +
					 "		 tpAvaliacao.nm_tp_avaliacao, "	+
					 "		 recurso.CD_PROCESSO_SEI, " +
					 "		 recurso.ST_RECURSO, " +
					 " 		 periodo.NM_PERIODO_AVALIACAO " +	
					 "FROM PPG_AVALIACAO.RECURSO recurso " +
					 " JOIN ppg_avaliacao.periodo_avaliacao periodo on periodo.id_periodo_avaliacao = recurso.id_periodo_avaliacao " +
					 "	JOIN PPG_AVALIACAO.RECURSO_AVALIACAO_PROGRAMA recursoPrograma ON recursoPrograma.ID_RECURSO_AVALIACAO_PROGRAMA = recurso.ID_RECURSO" +
					 "  JOIN PPG_AVALIACAO.tp_avaliacao tpAvaliacao ON tpAvaliacao.id_tp_avaliacao = recurso.ID_TP_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROGRAMA fichaPrograma ON fichaPrograma.ID_FICHA_AVALIACAO_PROGRAMA = recursoPrograma.ID_FICHA_AVALIACAO_PROGRAMA" +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = fichaPrograma.ID_PROGRAMA " +
					 "WHERE programa.ID_PROGRAMA = :idPrograma";	
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		List<RecursoAvaliacaoPrograma> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			RecursoAvaliacaoPrograma rap = new RecursoAvaliacaoPrograma();
			rap.setId(parseLong(obj[i++]));
			rap.setAlteraNota(parseBoolean(obj[i++]));
			rap.setNotaRecurso(parseLong(obj[i++]));
			rap.setFichaPrograma(new FichaAvaliacaoPrograma());
			rap.getFichaPrograma().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			rap.getFichaPrograma().getPreenchimentoFicha().setId(parseLong(obj[i++]));
			rap.getFichaPrograma().setPrograma(new Programa(parseLong(obj[i++])));
			rap.getFichaPrograma().getPrograma().setNome(parseString(obj[i++]));
			rap.getFichaPrograma().getPrograma().setCodigo(parseString(obj[i++]));
			rap.setNumero(parseLong(obj[i++]));
			rap.setAno(parseInteger(obj[i++]));
			rap.setPeriodoAvaliacao(new PeriodoAvaliacao());
			rap.getPeriodoAvaliacao().setId(parseLong(obj[i++]));
			rap.setTipoAvaliacao(new TipoAvaliacao(parseLong(obj[i++])));
			rap.getTipoAvaliacao().setNmTipoAvaliacao(parseString(obj[i++]));
			rap.setNumeroProcessoSei(parseString(obj[i++]));
			rap.setStatusRecurso(StatusRecurso.valueOf(parseString(obj[i++])));
			rap.getPeriodoAvaliacao().setNmPeriodoAvaliacao(parseString(obj[i++]));
			
			resultado.add(rap);
		}
		
		return resultado;
	}
	
}
