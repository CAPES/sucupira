package br.gov.capes.corporativo.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;

/**
 * Classe Dao que centraliza as consultas referentes a Coordenacao de Área
 * 
 * @author Thiago Adelino
 *
 */
public class CoordenacaoAreaDao extends GenericDao {
	
	/**
	 * Método que retorna a {@link CoordenacaoArea} o atual da Area de Avaliação
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public CoordenacaoArea findCoordenacaoAreaMaisRecente(long idAreaAvaliacao) {
		String hql = "from CoordenacaoArea where areaAvaliacao.id = :idAreaAvaliacao and (dtFimCoordenacao IS NULL  OR dtFimCoordenacao > :dataAtual) ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("dataAtual", new Date());
		q.setMaxResults(1);
		List<CoordenacaoArea> resultados = q.getResultList(); 
		if(!ValidatorUtil.isEmpty(resultados))
			return resultados.get(0);
		return null;
	}
	
	/**
	 * Recupera o nome do coordenador de uma determinada área de avaliação
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public String findNomeByArea(long idAreaAvaliacao){
		try {
			String hql = "SELECT relacionamentoPessoa.subPapel.pessoa.nmPessoa " +
					"FROM CoordenacaoArea " +
					"WHERE (dtFimCoordenacao IS NULL OR dtFimCoordenacao > :hoje) " +
					"AND tpCoordenacaoArea = :tipoCoordenacao " +
					"AND areaAvaliacao.id = :idAreaAvaliacao";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("hoje", new Date());
			q.setParameter("tipoCoordenacao", CoordenacaoArea.TIPO_COORDENADOR);
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			String nomeCoordenador = (String)q.getSingleResult();
			
			return nomeCoordenador;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Método que informa se um Coordenador está vigente baseado no id da área
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public boolean possuiCoordenadorVigente (long idAreaAvaliacao){
		String sql = "SELECT coordenacaoarea.dt_inicio_coordenacao, coordenacaoarea.dt_fim_coordenacao " + 
					" FROM CORPORATIVO.coordenacao_area coordenacaoArea " +
					" WHERE coordenacaoarea.id_area_avaliacao = :idAreaAvaliacao" +
					" ORDER BY coordenacaoarea.dt_fim_coordenacao";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		if (lista.isEmpty())
			return true;
		
		int tamanho = lista.size() - 1;
		
		Date dateFimVigencia = ((Date) lista.get(tamanho)[1]);
		
		if(dateFimVigencia == null)
			return false;
		
		Date dataAtual = CalendarUtil.descartarHoras(new Date());
			if(dateFimVigencia.after(dataAtual))
				return false;
			
		return true;	
	}
	
	/**
	 * Recupera os {@link CoordenacaoArea} baseado no nome do coordenador, no nome da Área 
	 * de Avaliação e no id da Instituição de Ensino
	 * 
	 * @param nomePessoaCoordenador
	 * @param nomeAreaAvaliacao
	 * @param idIes
	 * @param paginacao
	 * @return
	 */
	public List<CoordenacaoArea> findCoordenadoresArea (String nomePessoaCoordenador, String nomeAreaAvaliacao, long idIes, PaginacaoListagem paginacao){
		String select = " SELECT DISTINCT c.id_area_avaliacao, c.nm_area_avaliacao, c.ds_email_area_avaliacao, " +
			    " profissional.id_pessoa AS profissional_idPessoa," +
			    " profissional.nm_pessoa AS profissional_nmPessoa, " +
			    " coordenador.id_pessoa AS coordenador_idPessoa, " +
			    " coordenador.nm_pessoa AS coordenador_nmPessoa, " +
			    " adjunto.id_pessoa AS adjunto_idPessoa, " +
			    " adjunto.nm_pessoa AS adjunto_nmPessoa, " +
			    " pessoaIes.id_pessoa AS pessoaIes_idPessoa," +
			    " pessoaIes.nm_pessoa AS pessoaIes_nmPessoa, " + 
			    " ies.sg_instituicao_ensino AS ies_sgIes, " +
			    " iesAdj.sg_instituicao_ensino AS iesAdj_sgIes, " +
			    " ppCoordenador.id_papel_pessoa AS ppCoordenador_idPP," +
			    " ppCoordenador.id_pessoa AS ppCoordenador_idP, " +
			    " ppIes.id_papel_pessoa AS ppIes_idPP, " +
			    " relacionamento.id_relacionamento ";
		    
		String sql = " FROM corporativo.area_avaliacao c " +
			  " JOIN corporativo.pessoa coordenador ON coordenador.id_pessoa = c.id_pessoa_coordenador " +  
			  " LEFT JOIN corporativo.pessoa adjunto ON adjunto.id_pessoa = c.id_pessoa_adjunto " +
			  " LEFT JOIN corporativo.pessoa profissional ON profissional.id_pessoa = c.id_pessoa_adjunto_profis " +
			  " JOIN corporativo.papel_pessoa ppCoordenador ON ppCoordenador.id_pessoa = " +
			  " c.id_pessoa_coordenador AND ppCoordenador.id_tipo_papel = " + TipoPapelPessoa.CONSULTOR + 
			  
			  " JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.id_sub_papel = " +
			  " ppCoordenador.id_papel_pessoa AND relacionamento.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.CONSULTORIA +
			  
			  " JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON " +
			  " (relacionamento.id_relacionamento = relOcorrencia.id_relacionamento AND relOcorrencia.dt_fim_relacionamento IS NULL) " +
			  
			  " LEFT JOIN corporativo.papel_pessoa ppIes ON ppIes.id_papel_pessoa = relacionamento.id_super_papel " +
			  " LEFT JOIN corporativo.pessoa pessoaIes ON pessoaIes.id_pessoa = ppIes.id_pessoa " +
			  " LEFT JOIN CORPORATIVO.instituicao_ensino ies ON ies.ID_INSTITUICAO_ENSINO = pessoaIes.id_pessoa " +
	
			  " LEFT JOIN corporativo.pessoa pessoaAdj ON pessoaAdj.id_pessoa = c.id_pessoa_adjunto " +
			  " LEFT JOIN CORPORATIVO.papel_pessoa ppAdj ON ppAdj.id_pessoa = pessoaAdj.id_pessoa AND ppAdj.id_tipo_papel = " + TipoPapelPessoa.CONSULTOR +
			  " LEFT JOIN CORPORATIVO.relacionamento_pessoa relPessoaAdj ON relpessoaAdj.id_sub_papel = " +
			  " ppAdj.id_papel_pessoa AND relpessoaAdj.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.CONSULTORIA +
			  " LEFT JOIN CORPORATIVO.papel_pessoa ppIesAdj ON ppIesAdj.id_papel_pessoa = relpessoaAdj.id_super_papel " +
			  " LEFT JOIN corporativo.pessoa pessoaIesAdj ON pessoaIesAdj.id_pessoa = ppIesAdj.id_pessoa" +
			  " LEFT JOIN CORPORATIVO.instituicao_ensino iesAdj ON iesAdj.ID_INSTITUICAO_ENSINO = pessoaIesAdj.id_pessoa " +
			  
			  " LEFT JOIN corporativo.coordenacao_area coordenacao ON coordenacao.id_area_avaliacao = c.id_area_avaliacao " +

			  " WHERE c.id_area_avaliacao < 99 ";
		
		if(!ValidatorUtil.isEmpty(nomePessoaCoordenador)){
			sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("coordenador.nm_Pessoa", "'%' || :nomePessoaCoordenador || '%'") + 
						" OR " + SQLUtil.gerarLikeSemAcentos("adjunto.nm_Pessoa", "'%' || :nomePessoaCoordenador || '%'") + ") ";
		}
		
		if(!ValidatorUtil.isEmpty(nomeAreaAvaliacao)){
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("c.nm_area_avaliacao", "'%' || :nomeAreaAvaliacao || '%'");
		}
		
		if(!ValidatorUtil.isEmpty(idIes)){
			sql += (" AND pessoaIes.id_pessoa = :idIes ");
		}
		
		sql += " ORDER BY c.nm_area_avaliacao ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		
		if(!ValidatorUtil.isEmpty(nomePessoaCoordenador))
			q.setParameter("nomePessoaCoordenador", nomePessoaCoordenador);
		if(!ValidatorUtil.isEmpty(nomeAreaAvaliacao))
			q.setParameter("nomeAreaAvaliacao", nomeAreaAvaliacao);
		if(!ValidatorUtil.isEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT c.id_area_avaliacao) " + sql);
			
			if(!ValidatorUtil.isEmpty(nomePessoaCoordenador))
				count.setParameter("nomePessoaCoordenador", nomePessoaCoordenador);
			if(!ValidatorUtil.isEmpty(nomeAreaAvaliacao))
				count.setParameter("nomeAreaAvaliacao", nomeAreaAvaliacao);
			if(!ValidatorUtil.isEmpty(idIes))
				count.setParameter("idIes", idIes);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<CoordenacaoArea>  ca= new ArrayList<CoordenacaoArea>();
		for(Object[] obj : lista){
			int i = 0;
			
			PessoaFisica profissional = new PessoaFisica();
			PessoaFisica coordenador = new PessoaFisica();
			PessoaFisica adjunto = new PessoaFisica();
			PessoaFisica ies = new PessoaFisica();
			boolean existe = false;
			AreaAvaliacao areaAvaliacao = new AreaAvaliacao();
			
			BigDecimal idAreaAvaliacao = (BigDecimal)obj[i++];
			String nomeAreaAva = (String) obj[i++];
			String nomeEmailArea = (String) obj[i++];
			BigDecimal idAdjuntoProf = (BigDecimal)obj[i++];
			String nomeAdjutoProf = (String) obj[i++];
			BigDecimal idCoordenador = (BigDecimal)obj[i++];
			String nomeCoord= (String) obj[i++];
			BigDecimal idAdjunto = (BigDecimal)obj[i++];
			String nomeAdjuto = (String) obj[i++];
			BigDecimal idIesCoord = (BigDecimal)obj[i++];
			String nomeIesCoord = (String) obj[i++];
			String siglaIesCoord = (String) obj[i++];
			String siglaIesAdj = (String) obj[i++];
			BigDecimal idPapelPessoaCoord = (BigDecimal)obj[i++];
			long idPessoaCoord = parseLong(obj[i++]);
			BigDecimal idPapelPessoaIes = (BigDecimal)obj[i++];
			BigDecimal idRelacionamento = (BigDecimal)obj[i++];

			if(idAreaAvaliacao != null)
				areaAvaliacao.setId(idAreaAvaliacao.longValue());
			
			for(CoordenacaoArea caAux: ca){
				if(caAux.getAreaAvaliacao().getId() == areaAvaliacao.getId())
					existe = true;
			}

			if(!existe){
				areaAvaliacao.setNome(nomeAreaAva);
				areaAvaliacao.setEmail(nomeEmailArea);
				
				if(idAdjuntoProf != null)
					profissional.setId(idAdjuntoProf.longValue());
				profissional.setNmPessoa(nomeAdjutoProf);
				
				if(idCoordenador != null)
					coordenador.setId(idCoordenador.longValue());
				coordenador.setNmPessoa(nomeCoord);
				
				if(idAdjunto != null)
					adjunto.setId(idAdjunto.longValue());
				adjunto.setNmPessoa(nomeAdjuto);
				
				if(idIesCoord!=null)
					ies.setId(idIesCoord.longValue());
				ies.setNmPessoa(nomeIesCoord + "(" + siglaIesCoord+ ")");
				
				coordenador.setNmPessoa(coordenador.getNmPessoa() + " (" + siglaIesCoord + ")");
				
				if(siglaIesAdj != null)
					adjunto.setNmPessoa(adjunto.getNmPessoa() + " (" + siglaIesAdj + ")");
				
				areaAvaliacao.setAdjunto(adjunto);
				areaAvaliacao.setAdjuntoProfissional(profissional);
				areaAvaliacao.setCoordenador(coordenador);
				
				PapelPessoa ppCoordenador = new PapelPessoa();
				PapelPessoa ppIes = new PapelPessoa();
				
				if(idPapelPessoaCoord != null)
					ppCoordenador.setId(idPapelPessoaCoord.longValue());
				ppCoordenador.setPessoa(coordenador);
				
				if(idPessoaCoord > 0) {
					ppCoordenador.setPessoa(new Pessoa() {});;
					ppCoordenador.getPessoa().setId(idPessoaCoord);
				}
				
				if(idPapelPessoaIes != null)
					ppIes.setId(idPapelPessoaIes.longValue());
				ppIes.setPessoa(ies);
				
				RelacionamentoPessoa relPessoa = new RelacionamentoPessoa();
				if(idRelacionamento != null)
					relPessoa.setId(idRelacionamento.longValue());
				relPessoa.setSubPapel(ppCoordenador);
				relPessoa.setSuperPapel(ppIes);
				
				CoordenacaoArea coordenacaoArea = new CoordenacaoArea();
				coordenacaoArea.setAreaAvaliacao(areaAvaliacao);
				coordenacaoArea.setRelacionamentoPessoa(relPessoa);
				
				ca.add(coordenacaoArea);
			}
		}
		
		return ca;
	}
	
