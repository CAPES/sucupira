package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RacaCor;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.MotivoAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;

/**
 * Dao responsável por realizar as consultas projetadas de discentes no envio do coleta.
 * 
 * @author Thalisson Muriel
 *
 */
public class DiscenteColetaDao extends GenericDao{
	
	private static final long serialVersionUID = -5111238493976723500L;

	/**
	 * Recupera todos os {@link Discente} ativos de acordo com o {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @return
	 */
	public List<Discente> findGeral(int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(null, null, ano, idPrograma, idInstituicaoEnsino);		
		return buildListResultadoFindGeral(lista);
	}

	public Map<RelacionamentoPessoa, List<Discente>> findGeral(Collection<Long> idsPessoa, Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(idsPessoa, idsRelacionamento, ano, idPrograma, idInstituicaoEnsino);
		return buildMapResultadoFindGeral(lista);
	}
	public Map<Pessoa, List<Discente>> findGeralPessoaDiscente(Collection<Long> idsPessoa, Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino){
		List<Object[]> lista = consultarGeral(idsPessoa, idsRelacionamento, ano, idPrograma, idInstituicaoEnsino);
		return buildMapPessoaDiscenteResultadoFindGeral(lista);
	}
	
	
	private Map<Pessoa, List<Discente>> buildMapPessoaDiscenteResultadoFindGeral(List<Object[]> lista) {
		Map<Pessoa, List<Discente>> discentes = new HashMap<Pessoa, List<Discente>>();
		
		for(Object[] obj : lista){
			
			Discente discente = buildDiscenteFindGeral(obj);
			
			if(!discentes.containsKey(discente.getPessoa())){
				discentes.put(discente.getPessoa(), new ArrayList<Discente>());
			}
			
			List<Discente> listaDiscente = discentes.get(discente.getPessoa());
			if(!listaDiscente.contains(discente)){
				listaDiscente.add(discente);
			}
			
		}

		return discentes;
	}

	/**
	 * Monta o resultado find Geral em forma de Mapa
	 * @param lista
	 * @return
	 */
	private Map<RelacionamentoPessoa, List<Discente>> buildMapResultadoFindGeral(List<Object[]> lista) {
		Map<RelacionamentoPessoa, List<Discente>> discentes = new HashMap<RelacionamentoPessoa, List<Discente>>();
		
		for(Object[] obj : lista){
			
			Discente discente = buildDiscenteFindGeral(obj);
			
			if(!discentes.containsKey(discente.getRelacionamentoPessoa())){
				discentes.put(discente.getRelacionamentoPessoa(), new ArrayList<Discente>());
			}
			
			List<Discente> listaDiscente = discentes.get(discente.getRelacionamentoPessoa());
			if(!listaDiscente.contains(discente)){
				listaDiscente.add(discente);
			}
			
		}

		return discentes;
	}
	
	private List<Discente> buildListResultadoFindGeral(List<Object[]> lista) {
		List<Discente> discentes = new ArrayList<Discente>();
		for(Object[] obj : lista){
			Discente discente = buildDiscenteFindGeral(obj);
			if(!discentes.contains(discente)){
				discentes.add(discente);
			}
		}

		return discentes;
	}

