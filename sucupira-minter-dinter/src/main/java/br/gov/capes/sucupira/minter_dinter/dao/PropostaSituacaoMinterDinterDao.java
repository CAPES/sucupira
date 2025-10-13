package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.dto.DadosParaEmailPublicacaoPropostaMinteDinterDTO;

public class PropostaSituacaoMinterDinterDao extends GenericDao {

	/**
	 * Responsável por recuperar a situação anterior a atual de uma {@link PropostaMinterDinter}
	 * 
	 * @param idProposta
	 * @param idTipoSituacao
	 * @return
	 */
	public PropostaSituacaoMinterDinter findSituacaoAnteriorByProposta(long idProposta){
		String sql = "SELECT situacao.id_situacao_prop_minter_dinter, " +
				"			 situacao.ds_prop_situacao, " +
				"			 tipoSituacao.id_prop_tp_situacao, " +
				"			 tipoSituacao.nm_prop_tp_situacao, " +
				"			 situacao.dh_cadastro " +
				"	  FROM ppg_minter_dinter.situacao_prop_minter_dinter situacao " +
				"		JOIN ppg_minter_dinter.prop_tp_situacao tipoSituacao ON  situacao.id_prop_tp_situacao = tipoSituacao.id_prop_tp_situacao " +
				"		JOIN ppg_minter_dinter.proposta_minter_dinter proposta ON situacao.id_proposta_minter_dinter = proposta.id_proposta_minter_dinter " +
				"	  WHERE proposta.id_proposta_minter_dinter = :idProposta " +
				"		AND situacao.ID_SITUACAO_PROP_MINTER_DINTER <> proposta.ID_SITUACAO_PROP_MINTER_DINTER " +
				"	  ORDER BY situacao.dh_cadastro DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProposta", idProposta);
		
		q.setMaxResults(1);
		
		PropostaSituacaoMinterDinter situacao = new PropostaSituacaoMinterDinter();
		