	/**
	 * Método responsável pela consulta de área de avaliação associado ao {@link CoordenacaoArea}
	 * 
	 * @param nomePessoaCoordenador
	 * @param nomeAreaAvaliacao
	 * @param paginacao
	 * @return
	 */
	public List<AreaAvaliacao> findAreaAvaliacaoByPessoaArea(String nomePessoa, Long idAreaAvaliacao, Long idIes, PaginacaoListagem paginacao) {
		
		boolean wherePessoa = ValidatorUtil.isNotEmpty(nomePessoa);
		boolean whereArea = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
		
		String select = "SELECT DISTINCT area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO, area.DS_EMAIL_AREA_AVALIACAO," +
				" 			 coord.ID_PESSOA as idCoord, coord.NM_PESSOA as nmCoord, " +
				"			 pessoaIesCoord.ID_PESSOA as idIesCoord, pessoaIesCoord.NM_PESSOA as nmIesCoord, " +
				"			 iesCoord.SG_INSTITUICAO_ENSINO as sgIesCoord," +
				"			 adjunto.idAdjunto, adjunto.nmAdjunto, adjunto.idIesAdjunto, adjunto.nmIesAdjunto, adjunto.sgIesAdjunto," +
				"			 adjuntoProf.idAdjuntoP, adjuntoProf.nmAdjuntoP, adjuntoProf.idIesAdjuntoP, adjuntoProf.nmIesAdjuntoP, adjuntoProf.sgIesAdjuntoP ";
		String from = "	  FROM CORPORATIVO.AREA_AVALIACAO area ";
		// Dados do coordenador
		from += "	JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = area.ID_PESSOA_COORDENADOR " +
				"	JOIN CORPORATIVO.PAPEL_PESSOA papelCoord ON (   papelCoord.ID_PESSOA = coord.ID_PESSOA   " +
				"		AND papelCoord.ID_TIPO_PAPEL = :papelConsultor )" +
				"	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relCoord ON (   relCoord.ID_SUB_PAPEL = papelCoord.ID_PAPEL_PESSOA   " +
				"		AND relCoord.ID_TIPO_RELACIONAMENTO = :relConsultoria)" +
				"	JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOCoord ON(   relOCoord.ID_RELACIONAMENTO = relCoord.ID_RELACIONAMENTO   " +
				"		AND relOCoord.DT_FIM_RELACIONAMENTO IS NULL   " +
				"		AND relOCoord.ID_RELACIONAMENTO_OCORRENCIA = (SELECT MAX(relO.ID_RELACIONAMENTO_OCORRENCIA) " +
				"													  FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO" +
				"														JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON (rel.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO " +
				"															AND rel.ID_TIPO_RELACIONAMENTO = :relConsultoria) " +
				"														JOIN CORPORATIVO.PAPEL_PESSOA subP ON (subP.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"															AND subP.ID_TIPO_PAPEL = :papelConsultor)" +
				"													  WHERE relO.DT_FIM_RELACIONAMENTO IS NULL " +
				"														AND subP.ID_PESSOA = coord.ID_PESSOA))" +
				"	JOIN CORPORATIVO.PAPEL_PESSOA papelIesCoord ON(   papelIesCoord.ID_PAPEL_PESSOA = relCoord.ID_SUPER_PAPEL   " +
				"		AND papelIesCoord.ID_TIPO_PAPEL = :papelReferenciaIes)" +
				"	JOIN CORPORATIVO.PESSOA pessoaIesCoord ON(   pessoaIesCoord.ID_PESSOA = papelIesCoord.ID_PESSOA   " +
				"		AND pessoaIesCoord.TP_PESSOA = :tipoIes)" +
				"	JOIN CORPORATIVO.INSTITUICAO_ENSINO iesCoord ON iesCoord.ID_INSTITUICAO_ENSINO = pessoaIesCoord.ID_PESSOA";
		
