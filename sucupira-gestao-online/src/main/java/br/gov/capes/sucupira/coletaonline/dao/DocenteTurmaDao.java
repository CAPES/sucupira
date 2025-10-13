package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.RegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

/**
 * Responsável por realizar as consultas referentes a docente turma
 * 
 * @author Jusabe Samuel
 *
 */
public class DocenteTurmaDao extends GenericDao{
	
	/**
	 * Verifica se o discente, docente ou participante está associado a alguma turma
	 * 
	 * @param idDiscente
	 * @param idRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public long findQtdParticipacaoByCategoriaPrograma(long idDiscente, long idParticipante, long idDocente, long idPosDoc, long idEgresso){
		return findQtdParticipacaoByCategoriaPrograma(idDiscente, idParticipante, idDocente, idPosDoc, idEgresso, 0, false);
	}
	
	/**
	 * Verifica se o discente, docente ou participante está associado a alguma turma posterior a data informada
	 * 
	 * @param idDiscente
	 * @param idRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public long findQtdParticipacaoByCategoriaPrograma(long idDiscente, long idParticipante, long idDocente, long idPosDoc, long idEgresso, int dataVerificacao, boolean anoIgual){
		String sql = " SELECT count(distinct dt.id_docente_turma) " +
					
					 " FROM ppg_online.docente_turma dt " +
				 	 " JOIN ppg_online.turma turma ON turma.id_turma = dt.id_turma " +
				 	 " WHERE (1=1) ";
		
		if(idDiscente > 0 )
			sql += " AND dt.id_discente = :idDiscente ";
		if(idParticipante > 0 )
			sql += " AND dt.ID_PARTICIPANTE_PPG_IES = :idParticipante ";
		if(idDocente > 0 )
			sql += " AND dt.id_docente = :idDocente ";
		if (idPosDoc > 0)
			sql += " AND dt.ID_POS_DOC = :idPosDoc ";
		if (idEgresso > 0)
			sql += " AND dt.ID_EGRESSO = :idEgresso ";
		if(isNotEmpty(dataVerificacao)) {
			if (anoIgual)
				sql += " AND (turma.an_turma = :dataVerificacao)";
			else
				sql += " AND (turma.an_turma > :dataVerificacao)";
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idParticipante > 0)
			q.setParameter("idParticipante", idParticipante);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if (idPosDoc > 0)
			q.setParameter("idPosDoc", idPosDoc);
		if (idEgresso > 0)
			q.setParameter("idEgresso", idEgresso);
		if(isNotEmpty(dataVerificacao))
			q.setParameter("dataVerificacao", dataVerificacao);
			
		return parseLong(q.getSingleResult());
	}
	
	/**
	 * 
	 * @param idRelacionamento
	 * @param idPrograma
	 * @param idDiscente
	 * @param idDocente
	 * @param idParticipante
	 * @return
	 */
	public List<DocenteTurma> findByRelacionamentoPrograma(long idRelacionamento, long idPrograma, long idDiscente, long idDocente, long idParticipante, long idPosDoc){
		String hql = 	" SELECT DISTINCT dt.id, dt.cargaHoraria, dt.inResponsavel, " +
						" turma.id, turma.programa.id, " +
						" dt.relacionamento.id, dt.discente.id, dt.docente.id, dt.partExterno.id, dt.posDoc.id " +					
						
						" FROM DocenteTurma dt " +
						" JOIN dt.turma turma " +
						
						" WHERE dt.relacionamento.id = :idRelacionamento " +
						" AND turma.programa.id = :idPrograma ";
		
		if(idDiscente > 0)
			hql += " AND dt.discente.id = :idDiscente ";
		if(idDocente > 0)
			hql += " AND dt.docente.id = :idDocente ";
		if(idParticipante > 0)
			hql += " AND dt.partExterno.id = :idParticipante ";
		if(idPosDoc > 0)
			hql += " AND dt.posDoc.id = :idPosDoc ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idRelacionamento", idRelacionamento);
		if(idDiscente > 0)
			q.setParameter("idDiscente", idDiscente);
		if(idDocente > 0)
			q.setParameter("idDocente", idDocente);
		if(idParticipante > 0)
			q.setParameter("idParticipante", idParticipante);
		if(idPosDoc > 0)
			q.setParameter("idPosDoc", idPosDoc);
		
