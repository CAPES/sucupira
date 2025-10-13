package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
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
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Responsável realizar as consultas que diz respeito aos participantes externos
 * 
 * @author Jusabe Samuel
 *
 */
public class ParticipanteExternoDao extends GenericDao{

	private static final long serialVersionUID = 592428461716084769L;

	@Inject
    TipoParticipacaoParticipanteExternoDao tipoParticipacaoParticipanteExternoDao;
	
	/**
	 * Responsável por recuperar os {@link ParticipanteProgramaIes} de acordo com o nome/cpf, 
	 * o programa e ano
	 * 
	 * @param cpfNome
	 * @param idPrograma
	 * @param ano
	 * @return
	 */
	public List<ParticipanteProgramaIes> findByNomeCpfProgramaAno(String cpfNome, long idPrograma, int ano, Date dataConsulta, long idIes, boolean trazerInativos){
		
		String sql = 	" SELECT DISTINCT pessoa.id_pessoa, pessoa.nm_pessoa, partProgIes.ID_PARTICIPANTE_PPG_IES, relacionamento.id_relacionamento, partProgIes.id_programa_instituicao_ensino, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO " +
		
						" FROM ppg_online.participante_ppg_ies partProgIes " +
						" JOIN corporativo.relacionamento_pessoa relacionamento ON  partProgIes.id_relacionamento=relacionamento.id_relacionamento  " +
						" JOIN corporativo.papel_pessoa subpapel ON      relacionamento.id_sub_papel=subpapel.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON  subpapel.id_pessoa = pessoa.id_pessoa " +
						" JOIN ppg_gestao.programa_instituicao_ensino pies ON partProgIes.id_programa_instituicao_ensino = pies.ID_PROGRAMA_INSTITUICAO_ENSINO " +
						" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = pies.ID_INSTITUICAO_ENSINO  " +						
						" LEFT JOIN ppg_online.TP_PARTICIPACAO_PARTICIPANTE tipoPartExt ON partProgIes.ID_PARTICIPANTE_PPG_IES = tipoPartExt.ID_PARTICIPANTE_PPG_IES " +
						
						" WHERE ( " +
						"	" + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":cpfNome") + " " +
						"	OR " + SQLUtil.gerarLikeSemAcentos("pessoa.ds_identificador_registrado", ":cpfNome") + " " +
						" ) ";
		
		if(idPrograma > 0)
			sql += " AND pies.ID_PROGRAMA = :idPrograma ";
		
		if(idIes > 0)
			sql += " AND pies.id_instituicao_ensino = :idIes ";
		
		if(!trazerInativos){
			if(ano > 0){
				sql += 	" AND ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"		AND (tipoPartExt.dh_fim IS NULL " +
						"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
						"		) " +
						" 	) OR partProgIes.id_participante_ppg_ies not in ( " +
						"		select tipoPartExt2.id_participante_ppg_ies " +
						"		from ppg_online.tp_participacao_participante tipoPartExt2 " + 
						"	) " +
						" ) ";
			}else if(dataConsulta != null){
				sql += 	" AND (tipoPartExt.dh_inicio <= :dataConsulta " +
						"		AND (tipoPartExt.dh_fim IS NULL " +
						"			OR tipoPartExt.dh_fim >= :dataConsulta " +
						"		) " +
						" 		OR partProgIes.id_participante_ppg_ies NOT IN ( " +
						"			select tipoPartExt2.id_participante_ppg_ies " +
						"			from ppg_online.tp_participacao_participante tipoPartExt2 " + 
						"		) " +
						"	) ";
			}
		}
		
		sql+=" ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("cpfNome", "%"+cpfNome.toUpperCase()+"%");
		q.setParameter("cpfNome", "%"+cpfNome.toUpperCase()+"%");
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(!trazerInativos){
			if(ano > 0)
				q.setParameter("ano", ano);
			else if(dataConsulta != null)
				q.setParameter("dataConsulta", dataConsulta);
		}
		
		List<ParticipanteProgramaIes> participantes = new ArrayList<ParticipanteProgramaIes>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
			participante.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			participante.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino());
			participante.inicializaObjs();
			