	/**
	 * Realiza a consulta geral sobre os discentes
	 * @param ano
	 * @param idPrograma
	 * @param idInstituicaoEnsino
	 * @return
	 */
	private List<Object[]> consultarGeral(Collection<Long> idsPessoa, Collection<Long> idsRelacionamento, int ano, long idPrograma, long idInstituicaoEnsino) {
		String sql = 	" SELECT dis_ies.id_discente_legado, discente.id_discente, dis_ies.id_programa_instituicao_ensino, " +
						" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, " +
						" COALESCE(discente.id_curso,0), " +
						" cursoPpg.dt_funcionamento_prevista, " +
						" COALESCE(discente.id_minter_dinter,0), " +
						" dsc_matricula.dt_situacao as dt_matricula, discente.IN_AUTORIZA_COMPL_FINANCEIRA, " +
						" dsc_ano.id_discente_situacao_curso, dsc_ano.dt_situacao, " +
						" sit_discente_ano.id_tp_discente_situacao, sit_discente_ano.nm_tp_discente_situacao, " +
						" sit_discente_ano.cd_valor, sit_discente_ano.in_trabalho_associado, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" rel_pessoa.id_relacionamento, rel_pessoa.id_tipo_relacionamento, " +
						" sub_papel.id_papel_pessoa, sub_papel.id_tipo_papel, " +
						" super_papel.id_pessoa as id_pessoa_ies, " +
						" pessoa.id_pessoa, pessoa.nm_pessoa, " +
						" pessoa_fisica.dt_nascimento, pessoa_fisica.tp_genero, " +
						" raca_cor.id_raca_cor, raca_cor.nm_cor, " +
						" pessoa_fisica.in_necessidade_especial, " +
						" COALESCE(pais.id_pais,0), COALESCE(pais.nm_pais,''), " +
						" orcid.ds_identificador_registrado as orcid, " +
						" discente.dh_cadastro, " +
						" ir.ds_identificador_registrado, "+
						" cpf.ds_identificador_registrado AS cpf "+
						
						" FROM ppg_online.discente discente " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
						" JOIN corporativo.grau_academico grau ON grau.id_grau_academico = discente.id_grau_academico " +
						" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = dis_ies.id_instituicao_ensino " +
						
						//Relacionamento e Pessoa
						" JOIN corporativo.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = dis_ies.id_relacionamento " +
						" JOIN corporativo.papel_pessoa super_papel ON super_papel.id_papel_pessoa = rel_pessoa.id_super_papel " +
						" JOIN corporativo.papel_pessoa sub_papel ON sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
						" JOIN corporativo.pessoa pessoa ON pessoa.id_pessoa = sub_papel.id_pessoa " +
						" JOIN corporativo.pessoa_fisica pessoa_fisica ON pessoa_fisica.id_pessoa_fisica = pessoa.id_pessoa " +
						" LEFT JOIN corporativo.raca_cor raca_cor on raca_cor.id_raca_cor = pessoa_fisica.id_raca_cor " +
						" LEFT JOIN CORPORATIVO.pais pais ON pais.id_pais = pessoa.id_pais " +
						" LEFT JOIN curso.curso_ppg cursoPpg on cursoPpg.id_curso = discente.id_curso " + 
						" LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoa.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
		                " LEFT JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoa.id_pessoa " +
		                " LEFT JOIN corporativo.identificador_registrado cpf ON (cpf.id_pessoa = pessoa.id_pessoa AND cpf.id_tipo_identificador = :idTipoDocumentoCPF) "; 

                        if(ano > 0) {
                            sql += //Situação do discente no ANO
                                " JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
                                " JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao ";
                        } else {
                            sql += //Situação do discente no independentemente do ANO
                            " JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente_situacao_curso = discente.id_discente_sit_curso_atual " +
                            " JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao ";
                        }


						
						//Matricula do discente naquele até aquele ano
						sql += " JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente " +
						
						" WHERE discente.dh_exclusao IS NULL " +
						" AND discente.id_programa = :idPrograma ";

                        if( ano > 0 ) {
                            sql +=  DiscenteDao.FILTRO_MATRICULA_ANO +
                                    DiscenteDao.FILTRO_SITUACAO_ANO +
                                    DiscenteDao.FILTRO_SITUACAO_ANO_IES +
                                    " AND ( " +
                                    " 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
                                    "		OR ( sit_discente_ano.cd_valor <> :codSaida " +
                                    "				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
                                    "		   ) " +
                                    " ) ";
                        }


		
		if(idInstituicaoEnsino > 0){
			sql += " AND dis_ies.id_instituicao_ensino = :idInstituicaoEnsino ";
		}
		
		if(isNotEmpty(idsPessoa)){
			sql += " AND " + SQLUtil.gerarStringIn("pessoa.id_pessoa", idsPessoa);
		}
		
		if(isNotEmpty(idsRelacionamento)){
			sql += " AND " + SQLUtil.gerarStringIn("rel_pessoa.id_relacionamento", idsRelacionamento);
		}
		
		sql += " ORDER BY pessoa.nm_pessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);
		
		if(ano > 0) {
            q.setParameter("ano", ano);
            q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
        }
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);

		
		if(idInstituicaoEnsino > 0)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista =  q.getResultList();
		return lista;
	}
	
	/**
	 * Monsta o discente da consulta FindGeral
	 * @param obj
	 * @return
	 */
	private Discente buildDiscenteFindGeral(Object[] obj) {
		int j = 0;

		Discente discente = new Discente();
		discente.getRelacionamentoPessoa().setSuperPapel(new PapelPessoa());
		discente.setCurso(new Curso());
		discente.setSituacaoAtual(new DiscenteSituacaoCurso());
		discente.getSituacaoAtual().setDiscenteSituacao(new DiscenteSituacao());
		discente.setGrauAcademico(new GrauAcademico());
		discente.setMinterDinter(new ProgramaMinterDinter());

		BigDecimal idDiscenteLegado = (BigDecimal)obj[j++]; 
		
		discente.getAssociacaoIesDiscenteAtual().setIdDiscenteLegado(idDiscenteLegado != null ? idDiscenteLegado.longValue() : null);
		discente.setId(((BigDecimal)obj[j++]).longValue());
		discente.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[j++])));
		discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[j++])));
		discente.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[j++]));
		discente.getCurso().setId(((BigDecimal)obj[j++]).longValue());
		
		Object inicioFuncionamento = obj[j++]; 
		
		discente.getCurso().setInicioFuncionamento((Date)inicioFuncionamento);
		
		discente.getMinterDinter().setId(((BigDecimal)obj[j++]).longValue());
		discente.setDataMatricula((Date)obj[j++]);
		discente.setAutorizaComplFinanceira(((BigDecimal)obj[j++]).longValue() == 1);
		discente.getSituacaoAtual().setId(((BigDecimal)obj[j++]).longValue());
		discente.getSituacaoAtual().setData((Date)obj[j++]);
		discente.getSituacaoAtual().getDiscenteSituacao().setId(((BigDecimal)obj[j++]).longValue());
		discente.getSituacaoAtual().getDiscenteSituacao().setDenominacao((String)obj[j++]);
		discente.getSituacaoAtual().getDiscenteSituacao().setCodigoValor((Character)obj[j++]);
		discente.getSituacaoAtual().getDiscenteSituacao().setInPossuiTrabalhoAssociado(((BigDecimal)obj[j++]).longValue() > 0);
		discente.getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
		discente.getGrauAcademico().setNome((String)obj[j++]);
		
		discente.getRelacionamentoPessoa().setId(((BigDecimal)obj[j++]).longValue());
		discente.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(((BigDecimal)obj[j++]).longValue()));

		discente.getRelacionamentoPessoa().getSubPapel().setId(((BigDecimal)obj[j++]).longValue());
		discente.getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa(((BigDecimal)obj[j++]).longValue()));
		
		discente.getRelacionamentoPessoa().getSuperPapel().setPessoa(new InstituicaoEnsino(((BigDecimal)obj[j++]).longValue()));

		discente.getRelacionamentoPessoa().getPessoaFisica().setId(((BigDecimal)obj[j++]).longValue());
		discente.getRelacionamentoPessoa().getPessoaFisica().setNmPessoa((String)obj[j++]);
		discente.getRelacionamentoPessoa().getPessoaFisica().setDtNascimento((Date)obj[j++]);
		discente.getRelacionamentoPessoa().getPessoaFisica().setTpGenero((String)obj[j++]);
		
		Object idRacaCor = obj[j++];
		if(idRacaCor!=null){
			discente.getRelacionamentoPessoa().getPessoaFisica().setRacaCor(new RacaCor());
			discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor().setId(parseLong(idRacaCor));

			Object nmRacaCor = obj[j++];
			if(nmRacaCor!=null)
				discente.getRelacionamentoPessoa().getPessoaFisica().getRacaCor().setNome(parseString(nmRacaCor));
		}else
			j++;
		
		Object necessidadeEspecial = obj[j++];
		if(necessidadeEspecial!=null)
			discente.getRelacionamentoPessoa().getPessoaFisica().setNecessidadeEspecial(parseBoolean(necessidadeEspecial));
		
		discente.getRelacionamentoPessoa().getPessoaFisica().setPais(new Pais(((BigDecimal)obj[j++]).longValue()));
		discente.getRelacionamentoPessoa().getPessoaFisica().getPais().setNmPais((String)obj[j++]);
		
		String irOrcid = (String)obj[j++];
        if (ValidatorUtil.isNotEmpty(irOrcid)) {
        	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
        	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
        	orcid.setNumeroIdentificadorRegistrado(irOrcid);
        	if (discente.getPessoaFisica().getIdentificadoresRegistrados() == null) {
        		discente.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
        	}
        	discente.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
        }
        discente.setDataCadastro((Date)obj[j++]);
        discente.setDsIdentificadorRegistrado((String)obj[j++]);
		return discente;
	}
	
	/**
	 * Recupera a data de matricula dos {@link Discente}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param discentes
	 * @return
	 * @throws DAOException
	 */
	public Map<Long, Date> findDataMatricula(List<Discente> discentes) throws DAOException{
		String sql = "SELECT discente.id_discente, discenteSituacaoCurso.dt_situacao " +
				 "FROM ppg_online.discente discente " +
				 "JOIN ppg_online.discente_situacao_curso discenteSituacaoCurso " +
				 "	ON discente.id_discente = discenteSituacaoCurso.id_discente " +
				 "JOIN ppg_online.tp_situacao_discente situacao " +
				 "	ON discenteSituacaoCurso.id_tp_discente_situacao = situacao.id_tp_discente_situacao " +
				 "WHERE situacao.in_associado_matricula = 1 AND " +
				 "  " + SQLUtil.gerarStringInPersistDB("discente.id_discente",discentes) +
				 "ORDER BY discenteSituacaoCurso.dt_situacao ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Date> mapa = new HashMap<Long, Date>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idDiscente = ((BigDecimal)obj[j++]).longValue();
			Date dataMatricula = (Date)obj[j++];
			
			if(!mapa.containsKey(idDiscente))
				mapa.put(idDiscente, dataMatricula);
		}
		
		return mapa;
	}
	
