package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RacaCor;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.BolsasPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dto.ColetaBolsaAnoIes;
import br.gov.capes.sucupira.coletaonline.dto.ColetaDiscenteBolsaAnoIes;
import br.gov.capes.sucupira.coletaonline.dto.SituacaoAddDiscenteDto;
import br.gov.capes.sucupira.coletaonline.dto.SituacaoAddDiscenteDto;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.lattes.util.LattesUtil;

/**
 * Responsável realizar as consultas que diz respeito aos discentes
 * 
 * @author Thalisson Muriel
 *
 */
public class DiscenteDao extends GenericDao{
	
	private static final long serialVersionUID = 3730071888298783933L;

	/* Filtro da situação do discente em um determinado ANO */
	public static String FILTRO_SITUACAO_ANO = 	" AND dsc_ano.dh_cadastro = ( " +
												" 	SELECT max(sit_ano.dh_cadastro) as max_dh_cadastro " +
												" 	FROM ppg_online.discente_situacao_curso sit_ano  " +
												" 	WHERE ( EXTRACT(YEAR FROM sit_ano.dt_situacao) <= :ano ) " + 	
												" 	AND discente.id_discente = sit_ano.id_discente " +
												" ) ";
	
	/* Filtro da situação do discente em um determinada DATA */
	public static String FILTRO_SITUACAO_DATA = 	" AND dsc_ano.dh_cadastro = ( " +
												" 	SELECT max(sit_ano.dh_cadastro) as max_dh_cadastro " +
												" 	FROM ppg_online.discente_situacao_curso sit_ano  " +
												" 	WHERE ( sit_ano.dt_situacao <= :dataConsulta ) " + 	
												" 	AND discente.id_discente = sit_ano.id_discente " +
												" ) ";
	
	public static String FILTRO_SITUACAO_ANO_IES = " AND dis_ies.dh_inicio = ( " +
													" SELECT max(sit_ano_ies.dh_inicio) as max_dh_inicio_ies "+
												 	" FROM ppg_online.discente_ies sit_ano_ies "+
												 	" WHERE ( EXTRACT(YEAR FROM sit_ano_ies.dh_inicio) <= :ano ) " +
												 	" AND discente.id_discente = sit_ano_ies.id_discente " +
												   " ) ";
	
	public static String FILTRO_SITUACAO_PERIODO_IES = " AND dis_ies.dh_inicio = ( " +
													   " SELECT max(sit_ano_ies.dh_inicio) as max_dh_inicio_ies "+
													   " FROM ppg_online.discente_ies sit_ano_ies "+
													   " WHERE sit_ano_ies.dh_inicio BETWEEN :dataInicial AND :dataFinal " +
            										   " AND discente.id_discente = sit_ano_ies.id_discente " +
													   " ) ";

	/* Retorna a matricula do discente até aquele ano */
	public static String FILTRO_MATRICULA_ANO = 	" AND dsc_matricula.dh_cadastro = ( " +
													" 	SELECT max(sit_ano_matricula.dh_cadastro) as max_dh_cadastro_matri " +
													" 	FROM ppg_online.discente_situacao_curso sit_ano_matricula  " +
													" 	WHERE ( EXTRACT(YEAR FROM sit_ano_matricula.dt_situacao) <= :ano ) " + 	
													" 	AND sit_ano_matricula.ID_TP_DISCENTE_SITUACAO = " + DiscenteSituacao.MATRICULADO +
													" 	AND discente.id_discente = sit_ano_matricula.id_discente " +
													" ) ";
	

	/**
	 * Método que retorna um mapa com o id do curso como chave e a quantidade de discentes ativos no curso como valor.
	 * @param ano
	 * @param idsCursos
	 * @return
	 */
	public Map<Long, Long> findDiscenteAtivoByCursos(int ano, List<Long> idsCursos){
		
		String sql =	" SELECT COUNT(discente.id_discente), discente.id_curso " +
				 		
				 		" FROM ppg_online.discente discente " +

				 		" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente "+
				 		
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						//Situação atual do discente
						" JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso " +
						" JOIN ppg_online.tp_situacao_discente sit_discente ON sit_curso.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao " +

						" WHERE discente.dh_exclusao IS NULL " +
						FILTRO_SITUACAO_ANO + 
						FILTRO_SITUACAO_ANO_IES + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   ) " +
						" AND " + SQLUtil.gerarStringInPersistDB("discente.id_grau_academico", GrauAcademico.getGrausPosGraduacao()) +
						" AND " + SQLUtil.gerarStringIn("discente.id_curso", idsCursos) +
						" GROUP BY discente.id_curso ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<Long, Long> mapaDiscentesAtivosCurso = new HashMap<Long, Long>();
		
		for(Object[] obj: result){
			int i = 0;
			Long quantDiscentes = ((BigDecimal)obj[i++]).longValue();
			Long idCurso = ((BigDecimal)obj[i++]).longValue();
			mapaDiscentesAtivosCurso.put(idCurso, quantDiscentes);
		}
		
		if(isEmpty(mapaDiscentesAtivosCurso))
			return null;
		