			participante.getPessoa().setId(((BigDecimal)obj[i++]).longValue());
			participante.getPessoa().setNmPessoa((String)obj[i++]);
			participante.setId(((BigDecimal)obj[i++]).longValue());
			participante.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());

			participante.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());			
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			participantes.add(participante);
		}
		
		return participantes;
	}
	
	/**
	 * Retorna o {@link ParticipanteProgramaIes} baseado na pessoa, programa de Instituição
	 * de Ensino e ano
	 * 
	 * @param idPessoa
	 * @param idProgramaIes
	 * @param ano
	 * @return
	 */
	public List<ParticipanteProgramaIes> findByPessoaPrograma(long idPessoa, long idPrograma, long idParticipante){
		
		String hql = 	" SELECT DISTINCT  " +
						" 	ppi.id, " +
						" 	programaInstituicaoEnsino.id, " +
						"	programaInstituicaoEnsino.instituicaoEnsino.id, "+
						"	programaInstituicaoEnsino.instituicaoEnsino.nmPessoa, "+
						"	programaInstituicaoEnsino.instituicaoEnsino.sgInstituicaoEnsino, " +
						"	pessoa.id, " +
						" 	pessoa.nmPessoa, " +
						" 	rel_pessoa.id, " +
						"	tpp.id, " +
						"	tpp.dataInicio, " +
						"	tpp.dataFim " +
						" FROM ParticipanteProgramaIes ppi " +
						" LEFT JOIN ppi.tiposParticipacao tpp " +
						" JOIN ppi.relacionamentoPessoa rel_pessoa " +
						" JOIN rel_pessoa.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" JOIN ppi.programaInstituicaoEnsino programaInstituicaoEnsino " +
						" JOIN programaInstituicaoEnsino.instituicaoEnsino ies	" +
						" JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " +
						" WHERE rel_ocorrencia.dtFimRelacionamento IS NULL " +
						" AND programaInstituicaoEnsino.programa.id = :idPrograma " +
						" AND pessoa.id = :idPessoa ";
		
		if(idParticipante > 0)
			hql += " AND ppi.id <> :idParticipante ";
		
		hql += " ORDER BY pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		if(idParticipante > 0)
			q.setParameter("idParticipante", idParticipante);
		
		List<ParticipanteProgramaIes> participantesPrograma = new ArrayList<ParticipanteProgramaIes>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
			participante.inicializaObjs();

			participante.setId((Long)obj[i++]);
			
			if(participantesPrograma.contains(participante))
				participante = participantesPrograma.get(participantesPrograma.indexOf(participante));
			else
				participantesPrograma.add(participante);
			
			participante.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino((Long)obj[i++]));
			participante.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino((Long)obj[i++]));
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			participante.getPessoa().setId((Long)obj[i++]);
			participante.getPessoa().setNmPessoa((String)obj[i++]);
			
			participante.getRelacionamentoPessoa().setId((Long)obj[i++]);
			
			if(ValidatorUtil.isEmpty(participante.getTiposParticipacao())) {
				participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			}else {
			TipoParticipacaoParticipanteExterno tpp = new TipoParticipacaoParticipanteExterno();
				
					tpp.setId((Long)obj[i++]);
					tpp.setDataInicio((Date)obj[i++]);
					tpp.setDataFim((Date)obj[i++]);
					
					participante.getTiposParticipacao().add(tpp);
			}
		}
		return participantesPrograma;
	}

	public List<ParticipanteProgramaIes> findAnoByPessoaProgramaIes(long idPessoa, long idPrograma, long idParticipante,
			long idIes) {

		String hql = " SELECT DISTINCT  " + " 	ppi.id, " + " 	programaInstituicaoEnsino.id, "
				+ "	programaInstituicaoEnsino.instituicaoEnsino.id, "
				+ "	programaInstituicaoEnsino.instituicaoEnsino.nmPessoa, "
				+ "	programaInstituicaoEnsino.instituicaoEnsino.sgInstituicaoEnsino, " + "	pessoa.id, "
				+ " 	pessoa.nmPessoa, " + " 	rel_pessoa.id, " + "	tpp.id, " + "	tpp.dataInicio, "
				+ "	tpp.dataFim " + " FROM ParticipanteProgramaIes ppi " + " LEFT JOIN ppi.tiposParticipacao tpp "
				+ " JOIN ppi.relacionamentoPessoa rel_pessoa " + " JOIN rel_pessoa.subPapel subPapel "
				+ " JOIN subPapel.pessoa pessoa " + " JOIN ppi.programaInstituicaoEnsino programaInstituicaoEnsino "
				+ " JOIN programaInstituicaoEnsino.instituicaoEnsino ies	"
				+ " JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " + " WHERE 1=1 "
				+ " AND programaInstituicaoEnsino.programa.id = :idPrograma " + " AND pessoa.id = :idPessoa "
				+ " AND ies.id = :idIes";

		if (idParticipante > 0)
			hql += " AND ppi.id <> :idParticipante ";

		hql += " ORDER BY pessoa.nmPessoa ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idIes", idIes);
		if (idParticipante > 0)
			q.setParameter("idParticipante", idParticipante);

		List<ParticipanteProgramaIes> participantesPrograma = new ArrayList<ParticipanteProgramaIes>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {

			int i = 0;

			ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
			participante.inicializaObjs();

			participante.setId((Long) obj[i++]);

			if (participantesPrograma.contains(participante))
				participante = participantesPrograma.get(participantesPrograma.indexOf(participante));
			else
				participantesPrograma.add(participante);

			participante.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino((Long) obj[i++]));
			participante.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino((Long) obj[i++]));
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String) obj[i++]);
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino()
					.setSgInstituicaoEnsino((String) obj[i++]);

			participante.getPessoa().setId((Long) obj[i++]);
			participante.getPessoa().setNmPessoa((String) obj[i++]);

			participante.getRelacionamentoPessoa().setId((Long) obj[i++]);

			participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			TipoParticipacaoParticipanteExterno tpp = new TipoParticipacaoParticipanteExterno();

			tpp.setId((Long) obj[i++]);
			tpp.setDataInicio((Date) obj[i++]);
			tpp.setDataFim((Date) obj[i++]);

			participante.getTiposParticipacao().add(tpp);

		}

		return participantesPrograma;

	}

	/**
	 * Retorna o {@link ParticipanteProgramaIes} baseado na pessoa, programa de Instituição
	 * de Ensino e ano
	 * 
	 * @param idPessoa
	 * @param idProgramaIes
	 * @param ano
	 * @return
	 */
	public List<ParticipanteProgramaIes> findByParticipantePrograma(long idPessoa, long idPrograma, long idParticipante){
		
		String hql = 	" SELECT DISTINCT  " +
						" 	ppi.id, " +
						" 	programaInstituicaoEnsino.id, " +
						"	programaInstituicaoEnsino.instituicaoEnsino.id, "+
						"	programaInstituicaoEnsino.instituicaoEnsino.nmPessoa, "+
						"	programaInstituicaoEnsino.instituicaoEnsino.sgInstituicaoEnsino, " +
						"	pessoa.id, " +
						" 	pessoa.nmPessoa, " +
						" 	rel_pessoa.id, " +
						"	tpp.id, " +
						"	tpp.dataInicio, " +
						"	tpp.dataFim " +
						" FROM ParticipanteProgramaIes ppi " +
						" LEFT JOIN ppi.tiposParticipacao tpp " +
						" JOIN ppi.relacionamentoPessoa rel_pessoa " +
						" JOIN rel_pessoa.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" JOIN ppi.programaInstituicaoEnsino programaInstituicaoEnsino " +
						" JOIN programaInstituicaoEnsino.instituicaoEnsino ies	" +
						" JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " +
						" WHERE tpp.dataFim IS NULL " +
						" AND programaInstituicaoEnsino.programa.id = :idPrograma " +
						" AND pessoa.id = :idPessoa ";
						
		
		if(idParticipante > 0)
			hql += " AND ppi.id <> :idParticipante ";
		
		hql += " ORDER BY pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		if(idParticipante > 0)
			q.setParameter("idParticipante", idParticipante);
		
		List<ParticipanteProgramaIes> participantesPrograma = new ArrayList<ParticipanteProgramaIes>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
			participante.inicializaObjs();

			participante.setId((Long)obj[i++]);
			
			if(participantesPrograma.contains(participante))
				participante = participantesPrograma.get(participantesPrograma.indexOf(participante));
			else
				participantesPrograma.add(participante);
			
			participante.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino((Long)obj[i++]));
			participante.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino((Long)obj[i++]));
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa((String)obj[i++]);
			participante.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[i++]);
			
			participante.getPessoa().setId((Long)obj[i++]);
			participante.getPessoa().setNmPessoa((String)obj[i++]);
			
			participante.getRelacionamentoPessoa().setId((Long)obj[i++]);
			
			
				participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			TipoParticipacaoParticipanteExterno tpp = new TipoParticipacaoParticipanteExterno();
				
					tpp.setId((Long)obj[i++]);
					tpp.setDataInicio((Date)obj[i++]);
					tpp.setDataFim((Date)obj[i++]);
					
					participante.getTiposParticipacao().add(tpp);
				
			
		}
		
		return participantesPrograma;
	}

	/**
	 * Retorna o {@link ParticipanteProgramaIes} baseado na pessoa, programa de Instituição
	 * de Ensino e ano
	 * 
	 * @param idPessoa
	 * @param idProgramaIes
	 * @param ano
	 * @return
	 */
	public ParticipanteProgramaIes findByPessoaProgramasAno(long idPessoa, long idPrograma, int ano){
		
		String hql = 	" SELECT DISTINCT pessoa.id, pessoa.nmPessoa, ppi.id, rel_pessoa.id " +
						" FROM ParticipanteProgramaIes ppi " +
						" LEFT JOIN ppi.tiposParticipacao tpp " +
						" JOIN ppi.relacionamentoPessoa rel_pessoa " +
						" JOIN rel_pessoa.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" JOIN ppi.programaInstituicaoEnsino programaInstituicaoEnsino " +
						" JOIN programaInstituicaoEnsino.programa prog "+
						" JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " +
						
						" WHERE prog.id = :idPrograma " +
						" AND pessoa.id = :idPessoa ";
		
		if(ano > 0)
			hql +=  " AND ((EXTRACT(YEAR FROM tpp.dataInicio) <= :ano " +
					"		AND (tpp.dataFim IS NULL " +
					"			OR EXTRACT(YEAR FROM tpp.dataFim) >= :ano " +
					"		) " +
					" 	) OR ppi.id not in ( " +
					"		SELECT tpp2.participanteProgramaIes.id " +
					"		FROM TipoParticipacaoParticipanteExterno tpp2 " +
					"	) " +
					" ) ";
		
		
		hql += " ORDER BY pessoa.nmPessoa ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);

		if(ano > 0)
			q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			
			int i = 0;
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
			participante.inicializaObjs();
			
			participante.getPessoa().setId((Long)obj[i++]);
			participante.getPessoa().setNmPessoa((String)obj[i++]);
			participante.setId((Long)obj[i++]);
			participante.getRelacionamentoPessoa().setId((Long)obj[i++]);
			
			return participante;
		}
		
		return null;
	}
	
	/**
	 * Retorna o total de {@link ParticipanteProgramaIes} baseado no programa, 
	 * Instituição de Ensino e ano
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param ano
	 * @return
	 */
	public int findTotalParticipantes(long idPrograma, long idIes, int ano) {
		
		String sql = 	" select count(distinct ppIes.ID_PARTICIPANTE_PPG_IES) " +
						" from ppg_online.participante_ppg_ies ppIes " +
						" inner join ppg_gestao.programa_instituicao_ensino pIes on pIes.id_programa_instituicao_ensino = ppIes.id_programa_instituicao_ensino " +
						" inner join corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = ppIes.id_relacionamento " +
						
						//IES Principal
						" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PPIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						
						//Tipo de Participacao
						" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON ppIes.ID_PARTICIPANTE_PPG_IES = tipoPartExt.id_participante_ppg_ies " +
						" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
		
						" WHERE ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"		AND (tipoPartExt.dh_fim IS NULL " +
						"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
						"		) " +
						" 	) OR ppIes.id_participante_ppg_ies not in ( " +
						"		select tipoPartExt2.id_participante_ppg_ies " +
						"		from ppg_online.tp_participacao_participante tipoPartExt2 " + 
						"	) " +
						" ) ";
		
		if (idPrograma > 0)
			sql += " AND pIes.id_programa = :idPrograma ";
		
		if(idIes > 0)
			sql += " AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
		    	   "      OR PIES.ID_INSTITUICAO_ENSINO = :idIes) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		BigDecimal num = (BigDecimal) q.getSingleResult();
		return num.intValue();
	}
	
	/**
	 * Método que retorna um mapa com o {@link Programa} e o tipo da participação do docente nos programas 
	 * passados como parâmetro
	 * (Docente, Discente ou Participante Externo)
	 * 
	 * @return
	 */
	public Map<Long, List<Programa>> findAtuacaoParticipanteExternoByPrograma(long idPessoa, int ano){
	
		String sql = "select distinct " +
					 " ies.id_instituicao_ensino, " +
					 " programa.id_programa, " +
					 " programa.nm_programa, " +
					 " programa.cd_programa_ppg " +
					 " from ppg_online.participante_ppg_ies part_ppg " +
					 " join ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = part_ppg.id_programa_instituicao_Ensino " +
					 " join ppg_gestao.programa_ppg programa on programa.id_programa = pies.id_programa " +
					 " join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pies.id_instituicao_ensino " +
					 " join corporativo.relacionamento_pessoa rp on (rp.id_relacionamento = part_ppg.id_relacionamento) "  +
					 " JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON rp.id_relacionamento = relOcorrencia.id_relacionamento " + 
					 " join corporativo.papel_pessoa pp on pp.id_papel_pessoa = rp.id_sub_papel " +
					 " join corporativo.pessoa p on p.id_pessoa = pp.id_pessoa  " +
					 
					//Tipo de Participacao
					" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON part_ppg.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
					" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
					
					" WHERE p.id_pessoa = :idPessoa" +
					" AND relOcorrencia.dt_fim_relacionamento IS NULL " +
					" AND ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
					"		AND (tipoPartExt.dh_fim IS NULL " +
					"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
					"		) " +
					" 	) OR part_ppg.id_participante_ppg_ies not in ( " +
					"		select tipoPartExt2.id_participante_ppg_ies " +
					"		from ppg_online.tp_participacao_participante tipoPartExt2 " + 
					"	) " +
					" ) ";
					 
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano); 
		q.setParameter("idPessoa", idPessoa);
		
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
	
	public ParticipanteProgramaIes findParticipanteByRelacionamentoProgIes(long idRelPessoa, long idProgIes){		
			String hql =	" SELECT ppies.id" +
							" FROM ParticipanteProgramaIes ppies " +
							" JOIN ppies.relacionamentoPessoa relPessoa " +
							" JOIN ppies.programaInstituicaoEnsino pies " +						
							" WHERE relPessoa.id = :idRelPessoa " +
							" AND pies.id = :idProgIes  ";
	
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idRelPessoa", idRelPessoa);
			q.setParameter("idProgIes", idProgIes);			
			@SuppressWarnings("unchecked")
			List<Long> lista = q.getResultList();
			for (Long obj : lista) {				
				ParticipanteProgramaIes participante = new ParticipanteProgramaIes();				
				participante.setId(obj);				
				return participante;
			}			
			return null;	
	}
	
	private String selectGeral() {
		String sql = " SELECT DISTINCT partProgIes.id_participante_ppg_ies, " +
						" relPessoa.id_relacionamento, pessoa.id_pessoa, pessoa.nm_pessoa as nm_participante, " +
						" pessoa_fisica.tp_genero, pessoa_fisica.dt_nascimento, pais.nm_pais, " +
						" COALESCE(pessoa_ies_origem.nm_pessoa, '') AS nome_ies_origem, COALESCE(ies_origem.sg_instituicao_ensino, ''), programaIes.id_programa_instituicao_ensino, " + 
				" orcid.ds_identificador_registrado as orcid " +
		
 				" FROM ppg_online.participante_ppg_ies partProgIes " +
						
						//IES Principal
						" INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PARTPROGIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
						
						//Relacionamento, PessoaFisica
						" JOIN corporativo.relacionamento_pessoa relPessoa ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						
						//PessoaFisica e Nacionalidade
						" JOIN corporativo.pessoa_fisica pessoa_fisica ON papelPessoa.id_pessoa = pessoa_fisica.id_pessoa_fisica " +
						" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
						
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
						
						//Instituição de Origem
						" LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
						" LEFT JOIN corporativo.pessoa pessoa_ies_origem ON pessoa_ies_origem.id_pessoa = ies_origem.id_instituicao_ensino " +
						
						//Tipo de Participacao
						" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
						
						//Bolsa de Produtividade
						" LEFT JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pessoa.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
		
						//ORCID
						" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
						
						" WHERE 1=1 ";
		return sql;
	}
	public List<ParticipanteProgramaIes> findGeralPeriodo(String nomeParticipante, Long idIes, Long idPrograma, List<TipoParticipacao> tiposParticipacao, String bolsaProdutividade, PaginacaoListagem paginacao, Date dataInicial, Date dataFinal){
		boolean whereIes = (idIes != null && idIes > 0);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0);
		boolean whereNomeParticipante = (nomeParticipante != null && !nomeParticipante.isEmpty());
		boolean whereTipoParticipacao = !ValidatorUtil.isEmpty(tiposParticipacao);

		String sql = selectGeral();

		if(isNotEmpty(dataInicial) && isNotEmpty(dataFinal)){
			sql += 	" AND tipoPartExt.dh_inicio BETWEEN :dataInicial AND :dataFinal ";
			sql +=  " AND tipoPartExt.dh_fim is null OR ( tipoPartExt.dh_fim BETWEEN :dataInicial AND  :dataFinal )";
		}

		if(whereTipoParticipacao)
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tipo.id_tp_participacao", tiposParticipacao) ;

		if(whereNomeParticipante)
			sql += "AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomeParticipante") + " ";

		if(whereIes)
			sql += "AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR programaIes.id_instituicao_ensino = :idIes) ";

		if(wherePrograma)
			sql += "AND programaIes.id_programa = :idPrograma ";

		if(isNotEmpty(bolsaProdutividade))
			sql += " AND UPPER(bolsa.categoria) = UPPER(:bolsaProdutividade) ";

		sql += "ORDER BY pessoa.nm_pessoa";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);

		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);

		if(isNotEmpty(dataInicial) && isNotEmpty(dataFinal)){
			q.setParameter("dataInicial", dataInicial );
			q.setParameter("dataFinal", dataFinal);
		}


		if(whereNomeParticipante)
			q.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");

		if(whereIes)
			q.setParameter("idIes", idIes);

		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);

		if(isNotEmpty(bolsaProdutividade))
			q.setParameter("bolsaProdutividade", bolsaProdutividade);

		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT partProgIes.id_participante_ppg_ies) " + sql);
			count.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);

			count.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);

			if(whereNomeParticipante)
				count.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");

			if(whereIes)
				count.setParameter("idIes", idIes);

			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);

			if(isNotEmpty(bolsaProdutividade))
				count.setParameter("bolsaProdutividade", bolsaProdutividade);

			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		return preparaByResultado(lista);
	}

	/**
	 * Retorna uma coleção de {@link ParticipanteProgramaIes} pelo nome do participante
	 *
	 * @param nomeParticipante
	 * @param idIes
	 * @param idPrograma
	 * @param tiposParticipacao
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public List<ParticipanteProgramaIes> findGeral(String nomeParticipante, Long idIes, Long idPrograma, List<TipoParticipacao> tiposParticipacao, int ano, String bolsaProdutividade, PaginacaoListagem paginacao){

		boolean whereIes = (idIes != null && idIes > 0);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0);
		boolean whereNomeParticipante = (nomeParticipante != null && !nomeParticipante.isEmpty());
		boolean whereTipoParticipacao = !ValidatorUtil.isEmpty(tiposParticipacao);

		String sql = selectGeral();
						
						if(ano > 0){
						
							sql +=  " AND ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
									"		AND (tipoPartExt.dh_fim IS NULL " +
									"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
									"		) " +
									" 	) OR partProgIes.id_participante_ppg_ies not in ( " +
									"		select tipoPartExt2.id_participante_ppg_ies " +
									"		from ppg_online.tp_participacao_participante tipoPartExt2 " + 
									"	) " +
									" ) ";
						}
		
		if(whereTipoParticipacao)
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tipo.id_tp_participacao", tiposParticipacao) ;
				
		if(whereNomeParticipante)
			sql += "AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomeParticipante") + " ";
		
		if(whereIes)
			sql += "AND (PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR programaIes.id_instituicao_ensino = :idIes) ";
				
		if(wherePrograma)
			sql += "AND programaIes.id_programa = :idPrograma ";
		
		if(isNotEmpty(bolsaProdutividade))
			sql += " AND UPPER(bolsa.categoria) = UPPER(:bolsaProdutividade) ";
		
		sql += "ORDER BY pessoa.nm_pessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
		
		if(whereNomeParticipante)
			q.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(isNotEmpty(bolsaProdutividade))
			q.setParameter("bolsaProdutividade", bolsaProdutividade);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT partProgIes.id_participante_ppg_ies) FROM (" + sql + ") partProgIes");
			count.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
			
			if(ano > 0)
				count.setParameter("ano", ano);
			count.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);

			if(whereNomeParticipante)
				count.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(isNotEmpty(bolsaProdutividade))
				count.setParameter("bolsaProdutividade", bolsaProdutividade);
			
			//paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		return preparaByResultado(lista);
	}

	private List<ParticipanteProgramaIes> preparaByResultado(List<Object[]> lista) {
		List<ParticipanteProgramaIes> todosParticipantes = new ArrayList<ParticipanteProgramaIes>();
		
		for(Object[] obj : lista){
			int i = 0;

			ParticipanteProgramaIes p = new ParticipanteProgramaIes();
			p.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());
			p.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			p.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			p.inicializaObjs();
			
			PessoaFisica pf = new PessoaFisica();
			pf.setPais(new Pais());
			
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			pf.setId(((BigDecimal)obj[i++]).longValue());
			pf.setNmPessoa((String)obj[i++]);
			pf.setTpGenero((String)obj[i++]);
			pf.setDtNascimento((Date)obj[i++]);
			pf.getPais().setNmPais((String)obj[i++]);
			
			p.getRelacionamentoPessoa().getSubPapel().setPessoa(pf);
			
			p.getInstituicaoEnsinoOrigem().setNmPessoa((String)obj[i++]);
			p.getInstituicaoEnsinoOrigem().setSgInstituicaoEnsino((String)obj[i++]);
			
			p.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			
			String irOrcid = (String)obj[i++];
            if (ValidatorUtil.isNotEmpty(irOrcid)) {
            	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
            	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
            	orcid.setNumeroIdentificadorRegistrado(irOrcid);
            	if (p.getPessoaFisica().getIdentificadoresRegistrados() == null) {
            		p.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
            	}
            	p.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
            }
			
			if(!todosParticipantes.contains(p))
				todosParticipantes.add(p);
		}
		
		if(!todosParticipantes.isEmpty()){
			Map<Long, List<TipoParticipacaoParticipanteExterno>> mapaTiposParticipacao = findTiposParticipacaoByParticipantes(todosParticipantes);
			
			for(ParticipanteProgramaIes p : todosParticipantes)
				p.setTiposParticipacao(mapaTiposParticipacao.get(p.getId()));
		}
			
		
		return todosParticipantes;
	}
	
	/**
	 * Responsável por recuperar os {@link TipoParticipacaoParticipanteExterno}
	 * 
	 * @param participantesIes
	 * @param tiposPartiConsulta
	 * @return
	 */
	public Map<Long, List<TipoParticipacaoParticipanteExterno>> findTiposParticipacaoByParticipantes(Collection<ParticipanteProgramaIes> participantesIes){
		
		String sql = 	" SELECT DISTINCT tpp.id_tp_part_participante, tpp.id_participante_ppg_ies, " +
						" tp.id_tp_participacao, tp.nm_tp_participacao, tpp.dh_inicio, tpp.dh_fim " +
						" FROM ppg_online.tp_participacao_participante tpp " +
						" INNER JOIN ppg_online.tp_participacao tp ON tp.id_tp_participacao = tpp.id_tp_participacao " +
						" WHERE 1=1  ";
		
		if( ! ValidatorUtil.isEmpty(participantesIes)) 
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tpp.id_participante_ppg_ies",participantesIes);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]>resultados = q.getResultList();
		
		Map<Long, List<TipoParticipacaoParticipanteExterno>> mapParticipacao = new HashMap<Long, List<TipoParticipacaoParticipanteExterno>>();
		
		for(Object[] obj: resultados){
			int i = 0;
			
			long idTipoPartParticipacao = ((BigDecimal)obj[i++]).longValue();
			long idParticipante = ((BigDecimal)obj[i++]).longValue();
			
			TipoParticipacaoParticipanteExterno tpp = new TipoParticipacaoParticipanteExterno();
			tpp.setId(idTipoPartParticipacao);
			tpp.getParticipanteProgramaIes().setId(idParticipante);
			tpp.getTipoParticipacao().setId(((BigDecimal)obj[i++]).longValue());
			tpp.getTipoParticipacao().setNome(((String)obj[i++]));
			tpp.setDataInicio(((Date)obj[i++]));
			tpp.setDataFim(((Date)obj[i++]));
			
			if(!mapParticipacao.containsKey(idParticipante))
				mapParticipacao.put(idParticipante, new ArrayList<TipoParticipacaoParticipanteExterno>());
			
			if(!mapParticipacao.get(idParticipante).contains(tpp))
				mapParticipacao.get(idParticipante).add(tpp);
		}
	
		return mapParticipacao;
	}
	
	/**
	 * Retorna o {@link ParticipanteProgramaIes} baseado no relacionamento e no programa de Intituição
	 * de Ensino
	 * @param ano 
	 * 
	 * @param idRelacionamento
	 * @param idProgramaIes
	 * @return
	 */
	public Map<Long, ParticipanteProgramaIes> findByRelacionamentoPrograma(Collection<Long> idsRelacionamento, long idPrograma, Integer ano){
		
		String sql = " SELECT RP.ID_RELACIONAMENTO, " +
		             "        PE.ID_PARTICIPANTE_PPG_IES " +
				     "   FROM PPG_ONLINE.PARTICIPANTE_PPG_IES PE " +
				     "        INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = PE.ID_RELACIONAMENTO  " +
		             "  WHERE PE.ID_PROGRAMA = :idPrograma " +
				     "    AND " + SQLUtil.gerarStringIn("RP.ID_RELACIONAMENTO",idsRelacionamento) +
				     "    AND (EXISTS (SELECT 1 " + 
					 "                   FROM PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE TIPOPARTEXT " + 
					 "                  WHERE PE.ID_PARTICIPANTE_PPG_IES = TIPOPARTEXT.ID_PARTICIPANTE_PPG_IES " + 
					 "                    AND EXTRACT(YEAR FROM TIPOPARTEXT.DH_INICIO) <= :ano " + 
					 "                    AND (TIPOPARTEXT.DH_FIM IS NULL OR EXTRACT(YEAR FROM TIPOPARTEXT.DH_FIM) >= :ano))  " + 
					 "         OR PE.ID_PARTICIPANTE_PPG_IES NOT IN (SELECT TIPOPARTEXT2.ID_PARTICIPANTE_PPG_IES  " + 
					 "                                                 FROM PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE TIPOPARTEXT2))  ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		Map<Long, ParticipanteProgramaIes> retorno = new HashMap<Long, ParticipanteProgramaIes>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			retorno.put(parseLong(obj[0]), new ParticipanteProgramaIes(parseLong(obj[1])));
		}

		return retorno;
	}

	/**
	 * Retorna as datas de início e fim de cada tipo de participação do participante externo
	 * @param idParticipante
	 * @return
	 */
	public List<Pair<Date, Date>> findDatasNoPrograma(long idParticipante, long idPessoa, long idPrograma) {
		String hql = " SELECT DISTINCT tipo.dataInicio, tipo.dataFim " +
					 " FROM ParticipanteProgramaIes part " +
					 " JOIN part.tiposParticipacao tipo " +
					 " WHERE 1=1 ";
		
		if(idParticipante > 0)
			hql += " AND part.id = :idParticipante ";

		if(idPessoa > 0)
			hql += " AND part.relacionamentoPessoa.subPapel.pessoa.id = :idPessoa ";
		
		if(idPrograma > 0)
			hql += " AND part.programaInstituicaoEnsino.programa.id = :idPrograma";
		
		hql += " ORDER BY tipo.dataInicio ";
		
		Query q = getEntityManager().createQuery(hql);
		
		if(idParticipante > 0)
			q.setParameter("idParticipante", idParticipante);
		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			datas.add(new Pair<Date, Date>((Date)obj[0], (Date)obj[1]));
		}
		
		return datas;
	}
	
	/**
	 * Consulta os participantes externos na base normal no portal público
	 * 
	 * @param nomeParticipante
	 * @param idIes
	 * @param idPrograma
	 * @param idTipoParticipacao
	 * @param paginacao
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<ParticipanteProgramaIes> consultaPUBLICO(String nomeParticipante, long idIes, long idPrograma, int ano, List<TipoParticipacao> tiposParticipacoes, PaginacaoListagem paginacao){
		
		boolean whereNomeParticipante = (nomeParticipante != null && !nomeParticipante.isEmpty());
		boolean whereTipoParticipacao = (tiposParticipacoes != null && !tiposParticipacoes.isEmpty());
		
		String select = " SELECT DISTINCT partProgIes.id_participante_ppg_ies, " +
						" pessoa.nm_pessoa ";
		
		String sql = 	"FROM ppg_online.participante_ppg_ies partProgIes " +
		
						"JOIN corporativo.relacionamento_pessoa relPessoa " +
						"	ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
						"JOIN corporativo.papel_pessoa papelPessoa " +
						"	ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						"JOIN corporativo.pessoa pessoa " +
						"	ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						"JOIN corporativo.relacionamento_ocorrencia relOcorrencia " +
						"	ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
						"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
						"	ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
						
						//Tipo de Participacao
						" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
						
						" WHERE relOcorrencia.dt_fim_relacionamento IS NULL " +
						" AND programaIes.id_instituicao_ensino = :idIes " +
						" AND programaIes.id_programa = :idPrograma " + 
						" AND ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"		AND (tipoPartExt.dh_fim IS NULL " +
						"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
						"		) " +
						" 	) OR partProgIes.id_participante_ppg_ies not in ( " +
						"		select tipoPartExt2.id_participante_ppg_ies " +
						"		from ppg_online.tp_participacao_participante tipoPartExt2 " + 
						"	) " +
						" ) ";
		
		if(whereNomeParticipante)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomeParticipante");
		
		if(whereTipoParticipacao)
			sql += " AND " + SQLUtil.gerarStringInPersistDB("tipo.id_tp_participacao", tiposParticipacoes);
		
		sql += "  ORDER BY pessoa.nm_pessoa";
					 
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("ano", ano);
		q.setParameter("idIes", idIes);
		q.setParameter("idPrograma", idPrograma);
		
		if(whereNomeParticipante)
			q.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(1) FROM (" +select + sql +")");
			count.setParameter("ano", ano);
			count.setParameter("idIes", idIes);
			count.setParameter("idPrograma", idPrograma);

			if(whereNomeParticipante)
				count.setParameter("nomeParticipante", nomeParticipante);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<ParticipanteProgramaIes> participantes = new ArrayList<ParticipanteProgramaIes>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;

			long idParticipante = ((BigDecimal)obj[i++]).longValue();
			String nmParticipante = (String)obj[i++];

			ParticipanteProgramaIes ppies = new ParticipanteProgramaIes();
			ppies.inicializaObjs();
			ppies.setId(idParticipante);
			ppies.getPessoa().setNmPessoa(nmParticipante);

            participantes.add(ppies);

		}

        if(ValidatorUtil.isNotEmpty(participantes)) {
            Map<Long, List<TipoParticipacaoParticipanteExterno>> tiposParticipacao = tipoParticipacaoParticipanteExternoDao.findTiposParticipacaoByParticipantes(participantes,null);
            for(ParticipanteProgramaIes p : participantes) {
                p.setTiposParticipacao(tiposParticipacao.get(p.getId()));
            }
        }


		return participantes;
	}
	
	/**
	 * Método responsável por retornar o quantitativo de Participantes Externos 
	 * 
	 * @param nomePrograma
	 * @param idIes
	 * @return
	 */
	public long findQuantitativoParticipanteExterno (long ano, long idIes, long idPrograma) {
		String select = "SELECT COUNT(DISTINCT partProgIes.id_participante_ppg_ies) ";
		
		String sql = 	"FROM ppg_online.participante_ppg_ies partProgIes " +
				
						"JOIN corporativo.relacionamento_pessoa relPessoa " +
						"	ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
						"JOIN corporativo.papel_pessoa papelPessoa " +
						"	ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						"JOIN corporativo.pessoa pessoa " +
						"	ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						"JOIN corporativo.relacionamento_ocorrencia relOcorrencia " +
						"	ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
						"JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
						"	ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
						
						//Tipo de Participacao
						" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
						
						" WHERE relOcorrencia.dt_fim_relacionamento IS NULL " +
						" AND programaIes.id_instituicao_ensino = :idIes " +
						" AND programaIes.id_programa = :idPrograma " + 
						" AND ((EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"		AND (tipoPartExt.dh_fim IS NULL " +
						"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
						"		) " +
						" 	) OR partProgIes.id_participante_ppg_ies not in ( " +
						"		select tipoPartExt2.id_participante_ppg_ies " +
						"		from ppg_online.tp_participacao_participante tipoPartExt2 " + 
						"	) " +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("ano", ano);
		q.setParameter("idIes", idIes);
		q.setParameter("idPrograma", idPrograma);
		
		Long quant = ((BigDecimal) q.getSingleResult()).longValue();
		
		return quant;
	}
	
	/**
	 * Busca o participante externo na base normal no portal público
	 * 
	 * @param idParticipanteProgIes
	 * @return
	 */
	public HashMap<String, Object> findParticipantePUBLICO(long idParticipanteProgIes) {
		String sql = 	" SELECT DISTINCT partProgIes.id_participante_ppg_ies, " +
						" programa.nm_programa, programa.cd_programa_ppg, " +
						" pessoa_ies.nm_pessoa AS nome_ies, ies.sg_instituicao_ensino AS sigla_ies, " +
						" pessoa_ies_origem.nm_pessoa AS nome_ies_origem, ies_origem.sg_instituicao_ensino AS sigla_ies_origem, " +
						" pais_origem.nm_pais as pais_ies_origem, pais.nm_pais as nacionalidade, " +
						" pessoa.nm_pessoa as nome_participante, COALESCE(bolsa.categoria, '-') as bolsa, " +
						" pessoa_ies_titulo.nm_pessoa AS nome_ies_titulo, ies_titulo.sg_instituicao_ensino AS sigla_ies_titulo, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" titulo_part.dt_inicio_titulo, titulo_part.dt_fim_titulo,  " +
						" area.nm_area_conhecimento, pais_titulo.nm_pais AS nome_pais_titulo, " +
						" tipo.id_tp_participacao, tipo.nm_tp_participacao " +
						
						" FROM ppg_online.participante_ppg_ies partProgIes " +
						" JOIN corporativo.relacionamento_pessoa relPessoa " +
						"	ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papelPessoa " +
						"	ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa " +
						"	ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
						" JOIN ppg_gestao.programa_instituicao_ensino programaIes " +
						"	ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
						" JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = programaIes.id_programa " +
						" JOIN corporativo.instituicao_ensino ies " +
						"	ON ies.id_instituicao_ensino = programaIes.id_instituicao_ensino " +
						" JOIN corporativo.pessoa pessoa_ies 	ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino " +
						
						" LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
						" LEFT JOIN corporativo.pessoa pessoa_ies_origem ON pessoa_ies_origem.id_pessoa = ies_origem.id_instituicao_ensino " +
						" LEFT JOIN corporativo.pais pais_origem ON pais_origem.id_pais = pessoa_ies_origem.id_pais " +
					
						//Titulação
						" LEFT JOIN ( " 	+
						"       select distinct "+
					    "          first_value(titulos.id_pessoa_fisica) over (partition by  titulos.id_pessoa_fisica  order by  titulos.nr_ordem_hierarquia ASC, titulos.id_titulo_pessoa DESC ) as id_pessoa_fisica, "+
					    "          first_value(titulos.id_titulo_pessoa) over (partition by  titulos.id_pessoa_fisica  order by  titulos.nr_ordem_hierarquia ASC, titulos.id_titulo_pessoa DESC ) as id_titulo_pessoa "+
						"       from ( "+
						"                 	SELECT titulo_pessoa.id_pessoa_fisica AS id_pessoa_fisica, "+ 
						"                       grau.nr_ordem_hierarquia as nr_ordem_hierarquia, "+
						"                       titulo_pessoa.id_titulo_pessoa AS id_titulo_pessoa "+ 
						"					FROM corporativo.titulo_pessoa titulo_pessoa " +
						"  					JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = titulo_pessoa.id_instituicao_ensino "+
						"					JOIN corporativo.grau_academico grau on grau.id_grau_academico = titulo_pessoa.id_grau_academico " +
						" 					ORDER BY grau.nr_ordem_hierarquia ASC, titulo_pessoa.id_titulo_pessoa DESC "+	
						" 		) titulos "+ 
						" ) titulacao ON (titulacao.id_pessoa_fisica = pessoa.id_pessoa) " +
						" LEFT JOIN corporativo.titulo_pessoa titulo_part ON (titulacao.id_titulo_pessoa = titulo_part.id_titulo_pessoa) " +
						" LEFT JOIN corporativo.grau_academico grau ON grau.id_grau_academico = titulo_part.id_grau_academico " +
						" LEFT JOIN corporativo.area_conhecimento area ON area.id_area_conhecimento = titulo_part.id_area_conhecimento " +
						" LEFT JOIN corporativo.instituicao_ensino ies_titulo " +
						"	ON ies_titulo.id_instituicao_ensino = titulo_part.id_instituicao_ensino " +
						" LEFT JOIN corporativo.pessoa pessoa_ies_titulo " +
						"	ON pessoa_ies_titulo.id_pessoa = ies_titulo.id_instituicao_ensino " +
						" LEFT JOIN corporativo.pais pais_titulo ON pais_titulo.id_pais = pessoa_ies_titulo.id_pais " +
						
						//Tipos de Participação
						" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
						
						//Bolsa de Produtividade e Pesquisa
						" LEFT JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoa.id_pessoa " + 
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +
						
						" WHERE partProgIes.id_participante_ppg_ies = :idParticipanteProgIes " +
						" AND ir.ID_TIPO_IDENTIFICADOR IN " + SQLUtil.gerarStringIn(TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.ORCID, TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES, TipoIdentificadorRegistrado.PASSAPORTE);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idParticipanteProgIes", idParticipanteProgIes);

		HashMap<String, Object> p = new HashMap<String, Object>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<HashMap<String, Object>> tps = new ArrayList<HashMap<String, Object>>();
		for(Object[] obj : lista){
			int i = 0;

			if(p.containsKey("idParticipanteProgramaIES"))
				i += 19;
			else{
				
				p.put("idParticipanteProgramaIES", ((BigDecimal)obj[i++]).longValue());
				p.put("nomePrograma", (String)obj[i++]);
				p.put("codigoPrograma", (String)obj[i++]);
				p.put("nomeIES", (String)obj[i++]);
				p.put("siglaIES", (String)obj[i++]);
				
				p.put("nomeIesOrigem", (String)obj[i++]);
				p.put("siglaIesorigem", (String)obj[i++]);
				p.put("paisIesOrigem", (String)obj[i++]);
				
				p.put("pais", (String)obj[i++]);
				p.put("nome", (String)obj[i++]);
				p.put("bolsa", (String)obj[i++]);
				
				if(obj[i] == null)
					i += 8;
				else{
					
					p.put("nomeIesTitulo", (String)obj[i++]);
					p.put("siglaIesTitulo", (String)obj[i++]);
					GrauAcademico grau = new GrauAcademico(parseLong(obj[i++]));
					grau.setNome(parseString(obj[i++]));
					p.put("nivelTitulo", grau.getDenominacao());
					p.put("dataInicioTitulo", (Date)obj[i++]);
					p.put("dataFimTitulo", (Date)obj[i++]);
					p.put("areaConhecimento", (String)obj[i++]);
					p.put("paisIesTitulo", (String)obj[i++]);
				}
			}
			
			if(obj[i] != null){
				HashMap<String, Object> tp = new HashMap<String, Object>();
				tp.put("idTipoParticipacao", ((BigDecimal)obj[i++]).longValue());
				tp.put("nome", (String)obj[i++]);
				
				tps.add(tp);
			}
		}
		p.put("tiposParticipacoes", tps);
		return p;
	}


	/**
	 * Dado um participante externo e um ano, verifica-se a existencia do mesmo
	 * @param idParticipanteExterno
	 * @param ano
	 * @return
	 */
	public boolean isExisteParticipanteAno(long idParticipanteExterno, int ano) {
		
		String sql = 	" SELECT partProgIes.id_participante_ppg_ies " +
						" FROM ppg_online.participante_ppg_ies partProgIes " +
						" JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						" WHERE partProgIes.id_participante_ppg_ies = :idParticipanteExterno " +
						" AND (" +
						"	( " +
						"		EXTRACT(YEAR FROM tipoPartExt.dh_inicio) <= :ano " +
						"		AND ( " +
						"			tipoPartExt.dh_fim IS NULL " +
						"			OR EXTRACT(YEAR FROM tipoPartExt.dh_fim) >= :ano " +
						"		) " +
						" 	) OR partProgIes.id_participante_ppg_ies NOT IN ( " +
						"		SELECT tipoPartExt2.id_participante_ppg_ies " +
						"		FROM ppg_online.tp_participacao_participante tipoPartExt2 " + 
						"	) " +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idParticipanteExterno", idParticipanteExterno);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> resultados = q.getResultList();
		
		return !resultados.isEmpty();
	}
	
	public List<ParticipanteProgramaIes> findByProgramaPeriodo(long idPrograma, Date data, PaginacaoListagem paginacao){
		
		String projecaoBase = " SELECT partProgIes.ID_PARTICIPANTE_PPG_IES ";
		
		String sqlBase = " FROM ppg_online.participante_ppg_ies partProgIes " +
						 "	JOIN corporativo.relacionamento_pessoa relPessoa ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
				 	 	 "	JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
				 	 	 "	JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
				 	 	 "	JOIN corporativo.pessoa_fisica pessoa_fisica ON papelPessoa.id_pessoa = pessoa_fisica.id_pessoa_fisica ";
		
		String whereBase = " WHERE partProgIes.ID_PROGRAMA = :idPrograma ";
		
		String wherePeriodo =  " AND EXISTS(SELECT 1 FROM ppg_online.tp_participacao_participante tipoP " +
							   "		   WHERE partProgIes.id_participante_ppg_ies = tipoP.id_participante_ppg_ies " +
							   "			AND (TRUNC(tipoP.dh_inicio) <= :data " +
							   "					AND (tipoP.dh_fim IS NULL OR TRUNC(tipoP.dh_fim) >= :data)" +
							   "				OR TRUNC(tipoP.dh_inicio) > :data)) ";
		
		String orderBase = " ORDER BY pessoa.NM_PESSOA ";
		
		String projecao = " SELECT partProgIes.ID_PARTICIPANTE_PPG_IES, " +
				 		  "		 relPessoa.ID_RELACIONAMENTO, papelPessoa.ID_PAPEL_PESSOA, pessoa.ID_PESSOA AS ID_PESSOA_PART, pessoa.NM_PESSOA AS NM_PESSOA_PART, pais.ID_PAIS, pais.NM_PAIS, " +
				 		  "		 ies_origem.ID_INSTITUICAO_ENSINO, ies_origem.sg_instituicao_ensino, pessoa_ies_origem.nm_pessoa AS NM_PESSOA_IES, " +
				 		  "		 tipoPartExt.ID_TP_PART_PARTICIPANTE, tipoPartExt.DH_INICIO, tipoPartExt.DH_FIM, " +
				 		  "		 tipo.ID_TP_PARTICIPACAO, tipo.NM_TP_PARTICIPACAO ";
		
		String join =   "	JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						"		AND (TRUNC(tipoPartExt.dh_inicio) <= :data " +
						"					AND (tipoPartExt.dh_fim IS NULL OR TRUNC(tipoPartExt.dh_fim) >= :data)" +
						"				OR TRUNC(tipoPartExt.dh_inicio) > :data)" +
					    "	JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
				 	   "	JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
				 	   "	JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
				 	   "	LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
				 	   "	LEFT JOIN corporativo.pessoa pessoa_ies_origem ON pessoa_ies_origem.id_pessoa = ies_origem.id_instituicao_ensino ";
		
		Query q = null;
		
		if (paginacao != null){
			
			String sql = projecaoBase+sqlBase+whereBase+wherePeriodo+orderBase;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("idPrograma", idPrograma);
			count.setParameter("data", data, TemporalType.DATE);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql);
			base.setParameter("idPrograma", idPrograma);
			base.setParameter("data", data, TemporalType.DATE);
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+" WHERE "+SQLUtil.gerarStringIn("partProgIes.ID_PARTICIPANTE_PPG_IES", ids));
			q.setParameter("data", data, TemporalType.DATE);
		} else {
			q = getEntityManager().createNativeQuery(projecao+sqlBase+join+whereBase+orderBase);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("data", data, TemporalType.DATE);
		}
		
		List<Object[]> lista = q.getResultList();
		
		List<ParticipanteProgramaIes> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			ParticipanteProgramaIes participante = new ParticipanteProgramaIes(parseLong(obj[i++]));
			participante.setRelacionamentoPessoa(new RelacionamentoPessoa(parseLong(obj[i++])));
			participante.getRelacionamentoPessoa().setSubPapel(new PapelPessoa(parseLong(obj[i++])));
			participante.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			participante.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			participante.getRelacionamentoPessoa().getSubPapel().getPessoa().setPais(new Pais(parseLong(obj[i++])));
			participante.getRelacionamentoPessoa().getSubPapel().getPessoa().getPais().setNmPais(parseString(obj[i++]));
			participante.setInstituicaoEnsinoOrigem(new InstituicaoEnsino(parseLong(obj[i++])));
			participante.getInstituicaoEnsinoOrigem().setSgInstituicaoEnsino(parseString(obj[i++]));
			participante.getInstituicaoEnsinoOrigem().setNmPessoa(parseString(obj[i++]));
			
			TipoParticipacaoParticipanteExterno tipoParticipacao = new TipoParticipacaoParticipanteExterno();
			tipoParticipacao.setId(parseLong(obj[i++]));
			tipoParticipacao.setDataInicio(parseDate(obj[i++]));
			tipoParticipacao.setDataFim(parseDate(obj[i++]));
			tipoParticipacao.setTipoParticipacao(new TipoParticipacao(parseLong(obj[i++])));
			tipoParticipacao.getTipoParticipacao().setNome(parseString(obj[i++]));
			
			participante.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			participante.getTiposParticipacao().add(tipoParticipacao);
			
			if (!resultado.contains(participante)){
				resultado.add(participante);
			} else {
				resultado.get(resultado.indexOf(participante)).getTiposParticipacao().add(tipoParticipacao);
			}
		}
		
		return resultado;
	}
	
	/**
	 * Retorna uma coleção de {@link ParticipanteProgramaIes} pelo nome do participante
	 * 
	 * @param nomeParticipante
	 * @param idIes
	 * @param idPrograma
	 * @param tiposParticipacao
	 * @param ano
	 * @param paginacao
	 * @return
	 */
	public List<ParticipanteProgramaIes> findGeralListagem(String nomeParticipante, Long idIes, Long idPrograma, List<TipoParticipacao> tiposParticipacao, int ano, String bolsaProdutividade, PaginacaoListagem paginacao){
	
		boolean whereIes = (idIes != null && idIes > 0);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0);
		boolean whereNomeParticipante = (nomeParticipante != null && !nomeParticipante.isEmpty());
		boolean whereTipoParticipacao = !ValidatorUtil.isEmpty(tiposParticipacao);
		
		String select = " SELECT partProgIes.id_participante_ppg_ies, " +
						" relPessoa.id_relacionamento, pessoa.id_pessoa, pessoa.nm_pessoa as nm_participante, " +
						" pessoa_fisica.tp_genero, pessoa_fisica.dt_nascimento, pais.nm_pais, " +
						" COALESCE(pessoa_ies_origem.nm_pessoa, '') AS nome_ies_origem, COALESCE(ies_origem.sg_instituicao_ensino, ''), programaIes.id_programa_instituicao_ensino " ;
		
		String from = " FROM ppg_online.participante_ppg_ies partProgIes " +
				
						//Relacionamento, PessoaFisica
						" JOIN corporativo.relacionamento_pessoa relPessoa ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
						" JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
						" JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
						
						//PessoaFisica e Nacionalidade
						" JOIN corporativo.pessoa_fisica pessoa_fisica ON papelPessoa.id_pessoa = pessoa_fisica.id_pessoa_fisica " +
						" JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
						
						//Programa e Instituição de Ensino
						" JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino ";
		
		String juncao = 					
						//Instituição de Origem
						" LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
						" LEFT JOIN corporativo.pessoa pessoa_ies_origem ON pessoa_ies_origem.id_pessoa = ies_origem.id_instituicao_ensino " +
						
						//Tipo de Participacao
						" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies " +
						" LEFT JOIN ppg_online.tp_participacao tipo ON tipoPartExt.id_tp_participacao = tipo.id_tp_participacao " +
						
						//Bolsa de Produtividade
						" LEFT JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pessoa.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
						" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
						" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador ";
		
		String where =  " WHERE EXISTS(" + 
						"		SELECT 1 FROM ppg_online.tp_participacao_participante participacao " + 
						"		WHERE participacao.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " + 
						"			AND EXTRACT(YEAR FROM participacao.dh_inicio) <= :ano " + 
						"			AND (participacao.dh_fim IS NULL OR EXTRACT(YEAR FROM participacao.dh_fim) >= :ano ) " + 
						"	)";
		
		String order = "ORDER BY (TRIM (pessoa.nm_pessoa))";
		
		if(whereTipoParticipacao)
			where += " AND EXISTS( " + 
					 "		SELECT 1 FROM ppg_online.tp_participacao_participante participacao " + 
					 "		WHERE participacao.ID_PARTICIPANTE_PPG_IES = partProgIes.ID_PARTICIPANTE_PPG_IES " + 
					 "			AND " + SQLUtil.gerarStringIn("participacao.ID_TP_PARTICIPACAO", tiposParticipacao)+
					 "	)" ;
				
		if(whereNomeParticipante)
			where += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa.nm_pessoa", ":nomeParticipante") + " ";
		
		if(whereIes)
			where += " AND programaIes.id_instituicao_ensino = :idIes ";
				
		if(wherePrograma)
			where += " AND programaIes.id_programa = :idPrograma ";
		
		if(isNotEmpty(bolsaProdutividade))
			where += " AND EXISTS( " + 
					"		SELECT 1 FROM sac_legado.sica_bolsa bolsa " + 
					"		JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.IDENTIFICADOR = bolsa.IDENTIFICADOR " + 
					"		JOIN corporativo.identificador_registrado ir ON (ir.DS_IDENTIFICADOR_REGISTRADO = dados_pessoais.DOCUMENTO " +
					"			AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " + 
					"		WHERE ir.ID_PESSOA = pessoa.ID_PESSOA " + 
					"			AND UPPER(bolsa.categoria) = UPPER(:bolsaProdutividade) " + 
					"	) ";
		
		Query q = null;
		if (paginacao != null) {
			
			String sql = "SELECT partProgIes.id_participante_ppg_ies "+from+where;
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM ("+sql+")");
			count.setParameter("ano", ano);

			if(whereNomeParticipante)
				count.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(isNotEmpty(bolsaProdutividade)) {
				count.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
				count.setParameter("bolsaProdutividade", bolsaProdutividade);
			}
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			Query base = getEntityManager().createNativeQuery(sql+order);
			base.setParameter("ano", ano);

			if(whereNomeParticipante)
				base.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
			
			if(whereIes)
				base.setParameter("idIes", idIes);
			
			if(wherePrograma)
				base.setParameter("idPrograma", idPrograma);
			
			if(isNotEmpty(bolsaProdutividade)) {
				base.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
				base.setParameter("bolsaProdutividade", bolsaProdutividade);
			}
			
			base.setFirstResult(paginacao.getFirstResult());
			base.setMaxResults(paginacao.getMaxResult());
			
			List<Object> lista = base.getResultList();
			if (ValidatorUtil.isEmpty(lista))
				return new ArrayList<>();
			
			List<Long> ids = new ArrayList<>();
			for (Object obj : lista){
				if (obj instanceof Object[])
					ids.add(parseLong(((Object[]) obj)[0]));
				else
					ids.add(parseLong(obj));
			}
			
			q = getEntityManager().createNativeQuery(select+from+juncao+" WHERE "+SQLUtil.gerarStringIn("partProgIes.ID_PARTICIPANTE_PPG_IES", ids)+order);
			q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
			
		} else {
			q = getEntityManager().createNativeQuery(select+from+juncao+where+order);
			q.setParameter("ano", ano);
			q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);

			if(whereNomeParticipante)
				q.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
			
			if(whereIes)
				q.setParameter("idIes", idIes);
			
			if(wherePrograma)
				q.setParameter("idPrograma", idPrograma);
			
			if(isNotEmpty(bolsaProdutividade))
				q.setParameter("bolsaProdutividade", bolsaProdutividade);
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ParticipanteProgramaIes> todosParticipantes = new ArrayList<ParticipanteProgramaIes>();
		
		for(Object[] obj : lista){
			int i = 0;

			ParticipanteProgramaIes p = new ParticipanteProgramaIes();
			p.setInstituicaoEnsinoOrigem(new InstituicaoEnsino());
			p.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			p.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			p.inicializaObjs();
			
			PessoaFisica pf = new PessoaFisica();
			pf.setPais(new Pais());
			
			p.setId(((BigDecimal)obj[i++]).longValue());
			p.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			
			pf.setId(((BigDecimal)obj[i++]).longValue());
			pf.setNmPessoa((String)obj[i++]);
			pf.setTpGenero((String)obj[i++]);
			pf.setDtNascimento((Date)obj[i++]);
			pf.getPais().setNmPais((String)obj[i++]);
			
			p.getRelacionamentoPessoa().getSubPapel().setPessoa(pf);
			
			p.getInstituicaoEnsinoOrigem().setNmPessoa((String)obj[i++]);
			p.getInstituicaoEnsinoOrigem().setSgInstituicaoEnsino((String)obj[i++]);
			
			p.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			
			if(!todosParticipantes.contains(p))
				todosParticipantes.add(p);
		}
		
		if(!todosParticipantes.isEmpty()){
			Map<Long, List<TipoParticipacaoParticipanteExterno>> mapaTiposParticipacao = findTiposParticipacaoByParticipantes(todosParticipantes);
			
			for(ParticipanteProgramaIes p : todosParticipantes)
				p.setTiposParticipacao(mapaTiposParticipacao.get(p.getId()));
		}
			
		
		return todosParticipantes;
	}
	
	public boolean isParticipanteExternoVigenteNaData(long idPrograma, long idRelacionamento, Date dataInicio, Date dataFim) {
		StringBuilder sql = new StringBuilder()
				.append(" SELECT COUNT(*) ")
				.append("   FROM PPG_ONLINE.PARTICIPANTE_PPG_IES PPI ")
				.append("        INNER JOIN PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE TPP ON TPP.ID_PARTICIPANTE_PPG_IES = PPI.ID_PARTICIPANTE_PPG_IES ")
				.append("  WHERE 1 = 1 ")
				.append("    AND PPI.ID_PROGRAMA = :idPrograma ")
				.append("    AND PPI.ID_RELACIONAMENTO = :idRelacionamento ")
				.append("    AND (TPP.DH_FIM IS NULL AND TPP.DH_INICIO <= :dataInicio ") 
				.append("         OR TPP.DH_FIM IS NOT NULL AND :dataInicio BETWEEN TPP.DH_INICIO AND TPP.DH_FIM ");

		if (dataFim != null) {
			sql.append("AND :dataFim BETWEEN TPP.DH_INICIO AND TPP.DH_FIM");
		}
		
		sql.append(")");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idRelacionamento", idRelacionamento);
		q.setParameter("dataInicio", dataInicio);
		if (dataFim != null) {
			q.setParameter("dataFim", dataFim);
		}
		return parseLong(q.getSingleResult()) > 0;
	}
	
	public ParticipanteProgramaIes findByPessoaPrograma(long idPessoa, long idPrograma) {
		
		String hql = 	" SELECT ppi" +
						" FROM ParticipanteProgramaIes ppi " +
						" LEFT JOIN ppi.tiposParticipacao tpp " +
						" JOIN ppi.relacionamentoPessoa rel_pessoa " +
						" JOIN rel_pessoa.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" JOIN ppi.programaInstituicaoEnsino programaInstituicaoEnsino " +
						" JOIN programaInstituicaoEnsino.programa prog "+
						" JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " +
						
						" WHERE prog.id = :idPrograma " +
						" AND pessoa.id = :idPessoa ";
		
		hql += " ORDER BY pessoa.nmPessoa ";

		Query q = getEntityManager().createQuery(hql, ParticipanteProgramaIes.class);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
		List<ParticipanteProgramaIes> resultados = q.getResultList();
		 if (!resultados.isEmpty()) {
			 participante = (ParticipanteProgramaIes) resultados.get(0);
		    }
		return participante;
	}
	
