package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import javax.inject.Inject;
import javax.persistence.Query;

import br.gov.capes.arq.jsf.ControladorLimiteConsulta;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;


/**
 * DAO para Consulta Geral dos Participantes Externos
 * 
 * @author Jusabe
 *
 */	
public class ConsultaGeralParticiExternoDao extends ConsultaGeralDao {
	
	@Inject
	ParticipanteExternoDao participanteDao;
	
	/**
	 * Recupera os {@link ParticipanteProgramaIes} de acordo com a ies, programa e período
	 * @param idIes
	 * @param idPrograma
	 * @param tiposParticipacao
	 * @param dataInicial
	 * @param dataFinal
	 * @param nomeParticipante
	 * @param bolsaProdutividade
	 * @param limite
	 * @return
	 */
	public LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>> consultaGeral(Long idIes, Long idPrograma, 
			List<TipoParticipacao> tiposParticipacao, Date dataInicial, Date dataFinal, String nomeParticipante, String bolsaProdutividade, ControladorLimiteConsulta limite){
		
			String sql1 = 	" SELECT DISTINCT partProgIes.id_PARTICIPANTE_PPG_IES, " +
							" pessoa_participante.id_pessoa as id_pessoa_participante, pessoa_participante.nm_pessoa AS nm_participante, " +
							" ( " +
							"	SELECT MAX(sica_bolsa.categoria) " +
							" 	FROM sac_legado.sica_bolsa sica_bolsa " +
							" 	JOIN sac_legado.sica_dados_pessoais sica_dados_pessoais ON sica_dados_pessoais.IDENTIFICADOR = sica_bolsa.IDENTIFICADOR " +
							" 	JOIN corporativo.identificador_registrado ident ON ident.ds_identificador_registrado = sica_dados_pessoais.DOCUMENTO " +
							" 	WHERE UPPER(sica_bolsa.modalidade) = UPPER(:modalidade) " +
							"	AND ident.id_pessoa = pessoa_participante.id_pessoa " +
							" ) as bolsa_produtividade, " +
							" programa.id_programa, programa.cd_programa_ppg, programa.NM_PROGRAMA, " +
							" ies.id_instituicao_ensino, ies.sg_instituicao_ensino, pessoaIes.nm_pessoa as nm_ies ";
			
			String sql2 =   " FROM ppg_online.PARTICIPANTE_PPG_IES partProgIes " +
							
							//Instituição Ensino e Programa
							" JOIN ppg_gestao.programa_instituicao_ensino programaIes ON partProgIes.id_programa_instituicao_ensino = programaIes.id_programa_instituicao_ensino " + 
							" JOIN ppg_gestao.programa_ppg programa ON programaIes.id_programa = programa.id_programa " +
							" JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = programaIes.id_instituicao_ensino " +
							" JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ies.id_instituicao_ensino " +
							
							//Participante Externo
							" JOIN corporativo.relacionamento_pessoa relPessoa ON partProgIes.id_relacionamento = relPessoa.id_relacionamento " +
							" JOIN corporativo.relacionamento_ocorrencia rel_ocorrencia ON rel_ocorrencia.id_relacionamento = relPessoa.id_relacionamento " +
							" JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
							" JOIN corporativo.pessoa pessoa_participante ON papelPessoa.id_pessoa = pessoa_participante.id_pessoa " +
							
							//Tipo de Participacao
							" LEFT JOIN ppg_online.tp_participacao_participante tipoPartExt ON partProgIes.id_participante_ppg_ies = tipoPartExt.id_participante_ppg_ies ";
			
			if(isNotEmpty(bolsaProdutividade)){
				sql2 +=		" LEFT JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pessoa_participante.id_pessoa AND ir.id_tipo_identificador = :idTipoDocumentoCPF) " +
							" LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
							" LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador ";
			}
							
			sql2 += 		" WHERE rel_ocorrencia.dt_fim_relacionamento IS NULL ";
							
			if(isNotEmpty(idIes))
				sql2 += "AND pessoaIes.id_pessoa = :idIes ";
			
			if(isNotEmpty(nomeParticipante))
				sql2 += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa_participante.nm_pessoa", ":nomeParticipante") + " ";
			
			if(isNotEmpty(idPrograma))
				sql2 += "AND programa.id_programa = :idPrograma ";
			
			if (dataInicial != null){
				sql2 += " AND :dataInicial <= tipoPartExt.dh_inicio ";
			}
			
			if (dataFinal != null){
				sql2 += " AND tipoPartExt.dh_inicio <= :dataFinal ";
			}
			
			if(isNotEmpty(bolsaProdutividade)){
				sql2 += " AND UPPER(bolsa.categoria) = UPPER(:bolsaProdutividade) ";
			}
				
			if(isNotEmpty(tiposParticipacao)){
				sql2 += " AND " + SQLUtil.gerarStringInPersistDB("tipoPartExt.ID_TP_PARTICIPACAO", tiposParticipacao);
			}
			
			sql2 += " ORDER BY pessoaIes.nm_pessoa, programa.NM_PROGRAMA, pessoa_participante.nm_pessoa  ";
			
			Query q = getEntityManager().createNativeQuery(sql1 + sql2);
			q.setParameter("modalidade", SicaBolsa.MODALIDADE_PRODUTIVIDADE_PESQUISA);
			setParametrosConsultaGeral(idIes, idPrograma, dataInicial, dataFinal, nomeParticipante, bolsaProdutividade, q);
			
			if(limite != null){
				Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT partProgIes.id_PARTICIPANTE_PPG_IES) " + sql2);
				setParametrosConsultaGeral(idIes, idPrograma, dataInicial, dataFinal, nomeParticipante, bolsaProdutividade, count);

				Long quant = ((BigDecimal) count.getSingleResult()).longValue();
				limite.setQuantidadeTotalRegistro(quant.intValue());
				q.setMaxResults(limite.getLimiteMaximoConsulta());
			}
			
			LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>> mapa = new LinkedHashMap<InstituicaoEnsino, LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>>();
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			for(Object[] obj : lista){
				int j = 0;

				ParticipanteProgramaIes partIes = new ParticipanteProgramaIes();
				partIes.inicializaObjs();
				partIes.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
				
				partIes.setId(parseLong(obj[j++]));
				partIes.getPessoa().setId(parseLong(obj[j++]));
				partIes.getPessoa().setNmPessoa((String)obj[j++]);
				
				partIes.setSicaBolsaPessoa(new SicaBolsaPessoa());
				partIes.getSicaBolsaPessoa().setSicaBolsa(new SicaBolsa());
				partIes.getSicaBolsa().setCategoria((String)obj[j++]);

				partIes.getPrograma().setId(parseLong(obj[j++]));
				partIes.getPrograma().setCodigo((String)obj[j++]);
				partIes.getPrograma().setNome((String)obj[j++]);
				
				partIes.getInstituicaoEnsino().setId(parseLong(obj[j++]));
				partIes.getInstituicaoEnsino().setSgInstituicaoEnsino((String)obj[j++]);
				partIes.getInstituicaoEnsino().setNmPessoa((String)obj[j++]);
				
				if(!mapa.containsKey(partIes.getInstituicaoEnsino())){
					mapa.put(partIes.getInstituicaoEnsino(), new LinkedHashMap<Programa, ArrayList<ParticipanteProgramaIes>>());
				}
				
				if(!mapa.get(partIes.getInstituicaoEnsino()).containsKey(partIes.getPrograma())){
					mapa.get(partIes.getInstituicaoEnsino()).put(partIes.getPrograma(), new ArrayList<ParticipanteProgramaIes>());
				}
			
				mapa.get(partIes.getInstituicaoEnsino()).get(partIes.getPrograma()).add(partIes);
			}
			
			return mapa;
	}

	/**
	 * Preenche os parametros da consulta geral
	 * @param idIes
	 * @param idPrograma
	 * @param dataInicial
	 * @param dataFinal
	 * @param nomeParticipante
	 * @param bolsaProdutividade
	 * @param q
	 */
	private void setParametrosConsultaGeral(Long idIes, Long idPrograma, Date dataInicial, Date dataFinal, String nomeParticipante, String bolsaProdutividade, Query q) {
		
		if(isNotEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(isNotEmpty(nomeParticipante))
			q.setParameter("nomeParticipante", "%"+nomeParticipante.toUpperCase()+"%");
		
		if(isNotEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);
		
		if (dataInicial != null) {
			q.setParameter("dataInicial", dataInicial);
		}
		
		if (dataFinal != null) {
			q.setParameter("dataFinal", dataFinal);
		}
		
		if(isNotEmpty(bolsaProdutividade)){
			q.setParameter("idTipoDocumentoCPF", TipoIdentificadorRegistrado.CPF);
			q.setParameter("bolsaProdutividade", bolsaProdutividade);
		}
	}

}
