package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;

/**
 * Responsável pela consulta geral de discentes
 * 
 * @author Bernardo Souza
 *
 */
public class ConsultaGeralDiscenteDao extends ConsultaGeralDao {

	/**
	 * Consulta Geral de {@link Discente}
	 * @param idIes
	 * @param idPrograma
	 * @param idGrauAcademico
	 * @param idSituacaoDiscente
	 * @param inicio
	 * @param fim
	 * @param limite
	 * @param nomeDiscente
	 * @param cpf 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>> findDiscentesConsultaGeral(Long idIes, Long idPrograma, Long idGrauAcademico, Long idSituacaoDiscente, Date inicio, Date fim, ControladorLimiteConsulta limite, String nomeDiscente, String cpf){

			boolean whereIes = (idIes != null && idIes > 0 ? true : false);
			boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
			boolean whereGrauAcademico = (idGrauAcademico != null && idGrauAcademico > 0 ? true : false);
			boolean whereSituacao = (idSituacaoDiscente != null && idSituacaoDiscente > 0 ? true : false);
			boolean wherePeriodo = (inicio != null && fim != null ? true : false);
			boolean whereNomeDiscente = (!isEmpty(nomeDiscente) ? true : false);
			boolean whereCpfDiscente = (ValidatorUtil.isNotEmpty(cpf) ? true : false);
			
			String sql1 = 	" SELECT DISTINCT disc.id_discente, " +
							" pesIes.id_pessoa, prog.id_programa, " +
							" pesIes.nm_pessoa as nm_ies, prog.NM_PROGRAMA, " +
							" grau_academico.id_grau_academico, grau_academico.nm_grau_academico, " +
							" discente_situacao.NM_TP_DISCENTE_SITUACAO, " +
							" pes.id_pessoa AS id_pessoa_discente, " +
							" pes.nm_pessoa, " + 
							" dis_ies.id_relacionamento, prog.cd_programa_ppg, ies.SG_INSTITUICAO_ENSINO " ;
					
			/**
			 * TODO
			 * 
			 * Verificar como retornar as referencias do discente em um período.
			 */
			String sql2 = 
					" FROM ppg_online.discente disc " + 
					" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente_ies  = disc.id_discente_ies_atual "+
					" INNER JOIN corporativo.grau_academico grau_academico ON grau_academico.id_grau_academico = disc.id_grau_academico " + 
					
					//Programa e Instituição de Ensino
					" INNER JOIN ppg_gestao.programa_instituicao_ensino programa_ies ON programa_ies.id_programa_instituicao_ensino = dis_ies.id_programa_instituicao_ensino " +
					" INNER JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = programa_ies.id_instituicao_ensino " +
					" INNER JOIN ppg_gestao.PROGRAMA_PPG prog on prog.id_programa = programa_ies.id_programa " +
					" INNER JOIN corporativo.pessoa pesIes ON (ies.id_instituicao_ensino = pesIes.id_pessoa) " + 

					" LEFT JOIN curso.curso_ppg curso on curso.id_curso = disc.id_curso " +
					
					//Situação Discente
					" INNER JOIN ppg_online.discente_situacao_curso discSitCursoAtual ON (discSitCursoAtual.id_discente_situacao_curso = disc.id_discente_sit_curso_atual) " + 
					" INNER JOIN ppg_online.TP_SITUACAO_DISCENTE discente_situacao ON discente_situacao.ID_TP_DISCENTE_SITUACAO = discSitCursoAtual.ID_TP_DISCENTE_SITUACAO ";
			
					if (wherePeriodo || ( inicio != null || fim != null))
						sql2 += " INNER JOIN PPG_ONLINE.discente_situacao_curso discsitcurso ON ( discsitcurso.id_discente = disc.id_discente " +
								" AND discsitcurso.id_tp_discente_situacao = :idSituacaoMatriculado )";
					
					sql2 += 
					" INNER JOIN corporativo.relacionamento_pessoa relPes ON (dis_ies.id_relacionamento = relPes.id_relacionamento) " +
					" INNER JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON (rel_ocorrencia.id_relacionamento = relPes.id_relacionamento) " +
					
					" INNER JOIN corporativo.papel_pessoa papel ON (relPes.id_sub_papel = papel.id_papel_pessoa)  " +
					" INNER JOIN corporativo.pessoa pes ON (papel.id_pessoa = pes.id_pessoa)  " +
					
					" WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL " +
					" AND disc.dh_exclusao IS NULL ";

