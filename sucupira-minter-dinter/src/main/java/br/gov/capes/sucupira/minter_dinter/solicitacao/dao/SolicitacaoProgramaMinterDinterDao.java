package br.gov.capes.sucupira.minter_dinter.solicitacao.dao;

import static br.gov.capes.arq.util.ParserUtil.parseDate;
import static br.gov.capes.arq.util.ParserUtil.parseInteger;
import static br.gov.capes.arq.util.ParserUtil.parseLong;
import static br.gov.capes.arq.util.ParserUtil.parseString;
import static br.gov.capes.arq.util.ValidatorUtil.isNotEmpty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.minter_dinter.dominio.SolicitacaoProgramaMinterDinter;

@Stateless
public class SolicitacaoProgramaMinterDinterDao {

	@Inject
	private EntityManager em;

	private static String SQL_BASE;
	
	static{
		SQL_BASE =   " SELECT solicitacaoMinterDinter.ID_SOL_PROGRAMA_MINTER_DINTER, " +
					 "	   solicitacaoMinterDinter.DT_INICIO, " +
					 "	   solicitacaoMinterDinter.ID_PESSOA_FISICA_PROMOTORA, " +
					 "	   tipo.ID_TIPO_MINTER_DINTER, " +
					 "	   tipo.DS_TIPO_MINTER_DINTER, " +
					 "	   solicitacao.ID_SOLICITACAO, " +
					 "	   solicitacao.NR_SOLICITACAO, " +
					 "	   solicitacao.AN_SOLICITACAO, " +
					 "	   solicitacao.DH_SOLICITACAO," +
					 "	   programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO, " +
					 "	   programa.ID_PROGRAMA, " +
					 "	   programa.NM_PROGRAMA, " +
					 "	   programa.CD_PROGRAMA_PPG, " +
					 "	   areaC.ID_AREA_CONHECIMENTO, " +
					 "	   areaA.ID_AREA_AVALIACAO, " +
					 "	   areaA.NM_AREA_AVALIACAO, " +
					 "	   modalidade.ID_PROGRAMA_MODALIDADE, " +
					 "	   modalidade.NM_PROGRAMA_MODALIDADE, " +
					 "	   ies.ID_INSTITUICAO_ENSINO AS ID_IES_PROGRAMA, " +
					 "	   ies.SG_INSTITUICAO_ENSINO AS SG_IES_PROGRAMA, " +
					 "	   pessoaIes.NM_PESSOA AS NM_IES_PROGRAMA, " +
					 "	   situacaoAtual.ID_SOL_ALTERACAO_SITUACAO, " +
					 "	   situacaoAtual.ST_SOLICITACAO_ALTERACAO, " +
					 "	   solicitacaoMinterDinter.DT_FIM " +
					 " FROM PPG_MINTER_DINTER.SOL_PROGRAMA_MINTER_DINTER solicitacaoMinterDinter " +
					 "	JOIN PPG_GESTAO.TIPO_MINTER_DINTER tipo ON tipo.ID_TIPO_MINTER_DINTER = solicitacaoMinterDinter.ID_TIPO_MINTER_DINTER " +
					 "	JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO solicitacao ON solicitacao.ID_SOLICITACAO = solicitacaoMinterDinter.ID_SOLICITACAO " +
					 "  JOIN PPG_GESTAO.TIPO_SOL_ALTERACAO tipoSol ON tipoSol.ID_TP_SOL_ALTERACAO = solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO" +
					 "	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = programaIes.ID_PROGRAMA " +
					 "	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " +
					 "	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL " +
					 "	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
					 "	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
					 "	JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO situacaoAtual ON situacaoAtual.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
					 " WHERE 1 = 1 ";
	}
	