		try {
		
			Object[] obj = (Object[]) q.getSingleResult();
			
			situacao.setId(((BigDecimal)obj[0]).longValue());
			situacao.setDescricao(parseString(obj[1]));
			situacao.setTipo(new TipoSituacaoProjeto(((BigDecimal)obj[2]).longValue()));
			situacao.getTipo().setNome((String) obj[3]);
			situacao.setDataCadastro((Date)obj[4]);
			
		} catch (NoResultException nre){
			
		}
		return situacao;
	}
	
	public PropostaSituacaoMinterDinter findSituacaoAtualProjetoMinterDinter(long idProjeto) {
		try {
			String sql = "SELECT propSituacao.ID_SITUACAO_PROP_MINTER_DINTER," +
					"			 tipoSituacao.id_prop_tp_situacao, " +
					"			 tipoSituacao.nm_prop_tp_situacao, " +
					"			 propSituacao.DH_CADASTRO " +
					"	  FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER propSituacao " +
					"		JOIN PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER propMinterDinter ON propSituacao.ID_SITUACAO_PROP_MINTER_DINTER = propMinterDinter.ID_SITUACAO_PROP_MINTER_DINTER " +
					"		JOIN ppg_minter_dinter.prop_tp_situacao tipoSituacao ON  propSituacao.ID_PROP_TP_SITUACAO = tipoSituacao.ID_PROP_TP_SITUACAO " +
					"	  WHERE propMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idProjeto", idProjeto);
			
			q.setMaxResults(1);
			@SuppressWarnings("unchecked")
			Object[] obj = (Object[]) q.getSingleResult();
			
			PropostaSituacaoMinterDinter situacao = new PropostaSituacaoMinterDinter();
			situacao.setId(((BigDecimal)obj[0]).longValue());
			situacao.setTipo(new TipoSituacaoProjeto(((BigDecimal)obj[1]).longValue()));
			situacao.getTipo().setNome((String) obj[2]);
			situacao.setDataCadastro((Date)obj[3]);
	
			return situacao;
		}catch(NoResultException e){
			return null;
		}
	}
	
	public List<PropostaSituacaoMinterDinter> findHistoricoByProjeto(long idProjeto) {
		
		String sql = " SELECT situacao.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"			  situacao.ID_PROP_TP_SITUACAO, " +
				"			  situacao.DS_PROP_SITUACAO, " +
				"			  situacao.DH_CADASTRO, " +
				"			  tipo.NM_PROP_TP_SITUACAO, " +
				"			  tipo.IN_VISIVEL, " +
				"			  pessoa.NM_PESSOA " +
					 " FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao " +
					 " 	JOIN ppg_minter_dinter.prop_tp_situacao tipo " +
					 " 		ON tipo.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO " +
					 " 	JOIN CORPORATIVO.PESSOA pessoa " +
					 " 		ON situacao.ID_PESSOA_FISICA = pessoa.ID_PESSOA " +
					 " WHERE situacao.ID_PROPOSTA_MINTER_DINTER = :idProjeto " +
					 " ORDER BY situacao.DH_CADASTRO DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<PropostaSituacaoMinterDinter> situacoes = new ArrayList<PropostaSituacaoMinterDinter>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			PropostaSituacaoMinterDinter sit = new PropostaSituacaoMinterDinter();
			
			sit.setId(((BigDecimal) obj[i++]).longValue());
			sit.setTipo(new TipoSituacaoProjeto(((BigDecimal) obj[i++]).longValue()));
			String desc = parseString(obj[i++]);
			if (ValidatorUtil.isNotEmpty(desc))
				sit.setDescricao(desc);
			else
				sit.setDescricao("-");
			sit.setDataCadastro((Date) obj[i++]);
			sit.getTipo().setNome((String) obj[i++]);
			sit.getTipo().setVisivel(parseBoolean(obj[i++]));
			sit.setPessoa(new PessoaFisica());
			sit.getPessoa().setNmPessoa((String) obj[i++]);
			
			situacoes.add(sit);
		}
		
		return situacoes;
		
	}

	/**
	 * Recupera a situação atual dos  projetos passados como parâmetro
	 * 
	*/
	public Map<PropostaMinterDinter, PropostaSituacaoMinterDinter> findSituacaoAtualByPropostas(List<Long> idsProjetos) {
		String sql = "SELECT propMinterDinter.ID_PROPOSTA_MINTER_DINTER, " +
					"		 propSituacao.ID_SITUACAO_PROP_MINTER_DINTER," +
					"		 tipoSituacao.id_prop_tp_situacao, " +
					"		 tipoSituacao.nm_prop_tp_situacao, " +
					"		 propSituacao.DH_CADASTRO," +
					"		 pessoa.ID_PESSOA," +
					"		 pessoa.NM_PESSOA  " +
					" FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER propMinterDinter " +
					"	JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER propSituacao ON propSituacao.ID_SITUACAO_PROP_MINTER_DINTER = propMinterDinter.ID_SITUACAO_PROP_MINTER_DINTER " +
					"	JOIN ppg_minter_dinter.prop_tp_situacao tipoSituacao ON  propSituacao.ID_PROP_TP_SITUACAO = tipoSituacao.ID_PROP_TP_SITUACAO " +
					"	JOIN CORPORATIVO.PESSOA_FISICA pessoaFisica ON pessoaFisica.ID_PESSOA_FISICA = propSituacao.ID_PESSOA_FISICA " +
					"	JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = pessoaFisica.ID_PESSOA_FISICA " +
					" WHERE "+SQLUtil.gerarStringIn("propMinterDinter.ID_PROPOSTA_MINTER_DINTER",idsProjetos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		Map<PropostaMinterDinter, PropostaSituacaoMinterDinter> resultado = new HashMap<PropostaMinterDinter, PropostaSituacaoMinterDinter>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			PropostaMinterDinter proposta = new PropostaMinterDinter(parseLong(obj[i++]));
			PropostaSituacaoMinterDinter situacao = new PropostaSituacaoMinterDinter();
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.setTipo(new TipoSituacaoProjeto(((BigDecimal)obj[i++]).longValue()));
			situacao.getTipo().setNome((String) obj[i++]);
			situacao.setDataCadastro((Date)obj[i++]);
			situacao.setPessoa(new PessoaFisica(parseLong(obj[i++])));
			situacao.getPessoa().setNmPessoa(parseString(obj[i++]));
		
			if (!resultado.containsKey(proposta))
				resultado.put(proposta, situacao);
			
		}
		return resultado;
	}
	
	public boolean existeSituacaoHistoricoProjeto(long idProjeto, long idTipoSituacao){
		
		String sql = "SELECT COUNT(sitAnterior.ID_SITUACAO_PROP_MINTER_DINTER)" +
				"	  FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sitAnterior " +
				"	  WHERE sitAnterior.ID_PROP_TP_SITUACAO = :tpSitucao" +
				"		AND sitAnterior.ID_PROPOSTA_MINTER_DINTER = :idProjeto";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpSitucao", idTipoSituacao);
		q.setParameter("idProjeto", idProjeto);
		
		return parseInteger(q.getSingleResult()) > 0;
		
	}
	
	public Map<PropostaMinterDinter, Boolean> existeSituacaoHistoricoProjeto(List<Long> idsProjeto, long idTipoSituacao){
		
		String sql = " SELECT prop.ID_PROPOSTA_MINTER_DINTER, sit.ID_SITUACAO_PROP_MINTER_DINTER " +
					 " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER prop " +
					 " LEFT JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sit ON sit.ID_PROPOSTA_MINTER_DINTER = prop.ID_PROPOSTA_MINTER_DINTER" +
					 " AND sit.ID_PROP_TP_SITUACAO = :tpSitucao " +
					 " WHERE "+SQLUtil.gerarStringIn("prop.ID_PROPOSTA_MINTER_DINTER", idsProjeto);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tpSitucao", idTipoSituacao);
		
		List<Object[]> lista = q.getResultList();
		Map<PropostaMinterDinter, Boolean> resultado = new HashMap<PropostaMinterDinter, Boolean>();
		
		for (Object[] obj : lista){
			resultado.put(new PropostaMinterDinter(parseLong(obj[0])), ValidatorUtil.isNotEmpty(obj[1]) ? true : false);
		}
		
		return resultado;
		
	}

	public DadosParaEmailPublicacaoPropostaMinteDinterDTO findDadosParaEmailPublicacaoPropostaMinterDinter(Integer numeroProposta, Integer anoProposta){
		String sql = " SELECT pmd.NR_PROP_MINTER_DINTER\n" +
				"     , pmd.AN_PROP_MINTER_DINTER\n" +
				"     , ce.DS_CALENDARIO\n" +
				"     , pessoaIesP.NM_PESSOA   as IESPROMOTORA\n" +
				"     , pessoaIesR.NM_PESSOA   as IESRECEPTORA\n" +
				"     , programa.NM_PROGRAMA\n" +
				"     , coordenador.NM_PESSOA  as COORDENADOR_PROMOTORA\n" +
				"     ,coordenador.DS_CORREIO_ELETRONICO as EMAIL_COORDENADOR_P\n" +
				"     , proReitor.NM_PESSOA    as PRO_REITOR_PROMOTORA\n" +
				"     ,proReitor.DS_CORREIO_ELETRONICO as EMAIL_PRO_REITOR_P\n" +
				"     , coordenadorR.NM_PESSOA as COORDENADOR_RECEPTORA\n" +
				"     ,coordenadorR.DS_CORREIO_ELETRONICO as EMAIL_COORDENADOR_R\n" +
				"     , proReitorR.NM_PESSOA   as PRO_REITOR_RECEPTORA\n" +
				"      ,proReitorR.DS_CORREIO_ELETRONICO as EMAIL_PRO_REITOR_R\n" +
				"     , tipoSituacao.NM_PROP_TP_SITUACAO\n" +
				"FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER pmd\n" +
				"         JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao\n" +
				"              ON situacao.ID_SITUACAO_PROP_MINTER_DINTER = pmd.ID_SITUACAO_PROP_MINTER_DINTER\n" +
				"         JOIN PPG_MINTER_DINTER.PROP_TP_SITUACAO tipoSituacao\n" +
				"              ON tipoSituacao.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO\n" +
				"         JOIN CORPORATIVO.INSTITUICAO_ENSINO iesPromotora ON iesPromotora.ID_INSTITUICAO_ENSINO = pmd.ID_IES_PROMOTORA\n" +
				"         JOIN CORPORATIVO.PESSOA pessoaIesP ON pessoaIesP.ID_PESSOA = iesPromotora.ID_INSTITUICAO_ENSINO\n" +
				"         LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesReceptora\n" +
				"                   ON iesReceptora.ID_INSTITUICAO_ENSINO = pmd.ID_IES_RECEPTORA\n" +
				"         LEFT JOIN CORPORATIVO.PESSOA pessoaIesR ON pessoaIesR.ID_PESSOA = iesReceptora.ID_INSTITUICAO_ENSINO\n" +
				"         join PPG_GESTAO.CALENDARIO_EVENTO CE on pmd.ID_CALENDARIO_EVENTO = CE.ID_CALENDARIO_EVENTO\n" +
				"         LEFT JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pIes ON pIes.ID_PROGRAMA = pmd.ID_PROGRAMA\n" +
				"         LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = pIes.ID_PROGRAMA\n" +
				"         JOIN (SELECT pessoa.NM_PESSOA,\n" +
				"                      identificador.DS_IDENTIFICADOR_REGISTRADO,\n" +
				"                      email.DS_CORREIO_ELETRONICO,\n" +
				"                      COALESCE(telefone.CD_AREA, '-')     as CD_AREA,\n" +
				"                      COALESCE(telefone.NR_TELEFONE, '-') as NR_TELEFONE,\n" +
				"                      coordenador.ID_PROPOSTA_MINTER_DINTER\n" +
				"               FROM PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordenador\n" +
				"                        JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = coordenador.ID_PESSOA\n" +
				"                        JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador\n" +
				"                             ON identificador.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                                 AND identificador.ID_TIPO_IDENTIFICADOR = 1\n" +
				"                        LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                   AND email.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                   AND email.ID_FINALIDADE_ENDERECO = 5\n" +
				"                        LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                   AND telefone.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                   AND telefone.ID_FINALIDADE_ENDERECO = 5\n" +
				"               WHERE coordenador.IN_COORDENADOR_PROMOTORA = 1\n" +
				"               ORDER BY email.ID_CORREIO_ELETRONICO, telefone.ID_TELEFONE) coordenador\n" +
				"              ON coordenador.ID_PROPOSTA_MINTER_DINTER = pmd.ID_PROPOSTA_MINTER_DINTER\n" +
				"         LEFT JOIN (SELECT COALESCE(pessoa.NM_PESSOA, COALESCE(pessoaPre.NM_PESSOA, '-'))                       as NM_PESSOA,\n" +
				"                           COALESCE(identificador.DS_IDENTIFICADOR_REGISTRADO,\n" +
				"                                    COALESCE(identificadorPre.DS_IDENTIFICADOR_REGISTRADO, '-'))                as DS_IDENTIFICADOR_REGISTRADO,\n" +
				"                           COALESCE(email.DS_CORREIO_ELETRONICO,\n" +
				"                                    COALESCE(emailPre.DS_CORREIO_ELETRONICO, '-'))                              as DS_CORREIO_ELETRONICO,\n" +
				"                           COALESCE(telefone.CD_AREA, COALESCE(telefonePre.CD_AREA, '-'))                       as CD_AREA,\n" +
				"                           COALESCE(telefone.NR_TELEFONE,\n" +
				"                                    COALESCE(telefonePre.NR_TELEFONE, '-'))                                     as NR_TELEFONE,\n" +
				"                           coordenador.ID_PROPOSTA_MINTER_DINTER\n" +
				"                    FROM PPG_MINTER_DINTER.COORDENADOR_MINTER_DINTER coordenador\n" +
				"                             LEFT JOIN CORPORATIVO.PESSOA pessoa ON pessoa.ID_PESSOA = coordenador.ID_PESSOA\n" +
				"                             LEFT JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador\n" +
				"                                       ON identificador.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                                           AND identificador.ID_TIPO_IDENTIFICADOR = 1\n" +
				"                             LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                        AND email.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                        AND email.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                        AND telefone.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                        AND telefone.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPre\n" +
				"                                       ON pessoaPre.ID_PESSOA = coordenador.ID_PESSOA_FISICA_PRE\n" +
				"                             LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO identificadorPre\n" +
				"                                       ON identificadorPre.ID_PESSOA = pessoaPre.ID_PESSOA\n" +
				"                                           AND identificadorPre.ID_TIPO_IDENTIFICADOR = 1\n" +
				"                             LEFT JOIN CORPORATIVO_PRE.CORREIO_ELETRONICO emailPre\n" +
				"                                       ON emailPre.ID_PESSOA = pessoaPre.ID_PESSOA\n" +
				"                                           AND emailPre.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                                           AND emailPre.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             LEFT JOIN CORPORATIVO_PRE.TELEFONE telefonePre\n" +
				"                                       ON telefonePre.ID_PESSOA = pessoaPre.ID_PESSOA\n" +
				"                                           AND telefonePre.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                                           AND telefonePre.ID_FINALIDADE_ENDERECO = 5\n" +
				"                    WHERE coordenador.IN_COORDENADOR_PROMOTORA = 0) coordenadorR\n" +
				"                   ON coordenadorR.ID_PROPOSTA_MINTER_DINTER = pmd.ID_PROPOSTA_MINTER_DINTER\n" +
				"         LEFT JOIN (SELECT pessoa.NM_PESSOA,\n" +
				"                           identificador.DS_IDENTIFICADOR_REGISTRADO,\n" +
				"                           email.DS_CORREIO_ELETRONICO,\n" +
				"                           COALESCE(telefone.CD_AREA, '-')     as CD_AREA,\n" +
				"                           COALESCE(telefone.NR_TELEFONE, '-') as NR_TELEFONE,\n" +
				"                           superPapel.ID_PESSOA\n" +
				"                    FROM CORPORATIVO.RELACIONAMENTO_PESSOA proReitor\n" +
				"                             JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO\n" +
				"                                  ON relO.ID_RELACIONAMENTO = proReitor.ID_RELACIONAMENTO\n" +
				"                             JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = proReitor.ID_SUB_PAPEL\n" +
				"                             JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                             JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador\n" +
				"                                  ON identificador.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                             LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                        AND email.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                        AND email.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                        AND telefone.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                        AND telefone.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             JOIN CORPORATIVO.PAPEL_PESSOA superPapel\n" +
				"                                  ON superPapel.ID_PAPEL_PESSOA = proReitor.ID_SUPER_PAPEL\n" +
				"                    WHERE (relO.DT_FIM_RELACIONAMENTO >= SYSDATE OR relO.DT_FIM_RELACIONAMENTO IS NULL)\n" +
				"                      AND subPapel.ID_TIPO_PAPEL = 45\n" +
				"                      AND superPapel.ID_TIPO_PAPEL = 4\n" +
				"                      AND proReitor.ID_TIPO_RELACIONAMENTO = 11\n" +
				"                      AND identificador.ID_TIPO_IDENTIFICADOR = 1\n" +
				"                    ORDER BY email.ID_CORREIO_ELETRONICO, telefone.ID_TELEFONE) proReitor\n" +
				"                   ON proReitor.ID_PESSOA = iesPromotora.ID_INSTITUICAO_ENSINO\n" +
				"         LEFT JOIN (SELECT COALESCE(pessoa.NM_PESSOA, '-')                          as NM_PESSOA,\n" +
				"                           COALESCE(identificador.DS_IDENTIFICADOR_REGISTRADO, '-') as DS_IDENTIFICADOR_REGISTRADO,\n" +
				"                           COALESCE(email.DS_CORREIO_ELETRONICO, '-')               as DS_CORREIO_ELETRONICO,\n" +
				"                           COALESCE(telefone.CD_AREA, '-')                          as CD_AREA,\n" +
				"                           COALESCE(telefone.NR_TELEFONE, '-')                      as NR_TELEFONE,\n" +
				"                           superPapel.ID_PESSOA\n" +
				"                    FROM CORPORATIVO.RELACIONAMENTO_PESSOA proReitor\n" +
				"                             JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO\n" +
				"                                  ON relO.ID_RELACIONAMENTO = proReitor.ID_RELACIONAMENTO\n" +
				"                             JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = proReitor.ID_SUB_PAPEL\n" +
				"                             JOIN CORPORATIVO.PESSOA pessoa ON subPapel.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                             JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO identificador\n" +
				"                                  ON identificador.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                             LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO email ON email.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                        AND email.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                        AND email.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             LEFT JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_PESSOA = pessoa.ID_PESSOA\n" +
				"                        AND telefone.IN_PRINCIPAL_FINALIDADE = 'S'\n" +
				"                        AND telefone.ID_FINALIDADE_ENDERECO = 5\n" +
				"                             JOIN CORPORATIVO.PAPEL_PESSOA superPapel\n" +
				"                                  ON superPapel.ID_PAPEL_PESSOA = proReitor.ID_SUPER_PAPEL\n" +
				"                    WHERE (relO.DT_FIM_RELACIONAMENTO >= SYSDATE OR relO.DT_FIM_RELACIONAMENTO IS NULL)\n" +
				"                      AND subPapel.ID_TIPO_PAPEL = 45\n" +
				"                      AND superPapel.ID_TIPO_PAPEL = 4\n" +
				"                      AND proReitor.ID_TIPO_RELACIONAMENTO = 11\n" +
				"                      AND identificador.ID_TIPO_IDENTIFICADOR = 1\n" +
				"                    ORDER BY email.ID_CORREIO_ELETRONICO, telefone.ID_TELEFONE) proReitorR\n" +
				"                   ON proReitorR.ID_PESSOA = iesReceptora.ID_INSTITUICAO_ENSINO\n" +
				"WHERE 1 = 1\n" +
				"  AND pmd.NR_PROP_MINTER_DINTER = :numeroProposta \n" +
				"  AND pmd.AN_PROP_MINTER_DINTER = :anoProposta \n";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("numeroProposta", numeroProposta);
		q.setParameter("anoProposta", anoProposta);

		@SuppressWarnings("unchecked")
		Object[] obj = (Object[]) q.getSingleResult();

		DadosParaEmailPublicacaoPropostaMinteDinterDTO dados = new DadosParaEmailPublicacaoPropostaMinteDinterDTO();

		int i = 0;
		dados.setAnoProposta(parseInteger(obj[i++]));
		dados.setNumeroProposta(parseInteger(obj[i++]));
		dados.setDescricaoCalendario(parseString(obj[i++]));
		dados.setIesPromotora(parseString(obj[i++]));
		dados.setIesReceptora(parseString(obj[i++]));
		dados.setNomePrograma(parseString(obj[i++]));
		dados.setCoordenadorPromotora(parseString(obj[i++]));
		dados.setEmailCoordenadorPromotora(parseString(obj[i++]));
		dados.setProReitorPromotora(parseString(obj[i++]));
		dados.setEmailProReitorPromotora(parseString(obj[i++]));
		dados.setCoordenadorReceptora(parseString(obj[i++]));
		dados.setEmailCoordenadorReceptora(parseString(obj[i++]));
		dados.setProReitorReceptora(parseString(obj[i++]));
		dados.setEmailProReitorReceptora(parseString(obj[i++]));
		dados.setSituacao(parseString(obj[i++]));

		return dados;


	}


	public List<PropostaSituacaoMinterDinter> findHistoricoWithDocumentoByProjetoAndTipos(long idProjeto, List<Long> tipos) {

		String sql = " SELECT situacao.ID_SITUACAO_PROP_MINTER_DINTER, " +
				"       situacao.ID_PROP_TP_SITUACAO, " +
				"       situacao.DS_PROP_SITUACAO, " +
				"       situacao.DH_CADASTRO, " +
				"       tipo.NM_PROP_TP_SITUACAO, " +
				"       tipo.IN_VISIVEL, " +
				"       pessoa.NM_PESSOA, " +
				"       situacao.ID_DOCUMENTO " +
				" FROM PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER situacao " +
				"         JOIN ppg_minter_dinter.prop_tp_situacao tipo " +
				"              ON tipo.ID_PROP_TP_SITUACAO = situacao.ID_PROP_TP_SITUACAO " +
				"         JOIN CORPORATIVO.PESSOA pessoa " +
				"              ON situacao.ID_PESSOA_FISICA = pessoa.ID_PESSOA " +
				" WHERE situacao.ID_PROPOSTA_MINTER_DINTER = :idProjeto ";
		if (!tipos.isEmpty()) sql +=  " AND " + SQLUtil.gerarStringIn("situacao.ID_PROP_TP_SITUACAO", tipos);
		sql += " ORDER BY situacao.DH_CADASTRO ";

		Query q = getEntityManager().createNativeQuery(sql);

		q.setParameter("idProjeto", idProjeto);

		List<PropostaSituacaoMinterDinter> situacoes = new ArrayList<PropostaSituacaoMinterDinter>();
		List<Object[]> lista = q.getResultList();

		for (Object[] obj : lista){
			int i = 0;
			PropostaSituacaoMinterDinter sit = new PropostaSituacaoMinterDinter();

			sit.setId(((BigDecimal) obj[i++]).longValue());
			sit.setTipo(new TipoSituacaoProjeto(((BigDecimal) obj[i++]).longValue()));
			String desc = parseString(obj[i++]);
			if (ValidatorUtil.isNotEmpty(desc))
				sit.setDescricao(desc);
			else
				sit.setDescricao("-");
			sit.setDataCadastro((Date) obj[i++]);
			sit.getTipo().setNome((String) obj[i++]);
			sit.getTipo().setVisivel(parseBoolean(obj[i++]));
			sit.setPessoa(new PessoaFisica());
			sit.getPessoa().setNmPessoa((String) obj[i++]);
			BigDecimal idDocumento = (BigDecimal) obj[i++];
			sit.setIdDocumento(idDocumento != null ? idDocumento.longValue() : null);

			situacoes.add(sit);
		}

		return situacoes;

	}
	
	
	/**
	 * Responsável por recuperar a data da situação quando uma proposta estiver em diligencia técnica
	 * 
	 * @param idProjeto
	 * @param idTipoSituacao
	 * @return
	 */
	public Date recuperaDhUltimaSituacao(long idProjeto, long idTipoSituacao) {
		String sql = " SELECT MAX(sit.DH_CADASTRO) " + " FROM PPG_MINTER_DINTER.PROPOSTA_MINTER_DINTER prop "
				+ " LEFT JOIN PPG_MINTER_DINTER.SITUACAO_PROP_MINTER_DINTER sit ON sit.ID_PROPOSTA_MINTER_DINTER = prop.ID_PROPOSTA_MINTER_DINTER "
				+ " AND sit.ID_PROP_TP_SITUACAO = :idTipoSituacao "
				+ " WHERE prop.ID_PROPOSTA_MINTER_DINTER = :idProjeto";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProjeto", idProjeto);
		q.setParameter("idTipoSituacao", idTipoSituacao);

		List<Date> lista = q.getResultList();
		Date dataCadastro = null;

		if (!lista.isEmpty()) {
			dataCadastro = lista.get(0);
		}

		return dataCadastro;
	}

}