			//Busca uma situação de matriculado para o discente no período informado
			if (wherePeriodo)
				sql2 +=
				" AND (EXISTS (Select 1 from ppg_online.discente_situacao_curso discsit1 " +
					" where discsit1.id_discente = discsitcurso.id_discente and discsit1.id_tp_discente_situacao <> 1) " +
					" AND( :inicio  BETWEEN discsitcurso.dt_situacao and " +
					" (Select discsit2.dt_situacao from ppg_online.discente_situacao_curso discsit2  where discsit2.id_discente = discsitcurso.id_discente  " +
					" and discsit2.id_tp_discente_situacao <> 1 order by discsit2.dt_situacao desc fetch first 1 rows only) " +
					" OR :fim  BETWEEN discsitcurso.dt_situacao and " +
					" (Select discsit3.dt_situacao from ppg_online.discente_situacao_curso discsit3  where discsit3.id_discente = discsitcurso.id_discente   " +
					" and discsit3.id_tp_discente_situacao <> 1 order by discsit3.dt_situacao desc fetch first 1 rows only)) " +
				" OR discsitcurso.dt_situacao BETWEEN :inicio AND :fim ) ";
			else if (inicio != null)
				sql2 +=
				" AND  discsitcurso.dt_situacao >= :inicio ";
			else if (fim != null)
				sql2 +=
				" AND (EXISTS (Select 1 from ppg_online.discente_situacao_curso discsit1 " +
						" where discsit1.id_discente = discsitcurso.id_discente and discsit1.id_tp_discente_situacao <> 1) " +
						" AND( :fim  <= " +
						" (Select discsit3.dt_situacao from ppg_online.discente_situacao_curso discsit3  where discsit3.id_discente = discsitcurso.id_discente   " +
						" and discsit3.id_tp_discente_situacao <> 1 order by discsit3.dt_situacao desc fetch first 1 rows only)) " +
				" OR  discsitcurso.dt_situacao <= :fim  ) ";

			if(whereIes)
				sql2 += "AND ies.id_instituicao_ensino = :idIes ";
			
			if(wherePrograma)
				sql2 += "AND prog.id_programa = :idPrograma ";
			
			if(whereGrauAcademico)
				sql2 += "AND grau_academico.id_grau_academico = :idGrauAcademico ";
			
			if(whereSituacao)
				sql2 += "AND discente_situacao.ID_TP_DISCENTE_SITUACAO = :idSituacao ";
			
			if(whereNomeDiscente)
				sql2 += " AND " + SQLUtil.gerarLikeSemAcentos("pes.nm_pessoa", ":nomeDiscente") + " ";
			
			if(whereCpfDiscente)
				sql2 += " AND pes.ds_identificador_registrado = :cpfDiscente ";
			
			sql2 += " ORDER BY pesIes.nm_pessoa , prog.NM_PROGRAMA, pes.nm_pessoa ";
			
			Query q = getEntityManager().createNativeQuery(sql1 + sql2);
			
			if(whereIes)
				q.setParameter("idIes", idIes);
			
			if(wherePrograma)
				q.setParameter("idPrograma", idPrograma);
			
			if(whereGrauAcademico)
				q.setParameter("idGrauAcademico", idGrauAcademico);
			
			if(whereSituacao)
				q.setParameter("idSituacao", idSituacaoDiscente);
			