	public SolicitacaoProgramaMinterDinter findByPrimaryKey(long id){
		String sql = SQL_BASE +
				 " AND solicitacaoMinterDinter.ID_SOL_PROGRAMA_MINTER_DINTER = :id ";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("id", id);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
			solicitacaoMinterDinter.setId(parseLong(obj[i++]));
			solicitacaoMinterDinter.setDataInicio(parseDate(obj[i++]));
			solicitacaoMinterDinter.setCoordenadorPromotora(new PessoaFisica(parseLong(obj[i++])));
			solicitacaoMinterDinter.setTipo(new TipoMinterDinter(parseLong(obj[i++]), parseString(obj[i++])));
			solicitacaoMinterDinter.setSolicitacao(new SolicitacaoCoordenador(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().setNumero(parseLong(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setAno(parseInteger(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setDataSolicitacao(parseDate(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setPrograma(new Programa(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCodigo(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setSituacao(new HistoricoSolicitacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getSituacao().setStatus(parseInteger(obj[i++]));
			
			return solicitacaoMinterDinter;
		}
		
		return null;
	}
	
	/**
	 * Consulta geral sobre {@link SolicitacaoProgramaMinterDinter}
	 * @param numero
	 * @param ano
	 * @param tipo
	 * @param status
	 * @param periodoInicio
	 * @param periodoFim
	 * @param programaIes
	 * @param paginacao
	 * @return
	 */
	public List<SolicitacaoProgramaMinterDinter> findGeral(long numero, int ano, long tipo, List<Integer> status, Date periodoInicio, Date periodoFim,
			long programaIes, long idPrograma, String nmPrograma, long areaAvaliacao, long modalidade, List<Long> ies, PaginacaoListagem paginacao, long tipoSol) {
		
		String sql = SQL_BASE;
	
		if (isNotEmpty(programaIes))
			sql += "	AND programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes ";
		
		if (isNotEmpty(tipo))
			sql += "	AND tipo.ID_TIPO_MINTER_DINTER = :idTipo ";
		
		if (isNotEmpty(numero))
			sql += "	AND solicitacao.NR_SOLICITACAO = :numero ";
		
		if (isNotEmpty(ano))
			sql += "	AND solicitacao.AN_SOLICITACAO = :ano ";
		
		if (isNotEmpty(periodoInicio))
			sql += "	AND solicitacao.DH_SOLICITACAO >= :periodoInicio ";
		
		if (isNotEmpty(periodoFim))
			sql += "	AND solicitacao.DH_SOLICITACAO <= :periodoFim ";
		
		if (isNotEmpty(status))
			sql += "	AND "+SQLUtil.gerarStringIn("situacaoAtual.ST_SOLICITACAO_ALTERACAO", status);
		
		if (isNotEmpty(idPrograma))
			sql += "	AND programa.ID_PROGRAMA = :idPrograma ";
		else if (isNotEmpty(nmPrograma))
			sql += " 	AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nmPrograma")+
				   " 		OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nmPrograma")+") ";
		
		if (isNotEmpty(areaAvaliacao))
			sql += "	AND areaA.ID_AREA_AVALIACAO = :areaAvaliacao ";
		
		if (isNotEmpty(modalidade))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (isNotEmpty(ies))
			sql += "	AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (isNotEmpty(tipoSol))
			sql += "	AND tipoSol.ID_TP_SOL_ALTERACAO = :tipoSol ";
		
		sql += "ORDER BY solicitacao.AN_SOLICITACAO, solicitacao.NR_SOLICITACAO DESC ";
		
		Query q = em.createNativeQuery(sql);
		
		if (isNotEmpty(programaIes))
			q.setParameter("idProgramaIes", programaIes);
		
		if (isNotEmpty(tipo))
			q.setParameter("idTipo", tipo);
		
		if (isNotEmpty(numero))
			q.setParameter("numero",numero);
		
		if (isNotEmpty(ano))
			q.setParameter("ano",ano);
		
		if (isNotEmpty(periodoInicio))
			q.setParameter("periodoInicio",periodoInicio);
		
		if (isNotEmpty(periodoFim))
			q.setParameter("periodoFim",periodoFim);
		
		if (isNotEmpty(idPrograma))
			q.setParameter("idPrograma",idPrograma);
		else if (isNotEmpty(nmPrograma))
			q.setParameter("nmPrograma","%"+nmPrograma.trim().toUpperCase()+"%");
		
		if (isNotEmpty(areaAvaliacao))
			q.setParameter("areaAvaliacao",areaAvaliacao);
		
		if (isNotEmpty(modalidade))
			q.setParameter("modalidade",modalidade);
		
		if (isNotEmpty(tipoSol))
			q.setParameter("tipoSol", tipoSol);
		
		if (paginacao != null){
			
			paginacao.setTotalRegistros(getQuantidadeGeral(numero, ano, tipo, status, periodoInicio, 
					periodoFim, programaIes, idPrograma, nmPrograma, areaAvaliacao, modalidade, ies));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<SolicitacaoProgramaMinterDinter> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
			solicitacaoMinterDinter.setId(parseLong(obj[i++]));
			solicitacaoMinterDinter.setDataInicio(parseDate(obj[i++]));
			solicitacaoMinterDinter.setCoordenadorPromotora(new PessoaFisica(parseLong(obj[i++])));
			solicitacaoMinterDinter.setTipo(new TipoMinterDinter(parseLong(obj[i++]), parseString(obj[i++])));
			solicitacaoMinterDinter.setSolicitacao(new SolicitacaoCoordenador(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().setNumero(parseLong(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setAno(parseInteger(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setDataSolicitacao(parseDate(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setPrograma(new Programa(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCodigo(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setSituacao(new HistoricoSolicitacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getSituacao().setStatus(parseInteger(obj[i++]));
			
			resultado.add(solicitacaoMinterDinter);
		}
		
		return resultado;
	}
	
	public int getQuantidadeGeral(long numero, int ano, long tipo, List<Integer> status, Date periodoInicio, Date periodoFim,
			long programaIes, long idPrograma, String nmPrograma, long areaAvaliacao, long modalidade, List<Long> ies){
		
		String sql = SQL_BASE;
		
		if (isNotEmpty(programaIes))
			sql += "	AND programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes ";
		
		if (isNotEmpty(tipo))
			sql += "	AND tipo.ID_TIPO_MINTER_DINTER = :idTipo ";
		
		if (isNotEmpty(numero))
			sql += "	AND solicitacao.NR_SOLICITACAO = :numero ";
		
		if (isNotEmpty(ano))
			sql += "	AND solicitacao.AN_SOLICITACAO = :ano ";
		
		if (isNotEmpty(periodoInicio))
			sql += "	AND solicitacao.DH_SOLICITACAO >= :periodoInicio ";
		
		if (isNotEmpty(periodoFim))
			sql += "	AND solicitacao.DH_SOLICITACAO <= :periodoFim ";
		
		if (isNotEmpty(status))
			sql += "	AND "+SQLUtil.gerarStringIn("situacaoAtual.ST_SOLICITACAO_ALTERACAO", status);
		
		if (isNotEmpty(idPrograma))
			sql += "	AND programa.ID_PROGRAMA = :idPrograma ";
		else if (isNotEmpty(nmPrograma))
			sql += " 	AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nmPrograma")+
				   " 		OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nmPrograma")+") ";
		
		if (isNotEmpty(areaAvaliacao))
			sql += "	AND areaA.ID_AREA_AVALIACAO = :areaAvaliacao ";
		
		if (isNotEmpty(modalidade))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (isNotEmpty(ies))
			sql += "	AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		String count = "SELECT COUNT(*) FROM ("+sql+")";
		Query qCount = em.createNativeQuery(count);
		
		if (isNotEmpty(programaIes))
			qCount.setParameter("idProgramaIes", programaIes);
		
		if (isNotEmpty(tipo))
			qCount.setParameter("idTipo", tipo);
		
		if (isNotEmpty(numero))
			qCount.setParameter("numero",numero);
		
		if (isNotEmpty(ano))
			qCount.setParameter("ano",ano);
		
		if (isNotEmpty(periodoInicio))
			qCount.setParameter("periodoInicio",periodoInicio);
		
		if (isNotEmpty(periodoFim))
			qCount.setParameter("periodoFim",periodoFim);
		
		if (isNotEmpty(idPrograma))
			qCount.setParameter("idPrograma",idPrograma);
		else if (isNotEmpty(nmPrograma))
			qCount.setParameter("nmPrograma","%"+nmPrograma.trim().toUpperCase()+"%");
		
		if (isNotEmpty(areaAvaliacao))
			qCount.setParameter("areaAvaliacao",areaAvaliacao);
		
		if (isNotEmpty(modalidade))
			qCount.setParameter("modalidade",modalidade);
		
		return parseInteger(qCount.getSingleResult());
	}
	
	/**
	 * <p>
	 * Consulta responsável por retornar a lista de {@link SolicitacaoProgramaMinterDinter} para um dado 
	 * {@link ProgramaInstituicaoEnsino}, {@link TipoMinterDinter} e conjunto de {@link StatusSolicitacao}.
	 * </p>
	 * <p>
	 * Consulta utilizada para verificar ser um {@link ProgramaInstituicaoEnsino} já solicitou um projeto do {@link TipoMinterDinter} 
	 * e encontra-se entre os {@link StatusSolicitacao}.
	 * </p>
	 * 
	 * @param idProgramaIes
	 * @param idTipo
	 * @param situacoes
	 * @return
	 */
	public List<SolicitacaoProgramaMinterDinter> findByProgramaInstituicaoEnsinoTipoMinterDinterSituacao(long idProgramaIes, long idTipo, List<Integer> situacoes){
		return findGeral(0, 0, idTipo, situacoes, null, null, idProgramaIes, 0, null, 0, 0, null, null, 0);
	}
	
	public List<SolicitacaoProgramaMinterDinter> findByProgramaInstituicaoEnsinoTipoMinterDinterNivel(long idProgramaIes, List<Integer> idTipos, List<Integer> situacoes, long idPrograma){
		return findGeralPorNivel(0, 0, idTipos, situacoes, null, null, idProgramaIes, idPrograma, null, 0, 0, null, null, 0);
	}
	
	public SolicitacaoProgramaMinterDinter findBySolicitacao(long idSolicitacao){
		String sql = SQL_BASE +
				 " AND solicitacao.ID_SOLICITACAO = :id ";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("id", idSolicitacao);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
			solicitacaoMinterDinter.setId(parseLong(obj[i++]));
			solicitacaoMinterDinter.setDataInicio(parseDate(obj[i++]));
			solicitacaoMinterDinter.setCoordenadorPromotora(new PessoaFisica(parseLong(obj[i++])));
			solicitacaoMinterDinter.setTipo(new TipoMinterDinter(parseLong(obj[i++]), parseString(obj[i++])));
			solicitacaoMinterDinter.setSolicitacao(new SolicitacaoCoordenador(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().setNumero(parseLong(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setAno(parseInteger(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setDataSolicitacao(parseDate(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setPrograma(new Programa(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCodigo(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setSituacao(new HistoricoSolicitacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getSituacao().setStatus(parseInteger(obj[i++]));
			
			return solicitacaoMinterDinter;
		}
		
		return null;
	}
	
	public List<SolicitacaoProgramaMinterDinter> findGeralPorNivel(long numero, int ano, List<Integer> tipo, List<Integer> status, Date periodoInicio, Date periodoFim,
			long programaIes, long idPrograma, String nmPrograma, long areaAvaliacao, long modalidade, List<Long> ies, PaginacaoListagem paginacao, long tipoSol) {
		
		String sql = SQL_BASE;
	
		if (isNotEmpty(programaIes))
			sql += "	AND programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes ";
		
		if (isNotEmpty(tipo))
			sql += "    AND  " + SQLUtil.gerarStringIn("tipo.ID_TIPO_MINTER_DINTER", tipo);
		
		if (isNotEmpty(numero))
			sql += "	AND solicitacao.NR_SOLICITACAO = :numero ";
		
		if (isNotEmpty(ano))
			sql += "	AND solicitacao.AN_SOLICITACAO = :ano ";
		
		if (isNotEmpty(periodoInicio))
			sql += "	AND solicitacao.DH_SOLICITACAO >= :periodoInicio ";
		
		if (isNotEmpty(periodoFim))
			sql += "	AND solicitacao.DH_SOLICITACAO <= :periodoFim ";
		
		if (isNotEmpty(status))
			sql += "	AND "+SQLUtil.gerarStringIn("situacaoAtual.ST_SOLICITACAO_ALTERACAO", status);
		
		if (isNotEmpty(idPrograma))
			sql += "	AND programa.ID_PROGRAMA = :idPrograma ";
		else if (isNotEmpty(nmPrograma))
			sql += " 	AND ("+SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", ":nmPrograma")+
				   " 		OR "+SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", ":nmPrograma")+") ";
		
		if (isNotEmpty(areaAvaliacao))
			sql += "	AND areaA.ID_AREA_AVALIACAO = :areaAvaliacao ";
		
		if (isNotEmpty(modalidade))
			sql += "	AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
		
		if (isNotEmpty(ies))
			sql += "	AND "+SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", ies);
		
		if (isNotEmpty(tipoSol))
			sql += "	AND tipoSol.ID_TP_SOL_ALTERACAO = :tipoSol ";
		
		sql += "ORDER BY solicitacao.AN_SOLICITACAO, solicitacao.NR_SOLICITACAO DESC ";
		
		Query q = em.createNativeQuery(sql);
		
		if (isNotEmpty(programaIes))
			q.setParameter("idProgramaIes", programaIes);
		
		if (isNotEmpty(numero))
			q.setParameter("numero",numero);
		
		if (isNotEmpty(ano))
			q.setParameter("ano",ano);
		
		if (isNotEmpty(periodoInicio))
			q.setParameter("periodoInicio",periodoInicio);
		
		
		if (isNotEmpty(periodoFim))
			q.setParameter("periodoFim",periodoFim);
		if (isNotEmpty(idPrograma))
			q.setParameter("idPrograma",idPrograma);
		else if (isNotEmpty(nmPrograma))
			q.setParameter("nmPrograma","%"+nmPrograma.trim().toUpperCase()+"%");
		
		if (isNotEmpty(areaAvaliacao))
			q.setParameter("areaAvaliacao",areaAvaliacao);
		
		if (isNotEmpty(modalidade))
			q.setParameter("modalidade",modalidade);
		
		if (isNotEmpty(tipoSol))
			q.setParameter("tipoSol", tipoSol);
		
		List<Object[]> lista = q.getResultList();
		List<SolicitacaoProgramaMinterDinter> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			
			SolicitacaoProgramaMinterDinter solicitacaoMinterDinter = new SolicitacaoProgramaMinterDinter();
			solicitacaoMinterDinter.setId(parseLong(obj[i++]));
			solicitacaoMinterDinter.setDataInicio(parseDate(obj[i++]));
			solicitacaoMinterDinter.setCoordenadorPromotora(new PessoaFisica(parseLong(obj[i++])));
			solicitacaoMinterDinter.setTipo(new TipoMinterDinter(parseLong(obj[i++]), parseString(obj[i++])));
			solicitacaoMinterDinter.setSolicitacao(new SolicitacaoCoordenador(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().setNumero(parseLong(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setAno(parseInteger(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setDataSolicitacao(parseDate(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setPrograma(new Programa(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setCodigo(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getPrograma().getModalidade().setNome(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			solicitacaoMinterDinter.getSolicitacao().setSituacao(new HistoricoSolicitacao(parseLong(obj[i++])));
			solicitacaoMinterDinter.getSolicitacao().getSituacao().setStatus(parseInteger(obj[i++]));
			solicitacaoMinterDinter.setDataFim(parseDate(obj[i++]));
			
			resultado.add(solicitacaoMinterDinter);
		}
		
		return resultado;
	}

	public List<TipoSolicitacao> findTipoSolicitacaoMinterDinter() {
		String sql = " SELECT tipo.ID_TP_SOL_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, tipo.AN_SEQUENCIA_NUMERO " + 
				"	FROM ppg_gestao.tipo_sol_alteracao tipo " + 
				"	where ( " +SQLUtil.gerarStringIn("tipo.ID_TP_SOL_ALTERACAO", TipoSolicitacao.PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, 
						TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE) + ")";				
		
		Query q = em.createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<TipoSolicitacao> tipos = new ArrayList<>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			TipoSolicitacao tipo = new TipoSolicitacao();
			
			tipo.setId(parseLong(obj[i++]));
			tipo.setDescricao(parseString(obj[i++]));
			tipo.setAnoSequencia(parseInteger(obj[i++]));
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
}