public List<ParticipanteProgramaIes> findListByPessoaPrograma(long idPessoa, long idPrograma) {
		
		String hql = 	" SELECT ppi" +
						" FROM ParticipanteProgramaIes ppi " +
						" LEFT JOIN ppi.tiposParticipacao tpp " +
						" JOIN ppi.relacionamentoPessoa rel_pessoa " +
						" JOIN rel_pessoa.subPapel subPapel " +
						" JOIN subPapel.pessoa pessoa " +
						" JOIN ppi.programaInstituicaoEnsino programaInstituicaoEnsino " +
						" JOIN programaInstituicaoEnsino.programa prog "+
						" JOIN rel_pessoa.relacionamentosOcorrencia rel_ocorrencia " +
						
						" WHERE prog.id = :idPrograma " +
						" AND pessoa.id = :idPessoa ";
		
		hql += " ORDER BY pessoa.nmPessoa ";

		Query q = getEntityManager().createQuery(hql, ParticipanteProgramaIes.class);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idPrograma", idPrograma);
		
		ParticipanteProgramaIes participante = new ParticipanteProgramaIes();
		if(q.getResultList() != null) {
			return q.getResultList();
		}
		return null;
	}

	public List<ParticipanteProgramaIes> findParticipanteExeternoByIdProgramaIes(Long idPrograma, Long idProgramaIes){
		String sql = " SELECT DISTINCT partProgIes.id_participante_ppg_ies, " + 
				"		relPessoa.id_relacionamento, " + 
				"		pessoa.id_pessoa, " + 
				"		pessoa.nm_pessoa AS nm_participante,   " + 
				"		tipoPartExt.ID_TP_PART_PARTICIPANTE," + 
				"		tipoPartExt.ID_TP_PARTICIPACAO," + 
				"		tipoPartExt.DH_INICIO," + 
				"		tipoPartExt.DH_FIM," + 
				"		programaIes.id_programa_instituicao_ensino, " +
				" 		programaIes.id_programa "+	
				" FROM PPG_ONLINE.PARTICIPANTE_PPG_IES partProgIes  " +
				"		JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " +
				"     	LEFT JOIN corporativo.instituicao_ensino ies_origem ON ies_origem.id_instituicao_ensino = partProgIes.id_instituicao_ensino_origem " +
				"     	LEFT JOIN corporativo.pessoa pessoa_ies_origem ON pessoa_ies_origem.id_pessoa = ies_origem.id_instituicao_ensino " +
				"   	JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relOcorrencia.ID_RELACIONAMENTO = partProgIes.ID_RELACIONAMENTO  " +
				"  		LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies  " +
				"  		JOIN corporativo.relacionamento_pessoa relPessoa ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
				"  		JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa   " +
				"  		JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
				"       JOIN corporativo.pessoa_fisica pessoa_fisica ON papelPessoa.id_pessoa = pessoa_fisica.id_pessoa_fisica " +
				"  		JOIN corporativo.pais pais ON pais.id_pais = pessoa.id_pais " +
				"  		LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa) " +
				"	WHERE  relOcorrencia.dt_fim_relacionamento IS NULL " +
				"		AND partProgIes.ID_PROGRAMA = :idPrograma" +
				"		AND partProgIes.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes"+
				"		AND tipoPartExt.DH_FIM IS NULL";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idProgramaIes", idProgramaIes);

		List<Object[]> lista = q.getResultList();

		List<ParticipanteProgramaIes> listParticipantesExterno = new ArrayList<ParticipanteProgramaIes>();

		for(Object[] obj : lista){
			int i = 0;
			ParticipanteProgramaIes p = new ParticipanteProgramaIes(parseLong(obj[i++]));
			p.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			p.setTiposParticipacao(new ArrayList<TipoParticipacaoParticipanteExterno>());
			p.inicializaObjs();

			p.getRelacionamentoPessoa().setId(((BigDecimal)obj[i++]).longValue());
			p.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			p.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica(parseLong(obj[i++])));
			p.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
			
			TipoParticipacaoParticipanteExterno tp = new TipoParticipacaoParticipanteExterno();
			tp.setId(parseLong(obj[i++]));
			tp.setTipoParticipacao(new TipoParticipacao(parseLong(obj[i++])));
			tp.setDataInicio(parseDate(obj[i++]));
			tp.setDataFim(parseDate(obj[i++]));
			p.getProgramaInstituicaoEnsino().setId(((BigDecimal)obj[i++]).longValue());
			p.getProgramaInstituicaoEnsino().getPrograma().setId(parseLong(obj[i++]));
			
			p.getTiposParticipacao().add(tp);

			listParticipantesExterno.add(p);
		}
		
		return listParticipantesExterno;
	}
}