			if(whereNomeDiscente)
				q.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase().trim()+"%");
			
			if(whereCpfDiscente)
				q.setParameter("cpfDiscente", cpf.trim());
			
			if(wherePeriodo){
				q.setParameter("inicio", inicio, TemporalType.DATE);
				q.setParameter("fim", fim, TemporalType.DATE);
			} else if (inicio != null) {
				q.setParameter("inicio", inicio, TemporalType.DATE);
			} else if (fim != null) {
				q.setParameter("fim", fim, TemporalType.DATE);
			}
			
			if (inicio != null || fim != null)
				q.setParameter("idSituacaoMatriculado", DiscenteSituacao.MATRICULADO);
			
			if(limite != null){
				Query count = getEntityManager().createNativeQuery(" SELECT COUNT(distinct disc.id_discente) " + sql2);
				
				if(whereIes)
					count.setParameter("idIes", idIes);
				
				if(wherePrograma)
					count.setParameter("idPrograma", idPrograma);
				
				if(whereGrauAcademico)
					count.setParameter("idGrauAcademico", idGrauAcademico);
				
				if(whereSituacao)
					count.setParameter("idSituacao", idSituacaoDiscente);
				
				if(whereNomeDiscente)
					count.setParameter("nomeDiscente", "%"+nomeDiscente.toUpperCase()+"%");
				
				if(whereCpfDiscente)
					count.setParameter("cpfDiscente", cpf.trim());
				
				if(wherePeriodo){
					count.setParameter("inicio", inicio, TemporalType.DATE);
					count.setParameter("fim", fim, TemporalType.DATE);
				} else if (inicio != null) {
					count.setParameter("inicio", inicio, TemporalType.DATE);
				} else if (fim != null) {
					count.setParameter("fim", fim, TemporalType.DATE);
				}
				
				if (inicio != null || fim != null)
					count.setParameter("idSituacaoMatriculado", DiscenteSituacao.MATRICULADO);
				
				Long quant = ((BigDecimal) count.getSingleResult()).longValue();
				limite.setQuantidadeTotalRegistro(Integer.parseInt(quant.toString()));
			}
			
			if(limite != null){
			    q.setMaxResults(limite.getLimiteMaximoConsulta());
			}
			
			return montarResultado(q.getResultList());
	}
	
	/**
	 * Monta o mapa de resultado de acordo com os dados consultados no banco
	 * 
	 * @param lista
	 * @return
	 */
	private LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>>  montarResultado(List<Object> lista) {
		
		LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>>  mapa = new LinkedHashMap<Long, LinkedHashMap<Long, ArrayList<Discente>>> ();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			Discente d = new Discente();
			d.setId(((BigDecimal) obj[j++]).longValue());
			
			Long idPessoaIes = ((BigDecimal) obj[j++]).longValue();
			Long idPrograma = ((BigDecimal) obj[j++]).longValue();
			
			String nomeIes = (String) obj[j++];
			String nomeProg = (String) obj[j++];
			Long idGrauAcademico = parseLong(obj[j++]);
			String nmGrauAcademico = (String) obj[j++];
			String status = (String) obj[j++];
			Long idPessoaDiscente = ((BigDecimal) obj[j++]).longValue();
			String nomeDiscente = (String) obj[j++];
			Long idRelaciomento = ((BigDecimal) obj[j++]).longValue();
			String cdPrograma = (String) obj[j++];
			String sgIes = (String) obj[j++];
			
			//Nome da IES e do Programa
			j++;
			j++;
			
			d.inicializarVariaveis();
			
			d.getGrauAcademico().setId(idGrauAcademico);
			d.getGrauAcademico().setNome(nmGrauAcademico);
			d.getSituacao().setDenominacao(status);
			d.getPessoa().setId(idPessoaDiscente);
			d.getPessoa().setNmPessoa(nomeDiscente);
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setNmPessoa(nomeIes);
			d.getPrograma().setCodigoSNPG(cdPrograma);
			d.getPrograma().setNome(nomeProg);
			d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino(sgIes);
			
			
			d.getRelacionamentoPessoa().setId(idRelaciomento);
			
			if(!mapa.containsKey(idPessoaIes))
				mapa.put(idPessoaIes, new LinkedHashMap<Long, ArrayList<Discente>>());
			
			if(!mapa.get(idPessoaIes).containsKey(idPrograma))
				mapa.get(idPessoaIes).put(idPrograma, new ArrayList<Discente>());
			
			boolean existeDiscente = false;
			for(Discente discente : mapa.get(idPessoaIes).get(idPrograma)) {
				if(discente.getId() == d.getId()){
					existeDiscente = true;
					break;
				}
			}
			
			if(!existeDiscente) {
				mapa.get(idPessoaIes).get(idPrograma).add(d);
			} 
		}
		return mapa;
	}


	public Boolean findExistePortariaSuspensaoTemporaria(Long idCurso){

		try {
			String sql = "select count(*) " +
					"      from ppg_gestao.PORTARIA portaria0_ " +
					"               inner join ppg_gestao.assunto_normativo assuntonor1_ " +
					"                          on portaria0_.id_assunto_normativo = assuntonor1_.id_assunto_normativo " +
					"               inner join ppg_gestao.tp_assunto_normativo tipoassunt2_ " +
					"                          on portaria0_.id_tp_assunto_normativo = tipoassunt2_.id_tp_assunto_normativo " +
					"               left outer join ppg_gestao.DETALHE_PORTARIA detalhes3_ on portaria0_.ID_PORTARIA = detalhes3_.ID_PORTARIA " +
					"               left outer join curso.curso_ppg curso4_ on detalhes3_.ID_CURSO = curso4_.id_curso " +
					"               left outer join curso.curso curso4_1_ on curso4_.id_curso = curso4_1_.id_curso " +
					"               left outer join ppg_gestao.PROGRAMA_PPG programa5_ on curso4_.ID_PROGRAMA = programa5_.ID_PROGRAMA " +
					"               left outer join ppg_gestao.programa_instituicao_ensino programasi6_ " +
					"                               on programa5_.ID_PROGRAMA = programasi6_.ID_PROGRAMA " +
					"               left outer join corporativo.instituicao_ensino instituica7_ " +
					"                               on programasi6_.id_instituicao_ensino = instituica7_.id_instituicao_ensino " +
					"               left outer join corporativo.pessoa_juridica instituica7_1_ " +
					"                               on instituica7_.id_instituicao_ensino = instituica7_1_.id_pessoa_juridica " +
					"               left outer join corporativo.pessoa instituica7_2_ " +
					"                               on instituica7_.id_instituicao_ensino = instituica7_2_.id_pessoa " +
					"      where 1 = 1  AND curso4_.ID_CURSO = :idCurso "
					//+ "AND  DT_PUBLICACAO <= sysdate "
					+ "AND assuntonor1_.ID_ASSUNTO_NORMATIVO = 324 ";

			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idCurso", idCurso);

			int qtde = Integer.parseInt(""+q.getSingleResult());
			if(qtde > 0)
				return true;
			else
				return false;
		} catch (NoResultException e) {
			return null;
		}


	}


	
}