		return mapaDiscentesAtivosCurso;
	}
	
	/**
	 * Responsável por retornar todos os orientadores de um discente em um determinado programa
	 * 
	 * @param idDiscente
	 * @param idPrograma
	 * @return
	 */
	public List<Orientacao> findOrientadores(long idDiscente){
		String hql = 	" SELECT orientador.id, orientador.inicio, orientador.fim, " +
						" orientador.inPrincipal, orientador.relacionamentoDiscente.id, relacionamentoOrientador.id, " +
						" pessoa.nmPessoa, tipoRelacionamento.id " +
						" FROM Orientacao orientador " +
						" JOIN orientador.discente discente " +
						" JOIN orientador.relacionamentoOrientador relacionamentoOrientador " +
						" JOIN relacionamentoOrientador.subPapel subPapel " +
						" JOIN relacionamentoOrientador.tipoRelacionamento tipoRelacionamento " +
						" JOIN subPapel.pessoa pessoa " +
						" WHERE discente.id = :idDiscente " +
						" ORDER BY orientador.inicio DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		
		List<Orientacao> orientacoes = new ArrayList<Orientacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Orientacao o = new Orientacao();
			o.setDiscente(new Discente());
			o.setRelacionamentoDiscente(new RelacionamentoPessoa());
			
			o.getDiscente().setId(idDiscente);
			
			o.setId((Long)obj[i++]);
			o.setInicio((Date)obj[i++]);
			o.setFim((Date)obj[i++]);
			o.setInPrincipal((Boolean)obj[i++]);
			o.getRelacionamentoDiscente().setId((Long)obj[i++]);
			o.getRelacionamentoOrientador().setId((Long)obj[i++]);
			o.getRelacionamentoOrientador().setTipoRelacionamento(new TipoRelacionamentoPessoa());
			o.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
			o.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
			o.getRelacionamentoOrientador().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			o.getRelacionamentoOrientador().getTipoRelacionamento().setId((Long)obj[i++]);
			
			orientacoes.add(o);
		}
		return orientacoes;
	}
	
	/**
	 * 
	 * @param idIes
	 * @param idPrograma
	 * @param nomeDiscente
	 * @param idGrauAcademico
	 * @param idGrauAcademicoExcluir
	 * @param idSituacao
	 * @param idMinterDinter
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public LinkedHashMap<Long, LinkedHashMap<Long, LinkedHashSet<BolsasPessoa>>> findGeralMap(long idIes, long idPrograma, String nomeDiscente, long idGrauAcademico, long idGrauAcademicoExcluir, long idSituacao, long idMinterDinter, int ano, PaginacaoListagem paginacao){
		LinkedHashMap<Long, LinkedHashMap<Long, LinkedHashSet<BolsasPessoa>>> map = new LinkedHashMap<Long, LinkedHashMap<Long, LinkedHashSet<BolsasPessoa>>>();
		
		List<Discente> discentes = findGeral(idIes, idPrograma, nomeDiscente, idGrauAcademico, idGrauAcademicoExcluir, idSituacao, idMinterDinter, ano, null, null, null, paginacao);
		
		for(Discente d : discentes){
			BolsasPessoa bolsaPessoa = new BolsasPessoa();
			bolsaPessoa.inicializaDados();
			
			bolsaPessoa.setPessoa(d.getPessoaFisica());
			
			if(!map.containsKey(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()))
				map.put(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), new LinkedHashMap<Long, LinkedHashSet<BolsasPessoa>>());
			
			if(!map.get(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()).containsKey(d.getPrograma().getId()))
				map.get(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()).put(d.getPrograma().getId(), new LinkedHashSet<BolsasPessoa>());
			
			map.get(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()).get(d.getPrograma().getId()).add(bolsaPessoa);
		}
		
		return map;
	}
	
	/**
	 * Responsável por realizar uma consulta geral dos {@link Discente}
	 * @param idIes
	 * @param idPrograma
	 * @param nomeDiscente
	 * @param idGrauAcademico
	 * @param idGrauAcademicoExcluir
	 * @param idSituacao
	 * @param idMinterDinter
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public List<Discente> findGeral(Long idIes, Long idPrograma, String nomeDiscente, Long idGrauAcademico, Long idGrauAcademicoExcluir, Long idSituacao, 
			Long idMinterDinter, int ano, List<Long> idsPessoa, Date dataInicioMatricula, Date dataFimMatricula, PaginacaoListagem paginacao){

		boolean whereIes = (idIes != null && idIes > 0);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0);
		boolean whereDiscente = (nomeDiscente != null && !nomeDiscente.isEmpty());
		boolean whereGrauAcademico = (idGrauAcademico != null && idGrauAcademico > 0);
		boolean whereGrauAcademicoExcluir = (idGrauAcademicoExcluir != null && idGrauAcademicoExcluir > 0);
		boolean whereSituacao = (idSituacao != null && idSituacao > 0);
		boolean whereMinterDinter = (idMinterDinter != null && idMinterDinter > 0);
		boolean whereMatricula = ValidatorUtil.isNotEmpty(dataInicioMatricula) || ValidatorUtil.isNotEmpty(dataFimMatricula);
		
		String select =	" SELECT DISTINCT dis_ies.ID_DISCENTE_IES , ies.id_instituicao_ensino, pessoa_ies.nm_pessoa as nm_ies, ies.sg_instituicao_ensino, " +
						" programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, " +
				 		" discente.id_discente, dis_ies.id_discente_legado, " +
				 		" pess_discente.id_pessoa as id_pessoa_discente, pess_discente.nm_pessoa as nm_discente, " +
				 		" grau.id_grau_academico, grau.nm_grau_academico, " +
				 		" sit_discente_ano.nm_tp_discente_situacao, sit_discente_ano.cd_valor, " +
				 		" sit_discente.nm_tp_discente_situacao as nm_sit_atual, sit_discente.cd_valor as cd_sit_atual, sit_discente.ID_TP_DISCENTE_SITUACAO " ;

		String sql =	" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa " +
		
						//nível, Instituição de Ensino
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
						" JOIN corporativo.instituicao_ensino ies ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
						
						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
//						" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON rel_pessoa.id_relacionamento = ocorrencia.id_relacionamento " +
						" JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pess_discente on pess_discente.id_pessoa = sub.id_pessoa " +
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						//Situação atual do discente
						" JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso " +
						" JOIN ppg_online.tp_situacao_discente sit_discente ON sit_curso.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao ";
						
		if(whereMatricula) {
			sql +=  	" JOIN ppg_online.discente_situacao_curso    sitMatriculado ON sitMatriculado.id_discente = discente.id_discente " + 
						" JOIN ppg_online.tp_situacao_discente       sit_mat ON sit_mat.id_tp_discente_situacao = sitMatriculado.id_tp_discente_situacao " + 
						" AND sitMatriculado.id_tp_discente_situacao =  " + DiscenteSituacao.MATRICULADO;
		}
		
			sql +=  " WHERE discente.dh_exclusao IS NULL ";
		
		if(!whereMatricula) {
			sql +=			FILTRO_SITUACAO_ANO + 
							FILTRO_SITUACAO_ANO_IES +
							" AND ( " +
							" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
							"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
							"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
							"		   ) " + 
							" ) ";
		}
		
		if(whereMinterDinter)
			sql += " AND discente.id_minter_dinter = :idMinterDinter ";
			
		if(whereIes)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql += " AND discente.id_programa = :idPrograma ";
		
		if(whereDiscente)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pess_discente.nm_pessoa", ":nomeDiscente") + " ";
		
		if(whereGrauAcademico)
			sql += " AND discente.id_grau_academico = :idGrauAcademico ";
		
		if(whereGrauAcademicoExcluir)
			sql += " AND discente.id_grau_academico <> :idGrauAcademicoExcluir ";
		
		if(whereSituacao)
			sql += " AND sit_discente_ano.id_tp_discente_situacao = :idSituacao ";
		
		if(whereMatricula && ValidatorUtil.isNotEmpty(dataInicioMatricula) && ValidatorUtil.isNotEmpty(dataFimMatricula)) {
			sql += " AND sitMatriculado.dt_situacao >= :dataInicioMatricula " + 
				   " AND sitMatriculado.dt_situacao <= :dataFimMatricula " + 
				   " and dsc_ano.ID_DISCENTE_SITUACAO_CURSO = sitmatriculado.ID_DISCENTE_SITUACAO_CURSO";
		} else if(whereMatricula && (ValidatorUtil.isNotEmpty(dataInicioMatricula) && ValidatorUtil.isEmpty(dataFimMatricula))) {
			sql += " AND sitMatriculado.dt_situacao >= :dataInicioMatricula " +
					" and dsc_ano.ID_DISCENTE_SITUACAO_CURSO = sitmatriculado.ID_DISCENTE_SITUACAO_CURSO";
		} else if(whereMatricula && (ValidatorUtil.isEmpty(dataInicioMatricula) && ValidatorUtil.isNotEmpty(dataFimMatricula))) {
			sql += " AND sitMatriculado.dt_situacao <= :dataFimMatricula " +
					" and dsc_ano.ID_DISCENTE_SITUACAO_CURSO = sitmatriculado.ID_DISCENTE_SITUACAO_CURSO";
		}
		
		sql += " ORDER  BY pessoa_ies.nm_pessoa ASC, programa.nm_programa ASC, pess_discente.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		if(!whereMatricula) {
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
			q.setParameter("ano", ano);
		}
		
		if(whereMinterDinter)
			q.setParameter("idMinterDinter", idMinterDinter);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereDiscente)
			q.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
		
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(whereGrauAcademicoExcluir)
			q.setParameter("idGrauAcademicoExcluir", idGrauAcademicoExcluir);
		
		if(whereSituacao)
			q.setParameter("idSituacao", idSituacao);
		
		if(ValidatorUtil.isNotEmpty(dataInicioMatricula))
			q.setParameter("dataInicioMatricula", dataInicioMatricula);
			
		if(ValidatorUtil.isNotEmpty(dataFimMatricula))
			q.setParameter("dataFimMatricula", dataFimMatricula);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count( distinct discente.id_discente)  " + sql);
			if(!whereMatricula) {
				count.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
				count.setParameter("ano", ano);
			}

			if(whereMinterDinter)
				count.setParameter("idMinterDinter", idMinterDinter);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereDiscente)
				count.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
			
			if(whereGrauAcademico)
				count.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(whereGrauAcademicoExcluir)
				count.setParameter("idGrauAcademicoExcluir", idGrauAcademicoExcluir);
			
			if(whereSituacao)
				count.setParameter("idSituacao", idSituacao);
			
			if(ValidatorUtil.isNotEmpty(dataInicioMatricula))
				count.setParameter("dataInicioMatricula", dataInicioMatricula);
				
			if(ValidatorUtil.isNotEmpty(dataFimMatricula))
				count.setParameter("dataFimMatricula", dataFimMatricula);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<Discente> discentes = new ArrayList<Discente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			Discente d = new Discente();
			int j = 0;
			
			d.inicializarVariaveis();
			d.getAssociacaoIesDiscenteAtual().setId(parseLong(obj[j++]));
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setId(((BigDecimal)obj[j++]).longValue());
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
			
			d.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			d.getPrograma().setNome((String)obj[j++]);
			d.getPrograma().setCodigo((String)obj[j++]);
			
			d.setId(((BigDecimal)obj[j++]).longValue());
			
			BigDecimal idDiscenteLegado = (BigDecimal)obj[j++]; 
			d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(idDiscenteLegado != null ? idDiscenteLegado.longValue() : null);
			
			d.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			String nomePessoa = (String)obj[j++];
			d.getPessoaFisica().setId(d.getPessoa().getId());
			d.getPessoaFisica().setNmPessoa(nomePessoa);
			d.getPessoa().setNmPessoa(nomePessoa);
			
			d.getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
			d.getGrauAcademico().setNome((String)obj[j++]);
			
			d.getSituacao().setDenominacao((String)obj[j++]);
			d.getSituacao().setCodigoValor(((Character)obj[j++]));
			
			d.getSituacaoAtual().getDiscenteSituacao().setDenominacao((String)obj[j++]);
			d.getSituacaoAtual().getDiscenteSituacao().setCodigoValor(((Character)obj[j++]));
			d.getSituacaoAtual().getDiscenteSituacao().setId(((BigDecimal)obj[j++]).longValue());
			
			discentes.add(d);
		}
		
		return discentes;
	}
	
	/**
	 * Método que retorna a quantidade de discentes existentes numa lista de programas de uma instituição de ensino, com base no ano passado como parâmetro.
	 * @param idIes
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public Long getQuantidadeDiscenteByPrograma(Long idIes, List<Long> idPrograma, int ano){
		
		boolean whereIes = (idIes != null && idIes > 0);
		
		String sql =	" SELECT Count(*)  from (" +
				" SELECT distinct discente.id_discente " +
				" FROM ppg_online.discente discente " +
				" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " + 
				" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa " +
				" JOIN corporativo.relacionamento_pessoa rel_pessoa ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
				" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON rel_pessoa.id_relacionamento = ocorrencia.id_relacionamento " +
				" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
				" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
				" JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso " +
				" JOIN ppg_online.tp_situacao_discente sit_discente ON sit_curso.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao " +
				" WHERE discente.dh_exclusao IS NULL " +
				" AND ocorrencia.dt_fim_relacionamento IS NULL " +
				FILTRO_SITUACAO_ANO + 
				FILTRO_SITUACAO_ANO_IES +
				" AND ( " +
				" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
				"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
				"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
				"		   ) " + 
				" ) ";
				
		if(whereIes)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		sql += " AND " + SQLUtil.gerarStringIn("discente.id_programa", idPrograma) ;
		sql += " ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		q.setParameter("ano", ano);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	/**
	 * Verifica se existe outro {@link Discente} ativo com o mesmo relacionamento
	 * 
	 * @param idRelPessoa
	 * @return
	 */
	public boolean existeOutroDiscente(long idDiscente, long idRelacionamento, long idPrograma, boolean ativo){
		
		String hql =	" SELECT count(DISTINCT d.id) " +
						" FROM Discente d " +
						" JOIN d.situacaoAtual situacaoAtual " +
						" JOIN situacaoAtual.discenteSituacao discenteSituacao " +
						" WHERE d.associacaoIesDiscenteAtual.relacionamento.id = :idRelacionamento ";
		//TODO
		if(idDiscente > 0)
			hql += " AND d.id <> :idDiscente ";
		
		if(idPrograma > 0)
			hql += " AND d.programa.id = :idPrograma ";
		
		if(ativo)
			hql += " AND discenteSituacao.codigoValor = :codEntrada ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamento", idRelacionamento);

		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(ativo)
			q.setParameter("codEntrada", DiscenteSituacao.COD_ENTRADA);
		
		Long count = (Long) q.getSingleResult();
		
		if(idDiscente > 0 || ativo)
			return count.longValue() > 0;
		
		return count.longValue() > 1;
	}
	
	public Map<Long, List<DiscenteSituacaoCurso>> findByPessoaPrograma(Long idPessoa, Long idPrograma){
		
		String sql = " SELECT discente.ID_GRAU_ACADEMICO, sit.ID_TP_DISCENTE_SITUACAO, sit.DT_SITUACAO, tpSit.cd_valor " +
					 " FROM PPG_ONLINE.DISCENTE discente " +
					 " JOIN PPG_ONLINE.DISCENTE_IES discIes ON discIes.ID_DISCENTE = discente.ID_DISCENTE " +
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relPessoa ON discIes.ID_RELACIONAMENTO = relPessoa.ID_RELACIONAMENTO " +
					 " JOIN CORPORATIVO.PAPEL_PESSOA papel ON relPessoa.ID_SUB_PAPEL = papel.ID_PAPEL_PESSOA " +
					 " JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO sit ON sit.ID_DISCENTE = discente.ID_DISCENTE " +
					 " LEFT JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSit ON sit.ID_TP_DISCENTE_SITUACAO = tpSit.ID_TP_DISCENTE_SITUACAO " +
					 " WHERE papel.ID_PESSOA = :idPessoa " +
					 " AND discente.ID_PROGRAMA = :idPrograma " +
					 " ORDER BY sit.DT_SITUACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, List<DiscenteSituacaoCurso>> mapa = new HashMap<>();
		for (Object[] obj : lista){
			
			int i = 0;
			
			Long idGrau = parseLong(obj[i++]);
			DiscenteSituacaoCurso sit = new DiscenteSituacaoCurso();
			sit.setDiscenteSituacao(new DiscenteSituacao(parseLong(obj[i++])));
			sit.setData(parseDate(obj[i++]));
			sit.getDiscenteSituacao().setCodigoValor(parseCharacter(obj[i++]));
			
			if (!mapa.containsKey(idGrau))
				mapa.put(idGrau, new ArrayList<DiscenteSituacaoCurso>());
			
			mapa.get(idGrau).add(sit);
		}
		
		return mapa;
	}
	
	/**
	 * Encontra o {@link Discente} baseado no relacionamento pessoa, programa e nível acadêmico
	 * 
	 * @param idRelPessoa
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public Discente findByRelPessoaProgramaGrauAcademico(Long idRelPessoa, Long idPessoa, Long idPrograma, Long idGrauAcademico){
		String hql = " SELECT discente.id, discente.dataExclusao, discente.dataCadastro, relPessoa.id, situacao.id, situacao.codigoValor " +
					 " FROM Discente discente " +
					 " JOIN discente.programa programa " +
					 " JOIN discente.associacaoIesDiscenteAtual disIes " +
					 " JOIN disIes.relacionamento relPessoa " +
					 " JOIN relPessoa.subPapel.pessoa pess " +
					 " LEFT JOIN discente.situacaoAtual situacaoAtual " +
					 " LEFT JOIN situacaoAtual.discenteSituacao situacao " +
					 " WHERE 1=1 "+
					 " AND programa.id = :idPrograma ";
		
		if(idRelPessoa!=null)
			hql+=" AND relPessoa.id = :idRelPessoa ";
					 
		if(idPessoa!=null)
			hql+=" AND pess.id = :idPessoa ";
		
		if(idGrauAcademico != null)
			hql += " AND discente.grauAcademico.id = :idGrauAcademico ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		q.setParameter("idPrograma", idPrograma);

		if(idRelPessoa!=null)
			q.setParameter("idRelPessoa", idRelPessoa);
		
		if(idPessoa!=null)
			q.setParameter("idPessoa", idPessoa);
		
		if(idGrauAcademico != null)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Discente d = new Discente();
			d.setSituacao(new DiscenteSituacao());
			
			d.setId((Long)obj[i++]);
			d.setDataExclusao((Date)obj[i++]);
			d.setDataCadastro((Date)obj[i++]);
			d.setRelacionamentoPessoa(new RelacionamentoPessoa((Long)obj[i++]));
			if(obj[i] != null){
				d.getSituacao().setId((Long)obj[i++]);
				d.getSituacao().setCodigoValor((Character)obj[i++]);
			}
			
			return d;
		}
		
		return null;
	}
	
	/**
	 * Retorna todos os {@link Discente} que tenham a pessoa, programa e grau acadêmico 
	 * passados como parâmetro
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	public List<Discente> findByPessoaProgramaGrauAcademico(long idPessoa, long idPrograma, long idGrauAcademico){
		String hql = " SELECT distinct discente.id, relPessoa.id, grau.id, ies.sgInstituicaoEnsino, ies.nmPessoa, situacaoAtual " +
					 " FROM Discente discente " +
					 " JOIN discente.situacaoAtual situacaoAtual " +
					 " JOIN discente.programa programa " +
					 " JOIN discente.associacaoIesDiscenteAtual.relacionamento relPessoa " +
					 " JOIN discente.associacaoIesDiscenteAtual.instituicaoEnsino ies " +
					 " JOIN relPessoa.subPapel subPapel " +
					 " JOIN relPessoa.relacionamentosOcorrencia relOcorrencia " +
					 " JOIN discente.grauAcademico grau " +
					 " WHERE subPapel.pessoa.id = :idPessoa " +
					 " AND programa.id = :idPrograma ";
		
		if(idGrauAcademico > 0)
			hql += " AND discente.grauAcademico.id = :idGrauAcademico ";
		
		hql += " ORDER BY situacaoAtual.data desc";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		if(idGrauAcademico > 0)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		List<Discente> discentes = new ArrayList<Discente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Discente d = new Discente();
			d.setId((Long)obj[i++]);
			d.getRelacionamentoPessoa().setId((Long)obj[i++]);
			d.setGrauAcademico(new GrauAcademico());
			d.getGrauAcademico().setId((Long)obj[i++]);
			d.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino());
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			d.setSituacaoAtual((DiscenteSituacaoCurso) (obj[i++]));
			
			discentes.add(d);
		}
		
		return discentes;
	}
	
	/**
	 * Retorna todos os {@link Discente} que tenham a pessoa, programa e grau acadêmico 
	 * passados como parâmetro
	 * 
	 * @param idPessoa
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @return
	 */
	
	public List<Discente> findByPessoaProgramaGrauAcad(long idPessoa, long idPrograma){
		String sql = " SELECT pd.ID_PESSOA, ppg.CD_PROGRAMA_SNPG, "
				+    " d.ID_DISCENTE, grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO, pd.NM_PESSOA, "
				+    " st.ID_TP_DISCENTE_SITUACAO, tp.NM_TP_DISCENTE_SITUACAO, "
				+    " EXTRACT( YEAR FROM st.DT_SITUACAO) AS ANO_SITUACAO, st.DT_SITUACAO"
				+    " FROM PPG_ONLINE.DISCENTE d "
				+    " JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = d.ID_PROGRAMA "
				+    " JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO st ON st.ID_DISCENTE_SITUACAO_CURSO = d.ID_DISCENTE_SIT_CURSO_ATUAL "
				+    " JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = d.ID_GRAU_ACADEMICO "
				+    " JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tp  ON tp.ID_TP_DISCENTE_SITUACAO = st.ID_TP_DISCENTE_SITUACAO "
				+    " JOIN PPG_ONLINE.DISCENTE_IES dies ON dies.ID_DISCENTE = d.ID_DISCENTE "
				+    " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = dies.ID_RELACIONAMENTO "
				+    " JOIN CORPORATIVO.PAPEL_PESSOA papel ON papel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL "
				+    " JOIN CORPORATIVO.PESSOA pd ON pd.ID_PESSOA = papel.ID_PESSOA "
				+    " WHERE 1=1 "
				+    " AND pd.ID_PESSOA = :idPessoa "
				+    " AND ppg.ID_PROGRAMA = :idPrograma "
				+    " ORDER BY pd.NM_PESSOA, st.ID_DISCENTE_SITUACAO_CURSO, st.ID_TP_DISCENTE_SITUACAO, grau.NM_GRAU_ACADEMICO  ";
		
        Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		List<Discente> discentes = new ArrayList<Discente>();
		
		List<Object[]> lista = q.getResultList();
		
		
		for (Object[] row : lista) {
		    Discente d = new Discente();
		    long identificadorPessoa = ((BigDecimal) row[0]).longValue();
		    d.getRelacionamentoPessoa().getSubPapel().setPessoaFisica(new PessoaFisica());
		    d.getRelacionamentoPessoa().getSubPapel().getPessoaFisica().setId(identificadorPessoa);
		    d.setPrograma(new Programa());
		    d.getPrograma().setCodigo((String)row[1]);
		    d.setId(((BigDecimal) row[2]).longValue());
		    d.setGrauAcademico(new GrauAcademico());
		    d.getGrauAcademico().setId(((BigDecimal) row[3]).longValue());
		    d.getGrauAcademico().setNome((String)row[4]);
		    d.getRelacionamentoPessoa().getSubPapel().getPessoaFisica().setNmPessoa((String)row[5]);
		    d.setIdTpDiscenteSituacao(((BigDecimal) row[6]).longValue());
		    d.setNmTpDiscenteSituacao((String)row[7]);
		    d.setSitAtual(d.getIdTpDiscenteSituacao());
		    d.setAno_situacao(((BigDecimal) row[8]).longValue());
		    d.setDataSituacao((Date)row[9]);
		    discentes.add(d);
		}
		
		
		
		return discentes;
	}
	
	
	/**
	 * Responsável por recuperar os {@link Discente} de acordo com o nome/cpf, o programa e um array de situaçães que não devem estar
	 * @param cpfNome
	 * @param idPrograma
	 * @param trazerInativos
	 * @param ano
	 * @param dataConsulta
	 * @param idIes
	 * @return
	 */
	public List<Discente> findByPessoaProgramaAnoIes(String cpfNome, long idPrograma, boolean trazerInativos, int ano, Date dataConsulta, Long idIes) {
		
		boolean wherePrograma = (idPrograma > 0);
		boolean whereIes = (idIes != null && idIes > 0);
		boolean whereDiscente = (cpfNome != null && !cpfNome.isEmpty());
		boolean whereAno = (ano > 0);
		boolean whereDataConsulta = (dataConsulta != null);
		
		String sql =	" SELECT DISTINCT pess_discente.nm_pessoa, pess_discente.id_pessoa, " +
				 		" discente.id_discente, " +
				 		" grau.id_grau_academico, grau.nm_grau_academico, " +
				 		" rel_pessoa.id_relacionamento, sub.id_papel_pessoa, " +
				 		" ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +	
				 		" sit_discente_ano.nm_tp_discente_situacao "+

						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente" +
		
						//nível, Instituição de Ensino
						" JOIN corporativo.grau_academico grau ON discente.id_grau_academico = grau.id_grau_academico " +
						" JOIN corporativo.instituicao_ensino ies ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
						" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON rel_pessoa.id_relacionamento = ocorrencia.id_relacionamento " +
						" JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pess_discente on pess_discente.id_pessoa = sub.id_pessoa " +
						
						//Situação atual do discente
						" JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso " +
						
						" WHERE discente.dh_exclusao IS NULL ";
		
		if(!trazerInativos){
			if(whereAno){
				
				sql+=FILTRO_SITUACAO_ANO;
				sql+=FILTRO_SITUACAO_ANO_IES;
				sql +=  " AND ( " +
						" 		(EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " +
						"		) " +
						" ) ";
			}else if(whereDataConsulta){
				sql+=FILTRO_SITUACAO_DATA;
				//TODO Implementar o filtro por data no período
				sql += " AND ( " +
						" 		( dsc_ano.dt_situacao = :dataConsulta " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND  dsc_ano.dt_situacao <= :dataConsulta " +
						"		   ) " +
						"		) " +
						" ) ";
			}
		}

		if(wherePrograma)
			sql += " AND discente.id_programa = :idPrograma ";
		
		if(whereIes)
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if(whereDiscente)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pess_discente.nm_pessoa", ":cpfNome") + " ";
		
		sql += "ORDER BY pess_discente.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("cpfNome", "%"+cpfNome.toUpperCase()+"%");
		
		if(!trazerInativos){
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
			if(whereAno)
				q.setParameter("ano", ano);
			else if(whereDataConsulta)
				q.setParameter("dataConsulta", dataConsulta);
		}
			
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Discente> discentes = new ArrayList<Discente>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			Discente d = new Discente();
			d.setRelacionamentoPessoa(new RelacionamentoPessoa());
			d.setPapelPessoa(new PapelPessoa());
			d.getPapelPessoa().setPessoa(new PessoaFisica());
			d.setGrauAcademico(new GrauAcademico());	
	
			d.getPessoa().setNmPessoa((String)obj[i++]);			
			d.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			d.setId(((BigDecimal)obj[i++]).longValue());
			d.getGrauAcademico().setId(((BigDecimal)obj[i++]).longValue());
			d.getGrauAcademico().setNome((String)obj[i++]);
			d.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			d.getPapelPessoa().setId(((BigDecimal)obj[i++]).longValue());

			InstituicaoEnsino ies = new InstituicaoEnsino();				
			
			ies.setId(((BigDecimal)obj[i++]).longValue());
			ies.setSgInstituicaoEnsino((String)obj[i++]);			
			
			d.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(ies);	
			
			d.getSituacao().setDenominacao(parseString(obj[i++]));
			
			/*
			 * d.getAssociacaoIesDiscenteAtual().setId(((BigDecimal)obj[i++]).longValue());
			 * d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setId(((BigDecimal)
			 * obj[i++]).longValue());
			 * d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().
			 * setSgInstituicaoEnsino((String)obj[i++]);
			 */
			
			discentes.add(d);
		}
		
		return discentes;
	}
	
	/**
	 * Método usado para o relatório de conferência de {@link Discente}
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public List<Discente> consultaConferencia(long idPrograma, long idIes, long ano) {
		String select = " SELECT discente.id_discente, " +
						" dis_ies.id_discente_ies, "+
						" ies.id_instituicao_ensino, "+
						" ies.sg_instituicao_ensino, "+
						" pessoaies.nm_pessoa as nm_pessoa_ies, "+
						" pessoa_discente.id_pessoa, pessoa_discente.nm_pessoa," +
						" pessoa_fisica_discente.tp_genero, pessoa_fisica_discente.dt_nascimento, " +
						" raca_cor.id_raca_cor, raca_cor.nm_cor, pessoa_fisica_discente.in_necessidade_especial, "+
						" COALESCE(pais.nm_nacionalidade, pais.nm_pais), " +
						" email.ds_correio_eletronico, " +
						" abreviatura.nm_abreviado_abnt, " +
						" grau_academico.id_grau_academico, grau_academico.nm_grau_academico, " +
						" curso.NM_CURSO, " +
						" dsc_matricula.DT_SITUACAO as dt_matricula, dsc_ano.DT_SITUACAO, sit_discente_ano.NM_TP_DISCENTE_SITUACAO, " +
						" discente.ID_MINTER_DINTER, " + 
						" mindin.ID_TIPO_MINTER_DINTER, mindin.CD_PROPOSTA," +
						" orientacao.id_orientacao, orientacao.dt_inicio_orientacao, " +
						" orientacao.dt_fim_orientacao, orientacao.in_principal, " +
						" pessoa_orientador.id_pessoa AS id_pessoa_orientador, tipo_papel_orientador.id_tipo_papel, " +
						" tipo_papel_orientador.ds_tipo_papel, pessoa_orientador.nm_pessoa AS nome_orientador, " +
						" rel_pessoa.id_relacionamento, " +
						" orcid.ds_identificador_registrado as orcid ";
		
		String sql = 	" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						// IES PRINCIPAL
						" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DISCENTE.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						//Programa e Ies
						" JOIN ppg_gestao.PROGRAMA_PPG programa ON programa.id_programa = discente.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoaies on pessoaies.id_pessoa = ies.id_instituicao_ensino "+
						//Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel_pessoa ON papel_pessoa.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa_discente ON pessoa_discente.id_pessoa = papel_pessoa.id_pessoa " +
						" JOIN corporativo.pessoa_fisica pessoa_fisica_discente ON (pessoa_fisica_discente.id_pessoa_fisica = pessoa_discente.id_pessoa) " + 
						" LEFT JOIN corporativo.raca_cor raca_cor ON raca_cor.id_raca_cor = pessoa_fisica_discente.id_raca_cor " +
						//Pais, email, abreviatura
						" JOIN corporativo.pais pais ON pais.id_pais = pessoa_discente.id_pais " +
						" LEFT JOIN corporativo.correio_eletronico email " +
						"	ON ( email.id_pessoa = pessoa_discente.id_pessoa AND email.in_principal_finalidade = :principal ) " +
						" LEFT JOIN corporativo.nome_abnt abreviatura " +
						"	ON ( abreviatura.id_pessoa_fisica = pessoa_fisica_discente.id_pessoa_fisica AND abreviatura.in_principal = :principal ) " +
						
						//Grau Academico, Curso
						" JOIN corporativo.grau_academico grau_academico ON grau_academico.id_grau_academico = discente.id_grau_academico " +
						" LEFT JOIN curso.curso_ppg curso ON curso.id_curso = discente.id_curso " +
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						//Situação de matrícula do discente
						" JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente " +
						
						//Minter Dinter
						" LEFT JOIN PPG_GESTAO.MINTER_DINTER mindin ON mindin.ID_MINTER_DINTER = discente.ID_MINTER_DINTER " +
						" LEFT JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo_mindin ON tipo_mindin.ID_TIPO_MINTER_DINTER = mindin.ID_TIPO_MINTER_DINTER "	+
						" LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO ies_receptora ON ies_receptora.ID_INSTITUICAO_ENSINO = mindin.ID_INSTITUICAO_ENSINO " + 
						" LEFT JOIN CORPORATIVO.PESSOA pessoa_ies_receptora ON pessoa_ies_receptora.ID_PESSOA = ies_receptora.ID_INSTITUICAO_ENSINO " +
						
						//Orientador
						" LEFT JOIN ppg_online.orientacao orientacao ON orientacao.id_discente = discente.id_discente " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_pessoa_orientador ON rel_pessoa_orientador.id_relacionamento = orientacao.id_rel_orientador " +
						" LEFT JOIN corporativo.papel_pessoa papel_pessoa_orientador ON papel_pessoa_orientador.id_papel_pessoa = rel_pessoa_orientador.id_sub_papel " +
						" LEFT JOIN corporativo.tipo_papel_pessoa tipo_papel_orientador ON tipo_papel_orientador.id_tipo_papel = papel_pessoa_orientador.id_tipo_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_orientador ON pessoa_orientador.id_pessoa = papel_pessoa_orientador.id_pessoa " +
						
						//ORCID
						" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa_discente.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
						
						" WHERE discente.dh_exclusao IS NULL " +
						" AND programa.id_programa = :idPrograma " +
						FILTRO_MATRICULA_ANO + 
						FILTRO_SITUACAO_ANO + 
						FILTRO_SITUACAO_ANO_IES + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   ) ";
		if (idIes > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
			    	   "      OR IES.ID_INSTITUICAO_ENSINO = :idIes) ";
					
		sql += " ORDER BY pessoa_discente.nm_pessoa, pessoa_orientador.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
		q.setParameter("principal", 'S');
		q.setParameter("idPrograma", idPrograma);
		if (idIes > 0)
			q.setParameter("idIes", idIes);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Discente> discentes = new ArrayList<Discente>();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Discente discente = new Discente();
			discente.setId(((BigDecimal)obj[i++]).longValue());
			
			discente.setAssociacaoIesDiscenteAtual(new DiscenteIes());
			discente.getAssociacaoIesDiscenteAtual().setId(((BigDecimal)obj[i++]).longValue());

			InstituicaoEnsino ies = new InstituicaoEnsino();
			ies.setId(((BigDecimal)obj[i++]).longValue());
			ies.setSgInstituicaoEnsino((String)obj[i++]);
			ies.setNmPessoa((String)obj[i++]);
			
			discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(ies);
			
			PessoaFisica pessoaFisica = new PessoaFisica();
			pessoaFisica.setId(((BigDecimal)obj[i++]).longValue());
			pessoaFisica.setNmPessoa((String)obj[i++]);
			pessoaFisica.setTpGenero((String)obj[i++]);
			pessoaFisica.setDtNascimento((Date)obj[i++]);
			
			Object idRaca = obj[i++];
			if(idRaca!=null){
			
				RacaCor raca = new RacaCor();
				raca.setId(((BigDecimal)idRaca).longValue());
				raca.setNome((String)obj[i++]);
				pessoaFisica.setRacaCor(raca);
			}else{
				i++;
			}
			
			pessoaFisica.setNecessidadeEspecial(parseBoolean(obj[i++]));
			pessoaFisica.setPais(new Pais());
			pessoaFisica.getPais().setNmNacionalidade((String)obj[i++]);
			
			pessoaFisica.setEmail((String)obj[i++]);
			pessoaFisica.setSgAbreviatura((String)obj[i++]);
			discente.setPessoa(pessoaFisica);
			
			discente.setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
			discente.getGrauAcademico().setNome((String)obj[i++]);
			discente.setCurso(new Curso());
			discente.getCurso().setNome((String)obj[i++]);
			
			discente.setSituacaoAtual(new DiscenteSituacaoCurso());
			discente.setDataMatricula((Date)obj[i++]);
			discente.getSituacaoAtual().setData((Date)obj[i++]);
			discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao());
			discente.getSituacaoAtual().getDiscenteSituacao().setDenominacao((String)obj[i++]);
			
			//Verifica se está em MinterDinter
			ProgramaMinterDinter minterdinter = new ProgramaMinterDinter();
			if(obj[i] != null){
				minterdinter.setId(((BigDecimal)obj[i++]).longValue());
				minterdinter.setTipoPrograma(new TipoMinterDinter(parseLong(obj[i++])));
				minterdinter.setCodigoProposta((String)obj[i++]);
			}else
				i += 3;
				
			
			//Verifica se existe orientação
			Orientacao orientador = new Orientacao();
			if(obj[i] != null){
				orientador.setId(((BigDecimal)obj[i++]).longValue());
				orientador.setInicio((Date)obj[i++]);
				orientador.setFim((Date)obj[i++]);
				orientador.setInPrincipal(((BigDecimal)obj[i++]).longValue() == 1);
				orientador.setRelacionamentoOrientador(new RelacionamentoPessoa());
				orientador.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
				orientador.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
				orientador.getPessoaOrientador().setId(((BigDecimal)obj[i++]).longValue());
				orientador.getRelacionamentoOrientador().getSubPapel().setTipoPapel(new TipoPapelPessoa());
				orientador.getRelacionamentoOrientador().getSubPapel().getTipoPapel().setId(parseLong(obj[i++]));
				orientador.getRelacionamentoOrientador().getSubPapel().getTipoPapel().setDescricao((String)obj[i++]);
				orientador.getPessoaOrientador().setNmPessoa((String)obj[i++]);
			} else
				i += 8;
			if (discente.getRelacionamentoPessoa() == null)
				discente.setRelacionamentoPessoa(new RelacionamentoPessoa());
			discente.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			String irOrcid = (String)obj[i++];
            if (ValidatorUtil.isNotEmpty(irOrcid)) {
            	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
            	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
            	orcid.setNumeroIdentificadorRegistrado(irOrcid);
            	if (discente.getPessoaFisica().getIdentificadoresRegistrados() == null) {
            		discente.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
            	}
            	discente.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
            }
			
			boolean existeDiscente = false;
			for(Discente d : discentes){
				if(d.getId() == discente.getId()){
					
					if(orientador.getId() > 0){
						boolean existeOrientador = false;
						for(Orientacao o : d.getOrientadores()){
							if(o.getId() == orientador.getId()){
								existeOrientador = true;
								break;
							}
						}
						
						if(!existeOrientador)
							d.getOrientadores().add(orientador);
					}
					
					existeDiscente = true;
					break;
				}
			}
			
			if(!existeDiscente){
				discente.setOrientadores(new ArrayList<Orientacao>());
				if(minterdinter.getId() > 0)
					discente.setMinterDinter(minterdinter);
				if(orientador.getId() > 0)
					discente.getOrientadores().add(orientador);
				discentes.add(discente);
			}
		}
		
		return discentes;
	}	
	
	/**
	 * Retorna o total de {@link Discente} baseado no programa, ies, nível, situação e ano base
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param idGrauAcademico
	 * @param idSituacao
	 * @param ano
	 * @return
	 */
	public HashMap<DiscenteSituacao, Long> getTotalDiscentes(long idPrograma, long idIes, long idGrauAcademico, long idSituacao, long ano) {
		
		String sql =	" SELECT DISTINCT sit_discente_ano.id_tp_discente_situacao, sit_discente_ano.nm_tp_discente_situacao, COUNT(DISTINCT discente.id_discente) " +

						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente "+
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						" WHERE discente.dh_exclusao IS NULL " +
						" AND discente.id_programa = :idPrograma " +
						FILTRO_SITUACAO_ANO + 
						FILTRO_SITUACAO_ANO_IES + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						" ) ";
		
		if(idIes > 0)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		if(idGrauAcademico > 0)
			sql += " AND discente.id_grau_academico = :idGrauAcademico ";
		
		if(idSituacao > 0)
			sql += " AND sit_discente_ano.id_tp_discente_situacao = :idSituacao ";
		
		sql += " GROUP BY sit_discente_ano.id_tp_discente_situacao, sit_discente_ano.nm_tp_discente_situacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(idGrauAcademico > 0)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(idSituacao > 0)
			q.setParameter("idSituacao", idSituacao);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		HashMap<DiscenteSituacao, Long> map = new HashMap<DiscenteSituacao, Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			DiscenteSituacao sit = new DiscenteSituacao(parseLong(obj[i++]));
			sit.setDenominacao(parseString(obj[i++]));
			
			map.put(sit, parseLong(obj[i++]));
		}
		
		return map;
	}
	
	/**
	 * Retorna o total de {@link Discente} baseado no programa, ies, nível, situação e ano base
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param idGrauAcademico
	 * @param idSituacao
	 * @param ano
	 * @return
	 */
	public int getTempoMedioTitulacao(long idPrograma, long idIes, long idGrauAcademico, long ano) {
		
		String sql =	" SELECT COALESCE(" +
						"	TRUNC( " +
						" 			SUM( " +
						"				TRUNC( " +
						"					MONTHS_BETWEEN (TRUNC(dsc_ano.dt_situacao, 'MONTH'), TRUNC(dsc_matricula.dt_situacao, 'MONTH')) " +
						" 				) + 1 " +
						" 			)/COUNT(DISTINCT discente.id_discente) " +
						" 	) " +
						" , 0) " +
						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
				
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						//Matricula
						" JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente " +
						
						" WHERE discente.dh_exclusao IS NULL " +
						" AND discente.id_programa = :idPrograma " +
						" AND discente.id_grau_academico = :idGrauAcademico " +
						" AND sit_discente_ano.id_tp_discente_situacao IN " + SQLUtil.gerarStringIn(DiscenteSituacao.TITULADO, DiscenteSituacao.MUDANCA_COM_DEFESA) +
						FILTRO_SITUACAO_ANO + 
						FILTRO_SITUACAO_ANO_IES + 
						FILTRO_MATRICULA_ANO + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   ) ";
		
		if(idIes > 0)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idGrauAcademico", idGrauAcademico);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}

	/**
	 * Retorna o total de novos {@link Discente} baseado no programa, IES e ano base
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public long getTotalDiscenteMatriculadoAno(long idCurso, int ano, boolean anosAnteriores) {
		
		String sql = 	" SELECT COUNT (DISTINCT discente.ID_DISCENTE) " +
						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						" JOIN corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = dis_ies.id_relacionamento ";
		
		if(anosAnteriores){
			//Situação no ANO
			sql +=  " JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
					" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao ";
		}else{
			sql += " JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente ";
		}
						
		sql += 	" WHERE discente.dh_exclusao IS NULL " +
				" AND discente.id_curso = :idCurso " ;
		
		sql += FILTRO_SITUACAO_ANO_IES;
		
		if(anosAnteriores){
			sql += 	" AND sit_discente_ano.id_tp_discente_situacao = :idMatricula " +
					FILTRO_SITUACAO_ANO;
		}else{
			sql += 	" AND EXTRACT(YEAR FROM dsc_matricula.DT_SITUACAO) = :ano " +
					FILTRO_MATRICULA_ANO;
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCurso", idCurso);
		q.setParameter("ano", anosAnteriores ? (ano-1) : ano);
		
		if(anosAnteriores)
			q.setParameter("idMatricula", DiscenteSituacao.MATRICULADO);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		
		return num.longValue();
	}
	
	/**
	 * Retorna o total de discentes {@link Discente} que:
	 * 	Foram matriculados no curso no ano anterior ao base.
	 * 	Estão matriculados no ano base.
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public long getTotalDiscenteRematriculadoAno(long idCurso, int ano) {
		
		String sql = 	" SELECT COUNT (DISTINCT discente.ID_DISCENTE) " +
						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						" JOIN corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = dis_ies.id_relacionamento ";

		//Situação no ANO
		sql +=  " JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
				" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao ";
		
		sql += " JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente ";

						
		sql += 	" WHERE discente.dh_exclusao IS NULL " +
				" AND discente.id_curso = :idCurso " ;
		
		sql += FILTRO_SITUACAO_ANO_IES;
		
		sql += 	" AND sit_discente_ano.id_tp_discente_situacao = :idMatricula " +
				" AND EXTRACT(YEAR FROM dsc_ano.DT_SITUACAO) = :anoAnterior " +
				FILTRO_SITUACAO_ANO.replace(":ano", ":anoAnterior");
		
		sql += 	" AND EXTRACT(YEAR FROM dsc_matricula.DT_SITUACAO) = :ano " +
				FILTRO_MATRICULA_ANO;
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCurso", idCurso);
		q.setParameter("anoAnterior", ano-1);
		q.setParameter("ano", ano);
		
		q.setParameter("idMatricula", DiscenteSituacao.MATRICULADO);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		
		return num.longValue();
	}
	
	/**
	 * Retorna o {@link Discente} projetado baseado no ID do mesmo
	 * 
	 * @param idDiscente
	 * @return
	 */
	public Discente findByDiscente(long idDiscente){
		
		String hql =	" SELECT discente.id, " +
						 	" relacionamentoPessoa.id, " +
						 	" subPapel.pessoa.id, " +
							" discente.programa.id, " +
							" curso.id, " +
							" curso.grauAcademico.id, " +
							" discente.grauAcademico.id, " +
							" discenteIes.instituicaoEnsino.id, " +
							" discente.situacaoAtual.id, " +
							" discente.minterDinter.id, " +
							" discente.dataCadastro, " +
							" discente.evidenciaAlteracao, " +
							" discenteIes.idDiscenteLegado, " +
							" discenteIes.programaInstituicaoEnsino, "+ 
							" discenteIes.id " +
						" FROM Discente discente " +
						" JOIN discente.associacaoIesDiscenteAtual discenteIes " +
						" JOIN discenteIes.relacionamento relacionamentoPessoa " +
						" JOIN relacionamentoPessoa.subPapel subPapel " +
						" LEFT JOIN discente.curso curso " +
						" WHERE discente.id = :idDiscente ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idDiscente", idDiscente);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			Discente d = new Discente();
			d.inicializarVariaveis();

			d.setId((Long)obj[i++]);
			d.getRelacionamentoPessoa().setId((Long)obj[i++]);
			d.getPessoa().setId((Long)obj[i++]);
			
			d.setPrograma(new Programa());
			d.getPrograma().setId((Long)obj[i++]);

			Object idCurso = obj[i++];
			Object idGrauAcademico = obj[i++];
			
			if(!ValidatorUtil.isEmpty(idCurso)){
				Curso c = new Curso();
				c.setId((Long) idCurso);
			
				if(!ValidatorUtil.isEmpty(idGrauAcademico)){
					c.setGrauAcademico(new GrauAcademico());
					c.getGrauAcademico().setId((Long)idGrauAcademico);
				}
				
				d.setCurso(c);
			}
			
			d.setGrauAcademico(new GrauAcademico());
			d.getGrauAcademico().setId((Long)obj[i++]);

			d.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino((Long)obj[i++]));
			d.setSituacaoAtual(new DiscenteSituacaoCurso());
			d.getSituacaoAtual().setId((Long)obj[i++]);
			
			Object idMinterDinter = obj[i++];
			if(!ValidatorUtil.isEmpty(idMinterDinter)){
				d.setMinterDinter(new ProgramaMinterDinter());
				d.getMinterDinter().setId((Long)idMinterDinter);
			}
			
			d.setDataCadastro((Date)obj[i++]);
			d.setEvidenciaAlteracao((String)obj[i++]);
			
			Object idDiscenteLegado = obj[i++];
			if(!ValidatorUtil.isEmpty(idDiscenteLegado)){
				d.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado((Long)idDiscenteLegado);
			}
			
			d.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino((ProgramaInstituicaoEnsino) obj[i++]);
			d.getAssociacaoIesDiscenteAtual().setId(parseLong(obj[i++]));
			
			return d;
		}
		
		return null;
	}
	
	/**
	 * Retorna a quantidade de {@link Discente} agrupados por nível e situação
	 * Baseado no ano, programa, ies, grau e situacao
	 * 
	 * @param mapaTotais
	 * @param idPrograma
	 * @param idIes
	 * @param idGrauAcademico
	 * @param idSituacao
	 * @param ano
	 */
	public List<Object[]> getTotaisDiscentes(long idPrograma, long idIes, long idGrauAcademico, long idSituacao, long ano, long idSituacaoPrograma) {
		
		String sql = " SELECT DISTINCT iesP.ID_INSTITUICAO_ENSINO, iesP.sg_instituicao_ensino, pessoaIesP.NM_PESSOA, " +
					 " programa.ID_PROGRAMA, programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, " +
					 " area.ID_AREA_CONHECIMENTO, area.NM_AREA_CONHECIMENTO, area.cd_area_conhecimento, " +
					 " grau.id_grau_academico, grau.nm_grau_academico, " +
					 " dsc_ano.id_tp_discente_situacao, sit_discente_ano.NM_TP_DISCENTE_SITUACAO, " +
					 " COUNT(DISTINCT(discente.id_discente)), tscp.NM_TIPO_SITUACAO  " +
					 
					 " FROM ppg_online.discente discente " +
					 " JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
					 " JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
														 
					 ////Situação do discente no ANO
					" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
					" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
					 
					 //Relacionamento
					 " JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
					 
					 " JOIN PPG_GESTAO.PROGRAMA_PPG programa on discente.ID_PROGRAMA = programa.ID_PROGRAMA " +
					 
					 //pega a situacao do programa em que o discente está
                     " JOIN PPG_GESTAO.PROGRAMA_SITUACAO ps  ON ps.ID_PROGRAMA_SITUACAO  = programa.ID_PROGRAMA_SITUACAO_ATUAL " +
                     " JOIN PPG_GESTAO.TP_SITUACAO_CURSO_PROGRAMA tscp  ON tscp.ID_TP_SITUACAO_CURSO_PROGRAMA  = ps.ID_TP_SITUACAO_PROGRAMA " +
					 
					 " JOIN ppg_gestao.programa_instituicao_ensino piesP ON piesP.ID_PROGRAMA = programa.id_programa AND piesP.IN_IES_PRINCIPAL = 1 " +
					 " JOIN corporativo.instituicao_ensino iesP ON iesP.id_instituicao_ensino = piesP.ID_INSTITUICAO_ENSINO " +
					 " JOIN corporativo.pessoa pessoaIesP ON pessoaIesP.id_pessoa = iesP.id_instituicao_ensino "+
					 
					 " JOIN corporativo.area_conhecimento area on area.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 
	
					 " WHERE discente.dh_exclusao IS NULL " +
					 " AND " + SQLUtil.gerarStringInPersistDB("discente.id_grau_academico", GrauAcademico.getGrausTitulacao()) + 
					 FILTRO_SITUACAO_ANO + 
					 FILTRO_SITUACAO_ANO_IES + 
					 " AND ( " +
					 " 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
					 "		OR ( sit_discente_ano.cd_valor <> :codSaida " +
					 "				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
					 "		   ) " + 
					 "   ) ";
			
		if(idGrauAcademico > 0)
			sql += " AND discente.id_grau_academico = :idGrauAcademico ";
		
		if(idSituacao > 0)
			sql += " AND dsc_ano.id_tp_discente_situacao = :idSituacao ";
		
		if(idPrograma > 0)
			sql += " AND discente.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		if(idSituacaoPrograma > 0)
			sql += " AND tscp.ID_TP_SITUACAO_CURSO_PROGRAMA = :idSituacaoPrograma ";
		
		sql += " GROUP BY iesP.ID_INSTITUICAO_ENSINO,iesP.sg_instituicao_ensino,pessoaIesP.NM_PESSOA,programa.ID_PROGRAMA,programa.NM_PROGRAMA,programa.CD_PROGRAMA_PPG, "
		    +  " area.ID_AREA_CONHECIMENTO,area.NM_AREA_CONHECIMENTO,area.cd_area_conhecimento,grau.id_grau_academico, grau.nm_grau_academico, dsc_ano.id_tp_discente_situacao, sit_discente_ano.NM_TP_DISCENTE_SITUACAO, tscp.NM_TIPO_SITUACAO  ";
		sql += " ORDER BY iesP.ID_INSTITUICAO_ENSINO,area.NM_AREA_CONHECIMENTO,area.ID_AREA_CONHECIMENTO,grau.id_grau_academico,dsc_ano.id_tp_discente_situacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);

		if(idGrauAcademico > 0)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(idSituacao > 0)
			q.setParameter("idSituacao", idSituacao);
			
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(idSituacaoPrograma > 0)
			q.setParameter("idSituacaoPrograma", idSituacaoPrograma);
			
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		return resultados;
	}
	
	/**
	 * Método que retorna um mapa com o id do programa e o tipo da participação do {@link Discente} 
	 * nos programas passados como parâmetro
	 * 
	 * @return
	 */
	public Map<Long, List<Programa>> findAtuacaoDiscenteByPrograma(long idPessoa, int ano){
	
		String sql = "select distinct "
					 + " ies.id_instituicao_ensino, "
					 + " programa.id_programa, "
					 + " programa.nm_programa, "
					 + " programa.cd_programa_ppg "
					 
					 + " from ppg_online.discente discente " 
					 + " join ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " 

					 //Situação do discente no ANO
					 + " JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente "
					 + " JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao "
					 
					 + " join ppg_gestao.programa_ppg programa on programa.id_programa = discente.id_programa "
					 + " join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino "
					 + " join corporativo.relacionamento_pessoa rp on (rp.id_relacionamento = dis_ies.id_relacionamento) " 
					 + " JOIN corporativo.relacionamento_ocorrencia ocorrencia ON rp.id_relacionamento = ocorrencia.id_relacionamento " 
					 + " join corporativo.papel_pessoa pp on pp.id_papel_pessoa = rp.id_sub_papel "
					 + " join corporativo.pessoa p on p.id_pessoa = pp.id_pessoa  " +
					 
					 " WHERE  p.id_pessoa = :idPessoa " +
					 " AND discente.dh_exclusao IS NULL " +
					 " AND ocorrencia.dt_fim_relacionamento IS NULL " +
					 FILTRO_SITUACAO_ANO + 
					 FILTRO_SITUACAO_ANO_IES + 
					 " AND ( " +
					 " 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
					 "		OR ( sit_discente_ano.cd_valor <> :codSaida " +
					 "				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
					 "		   ) " + 
					 "   ) ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		Map<Long, List<Programa>> mapaPrograma = new HashMap<Long, List<Programa>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;

			Long idIes = ((BigDecimal)obj[i++]).longValue();
			
			Programa programa = new Programa(((BigDecimal)obj[i++]).longValue());
			programa.setNome((String)obj[i++]);
			programa.setCodigo((String)obj[i++]);
			
			if(!mapaPrograma.containsKey(idIes))
				mapaPrograma.put(idIes, new ArrayList<Programa>());
			
			mapaPrograma.get(idIes).add(programa);
		}
		
		return mapaPrograma;
	}
	
	/**
	 * Lista os {@link Discente} através dos parâmetros passados
 	 * 
	 * @param idProg
	 * @param nome
	 * @param progEmRede
	 * @param idSituacao
	 * @param idGrauAcademico
	 * @param idIes
	 * @return
	 */
	public List<Discente> findDiscenteByFilters (long idIes, long idProg, long idGrauAcademico, long idSituacao, String nome, boolean progEmRede, boolean checkMinterDinter, char genero){
		
		boolean whereIes = idIes > 0 ? true : false;
		boolean wherePrograma = idProg > 0 ? true : false;
		boolean whereGrauAcademico = idGrauAcademico > 0 ? true : false;
		boolean whereSituacao = idSituacao > 0 ? true : false;
		boolean whereNome = nome != null && nome != "" ? true : false;
		boolean whereSomenteProgramasEmRede = progEmRede;
		boolean whereGenero = genero!=' ' ?true:false;
		
		String sql = "SELECT DISTINCT prog.CD_PROGRAMA_PPG, " +
				" prog.NM_PROGRAMA, " +
				" pessoaD.NM_PESSOA AS Discente, " +
				" pessoaFisicaD.tp_genero as Genero, " +
				" grau.NM_grau_academico, " +
				" grau.id_grau_academico, " +
				" sit.NM_TP_DISCENTE_SITUACAO, " +
				" pessoaIesDiscente.NM_PESSOA AS IES, " +
				" piesDiscente.IN_IES_PRINCIPAL AS Principal, " +
				" minterDinter.CD_PROPOSTA, " +
				" ies.sg_instituicao_ensino " +
				//TODO verificar se não existirá duplicação de resultados;
				" FROM ppg_online.DISCENTE d " +
				" JOIN ppg_online.DISCENTE_IES dis_ies on dis_ies.id_discente_ies = d.id_discente_ies_atual " +
				" JOIN ppg_online.DISCENTE_SITUACAO_CURSO dsc ON dsc.ID_DISCENTE_SITUACAO_CURSO = d.ID_DISCENTE_SIT_CURSO_ATUAL " +
				" JOIN ppg_online.TP_SITUACAO_DISCENTE sit ON sit.ID_TP_DISCENTE_SITUACAO = dsc.ID_TP_DISCENTE_SITUACAO " +
				" JOIN corporativo.grau_academico grau ON grau.ID_grau_academico = d.ID_grau_academico " +
				" JOIN PPG_GESTAO.PROGRAMA_PPG prog ON prog.ID_PROGRAMA = d.ID_PROGRAMA " +
				" JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO piesDiscente on (dis_ies.ID_PROGRAMA_INSTITUICAO_ENSINO = piesDiscente.ID_PROGRAMA_INSTITUICAO_ENSINO) " +
				" JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO PERIODO ON PERIODO.ID_PROGRAMA_IES_PERIODO = piesDiscente.id_programa_ies_periodo " +
				" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies on dis_ies.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
				" JOIN CORPORATIVO.PESSOA pessoaIesDiscente ON pessoaIesDiscente.id_pessoa = piesDiscente.ID_INSTITUICAO_ENSINO " +
				" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = dis_ies.ID_RELACIONAMENTO " + 
				" JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " + 
				" JOIN CORPORATIVO.PESSOA pessoaD ON pessoaD.ID_PESSOA = pp.ID_PESSOA " +
				" JOIN CORPORATIVO.PESSOA_FISICA pessoaFisicaD on pessoaFisicaD.id_pessoa_fisica = pessoaD.id_pessoa " +
				" JOIN PPG_GESTAO.PROGRAMA_SITUACAO sit ON sit.ID_PROGRAMA_SITUACAO = prog.ID_PROGRAMA_SITUACAO_ATUAL " +
				" LEFT JOIN PPG_GESTAO.MINTER_DINTER minterDinter ON d.ID_MINTER_DINTER = minterDinter.ID_MINTER_DINTER " +
				" WHERE d.dh_exclusao IS NULL " +
				"	 AND sit.ID_TP_SITUACAO_PROGRAMA IN (" + TipoSituacao.EM_FUNCIONAMENTO + ", " + TipoSituacao.DESATIVADO + ", " + TipoSituacao.EM_DESATIVACAO + ")" +  
				"    AND PERIODO.dh_fim IS NULL " ;
		
		if(whereSomenteProgramasEmRede){
			sql += 	" AND prog.id_programa IN ( " +
					"	SELECT pries.id_programa " +
					"	FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pries " +
					"   JOIN ppg_gestao.programa_ies_periodo periodo_pies on periodo_pies.id_programa_ies_periodo = pries.id_programa_ies_periodo "+
					"	WHERE periodo_pies.dh_fim IS NULL " +
					"	GROUP BY pries.id_programa HAVING COUNT(pries.ID_PROGRAMA_INSTITUICAO_ENSINO) > 1 " +
					" ) ";
		}
			
		if(whereIes)
			sql += "AND piesDiscente.ID_INSTITUICAO_ENSINO = :Ies ";
		
		if(whereGrauAcademico)
			sql += "AND grau.ID_grau_academico = :idGrauAcademico ";
		
		if(whereNome)
			sql += "AND (" + SQLUtil.gerarLikeSemAcentos("pessoaD.NM_PESSOA", "'%' || :Discente || '%'") + ") ";
			
		if(wherePrograma)
			sql += "AND prog.ID_PROGRAMA = :Programa ";
		
		if(whereSituacao)
			sql += "AND sit.ID_TP_DISCENTE_SITUACAO = :Situacao ";
		
		if(checkMinterDinter)
			sql += " AND d.ID_MINTER_DINTER IS NOT NULL ";
		
		if(whereGenero)
			sql += " AND pessoaFisicaD.tp_genero = :tpGenero  ";
		
		sql += " ORDER BY prog.NM_PROGRAMA, pessoaIesDiscente.NM_PESSOA, pessoaD.NM_PESSOA, grau.NM_grau_academico, sit.NM_TP_DISCENTE_SITUACAO ";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereIes)
			q.setParameter("Ies", idIes);
			
		if(whereGrauAcademico)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(whereNome)
			q.setParameter("Discente", nome);
		
		if(wherePrograma)
			q.setParameter("Programa", idProg);
			
		if(whereSituacao)
			q.setParameter("Situacao", idSituacao);
		
		if(whereGenero)
			q.setParameter("tpGenero", genero);
		
		List<Discente> list = new ArrayList<Discente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj : result){
			int i = 0;
			
			Discente d = new Discente();
			d.inicializarVariaveis();
			
			d.getPrograma().setCodigo((String) obj[i++]);
			d.getPrograma().setNome((String) obj[i++]);
			
			PessoaFisica pf = new PessoaFisica();
			pf.setNmPessoa((String) obj[i++]);
			String gen = (String) obj[i++];

			pf.setTpGenero(gen);
			d.setPessoaFisica(pf);
			
			d.getGrauAcademico().setNome((String) obj[i++]);
			d.getGrauAcademico().setId(((BigDecimal) obj[i++]).longValue());
			d.getSituacao().setDenominacao((String) obj[i++]);
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			d.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().setPrincipal(((BigDecimal) obj[i++]).intValue() == 1);
			
			if (obj[i] != null){
				d.getMinterDinter().setCodigoProposta((String) obj[i]);
			}
			i++;
			
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino((String) obj[i++]);
			
			list.add(d);
		}
		
		return list;
	}
	
	/**
	 * Retorna a lista de discente por pessoa, programa e ano
	 * @param idPessoa
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<Discente> findByPessoaProgramaAno(long idPessoa,long idPrograma, int ano){
	
		String sql =   	" SELECT DISTINCT discente.id_discente, programa.id_programa, programa.nm_programa, programa.cd_programa_ppg " +
					 
					 	" FROM ppg_online.discente discente " +
					 	" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
					 	" JOIN ppg_gestao.programa_ppg programa on programa.id_programa = discente.id_programa " +
					 	" JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino " +
					 	" JOIN corporativo.relacionamento_pessoa rp on (rp.id_relacionamento = dis_ies.id_relacionamento) "  + 
					 	" JOIN corporativo.papel_pessoa pp on pp.id_papel_pessoa = rp.id_sub_papel " +
					 	" JOIN corporativo.pessoa p on p.id_pessoa = pp.id_pessoa  " +
					 	
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
					 
					 	" WHERE discente.dh_exclusao IS NULL " ;
		
		if(ano > 0){
			sql += 	FILTRO_SITUACAO_ANO + 
					FILTRO_SITUACAO_ANO_IES +
					" AND ( " +
					" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
					"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
					"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
					"		) " + 
					" ) ";
		}
		
		if(idPessoa > 0)
			sql += " AND p.id_pessoa = :idPessoa ";
		
		if(idPrograma > 0)
			sql += " AND discente.id_programa = :idPrograma ";
		
		Query q = getEntityManager().createNativeQuery(sql);

		if(ano > 0){
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
			q.setParameter("ano", ano);
		}
		
		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		List<Discente> discentes = new ArrayList<Discente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		for(Object[] obj: result){
			int i = 0;

			Discente d = new Discente(((BigDecimal)obj[i++]).longValue());
			d.setPrograma(new Programa(((BigDecimal)obj[i++]).longValue()));
			d.getPrograma().setNome((String)obj[i++]);
			d.getPrograma().setCodigo((String)obj[i++]);
			
			discentes.add(d);
		}
		
		return discentes;
	}
	
	/**
	 * Encontra o {@link Discente} baseado no relacionamento pessoa, programa e nível acadêmico
	 * 
	 * @param idRelPessoa
	 * @param idPrograma
	 * @param ano 
	 * @return
	 */
	public Map<Long, Discente> findByRelacionamentoPrograma(Collection<Long> idRelPessoa, Long idPrograma, Integer ano){
		
		String sql = " SELECT RP.ID_RELACIONAMENTO, " +
		             "        D.ID_DISCENTE " +
		             "   FROM PPG_ONLINE.DISCENTE D " +
		             "        INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE " +
		             "        INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO " +
		             "  	  INNER JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO DSC_ANO ON DSC_ANO.ID_DISCENTE = D.ID_DISCENTE " + 
		 			 "  	  INNER JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE TSD ON TSD.ID_TP_DISCENTE_SITUACAO = DSC_ANO.ID_TP_DISCENTE_SITUACAO " +
		             "  WHERE D.ID_PROGRAMA = :idPrograma" +
		             "    AND " + SQLUtil.gerarStringIn("RP.ID_RELACIONAMENTO",idRelPessoa) +
		             "    AND DSC_ANO.DH_CADASTRO = (SELECT MAX(SIT_ANO.DH_CADASTRO) AS MAX_DH_CADASTRO " + 
		 			 "  	                           FROM PPG_ONLINE.DISCENTE_SITUACAO_CURSO SIT_ANO  " + 
		 			 "  	                          WHERE EXTRACT(YEAR FROM SIT_ANO.DT_SITUACAO) <= :ano " + 
		 			 "  	                            AND D.ID_DISCENTE = SIT_ANO.ID_DISCENTE) " + 
		 			 "    AND (EXTRACT(YEAR FROM DSC_ANO.DT_SITUACAO) = :ano " + 
		 			 " 		   OR (TSD.CD_VALOR <> :codSaida AND EXTRACT(YEAR FROM DSC_ANO.DT_SITUACAO) <= :ano))" + 
		 			 "    AND DIES.DH_INICIO = (SELECT MAX(SIT_ANO_IES.DH_INICIO) AS MAX_DH_INICIO_IES  " + 
		 			 "                            FROM PPG_ONLINE.DISCENTE_IES SIT_ANO_IES  " + 
		 			 "                           WHERE EXTRACT(YEAR FROM SIT_ANO_IES.DH_INICIO) <= :ano " + 
		 			 "                             AND D.ID_DISCENTE = SIT_ANO_IES.ID_DISCENTE)"
		             ; 
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		Map<Long, Discente> retorno = new HashMap<Long, Discente>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			retorno.put(parseLong(obj[0]), new Discente(parseLong(obj[1])));
		}

		return retorno;
	}
	
	/**
	 * Retorna o ID da {@link InstituicaoEnsino} do discente
	 * 
	 * @param idDiscente
	 * @return
	 */
	public long findIdIesByDiscente(long idDiscente){
		String hql = 	" SELECT ies.id_instituicao_ensino " +						
						" FROM corporativo.instituicao_ensino ies " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
						" JOIN ppg_online.discente discente on discente.id_discente_ies_atual = dis_ies.id_discente_ies " +						
						" where discente.id_discente = :idDiscente ";		
		
		Query q = getEntityManager().createNativeQuery(hql);
		
		q.setParameter("idDiscente", idDiscente);	
		
		return  ((BigDecimal)q.getSingleResult()).longValue();	
	}
	
	/**
	 * Retorna a data de desativação do discente
	 * @param idPrograma
	 * @param idDiscente
	 * @param ano
	 * @return
	 */
	public List<Pair<Date, Date>> findDatasNoPrograma(long idDiscente, int ano) {
		
		String sql =	" SELECT DISTINCT dsc_matricula.dt_situacao as dt_matricula, " +
						" sit_discente_ano.cd_valor, dsc_ano.dt_situacao as dt_situacao_ano " + 
						" FROM  ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						//Matricula do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente " +
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						" WHERE discente.id_discente = :idDiscente " +
						FILTRO_MATRICULA_ANO + 
						FILTRO_SITUACAO_ANO_IES + 
						FILTRO_SITUACAO_ANO + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"			 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   )" +
						" ORDER BY dsc_matricula.dt_situacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("ano", ano);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			Date dtMatricula = (Date)obj[0];
			Character codValor = (Character)obj[1];
			Date dtSituacao = (Date)obj[2];

			datas.add(new Pair<Date, Date>(dtMatricula, codValor.equals(DiscenteSituacao.COD_SAIDA) ? dtSituacao : null));
		}
		
		return datas;
	}
	
	
	/**
	 * Retorna os pares de datas de matrícula e desligamento do discente.
	 * @param idDiscente
	 * @return
	 */
	public List<Pair<Date, Date>> findDatasNoProgramaOtimizado(long idDiscente) {
		
		String sql =	" SELECT DISTINCT dsc.dt_situacao as dt_sit, sit.cd_valor as cd_valor, dsc.id_tp_discente_situacao as tp_sit, " + 
						" dsc.id_discente_situacao_curso as sit_curso, " +
						" discente_situacao_atual.id_discente_situacao_curso as id_sit_atual, " +
						" discente_situacao_atual.id_tp_discente_situacao as tp_sit_atual, discente_situacao_atual.dt_situacao as dt_sit_atual " +
						" FROM  ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						//Situação do discente
						" JOIN ppg_online.discente_situacao_curso dsc on dsc.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit ON dsc.id_tp_discente_situacao = sit.id_tp_discente_situacao " +
						
						" JOIN ppg_online.discente_situacao_curso discente_situacao_atual " +
							" on discente_situacao_atual.id_discente_situacao_curso = discente.id_discente_sit_curso_atual " +
						
						" WHERE discente.id_discente = :idDiscente " +
						" ORDER BY dsc.dt_situacao asc, dsc.id_tp_discente_situacao asc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Date dtMatriculado = null;
		
		for(Object[] obj : lista){
			
			Date dtSituacao = (Date)obj[0];
			Character codValor = (Character)obj[1];
			
			if(codValor.equals(DiscenteSituacao.COD_ENTRADA))
				datas.add(new Pair<Date, Date>(dtSituacao, null));
			else if(codValor.equals(DiscenteSituacao.COD_SAIDA) && !datas.isEmpty())
				datas.get(datas.size()-1).setSecond(dtSituacao);
			
			long idDiscenteSituacao = parseLong(obj[3]);
			long idSituacaoAtual = parseLong(obj[4]);
			long idTpSituacaoAtual = parseLong(obj[5]);
			
			if(idDiscenteSituacao > 0 && idDiscenteSituacao == idSituacaoAtual 
					&& idTpSituacaoAtual == DiscenteSituacao.MATRICULADO){
				dtMatriculado = (Date)obj[6];
			}
		}
		
		/**Verifica os pares com data de saída nula.
		 * Tais pares são matrículas duplicadas inconsistentes.
		 * Para que o período não fique em aberto, a segunda data deve ser 
		 * definida para a próxima data não nula.
		 * Ex: Matriculado 01/01 -> Matriculado 02/01 -> Desligado 20/01
		 * Resulta em dois pares: (01/01, null) e (02/01, 20/01).
		 * Com a correção, se tornam: (01/01, 20/01) e (02/01, 20/01)*/
		for(int i = 0; i < datas.size(); i++){
			if(datas.get(i).getSecond() == null){
				for(int j = i+1; j < datas.size(); j++){
					if(datas.get(j).getSecond() != null){
						datas.get(i).setSecond(datas.get(j).getSecond());
						break;
					}
				}
			}
		}
		
		if(dtMatriculado != null)
			datas.add(new Pair<Date, Date>(dtMatriculado, null));
		
		return datas;
	}
	
	/**
	 * Realiza a consulta dos discentes no banco normal no portal público
	 * @param idIes
	 * @param idPrograma
	 * @param nomeDiscente
	 * @param idGrauAcademico
	 * @param idSituacao
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public List<HashMap<String, Object>> consultaPUBLICO(long idIes, long idPrograma, String nomeDiscente, Long idGrauAcademico, Long idSituacao, int ano, PaginacaoListagem paginacao){
		boolean whereDiscente = (nomeDiscente != null && !nomeDiscente.isEmpty() ? true : false);
		boolean whereGrau = (idGrauAcademico != null && idGrauAcademico > 0 ? true : false);
		boolean whereSituacao = (idSituacao != null && idSituacao > 0 ? true : false);
		boolean whereIes = (idIes > 0);
		
		String select = " SELECT distinct discente.id_discente, " +
						" pessoa.nm_pessoa as nomeDiscente, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" sit_discente_ano.NM_TP_DISCENTE_SITUACAO, pessoaIes.nm_pessoa as nomeIes ";
		
		String sql = 	" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
		
						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						//Situação atual do discente
						" JOIN ppg_online.discente_situacao_curso sit_curso ON sit_curso.id_discente_situacao_curso = discente.id_discente_sit_curso_atual " +
						" JOIN ppg_online.TP_SITUACAO_DISCENTE situacao ON situacao.ID_TP_DISCENTE_SITUACAO = sit_curso.ID_TP_DISCENTE_SITUACAO " +
						
						//Ies
						" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = dis_ies.id_instituicao_ensino " +
						
						" WHERE discente.id_programa = :idPrograma " +
						DiscenteDao.FILTRO_SITUACAO_ANO + 
						DiscenteDao.FILTRO_SITUACAO_ANO_IES + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   ) ";
		
		if(whereDiscente)
			sql += "AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomeDiscente ") + " ";
		
		if(whereGrau)
			sql += "AND discente.id_grau_academico = :idGrauAcademico ";
		
		if(whereSituacao)
			sql += "AND sit_discente_ano.ID_TP_DISCENTE_SITUACAO = :idSituacao ";
		
		if (whereIes)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		sql += "ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		if(whereDiscente)
			q.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
		
		if(whereGrau)
			q.setParameter("idGrauAcademico", idGrauAcademico);
		
		if(whereSituacao)
			q.setParameter("idSituacao", idSituacao);

		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count( distinct discente.id_discente)  " + sql);
			count.setParameter("ano", ano);
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
			
			if(whereDiscente)
				count.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
			
			if(whereGrau)
				count.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(whereSituacao)
				count.setParameter("idSituacao", idSituacao);
			
			if (whereIes)
				count.setParameter("idIes", idIes);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<HashMap<String, Object>> discentes = new ArrayList<HashMap<String, Object>>();
		
		for(Object[] obj : lista){
			int j = 0;
			
			HashMap<String, Object> d = new HashMap<String, Object>();
			
			d.put("idDiscente", ((BigDecimal)obj[j++]).longValue());
			d.put("nome", (String)obj[j++]);
			
			GrauAcademico grau = new GrauAcademico(parseLong(obj[j++]));
			grau.setNome(parseString(obj[j++]));
			d.put("nivel", grau.getDenominacao());
			
			d.put("situacao", (String)obj[j++]);
			d.put("ies", (String) obj[j++]);

			discentes.add(d);
		}
		
		return discentes;
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Discentes a partir da IES, nome do Programa e ano
	 * 
	 * @param ano
	 * @param idIes
	 * @param idPrograma
	 * @return
	 */
	public long findQuantitativoDiscente (long ano, long idIes, long idPrograma) {
		
		boolean whereIes = idIes > 0;
		boolean wherePrograma = idPrograma > 0;
		
		String select = "SELECT COUNT(DISTINCT discente.id_discente) ";
		
		String sql = " FROM ppg_online.discente discente " +
				" JOIN ppg_online.discente_ies dis_ies ON dis_ies.id_discente = discente.id_discente " +
				" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +

				//IES principal
				" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DISCENTE.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
				
				//Relacionamento e Pessoa
				" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
				" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
				" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa " +
				
				//Situação do discente no ANO
				" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
				" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
				
				//Situação atual do discente
				" JOIN ppg_online.discente_situacao_curso sit_curso ON sit_curso.id_discente_situacao_curso = discente.id_discente_sit_curso_atual " +
				" JOIN ppg_online.TP_SITUACAO_DISCENTE situacao ON situacao.ID_TP_DISCENTE_SITUACAO = sit_curso.ID_TP_DISCENTE_SITUACAO " +
				
				//Ies
				" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = dis_ies.id_instituicao_ensino " +
				
				" WHERE 1=1 " +
				DiscenteDao.FILTRO_SITUACAO_ANO + 
				DiscenteDao.FILTRO_SITUACAO_ANO_IES + 
				" AND ( " +
				" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
				"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
				"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
				"		   ) " + 
				"   ) ";
		
		if (wherePrograma)
			sql += " AND discente.id_programa = :idPrograma ";
		
		if (whereIes)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
			    	   "  OR DIS_IES.ID_INSTITUICAO_ENSINO = :idIes) ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}

	/**
	 * Busca o discente para visualização no portal público
	 * 
	 * @param idDiscente
	 * @param ano
	 * @return
	 */
	public HashMap<String, Object> findDiscentePUBLICO(long idDiscente, int ano){
		String sql = 	" SELECT distinct programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoa_ies.nm_pessoa AS nome_ies, ies.sg_instituicao_ensino AS sigla_ies, " +
						" discente.id_discente, pessoa.nm_pessoa, pais.nm_pais, " +
						" pessoa_fisica.in_necessidade_especial, raca_cor.id_raca_cor, raca_cor.nm_cor, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" situacao.NM_TP_DISCENTE_SITUACAO, " +
						" pessoa_ies_MD.nm_pessoa AS nome_ies_MD, ies_MD.sg_instituicao_ensino AS sigla_ies_MD, " +
						" curso.NM_CURSO, sit_matricula.dt_situacao as dt_matricula, " +
						" orientacao.id_orientacao, orientacao.in_principal as principal_orientacao, " +
						" orientacao.dt_inicio_orientacao, orientacao.dt_fim_orientacao, " +
						" pessoa_orientador.nm_pessoa AS nome_orientador, " +
						" tipo_papel.id_tipo_papel, tipo_papel.DS_TIPO_PAPEL, docenteCategoria.ID_DOCENTE_CATEGORIA, categoria.NM_CATEGORIA_DOCENTE, " +
						" nome_abnt.id_nome_abreviado_abnt, nome_abnt.nm_abreviado_abnt, nome_abnt.in_principal as principal_abreviatura, pessoaFisica.tp_genero " +

						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.ID_DISCENTE_IES = discente.ID_DISCENTE_IES_ATUAL " +

						//Programa e Instituicao de Ensino
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +

						//Pessoa Discente
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papel ON papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = papel.id_pessoa" +
						" JOIN corporativo.pessoa_fisica pessoa_fisica ON pessoa_fisica.id_pessoa_fisica = pessoa.id_pessoa " +
						" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
						
						//Grau Academico, Situacao do discente
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
						" JOIN ppg_online.discente_situacao_curso sit_curso ON sit_curso.id_discente_situacao_curso = discente.id_discente_sit_curso_atual " +
						" JOIN ppg_online.TP_SITUACAO_DISCENTE situacao ON situacao.ID_TP_DISCENTE_SITUACAO = sit_curso.ID_TP_DISCENTE_SITUACAO " +
						
						//Abreviatura, Curso e Matricula
						" LEFT JOIN corporativo.nome_abnt nome_abnt ON nome_abnt.id_pessoa_fisica = pessoa.id_pessoa " +
						" LEFT JOIN curso.curso_ppg curso ON curso.id_curso = discente.id_curso " +
						" JOIN ppg_online.discente_situacao_curso sit_matricula ON sit_matricula.id_discente_situacao_curso = ( "
						+ "			SELECT max(matricula.id_discente_situacao_curso) "
						+ "			FROM ppg_online.discente_situacao_curso matricula "
						+ "			WHERE matricula.id_discente = :idDiscente "
						+ "			AND matricula.ID_TP_DISCENTE_SITUACAO = :idMatricula "
						+ "		) " +
						
						//RaçaCor
						" LEFT JOIN corporativo.raca_cor raca_cor ON raca_cor.id_raca_cor = pessoa_fisica.id_raca_cor "+
						
						//Orientador
						" LEFT JOIN ppg_online.orientacao orientacao " +
						"	ON (orientacao.id_discente = discente.id_discente " +
						"		AND (EXTRACT(YEAR FROM orientacao.dt_inicio_orientacao) <= :ano ) " +
						"		AND (EXTRACT(YEAR FROM orientacao.dt_fim_orientacao) >= :ano OR orientacao.dt_fim_orientacao IS NULL) " +
						"		) " +
						" LEFT JOIN corporativo.relacionamento_pessoa rel_orientador ON rel_orientador.id_relacionamento = orientacao.id_rel_orientador " +
						" LEFT JOIN corporativo.papel_pessoa papel_orientador ON papel_orientador.id_papel_pessoa = rel_orientador.id_sub_papel " +
						" LEFT JOIN corporativo.tipo_papel_pessoa tipo_papel ON tipo_papel.id_tipo_papel = papel_orientador.id_tipo_papel " +
						" LEFT JOIN corporativo.pessoa pessoa_orientador ON pessoa_orientador.id_pessoa = papel_orientador.id_pessoa " +
						" LEFT JOIN PPG_ONLINE.DOCENTE docente ON docente.ID_RELACIONAMENTO = rel_orientador.ID_RELACIONAMENTO " +
						" AND docente.ID_PROGRAMA = discente.ID_PROGRAMA " + 
						" LEFT JOIN PPG_ONLINE.DOCENTE_CATEGORIA docenteCategoria ON docenteCategoria.ID_DOCENTE = docente.ID_DOCENTE " +
						" AND (" + 
						"     ((orientacao.DT_INICIO_ORIENTACAO >= docenteCategoria.DT_INICIO AND (orientacao.DT_INICIO_ORIENTACAO <= docenteCategoria.DT_FIM OR docenteCategoria.DT_FIM is null)) " + 
						"     OR (orientacao.DT_INICIO_ORIENTACAO <= docenteCategoria.DT_INICIO AND (orientacao.DT_FIM_ORIENTACAO >= docenteCategoria.DT_INICIO OR orientacao.DT_FIM_ORIENTACAO is null))" + 
						"     OR (orientacao.DT_FIM_ORIENTACAO >= docenteCategoria.DT_INICIO AND (orientacao.DT_FIM_ORIENTACAO <= docenteCategoria.DT_FIM OR docenteCategoria.DT_FIM is null))" + 
						"     OR (orientacao.DT_INICIO_ORIENTACAO <= docenteCategoria.DT_INICIO AND (orientacao.DT_FIM_ORIENTACAO is null AND docenteCategoria.DT_FIM is null)) " + 
						")) " + 
						" LEFT JOIN PPG_ONLINE.CATEGORIA_DOCENTE categoria ON categoria.ID_CATEGORIA_DOCENTE = docenteCategoria.ID_CATEGORIA_DOCENTE " +
						
						//Minter Dinter
						" LEFT JOIN ppg_gestao.minter_dinter minter_dinter " +
						"	ON (minter_dinter.id_minter_dinter = discente.id_minter_dinter AND minter_dinter.dt_fim IS NULL) " +
						" LEFT JOIN corporativo.instituicao_ensino ies_MD ON ies_MD.id_instituicao_ensino = minter_dinter.id_instituicao_ensino " +
						" LEFT JOIN corporativo.pessoa pessoa_ies_MD ON pessoa_ies_MD.id_pessoa = ies_MD.id_instituicao_ensino " +
						" LEFT JOIN corporativo.pessoa_fisica pessoaFisica on pessoa.id_pessoa =  pessoaFisica.ID_PESSOA_FISICA "+
						
						" WHERE orientacao.dh_exclusao IS NULL " + 
						" AND discente.id_discente = :idDiscente " +
						FILTRO_SITUACAO_ANO_IES +
						" order by docenteCategoria.ID_DOCENTE_CATEGORIA";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idDiscente", idDiscente);
		q.setParameter("idMatricula", DiscenteSituacao.MATRICULADO);
		
		HashMap<String, Object> d = new HashMap<String, Object>();
		List<HashMap<String, Object>> orientadores = new ArrayList<HashMap<String, Object>>();
		List<HashMap<String, Object>> abreviaturas = new ArrayList<HashMap<String, Object>>();		
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			if(d.containsKey("idDiscente"))
				i += 15;
			else{
				
				d.put("nomePrograma", (String)obj[i++]);
				d.put("codigoPrograma", (String)obj[i++]);
				
				d.put("nomeIES", (String)obj[i++]);
				d.put("siglaIES", (String)obj[i++]);
				
				d.put("idDiscente", ((BigDecimal)obj[i++]).longValue());
				d.put("nome", (String)obj[i++]);
				d.put("pais", (String)obj[i++]);
				
				d.put("necessidadeEspecial", parseBoolean(obj[i++]));
				
				Object idRaca = obj[i++];
				if(idRaca != null){
					RacaCor raca = new RacaCor();
					raca.setId(((BigDecimal)idRaca).longValue());
					raca.setNome((String)obj[i++]);
					d.put("racaCor", raca);
				}else{
					i++;
					d.put("racaCor", null);
				}
				GrauAcademico grau = new GrauAcademico(parseLong(obj[i++]));
				grau.setNome((String)obj[i++]);
				d.put("nivel", grau.getDenominacao());

				d.put("situacao", (String)obj[i++]);
				
				if(obj[i] == null){
					i += 2;
					d.put("nomeIesMinter", null);
					d.put("siglaIesMinter", null);
				}else{
					d.put("nomeIesMinter", (String)obj[i++]);
					d.put("siglaIesMinter", (String)obj[i++]);
				}
			}
			
			d.put("nomeCurso", (String)obj[i++]);
			d.put("dataMatricula", (Date)obj[i++]);
			
			if(obj[i] != null){
				HashMap<String, Object> o = new HashMap<String, Object>();
				
				o.put("idOrientador",((BigDecimal)obj[i++]).longValue());
				o.put("orientadorPrincipal",((BigDecimal)obj[i++]).longValue() == 1);
				o.put("inicio",(Date)obj[i++]);
				o.put("fim",(Date)obj[i++]);
				o.put("nomeOrientador",(String)obj[i++]);
				o.put("id_tipo_papel", parseInteger(obj[i++]));
				o.put("descricaoTipoPapel",(String)obj[i++]);
				o.put("idDocenteCategoria", parseInteger(obj[i++]));
				o.put("docenteCategoria",(String)obj[i++]);
				
				if(o.get("id_tipo_papel").equals(5)){
					o.put("descricaoTipoPapel", o.get("descricaoTipoPapel") + " - " + o.get("docenteCategoria").toString());
				}
				
				boolean existeOrientador = false;
				for(HashMap<String, Object> ori : orientadores){
					if(((Long)ori.get("idOrientador")).longValue() == ((Long)o.get("idOrientador")).longValue()){
						if(ori.get("id_tipo_papel").equals(5) && !ori.get("idDocenteCategoria").equals(o.get("idDocenteCategoria"))) {
							ori.put("descricaoTipoPapel", ori.get("descricaoTipoPapel") + " - " + o.get("docenteCategoria").toString());
							ori.put("idDocenteCategoria", o.get("idDocenteCategoria"));
						}
						existeOrientador = true;
						break;
					}
				}
				
				if(!existeOrientador)
					orientadores.add(o);
				
			}else
				i += 9;
			
			if(obj[i] != null){
				HashMap<String, Object> a = new HashMap<String, Object>();
				
				a.put("idAbreviatura",((BigDecimal)obj[i++]).longValue());
				a.put("nmAbreviatura",(String)obj[i++]);
				a.put("principal",((Character)obj[i++]).equals('S'));
				
				boolean existeAbreviatura = false;
				for(HashMap<String, Object> abre : abreviaturas){
					if(((Long)abre.get("idAbreviatura")).longValue() == ((Long)a.get("idAbreviatura")).longValue()){
						existeAbreviatura = true;
						break;
					}
				}
				
				if(!existeAbreviatura)
					abreviaturas.add(a);
				
			}else{
				i+=3;
			}
			String sexo =(String)obj[i++];
			if (ValidatorUtil.isEmpty(sexo))
				sexo = "Não Informado";
			else if (sexo.equals("M"))
				sexo = "Masculino";
			else if (sexo.equals("F"))
				sexo =  "Feminino";
			else if (sexo.equals("X"))
				sexo = "Não Informado";
			d.put("sexo",sexo);
		}
		
		d.put("orientadores", orientadores);
		d.put("abreviaturas", abreviaturas);
		
		
		return d;
	}

	/**
	 * Dado um discente e um ano, verifica-se se o mesmo existe ou não
	 * @param idDiscente
	 * @param ano
	 * @return
	 */
	public boolean isExisteDiscenteAno(long idDiscente, int ano){
		
		String sql = 	" SELECT discente.id_discente " +
						" FROM ppg_online.discente discente " +
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						" WHERE discente.dh_exclusao IS NULL " +
						" AND discente.id_discente = :idDiscente " +
						FILTRO_SITUACAO_ANO + 
						" AND ( " +
						" 	EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"	OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"		 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"	) " + 
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		q.setParameter("ano", ano);
		q.setParameter("idDiscente", idDiscente);
		
		@SuppressWarnings("unchecked")
		List<Object> resultList = q.getResultList();
		
		return !resultList.isEmpty();
	}
	
	public Discente findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(long idPessoa, long idPrograma, long idDiscente, Long idGrauAcademico) {
		
		String sql = " SELECT d.ID_DISCENTE, dsc.ID_DISCENTE_SITUACAO_CURSO, dsc.DT_SITUACAO, tsd.ID_TP_DISCENTE_SITUACAO, tsd.NM_TP_DISCENTE_SITUACAO, tsd.CD_VALOR, " + 
				" ies.SG_INSTITUICAO_ENSINO, pIes.NM_PESSOA " + 
				"		FROM PPG_ONLINE.DISCENTE d " + 
				" 	JOIN PPG_ONLINE.DISCENTE_IES dies ON  d.ID_DISCENTE_IES_ATUAL = DIES.ID_DISCENTE_IES " + 
				"	JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO dsc ON dsc.ID_DISCENTE = d.ID_DISCENTE " + 
				"	JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tsd ON tsd.ID_TP_DISCENTE_SITUACAO = dsc.ID_TP_DISCENTE_SITUACAO " + 
				"	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rp ON rp.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO " + 
				"	JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rp.ID_SUB_PAPEL " + 
				"	JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA " + 
				"   JOIN CORPORATIVO.PAPEL_PESSOA ppIes ON ppIes.ID_PAPEL_PESSOA = rp.ID_SUPER_PAPEL " + 
				"   JOIN CORPORATIVO.PESSOA pIes ON pIes.ID_PESSOA = ppIes.ID_PESSOA" + 
				"   JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = ppIes.ID_PESSOA" + 
				"	JOIN PPG_GESTAO.PROGRAMA_PPG ppg ON ppg.ID_PROGRAMA = d.ID_PROGRAMA  " +
			" WHERE p.ID_PESSOA = :idPessoa " +
			" 	AND ppg.ID_PROGRAMA = :idPrograma ";

		if( ValidatorUtil.isNotEmpty(idGrauAcademico) ) {
            sql += " AND d.id_grau_academico = :idGrauAcademico ";
        }
		
		if(idDiscente > 0)
			sql += " AND d.ID_DISCENTE <> :idDiscente ";
		
		sql += " ORDER BY dsc.DT_SITUACAO DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);

        if( ValidatorUtil.isNotEmpty(idGrauAcademico) ) {
            q.setParameter("idGrauAcademico", idGrauAcademico);
        }
		
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Discente d = new Discente();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			d.setId(parseLong(obj[i++]));
			
			DiscenteSituacaoCurso dsc = new DiscenteSituacaoCurso();
			dsc.setId(parseLong(obj[i++]));
			dsc.setData(parseDate(obj[i++]));
			
			DiscenteSituacao ds = new DiscenteSituacao(parseLong(obj[i++]));
			ds.setDenominacao(parseString(obj[i++]));
			ds.setCodigoValor(parseCharacter(obj[i++]));
			
			d.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino());
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			
			dsc.setDiscenteSituacao(ds);
			
			d.setSituacaoAtual(dsc);
		}
		
		return d;
	}
	
	public boolean existemDiscentes(Long idPrograma, int ano, String nomeDiscente, Long idSituacao, Long idNivel) {
		
		boolean whereDiscente = ValidatorUtil.isNotEmpty(nomeDiscente) ? true : false;
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idSituacao) ? true : false;
		boolean whereNivel = ValidatorUtil.isNotEmpty(idNivel) ? true : false;
		
		String sql = " SELECT COUNT(DISTINCT d.ID_DISCENTE) " +
				" FROM PPG_ONLINE.DISCENTE d " +
				" 	JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO dsc ON dsc.ID_DISCENTE = d.ID_DISCENTE " +
				" 	JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE tpSit ON tpSit.ID_TP_DISCENTE_SITUACAO = dsc.ID_TP_DISCENTE_SITUACAO " +
				" 	JOIN PPG_ONLINE.DISCENTE_IES dIes ON dIes.ID_DISCENTE = d.ID_DISCENTE " +
				" 	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rp ON rp.ID_RELACIONAMENTO = dIes.ID_RELACIONAMENTO " +
				" 	JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rp.ID_SUB_PAPEL " +
				" 	JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA " +
				" WHERE d.ID_PROGRAMA = :idPrograma " +
				"	AND (EXTRACT(YEAR FROM dsc.DT_SITUACAO) = :ano OR (tpSit.CD_VALOR <> :codSaida AND EXTRACT(YEAR FROM dsc.DT_SITUACAO) <= :ano)) ";
		
		if(whereDiscente)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", ":nomeDiscente") + " ";
		
		if (whereSituacao)
			sql += " AND dsc.ID_TP_DISCENTE_SITUACAO = :idSituacao ";
			
		if (whereNivel)
			sql += " AND d.ID_GRAU_ACADEMICO = :idNivel ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		if(whereDiscente)
			q.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
		
		if (whereSituacao)
			q.setParameter("idSituacao", idSituacao);
			
		if (whereNivel)
			q.setParameter("idNivel", idNivel);
		
		return parseLong(q.getSingleResult()) > 0 ? true : false;
	}
	
	public List<DadosBolsaDTO> findDadosDiscente(Long idPrograma, int ano, String nomeDiscente, Long idSituacao, Long idNivel, long idIes) {
		
		boolean whereDiscente = ValidatorUtil.isNotEmpty(nomeDiscente) ? true : false;
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idSituacao) ? true : false;
		boolean whereNivel = ValidatorUtil.isNotEmpty(idNivel) ? true : false;
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		
		String sql =" SELECT " + 
					"	p.NM_PESSOA, " + 
					"	p.DS_IDENTIFICADOR_REGISTRADO, " + 
					"	tir.DS_TIPO_IDENTIFICADOR, " +
					"	sit_discente_ano.NM_TP_DISCENTE_SITUACAO, " +
					"	grau.ID_GRAU_ACADEMICO, " +
					"	grau.NM_GRAU_ACADEMICO, " + 
					" 	pIes.NM_PESSOA as instituicaoEnsino" +
					" FROM PPG_ONLINE.DISCENTE d " + 
					" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = d.id_discente " + 
					" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " + 
					" JOIN PPG_ONLINE.DISCENTE_IES dIes ON dIes.ID_DISCENTE_ies = d.ID_DISCENTE_IES_ATUAL " + 
					" JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rp ON rp.ID_RELACIONAMENTO = dIes.ID_RELACIONAMENTO " + 
					" JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rp.ID_SUB_PAPEL " + 
					" JOIN CORPORATIVO.PESSOA p ON p.ID_PESSOA = pp.ID_PESSOA " + 
					" JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir ON tir.ID_TIPO_IDENTIFICADOR = p.ID_TIPO_IDENTIFICADOR " +
					" JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = d.ID_GRAU_ACADEMICO " +
					" JOIN CORPORATIVO.PESSOA pIes ON pIes.ID_PESSOA = dIes.ID_INSTITUICAO_ENSINO " +
					" WHERE " + 
					"	d.ID_PROGRAMA = :idPrograma " + 
					"	AND dsc_ano.dh_cadastro = ( " + 
						"	SELECT " + 
						"		MAX( sit_ano.dh_cadastro ) AS max_dh_cadastro " + 
						"	FROM ppg_online.discente_situacao_curso sit_ano " + 
						"	WHERE " + 
						"		( EXTRACT( YEAR	FROM sit_ano.dt_situacao ) <= :ano ) " +
						"		AND d.id_discente = sit_ano.id_discente " +
						")" +
					"	AND ( EXTRACT( YEAR FROM dsc_ano.dt_situacao ) = :ano " +
					"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
					"		AND EXTRACT( YEAR FROM dsc_ano.dt_situacao ) <= :ano )" +
					" ) " +
					" AND grau.ID_GRAU_ACADEMICO != " + GrauAcademico.BACHARELADO;
				
		if(whereDiscente)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("p.nm_pessoa", ":nomeDiscente") + " ";
		
		if (whereSituacao)
			sql += " AND dsc_ano.ID_TP_DISCENTE_SITUACAO = :idSituacao ";
			
		if (whereNivel)
			sql += " AND d.ID_GRAU_ACADEMICO = :idNivel ";
		
		if (whereIes)
			sql += " AND dIes.ID_INSTITUICAO_ENSINO = :idIes";
		
		sql += " ORDER BY pIes.NM_PESSOA ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		
		if(whereDiscente)
			q.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
		
		if (whereSituacao)
			q.setParameter("idSituacao", idSituacao);
			
		if (whereNivel)
			q.setParameter("idNivel", idNivel);
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		List<DadosBolsaDTO> resultado = new ArrayList<DadosBolsaDTO>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			DadosBolsaDTO dadosBolsaDTO = new DadosBolsaDTO();
			
			dadosBolsaDTO.setNomeDiscente(parseString(obj[i++]));
			dadosBolsaDTO.setIdentificadorRegistrado(parseString(obj[i++]));
			dadosBolsaDTO.setTpIdentificadorRegistrado(parseString(obj[i++]));
			dadosBolsaDTO.setSituacaoDiscente(parseString(obj[i++]));
			dadosBolsaDTO.setGrauAcademicoDiscente(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			dadosBolsaDTO.setInstituicaoEnsino(parseString(obj[i++]));
			
			resultado.add(dadosBolsaDTO);
		}
		
		return resultado;
	}
	
	public List<Discente> findByProgramaDataSituacao(long idPrograma, Date dataSituacao, PaginacaoListagem paginacao){
		String sql = " SELECT discente.ID_DISCENTE, " +
					 "		  grau.ID_GRAU_ACADEMICO, " +
					 "		  grau.NM_GRAU_ACADEMICO, " +
					 "		  dis_ies.ID_DISCENTE_IES, " +
					 "		  ies.ID_INSTITUICAO_ENSINO, " +
					 "		  ies.SG_INSTITUICAO_ENSINO, " +
					 "		  pessoa_ies.NM_PESSOA AS pessoaIes, " +
					 "		  rel_pessoa.ID_RELACIONAMENTO, " +
					 "		  sub.ID_PAPEL_PESSOA, " +
					 "		  pess_discente.ID_PESSOA AS pessoaDiscente, " +
					 "		  pess_discente.NM_PESSOA AS nmPessoaDiscente, " +
					 "        pess_discente.ds_identificador_registrado, " +
					 "		  sit_curso.ID_DISCENTE_SITUACAO_CURSO, " +
					 "		  sit_curso.DT_SITUACAO, " +
					 "		  sit_discente.ID_TP_DISCENTE_SITUACAO, " +
					 "		  sit_discente.NM_TP_DISCENTE_SITUACAO " +
					 " FROM ppg_online.discente discente  " +
					 "	JOIN ppg_online.discente_ies dis_ies on dis_ies.ID_DISCENTE_IES = discente.ID_DISCENTE_IES_ATUAL  " +
					 "	JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa  " +
					 "	JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico  " +
					 "	JOIN corporativo.instituicao_ensino ies ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
					 "	JOIN corporativo.pessoa pessoa_ies ON ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
					 "	JOIN corporativo.relacionamento_pessoa rel_pessoa ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
					 "	JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel_pessoa.id_sub_papel " +
					 "	JOIN corporativo.pessoa pess_discente on pess_discente.id_pessoa = sub.id_pessoa  " +
					 "	JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso  " +
					 "	JOIN ppg_online.tp_situacao_discente sit_discente ON sit_curso.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao " +
					 " WHERE discente.dh_exclusao IS NULL " +
					 "	AND grau.ID_GRAU_ACADEMICO <> :graduacao" +
					 "	AND programa.ID_PROGRAMA = :idPrograma " +
					 "	AND (sit_discente.CD_VALOR = :cd_entrada OR TRUNC(sit_curso.DT_SITUACAO) >= :dataSituacao) " +
					 " GROUP BY sit_discente.nm_tp_discente_situacao, sit_curso.id_discente_situacao_curso, discente.id_discente, " +
					 "  grau.id_grau_academico, grau.nm_grau_academico, dis_ies.id_discente_ies, ies.id_instituicao_ensino, " +
					 "  ies.sg_instituicao_ensino, pessoa_ies.nm_pessoa , rel_pessoa.id_relacionamento, sub.id_papel_pessoa, " +
					 "  pess_discente.id_pessoa , pess_discente.nm_pessoa, pess_discente.ds_identificador_registrado, sit_curso.id_discente_situacao_curso, " +
					 "  sit_discente.id_tp_discente_situacao, sit_curso.dt_situacao " +
					 " ORDER BY pess_discente.nm_pessoa ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("graduacao", GrauAcademico.BACHARELADO);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("cd_entrada", DiscenteSituacao.COD_ENTRADA);
		q.setParameter("dataSituacao",dataSituacao,TemporalType.DATE);
		
		if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("graduacao", GrauAcademico.BACHARELADO);
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("cd_entrada", DiscenteSituacao.COD_ENTRADA);
			count.setParameter("dataSituacao",dataSituacao,TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<Discente> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			Discente discente = new Discente(parseLong(obj[i++]));
			discente.setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));
			discente.setAssociacaoIesDiscenteAtual(new DiscenteIes());
			discente.getAssociacaoIesDiscenteAtual().setId(parseLong(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
			discente.setSituacaoAtual(new DiscenteSituacaoCurso());
			discente.getSituacaoAtual().setId(parseLong(obj[i++]));
			discente.getSituacaoAtual().setData(parseDate(obj[i++]));
			discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao(parseLong(obj[i++])));
			discente.getSituacaoAtual().getDiscenteSituacao().setDenominacao(parseString(obj[i++]));
			
			resultado.add(discente);
			
		}
		
		return resultado;
	}
	
	public List<Long> findIdsDiscentesSemelhantes(String nomePessoa, Long idIes, Long idPrograma, boolean isCpf) {
			
			String sql =
					" SELECT distinct pes2.id_pessoa " +
					" from CORPORATIVO.RELACIONAMENTO_PESSOA rel " +
					" inner join CORPORATIVO.PAPEL_PESSOA subPapel on subPapel.id_papel_pessoa = rel.ID_SUB_PAPEL " +
					" inner join corporativo.pessoa pes2 on pes2.ID_PESSOA = subPapel.ID_PESSOA " +
					" LEFT JOIN CORPORATIVO.NOME_ABNT NOME_ABNT ON NOME_ABNT.ID_PESSOA_FISICA = pes2.id_pessoa " +
					" inner JOIN PPG_ONLINE.discente_ies dis_ies on dis_ies.id_relacionamento = rel.id_relacionamento " +
					" inner join PPG_ONLINE.DISCENTE d on d.id_discente = dis_ies.id_discente " +
					" inner join ppg_online.discente_situacao_curso dsc on dsc.id_discente_situacao_curso = d.id_discente_sit_curso_atual " +
					" inner join ppg_online.tp_situacao_discente sit_discente ON dsc.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao " +
					" inner join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pies on pies.ID_PROGRAMA_INSTITUICAO_ENSINO in (dis_ies.ID_PROGRAMA_INSTITUICAO_ENSINO) " +
					" inner join ppg_gestao.programa_ppg prog on prog.id_programa = pies.id_programa " +
					" WHERE (UPPER(pes2.nm_pessoa) LIKE :nomePessoa " +
					" OR UPPER(nome_abnt.NM_ABREVIADO_ABNT) LIKE :nomeAbnt " + 
					" OR (UPPER(pes2.DS_IDENTIFICADOR_REGISTRADO) = :numDocumento";
			
			if(isCpf){
				sql += " AND pes2.ID_TIPO_IDENTIFICADOR = " + TipoIdentificadorRegistrado.PASSAPORTE + "))";
				sql += " AND pes2.ID_TIPO_IDENTIFICADOR = " + TipoIdentificadorRegistrado.ORCID + "))";
			}else
				sql += " AND pes2.ID_TIPO_IDENTIFICADOR IN (" + TipoIdentificadorRegistrado.CPF + ", " + TipoIdentificadorRegistrado.ORCID +", " + TipoIdentificadorRegistrado.PASSAPORTE +") ))";
			
			if(ValidatorUtil.isNotEmpty(idPrograma))
				sql+= " AND prog.ID_PROGRAMA = :idPrograma";
			
			if(idIes != null && idIes > 0)
				sql+= " and pies.id_instituicao_ensino = :idIes ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			if(isNotEmpty(nomePessoa)){
				q.setParameter("nomePessoa", LattesUtil.getNomesLike(nomePessoa));
				q.setParameter("nomeAbnt", "%"+LattesUtil.getParametroFormatado(nomePessoa)+"%");
				q.setParameter("numDocumento", LattesUtil.getParametroFormatado(nomePessoa));
			}
			
			if(idIes != null && idIes > 0)
				q.setParameter("idIes", idIes);
			
			if(ValidatorUtil.isNotEmpty(idPrograma))
				q.setParameter("idPrograma", idPrograma);
			
			List<Long> ids = new ArrayList<Long>();
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			for(Object obj : lista)	
				ids.add(parseLong(obj));
			
			return ids;
	}
	
	public Discente findDiscenteSemelhanteByNomeEPrograma(long idPrograma, long idIes, long idPessoaDiscente, boolean isCpf) {
		String sql = " SELECT discente.ID_DISCENTE, " +
					 "		  dis_ies.ID_DISCENTE_IES, " +
					 "		  rel_pessoa.ID_RELACIONAMENTO, " +
					 "		  sub.ID_PAPEL_PESSOA, " +
					 "		  pess_discente.ID_PESSOA AS pessoaDiscente, " +
					 "		  pess_discente.NM_PESSOA AS nmPessoaDiscente, " +
					 "        identificador.ds_identificador_registrado, " +
					 "        tp.id_tipo_identificador, " +
					 "        tp.ds_tipo_identificador, " + 
					 " 		  pf.dt_nascimento " +	
					 "  FROM ppg_online.discente discente  " +
					 "	JOIN ppg_online.discente_ies dis_ies on dis_ies.ID_DISCENTE_IES = discente.ID_DISCENTE_IES_ATUAL  " +
					 "	JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa  " +
					 "	JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico  " +
					 "	JOIN corporativo.relacionamento_pessoa rel_pessoa ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
					 "	JOIN corporativo.papel_pessoa sub on sub.id_papel_pessoa = rel_pessoa.id_sub_papel " +
					 "	JOIN corporativo.pessoa pess_discente on pess_discente.id_pessoa = sub.id_pessoa  " +
					 "  JOIN corporativo.pessoa_fisica pf ON pf.id_pessoa_fisica = pess_discente.id_pessoa   " +
					 "  JOIN corporativo.identificador_registrado identificador ON identificador.id_pessoa = pess_discente.id_pessoa " +
					 "  JOIN corporativo.tipo_identificador_registrado tp ON tp.id_tipo_identificador =  identificador.id_tipo_identificador " +
					 "	JOIN ppg_online.discente_situacao_curso sit_curso ON discente.id_discente_sit_curso_atual = sit_curso.id_discente_situacao_curso  " +
					 "	JOIN ppg_online.tp_situacao_discente sit_discente ON sit_curso.id_tp_discente_situacao = sit_discente.id_tp_discente_situacao " +
					
					 " WHERE discente.dh_exclusao IS NULL " +
					 " AND programa.ID_PROGRAMA = :idPrograma " +
					 " AND pess_discente.id_pessoa = :idPessoaDiscente";
		if(isCpf) {
			sql += " AND identificador.id_tipo_identificador = " + TipoIdentificadorRegistrado.ORCID;
			sql += " AND identificador.id_tipo_identificador = " + TipoIdentificadorRegistrado.PASSAPORTE;
		}else {
			sql += " AND pes2.ID_TIPO_IDENTIFICADOR IN (" + TipoIdentificadorRegistrado.CPF + ", " + TipoIdentificadorRegistrado.ORCID +", " + TipoIdentificadorRegistrado.PASSAPORTE +") ))";
		}
		
		if(idIes > 0)
			sql += " AND dis_ies.id_instituicao_ensino = :idIes ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idPessoaDiscente", idPessoaDiscente);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		List<Discente> resultado = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			Discente discente = new Discente(parseLong(obj[i++]));
			discente.setAssociacaoIesDiscenteAtual(new DiscenteIes());
			discente.getAssociacaoIesDiscenteAtual().setId(parseLong(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().setRelacionamento(new RelacionamentoPessoa(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setDsTipoIdentificador(parseString(obj[i++]));
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().setPessoaFisica(new PessoaFisica());
			discente.getAssociacaoIesDiscenteAtual().getRelacionamento().getSubPapel().getPessoaFisica().setDtNascimento(parseDate(obj[i++]));
			
			resultado.add(discente);
			
		}
		
		return resultado.isEmpty() ? null : resultado.get(0);
	}

	public List<ColetaBolsaAnoIes> getListaAnosIes(String idsSituacao){
		String sql = "SELECT DISTINCT ce.AN_BASE"
				+ "  FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto "
				+ "  JOIN PPG_GESTAO.CALENDARIO_EVENTO ce ON ce.ID_CALENDARIO_EVENTO = foto.ID_CALENDARIO_EVENTO  "
				+ "  JOIN PPG_COLETA.ADD_DISCENTE addDi ON addDi.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA "
				+ "  JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoIes ON fotoIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA AND fotoIes.IN_PRINCIPAL_PROGRAMA_IES = 1 "
				+ " WHERE 1=1 "
				+ "   AND addDi.ID_GRAU_ACADEMICO IN (27,30,28,31) "
				+ "   AND addDi.ID_TP_DISCENTE_SITUACAO IN ("+idsSituacao+")"
				+ "   AND ce.AN_BASE BETWEEN 2021 AND 2024 "
				//+ "   AND foto.CD_PROGRAMA = '42046017015P5' "
				+ "   AND foto.TP_SITUACAO = 3 "
				+ "   AND NOT EXISTS (SELECT 1 "
				+ "                       FROM PPG_COLETA.ADD_BOLSA_DISCENTE addBolsaDi "
				+ "                      WHERE addBolsaDi.ID_ADD_DISCENTE = addDi.ID_ADD_DISCENTE "
				+ "                   ) "
				+ "   AND addDi.ID_DISCENTE_LEGADO IS NULL";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<ColetaBolsaAnoIes> listaAnos = new ArrayList<>();
		@SuppressWarnings("unchecked")
		List<BigDecimal> lista = q.getResultList();
		for (BigDecimal obj : lista) {
			ColetaBolsaAnoIes dto = new ColetaBolsaAnoIes();
			dto.setAnoBase(Integer.valueOf(obj.toString()));
//			dto.setIdIes(Long.valueOf(obj[1].toString()));
			
			listaAnos.add(dto);
		}
		
		return listaAnos;
	}

	public List<ColetaDiscenteBolsaAnoIes> getListaDiscentesPorIesAnoBase(String idsSituacao, Integer anoBase){
		String sql = "SELECT DISTINCT ce.AN_BASE AS ANO_BASE, "
				+ "       fotoIes.ID_IES,"
				+ "       addDi.ID_ADD_DISCENTE, "
				+ "       addDi.ID_PESSOA, "
				+ "       addDi.ID_DISCENTE, "
				+ "       addDi.NR_DOCUMENTO_DISCENTE, "
				+ "       addDi.ID_TP_IDENTIFICADOR_DISCENTE, "
				+ "       addDi.NM_DISCENTE "
				+ "  FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto "
				+ "  JOIN PPG_GESTAO.CALENDARIO_EVENTO ce ON ce.ID_CALENDARIO_EVENTO = foto.ID_CALENDARIO_EVENTO  "
				+ "  JOIN PPG_COLETA.ADD_DISCENTE addDi ON addDi.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA "
				+ "  JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoIes ON fotoIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA AND fotoIes.IN_PRINCIPAL_PROGRAMA_IES = 1 "
				+ " WHERE 1=1 "
				+ "   AND addDi.ID_GRAU_ACADEMICO IN (27,30,28,31) "
				+ "   AND ce.AN_BASE BETWEEN 2021 AND 2024 "
				//+ "   AND foto.CD_PROGRAMA = '42046017015P5' "
				+ "   AND addDi.ID_TP_DISCENTE_SITUACAO IN ("+idsSituacao+")"
				+ "   AND foto.TP_SITUACAO = 3 "
				+ "   AND NOT EXISTS (SELECT 1 "
				+ "                       FROM PPG_COLETA.ADD_BOLSA_DISCENTE addBolsaDi "
				+ "                      WHERE addBolsaDi.ID_ADD_DISCENTE = addDi.ID_ADD_DISCENTE "
				+ "                   ) "
				+ "   AND addDi.ID_DISCENTE_LEGADO IS NULL "
				+ "   AND ce.AN_BASE =  "+anoBase;
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<ColetaDiscenteBolsaAnoIes> listaAnos = new ArrayList<>();
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i =2;
			ColetaDiscenteBolsaAnoIes dto = new ColetaDiscenteBolsaAnoIes();
			dto.setIdAddDiscente(Long.valueOf(obj[i++].toString()));
			dto.setIdPessoa(Long.valueOf(obj[i++].toString()));
			dto.setIdDiscente(Long.valueOf(obj[i++].toString()));
			dto.setNumeroIdentificador(obj[i++].toString());
			dto.setTipoIdentificador(Long.valueOf(obj[i++].toString()));
			dto.setNmPessoa(obj[i++].toString());
			
			listaAnos.add(dto);
		}
		
		return listaAnos;
	}
	
	public Long getIdAddDiscente(String nrDocumento, Integer anoBase) {
		String sql = "SELECT ad.ID_ADD_DISCENTE "
				+ "  FROM ppg_coleta.ADD_DISCENTE ad "
				+ "  JOIN ppg_coleta.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto ON ad.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA "
				+ "  JOIN ppg_gestao.CALENDARIO_EVENTO ce ON foto.ID_CALENDARIO_EVENTO = ce.ID_CALENDARIO_EVENTO "
				+ " WHERE NR_DOCUMENTO_DISCENTE = '"+nrDocumento+"' AND ce.AN_BASE = "+anoBase+" AND foto.TP_SITUACAO = 3 AND ad.ID_GRAU_ACADEMICO IN (27,30,28,31)";
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<BigDecimal> lista = (List<BigDecimal>) q.getResultList();
		return lista.get(0).longValue();
	}
	
	public List<SituacaoAddDiscenteDto> retornaListaSituacaoAddDiscente(){
		String sql = "SELECT DISTINCT "
				+ " addDi.ID_TP_DISCENTE_SITUACAO, "
				+ " addDi.NM_SITUACAO_DISCENTE "
				+ "  FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto "
				+ "  JOIN PPG_GESTAO.CALENDARIO_EVENTO ce ON ce.ID_CALENDARIO_EVENTO = foto.ID_CALENDARIO_EVENTO "
				+ "  JOIN PPG_COLETA.ADD_DISCENTE addDi ON addDi.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA "
				+ "  JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoIes ON fotoIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA AND fotoIes.IN_PRINCIPAL_PROGRAMA_IES = 1  "
				+ " WHERE 1=1 "
				+ "   AND addDi.ID_GRAU_ACADEMICO IN (27,30,28,31) "
				+ "   AND ce.AN_BASE BETWEEN 2021 AND 2024 "
				+ "   AND foto.TP_SITUACAO = 3 "
				+ "   AND NOT EXISTS (SELECT 1 "
				+ "                       FROM PPG_COLETA.ADD_BOLSA_DISCENTE addBolsaDi "
				+ "                      WHERE addBolsaDi.ID_ADD_DISCENTE = addDi.ID_ADD_DISCENTE "
				+ "                   ) "
				+ "   AND addDi.ID_DISCENTE_LEGADO IS NULL";
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = (List<Object[]>) q.getResultList();
		List<SituacaoAddDiscenteDto> listaRetorno = new ArrayList<>();
		for (Object[] obj : lista) {
			SituacaoAddDiscenteDto situacao = new SituacaoAddDiscenteDto();
			situacao.setId(Integer.valueOf(obj[0].toString()));
			situacao.setNome(obj[1].toString());
			listaRetorno.add(situacao);
		}
		
		return listaRetorno;
	}

}