		List<DocenteTurma> docentesTurma = new ArrayList<DocenteTurma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			DocenteTurma dt = new DocenteTurma();
			dt.setId((Long)obj[i++]);
			dt.setCargaHoraria((Long)obj[i++]);
			dt.setInResponsavel((Boolean)obj[i++]);

			dt.setTurma(new Turma());
			dt.getTurma().setId((Long)obj[i++]);
			dt.getTurma().setPrograma(new Programa((Long)obj[i++]));
			dt.setRelacionamento(new RelacionamentoPessoa((Long)obj[i++]));
			
			Object idDiscenteTurma = obj[i++];
			if(idDiscenteTurma != null)
				dt.setDiscente(new Discente((Long)idDiscenteTurma));
			
			Object idDocenteProfTurma = obj[i++];
			if(idDocenteProfTurma != null)
				dt.setDocente(new Docente((Long)idDocenteProfTurma));
			
			Object idParticipanteTurma = obj[i++];
			if(idParticipanteTurma != null)
				dt.setPartExterno(new ParticipanteProgramaIes((Long)idParticipanteTurma));
			
			Object idPosDocTurma = obj[i++];
			if(idPosDocTurma != null)
				dt.setPosDoc(new PosDoc((Long)idPosDocTurma));
			
			docentesTurma.add(dt);
		}
		
		return docentesTurma;
	}
	
	public List<DocenteTurma> findDocenteTurmaProjetadoByDocentePeriodo(long idPessoa, long idRelacionamento, long idPrograma, Date dataInicial, Date dataFinal){
		String sql = " SELECT dt.id_docente_turma, dt.IN_RESPONSAVEL, " +
				 " turma.id_turma, turma.tx_sub_titulo, " +
				 " regime.CD_REGIME_LETIVO, turma.an_turma, " +
				 " disciplina.nm_disciplina, " +
				 " minter_dinter.id_minter_dinter, minter_dinter.id_tipo_minter_dinter, minter_dinter.cd_proposta, " +
				 " minterDinterIes.ID_MINTER_DINTER_INSTITUICAO , pessoa_ies.nm_pessoa " +

				 " FROM ppg_online.docente_turma dt " +
				 " JOIN corporativo.relacionamento_pessoa rp on rp.id_relacionamento = dt.id_relacionamento "+
				 " JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rp.id_sub_papel "+
				 " JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub_papel.id_pessoa " +
			 	 " JOIN ppg_online.turma turma " +
			 	 "	ON turma.id_turma = dt.id_turma " +
			 	 " JOIN PPG_GESTAO.REGIME_LETIVO regime " +
			 	 "	ON (turma.ID_TIPO_REGIME_LETIVO = regime.ID_TIPO_REGIME_LETIVO AND turma.CD_REGIME_LETIVO = regime.CD_REGIME_LETIVO)  "+
			 	 " JOIN ppg_online.disciplina disciplina " +
			 	 "	ON disciplina.id_disciplina = turma.id_disciplina " +

			 	 //Minter Dinter
			 	 " LEFT JOIN ppg_gestao.minter_dinter minter_dinter " +
			 	 "	ON minter_dinter.id_minter_dinter = turma.id_minter_dinter " +
			 	 " LEFT JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO minterDinterIes " +
			 	 "	ON minterDinterIes.ID_MINTER_DINTER = minter_dinter.ID_MINTER_DINTER " +
			 	 " LEFT JOIN corporativo.pessoa pessoa_ies " +
			 	 "	ON pessoa_ies.id_pessoa = minterDinterIes.id_pessoa_juridica " +

			 	 " WHERE 1 = 1 "+
				 " AND turma.DH_FIM IS NULL " +
				 " AND turma.id_programa = :idPrograma ";

		if(idRelacionamento > 0)
			sql+=" AND dt.id_relacionamento = :idRelacionamento ";

		if(idPessoa > 0)
			sql+=" AND pessoa.id_pessoa = :idPessoa ";

		if(dataInicial != null && dataFinal != null) {
			long anoInicial = CalendarUtil.getAno(dataInicial);
			long anoFinal = CalendarUtil.getAno(dataFinal);

			if(anoInicial==anoFinal)
				sql += " AND turma.an_turma = :anoInicial ";
			else
				sql += " AND turma.an_turma BETWEEN :anoInicial AND :anoFinal ";

		}

		Query q = getEntityManager().createNativeQuery(sql);

		if(idRelacionamento > 0)
			q.setParameter("idRelacionamento", idRelacionamento);

		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);

		q.setParameter("idPrograma", idPrograma);

		if(dataInicial != null && dataFinal != null) {
			long anoInicial = CalendarUtil.getAno(dataInicial);
			long anoFinal = CalendarUtil.getAno(dataFinal);

			q.setParameter("anoInicial", anoInicial);
			if(anoInicial != anoFinal)
				q.setParameter("anoFinal", anoFinal);
		}

		List<DocenteTurma> docentesturma = new ArrayList<DocenteTurma>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		for(Object[] obj : lista){
			int i = 0;

			DocenteTurma dt = new DocenteTurma();
			dt.setId(((BigDecimal)obj[i++]).longValue());
			dt.setInResponsavel(((BigDecimal)obj[i++]).longValue() == 1);
			dt.getTurma().setId(((BigDecimal)obj[i++]).longValue());
			dt.getTurma().setNome((String)obj[i++]);

			RegimeLetivo regime = new RegimeLetivo();
			dt.getTurma().setRegimeLetivo(regime);
			dt.getTurma().getRegimeLetivo().setCodigoRegimeLetivo(((BigDecimal)obj[i++]).intValue());
			dt.getTurma().setAno(((BigDecimal)obj[i++]).intValue());

			dt.getTurma().getDisciplina().setNome((String)obj[i++]);

			ProgramaMinterDinter progMinterDinter = new ProgramaMinterDinter();
			if(obj[i] != null){
				progMinterDinter.setId(((BigDecimal)obj[i++]).intValue());
				progMinterDinter.setTipoPrograma(new TipoMinterDinter(((BigDecimal)obj[i++]).longValue()));
				progMinterDinter.setCodigoProposta((String)obj[i++]);

				MinterDinterInstituicao iesReceptora = new MinterDinterInstituicao();
				iesReceptora.setId(parseLong(obj[i++]));
				iesReceptora.setInstituicao(new PessoaJuridica());
				iesReceptora.getInstituicao().setNmPessoa(parseString(obj[i++]));
				progMinterDinter.setInstituicoes(new ArrayList<MinterDinterInstituicao>());
				progMinterDinter.getInstituicoes().add(iesReceptora);
			}

			dt.getTurma().setMinterDinter(progMinterDinter);
			if (!docentesturma.contains(dt))
				docentesturma.add(dt);
			else
				docentesturma.get(docentesturma.indexOf(dt)).getTurma().getMinterDinter().getInstituicoes().addAll(dt.getTurma().getMinterDinter().getInstituicoes());

		}

		return docentesturma;
	}
	
	
	/**
	 * Responsável por recuperar as {@link DocenteTurma} em determinado ano de forma
	 * projetada
	 * 
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public List<DocenteTurma> findDocenteTurmaProjetadoByDocente(long idPessoa, long idRelacionamento, long idPrograma, long ano){
		String sql = " SELECT dt.id_docente_turma, dt.IN_RESPONSAVEL, " +
					 " turma.id_turma, turma.tx_sub_titulo, " +
					 " regime.CD_REGIME_LETIVO, turma.an_turma, " +
					 " disciplina.nm_disciplina, " +
					 " minter_dinter.id_minter_dinter, minter_dinter.id_tipo_minter_dinter, minter_dinter.cd_proposta, " +
					 " minterDinterIes.ID_MINTER_DINTER_INSTITUICAO , pessoa_ies.nm_pessoa " +
					
					 " FROM ppg_online.docente_turma dt " +
					 " JOIN corporativo.relacionamento_pessoa rp on rp.id_relacionamento = dt.id_relacionamento "+
					 " JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rp.id_sub_papel "+
					 " JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub_papel.id_pessoa " +
				 	 " JOIN ppg_online.turma turma " +
				 	 "	ON turma.id_turma = dt.id_turma " +
				 	 " JOIN PPG_GESTAO.REGIME_LETIVO regime " +
				 	 "	ON (turma.ID_TIPO_REGIME_LETIVO = regime.ID_TIPO_REGIME_LETIVO AND turma.CD_REGIME_LETIVO = regime.CD_REGIME_LETIVO)  "+
				 	 " JOIN ppg_online.disciplina disciplina " +
				 	 "	ON disciplina.id_disciplina = turma.id_disciplina " +
				 
				 	 //Minter Dinter
				 	 " LEFT JOIN ppg_gestao.minter_dinter minter_dinter " +
				 	 "	ON minter_dinter.id_minter_dinter = turma.id_minter_dinter " +
				 	 " LEFT JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO minterDinterIes " +
				 	 "	ON minterDinterIes.ID_MINTER_DINTER = minter_dinter.ID_MINTER_DINTER " +
				 	 " LEFT JOIN corporativo.pessoa pessoa_ies " +
				 	 "	ON pessoa_ies.id_pessoa = minterDinterIes.id_pessoa_juridica " +
				 	
				 	 " WHERE 1 = 1 "+
					 " AND turma.DH_FIM IS NULL " +
					 " AND turma.id_programa = :idPrograma ";
				 	 
		if(idRelacionamento > 0)
			sql+=" AND dt.id_relacionamento = :idRelacionamento ";

		if(idPessoa > 0)
			sql+=" AND pessoa.id_pessoa = :idPessoa ";
		
		if(ano > 0)
			sql += " AND turma.an_turma = :ano ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(idRelacionamento > 0)
			q.setParameter("idRelacionamento", idRelacionamento);
		
		if(idPessoa > 0)
			q.setParameter("idPessoa", idPessoa);
		
		q.setParameter("idPrograma", idPrograma);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		List<DocenteTurma> docentesturma = new ArrayList<DocenteTurma>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){
			int i = 0;
			
			DocenteTurma dt = new DocenteTurma();
			dt.setId(((BigDecimal)obj[i++]).longValue());
			dt.setInResponsavel(((BigDecimal)obj[i++]).longValue() == 1);
			dt.getTurma().setId(((BigDecimal)obj[i++]).longValue());
			dt.getTurma().setNome((String)obj[i++]);
			
			RegimeLetivo regime = new RegimeLetivo();
			dt.getTurma().setRegimeLetivo(regime);			
			dt.getTurma().getRegimeLetivo().setCodigoRegimeLetivo(((BigDecimal)obj[i++]).intValue());
			dt.getTurma().setAno(((BigDecimal)obj[i++]).intValue());
			
			dt.getTurma().getDisciplina().setNome((String)obj[i++]);
			
			ProgramaMinterDinter progMinterDinter = new ProgramaMinterDinter();
			if(obj[i] != null){
				progMinterDinter.setId(((BigDecimal)obj[i++]).intValue());
				progMinterDinter.setTipoPrograma(new TipoMinterDinter(((BigDecimal)obj[i++]).longValue()));
				progMinterDinter.setCodigoProposta((String)obj[i++]);
				
				MinterDinterInstituicao iesReceptora = new MinterDinterInstituicao();
				iesReceptora.setId(parseLong(obj[i++]));
				iesReceptora.setInstituicao(new PessoaJuridica());
				iesReceptora.getInstituicao().setNmPessoa(parseString(obj[i++]));
				progMinterDinter.setInstituicoes(new ArrayList<MinterDinterInstituicao>());
				progMinterDinter.getInstituicoes().add(iesReceptora);
			}
			
			dt.getTurma().setMinterDinter(progMinterDinter);
			if (!docentesturma.contains(dt)) 
				docentesturma.add(dt);
			else 
				docentesturma.get(docentesturma.indexOf(dt)).getTurma().getMinterDinter().getInstituicoes().addAll(dt.getTurma().getMinterDinter().getInstituicoes());
			
		}
		
		return docentesturma;
	}

	/**
	 * Responsável por retornar os {@link DocenteTurma} baseado na turma
	 * 
	 * @param idTurma
	 * @return
	 */
	public List<DocenteTurma> findByTurma(long idTurma) {
		Map<Long, List<DocenteTurma>> mapDocenteTurma = findByTurmas(new long[]{idTurma});
		if(mapDocenteTurma.isEmpty() || !mapDocenteTurma.containsKey(idTurma)){
			return null;
		}
		return mapDocenteTurma.get(idTurma);
	}
	
	/**
	 * Retorna um mapa de {@link DocenteTurma} baseado na turma
	 * 
	 * @param idsTurma
	 * @return
	 */
	public Map<Long,List<DocenteTurma>> findByTurmas(long[] idsTurma) {
		
		String sql =  	" SELECT DISTINCT dt.id_turma, dt.id_docente_turma, dt.IN_RESPONSAVEL, dt.QT_CARGA_HORARIA, " +
						" dt.id_relacionamento, tipo_papel.ID_TIPO_PAPEL, " +  
						" pessoa.nm_pessoa as nm_membro, " +
						" pessoa_ies.nm_pessoa as nm_ies, " +
						" discente.id_discente,   " +
						" grau.id_grau_academico, grau.nm_grau_academico " +
						
						" FROM ppg_online.docente_turma dt   " +
						
						//Pessoa docente da turma
						" JOIN corporativo.relacionamento_pessoa rel ON rel.id_relacionamento = dt.id_relacionamento " +   
						" JOIN CORPORATIVO.PAPEL_PESSOA sub_papel on sub_papel.id_papel_pessoa = rel.id_sub_papel " +
						" JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tipo_papel on tipo_papel.ID_TIPO_PAPEL = sub_papel.ID_TIPO_PAPEL " +
						" JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = sub_papel.id_pessoa " +
						
						//Instituição de Esnino
						" JOIN CORPORATIVO.PAPEL_PESSOA super_papel on super_papel.id_papel_pessoa = rel.id_super_papel " +
						" JOIN corporativo.pessoa pessoa_ies on pessoa_ies.id_pessoa = super_papel.id_pessoa " +
						" JOIN CORPORATIVO.INSTITUICAO_ENSINO ies on ies.ID_INSTITUICAO_ENSINO = pessoa_ies.id_pessoa " +
						
						//Discente
						" LEFT JOIN ppg_online.discente discente on discente.id_discente = dt.id_discente " +
						" LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau on grau.ID_GRAU_ACADEMICO = discente.ID_GRAU_ACADEMICO " +
						
						" WHERE " + SQLUtil.gerarStringIn("dt.id_turma", idsTurma);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		Map<Long,List<DocenteTurma>> mapaDocentesTurma = new HashMap<Long, List<DocenteTurma>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			int i = 0;			
			DocenteTurma dt = new DocenteTurma();
			
			dt.getTurma().setId(parseLong(obj[i++]));
			
			dt.setId(parseLong(obj[i++]));			
			dt.setInResponsavel(parseBoolean(obj[i++]));
			dt.setCargaHoraria(parseLong(obj[i++]));
			dt.getRelacionamento().setId(parseLong(obj[i++]));						
			dt.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[i++])));
			dt.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			dt.getRelacionamento().getSuperPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			long idDiscente = parseLong(obj[i++]);
			if(idDiscente > 0){
				dt.setDiscente(new Discente(idDiscente));
				dt.getDiscente().setGrauAcademico(new GrauAcademico());
				dt.getDiscente().getGrauAcademico().setId(parseLong(obj[i++]));
				dt.getDiscente().getGrauAcademico().setNome(parseString(obj[i++]));
			}
			
			if( ! mapaDocentesTurma.containsKey(dt.getTurma().getId())) {
				List<DocenteTurma> docentesTurma = new ArrayList<DocenteTurma>();
				docentesTurma.add(dt);				
				mapaDocentesTurma.put(dt.getTurma().getId(), docentesTurma);				
			} else {				
				mapaDocentesTurma.get(dt.getTurma().getId()).add(dt);
			}			
			
		}
		
		return mapaDocentesTurma;
	}
	
	/**
	 * Retorna um mapa com os ids das turmas e seus respectivos niveis de ensino
	 * 
	 * @param idsTurmas
	 * @return
	 */
	public HashMap<Long, String> findGrauAcademicoTurma(Collection<Long> idsTurmas){
		
		String sql = " SELECT tdc.id_turma, grau.nm_grau_academico, grau.id_grau_academico " +
					 " FROM PPG_ONLINE.turma_disciplina_curso tdc " +
					 
					 " JOIN PPG_ONLINE.disciplina_curso dc ON tdc.id_disciplina_curso = dc.id_disciplina_curso " +
					 " JOIN CURSO.curso_ppg curso ON dc.id_curso = curso.id_curso " + 
					 " JOIN CORPORATIVO.grau_academico grau ON curso.id_grau_academico = grau.id_grau_academico ";
		
		if(isNotEmpty(idsTurmas)){
			sql +=   " WHERE " + SQLUtil.gerarStringIn("tdc.id_turma", idsTurmas);
		}
		
		sql += " ORDER BY grau.id_grau_academico ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, String> mapa = new HashMap<Long, String>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			
			int i = 0;
			
			long idTurma = parseLong(obj[i++]);
			
			if(mapa.containsKey(idTurma)){
				mapa.put(idTurma, mapa.get(idTurma) + " e " + obj[i++]);
			} else {
				mapa.put(idTurma, (String) obj[i++]);
			}
			
		}
		
		return mapa;
	}

}