//	/**
//	 * Verifica se um conjunto de {@link Discente} está ativo em um determinado {@link Programa}
//	 * 
//	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
//	 * 
//	 * @param idsRelacionamento
//	 * @param idPrograma
//	 * @return
//	 */
//	public Map<Long, Boolean> existeDiscente(Collection<Long> idsRelacionamento, Long idPrograma){
//		String hql = "SELECT relPessoa.id_relacionamento, COALESCE(discente.id_discente, 0) " +
//				"FROM ppg_online.discente discente " +
//				"JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
//				"JOIN corporativo.relacionamento_pessoa relPessoa " +
//				"	ON dis_ies.id_relacionamento = relPessoa.id_relacionamento " +
//				"JOIN corporativo.relacionamento_ocorrencia ocorrencia " +
//				"	ON relPessoa.id_relacionamento = ocorrencia.id_relacionamento " +
//				"WHERE ocorrencia.dt_fim_relacionamento IS NULL " +
//				"AND discente.dh_exclusao IS NULL " +
//				"AND discente.id_programa = :idPrograma " +
//				"AND " + SQLUtil.gerarStringIn("relPessoa.id_relacionamento",idsRelacionamento);
//		
//		Query q = getEntityManager().createNativeQuery(hql);
//		q.setParameter("idPrograma", idPrograma);
//		
//		@SuppressWarnings("unchecked")
//		List<Object> lista = q.getResultList();
//		
//		Map<Long, Boolean> mapa = new HashMap<Long, Boolean>();
//		
//		for (int i = 0; i < lista.size(); i++) {
//			Object[] obj = (Object[]) lista.get(i);
//			int j = 0;
//			
//			long idRelacionamento = ((BigDecimal)obj[j++]).longValue();
//			long idDiscente = ((BigDecimal)obj[j++]).longValue();
//			
//			if(!mapa.containsKey(idRelacionamento))
//				mapa.put(idRelacionamento, idDiscente > 0 ? true : false);
//		}
//		
//		return mapa;
//	}
	
	/**
	 * Responsável por recuperar todos os níveis associados a um {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, Boolean> findGrausByPrograma(long idPrograma){
		String hql = " SELECT DISTINCT(curso.grauAcademico.id) " +
					 " FROM Curso curso " +
					 " WHERE curso.programa.id = :idPrograma ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Boolean> mapa = new HashMap<Long, Boolean>();
		
		for(int i = 0; i < lista.size(); i++){
			Object obj = (Object)lista.get(i);
			
			long idGrauAcademico = (Long)obj;
			
			if(!mapa.containsKey(idGrauAcademico))
				mapa.put(idGrauAcademico, true);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar todos os {@link Orientacao} ativos dos {@link Discente} de um 
	 * {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsDiscente
	 * @param idPrograma
	 * @return
	 */
	public Map<Long, Boolean> findOrientadoresAtivos(Collection<Long> idsDiscente, int ano){
		String sql = "SELECT orientador.id_orientacao " +
				" FROM ppg_online.orientacao orientador " +
				
				" JOIN corporativo.relacionamento_pessoa relPessoa ON orientador.id_rel_orientador = relpessoa.id_relacionamento " +
				" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON relpessoa.id_relacionamento = ocorrencia.id_relacionamento " +
				
				" WHERE orientador.dh_exclusao is null " +
				" AND ocorrencia.dt_fim_relacionamento IS NULL " +
				" AND " + SQLUtil.gerarStringIn("orientador.id_discente ",idsDiscente) +
				
				" AND ( " +
				"		(EXTRACT(YEAR FROM orientador.dt_inicio_orientacao) <= :ano " +
				"		 AND (orientador.dt_fim_orientacao IS NULL  " +
				"			  OR EXTRACT(YEAR FROM orientador.dt_fim_orientacao) >= :ano " +
				"			 ) " +
				"		) " +
				"		OR EXTRACT(YEAR FROM orientador.dt_inicio_orientacao) = :ano " +
				"		OR EXTRACT(YEAR FROM orientador.dt_fim_orientacao) = :ano " +
				"	  ) " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Boolean> mapa = new HashMap<Long, Boolean>();
		
		for(int i = 0; i < lista.size(); i++){
			Object obj = (Object) lista.get(i);

			long idOrientador = ((BigDecimal)obj).longValue();
			
			if(!mapa.containsKey(idOrientador))
				mapa.put(idOrientador, true);
		}
		
		return mapa;
	}
	
	/**
	 * Verifica se um conjunto de {@link Discente} possui {@link TrabalhoConclusao} em um
	 * {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsRelacionamento
	 * @param idPrograma
	 * @return
	 */
	public Map<Discente, TrabalhoConclusao> findTrabalhosConclusaoByPrograma(Collection<Long> idsDiscente, long idPrograma){
		String sql = 	" SELECT DISTINCT ori.id_discente, trab_ori.id_trabalho_conclusao " +
						
						" FROM ppg_online.orientacao ori " +
						" JOIN ppg_online.trabalho_conclusao_orientacao trab_ori ON trab_ori.id_orientacao = ori.id_orientacao " +
						" JOIN ppg_online.producao producao ON producao.id_producao_intelectual = trab_ori.id_trabalho_conclusao " +
						
						" WHERE producao.dh_exclusao IS NULL " +
						" AND " + SQLUtil.gerarStringIn("ori.id_discente",idsDiscente);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Discente, TrabalhoConclusao> mapa = new HashMap<Discente, TrabalhoConclusao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			mapa.put(new Discente(parseLong(obj[i++])), new TrabalhoConclusao(parseLong(obj[i++])));
			
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar toda {@link Discente} que também são 
	 * {@link ParticipanteProgramaIes} no mesmo {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<Pessoa, List<Pair<Date, Date>>> findDiscentes(Collection<Long> idsPessoa, long idPrograma, int ano){
		
		String sql = 	" SELECT DISTINCT papel.id_pessoa, dsc_matricula.DT_SITUACAO as dt_matricula, dsc_ano.DT_SITUACAO, sit_discente_ano.cd_valor " +
						" FROM corporativo.papel_pessoa papel " +
						
						" JOIN corporativo.relacionamento_pessoa rel on rel.id_sub_papel = papel.id_papel_pessoa " +
						" JOIN corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = rel.id_relacionamento " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_relacionamento = rel.id_relacionamento " +
						" JOIN ppg_online.discente discente on discente.id_discente = dis_ies.id_discente " +
						
						//Situação do discente no ANO
						" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
						" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						" JOIN ppg_online.discente_situacao_curso dsc_matricula on dsc_matricula.id_discente = discente.id_discente " +
						
						" WHERE  " + SQLUtil.gerarStringIn("papel.id_pessoa ",idsPessoa) +
						" AND discente.id_programa = :idPrograma " +
						" AND discente.dh_exclusao IS NULL " +
						" AND ocorrencia.dt_fim_relacionamento IS NULL " +
						DiscenteDao.FILTRO_MATRICULA_ANO + 
						DiscenteDao.FILTRO_SITUACAO_ANO + 
						DiscenteDao.FILTRO_SITUACAO_ANO_IES + 
						" AND ( " +
						" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
						"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
						"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
						"		   ) " + 
						"   ) ";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Pessoa, List<Pair<Date, Date>>> mapa = new HashMap<Pessoa, List<Pair<Date, Date>>>();
		
		for(Object[] obj : lista){
			
			Pessoa pessoa = new PessoaFisica(parseLong(obj[0]));
			Date dtInicial = (Date)obj[1];
			Date dtFinal = (Date)obj[2];
			Character cdValor = (Character)obj[3];
			
			if(!cdValor.equals(DiscenteSituacao.COD_SAIDA))
				dtFinal = null;
			
			if(!mapa.containsKey(pessoa)){
				List<Pair<Date, Date>> lista2 = new ArrayList<Pair<Date, Date>>();
				lista2.add(new Pair<Date, Date>(dtInicial, dtFinal));
				mapa.put(pessoa, lista2);
				
			}else{
				mapa.get(pessoa).add(new Pair<Date, Date>(dtInicial, dtFinal));
			}
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar toda {@link Discente} que também são 
	 * {@link ParticipanteProgramaIes} no mesmo {@link Programa}
	 * 
	 * @see DiscenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsPessoa
	 * @param idPrograma
	 * @return
	 */
	public Map<Discente, List<Pair<Date, Date>>> findDiscentesParticipantes(Collection<Long> idsPessoa, long idPrograma, int ano){
		
		String sql = 	" SELECT DISTINCT papel.id_pessoa, dsc_matricula.DT_SITUACAO as dt_matricula, dsc_ano.DT_SITUACAO, sit_discente_ano.cd_valor, " +
						" discente.id_discente, dis_ies.id_instituicao_ensino " +
						" FROM corporativo.papel_pessoa papel " +
						
						" JOIN corporativo.relacionamento_pessoa rel on rel.id_sub_papel = papel.id_papel_pessoa " +
						" JOIN corporativo.relacionamento_ocorrencia ocorrencia on ocorrencia.id_relacionamento = rel.id_relacionamento " +
						" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_relacionamento = rel.id_relacionamento " +
						" JOIN ppg_online.discente discente on discente.id_discente = dis_ies.id_discente " +
						
						" LEFT JOIN (SELECT MAX(sit_saida.id_discente_situacao_curso) AS id_sit,  " + 
						"            sit_saida.id_discente  " + 
						"        FROM ppg_online.discente_situacao_curso sit_saida  " + 
						"        WHERE ( EXTRACT(YEAR FROM sit_saida.dt_situacao) <= :ano )  " + 
						"        AND sit_saida.id_tp_discente_situacao <> 1  " + 
						"         group by  sit_saida.id_discente  " + 
						" ) saida ON saida.id_discente = discente.id_discente  " + 
						" LEFT JOIN ppg_online.discente_situacao_curso       dsc_ano ON dsc_ano.id_discente_situacao_curso = saida.id_sit  " + 
						" LEFT JOIN ppg_online.tp_situacao_discente          sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
						
						" JOIN (SELECT MAX(sit_ano_matricula.id_discente_situacao_curso) AS id_sit,  " + 
						"            sit_ano_matricula.id_discente  " + 
						"        FROM ppg_online.discente_situacao_curso sit_ano_matricula  " + 
						"        WHERE ( EXTRACT(YEAR FROM sit_ano_matricula.dt_situacao) <= :ano )  " + 
						"        AND sit_ano_matricula.id_tp_discente_situacao = 1  " + 
						"         group by  sit_ano_matricula.id_discente)   " + 
						" matricula ON matricula.id_discente = discente.id_discente  " + 
						" JOIN ppg_online.discente_situacao_curso       dsc_matricula ON dsc_matricula.id_discente_situacao_curso = matricula.id_sit " +
						
						" WHERE  " + SQLUtil.gerarStringIn("papel.id_pessoa ",idsPessoa) +
						" AND discente.id_programa = :idPrograma " +
						" AND discente.dh_exclusao IS NULL " +
						" AND ocorrencia.dt_fim_relacionamento IS NULL " +
						DiscenteDao.FILTRO_SITUACAO_ANO_IES ;
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Map<Discente, List<Pair<Date, Date>>> mapa = new HashMap<Discente, List<Pair<Date, Date>>>();
		
		for(Object[] obj : lista){
			
			Pessoa pessoa = new PessoaFisica(parseLong(obj[0]));
			Date dtInicial = (Date)obj[1];
			Date dtFinal = (Date)obj[2];
			Character cdValor = (Character)obj[3];
			Discente discente = new Discente();
			discente.setPessoa(pessoa);
			discente.setId(parseLong(obj[4]));
			discente.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[5])));
			
			if(ValidatorUtil.isNotEmpty(cdValor) && !cdValor.equals(DiscenteSituacao.COD_SAIDA))
				dtFinal = null;
			
			if(!mapa.containsKey(discente)){
				List<Pair<Date, Date>> lista2 = new ArrayList<Pair<Date, Date>>();
				lista2.add(new Pair<Date, Date>(dtInicial, dtFinal));
				mapa.put(discente, lista2);
				
			}else{
				mapa.get(discente).add(new Pair<Date, Date>(dtInicial, dtFinal));
			}
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar a quantidade total de {@link Discente} do {@link Programa}
	 * 
	 * @param idPrograma
	 * @return
	 * @throws DAOException
	 */
	public long findQtdByPrograma(long idPrograma, int ano) {
		try {
			String sql = "SELECT COUNT(DISTINCT discente.id_discente) " +
					" FROM ppg_online.discente " +
					" JOIN ppg_online.discente_ies dis_ies on dis_ies.id_discente = discente.id_discente " +
					//Situação do discente no ANO
					" JOIN ppg_online.discente_situacao_curso dsc_ano ON dsc_ano.id_discente = discente.id_discente " +
					" JOIN ppg_online.tp_situacao_discente sit_discente_ano ON dsc_ano.id_tp_discente_situacao = sit_discente_ano.id_tp_discente_situacao " +
					
					//Relacionamento
					" JOIN corporativo.relacionamento_pessoa relPessoa ON dis_ies.id_relacionamento = relPessoa.id_relacionamento " +
					" JOIN corporativo.relacionamento_ocorrencia ocorrencia ON relPessoa.id_relacionamento = ocorrencia.id_relacionamento " +
					
					" WHERE ocorrencia.dt_fim_relacionamento IS NULL " +
					" AND discente.dh_exclusao IS NULL " +
					" AND discente.id_programa = :idPrograma " +
					DiscenteDao.FILTRO_SITUACAO_ANO + 
					DiscenteDao.FILTRO_SITUACAO_ANO_IES + 
					" AND ( " +
					" 		EXTRACT(YEAR FROM dsc_ano.dt_situacao) = :ano " +
					"		OR ( sit_discente_ano.cd_valor <> :codSaida " +
					"				 AND EXTRACT(YEAR FROM dsc_ano.dt_situacao) <= :ano " +
					"		   ) " + 
					"   ) ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPrograma", idPrograma);
			q.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
			q.setParameter("ano", ano);
			
			Long qtdDiscentes = ((BigDecimal)q.getSingleResult()).longValue();
			
			return qtdDiscentes;
		} catch (NoResultException e) {
			return 0;
		}
	}


    public List<Long> getIdsPessoaDiscentesDuplamenteAtivosPrograma(Long idPrograma){

        String sql = "select distinct pess_discente.id_pessoa, programa.id_programa " +
                "from PPG_ONLINE.discente " +
                "join ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa " +
                "join ppg_online.discente_ies dis_ies ON dis_ies.ID_DISCENTE_IES = discente.ID_DISCENTE_IES_ATUAL " +
                "join corporativo.relacionamento_pessoa rel_pessoa      ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento " +
                "join corporativo.papel_pessoa sub        ON sub.id_papel_pessoa = rel_pessoa.id_sub_papel " +
                "join corporativo.pessoa pess_discente       ON pess_discente.id_pessoa = sub.id_pessoa " +
                "join ppg_online.discente_situacao_curso dsc_atual       ON dsc_atual.id_discente_situacao_curso = discente.id_discente_sit_curso_atual " +
                "join ppg_online.tp_situacao_discente sit_discente_atual    ON dsc_atual.id_tp_discente_situacao =    sit_discente_atual.id_tp_discente_situacao " +
                "join corporativo.instituicao_ensino ies       ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino " +
                "join corporativo.pessoa pessoa_ies        ON ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
                "join ( " +
                "select distinct pess_discente.id_pessoa as idPessoaDiscente,pessoa_ies.id_pessoa as idPessoaIes, programa.id_programa as idPrograma " +
                "from PPG_ONLINE.discente discente " +
                "join ppg_gestao.programa_ppg programa ON programa.id_programa = discente.id_programa  " +
                "join ppg_online.discente_situacao_curso dsc_atual       ON dsc_atual.id_discente_situacao_curso = discente.id_discente_sit_curso_atual  " +
                "join ppg_online.tp_situacao_discente sit_discente_atual    ON dsc_atual.id_tp_discente_situacao =    sit_discente_atual.id_tp_discente_situacao " +
                "join ppg_online.discente_ies dis_ies ON dis_ies.ID_DISCENTE_IES = discente.ID_DISCENTE_IES_ATUAL " +
                "join corporativo.relacionamento_pessoa rel_pessoa      ON dis_ies.id_relacionamento = rel_pessoa.id_relacionamento  " +
                "join corporativo.papel_pessoa sub        ON sub.id_papel_pessoa = rel_pessoa.id_sub_papel  " +
                "join corporativo.pessoa pess_discente       ON pess_discente.id_pessoa = sub.id_pessoa  " +
                "join corporativo.instituicao_ensino ies       ON dis_ies.id_instituicao_ensino = ies.id_instituicao_ensino  " +
                "join corporativo.pessoa pessoa_ies        ON ies.id_instituicao_ensino = pessoa_ies.id_pessoa  " +
                "join corporativo.grau_academico grau          ON grau.id_grau_academico = discente.id_grau_academico  " +
                "where discente.id_grau_academico in (:mestradoAcademico,:mestradoProfissional,:doutorado,:graduacao) and sit_discente_atual.cd_valor in('+') " +
                "group by pess_discente.id_pessoa,pessoa_ies.id_pessoa, programa.id_programa " +
                "having count(distinct grau.id_grau_academico) > 1 " +
                ") maisDeUmNivel on (maisDeUmNivel.idPessoaDiscente = pess_discente.id_pessoa and maisDeUmNivel.idPessoaIes = pessoa_ies.id_pessoa and maisDeUmNivel.idPrograma = programa.id_programa ) " +
                "where sit_discente_atual.cd_valor in('+') " +
                "and programa.id_programa = :idPrograma ";


        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("mestradoAcademico", GrauAcademico.MESTRADO_ACADEMICO);
        q.setParameter("mestradoProfissional", GrauAcademico.MESTRADO_PROFISSIONAL);
        q.setParameter("doutorado", GrauAcademico.DOUTORADO);
        q.setParameter("graduacao", GrauAcademico.BACHARELADO);

        List<Long> resultado = new ArrayList<Long>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        for (Object[] obj : lista) {
            resultado.add(parseLong(obj[0]));
        }

        return resultado;
    }

    public Map<Long, List<DiscenteSituacaoCurso>> findDiscenteSituacaoByPessoasPrograma(List<Long> idsPessoas, Long idPrograma){
		
		String sql = " SELECT papel.ID_PESSOA, sit.ID_TP_DISCENTE_SITUACAO, sit.DT_SITUACAO " +
					 " FROM PPG_ONLINE.DISCENTE discente " +
					 " JOIN PPG_ONLINE.DISCENTE_IES discIes ON discIes.ID_DISCENTE = discente.ID_DISCENTE " +
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relPessoa ON discIes.ID_RELACIONAMENTO = relPessoa.ID_RELACIONAMENTO " +
					 " JOIN CORPORATIVO.PAPEL_PESSOA papel ON relPessoa.ID_SUB_PAPEL = papel.ID_PAPEL_PESSOA " +
					 " JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO sit ON sit.ID_DISCENTE = discente.ID_DISCENTE " +
					 " WHERE  " + SQLUtil.gerarStringIn("papel.id_pessoa ",idsPessoas) +
					 " AND discente.ID_PROGRAMA = :idPrograma " +
					 " ORDER BY sit.DT_SITUACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		q.setParameter("idPrograma", idPrograma);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, List<DiscenteSituacaoCurso>> mapa = new HashMap<>();
		for (Object[] obj : lista){
			
			int i = 0;
			
			Long idPessoa = parseLong(obj[i++]);
			DiscenteSituacaoCurso sit = new DiscenteSituacaoCurso();
			sit.setDiscenteSituacao(new DiscenteSituacao(parseLong(obj[i++])));
			sit.setData(parseDate(obj[i++]));
			
			if (!mapa.containsKey(idPessoa))
				mapa.put(idPessoa, new ArrayList<DiscenteSituacaoCurso>());
			
			mapa.get(idPessoa).add(sit);
		}
		
		return mapa;
	}

	/**
	 * Responsável por recuperar o afastamento mais recente dos {@link Discente} informados.
	 * 
	 * @see DocenteHandler - DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
	 * 
	 * @param idsDiscente
	 * @return
	 */
	public Map<Discente, List<DiscenteAfastamento>> findAfastamentoAtual(Collection<Long> idsDiscente,int anoBaseColeta){
		String sql = "SELECT afastamento.id_discente_afastamento, afastamento.id_discente, " +
                " afastamento.dt_inicio_afastamento, afastamento.dt_fim_afastamento, afastamento.dh_ultima_alteracao, " +
                " motivo.id_motivo_afastamento, motivo.nm_motivo_afastamento " +
                " FROM ppg_online.discente_afastamento afastamento " +
                " JOIN ppg_online.motivo_afastamento motivo " +
                "    ON afastamento.id_motivo_afastamento = motivo.id_motivo_afastamento " +
                " JOIN PPG_ONLINE.DISCENTE discente ON discente.ID_DISCENTE = AFASTAMENTO.ID_DISCENTE " +
                " JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO situacao_discente ON situacao_discente.ID_DISCENTE_SITUACAO_CURSO = discente.ID_DISCENTE_SIT_CURSO_ATUAL " +
                " WHERE " + SQLUtil.gerarStringIn("afastamento.id_discente", idsDiscente) +
                " AND situacao_discente.ID_TP_DISCENTE_SITUACAO NOT IN " + SQLUtil.gerarStringIn(DiscenteSituacao.TITULADO, DiscenteSituacao.MUDANCA_COM_DEFESA) +
                " AND (EXTRACT(YEAR FROM afastamento.dt_inicio_afastamento) = "+anoBaseColeta+
                " OR  EXTRACT(YEAR FROM afastamento.dt_fim_afastamento) = "+anoBaseColeta+
                " OR afastamento.dt_fim_afastamento IS NULL)"+
                " ORDER BY afastamento.dt_fim_afastamento DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		Map<Discente, List<DiscenteAfastamento>> mapa = new HashMap<Discente, List<DiscenteAfastamento>>();
		List<DiscenteAfastamento> listaDiscenteAfastamento = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			DiscenteAfastamento afastamento = new DiscenteAfastamento();
			afastamento.setMotivoAfastamento(new MotivoAfastamento());
			afastamento.setDiscente(new Discente());
			
			int j = 0;
			
			afastamento.setId(((BigDecimal)obj[j++]).longValue());
			afastamento.getDiscente().setId(((BigDecimal)obj[j++]).longValue());
			afastamento.setDtInicioAfastamento((Date)obj[j++]);
			afastamento.setDtFimAfastamento((Date)obj[j++]);
			afastamento.setDhUltimaAlteracao((Date)obj[j++]);
			afastamento.getMotivoAfastamento().setId(((BigDecimal)obj[j++]).longValue());
			afastamento.getMotivoAfastamento().setDenominacao((String)obj[j++]);			
			
			listaDiscenteAfastamento.add(afastamento);
			
			if(!mapa.containsKey(afastamento.getDiscente())) {
				mapa.put(afastamento.getDiscente(), new ArrayList<DiscenteAfastamento>());
			}	
			mapa.get(afastamento.getDiscente()).add(afastamento);
		}
		
		return mapa;
	}


}