		// Dados do Adjunto
		from += "	LEFT JOIN ( SELECT   areaAdj.ID_AREA_AVALIACAO AS idAreaAdj,   " +
				"						 adj.ID_PESSOA as idAdjunto,   " +
				"						 adj.NM_PESSOA as nmAdjunto,   " +
				"						 pessoaIesAdj.ID_PESSOA as idIesAdjunto,   " +
				"						 pessoaIesAdj.NM_PESSOA as nmIesAdjunto," +
				"						 iesAdj.SG_INSTITUICAO_ENSINO as sgIesAdjunto " +
				"				FROM CORPORATIVO.AREA_AVALIACAO areaAdj " +
				"					JOIN CORPORATIVO.PESSOA adj ON  (adj.ID_PESSOA = areaAdj.ID_PESSOA_ADJUNTO " +
				"						AND adj.TP_PESSOA = :tipoFisica )" +
				"					JOIN CORPORATIVO.PAPEL_PESSOA papelAdj ON   ( papelAdj.ID_PESSOA = adj.ID_PESSOA " +
				"						AND papelAdj.ID_TIPO_PAPEL = :papelConsultor )" +
				"					JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relAdj ON  (relAdj.ID_SUB_PAPEL = papelAdj.ID_PAPEL_PESSOA " +
				"						AND relAdj.ID_TIPO_RELACIONAMENTO = :relConsultoria)" +
				"					JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOAdj ON  (relOAdj.ID_RELACIONAMENTO = relAdj.ID_RELACIONAMENTO  " +
				"						AND relOAdj.DT_FIM_RELACIONAMENTO IS NULL " +
				"						AND relOAdj.ID_RELACIONAMENTO_OCORRENCIA = (SELECT MAX(relO.ID_RELACIONAMENTO_OCORRENCIA) " +
				"																	FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO " +
				"																		JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON (rel.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO " +
				"																			AND rel.ID_TIPO_RELACIONAMENTO = :relConsultoria)" +
				"																		JOIN CORPORATIVO.PAPEL_PESSOA subP ON (subP.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"																			AND subP.ID_TIPO_PAPEL = :papelConsultor) " +
				"																	WHERE relO.DT_FIM_RELACIONAMENTO IS NULL " +
				"																		AND subP.ID_PESSOA = adj.ID_PESSOA))" +
				"					JOIN CORPORATIVO.PAPEL_PESSOA papelIesAdj ON   ( papelIesAdj.ID_PAPEL_PESSOA = relAdj.ID_SUPER_PAPEL " +
				"						AND papelIesAdj.ID_TIPO_PAPEL = :papelReferenciaIes ) " +
				"					JOIN CORPORATIVO.PESSOA pessoaIesAdj ON   ( pessoaIesAdj.ID_PESSOA = papelIesAdj.ID_PESSOA " +
				"						AND pessoaIesAdj.TP_PESSOA = :tipoIes ) " +
				"					JOIN CORPORATIVO.INSTITUICAO_ENSINO iesAdj ON iesAdj.ID_INSTITUICAO_ENSINO = pessoaIesAdj.ID_PESSOA ) " +
				"	adjunto ON adjunto.idAreaAdj = area.ID_AREA_AVALIACAO";
		// Dados do Adjunto Profissional
		from += "	LEFT JOIN (SELECT   areaAdjP.ID_AREA_AVALIACAO as idAreaAdjP," +
				"					    adjuntoP.ID_PESSOA as idAdjuntoP," +
				"					    adjuntoP.NM_PESSOA as nmAdjuntoP," +
				"					    pessoaIesAdjuntoP.ID_PESSOA as idIesAdjuntoP," +
				"					    pessoaIesAdjuntoP.NM_PESSOA as nmIesAdjuntoP," +
				"					    iesAdjuntoP.SG_INSTITUICAO_ENSINO as sgIesAdjuntoP" +
				"			   FROM CORPORATIVO.AREA_AVALIACAO areaAdjP" +
				"					JOIN CORPORATIVO.PESSOA adjuntoP ON   ( adjuntoP.ID_PESSOA = areaAdjP.ID_PESSOA_ADJUNTO_PROFIS " +
				"						AND adjuntoP.TP_PESSOA = :tipoFisica )" +
				"				    JOIN CORPORATIVO.PAPEL_PESSOA papelAdjuntoP ON   ( papelAdjuntoP.ID_PESSOA = adjuntoP.ID_PESSOA " +
				"						AND papelAdjuntoP.ID_TIPO_PAPEL = :papelConsultor )" +
				"				    JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relAdjuntoP ON   (relAdjuntoP.ID_SUB_PAPEL = papelAdjuntoP.ID_PAPEL_PESSOA " +
				"						AND relAdjuntoP.ID_TIPO_RELACIONAMENTO = :relConsultoria )" +
				"					JOIN CORPORATIVO.RELACIONAMENTO_OCORRENCIA relOAdjuntoP ON  (relOAdjuntoP.ID_RELACIONAMENTO = relAdjuntoP.ID_RELACIONAMENTO " +
				"						AND relOAdjuntoP.DT_FIM_RELACIONAMENTO IS NULL " +
				"						AND relOAdjuntoP.ID_RELACIONAMENTO_OCORRENCIA = (SELECT MAX(relO.ID_RELACIONAMENTO_OCORRENCIA) " +
				"																		 FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA relO " +
				"																			JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON (rel.ID_RELACIONAMENTO = relO.ID_RELACIONAMENTO " +
				"																				AND rel.ID_TIPO_RELACIONAMENTO = :relConsultoria)" +
				"																			JOIN CORPORATIVO.PAPEL_PESSOA subP ON (subP.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
				"																				AND subP.ID_TIPO_PAPEL = :papelConsultor)" +
				"																		 WHERE relO.DT_FIM_RELACIONAMENTO IS NULL " +
				"																			AND subP.ID_PESSOA = adjuntoP.ID_PESSOA))" +
				"					 JOIN CORPORATIVO.PAPEL_PESSOA papelIesAdjuntoP ON  ( papelIesAdjuntoP.ID_PAPEL_PESSOA = relAdjuntoP.ID_SUPER_PAPEL " +
				"						AND papelIesAdjuntoP.ID_TIPO_PAPEL = :papelReferenciaIes )" +
				"					 JOIN CORPORATIVO.PESSOA pessoaIesAdjuntoP ON ( pessoaIesAdjuntoP.ID_PESSOA = papelIesAdjuntoP.ID_PESSOA" +
				"						AND pessoaIesAdjuntoP.TP_PESSOA = :tipoIes)" +
				"					 JOIN CORPORATIVO.INSTITUICAO_ENSINO iesAdjuntoP ON iesAdjuntoP.ID_INSTITUICAO_ENSINO = pessoaIesAdjuntoP.ID_PESSOA ) " +
				"	adjuntoProf ON adjuntoProf.idAreaAdjP = area.ID_AREA_AVALIACAO " +
				"	WHERE 1 = 1 ";
		
		if (whereArea)
			from += "	AND area.ID_AREA_AVALIACAO = :areaAvaliacao ";
		else
			from += "	AND area.ID_AREA_AVALIACAO < :areaLimite ";
		
		if (wherePessoa)
			from += "	AND (" + SQLUtil.gerarLikeSemAcentos("coord.NM_PESSOA", "'%' || :nomePessoa || '%'") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("adjunto.nmAdjunto", "'%' || :nomePessoa || '%'") +
					"		OR " + SQLUtil.gerarLikeSemAcentos("adjuntoProf.nmAdjuntoP", "'%' || :nomePessoa || '%'") + ")";
		
		if (whereIes)
			from += "	AND (pessoaIesCoord.ID_PESSOA = :idIes " +
					"		OR adjunto.idIesAdjunto = :idIes" +
					"		OR adjuntoProf.idIesAdjuntoP = :idIes) ";
		
		from += "	ORDER BY area.NM_AREA_AVALIACAO ASC ";
		
		Query q = getEntityManager().createNativeQuery(select+from);
		
		q.setParameter("tipoIes", Pessoa.TIPO_IES);
		q.setParameter("tipoFisica", Pessoa.TIPO_FISICA);
		q.setParameter("papelConsultor", TipoPapelPessoa.CONSULTOR);
		q.setParameter("relConsultoria", TipoRelacionamentoPessoa.CONSULTORIA);
		q.setParameter("papelReferenciaIes", TipoPapelPessoa.REFERENCIA_CONSULTOR);
		
		if (whereArea)
			q.setParameter("areaAvaliacao", idAreaAvaliacao);
		else
			q.setParameter("areaLimite", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
		
		if (wherePessoa)
			q.setParameter("nomePessoa", nomePessoa.toUpperCase());
		
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if (paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT area.ID_AREA_AVALIACAO) "+from);
			count.setParameter("tipoIes", Pessoa.TIPO_IES);
			count.setParameter("tipoFisica", Pessoa.TIPO_FISICA);
			count.setParameter("papelConsultor", TipoPapelPessoa.CONSULTOR);
			count.setParameter("relConsultoria", TipoRelacionamentoPessoa.CONSULTORIA);
			count.setParameter("papelReferenciaIes", TipoPapelPessoa.REFERENCIA_CONSULTOR);
			
			if (whereArea)
				count.setParameter("areaAvaliacao", idAreaAvaliacao);
			else
				count.setParameter("areaLimite", AreaAvaliacao.ID_MAXIMO_AREA_CONHECIMENTO);
			
			if (wherePessoa)
				count.setParameter("nomePessoa", nomePessoa.toUpperCase());
			
			if (whereIes)
				count.setParameter("idIes", idIes);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		List<Object[]> objetos = q.getResultList();
		List<AreaAvaliacao> coordenadores = new ArrayList<AreaAvaliacao>();
		
		for (Object[] obj : objetos){
			
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			area.setEmail(parseString(obj[i++]));
			area.setCoordenador(new PessoaFisica(parseLong(obj[i++])));
			area.getCoordenador().setNmPessoa(parseString(obj[i++]));
			
			InstituicaoEnsino iesCoord = new InstituicaoEnsino(parseLong(obj[i++]));
			iesCoord.setNmPessoa(parseString(obj[i++]));
			iesCoord.setSgInstituicaoEnsino(parseString(obj[i++]));
			
			CoordenacaoArea coord = new CoordenacaoArea();
			coord.setRelacionamentoPessoa(new RelacionamentoPessoa());
			coord.getRelacionamentoPessoa().inicializarDados();
			coord.getRelacionamentoPessoa().getSuperPapel().setPessoa(iesCoord);
			area.setCoordenadorArea(coord);
			
			Object idAdjunto = obj[i++];
			if (ValidatorUtil.isNotEmpty(idAdjunto)){
				area.setAdjunto(new PessoaFisica(parseLong(idAdjunto)));
				area.getAdjunto().setNmPessoa(parseString(obj[i++]));
				
				InstituicaoEnsino iesAdj = new InstituicaoEnsino(parseLong(obj[i++]));
				iesAdj.setNmPessoa(parseString(obj[i++]));
				iesAdj.setSgInstituicaoEnsino(parseString(obj[i++]));
				
				CoordenacaoArea adjunto = new CoordenacaoArea();
				adjunto.setRelacionamentoPessoa(new RelacionamentoPessoa());
				adjunto.getRelacionamentoPessoa().inicializarDados();
				adjunto.getRelacionamentoPessoa().getSuperPapel().setPessoa(iesAdj);
				area.setCoordenadorAdjunto(adjunto);
			} else 
				i += 4;
			
			Object idAdjuntoP = obj[i++];
			if (ValidatorUtil.isNotEmpty(idAdjuntoP)){
				area.setAdjuntoProfissional(new PessoaFisica(parseLong(idAdjuntoP)));
				area.getAdjuntoProfissional().setNmPessoa(parseString(obj[i++]));
				
				InstituicaoEnsino iesAdjP = new InstituicaoEnsino(parseLong(obj[i++]));
				iesAdjP.setNmPessoa(parseString(obj[i++]));
				iesAdjP.setSgInstituicaoEnsino(parseString(obj[i++]));
				
				CoordenacaoArea adjuntoP = new CoordenacaoArea();
				adjuntoP.setRelacionamentoPessoa(new RelacionamentoPessoa());
				adjuntoP.getRelacionamentoPessoa().inicializarDados();
				adjuntoP.getRelacionamentoPessoa().getSuperPapel().setPessoa(iesAdjP);
				area.setCoordenadorAdjuntoProfissional(adjuntoP);
			}
			
			if (!coordenadores.contains(area))
				coordenadores.add(area);
			
		}
	
		return coordenadores;
	}
	
	public PessoaFisica findPessoaCoordenadorAreaByAreaAvaliacao(Long idArea){
		try {
			String sql = "SELECT coord.ID_PESSOA as idCoord, coord.NM_PESSOA as nmCoord " +
					"	  FROM CORPORATIVO.AREA_AVALIACAO area " +
					"		JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = area.ID_PESSOA_COORDENADOR " +
					"	  WHERE area.ID_AREA_AVALIACAO = :idArea";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idArea", idArea);
			q.setMaxResults(1);
			
			Object[] obj = (Object[]) q.getSingleResult();
			
			PessoaFisica coord = new PessoaFisica(parseLong(obj[0]));
			coord.setNmPessoa(parseString(obj[1]));
			
			return coord;
		} catch(NoResultException nre){
			return null;
		}
	}
	
	/**
	 * Método que retorna a {@link CoordenacaoArea} dada um identificador de {@link AreaAvaliacao}, 
	 * tipo de coordenação e datas de início e fim.
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public CoordenacaoArea findByAreaAvaliacaoTipoPeriodo(long idAreaAvaliacao, char tipo, Date dataInicio, Date dataFim) {
		String hql = " SELECT c FROM CoordenacaoArea c" +
					 " WHERE c.areaAvaliacao.id = :idAreaAvaliacao " +
					 "	AND c.tpCoordenacaoArea = :tipo " +
					 "	AND :dataInicio >= TRUNC(c.dtInicioCoordenacao) " +
					 "	AND (c.dtFimCoordenacao IS NULL OR :dataFim <= TRUNC(c.dtFimCoordenacao) )";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("tipo", tipo);
		q.setParameter("dataInicio", dataInicio, TemporalType.DATE);
		q.setParameter("dataFim", dataFim, TemporalType.DATE);
		q.setMaxResults(1);
		List<CoordenacaoArea> resultados = q.getResultList(); 
		if(!ValidatorUtil.isEmpty(resultados))
			return resultados.get(0);
		return null;
	}
	
	public List<String> findEmailsAllCoordenadores() {
		
		String sql = "SELECT DISTINCT c.id_area_avaliacao, email.DS_CORREIO_ELETRONICO " +
				" FROM corporativo.area_avaliacao c  " + 
				"	JOIN corporativo.pessoa coordenador ON coordenador.id_pessoa = c.id_pessoa_coordenador    " + 
				"	JOIN corporativo.papel_pessoa ppCoordenador ON ppCoordenador.id_pessoa =  " + 
				"	c.id_pessoa_coordenador AND ppCoordenador.id_tipo_papel =  " + TipoPapelPessoa.CONSULTOR + 
				"	JOIN corporativo.relacionamento_pessoa relacionamento ON relacionamento.id_sub_papel =  " + 
				"	ppCoordenador.id_papel_pessoa AND relacionamento.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.CONSULTORIA + 
				"	JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON  " + 
				"	(relacionamento.id_relacionamento = relOcorrencia.id_relacionamento AND relOcorrencia.dt_fim_relacionamento IS NULL)  " + 
				"   JOIN CORPORATIVO.CORREIO_ELETRONICO email ON (email.ID_PESSOA = ppCoordenador.ID_PESSOA" + 
				"   AND email.IN_PRINCIPAL_FINALIDADE = :principal" + 
				"   AND email.id_finalidade_endereco  = " + TipoFinalidadeEndereco.CONTATO + ")" +
				"	LEFT JOIN corporativo.pessoa pessoaAdj ON pessoaAdj.id_pessoa = c.id_pessoa_adjunto  " + 
				"	LEFT JOIN CORPORATIVO.papel_pessoa ppAdj ON ppAdj.id_pessoa = pessoaAdj.id_pessoa AND ppAdj.id_tipo_papel = " + TipoPapelPessoa.CONSULTOR +  
				"	LEFT JOIN CORPORATIVO.relacionamento_pessoa relPessoaAdj ON relpessoaAdj.id_sub_papel =  " + 
				"	ppAdj.id_papel_pessoa AND relpessoaAdj.id_tipo_relacionamento = " + TipoRelacionamentoPessoa.CONSULTORIA +  
				"	LEFT JOIN CORPORATIVO.papel_pessoa ppIesAdj ON ppIesAdj.id_papel_pessoa = relpessoaAdj.id_super_papel  " + 
				"	LEFT JOIN corporativo.pessoa pessoaIesAdj ON pessoaIesAdj.id_pessoa = ppIesAdj.id_pessoa " + 
				"	LEFT JOIN CORPORATIVO.instituicao_ensino iesAdj ON iesAdj.ID_INSTITUICAO_ENSINO = pessoaIesAdj.id_pessoa    " + 
				"	WHERE c.id_area_avaliacao < 99 ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("principal", 'S');
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<String> emails = new ArrayList<>();
		for(Object[] obj : lista){
			int i = 0;
			
			BigDecimal idAreaAvaliacao = (BigDecimal)obj[i++];
			String dsEmail = (String) obj[i++];
				
			emails.add(dsEmail);
			}
					
		return emails;
	}
	
	/**
	 * Retorna o {@link PapelPessoa} projetado baseado na pessoa 
	 * 
	 * @param idPessoa
	 * @param idTipoPapelPessoa
	 * @return
	 * @throws DAOException
	 */
	public boolean isCordenadorArea(long idPessoa) {
		
		String sql = " SELECT COALESCE(ID_PESSOA_COORDENADOR, ID_PESSOA_ADJUNTO, ID_PESSOA_ADJUNTO_PROFIS) AS ID_COORDENADOR_AREA "
				   + " FROM CORPORATIVO.AREA_AVALIACAO aa "
				   + " WHERE 1=1 "
				   + " AND aa.ID_AREA_AVALIACAO < 99 "
				   + " AND (ID_PESSOA_COORDENADOR = :idPessoa OR ID_PESSOA_ADJUNTO = :idPessoa OR ID_PESSOA_ADJUNTO_PROFIS = :idPessoa) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		return  (resultado.size() > 0 );
	}
	
	
	
}
