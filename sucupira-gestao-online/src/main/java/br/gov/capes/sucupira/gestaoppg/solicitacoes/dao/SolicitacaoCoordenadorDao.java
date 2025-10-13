package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.PapelPessoaPre;
import br.gov.capes.corporativo_pre.dominio.PessoaPre;
import br.gov.capes.sucupira.coletaonline.dominio.IdentificadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPF;
import br.gov.capes.sucupira.gestaoppg.dominio.SolAgenciaFomentoPJ;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dto.SolicitacaoCoordenadorDto;

/**
 * Realiza as consultas que diz respeito as solicitações de alteração de programa/curso.
 * 
 * @author Thalisson Muriel
 *
 */
public class SolicitacaoCoordenadorDao extends GenericDao {
	
	@Inject
	private EntityManager em;
	
	public Map<TipoSolicitacao, List<SolicitacaoCoordenador>> findByPrograma(long idPrograma, long... idsTipoSolicitacao){
		
		String sql = " SELECT sol.ID_SOLICITACAO, sol.DS_SOLICITACAO, " + 
				"       sol.DH_SOLICITACAO, sol.NR_SOLICITACAO, sol.AN_SOLICITACAO, " + 
				"       tipo.ID_TP_SOL_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " + 
				"       sit.ID_SOL_ALTERACAO_SITUACAO, sit.ST_SOLICITACAO_ALTERACAO,sit.DH_SITUACAO " + 
				"  FROM ppg_gestao.solicitacao_alteracao sol " + 
				"  JOIN ppg_gestao.tipo_sol_alteracao tipo ON tipo.ID_TP_SOL_ALTERACAO = sol.ID_TIPO_SOLICITACAO_ALTERACAO " + 
				"  JOIN ppg_gestao.sol_alteracao_situacao sit ON sit.ID_SOL_ALTERACAO_SITUACAO = sol.ID_SOL_ALT_SITUACAO_ATUAL " + 
				"  LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = sol.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
				"  LEFT JOIN ppg_gestao.sol_alteracao_curso sol_alt_curso ON sol_alt_curso.ID_SOLICITACAO = sol.ID_SOLICITACAO " + 
				"  LEFT JOIN curso.curso_ppg curso_sol ON curso_sol.ID_curso = sol_alt_curso.ID_CURSO " + 
				"  LEFT JOIN ppg_gestao.programa_ppg programa " + 
				"  ON ( pIes.id_programa = programa.id_programa OR curso_sol.id_programa = programa.id_programa) " + 
				"  WHERE programa.ID_PROGRAMA = :idPrograma ";
		
		if(idsTipoSolicitacao != null && idsTipoSolicitacao.length > 0){
			sql += " AND " + SQLUtil.gerarStringIn("tipo.ID_TP_SOL_ALTERACAO", idsTipoSolicitacao);
		}
		
		sql += " ORDER BY tipo.DS_TIPO_SOLICITACAO_ALTERACAO, sol.DH_SOLICITACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		
		Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapa = new LinkedHashMap<TipoSolicitacao, List<SolicitacaoCoordenador>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();
			solicitacao.setId(parseLong(obj[i++]));
			solicitacao.setDescricao(parseString(obj[i++]));
			solicitacao.setDataSolicitacao(parseDate(obj[i++]));
			solicitacao.setNumero(parseLong(obj[i++]));
			solicitacao.setAno(parseInteger(obj[i++]));

			solicitacao.setTipo(new TipoSolicitacao());
			solicitacao.getTipo().setId(parseLong(obj[i++]));
			solicitacao.getTipo().setDescricao(parseString(obj[i++]));
			
			solicitacao.setSituacao(new HistoricoSolicitacao());
			solicitacao.getSituacao().setId(parseLong(obj[i++]));
			solicitacao.getSituacao().setStatus(parseInteger(obj[i++]));
			solicitacao.getSituacao().setDataCadastro(parseDate(obj[i++]));
			
			if(!mapa.containsKey(solicitacao.getTipo())){
				mapa.put(solicitacao.getTipo(), new ArrayList<SolicitacaoCoordenador>());
			}
			
			mapa.get(solicitacao.getTipo()).add(solicitacao);
		}
		
		if(!mapa.isEmpty()){
			fillPendenciasSolicitacao(mapa);
		}
		
		return mapa;
	}
	
	/**
	 * Recupera as solicitações de mudança de data de início de programa que foram feitas pelo pró-reitor
	 * @param idPrograma
	 * @return
	 */
	public Map<TipoSolicitacao, List<SolicitacaoCoordenador>> findSolicitacaoMudancaDataInicioByPrograma(long idPrograma){
		
		String hql = " SELECT solicitacao.id, " +
				" solicitacao.descricao, solicitacao.dataSolicitacao, " +
				" solicitacao.numero, solicitacao.ano, " +
				" tipo.id, tipo.descricao, " +
				" situacao.id, situacao.status, situacao.dataCadastro " +
				
				" FROM SolicitacaoAlteracaoCurso solCurso " +
				" JOIN solCurso.solicitacao solicitacao " +
				" JOIN solicitacao.tipo tipo " +
				" JOIN solicitacao.situacao situacao " +
				" JOIN solCurso.curso curso " +
				" JOIN curso.programa programa " +
				
				" WHERE programa.id = :idPrograma ";
		
		hql += " AND " + SQLUtil.gerarStringIn("tipo.id", TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO);

		
		hql += " ORDER BY tipo.descricao, solicitacao.dataSolicitacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);
		
		Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapa = new LinkedHashMap<TipoSolicitacao, List<SolicitacaoCoordenador>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();
			solicitacao.setId(parseLong(obj[i++]));
			solicitacao.setDescricao(parseString(obj[i++]));
			solicitacao.setDataSolicitacao(parseDate(obj[i++]));
			solicitacao.setNumero(parseLong(obj[i++]));
			solicitacao.setAno(parseInteger(obj[i++]));

			solicitacao.setTipo(new TipoSolicitacao());
			solicitacao.getTipo().setId(parseLong(obj[i++]));
			solicitacao.getTipo().setDescricao(parseString(obj[i++]));
			
			solicitacao.setSituacao(new HistoricoSolicitacao());
			solicitacao.getSituacao().setId(parseLong(obj[i++]));
			solicitacao.getSituacao().setStatus(parseInteger(obj[i++]));
			solicitacao.getSituacao().setDataCadastro(parseDate(obj[i++]));
			
			if(!mapa.containsKey(solicitacao.getTipo())){
				mapa.put(solicitacao.getTipo(), new ArrayList<SolicitacaoCoordenador>());
			}
			
			mapa.get(solicitacao.getTipo()).add(solicitacao);
		}
		
		if(!mapa.isEmpty()){
			fillPendenciasSolicitacao(mapa);
		}
		
		return mapa;
	}
	
	public void fillPendenciasSolicitacao(Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapa) {
		Map<Long, SolicitacaoCoordenador> mapaParaAlteracaoCurso = new HashMap<Long, SolicitacaoCoordenador>();
		Map<Long, SolicitacaoCoordenador> mapaParaAlteracaoPrograma = new HashMap<Long, SolicitacaoCoordenador>();
		
		for(TipoSolicitacao tipoSolicitacao : mapa.keySet()){
			if(tipoSolicitacao.isDescredenciamento() || tipoSolicitacao.isMudancaNomeCurso() || tipoSolicitacao.isMudancaDataCurso() || tipoSolicitacao.isInicioFuncionamentoCurso()){
				for(SolicitacaoCoordenador solicitacao : mapa.get(tipoSolicitacao)){
					mapaParaAlteracaoCurso.put(solicitacao.getId(), solicitacao);
				}
			}else if(tipoSolicitacao.isMudancaArea() || tipoSolicitacao.isMudancaNomePrograma() || tipoSolicitacao.isMudancaModalidade() || tipoSolicitacao.isMudancaModalidadeEnsino()){
				for(SolicitacaoCoordenador solicitacao : mapa.get(tipoSolicitacao)){
					mapaParaAlteracaoPrograma.put(solicitacao.getId(), solicitacao);
				}
			}
		}
		
		if(!mapaParaAlteracaoCurso.isEmpty()){
			fillSolicitacaoAlteracaoCurso(mapaParaAlteracaoCurso);
		}
		
		if(!mapaParaAlteracaoPrograma.isEmpty()){
			fillSolicitacaoAlteracaoPrograma(mapaParaAlteracaoPrograma);
		}
	}

	public void fillSolicitacaoAlteracaoPrograma(Map<Long, SolicitacaoCoordenador> mapaSolicitacao) {
		String hql = " SELECT solicitacaoPrograma.id, solicitacaoPrograma.isMundancaModalidadeEnsino, " +
				" solicitacaoPrograma.nomeAntigoPrograma, solicitacaoPrograma.nomeNovoPrograma, " +
				" areaAntiga.id, areaAntiga.nome, areaAntiga.codigo, " +
				" novaAreaConhecimento.id, novaAreaConhecimento.nome, novaAreaConhecimento.codigo, " +
				" modalidadeOrigem.id, modalidadeOrigem.nome, " +
				" modalidadeDestino.id, modalidadeDestino.nome," +
				" modalidadeEnsinoOrigem.id, modalidadeEnsinoOrigem.nome," +
				" modalidadeEnsinoDestino.id, modalidadeEnsinoDestino.nome," +
				" solicitacaoPrograma.solicitacao.id " +
				
				" FROM SolicitacaoAlteracaoPrograma solicitacaoPrograma " +
				" LEFT JOIN solicitacaoPrograma.areaAntiga areaAntiga " +
				" LEFT JOIN solicitacaoPrograma.novaAreaConhecimento novaAreaConhecimento " +
				" LEFT JOIN solicitacaoPrograma.modalidadeOrigem modalidadeOrigem " +
				" LEFT JOIN solicitacaoPrograma.modalidadeDestino modalidadeDestino " +
				" LEFT JOIN solicitacaoPrograma.modalidadeEnsinoOrigem modalidadeEnsinoOrigem " +
				" LEFT JOIN solicitacaoPrograma.modalidadeEnsinoDestino modalidadeEnsinoDestino " +
				" WHERE " + SQLUtil.gerarStringInPersistDB("solicitacaoPrograma.solicitacao.id", mapaSolicitacao.values());
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			SolicitacaoAlteracaoPrograma solicitacaoAlteracaoPrograma = new SolicitacaoAlteracaoPrograma();
			solicitacaoAlteracaoPrograma.setId(parseLong(obj[i++]));
			solicitacaoAlteracaoPrograma.setMundancaModalidadeEnsino(parseBoolean(obj[i++]));
			solicitacaoAlteracaoPrograma.setNomeAntigoPrograma(parseString(obj[i++]));
			solicitacaoAlteracaoPrograma.setNomeNovoPrograma(parseString(obj[i++]));
			
			solicitacaoAlteracaoPrograma.setAreaAntiga(new AreaConhecimento());
			solicitacaoAlteracaoPrograma.getAreaAntiga().setId(parseLong(obj[i++]));
			solicitacaoAlteracaoPrograma.getAreaAntiga().setNome(parseString(obj[i++]));
			solicitacaoAlteracaoPrograma.getAreaAntiga().setCodigo(parseString(obj[i++]));
			
			solicitacaoAlteracaoPrograma.setNovaAreaConhecimento(new AreaConhecimento());
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().setId(parseLong(obj[i++]));
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().setNome(parseString(obj[i++]));
			solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().setCodigo(parseString(obj[i++]));
			
			solicitacaoAlteracaoPrograma.setModalidadeOrigem(new ProgramaModalidade(parseLong(obj[i++])));
			solicitacaoAlteracaoPrograma.getModalidadeOrigem().setNome(parseString(obj[i++]));
			solicitacaoAlteracaoPrograma.setModalidadeDestino(new ProgramaModalidade(parseLong(obj[i++])));
			solicitacaoAlteracaoPrograma.getModalidadeDestino().setNome(parseString(obj[i++]));
			
			solicitacaoAlteracaoPrograma.setModalidadeEnsinoOrigem(new ModalidadeEnsino(parseLong(obj[i++])));
			solicitacaoAlteracaoPrograma.getModalidadeEnsinoOrigem().setNome(parseString(obj[i++]));
			solicitacaoAlteracaoPrograma.setModalidadeEnsinoDestino(new ModalidadeEnsino(parseLong(obj[i++])));
			solicitacaoAlteracaoPrograma.getModalidadeEnsinoDestino().setNome(parseString(obj[i++]));
			
			long idSolicitacao = parseLong(obj[i++]);
			
			SolicitacaoCoordenador solicitacao = mapaSolicitacao.get(idSolicitacao);
			solicitacao.setSolicitacaoAlteracaoPrograma(solicitacaoAlteracaoPrograma);
		}
	}

	public void fillSolicitacaoAlteracaoCurso(Map<Long, SolicitacaoCoordenador> mapaSolicitacao) {
		String hql = " SELECT solicitacaoCurso.id, " +
				" solicitacaoCurso.nomeAntigoCurso, solicitacaoCurso.nomeNovoCurso, " +
				" solicitacaoCurso.novaDataFuncionamento, solicitacaoCurso.antigaDataFuncionamento, " +
				" curso.id, curso.nome, curso.codigo, " +
				" grau.id, grau.nome, " +
				" solicitacaoCurso.solicitacao.id " +
				
				" FROM SolicitacaoAlteracaoCurso solicitacaoCurso " +
				" JOIN solicitacaoCurso.curso curso " +
				" JOIN curso.grauAcademico grau " +
				
				" WHERE " + SQLUtil.gerarStringInPersistDB("solicitacaoCurso.solicitacao.id", mapaSolicitacao.values());
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			int i = 0;
			
			SolicitacaoAlteracaoCurso solicitacaoCurso = new SolicitacaoAlteracaoCurso();
			solicitacaoCurso.setId(parseLong(obj[i++]));
			solicitacaoCurso.setNomeAntigoCurso(parseString(obj[i++]));
			solicitacaoCurso.setNomeNovoCurso(parseString(obj[i++]));
			solicitacaoCurso.setNovaDataFuncionamento(parseDate(obj[i++]));
			solicitacaoCurso.setAntigaDataFuncionamento(parseDate(obj[i++]));
			
			solicitacaoCurso.setCurso(new Curso());
			solicitacaoCurso.getCurso().setId(parseLong(obj[i++]));
			solicitacaoCurso.getCurso().setNome(parseString(obj[i++]));
			solicitacaoCurso.getCurso().setCodigo(parseString(obj[i++]));
			
			solicitacaoCurso.getCurso().setGrauAcademico(new GrauAcademico());
			solicitacaoCurso.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
			solicitacaoCurso.getCurso().getGrauAcademico().setNome(parseString(obj[i++]));
			
			long idSolicitacao = parseLong(obj[i++]);
			
			SolicitacaoCoordenador solicitacao = mapaSolicitacao.get(idSolicitacao);
			if(isEmpty(solicitacao.getSolicitacaoAlteracaoCurso())){
				solicitacao.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
			}
			
			solicitacao.getSolicitacaoAlteracaoCurso().add(solicitacaoCurso);
		}
	}

	/**
	 * Seleciona todas as solicitações de desativação de curso que foram agendadas para a 
	 * data atual ou para datas anteriores
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<SolicitacaoCoordenador> findDesativacao(){
		String sql = 	" SELECT s " +
				" FROM SolicitacaoCoordenador s" +
				" JOIN  s.solicitacaoAlteracaoCurso alt_curso " +
				" WHERE s.tipo.id = :tipo AND alt_curso.antigaDataFuncionamento <= :dataAtual " +
				" AND alt_curso.curso.situacaoCurso.tipoSituacao.id != :tipoDesativado " +
				" AND alt_curso.curso.situacaoCurso.tipoSituacao.id != :tipoEmDesativacao" +
				" AND s.situacao.status = :statusHomologado";

		Query q = getEntityManager().createQuery(sql);
		q.setParameter("tipo", TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA);
		q.setParameter("dataAtual", new Date());
		q.setParameter("tipoDesativado", TipoSituacao.DESATIVADO);
		q.setParameter("tipoEmDesativacao", TipoSituacao.EM_DESATIVACAO);
		q.setParameter("statusHomologado", StatusSolicitacao.HOMOLOGADA);
		
		return q.getResultList();
		
	}
	
	/**
	 * Responsável por recuperar o próximo número da solicitação
	 * 
	 * @return
	 * @throws DAOException
	 */	
	public long getNextNumeroSolicitacao(TipoSolicitacao tipoSolicitacao) {		
		
		String sql = 	" select max(nr_solicitacao) " +
						" from ppg_gestao.solicitacao_alteracao " +
						" where ID_TIPO_SOLICITACAO_ALTERACAO = :tipo and an_solicitacao = :anoAtual ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipo", tipoSolicitacao.getId());
		q.setParameter("anoAtual", CalendarUtil.getAnoAtual());
		
		BigDecimal max = ((BigDecimal)q.getSingleResult());
		
		if(max == null || max.longValue() == 0) {
			return 1;
		} else {
			return max.longValue()+1;
		}
		
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homologação da CAPES com base no {@link TipoSolicitacao}
	 * @param tipo
	 * @return
	 */
	public long qtdSolicitacoesPendentesHomologacaoCapes(long tipo){
		return privateQtdSolicitacoesPendentesHomologacaoCapes(tipo, false);
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homologação da CAPES 
	 * com base no {@link TipoSolicitacao} CADASTRO_VEICULO e na flag se é público ou não
	 * @param publico
	 * @return
	 */
	public long qtdSolicitacoesCadastroVeiculoPendentesHomologacaoCapes(boolean publico){
		return privateQtdSolicitacoesPendentesHomologacaoCapes(TipoSolicitacao.CADASTRO_VEICULO, publico);
	}
	
	/**
	 * Retorna a quantidade de solicitaÃ§Ãµes pendentes de homologaÃ§Ã£o da CAPES 
	 * com base no {@link TipoSolicitacao}. Se for CADASTRO_VEICULO, entÃ£o a flag do pÃºblico Ã© usada
	 * @param tipo
	 * @param publico
	 * @return
	 */
	private long privateQtdSolicitacoesPendentesHomologacaoCapes(long tipo, boolean publico){

		long[] status = null;
		if(tipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO) {
			status = new long[] {StatusSolicitacao.AUTORIZADA};
		} else if (tipo == TipoSolicitacao.CADASTRO_VEICULO) {
			status = new long[] {StatusSolicitacao.AUTORIZADA};
		} else {
			status = new long[] {StatusSolicitacao.AUTORIZADA, StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO};
		}
		
		String sql = " SELECT COUNT(DISTINCT solicitacao.id_solicitacao) " +
					 " FROM ppg_gestao.solicitacao_alteracao solicitacao " +
					 " JOIN ppg_gestao.sol_alteracao_situacao status ON status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL  ";
		
		if(tipo == TipoSolicitacao.CADASTRO_VEICULO){
			sql += " JOIN ppg_online.sol_cadastro_veiculo solCadVei ON solcadvei.id_solicitacao = solicitacao.id_solicitacao ";
		}
		
		if(tipo != TipoSolicitacao.MUDANCA_MODALIDADE) {
			sql += 	" WHERE solicitacao.id_tipo_solicitacao_alteracao = :tipo " + 
				" AND status.ST_SOLICITACAO_ALTERACAO IN "+ SQLUtil.gerarStringIn(status);
		}
		
		if(tipo == TipoSolicitacao.MUDANCA_MODALIDADE) {
			sql += 	" WHERE " + SQLUtil.gerarStringIn("solicitacao.id_tipo_solicitacao_alteracao", tipo, TipoSolicitacao.MUDANCA_MODALIDADE_ENSINO) +
				" AND status.ST_SOLICITACAO_ALTERACAO IN "+ SQLUtil.gerarStringIn(status);
		}
		
		if(tipo == TipoSolicitacao.CADASTRO_VEICULO){
			if(publico){
				sql += " AND solcadvei.id_prop_programa IS NOT NULL ";
			}else{
				sql += " AND solcadvei.id_prop_programa IS NULL ";
			}
		}
		
		Query q = getEntityManager().createNativeQuery(sql);
		if(tipo != TipoSolicitacao.MUDANCA_MODALIDADE)
			q.setParameter("tipo", tipo);
		
		long qtd = ((BigDecimal)q.getSingleResult()).longValue();
		
		return qtd;
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homologação do pró-reitor
	 * 
	 * @param tipo
	 * @param idIes
	 * @return
	 */
	public long qtdSolicitacoesPendentesHomologacaoProReitor(long tipo, List<InstituicaoEnsino> Ies){
		String sql = 	" SELECT COUNT( distinct solicitacao.id_solicitacao) " +
						" FROM   ppg_gestao.solicitacao_alteracao solicitacao " +						 
		                " INNER JOIN corporativo.relacionamento_pessoa rel_pessoa " + 
		                " ON ( rel_pessoa.id_relacionamento = solicitacao.id_relacionamento ) " + 
		                " INNER JOIN corporativo.papel_pessoa super_papel " + 
		                " ON ( super_papel.id_papel_pessoa = rel_pessoa.id_super_papel ) " + 
		                " INNER JOIN corporativo.instituicao_ensino ies " +
		                " ON ies.id_instituicao_ensino = super_papel.ID_PESSOA " + 
		                " INNER JOIN ppg_gestao.sol_alteracao_situacao status " +
		                " on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL "+ 
		   				" WHERE " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino",Ies) + 
		   				" AND solicitacao.id_tipo_solicitacao_alteracao = :tipo" +
		   				" AND status.ST_SOLICITACAO_ALTERACAO = :status";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("tipo", tipo);
		q.setParameter("status", StatusSolicitacao.ENVIADA);
		
		return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de publicação pela CAPES
	 * 
	 * @return
	 */
	public long qtdSolicitacoesAPublicarCapes(){
		String sql = "SELECT COUNT(solicitacao.id_solicitacao) " +
			" FROM ppg_gestao.solicitacao_alteracao solicitacao " +
			" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
			" WHERE status.ST_SOLICITACAO_ALTERACAO = :status AND " +
			" solicitacao.id_tipo_solicitacao_alteracao = :tipo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("status", StatusSolicitacao.A_PUBLICAR);
		q.setParameter("tipo", TipoSolicitacao.MUDANCA_AREA_BASICA);
		
		return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	/**
	 * Verifica se já existe alguma solicitação realizada por um coordenador
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean existeSolicitacaoGeralCoodernador(long idCoordenador) throws DAOException{
		String sql = " select COUNT(relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES) "+
					" FROM PPG_GESTAO.SOLICITACAO_ALTERACAO solicitacao "+
					"  JOIN corporativo.relacionamento_pessoa rel_pessoa "+
					"     ON ( rel_pessoa.id_relacionamento = solicitacao.id_relacionamento ) " +
					"  JOIN corporativo.papel_pessoa super_papel "+
					"     ON ( super_papel.id_papel_pessoa = rel_pessoa.id_super_papel ) "+
					"  JOIN ppg_gestao.programa_instituicao_ensino pIes "+
					"     ON ( solicitacao.id_programa_instituicao_ensino =  pIes.id_programa_instituicao_ensino "+
					"            AND pIes.id_instituicao_ensino = super_papel.id_pessoa ) "+           
					"  JOIN corporativo.relacionamento_programa_ies relacionamento "+
					"  		ON ( relacionamento.id_programa_snpg = pIes.id_programa AND "+ 
					" 			pIes.ID_INSTITUICAO_ENSINO = super_papel.id_pessoa) "+
					" WHERE relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES= :idCoordenador "+
					" AND rel_pessoa.id_relacionamento = relacionamento.id_relacionamento ";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idCoordenador", idCoordenador);
		Long solicitacao = ((BigDecimal)q.getSingleResult()).longValue();
		
		if(solicitacao > 0)
			return true;
		
		return false;
	}
	
	/**
	 * Verifica se já existe alguma solicitação de descredenciamento
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean existeSolicitacaoDescredenciamento(long[] idCursos) throws DAOException{
			String cursos = SQLUtil.gerarStringIn(idCursos);
			
			String sql = "SELECT COUNT(solicitacao.id_solicitacao) " +
					"FROM ppg_gestao.solicitacao_alteracao solicitacao " +
					"INNER JOIN ppg_gestao.sol_alteracao_curso sol_curso ON " +
					"	solicitacao.id_solicitacao = sol_curso.id_solicitacao " +
										
					"INNER JOIN CURSO.curso_ppg curso " +
					"ON sol_curso.id_curso = curso.id_curso " +
					
					"INNER JOIN ppg_gestao.programa_ppg ppg ON " +
					"	curso.id_programa = ppg.id_programa " +
										
					"INNER JOIN ppg_gestao.programa_situacao ppg_sit ON " +
					"	ppg.ID_PROGRAMA_SITUACAO_ATUAL = ppg_sit.ID_PROGRAMA_SITUACAO " +
										
					"INNER JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo ON " +
					"	ppg_sit.ID_TP_SITUACAO_PROGRAMA = tipo.ID_TP_SITUACAO_CURSO_PROGRAMA " +

					" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
					
					"WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo " +
					"AND status.ST_SOLICITACAO_ALTERACAO != :idStatus  AND " +
					"(status.ST_SOLICITACAO_ALTERACAO != :idStatusHom OR tipo.ID_TP_SITUACAO_CURSO_PROGRAMA != :sitPrograma) " +
					"AND sol_curso.id_curso IN " + cursos;
			
			
			//INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL
			//WHERE status.ST_SOLICITACAO_ALTERACAO
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idTipo", TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA);
			q.setParameter("idStatus", StatusSolicitacao.RECUSADA);
			q.setParameter("idStatusHom", StatusSolicitacao.HOMOLOGADA);
			q.setParameter("sitPrograma", TipoSituacao.EM_FUNCIONAMENTO);
			
			Long descredenciamentos = ((BigDecimal)q.getSingleResult()).longValue();
			
			if(descredenciamentos > 0)
				return true;
			
			return false;
	}
	
	/**
	 * Retorna os cursos que foram solicitados para descredenciamento
	 * 	
	 * @param idCursos
	 * @return
	 * @throws DAOException
	 */
	public List<Long> getQuaisCursosDaListaSolicitaramDescredenciamento(long[] idCursos) throws DAOException{
		String cursos = SQLUtil.gerarStringIn(idCursos);
		
		String sql = "SELECT distinct curso.id_curso " +
				"FROM ppg_gestao.solicitacao_alteracao solicitacao " +
				"INNER JOIN ppg_gestao.sol_alteracao_curso sol_curso ON " +
				"	solicitacao.id_solicitacao = sol_curso.id_solicitacao " +
									
				"INNER JOIN CURSO.curso_ppg curso " +
				"ON sol_curso.id_curso = curso.id_curso " +
				
				"INNER JOIN ppg_gestao.programa_ppg ppg ON " +
				"	curso.id_programa = ppg.id_programa " +
									
				"INNER JOIN ppg_gestao.programa_situacao ppg_sit ON " +
				"	ppg.ID_PROGRAMA_SITUACAO_ATUAL = ppg_sit.ID_PROGRAMA_SITUACAO " +
									
				"INNER JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tipo ON " +
				"	ppg_sit.ID_TP_SITUACAO_PROGRAMA = tipo.ID_TP_SITUACAO_CURSO_PROGRAMA " +

				" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				
				"WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo " +
				"AND status.ST_SOLICITACAO_ALTERACAO != :idStatus  AND " +
				"(status.ST_SOLICITACAO_ALTERACAO != :idStatusHom OR tipo.ID_TP_SITUACAO_CURSO_PROGRAMA != :sitPrograma) " +
				"AND sol_curso.id_curso IN " + cursos;
		
		//INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL
		//WHERE status.ST_SOLICITACAO_ALTERACAO
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idTipo", TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA);
		q.setParameter("idStatus", StatusSolicitacao.RECUSADA);
		q.setParameter("idStatusHom", StatusSolicitacao.HOMOLOGADA);
		q.setParameter("sitPrograma", TipoSituacao.EM_FUNCIONAMENTO);
		
		List<Long> ids = new ArrayList<Long>();
		@SuppressWarnings("unchecked")
		List<BigDecimal> idsDecimal = q.getResultList();
		for(BigDecimal decimal : idsDecimal) {
			ids.add(decimal.longValue());
		}
		return ids;
		
	}
	
	public boolean existeSolicitacaoMudancaModalidadeHomologada(long idPrograma) {
		return existeSolicitacaoByProgramaTipoSolicitacaoStatus(idPrograma, TipoSolicitacao.MUDANCA_MODALIDADE, true,
				new ArrayList<Integer>() {
					{
						add(StatusSolicitacao.HOMOLOGADA);
					}
				});
	}

	public boolean existeSolicitacaoMudancaModalidadePendente(long idPrograma) {
		return existeSolicitacaoByProgramaTipoSolicitacaoStatus(idPrograma, TipoSolicitacao.MUDANCA_MODALIDADE, false,
				new ArrayList<Integer>() {
					{
						add(StatusSolicitacao.RECUSADA);
						add(StatusSolicitacao.HOMOLOGADA);
					}
				});
	}
	
	public boolean existeSolicitacaoMudancaAreaPendente(long idPrograma) {
		return existeSolicitacaoByProgramaTipoSolicitacaoStatus(idPrograma, TipoSolicitacao.MUDANCA_AREA_BASICA, false,
				new ArrayList<Integer>() {
					{
						add(StatusSolicitacao.RECUSADA);
						add(StatusSolicitacao.PUBLICADA);
					}
				});
	}
	
	/**
	 * Verifica se já existe alguma solicitação de mudança
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean existeSolicitacaoByProgramaTipoSolicitacaoStatus(long idPrograma, long tipoSolicitacao, boolean in, List<Integer> statusSolicitacao) {
		String sql = "SELECT COUNT(solicitacao.id_solicitacao) " +
				" FROM ppg_gestao.solicitacao_alteracao solicitacao " +
				" INNER JOIN ppg_gestao.sol_alteracao_programa sol_programa ON " +
				"	solicitacao.id_solicitacao = sol_programa.id_solicitacao " +
				" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				" WHERE sol_programa.id_programa = :idPrograma ";
		
		if (ValidatorUtil.isNotEmpty(tipoSolicitacao))
			sql += " AND solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo ";
		
		if (in)
			sql += " AND " + SQLUtil.gerarStringIn("status.ST_SOLICITACAO_ALTERACAO", statusSolicitacao);
		else
			sql += " AND " + SQLUtil.gerarStringNotIn("status.ST_SOLICITACAO_ALTERACAO", statusSolicitacao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(tipoSolicitacao))
			q.setParameter("idTipo", tipoSolicitacao);
		
		q.setParameter("idPrograma", idPrograma);
		
		Long solicitacoes = parseLong(q.getSingleResult());
		
		if(solicitacoes > 0)
			return true;
		else
			return false;
	}
	
	/**
	 * Verifica se já existe alguma solicitação de alteração
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean existeSolicitacaoAlteracaoCursoByCursoTipoSolicitacaoStatus(long idCurso, long tipoSolicitacao, boolean in, List<Integer> statusSolicitacao) {
		String sql = "SELECT COUNT(solicitacao.id_solicitacao) " +
				" FROM ppg_gestao.solicitacao_alteracao solicitacao " +
				" INNER JOIN ppg_gestao.sol_alteracao_curso sol_curso ON " +
				"	solicitacao.id_solicitacao = sol_curso.id_solicitacao " +
				" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				" WHERE sol_curso.id_curso = :idCurso ";
		
		if (ValidatorUtil.isNotEmpty(tipoSolicitacao))
			sql += " AND solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo ";
		
		if (in)
			sql += " AND " + SQLUtil.gerarStringIn("status.ST_SOLICITACAO_ALTERACAO", statusSolicitacao);
		else
			sql += " AND " + SQLUtil.gerarStringNotIn("status.ST_SOLICITACAO_ALTERACAO", statusSolicitacao);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if (ValidatorUtil.isNotEmpty(tipoSolicitacao))
			q.setParameter("idTipo", tipoSolicitacao);
		
		q.setParameter("idCurso", idCurso);
		
		Long solicitacoes = parseLong(q.getSingleResult());
		
		if(solicitacoes > 0)
			return true;
		else
			return false;
	}
	
	/**
	 * Verifica se já existe alguma solicitação de início de programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean existeSolicitacaoInicioFuncionamento(long ...idCursos) throws DAOException{
		try {
			String sql = "SELECT COUNT(solicitacao.id_solicitacao) " +
					" FROM ppg_gestao.solicitacao_alteracao solicitacao " +
					" INNER JOIN ppg_gestao.sol_alteracao_curso sol_curso ON " +
					"	solicitacao.id_solicitacao = sol_curso.id_solicitacao " +
					" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
					" WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo AND " +
					" status.ST_SOLICITACAO_ALTERACAO != :idStatus AND sol_curso.id_curso IN " + SQLUtil.gerarStringIn(idCursos);
			
			//INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL
			//WHERE status.ST_SOLICITACAO_ALTERACAO
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idTipo", TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO);
			q.setParameter("idStatus", StatusSolicitacao.RECUSADA);
			
			Long solicitacoes = ((BigDecimal)q.getSingleResult()).longValue();
			
			if(solicitacoes > 0)
				return true;
			else
				return false;
		} catch (Exception e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por recuperar as últimas solicitações de acordo com sua situação
	 * 
	 * @param idPrograma
	 * @param idSituacao
	 * @param numSolicitacoes
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public Collection<SolicitacaoCoordenador> findUltimasSolicitacoes(Long idIes, Long idPrograma, Integer idSituacao, int numSolicitacoes) throws IOException, SQLException{
		boolean whereIes = (idIes != null && idIes > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereSituacao = (idSituacao != null && idSituacao > 0 ? true : false);
		
		String sql = "SELECT solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
			"programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, " +
			"status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
			"solicitacao.ds_solicitacao, solicitacao.dh_solicitacao, " +
			"rel_pessoa.id_relacionamento, sub_papel.id_papel_pessoa, sub_papel.id_tipo_papel " +
			"FROM ppg_gestao.solicitacao_alteracao solicitacao " +
			"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON 	(rel_pessoa.id_relacionamento = solicitacao.id_relacionamento) " +
			"INNER JOIN corporativo.papel_pessoa super_papel ON 	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
			"LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON 	( pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO ) " +
			"INNER JOIN corporativo.papel_pessoa sub_papel ON 	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
			"INNER JOIN corporativo.pessoa pessoaSolicitante ON 	(sub_papel.id_pessoa = pessoaSolicitante.id_pessoa) " +
			"INNER JOIN corporativo.tipo_papel_pessoa tpPapelSolicitante on tpPapelSolicitante.id_tipo_papel = sub_papel.id_tipo_papel " +
			"left join ppg_gestao.sol_alteracao_programa sol_alt_prog on sol_alt_prog.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
			"left join ppg_gestao.sol_alteracao_curso sol_alt_curso on sol_alt_curso.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
			"left join curso.curso_ppg curso_sol on curso_sol.ID_curso = sol_alt_curso.ID_CURSO " +
			"LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa or sol_alt_prog.ID_PROGRAMA = programa.id_programa or curso_sol.id_programa = programa.id_programa) " +
			"LEFT JOIN PPG_GESTAO.programa_modalidade progModalidade ON	progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +
			"LEFT JOIN corporativo.area_conhecimento area ON 	programa.ID_AREA_CONHECIMENTO_ATUAL = area.ID_AREA_CONHECIMENTO " +
			"LEFT JOIN corporativo.area_avaliacao areaAv ON 	areaAv.id_area_avaliacao = area.id_area_avaliacao " +
			"INNER JOIN corporativo.instituicao_ensino ies ON 	super_papel.ID_PESSOA = ies.id_instituicao_ensino " +
			"INNER JOIN corporativo.pessoa pessoa_ies ON 	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
			"INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON 	solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao " +  
			"INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " + 			
			" WHERE 1 = 1 ";
		
		if(whereIes)
			sql += "AND ies.id_instituicao_ensino = :idIes ";
		
		if(wherePrograma)
			sql += "AND programa.id_programa = :idPrograma ";
		
		if(whereSituacao)
			sql += "AND status.ST_SOLICITACAO_ALTERACAO = :idSituacao ";
		
		sql += "ORDER BY solicitacao.dh_solicitacao DESC, pessoa_ies.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(whereIes)
			q.setParameter("idIes", idIes);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereSituacao)
			q.setParameter("idSituacao", idSituacao);
		
		q.setMaxResults(numSolicitacoes);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Collection<SolicitacaoCoordenador> solicitacoes = 
				new ArrayList<SolicitacaoCoordenador>();
		
		for(Object[] obj: lista){
			int j = 0;
			
			SolicitacaoCoordenador s = new SolicitacaoCoordenador();
			s.setPrograma(new Programa());
			s.setIes(new InstituicaoEnsino());
			
			s.setId(((BigDecimal)obj[j++]).longValue());
			s.setNumero(((BigDecimal)obj[j++]).longValue());
			s.setAno(((BigDecimal)obj[j++]).intValue());
			s.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			s.getPrograma().setNome((String)obj[j++]);
			s.getPrograma().setCodigo((String)obj[j++]);
			s.getIes().setId(((BigDecimal)obj[j++]).longValue());
			s.getIes().setNmPessoa((String)obj[j++]);
			s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
			s.setTipo(((BigDecimal)obj[j++]).longValue());
			s.getTipo().setDescricao((String) obj[j++]);
			s.setDescricao(parseString(obj[j++]));
			s.setDataSolicitacao((Date)obj[j++]);
			s.setRelacionamento(new RelacionamentoPessoa());
			s.getRelacionamento().setId( ((BigDecimal) obj[j++]).longValue());

			s.getRelacionamento().setSubPapel(new PapelPessoa());
			s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());

            s.getRelacionamento().getSubPapel().setId( parseLong(obj[j++]));
            s.getRelacionamento().getSubPapel().getTipoPapel().setId( parseLong(obj[j++]));

			
			solicitacoes.add(s);
		}
		
		return solicitacoes;
	}
	
	/**
	 * Método responsável por realizar o Relatório de Solicitações Pendentes
	 * 
	 * @param idTipoSolicitacao
	 * @param idIes
	 * @param idPrograma
	 * @param idAreaAvaliacao
	 * @param idStatusSituacao
	 * @param dataInicio
	 * @param dataFim
	 * @return
	 * @throws Exception 
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Map<String, List<SolicitacaoCoordenador>>> findGeralRelatorioPendencias(Long idTipoSolicitacao, Long idIes, Long idPrograma, Long idAreaAvaliacao, Integer idStatusSituacao, Date dataInicio, Date dataFim) {
		boolean whereIdTipoSolicitacao = isNotEmpty(idTipoSolicitacao) ? true : false;
		boolean whereIdIes = isNotEmpty(idIes) ? true : false;
		boolean whereIdPrograma = isNotEmpty(idPrograma) ? true : false;
		boolean whereIdAreaAvaliacao = isNotEmpty(idAreaAvaliacao) ? true : false;
		boolean whereIdStatusSituacao = isNotEmpty(idStatusSituacao) ? true : false;
		boolean wherePeriodo = (isNotEmpty(dataInicio) && isNotEmpty(dataFim)) ? true : false;

		String select = " SELECT tipo.DS_TIPO_SOLICITACAO_ALTERACAO, pessoa_ies.nm_pessoa, ies.sg_instituicao_ensino," + 
						" solicitacao.id_solicitacao, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO,  " +
						" solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
						" solicitacao.dh_solicitacao, solicitacao.ds_solicitacao, " +
						" programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, " +
						//nivel
						" (SELECT LISTAGG(grau.nm_grau_academico, ' | ')   " + 
								"    		WITHIN GROUP (ORDER BY grau.nm_grau_academico) AS grau  " + 
								"    		FROM curso.curso_ppg c1  " + 
								"    		JOIN corporativo.grau_academico grau ON c1.id_grau_academico = grau.id_grau_academico  " + 
								"    		WHERE c1.id_programa = programa.id_programa  " + 
								"		) AS NM_GRAU_PROGRAMA," +
						//
					    " ppg_gestao.FC_PROGRAMA_CONCEITO(programa.id_programa, :anoNota) NOTA_PROGRAMA, "+
					    " tscp.NM_TIPO_SITUACAO , status.ST_SOLICITACAO_ALTERACAO, " +
					    " ( " + 
					    "        SELECT " + 
					    "            sit_sol.ds_observacao AS observacao " + 
					    "        FROM " + 
					    "            ppg_gestao.sol_alteracao_situacao sit_sol " + 
					    "            JOIN corporativo.papel_pessoa papel " + 
					    "            ON papel.id_papel_pessoa = sit_sol.id_papel_pessoa " + 
					    "        WHERE " + 
					    "                ROWNUM = 1 " + 
					    "            AND sit_sol.id_solicitacao = solicitacao.id_solicitacao " + 
					    "            AND sit_sol.st_solicitacao_alteracao IN ( 3, 4, 5 ) " + 
					    "            AND papel.id_tipo_papel NOT IN (14, 18, 20, 45, 262) " + 
					    "             " + 
					    "  ) AS parecerCapes," +
					    " ( 	SELECT sit_sol.DS_OBSERVACAO as observacao "+ 	
					    "	 	FROM ppg_gestao.sol_alteracao_situacao sit_sol 	"+
					    "       JOIN corporativo.papel_pessoa papel " +
					    "       ON papel.id_papel_pessoa = sit_sol.id_papel_pessoa " +
					    "	 	WHERE ROWNUM = 1 "+
					    "	 	AND sit_sol.id_solicitacao = solicitacao.id_solicitacao "+ 	
					    "	 	AND sit_sol.ST_SOLICITACAO_ALTERACAO in (2,5,11) " +
					    "       AND papel.id_tipo_papel IN (18, 262, 20) " +
					    " ) " +
					    " as parecerArea, "
					    + "(SELECT pp.ID_TIPO_PAPEL as tipoPapel FROM CORPORATIVO.PAPEL_PESSOA pp WHERE pp.ID_PAPEL_PESSOA=status.id_papel_pessoa ) ,"+ 
					    
						" areaavaliacao.id_area_avaliacao, areaavaliacao.nm_area_avaliacao, ";
		
		String selectMudancaNomeProgramaCurso = " origem.nm_tipo_origem_solicitacao, " +
				" ( " +
				"	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
				"	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
				"   JOIN corporativo.papel_pessoa papel" + 
				"            ON papel.id_papel_pessoa = sit_sol.id_papel_pessoa " +
				"	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
				"	AND sit_sol.ST_SOLICITACAO_ALTERACAO IN (:autorizado, :retornada, :recusada ) " +
				"   AND papel.id_tipo_papel = 45 " +
				" ) as dt_hom_pro_reitor, "+
				"( 	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " + 	
				"	 	FROM ppg_gestao.sol_alteracao_situacao sit_sol "+	
				" 		JOIN corporativo.papel_pessoa papel " + 
				"            ON papel.id_papel_pessoa = sit_sol.id_papel_pessoa " +
				"	 	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao"+ 	
				"	 	AND sit_sol.ST_SOLICITACAO_ALTERACAO in (3, 4, 5) " +
				"   	AND papel.id_tipo_papel NOT IN (14, 18, 20, 45, 262) "+
				" ) as dt_hom_capes,";

		
		String selectAreaModalidade	= " modalidade.id_programa_modalidade, modalidade.nm_programa_modalidade, " +
						" modalidadeOrigem.NM_PROGRAMA_MODALIDADE as modalidadeInicial, modalidadeOrigem.id_programa_modalidade as id_modalidade_origem, " + 
						" modalidadeDestino.NM_PROGRAMA_MODALIDADE as modalidadeDestino, modalidadeOrigem.id_programa_modalidade as id_modalidade_destino, " +
						" areaAtual.NM_AREA_CONHECIMENTO AS nm_area_atual, areaAtual.ID_AREA_CONHECIMENTO AS id_area_atual, " +
						" areaNova.NM_AREA_CONHECIMENTO AS nm_area_nova, areaNova.ID_AREA_CONHECIMENTO AS id_area_nova, " +
						" areaAvalOrigem.id_area_avaliacao as id_area_aval_origem, areaAvalOrigem.nm_area_avaliacao as nm_area_aval_origem,  " +
						" areaAvalDestino.id_area_avaliacao as id_area_aval_destino, areaAvalDestino.nm_area_avaliacao as nm_area_aval_destino,  " +
						" solAltCur.CD_CURSO_ORIGEM , solAltCur.CD_CURSO_DESTINO," + 
						" origem.nm_tipo_origem_solicitacao, " +
						" ( " +
						"	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
						"	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
						"	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
						"	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " +
						" ) as dt_hom_pro_reitor, "+
						
						"( 	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " + 	
						"	 	FROM ppg_gestao.sol_alteracao_situacao sit_sol "+	
						"	 	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao"+ 	
						"	 	AND sit_sol.ST_SOLICITACAO_ALTERACAO in (3,5)) as dt_hom_capes,";
		
		
		

		String sql = " ies.id_instituicao_ensino " +

						" FROM ppg_gestao.solicitacao_alteracao solicitacao " +
						//31/07/23- alteração busca codigo anterior 
						" LEFT JOIN PPG_GESTAO.SOL_ALTERACAO_CURSO solAltCur ON solAltCur.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO"+
						" INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON ( rel_pessoa.id_relacionamento = solicitacao.id_relacionamento ) " +
						" INNER JOIN corporativo.papel_pessoa super_papel ON (super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " + 
						" LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON (solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO = pIes.ID_PROGRAMA_INSTITUICAO_ENSINO "+ 
						" AND pIes.ID_INSTITUICAO_ENSINO = super_papel.id_pessoa" + 
						" AND pIes.in_ies_principal = 1) " +
						" LEFT JOIN ppg_gestao.programa_ppg programa ON (pIes.id_programa = programa.id_programa) " + 
						//novos 10/05
						"   LEFT JOIN ppg_gestao.PROGRAMA_SITUACAO ps ON (ps.ID_PROGRAMA_SITUACAO = programa.ID_PROGRAMA_SITUACAO_ATUAL)"+
					 	"   LEFT JOIN ppg_gestao.TP_SITUACAO_CURSO_PROGRAMA tscp ON (tscp.ID_TP_SITUACAO_CURSO_PROGRAMA = ps.ID_TP_SITUACAO_PROGRAMA)"+
						//fim
						" LEFT JOIN corporativo.area_conhecimento areaconhecimento ON (programa.ID_AREA_CONHECIMENTO_ATUAL = areaconhecimento.id_area_conhecimento) " + 
						" LEFT JOIN corporativo.area_avaliacao areaavaliacao ON (areaconhecimento.id_area_avaliacao = areaavaliacao.id_area_avaliacao) "	+ 
						" INNER JOIN corporativo.instituicao_ensino ies ON (super_papel.id_pessoa = ies.id_instituicao_ensino) " + 
						" INNER JOIN corporativo.pessoa pessoa_ies ON (ies.id_instituicao_ensino = pessoa_ies.id_pessoa) " + 
						" INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON (solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = tipo.ID_TP_SOL_ALTERACAO) " + 
						
						" INNER JOIN ppg_gestao.sol_alteracao_situacao status ON status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
						" LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE "+
						" LEFT JOIN PPG_GESTAO.TIPO_ORIGEM_SOLICITACAO origem ON origem.ID_TIPO_ORIGEM_SOLICITACAO = solicitacao.ID_TIPO_ORIGEM_SOLICITACAO";
		
		String sqlAreaModalidade = " INNER JOIN PPG_GESTAO.SOL_ALTERACAO_PROGRAMA SAP ON " +
						"	SAP.ID_SOLICITACAO = status.ID_SOLICITACAO " +
						" LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadeOrigem ON " + 
						"	modalidadeOrigem.ID_PROGRAMA_MODALIDADE = sap.ID_MODALIDADE_ORIGEM " + 
						" LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadeDestino ON "	+ 
						"	modalidadeDestino.ID_PROGRAMA_MODALIDADE = sap.ID_MODALIDADE_DESTINO " +

						" LEFT JOIN CURSO.CURSO_PPG curso ON " + 
						" curso.ID_PROGRAMA = programa.ID_PROGRAMA " + 
						" LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau ON " + 
						" grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +

						" LEFT JOIN PPG_GESTAO.CURSO_SITUACAO situacao ON "	+ 
						"	situacao.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " +

						" LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaAtual ON " +
						" 	areaAtual.ID_AREA_CONHECIMENTO = sap.ID_AREA_CONHECIMENTO_ATUAL " + 
						" LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaNova ON " + 
						" 	areaNova.ID_AREA_CONHECIMENTO = sap.ID_AREA_CONHECIMENTO_NOVA " +
						
						" LEFT JOIN CORPORATIVO.AREA_AVALIACAO areaAvalOrigem ON " +
						" areaAvalOrigem.id_area_avaliacao = areaAtual.id_area_avaliacao " +
						" LEFT JOIN CORPORATIVO.AREA_AVALIACAO areaAvalDestino ON " +
						" areaAvalDestino.id_area_avaliacao = areaNova.id_area_avaliacao " +

						" LEFT JOIN PPG_GESTAO.TIPO_ORIGEM_SOLICITACAO origem ON origem.ID_TIPO_ORIGEM_SOLICITACAO = solicitacao.ID_TIPO_ORIGEM_SOLICITACAO ";

		String where = " WHERE 1 = 1 ";
		
		int anoNota = CalendarUtil.getAnoAtual();

		if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE))) 
			where += " AND situacao.ID_TIPO_SITUACAO <> " + TipoSituacao.DESATIVADO + " ";
			
		if (whereIdTipoSolicitacao)
			where += " AND solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipoSolicitacao ";

		if (whereIdIes)
			where += " AND ies.id_instituicao_ensino = :idIes ";

		if (whereIdPrograma)
			where += " AND programa.id_programa = :idPrograma ";

		if (whereIdAreaAvaliacao)
			where += " AND areaavaliacao.id_area_avaliacao = :idAreaAvaliacao ";

		if (whereIdStatusSituacao)
			where += " AND status.ST_SOLICITACAO_ALTERACAO in(:idStatusSituacao,0) ";

		if (wherePeriodo)
			where += "AND (solicitacao.dh_solicitacao BETWEEN :dataInicio AND :dataFim) ";
		else if (dataInicio != null)
			where += " AND (:dataInicio <= solicitacao.dh_solicitacao) ";
		else if (dataFim != null)
			where += " AND (solicitacao.dh_solicitacao <= :dataFim) ";

		where += " ORDER BY solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, pessoa_ies.nm_pessoa, programa.id_programa, solicitacao.nr_solicitacao ";
		
		Query q;
		
		if(ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_NOME))){
			
			q = getEntityManager().createNativeQuery(select+selectMudancaNomeProgramaCurso+sql+where);
			q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);
			q.setParameter("retornada", StatusSolicitacao.RETORNADA);
			q.setParameter("recusada", StatusSolicitacao.RECUSADA);
		} else if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE)
			)) { 
			q = getEntityManager().createNativeQuery(select + selectAreaModalidade + sql + sqlAreaModalidade + where);
			q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);
		}  else
			 q = getEntityManager().createNativeQuery(select+sql+where);

		q.setParameter("anoNota", anoNota);
		
		if(whereIdTipoSolicitacao)
			q.setParameter("idTipoSolicitacao", idTipoSolicitacao);
		
		if(whereIdIes)
			q.setParameter("idIes", idIes);
		
		if(whereIdPrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereIdAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if(whereIdStatusSituacao)
			q.setParameter("idStatusSituacao", idStatusSituacao);
		
		if(wherePeriodo) {
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFim);
		} else if (dataInicio != null) {
			q.setParameter("dataInicio", dataInicio);
		} else if (dataFim != null) {
			q.setParameter("dataFim", dataFim);
		}
		
		return montarResultado(q.getResultList(), idTipoSolicitacao);
	}
	
	/**
	 * Método responsável pela exibição do resultado das solicitações do coordenador
	 * 
	 * @param lista
	 * @param idTipoSolicitacao
	 * @return
	 * @throws Exception
	 */
	private Map<String, Map<String, List<SolicitacaoCoordenador>>> montarResultado(List<Object[]> lista, Long idTipoSolicitacao) {

		Map<String, Map<String, List<SolicitacaoCoordenador>>> mapa = new HashMap<String, Map<String, List<SolicitacaoCoordenador>>>();
		for (Object[] obj : lista) {

			int i = 0;
			
			SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();
			
			solicitacao.setPrograma(new Programa());
			solicitacao.setIes(new InstituicaoEnsino());
			solicitacao.getPrograma().setAreaConhecimento(new AreaConhecimento());
			solicitacao.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			solicitacao.getPrograma().setModalidade(new ProgramaModalidade());
			solicitacao.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
			solicitacao.setSituacao(new HistoricoSolicitacao());

			String nomeTipoSolicitacao = parseString(obj[i++]);
			String nomeIes = parseString(obj[i++]);
			String siglasIes = parseString(obj[i++]);

			solicitacao.setId(parseLong(obj[i++]));
			solicitacao.getTipo().setId(parseLong(obj[i++]));
			solicitacao.getTipo().setDescricao(nomeTipoSolicitacao);
			solicitacao.setNumero(parseLong(obj[i++]));
			solicitacao.setAno(parseInteger(obj[i++]));
			solicitacao.setDataSolicitacao(parseDate(obj[i++]));
			solicitacao.setDescricao(parseString(obj[i++]));

			solicitacao.getIes().setSgInstituicaoEnsino(siglasIes);
			solicitacao.getIes().setNmPessoa(nomeIes);

			solicitacao.getPrograma().setId(parseLong(obj[i++]));
			solicitacao.getPrograma().setNome(parseString(obj[i++]));
			solicitacao.getPrograma().setCodigo(parseString(obj[i++]));

			//novo nivel
			solicitacao.getPrograma().setNivelPrograma(parseString(obj[i++]));
			//novo nota programa
			solicitacao.getPrograma().setNotaPrograma(parseString(obj[i++]));
			SituacaoPrograma situacao = new SituacaoPrograma();
			TipoSituacao tipo = new TipoSituacao();
			tipo.setDenominacao(parseString(obj[i++]));
			situacao.setTipoSituacao(tipo);
			solicitacao.getPrograma().setSituacaoPrograma(situacao);

			StatusSolicitacao status = new StatusSolicitacao();
			status.setStatus(parseInteger(obj[i++]));
			solicitacao.setStatus(status);

			solicitacao.getPrograma().setParecerDaCapes(parseString(obj[i++]));
			solicitacao.getPrograma().setParecerDaArea(parseString(obj[i++]));
			int tipoRelacionamentoParecer = parseInteger(obj[i++]);

			BigDecimal idArea = (BigDecimal)obj[i++];
			solicitacao.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(parseLong(idArea));
			solicitacao.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA) 
					|| idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_NOME))){

				if(!idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_NOME)) {
				solicitacao.getPrograma().getModalidade().setId(parseLong(obj[i++]));
				solicitacao.getPrograma().getModalidade().setNome(parseString(obj[i++]));
				}
	
				solicitacao.getSolicitacaoAlteracaoPrograma().setModalidadeOrigem(new ProgramaModalidade());
				solicitacao.getSolicitacaoAlteracaoPrograma().setModalidadeDestino(new ProgramaModalidade());
	
				if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE)) {
					solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().setNome(parseString(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().setId(parseLong(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino().setNome(parseString(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino().setId(parseLong(obj[i++]));
				} else if(!idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_NOME))
					i += 4;
	
				solicitacao.getSolicitacaoAlteracaoPrograma().setAreaAntiga(new AreaConhecimento());
				solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().setAreaAvaliacao(new AreaAvaliacao());
				solicitacao.getSolicitacaoAlteracaoPrograma().setNovaAreaConhecimento(new AreaConhecimento());
				solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
	
				if (ValidatorUtil.isNotEmpty(idTipoSolicitacao)
						&& idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA)) {
					solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().setNome(parseString(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().setId(parseLong(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getAreaAvaliacao().setId(parseLong(obj[i++]));
					solicitacao.getSolicitacaoAlteracaoPrograma().setAreaAvaliacaoOrigem(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
					solicitacao.getSolicitacaoAlteracaoPrograma().setAreaAvaliacaoDestino(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
				} else if(!idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_NOME))
					i += 4;
	
				//Novos campos codigo origem codigo destino do curso.
				if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA)) {
					SolicitacaoAlteracaoCurso solicitacaoCurso = new SolicitacaoAlteracaoCurso();
					solicitacaoCurso.setCodigoAntigoCurso(parseString(obj[i++]));
					solicitacaoCurso.setCodigoNovoCurso(parseString(obj[i++]));
					solicitacao.setRelatorioExcelsolicitacaoAlteracaoCurso(solicitacaoCurso);
				}
				
				solicitacao.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao());
				Object origemSolicitacao = obj[i++];
				if(origemSolicitacao != null) {
					solicitacao.getTipoOrigemSolicitacao().setNome(parseString(origemSolicitacao));	
				}
				
				solicitacao.setDataHomologacaoProReitor(parseDate(obj[i++]));
				solicitacao.setDataHomologacaoDAV(parseDate(obj[i++]));
				
			}
			
			Object idIes = obj[i++];
			if(idIes != null)
				solicitacao.getIes().setId(parseLong(idIes));
			
				if(!mapa.containsKey(nomeTipoSolicitacao))
					mapa.put(nomeTipoSolicitacao, new HashMap<String, List<SolicitacaoCoordenador>>());
				
				if(!mapa.get(nomeTipoSolicitacao).containsKey(nomeIes))
					mapa.get(nomeTipoSolicitacao).put(nomeIes, new ArrayList<SolicitacaoCoordenador>());
				
				if(!mapa.get(nomeTipoSolicitacao).get(nomeIes).contains(solicitacao))
					mapa.get(nomeTipoSolicitacao).get(nomeIes).add(solicitacao);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por realizar uma consulta geral das solicitações
	 * 
	 * @param numero
	 * @param ano
	 * @param idIes
	 * @param idPrograma
	 * @param idTipo
	 * @param idSituacao
	 * @param periodoInicial
	 * @param periodoFinal
	 * @param paginacao
	 * @param tipoFinanciador
	 * @return
	 * @throws Exception 
	 * @throws  
	 */
	public Collection<SolicitacaoCoordenador> findGeral(Long numero, Integer ano, List<InstituicaoEnsino> idIes, Long idPrograma, Long idAreaAvaliacao,
			Long idTipo, long[] idSituacoes, Date periodoInicial, Date periodoFinal, Long idModalidade, String financiador, String programaFomento, 
			PaginacaoListagem paginacao, String tipoFinanciador, Long idTipoSolicitante, String identificadorVeiculo, String nomeVeiculo) throws  Exception{
		boolean whereNumero = (numero != null && numero > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		boolean whereIes = (idIes != null && idIes.size() > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereAreaAvaliacao = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean whereSituacao = (idSituacoes != null && idSituacoes.length > 0 ? true : false);
		boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		boolean whereFinanciador = (financiador != null && !ValidatorUtil.isEmpty(financiador) ? true : false);
		boolean whereProgFomentoExterno = (programaFomento != null && !ValidatorUtil.isEmpty(programaFomento) ? true : false);
		boolean whereTipoFinanciador = (tipoFinanciador != null && !ValidatorUtil.isEmpty(tipoFinanciador) ? true : false);
		boolean whereIdentificadorVeiculo = (identificadorVeiculo != null && !ValidatorUtil.isEmpty(identificadorVeiculo) ? true : false);
		boolean whereNomeVeiculo = (nomeVeiculo != null && !ValidatorUtil.isEmpty(nomeVeiculo) ? true : false);
		
		
		boolean whereTipoSolicitante = (idTipoSolicitante != null && idTipoSolicitante > 0 ? true : false);
		
		String select = "SELECT  progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
			"programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, area.id_area_conhecimento, area.nm_area_conhecimento, areaAv.id_area_avaliacao, areaAv.nm_area_avaliacao, ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, " +
			"status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
			"solicitacao.ds_solicitacao, solicitacao.dh_solicitacao," +
			
			"rel_pessoa.id_relacionamento," +
			"pessoaSolicitante.id_pessoa as idSolicitante, pessoaSolicitante.nm_pessoa as nomeSolicitante, tpPapelSolicitante.id_tipo_papel, tpPapelSolicitante.ds_tipo_papel, " +
			" ( " +
			"	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
			"	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
			"	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
			"	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " +
			" ) as dt_hom_pro_reitor ";
			
			if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
				select += ", scv.id_sol_cadastro_veiculo, scv.nm_veiculo, ident.ID_IDENTIFICADOR_SOLICITACAO, ident.cd_identificador_registrado ";
			}
			
			if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
				if(tipoFinanciador.equals(Pessoa.TIPO_JURIDICA))
					select += ", solFinan.id_solicitacao_agencia_fomento, dadosPJ.nm_pessoa as financiadorPJ, dadosPJ.ds_identificador_registrado as identificadorPJ, " +
							" dadosPJ.id_tp_identificador_registrado, dadosPJ.nm_fantasia ";
				else
					select += ", solFinan.id_solicitacao_agencia_fomento, dadosPF.nm_pessoa as financiadorPF, dadosPF.ds_identificador_registrado as identificadorPF, " +
							" dadosPF.id_tp_identificador_registrado";
				
				select += ", papelPre.id_papel_pessoa, papelPre.id_tipo_papel as id_tp_papel_pre, pessoaPre.id_pessoa, " +
						"pessoaPre.nm_pessoa as financiador, irPre.DS_IDENTIFICADOR_REGISTRADO, irPre.ID_TIPO_IDENTIFICADOR, " +
						"tir.ds_tipo_identificador";
			}
			
			if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO)
				select += ", solFomen.ID_SOL_PROG_FOMENTO_EXTERNO, solFomen.NM_PROGRAMA_EXTERNO, pessoafinanciador.nm_pessoa as nmFinanciador ";
				
		String sql = " FROM ppg_gestao.solicitacao_alteracao solicitacao " +			
			
			"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
			"	(rel_pessoa.id_relacionamento = solicitacao.id_relacionamento) " +
			"INNER JOIN corporativo.papel_pessoa super_papel ON " +
			"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
			"LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
			"	( pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO ) " +
			
			"INNER JOIN corporativo.papel_pessoa sub_papel ON " +
			"	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
			"INNER JOIN corporativo.pessoa pessoaSolicitante ON " +
			"	(sub_papel.id_pessoa = pessoaSolicitante.id_pessoa) " +
			"INNER JOIN corporativo.tipo_papel_pessoa tpPapelSolicitante on tpPapelSolicitante.id_tipo_papel = sub_papel.id_tipo_papel " +
			
			" left join ppg_gestao.sol_alteracao_programa sol_alt_prog on sol_alt_prog.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
			" left join ppg_gestao.sol_alteracao_curso sol_alt_curso on sol_alt_curso.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
			" left join curso.curso_ppg curso_sol on curso_sol.ID_curso = sol_alt_curso.ID_CURSO " +
			
			
			"LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa or sol_alt_prog.ID_PROGRAMA = programa.id_programa or curso_sol.id_programa = programa.id_programa) " +
			"LEFT JOIN PPG_GESTAO.programa_modalidade progModalidade ON" +
			"	progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +		
			"LEFT JOIN corporativo.area_conhecimento area ON " +
			"	programa.ID_AREA_CONHECIMENTO_ATUAL = area.ID_AREA_CONHECIMENTO " +			
			"LEFT JOIN corporativo.area_avaliacao areaAv ON " +
			"	areaAv.id_area_avaliacao = area.id_area_avaliacao " +			
			"INNER JOIN corporativo.instituicao_ensino ies ON " +
			"	super_papel.ID_PESSOA = ies.id_instituicao_ensino " +
			"INNER JOIN corporativo.pessoa pessoa_ies ON " +
			"	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
			"INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON " +
			"	solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao " +			
			" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL  ";
		
		if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
			
			sql+=" LEFT JOIN ppg_online.sol_cadastro_veiculo scv on scv.id_solicitacao = solicitacao.id_solicitacao "+
				 " LEFT JOIN ppg_online.identificador_sol_cad_veiculo ident on ident.ID_SOL_CADASTRO_VEICULO = scv.ID_SOL_CADASTRO_VEICULO ";
		}
		
		if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
			sql +=  " INNER JOIN ppg_gestao.SOLICITACAO_AGENCIA_FOMENTO solFinan ON solFinan.ID_SOLICITACAO = solicitacao.id_solicitacao " +
					" LEFT JOIN PPG_GESTAO.SOL_AGENCIA_FOMENTO_PF dadosPF on solFinan.id_solicitacao_agencia_fomento = dadosPF.id_sol_agencia_fomento_pf " +
					" LEFT JOIN PPG_GESTAO.SOL_AGENCIA_FOMENTO_PJ dadosPJ on solFinan.id_solicitacao_agencia_fomento = dadosPJ.id_sol_agencia_fomento_pj ";
					
			sql += "LEFT JOIN ppg_gestao.SOLICITACAO_AGENCIA_FOMENTO solFinan ON solFinan.ID_SOLICITACAO = solicitacao.id_solicitacao " +
				"LEFT JOIN CORPORATIVO_PRE.PAPEL_PESSOA papelPre on solFinan.id_papel_pessoa = papelPre.id_papel_pessoa " +
				"LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPre on papelPre.id_pessoa = pessoaPre.id_pessoa " +
				"LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre on pessoaPre.id_pessoa = irPre.id_pessoa "+
				"LEFT JOIN CORPORATIVO_PRE.PESSOA_FISICA pFisica on pessoaPre.id_pessoa = pFisica.id_pessoa_fisica " +
				"LEFT JOIN CORPORATIVO_PRE.PESSOA_JURIDICA pJuridPre on pessoaPre.id_pessoa = pJuridPre.id_pessoa_juridica ";
				
			sql += "LEFT JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir on irPre.ID_TIPO_IDENTIFICADOR = tir.ID_TIPO_IDENTIFICADOR ";
		}
		
		if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO){
			sql += " INNER JOIN ppg_gestao.SOL_PROGRAMA_FOMENTO_EXTERNO solFomen ON solFomen.ID_SOLICITACAO = solicitacao.id_solicitacao " +
				   " LEFT JOIN CORPORATIVO.papel_pessoa papelFinanciador ON solfomen.id_agencia_fomento = papelfinanciador.id_papel_pessoa " +
				   " LEFT JOIN CORPORATIVO.pessoa pessoaFinanciador ON papelfinanciador.id_pessoa = pessoafinanciador.id_pessoa ";			
		}
		
		sql += "WHERE 1 = 1 ";
		if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
			if(whereIdentificadorVeiculo)
				sql += " AND REPLACE(ident.CD_IDENTIFICADOR_REGISTRADO, '-', '') = :identificadorVeiculo ";
			if(whereNomeVeiculo)
				sql += " AND " + SQLUtil.gerarLikeSemAcentos("scv.nm_veiculo", "'%' || :nomeVeiculo || '%'") + " ";
		}
		
		if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){	
			if(whereTipoFinanciador){
				if(tipoFinanciador.equals(Pessoa.TIPO_FISICA)){
					sql +=  " AND ( dadosPF.id_tp_identificador_registrado IN (" + TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") " +
							" AND irPre.id_tipo_identificador IN (" + TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ) ";
				} else {
					sql +=  " AND  ( dadosPJ.id_tp_identificador_registrado IN (" + TipoIdentificadorRegistrado.CNPJ + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") " +
							" AND irPre.id_tipo_identificador IN (" + TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ) ";
				}
			}		
		}
			
		if(whereNumero)
			sql += "AND solicitacao.nr_solicitacao = :numero ";
		
		if(whereTipoSolicitante)
			sql += "AND sub_papel.id_tipo_papel = :idTipoSolicitante ";
		
		if(whereAno)
			sql += "AND solicitacao.an_solicitacao = :ano ";
		
		if(whereIes)
			sql += "AND " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino", idIes);
		
		if(wherePrograma)
			sql += "AND programa.id_programa = :idPrograma ";
		
		if(whereFinanciador){
			if(tipoFinanciador.equals(Pessoa.TIPO_FISICA)){
				sql += " AND (" + SQLUtil.gerarLikeSemAcentos("dadosPF.nm_pessoa", "'%' || :financiador || '%'") + " " +
					" OR " + SQLUtil.gerarLikeSemAcentos("dadosPF.ds_identificador_registrado", "'%' || :financiador || '%'");
			} else {
				sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_pessoa", "'%' || :financiador || '%'") + " " +
					" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.ds_identificador_registrado", "'%' || :financiador || '%'") + " " +
					" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_fantasia", "'%' || :financiador || '%' ");
			}
			
			sql += " OR " + SQLUtil.gerarLikeSemAcentos("pessoaPre.nm_pessoa", "'%' || :financiador || '%'") + " " +
			" OR  " + SQLUtil.gerarLikeSemAcentos("irPre.ds_identificador_registrado", "'%' || :financiador || '%'") + " " +
			" OR  " + SQLUtil.gerarLikeSemAcentos("pessoaPre.nm_pessoa", "'%' || :financiador || '%'") + " " +
			" OR  " + SQLUtil.gerarLikeSemAcentos("pJuridPre.nm_fantasia_pessoa_juridica", "'%' || :financiador || '%'") + " ) ";
		}
		
		if(whereProgFomentoExterno)
			sql += "AND " + SQLUtil.gerarLikeSemAcentos("solFomen.NM_PROGRAMA_EXTERNO", "'%' || :programaFomento || '%'") + " ";
		
		if(whereAreaAvaliacao)
			sql += "AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";
		
		if(whereTipo)
			sql += "AND solicitacao.id_tipo_solicitacao_alteracao = :idTipo ";
		
		if( whereSituacao ) {
			sql += (" and status.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
		}
		
		if(whereModalidade) {
			sql+=" and progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		}
		
		if(wherePeriodo){
			sql += "AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if(periodoInicial != null){
			sql += "AND :periodoInicial <= TRUNC(solicitacao.dh_solicitacao) ";
		} else if(periodoFinal !=null){
			sql += "AND TRUNC(solicitacao.dh_solicitacao) <= :periodoFinal ";
		}
		
		sql += "ORDER BY solicitacao.an_solicitacao DESC, solicitacao.dh_solicitacao , pessoa_ies.nm_pessoa, programa.nm_programa";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);
		
		if(whereNumero)
			q.setParameter("numero", numero);
		
		if(whereTipoSolicitante)		
			q.setParameter("idTipoSolicitante", idTipoSolicitante);
		
		if(whereAno)
			q.setParameter("ano", ano);
		
		if(wherePrograma)
			q.setParameter("idPrograma", idPrograma);	
		
		if(whereFinanciador)
			q.setParameter("financiador", "%"+financiador.toUpperCase()+"%");
		
		if(whereProgFomentoExterno)
			q.setParameter("programaFomento", "%"+programaFomento.toUpperCase()+"%");
		
		if(whereAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);		
		
		if(whereTipo)
			q.setParameter("idTipo", idTipo);
		
		if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
			if(whereIdentificadorVeiculo)
				q.setParameter("identificadorVeiculo", identificadorVeiculo);
			if(whereNomeVeiculo)
				q.setParameter("nomeVeiculo", nomeVeiculo.toUpperCase());
		}
		
		if(wherePeriodo){
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		} else if(periodoInicial != null){
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		} else if(periodoFinal !=null){
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}
		
		if(whereModalidade) {	
			q.setParameter("idModalidade",  idModalidade);
		}
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);
			
			if(whereNumero)
				count.setParameter("numero", numero);
			
			if(whereTipoSolicitante)		
				count.setParameter("idTipoSolicitante", idTipoSolicitante);
			
			if(whereAno)
				count.setParameter("ano", ano);
			
			if(wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if(whereFinanciador)
				count.setParameter("financiador", "%"+financiador.toUpperCase()+"%");
			
			if(whereProgFomentoExterno)
				count.setParameter("programaFomento", "%"+programaFomento.toUpperCase()+"%");
			
			if(whereAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(whereTipo)
				count.setParameter("idTipo", idTipo);
			
			if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
				if(whereIdentificadorVeiculo)
					count.setParameter("identificadorVeiculo", identificadorVeiculo);
				if(whereNomeVeiculo)
					count.setParameter("nomeVeiculo", nomeVeiculo.toUpperCase());
			}
			
			if(wherePeriodo){
				count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
				count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			} else if(periodoInicial != null){
				count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			} else if(periodoFinal !=null){
				count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			}
			
			if(whereModalidade) {	
				count.setParameter("idModalidade",  idModalidade);
			}
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();
		
		for(Object[] obj: lista){
			int j = 0;
			SolicitacaoCoordenador s = new SolicitacaoCoordenador();
			s.setPrograma(new Programa());
			s.getPrograma().setAreaConhecimento(new AreaConhecimento());
			s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			s.setIes(new InstituicaoEnsino());
			
			
			s.getPrograma().setModalidade(new ProgramaModalidade());
			
			Object idProgModalidade = (obj[j++]);
			Object 	nomeModalidade =  obj[j++];
			if(idProgModalidade != null) {				
				
				s.getPrograma().getModalidade().setId(((BigDecimal) idProgModalidade).longValue());
				s.getPrograma().getModalidade().setNome(nomeModalidade.toString());
			}
			
			
			s.setId(((BigDecimal)obj[j++]).longValue());
			s.setNumero(((BigDecimal)obj[j++]).longValue());
			s.setAno(((BigDecimal)obj[j++]).intValue());
			
			
			
			Object idProg = (obj[j++]);
			Object nomeProg = (obj[j++]);
			Object 	codProg =  obj[j++];
			if(idProg != null){
				s.getPrograma().setId(((BigDecimal) idProg).longValue());
				s.getPrograma().setNome(nomeProg.toString());
				s.getPrograma().setCodigo(codProg.toString());
			}
			
			
			Object idAreaConhecimento = (obj[j++]);
			Object nomeAreaConhecimento = (obj[j++]);
			Object idAreaAv = (obj[j++]);
			Object nomeAreaAv = (obj[j++]);
			if(idAreaConhecimento != null) {
				s.getPrograma().getAreaConhecimento().setId(((BigDecimal)idAreaConhecimento).longValue());
				s.getPrograma().getAreaConhecimento().setNome((String)nomeAreaConhecimento);			
				s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal)idAreaAv).longValue());
				s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)nomeAreaAv);				
			}
						
			s.getIes().setId(((BigDecimal)obj[j++]).longValue());
			s.getIes().setNmPessoa((String)obj[j++]);
			s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
			s.setTipo(((BigDecimal)obj[j++]).longValue());
			s.getTipo().setDescricao((String)obj[j++]);
			s.setDescricao(parseString(obj[j++]));
			s.setDataSolicitacao((Date)obj[j++]);
			
			Long idRelacionamentoSolicitante = ((BigDecimal)obj[j++]).longValue();
			s.setRelacionamento(new RelacionamentoPessoa());
			s.getRelacionamento().setSubPapel(new PapelPessoa());
			s.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			s.getRelacionamento().setId(idRelacionamentoSolicitante);
			s.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
			s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
			s.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
			s.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[j++]);
			
			s.setDataHomologacaoProReitor(parseDate(obj[j++]));
			
			if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
				SolicitacaoCadastroVeiculo scv = new SolicitacaoCadastroVeiculo();
				scv.setId(((BigDecimal)obj[j++]).longValue());
				scv.setNmVeiculo((String)obj[j++]);
				
				Object idIdentSolicitacao = obj[j++];
				Object cdIdentSolicitacao = obj[j++];
				
				scv.setIdentificadorSolicitacaoCadastroVeiculo(new IdentificadorSolicitacaoCadastroVeiculo());
				if(!ValidatorUtil.isEmpty(idIdentSolicitacao)){
					scv.getIdentificadorSolicitacaoCadastroVeiculo().setId(((BigDecimal)idIdentSolicitacao).longValue());
					scv.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado((String)cdIdentSolicitacao);
				}				
				s.setSolicitacaoCadastroVeiculo(scv);
			}
			
			if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
								
				SolicitacaoFinanciador solFinan = new SolicitacaoFinanciador();
				
				if(tipoFinanciador.equals(Pessoa.TIPO_JURIDICA)){
					
					solFinan.iniciarPessoaJuridica();
					solFinan.getDadosPessoaJuridica().setId(parseLong(obj[j++]));
					solFinan.getDadosPessoaJuridica().setNomePessoa(parseString(obj[j++]));
					solFinan.getDadosPessoaJuridica().setDsIdentificadorRegistrado(parseString(obj[j++]));
					solFinan.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[j++])));
					solFinan.getDadosPessoaJuridica().setNomeFantasia(parseString(obj[j++]));
					// Pula os campos referentes a PF
					j += 3;
					
				} else {

					solFinan.iniciarPessoaFisica();
					solFinan.getDadosPessoaFisica().setId(parseLong(obj[j++]));
					// Pula os campos referentes a PJ
					j += 4;
					solFinan.getDadosPessoaFisica().setNomePessoa(parseString(obj[j++]));
					solFinan.getDadosPessoaFisica().setDsIdentificadorRegistrado(parseString(obj[j++]));
					solFinan.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[j++])));
					
				}
				
				if (solFinan.getDadosPessoaFisica() == null && solFinan.getDadosPessoaJuridica() == null) {
					PapelPessoaPre papelPre = new PapelPessoaPre();
	
	                papelPre.setId(((BigDecimal)obj[j++]).longValue());
	                papelPre.setTipoPapel(new TipoPapelPessoa());
	                papelPre.getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
	                papelPre.setPessoa(new PessoaPre());
	                papelPre.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
	                papelPre.getPessoa().setNome((String)obj[j++]);
	                papelPre.getPessoa().setIdentificador(new IdentificadorRegistradoPre());
	                papelPre.getPessoa().getIdentificador().setNumero((String)obj[j++]);
	                papelPre.getPessoa().getIdentificador().setTipo(new TipoIdentificadorRegistrado(((BigDecimal)obj[j++]).longValue()));
	                papelPre.getPessoa().getIdentificador().getTipo().setDsTipoIdentificador((String)obj[j++]);
	
	                solFinan.setPapelPessoa(papelPre);
                
				} else
					j += 7;
	                
                copiarDadosPessoaPre(solFinan);
				
				s.setSolicitacaoFinanciador(solFinan);
			}
			
			if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO){
				SolicitacaoProgramaFomentoExterno solProgFom = new SolicitacaoProgramaFomentoExterno();
				solProgFom.setFinanciador(new Financiador());
				solProgFom.getFinanciador().setPapelPessoa(new PapelPessoa());
				solProgFom.getFinanciador().getPapelPessoa().setPessoa(new PessoaFisica());
				solProgFom.setId(((BigDecimal)obj[j++]).longValue());
				solProgFom.setNmProgramaExterno((String)obj[j++]);
				solProgFom.getFinanciador().getPessoa().setNmPessoa((String) obj[j++]);
				
				s.setSolicitacaoProgramaFomentoExterno(solProgFom);
			}
			
			if( ! solicitacoes.contains(s)) {
				solicitacoes.add(s);
			}
			
		}
		
		return solicitacoes;
		
	}
	
	/**
	 * Responsável por recuperar todos os cursos de uma solicitação de descredenciamento
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<SolicitacaoAlteracaoCurso> findCursosBySolicitacao(long idSolicitacao){
		String hql = "SELECT DISTINCT(solAltCurso) " +
				"FROM SolicitacaoCoordenador solicitacao " +
				"JOIN solicitacao.solicitacaoAlteracaoCurso solAltCurso " +
				"WHERE solicitacao.id = :idSolicitacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		
		@SuppressWarnings("unchecked")
		List<SolicitacaoAlteracaoCurso> lista = q.getResultList();
				
		return lista;
	}
	
	/**
	 * Responsável por recuperar as solicitações de mudança de área pendentes de homologação 
	 * dos coordenadores de área
	 * 
	 * @param idArea
	 * @param status
	 * @return
	 * @throws Exception 
	 * @throws  
	 */
	public Collection<SolicitacaoCoordenador> mudancasAreaPendentesHomologacaoCoordenadorArea(long idArea, int status) throws Exception{
		String sql = 
				"SELECT solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
				"tipo.ID_TP_SOL_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, sol_programa.id_solicitacao_alt_programa, pessoa_ies.id_pessoa, " +
				"pessoa_ies.nm_pessoa, status.ST_SOLICITACAO_ALTERACAO, solicitacao.ds_solicitacao, solicitacao.dh_solicitacao, " +
				"programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, area.id_area_conhecimento AS idArea, " +
				"area.cd_area_conhecimento AS codigoArea, area.nm_area_conhecimento AS nomeArea, " +
				"tipoArea.id_tipo_area_conhecimento AS idTipoArea, tipoArea.NM_TIPO_AREA_CONHECIMENTO AS descricaoTipoArea, " +
				"areaAva.id_area_avaliacao AS idAreaAva, areaAva.nm_area_avaliacao AS nomeAreaAva, " +
				"novaArea.id_area_conhecimento AS idNovaArea, novaArea.cd_area_conhecimento AS codigoNovaArea, " +
				"novaArea.nm_area_conhecimento AS nomeNovaArea, tipoNovaArea.id_tipo_area_conhecimento AS idTipoNovaArea, " +
				"tipoNovaArea.NM_TIPO_AREA_CONHECIMENTO AS descricaoTipoNovaArea, novaAreaAva.id_area_avaliacao AS idNovaAreaAva, " +
				"novaAreaAva.nm_area_avaliacao AS nomeNovaAreaAva, " +
				"coordenador.id_relacionamento_programa_ies " +
				"FROM ppg_gestao.solicitacao_alteracao solicitacao " +
				"INNER JOIN corporativo.relacionamento_programa_ies coordenador ON " +
				"	solicitacao.id_relacionamento_programa_ies = coordenador.id_relacionamento_programa_ies " +
				
				"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
				"	(rel_pessoa.id_relacionamento = coordenador.id_relacionamento)" +
				"INNER JOIN corporativo.papel_pessoa super_papel ON " +
				"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel)" +
				
				"INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
				"	(coordenador.id_programa_snpg = pIes.id_programa AND super_papel.id_pessoa = pIes.ID_INSTITUICAO_ENSINO)" +
				"INNER JOIN corporativo.instituicao_ensino ies ON " +
				"	pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"INNER JOIN corporativo.pessoa pessoa_ies ON " +
				"	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
				"INNER JOIN ppg_gestao.sol_alteracao_programa sol_programa ON " +
				"	solicitacao.id_solicitacao = sol_programa.id_solicitacao " +
				"INNER JOIN ppg_gestao.programa_ppg programa ON " +
				"	sol_programa.id_programa = programa.id_programa " +
				"INNER JOIN corporativo.area_conhecimento area ON " +
				"	sol_programa.id_area_conhecimento_atual = area.id_area_conhecimento " +
				"INNER JOIN corporativo.tipo_area_conhecimento tipoArea ON " +
				"	area.id_tipo_area_conhecimento = tipoArea.id_tipo_area_conhecimento " +
				"INNER JOIN corporativo.area_avaliacao areaAva ON " +
				"	area.id_area_avaliacao = areaAva.id_area_avaliacao " +
				"INNER JOIN corporativo.area_conhecimento novaArea ON " +
				"	sol_programa.ID_AREA_CONHECIMENTO_NOVA = novaArea.id_area_conhecimento " +
				"INNER JOIN corporativo.tipo_area_conhecimento tipoNovaArea ON " +
				"	novaArea.id_tipo_area_conhecimento = tipoNovaArea.id_tipo_area_conhecimento " +
				"INNER JOIN corporativo.area_avaliacao novaAreaAva ON " +
				"	novaArea.id_area_avaliacao = novaAreaAva.id_area_avaliacao " +
				"INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON " +
				"	solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = tipo.ID_TP_SOL_ALTERACAO " +
				" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				"WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = ? " +
				"	AND status.ST_SOLICITACAO_ALTERACAO = ? ";
				
		
		//INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL
		//WHERE status.ST_SOLICITACAO_ALTERACAO
		
				if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM)
					sql +="AND areaAva.id_area_avaliacao = ? ";
				
				if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO)
					sql +="AND novaAreaAva.id_area_avaliacao = ? ";
				
				sql +="ORDER BY pessoa_ies.nm_pessoa, programa.nm_programa";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter(1, TipoSolicitacao.MUDANCA_AREA_BASICA);
			q.setParameter(2, status);
			q.setParameter(3, idArea);
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			Collection<SolicitacaoCoordenador> solicitacoes = 
					new ArrayList<SolicitacaoCoordenador>();
					
			for(int i = 0; i < lista.size(); i++){
				SolicitacaoCoordenador s = new SolicitacaoCoordenador();
				s.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
				s.setIes(new InstituicaoEnsino());
				s.setTipo(new TipoSolicitacao());
				
				Programa programa = new Programa();
				
				AreaConhecimento novaArea = new AreaConhecimento();
				novaArea.setAreaAvaliacao(new AreaAvaliacao());
				
				AreaConhecimento areaAntiga = new AreaConhecimento();
				areaAntiga.setAreaAvaliacao(new AreaAvaliacao());
				
				Object[] obj = (Object[])lista.get(i);
				int j = 0;
				
				s.setId(((BigDecimal)obj[j++]).longValue());
				s.setNumero(((BigDecimal)obj[j++]).longValue());
				s.setAno(((BigDecimal)obj[j++]).intValue());
				s.getTipo().setId(((BigDecimal)obj[j++]).longValue());
				s.getTipo().setDescricao((String)obj[j++]);
				s.getSolicitacaoAlteracaoPrograma().setId(((BigDecimal)obj[j++]).longValue());
				s.getIes().setId(((BigDecimal)obj[j++]).longValue());
				s.getIes().setNmPessoa((String)obj[j++]);
				s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
				s.setDescricao(parseString(obj[j++]));
				s.setDataSolicitacao((Date)obj[j++]);
				
				programa.setId(((BigDecimal)obj[j++]).longValue());
				programa.setNome((String)obj[j++]);
				programa.setCodigo((String)obj[j++]);
				
				areaAntiga.setId(((BigDecimal)obj[j++]).intValue());
				areaAntiga.setCodigo((String)obj[j++]);
				areaAntiga.setNome((String)obj[j++]);
				areaAntiga.setTipoAreaConhecimento(new TipoAreaConhecimento());
				areaAntiga.getTipoAreaConhecimento().setId(((BigDecimal)obj[j++]).intValue());
				areaAntiga.getTipoAreaConhecimento().setDenominacao((String)obj[j++]);
				areaAntiga.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
				areaAntiga.getAreaAvaliacao().setNome((String)obj[j++]);
				
				novaArea.setId(((BigDecimal)obj[j++]).intValue());
				novaArea.setCodigo((String)obj[j++]);
				novaArea.setNome((String)obj[j++]);
				novaArea.setTipoAreaConhecimento(new TipoAreaConhecimento());
				novaArea.getTipoAreaConhecimento().setId(((BigDecimal)obj[j++]).intValue());
				novaArea.getTipoAreaConhecimento().setDenominacao((String)obj[j++]);
				novaArea.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
				novaArea.getAreaAvaliacao().setNome((String)obj[j++]);
				
				s.setPrograma(programa);
				s.getSolicitacaoAlteracaoPrograma().setPrograma(programa);
				s.getSolicitacaoAlteracaoPrograma().setAreaAntiga(areaAntiga);
				s.getSolicitacaoAlteracaoPrograma().setNovaAreaConhecimento(novaArea);
				
				Object relacionamento = obj[j++];
				s.getRelacionamento().setId(relacionamento!= null ? ((BigDecimal)relacionamento).longValue() : 0);
				
				solicitacoes.add(s);
			}
			
			return solicitacoes;
	}
	
	/**
	 * Responsável por recuperar a quantidade de solicitações de mudança de área pendentes 
	 * de homologação dos coordenadores de área
	 * 
	 * @param idArea
	 * @param status
	 * @return
	 */
	public long qtdmudancasAreaPendentesHomologacaoCoordenadorArea(long idArea, int status){
		
		// Também serão contadas as solicitações que foram retornadas para os coordenadores de area
		int statusRetornada = 0;
		if (status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM)
			statusRetornada = StatusSolicitacao.RETORNADA_COORD_AREA_ORIGEM;
		if (status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO)
			statusRetornada = StatusSolicitacao.RETORNADA_COORD_AREA_DESTINO;
		
		String sql = 
				"SELECT count(distinct solicitacao.id_solicitacao) " +
				"FROM ppg_gestao.solicitacao_alteracao solicitacao " +				
				
				"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
				"	(rel_pessoa.id_relacionamento = solicitacao.id_relacionamento)" +
				"INNER JOIN corporativo.papel_pessoa super_papel ON " +
				"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel)" +			
				
				"INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
				"	(super_papel.id_pessoa = pIes.ID_INSTITUICAO_ENSINO)" +
				"INNER JOIN ppg_gestao.sol_alteracao_programa sol_programa ON " +
				"	solicitacao.id_solicitacao = sol_programa.id_solicitacao " +
				"INNER JOIN corporativo.area_conhecimento area ON " +
				"	sol_programa.id_area_conhecimento_atual = area.id_area_conhecimento " +
				"INNER JOIN corporativo.area_avaliacao areaAva ON " +
				"	area.id_area_avaliacao = areaAva.id_area_avaliacao ";
		if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO){
			sql += 
				"INNER JOIN corporativo.area_conhecimento novaArea ON " +
				"	sol_programa.ID_AREA_CONHECIMENTO_NOVA = novaArea.id_area_conhecimento " +
				"INNER JOIN corporativo.tipo_area_conhecimento tipoNovaArea ON " +
				"	novaArea.id_tipo_area_conhecimento = tipoNovaArea.id_tipo_area_conhecimento " +
				"INNER JOIN corporativo.area_avaliacao novaAreaAva ON " +
				"	novaArea.id_area_avaliacao = novaAreaAva.id_area_avaliacao ";
		}
			sql += 
				" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				"WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipoSolicitacao " +
				"	AND ( status.ST_SOLICITACAO_ALTERACAO = :idStatus OR status.ST_SOLICITACAO_ALTERACAO = :idStatusRetornada ) ";
				
				if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM)
					sql +="AND areaAva.id_area_avaliacao = :idArea ";
				
				if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO)
					sql +="AND novaAreaAva.id_area_avaliacao = :idArea ";
				
			
				//INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL
				//WHERE status.ST_SOLICITACAO_ALTERACAO
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idTipoSolicitacao", TipoSolicitacao.MUDANCA_AREA_BASICA);
			q.setParameter("idStatus", status);
			q.setParameter("idStatusRetornada", statusRetornada);
			q.setParameter("idArea", idArea);
			return ((BigDecimal)q.getSingleResult()).longValue();
	}
	
	/**
	 * Responsável por recuperar as solicitações de mudança de área dos coordenadores de área
	 * 
	 * @param idArea
	 * @param status
	 * @return
	 * @throws Exception 
	 * @throws  
	 */
	public Collection<SolicitacaoCoordenador> mudancasAreaHomologacaoCoordenadorArea(long idArea, int status, Long numero, Integer ano, List<InstituicaoEnsino> idIes,
			Long idTipo, Long idPrograma, Date periodoInicial, Date periodoFinal, Long idModalidade, Long idTipoSolicitante, PaginacaoListagem paginacao) throws Exception{
		
		// Também serão consideradas as solicitações que foram retornadas para os coordenadores de area
		int statusRetornada = 0;
		if (status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM)
			statusRetornada = StatusSolicitacao.RETORNADA_COORD_AREA_ORIGEM;
		if (status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO)
			statusRetornada = StatusSolicitacao.RETORNADA_COORD_AREA_DESTINO;
		
		boolean whereNumero = (numero != null && numero > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		boolean whereIes = (idIes != null && idIes.size() > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
		
		boolean whereTipoSolicitante = (idTipoSolicitante != null && idTipoSolicitante > 0 ? true : false);
		
		String select = "SELECT solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
				"tipo.ID_TP_SOL_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, sol_programa.id_solicitacao_alt_programa, pessoa_ies.id_pessoa, " +
				"pessoa_ies.nm_pessoa, status.ST_SOLICITACAO_ALTERACAO, solicitacao.ds_solicitacao, solicitacao.dh_solicitacao, " +
				"programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, " +
				"area.id_area_conhecimento AS idArea, area.cd_area_conhecimento AS codigoArea, area.nm_area_conhecimento AS nomeArea, " +
				"tipoArea.id_tipo_area_conhecimento AS idTipoArea, tipoArea.NM_TIPO_AREA_CONHECIMENTO AS descricaoTipoArea, " +
				"areaAva.id_area_avaliacao AS idAreaAva, areaAva.nm_area_avaliacao AS nomeAreaAva, " +
				"novaArea.id_area_conhecimento AS idNovaArea, novaArea.cd_area_conhecimento AS codigoNovaArea, " +
				"novaArea.nm_area_conhecimento AS nomeNovaArea, tipoNovaArea.id_tipo_area_conhecimento AS idTipoNovaArea, " +
				"tipoNovaArea.NM_TIPO_AREA_CONHECIMENTO AS descricaoTipoNovaArea, novaAreaAva.id_area_avaliacao AS idNovaAreaAva, " +
				"novaAreaAva.nm_area_avaliacao AS nomeNovaAreaAva, " +
				"rel_pessoa.id_relacionamento, pessoa.id_pessoa as idPessoaSolicitante, pessoa.nm_pessoa as nmPessoaSolicitante, tipoPapel.id_tipo_papel as tipoPapelSolicitante, tipoPapel.ds_tipo_papel as dsPapelSolicitante ";
		String sql = "FROM ppg_gestao.solicitacao_alteracao solicitacao " +
				
				"INNER JOIN ppg_gestao.sol_alteracao_programa sol_programa ON " +
				"	solicitacao.id_solicitacao = sol_programa.id_solicitacao " +
				"INNER JOIN ppg_gestao.programa_ppg programa ON " +
				"	sol_programa.id_programa = programa.id_programa " +
				
				"INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
				"	(rel_pessoa.id_relacionamento = solicitacao.id_relacionamento)" +
				"INNER JOIN corporativo.papel_pessoa super_papel ON " +
				"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
				
				
				" INNER JOIN corporativo.papel_pessoa sub_papel ON " +
				"	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
				" INNER JOIN corporativo.tipo_papel_pessoa tipoPapel on tipoPapel.id_tipo_papel = sub_papel.id_tipo_papel " +
				
				
				
				"INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
				"	(super_papel.id_pessoa = pIes.ID_INSTITUICAO_ENSINO and programa.id_programa = pIes.id_programa)" +
				"INNER JOIN corporativo.instituicao_ensino ies ON " +
				"	pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
				"INNER JOIN corporativo.pessoa pessoa_ies ON " +
				"	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
				"INNER JOIN corporativo.pessoa pessoa ON " +
				"	sub_papel.id_pessoa = pessoa.id_pessoa " +
				
				
				"INNER JOIN PPG_GESTAO.programa_modalidade progModalidade ON " +
				"	progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +		
				"INNER JOIN corporativo.area_conhecimento area ON " +
				"	sol_programa.id_area_conhecimento_atual = area.id_area_conhecimento " +
				"INNER JOIN corporativo.tipo_area_conhecimento tipoArea ON " +
				"	area.id_tipo_area_conhecimento = tipoArea.id_tipo_area_conhecimento " +
				"INNER JOIN corporativo.area_avaliacao areaAva ON " +
				"	area.id_area_avaliacao = areaAva.id_area_avaliacao " +
				"INNER JOIN corporativo.area_conhecimento novaArea ON " +
				"	sol_programa.ID_AREA_CONHECIMENTO_NOVA = novaArea.id_area_conhecimento " +
				"INNER JOIN corporativo.tipo_area_conhecimento tipoNovaArea ON " +
				"	novaArea.id_tipo_area_conhecimento = tipoNovaArea.id_tipo_area_conhecimento " +
				"INNER JOIN corporativo.area_avaliacao novaAreaAva ON " +
				"	novaArea.id_area_avaliacao = novaAreaAva.id_area_avaliacao " +
				"INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON " +
				"	solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = tipo.ID_TP_SOL_ALTERACAO " +
				" INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				"WHERE solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipoSolicitacao ";
		
				//INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL
				//WHERE status.ST_SOLICITACAO_ALTERACAO
		
				if(whereTipoSolicitante)
					sql += "AND sub_papel.id_tipo_papel = :idTipoSolicitante ";
		
				if (status > 0)
					sql += "	AND ( status.ST_SOLICITACAO_ALTERACAO = :idSituacao OR status.ST_SOLICITACAO_ALTERACAO = :idSituacaoRetornada ) ";
				
				if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM)
					sql +="AND areaAva.id_area_avaliacao = :idArea ";
				
				if(status == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO)
					sql +="AND novaAreaAva.id_area_avaliacao = :idArea ";
				
				if (status == 0)
					sql +="AND ( areaAva.id_area_avaliacao = :idArea ) ";
				
				if(whereNumero)
					sql += "AND solicitacao.nr_solicitacao = :numero ";
				
				if(whereAno)
					sql += "AND solicitacao.an_solicitacao = :ano ";
				
				if(whereIes)
					sql += "AND " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino", idIes);
				
				if(wherePrograma)
					sql += "AND programa.id_programa = :idPrograma ";
				
				if(whereModalidade) {
					sql+=" and progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
				}
				
				if(wherePeriodo){
					sql += "AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :periodoInicial AND :periodoFinal ";
				} else if(periodoInicial != null){
					sql += "AND :periodoInicial <= TRUNC(solicitacao.dh_solicitacao) ";
				} else if(periodoFinal !=null){
					sql += "AND TRUNC(solicitacao.dh_solicitacao) <= :periodoFinal ";
				}
				
				sql +="ORDER BY pessoa_ies.nm_pessoa, programa.nm_programa";
			
			Query q = getEntityManager().createNativeQuery(select + sql);
			
			q.setParameter("idTipoSolicitacao", idTipo);
			
			if(whereTipoSolicitante)		
				q.setParameter("idTipoSolicitante", idTipoSolicitante);
			
			if (status > 0){
				q.setParameter("idSituacao", status);
				q.setParameter("idSituacaoRetornada", statusRetornada);
			}
			q.setParameter("idArea", idArea);	
			
			if(whereNumero)
				q.setParameter("numero", numero);
			
			if(whereAno)
				q.setParameter("ano", ano);
			
			if(wherePrograma)
				q.setParameter("idPrograma", idPrograma);
			
			if(wherePeriodo){
				q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
				q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			} else if(periodoInicial != null){
				q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			} else if(periodoFinal !=null){
				q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			}
			
			if(whereModalidade) {	
				q.setParameter("idModalidade",  idModalidade);
			}
			
			if(paginacao != null){
				Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);
				
				count.setParameter("idTipoSolicitacao", TipoSolicitacao.MUDANCA_AREA_BASICA);
				
				if(whereTipoSolicitante)		
					count.setParameter("idTipoSolicitante", idTipoSolicitante);
				
				if (status > 0){
					count.setParameter("idSituacao", status);
					count.setParameter("idSituacaoRetornada", statusRetornada);
				}
				count.setParameter("idArea", idArea);
				
				if(whereNumero)
					count.setParameter("numero", numero);
				
				if(whereAno)
					count.setParameter("ano", ano);
				
				if(wherePrograma)
					count.setParameter("idPrograma", idPrograma);
				
				if(wherePeriodo){
					count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
					count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
				} else if(periodoInicial != null){
					count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
				} else if(periodoFinal !=null){
					count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
				}
				
				if(whereModalidade) {	
					count.setParameter("idModalidade",  idModalidade);
				}
				
				paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
				
				q.setFirstResult(paginacao.getFirstResult());
				q.setMaxResults(paginacao.getMaxResult());
			}
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			Collection<SolicitacaoCoordenador> solicitacoes = 
					new ArrayList<SolicitacaoCoordenador>();
					
			for(int i = 0; i < lista.size(); i++){
				SolicitacaoCoordenador s = new SolicitacaoCoordenador();
				s.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
				s.setIes(new InstituicaoEnsino());
				s.setTipo(new TipoSolicitacao());
				
				Programa programa = new Programa();
				
				AreaConhecimento novaArea = new AreaConhecimento();
				novaArea.setAreaAvaliacao(new AreaAvaliacao());
				
				AreaConhecimento areaAntiga = new AreaConhecimento();
				areaAntiga.setAreaAvaliacao(new AreaAvaliacao());
				
				Object[] obj = (Object[])lista.get(i);
				int j = 0;
				
				s.setId(((BigDecimal)obj[j++]).longValue());
				s.setNumero(((BigDecimal)obj[j++]).longValue());
				s.setAno(((BigDecimal)obj[j++]).intValue());
				s.getTipo().setId(((BigDecimal)obj[j++]).longValue());
				s.getTipo().setDescricao((String)obj[j++]);
				s.getSolicitacaoAlteracaoPrograma().setId(((BigDecimal)obj[j++]).longValue());
				s.getIes().setId(((BigDecimal)obj[j++]).longValue());
				s.getIes().setNmPessoa((String)obj[j++]);
				s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
				s.setDescricao(parseString(obj[j++]));
				s.setDataSolicitacao((Date)obj[j++]);
				
				programa.setId(((BigDecimal)obj[j++]).longValue());
				programa.setNome((String)obj[j++]);
				programa.setCodigo((String)obj[j++]);
				
				Long idProgModalidade = ((BigDecimal) obj[j++]).longValue();
				String 	nomeModalidade = (String) obj[j++];
				programa.setModalidade(new ProgramaModalidade());
				programa.getModalidade().setId(idProgModalidade);
				programa.getModalidade().setNome(nomeModalidade);
				
				areaAntiga.setId(((BigDecimal)obj[j++]).intValue());
				areaAntiga.setCodigo((String)obj[j++]);
				areaAntiga.setNome((String)obj[j++]);
				areaAntiga.setTipoAreaConhecimento(new TipoAreaConhecimento());
				areaAntiga.getTipoAreaConhecimento().setId(((BigDecimal)obj[j++]).intValue());
				areaAntiga.getTipoAreaConhecimento().setDenominacao((String)obj[j++]);
				areaAntiga.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
				areaAntiga.getAreaAvaliacao().setNome((String)obj[j++]);
				
				programa.setAreaConhecimento(areaAntiga);			
				
				novaArea.setId(((BigDecimal)obj[j++]).intValue());
				novaArea.setCodigo((String)obj[j++]);
				novaArea.setNome((String)obj[j++]);
				novaArea.setTipoAreaConhecimento(new TipoAreaConhecimento());
				novaArea.getTipoAreaConhecimento().setId(((BigDecimal)obj[j++]).intValue());
				novaArea.getTipoAreaConhecimento().setDenominacao((String)obj[j++]);
				novaArea.getAreaAvaliacao().setId(((BigDecimal)obj[j++]).longValue());
				novaArea.getAreaAvaliacao().setNome((String)obj[j++]);
				
				s.setPrograma(programa);
				s.getSolicitacaoAlteracaoPrograma().setPrograma(programa);
				s.getSolicitacaoAlteracaoPrograma().setAreaAntiga(areaAntiga);
				s.getSolicitacaoAlteracaoPrograma().setNovaAreaConhecimento(novaArea);
				
				Long idRelacionamentoSolicitante = ((BigDecimal)obj[j++]).longValue();
				s.setRelacionamento(new RelacionamentoPessoa());
				s.getRelacionamento().setSubPapel(new PapelPessoa());
				s.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
				s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
				
				s.getRelacionamento().setId(idRelacionamentoSolicitante);
				s.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
				s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
				s.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
				s.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[j++]);
				
				solicitacoes.add(s);
			}
			
			return solicitacoes;
	}
	
	/**
	 * Responsável por recuperar as solicitações com mudança de nome de programa de um curso
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param tipoSolicitacao
	 * @param idSituacoes
	 * @param paginacao
	 * @return
	 */
	public Collection<SolicitacaoCoordenador> findSolicitacoesMudancaNomePrograma(Long idPrograma, Long idIes, Long tipoSolicitacao, long[] idSituacoes,PaginacaoListagem paginacao) {		
		
		
		String select = " SELECT DISTINCT prog.id_programa, prog.nm_programa, prog.CD_PROGRAMA_PPG, " +
						" area.nm_area_conhecimento, areaAv.nm_area_avaliacao,  " +
						" solCoordenador.id_solicitacao, solCoordenador.id_tipo_solicitacao_alteracao, " +
						" sit.id_sol_alteracao_situacao, sit.st_solicitacao_alteracao, " +
						" solAltProg.id_solicitacao_alt_programa, solAltProg.nm_programa_destino, solAltProg.nm_programa_origem, " +
						" ies.id_instituicao_ensino, pessoa.nm_pessoa, solCoordenador.dh_solicitacao, pessoaCoord.nm_pessoa as nomeCoord ";
		
		
						//Solicitação do coordenador e situação
		String sql = 	" FROM ppg_gestao.solicitacao_alteracao solCoordenador " +  
						" JOIN ppg_gestao.tipo_sol_alteracao tipo on tipo.ID_TP_SOL_ALTERACAO = solCoordenador.id_tipo_solicitacao_alteracao " +
						" JOIN ppg_gestao.sol_alteracao_situacao sit on sit.id_sol_alteracao_situacao = solCoordenador.ID_SOL_ALT_SITUACAO_ATUAL" +
						
						//Solicitação alteração Programa
						" LEFT JOIN ppg_gestao.sol_alteracao_programa solAltProg on solAltProg.id_solicitacao = solCoordenador.id_solicitacao " +  
		
						//Pessoa Coordenador
						" JOIN corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = solCoordenador.id_relacionamento " +  
						" JOIN corporativo.papel_pessoa papelPessoa on papelPessoa.id_papel_pessoa = relPessoa.id_sub_papel   " +
						" JOIN corporativo.pessoa pessoaCoord on pessoaCoord.id_pessoa = papelPessoa.id_pessoa    " +
		
						//Instituicao de Ensino
						" JOIN corporativo.papel_pessoa super_papel on super_papel.id_papel_pessoa = relPessoa.id_super_papel " +  
						" JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = super_papel.id_pessoa   " +
						" JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino   " +
		
						//Programa, áreas
						" LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes on pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solCoordenador.ID_PROGRAMA_INSTITUICAO_ENSINO " +  
						" LEFT JOIN ppg_gestao.PROGRAMA_PPG prog on (prog.id_programa = pIes.id_programa or prog.id_programa = solAltProg.ID_PROGRAMA)   " +
						" LEFT JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL   " +
						" LEFT JOIN corporativo.area_avaliacao areaAv on area.id_area_avaliacao = areaAv.id_area_avaliacao  " +
						
						" WHERE 1=1 ";
			
		
		if( ! ValidatorUtil.isEmpty(idPrograma)) 
			sql += " AND prog.id_programa = :idPrograma ";
		
		if( ! ValidatorUtil.isEmpty(idIes)) 
			sql += " AND ies.id_instituicao_ensino = :idIes ";
		
		if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) 
			sql += " AND solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao ";
		
		if( ! ValidatorUtil.isEmpty(idSituacoes) ) 
			sql += " AND sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes);
		
		Query q = getEntityManager().createNativeQuery(select + sql.toString());
		
		if( ! ValidatorUtil.isEmpty(idPrograma))
			q.setParameter("idPrograma", idPrograma);

		if( ! ValidatorUtil.isEmpty(idIes))
			q.setParameter("idIes", idIes);
		
		if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) 
			q.setParameter("tipoSolicitacao", tipoSolicitacao);
		
		if(paginacao != null) {
			Query count = getEntityManager().createNativeQuery(" SELECT COUNT(solCoordenador.id_solicitacao) " + sql);
			
			if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) 
				count.setParameter("tipoSolicitacao", tipoSolicitacao);
			
			if( ! ValidatorUtil.isEmpty(idIes)) 
				count.setParameter("idIes", idIes);
			
			if( ! ValidatorUtil.isEmpty(idPrograma)) 
				count.setParameter("idPrograma", idPrograma);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista) {
			
			SolicitacaoCoordenador s = new SolicitacaoCoordenador();
			s.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
			s.setPrograma(new Programa());
			s.getPrograma().setAreaConhecimento(new AreaConhecimento());
			s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			s.setIes(new InstituicaoEnsino());
			s.setStatus(new StatusSolicitacao(-1));
			s.setSituacao(new HistoricoSolicitacao());
			s.setTipo(new TipoSolicitacao());
			
			int i = 0;
			s.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
			s.getPrograma().setNome((String)(obj[i++]));
			s.getPrograma().setCodigo((obj[i++]).toString());
			s.getPrograma().getAreaConhecimento().setNome((String)(obj[i++]));
			s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)(obj[i++]));	
			s.setId(((BigDecimal)obj[i++]).longValue());
			s.getTipo().setId(((BigDecimal)obj[i++]).longValue());

			s.getSituacao().setId(((BigDecimal)obj[i++]).intValue());
			int status = ((BigDecimal)obj[i++]).intValue();
			s.getStatus().setStatus(status);
			s.getSituacao().setStatus(status);
			s.getSolicitacaoAlteracaoPrograma().setId(((BigDecimal)obj[i++]).longValue());
			s.getSolicitacaoAlteracaoPrograma().setNomeNovoPrograma((String)(obj[i++]));
			s.getSolicitacaoAlteracaoPrograma().setNomeAntigoPrograma((String)(obj[i++]));
			s.getIes().setId(((BigDecimal)obj[i++]).longValue());
			s.getIes().setNmPessoa((String)(obj[i++]));
			
			s.setDataSolicitacao((Date)(obj[i++]));
			s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);
			
			solicitacoes.add(s);
		}
		
		return solicitacoes;
	}

	/**
	 * Responsável por recuperar as solicitações de mudança de curso
	 * 
	 * @param idPrograma
	 * @param idIes
	 * @param tipoSolicitacao
	 * @param idSituacoes
	 * @return
	 */
	public Collection<SolicitacaoCoordenador> findSolicitacoesMudancaCurso(Long idPrograma, Long idIes, Long tipoSolicitacao, long[] idSituacoes) {
		StringBuilder sql = new  StringBuilder( 
				" select distinct solCoordenador.id_solicitacao, pessoaCoord.nm_pessoa as nomeCoord, solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO, solCoordenador.dh_solicitacao, ies.id_instituicao_ensino, pessoa.nm_pessoa, prog.id_programa, prog.nm_programa, prog.CD_PROGRAMA_PPG, area.nm_area_conhecimento, areaAv.nm_area_avaliacao, " +
				" sit.ST_SOLICITACAO_ALTERACAO, solAltCurso.ID_SOL_ALTERACAO_CURSO, solAltCurso.nm_curso_origem, solAltCurso.nm_curso_destino, solAltCurso.DT_FUNCIONAMENTO_ORIGEM , solAltCurso.DT_FUNCIONAMENTO_DESTINO, " +
				" grau.id_grau_academico, grau.nm_grau_academico, " +
                " cursoPpg.id_curso, cursoPpg.nm_curso, cursoPpg.DT_FUNCIONAMENTO_PREVISTA "+
                " from ppg_gestao.solicitacao_alteracao solCoordenador " +
                
                
                
				" inner join ppg_online.docente docente on docente.id_docente = solCoordenador.id_relacionamento " +
				" inner join corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = docente.id_docente " +
				" inner join corporativo.papel_pessoa papelPessoa on papelPessoa.id_papel_pessoa = relPessoa.id_sub_papel " +
				" inner join corporativo.pessoa pessoaCoord on pessoaCoord.id_pessoa = papelPessoa.id_pessoa "+
				" inner join ppg_gestao.sol_alteracao_curso solAltCurso on solAltCurso.id_solicitacao = solCoordenador.id_solicitacao "+
                " inner join curso.curso_ppg cursoPpg on cursoPpg.id_curso = solAltCurso.id_curso "+
				" inner join curso.curso curso on cursoPpg.id_curso = curso.id_curso  "+
                " inner join corporativo.grau_academico grau on cursoPpg.id_grau_academico = grau.id_grau_academico " +
                " inner join ppg_gestao.tipo_sol_alteracao tipo on tipo.ID_TP_SOL_ALTERACAO = solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO "+
                
                
                
                " inner join ppg_gestao.programa_instituicao_ensino pIes on pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solCoordenador.ID_PROGRAMA_INSTITUICAO_ENSINO "+
                " inner join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.ID_INSTITUICAO_ENSINO "+
                " inner join corporativo.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino "+
                " inner join ppg_gestao.PROGRAMA_PPG prog on prog.id_programa = pIes.id_programa "+
                " inner join corporativo.area_conhecimento area on area.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL " +
				" inner join corporativo.area_avaliacao areaAv on area.id_area_avaliacao = areaAv.id_area_avaliacao "+
				" inner join ppg_gestao.sol_alteracao_situacao sit on sit.id_solicitacao = solCoordenador.id_solicitacao " +
                " inner join "+

                " ( "+
                		" select max(subSolicitacao.ID_SOL_ALTERACAO_SITUACAO) as id, subSolicitacao.id_solicitacao as id_solicitacao "+
                		" from ppg_gestao.sol_alteracao_situacao subSolicitacao "+
                		" group by subSolicitacao.id_solicitacao "+
                " ) subsit on (subsit.id = sit.id_sol_alteracao_situacao ) "+
				" where 1 = 1 ");
			
		if( ! ValidatorUtil.isEmpty(idPrograma)) {
			sql.append(" and prog.id_programa = :idPrograma ");
		}
		
		
		if( ! ValidatorUtil.isEmpty(idIes)) {
			sql.append(" and ies.id_instituicao_ensino = :idIes ");
		}
		
		if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
			sql.append("and solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO = :tipoSolicitacao");
		}
		
		if( ! ValidatorUtil.isEmpty(idSituacoes) ) {
			sql.append(" and sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
		}
		
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		
		if( ! ValidatorUtil.isEmpty(idPrograma)) {
			q.setParameter("idPrograma", idPrograma);
		}		
		
		if( ! ValidatorUtil.isEmpty(idIes)) {
			q.setParameter("idIes", idIes);
		}
		
		if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
			q.setParameter("tipoSolicitacao", tipoSolicitacao);
		}
				
			
			@SuppressWarnings("unchecked")
			List<Object> lista = q.getResultList();
			
			HashMap<Long, SolicitacaoCoordenador> solicitacoes = new HashMap<Long,SolicitacaoCoordenador>();			
					
			for(int i = 0; i < lista.size(); i++) {
				
				Object[] obj = (Object[])lista.get(i);
				
				int j = 0;
				
				long idSolicitacao = ((BigDecimal)obj[j++]).longValue();
				
				SolicitacaoCoordenador solCoordenador = null;
				
				if(solicitacoes.containsKey(idSolicitacao)) {
					solCoordenador = solicitacoes.get(idSolicitacao);
				} else {
					solCoordenador = new SolicitacaoCoordenador();
					solCoordenador.setPrograma(new Programa());
					solCoordenador.getPrograma().setAreaConhecimento(new AreaConhecimento());
					solCoordenador.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
					solCoordenador.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
					solCoordenador.setStatus(new StatusSolicitacao(-1));
					solCoordenador.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
					solCoordenador.setIes(new InstituicaoEnsino());
					solCoordenador.setTipo(new TipoSolicitacao());
					solCoordenador.setId(idSolicitacao);
					solCoordenador.setSituacao(new HistoricoSolicitacao());
					solicitacoes.put(idSolicitacao, solCoordenador);
					
				}
				
				SolicitacaoAlteracaoCurso solAltCurso = new SolicitacaoAlteracaoCurso();
				solAltCurso.setCurso(new Curso());
				
				solCoordenador.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
				solCoordenador.getTipo().setId(((BigDecimal)obj[j++]).longValue());
				solCoordenador.setDataSolicitacao((Date)obj[j++]);
				solCoordenador.getIes().setId(((BigDecimal)obj[j++]).longValue());
				solCoordenador.getIes().setNmPessoa((String)obj[j++]);
				solCoordenador.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
				solCoordenador.getPrograma().setNome((String)obj[j++]);
				solCoordenador.getPrograma().setCodigo((((String)obj[j++])));
				solCoordenador.getPrograma().getAreaConhecimento().setNome((String)obj[j++]);
				solCoordenador.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)obj[j++]);
				Integer idSituacao = ((BigDecimal)obj[j++]).intValue();
				solCoordenador.getStatus().setStatus(idSituacao);
				solCoordenador.getSituacao().setStatus(idSituacao);
				
				solAltCurso.setId(((BigDecimal)obj[j++]).longValue());
				solAltCurso.setNomeAntigoCurso((String)obj[j++]);
				solAltCurso.setNomeNovoCurso((String)obj[j++]);
				solAltCurso.setAntigaDataFuncionamento((Date)obj[j++]);
				solAltCurso.setNovaDataFuncionamento((Date)obj[j++]);
				solAltCurso.getCurso().getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
				solAltCurso.getCurso().getGrauAcademico().setNome((String)obj[j++]);
				solAltCurso.getCurso().setId(((BigDecimal)obj[j++]).longValue());
				solAltCurso.getCurso().setNome((String)obj[j++]);
				solAltCurso.getCurso().setInicioFuncionamento((Date)obj[j++]);
				
				if( ! solCoordenador.getSolicitacaoAlteracaoCurso().contains(solAltCurso)) {
					solCoordenador.getSolicitacaoAlteracaoCurso().add(solAltCurso);					
				}		
				
				
				
			}
			
			return solicitacoes.values();
	}
	
	/**
	 * Responsável por recuperar as solicitações de mudança de nome e programa de um curso
	 * 
	 * @param idPrograma
	 * @param idAreaAvaliacao
	 * @param idIes
	 * @param tipoSolicitacao
	 * @param idSituacoes
	 * @param dataInicial
	 * @param dataFinal
	 * @param paginacao
	 * @return
	 */
	public Collection<SolicitacaoCoordenador> findSolicitacoesMudancaNomeDataProgramaCurso(Long idPrograma, Long idAreaAvaliacao, Long idIes, Long tipoSolicitacao, long[] idSituacoes, Date dataInicial, Date dataFinal, PaginacaoListagem paginacao) {
		
		boolean wherePeriodo = (dataInicial != null && dataFinal != null ? true : false);
		
		
		String select = " select distinct solCoordenador.id_solicitacao, solCoordenador.nr_solicitacao, solCoordenador.an_solicitacao, solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, solCoordenador.dh_solicitacao, " +
						" ies.id_instituicao_ensino, pessoa.nm_pessoa, prog.id_programa, prog.nm_programa, "  + 
						" prog.CD_PROGRAMA_PPG, area.nm_area_conhecimento, areaAv.nm_area_avaliacao, " +
						" sit.ST_SOLICITACAO_ALTERACAO, solAltCurso.id_sol_alteracao_curso, solAltCurso.nm_curso_destino, solAltCurso.dt_funcionamento_destino, " +
						" grau.id_grau_academico, grau.nm_grau_academico, " +
						" cursoPpg.id_curso, cursoPpg.nm_curso, cursoPpg.DT_FUNCIONAMENTO_PREVISTA, "+
						" solAltProg.id_solicitacao_alt_programa, solAltProg.nm_programa_destino, solAltProg.nm_programa_origem ";
		
		StringBuilder sql = new  StringBuilder ( 

                " from ppg_gestao.solicitacao_alteracao solCoordenador "+
                " left join ppg_gestao.sol_alteracao_programa solAltProg on solAltProg.id_solicitacao = solCoordenador.id_solicitacao "+
                " left join ppg_gestao.sol_alteracao_curso solAltCurso on solAltCurso.id_solicitacao = solCoordenador.id_solicitacao " +
                " left join curso.curso_ppg cursoPpg on solAltCurso.id_curso = cursoPpg.id_curso " +
				" left join curso.curso curso on cursoPpg.id_curso = curso.id_curso " +
               	" left join corporativo.grau_academico grau on cursoPpg.id_grau_academico = grau.id_grau_academico "+ 
                " inner join ppg_gestao.tipo_sol_alteracao tipo on tipo.ID_TP_SOL_ALTERACAO = solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO "+ 
                " inner join corporativo.relacionamento_programa_ies coord on coord.id_relacionamento_programa_ies = solCoordenador.id_relacionamento_programa_ies "+ 
                
				" INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
				"	(rel_pessoa.id_relacionamento = coord.id_relacionamento) " +
				" INNER JOIN corporativo.papel_pessoa super_papel ON " +
				"	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
				
				" INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
				"	(coord.id_programa_snpg = pIes.id_programa AND super_papel.id_pessoa = pIes.ID_INSTITUICAO_ENSINO) " +
                
                " inner join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.ID_INSTITUICAO_ENSINO " +
                " inner join corporativo.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino " +
                " inner join ppg_gestao.PROGRAMA_PPG prog on prog.id_programa = pIes.id_programa "+
                " inner join corporativo.area_conhecimento area on area.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL "+ 
				" inner join corporativo.area_avaliacao areaAv on area.id_area_avaliacao = areaAv.id_area_avaliacao " +
				" inner join ppg_gestao.sol_alteracao_situacao sit on sit.id_solicitacao = solCoordenador.id_solicitacao "+ 
				" inner join " +

  					" ( "+
  						" select max(subSolicitacao.ID_SOL_ALTERACAO_SITUACAO) as id, subSolicitacao.id_solicitacao as id_solicitacao "+
  						" from ppg_gestao.sol_alteracao_situacao subSolicitacao "+
  						" group by subSolicitacao.id_solicitacao "+
  					" ) subsit on (subsit.id = sit.ID_SOL_ALTERACAO_SITUACAO ) "+
  				" where solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO in (3,4,5)   ");
			
		if( ! ValidatorUtil.isEmpty(idPrograma)) {
			sql.append(" and prog.id_programa = :idPrograma ");
		}
		
		if( ! ValidatorUtil.isEmpty(idAreaAvaliacao)) {
			sql.append(" and areaAv.id_area_avaliacao = :idAreaAvaliacao ");
		}
		
		
		if( ! ValidatorUtil.isEmpty(idIes)) {
			sql.append(" and ies.id_instituicao_ensino = :idIes ");
		}
		
		if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
			sql.append("and solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO = :tipoSolicitacao");
		}
		
		if( ! ValidatorUtil.isEmpty(idSituacoes) ) {
			sql.append(" and sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
		}
		
		if(wherePeriodo)
			sql.append(" AND solCoordenador.dh_solicitacao BETWEEN :dataInicial AND :dataFinal ");
		
		
		sql.append(" order by solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO asc ");
		Query q = getEntityManager().createNativeQuery(select + sql.toString());
		
		
		if( ! ValidatorUtil.isEmpty(idPrograma)) {
			q.setParameter("idPrograma", idPrograma);
		}
		
		if( ! ValidatorUtil.isEmpty(idAreaAvaliacao)) {
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		}	
		
		if( ! ValidatorUtil.isEmpty(idIes)) {
			q.setParameter("idIes", idIes);
		}
		
		if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
			q.setParameter("tipoSolicitacao", tipoSolicitacao);
		}
		
		if(wherePeriodo){
			q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
			q.setParameter("dataFinal", dataFinal, TemporalType.DATE);
		}
			
		
		if(paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(solCoordenador.id_solicitacao) " + sql);
			
			if( ! ValidatorUtil.isEmpty(idSituacoes) ) {
				sql.append(" and sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
			}
			
			if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
				count.setParameter("tipoSolicitacao", tipoSolicitacao);
			}
			
			if( ! ValidatorUtil.isEmpty(idIes)) {
				count.setParameter("idIes", idIes);
			}
			
			if( ! ValidatorUtil.isEmpty(idPrograma)) {
				count.setParameter("idPrograma", idPrograma);
			}
			
			if(wherePeriodo){
				count.setParameter("dataInicial", dataInicial, TemporalType.DATE);
				count.setParameter("dataFinal", dataFinal, TemporalType.DATE);
			}
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
			
			
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		HashMap<Long, SolicitacaoCoordenador> solicitacoes = new HashMap<Long,SolicitacaoCoordenador>();			
				
		for(int i = 0; i < lista.size(); i++) {
			
			Object[] obj = (Object[])lista.get(i);
			
			int j = 0;
			
			long idSolicitacao = ((BigDecimal)obj[j++]).longValue();
			
			SolicitacaoCoordenador solCoordenador = null;
			
			if(solicitacoes.containsKey(idSolicitacao)) {
				solCoordenador = solicitacoes.get(idSolicitacao);
			} else {
				solCoordenador = new SolicitacaoCoordenador();
				solCoordenador.setPrograma(new Programa());
				solCoordenador.getPrograma().setAreaConhecimento(new AreaConhecimento());
				solCoordenador.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
				solCoordenador.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
				solCoordenador.setStatus(new StatusSolicitacao(-1));
				solCoordenador.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
				solCoordenador.setIes(new InstituicaoEnsino());
				solCoordenador.setTipo(new TipoSolicitacao());
				
				
				solCoordenador.setId(idSolicitacao);
				solicitacoes.put(idSolicitacao, solCoordenador);
				
			}
			
			SolicitacaoAlteracaoCurso solAltCurso = new SolicitacaoAlteracaoCurso();
			solAltCurso.setCurso(new Curso());
			
			solCoordenador.setNumero(((BigDecimal)obj[j++]).longValue());
			solCoordenador.setAno(((BigDecimal)obj[j++]).intValue());
			
			solCoordenador.getTipo().setId(((BigDecimal)obj[j++]).longValue());
			solCoordenador.getTipo().setDescricao(((String)obj[j++]));
			solCoordenador.setDataSolicitacao((Date)obj[j++]);
			solCoordenador.getIes().setId(((BigDecimal)obj[j++]).longValue());
			solCoordenador.getIes().setNmPessoa((String)obj[j++]);
			solCoordenador.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
			solCoordenador.getPrograma().setNome((String)obj[j++]);
			solCoordenador.getPrograma().setCodigo((obj[j++]).toString());
			solCoordenador.getPrograma().getAreaConhecimento().setNome((String)obj[j++]);
			solCoordenador.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)obj[j++]);
			solCoordenador.getStatus().setStatus(((BigDecimal)obj[j++]).intValue());				
			
			
			if(solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO || solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO){
				solAltCurso.setId(((BigDecimal)obj[j++]).longValue());
				solAltCurso.setNomeNovoCurso((String)obj[j++]);
				solAltCurso.setNovaDataFuncionamento((Date)obj[j++]);
				solAltCurso.getCurso().getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
				solAltCurso.getCurso().getGrauAcademico().setNome((String)obj[j++]);
				solAltCurso.getCurso().setId(((BigDecimal)obj[j++]).longValue());
				solAltCurso.getCurso().setNome((String)obj[j++]);
				solAltCurso.getCurso().setInicioFuncionamento((Date)obj[j++]);
			} else {
				j+=8;
			}
			
			if(solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_PROGRAMA) {
				solCoordenador.getSolicitacaoAlteracaoPrograma().setId(((BigDecimal)obj[j++]).longValue());
				solCoordenador.getSolicitacaoAlteracaoPrograma().setNomeNovoPrograma((String)(obj[j++]));
				solCoordenador.getSolicitacaoAlteracaoPrograma().setNomeAntigoPrograma((String)(obj[j++]));
			}				
			
			if((solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO || solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) && 
					! solCoordenador.getSolicitacaoAlteracaoCurso().contains(solAltCurso)) {
				solCoordenador.getSolicitacaoAlteracaoCurso().add(solAltCurso);					
			}				
		}
		
		return solicitacoes.values();
	}
	
	/**
	 * Recupera a quantidade de solicitações de mudaça de nome de programa ou curso para o 
	 * coordenador de area homologar
	 * 
	 * @param idAreaAvaliacao
	 * @param tipoSolicitacao
	 * @param idSituacao
	 * @return
	 */
	public long qtdSolicitacoesHomologacaoMudancaNomeProgramaCursoCoordenadorArea(Long idAreaAvaliacao, Long tipoSolicitacao, Integer idSituacao) {
		
		StringBuilder sql = null;		
		
		if(tipoSolicitacao == TipoSolicitacao.MUDANCA_NOME_PROGRAMA || tipoSolicitacao == TipoSolicitacao.MUDANCA_MODALIDADE) {
			sql = new  StringBuilder ( 
					" SELECT count (DISTINCT solCoordenador.id_solicitacao) " +
					" FROM   ppg_gestao.solicitacao_alteracao solCoordenador  " +
					"        inner join ppg_gestao.sol_alteracao_programa solAltProg     ON solAltProg.id_solicitacao = solCoordenador.id_solicitacao " +        
					"        inner join ppg_gestao.tipo_sol_alteracao tipo    ON tipo.id_tp_sol_alteracao =   solCoordenador.id_tipo_solicitacao_alteracao " +
					"        inner join ppg_gestao.programa_ppg prog        ON prog.id_programa = solAltProg.id_programa  " +
					"        inner join corporativo.area_conhecimento area       ON area.id_area_conhecimento = prog.id_area_conhecimento_atual " + 
					"        inner join corporativo.area_avaliacao areaAv      ON area.id_area_avaliacao = areaAv.id_area_avaliacao  " +
					"        inner join ppg_gestao.sol_alteracao_situacao sit       ON sit.id_sol_alteracao_situacao =     solCoordenador.id_sol_alt_situacao_atual " + 
					" WHERE  areaAv.id_area_avaliacao = :idAreaAvaliacao  AND sit.st_solicitacao_alteracao = :idSituacao  "
					);
			if(tipoSolicitacao == TipoSolicitacao.MUDANCA_NOME_PROGRAMA)
				sql.append("AND solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao");
			
			if(tipoSolicitacao == TipoSolicitacao.MUDANCA_MODALIDADE)
				sql.append("AND " + SQLUtil.gerarStringIn("solCoordenador.id_tipo_solicitacao_alteracao", tipoSolicitacao, TipoSolicitacao.MUDANCA_MODALIDADE_ENSINO));
		} else {
			sql = new  StringBuilder ( 
					" SELECT count (DISTINCT solCoordenador.id_solicitacao) " +
					" FROM   ppg_gestao.solicitacao_alteracao solCoordenador " +        
					"       inner join ppg_gestao.sol_alteracao_curso solAltCurso     ON solAltCurso.id_solicitacao = solCoordenador.id_solicitacao " + 
					"      inner join curso.curso_ppg cursoPpg   ON solAltCurso.id_curso = cursoPpg.id_curso  " +
					"      inner join curso.curso curso  ON cursoPpg.id_curso = curso.id_curso        " +
					"      inner join ppg_gestao.tipo_sol_alteracao tipo    ON tipo.id_tp_sol_alteracao =   solCoordenador.id_tipo_solicitacao_alteracao " +        
					"      inner join ppg_gestao.programa_ppg prog        ON prog.id_programa = cursoppg.id_programa  " +
					"      inner join corporativo.area_conhecimento area       ON area.id_area_conhecimento = prog.id_area_conhecimento_atual " + 
					"      inner join corporativo.area_avaliacao areaAv      ON area.id_area_avaliacao = areaAv.id_area_avaliacao  " +
					"      inner join ppg_gestao.sol_alteracao_situacao sit       ON sit.id_sol_alteracao_situacao =     solCoordenador.id_sol_alt_situacao_atual " + 
					" WHERE areaAv.id_area_avaliacao = :idAreaAvaliacao " +
					"      AND solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao " + 
					"      AND sit.st_solicitacao_alteracao = :idSituacao  "
					
					);			
		}	
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);	
		q.setParameter("idSituacao", idSituacao);
		
		if(tipoSolicitacao != TipoSolicitacao.MUDANCA_MODALIDADE)
			q.setParameter("tipoSolicitacao", tipoSolicitacao);

		return ((BigDecimal)q.getSingleResult()).longValue();
	}






    /**
     *
     */
    public long qtdSolicitacoesByParameters(Long idAreaAvaliacao, Long tipoSolicitacao, Collection<Integer> idSituacao, Long idIes) {

        StringBuilder sql = null;
        boolean whereArea = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
        boolean whereIes = ValidatorUtil.isNotEmpty(idIes);

        sql = new  StringBuilder (
                " SELECT count (DISTINCT solCoordenador.id_solicitacao) " +
                " FROM   ppg_gestao.solicitacao_alteracao solCoordenador  " +
                "        inner join ppg_gestao.tipo_sol_alteracao tipo    ON tipo.id_tp_sol_alteracao =   solCoordenador.id_tipo_solicitacao_alteracao " +
                "        inner join ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = solCoordenador.id_programa_instituicao_ensino      " +
                "        inner join ppg_gestao.programa_ppg prog        ON prog.id_programa = pies.id_programa  " +
                "        inner join corporativo.area_conhecimento area       ON area.id_area_conhecimento = prog.id_area_conhecimento_atual " +
                "        inner join corporativo.area_avaliacao areaAv      ON area.id_area_avaliacao = areaAv.id_area_avaliacao  " +
                "        inner join ppg_gestao.sol_alteracao_situacao sit       ON sit.id_sol_alteracao_situacao =     solCoordenador.id_sol_alt_situacao_atual " +
                " WHERE  solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao  "
        );


        sql.append(" AND " + SQLUtil.gerarStringIn("sit.st_solicitacao_alteracao",idSituacao));

        if(whereArea) {
            sql.append(" AND areaAv.id_area_avaliacao = :idAreaAvaliacao ");
        }

        if(whereIes) {
            sql.append(" AND pies.id_instituicao_ensino = :idIes ");
        }

        Query q = getEntityManager().createNativeQuery(sql.toString());

        if(whereArea) {
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
        }

        if(whereIes) {
            q.setParameter("idIes", idIes);
        }

        q.setParameter("tipoSolicitacao", tipoSolicitacao);


        return ((BigDecimal)q.getSingleResult()).longValue();
    }


	
	/**
	 * Busca as solicitações de cadastro de veículo vindas do portal público
	 * @param numSol
	 * @param anoSol
	 * @param numProp
	 * @param idIes
	 * @param nmPrograma
	 * @param dataInicio
	 * @param dataFim
	 * @param modalidade
	 * @return
	 */
	public List<Map<String, Object>> findSolicitacoesCadastroVeiculo(long numSol, int anoSol, long numProp, int anoProp, long idIes, String nmPrograma, String tituloVeiculo, String identificadorVeiculo, Date dataInicio, Date dataFim, long idModalidade, List<Integer> idsSituacao, PaginacaoListagem paginacao){
		
		boolean whereNumeroSol = (numSol > 0);
		boolean whereAnoSol = (anoSol > 0);
		boolean whereNumProp = (numProp > 0);
		boolean whereAnoProp = (anoProp > 0);	
		boolean whereIes = (idIes > 0);
		boolean whereNmPrograma = (nmPrograma != null && !nmPrograma.equals(""));
		boolean wherePeriodo = (dataInicio != null || dataFim != null);
		boolean whereModalidade = (idModalidade > 0);
		boolean whereSituacao = ValidatorUtil.isNotEmpty(idsSituacao);
		boolean whereTituloVeiculo = (tituloVeiculo != null && !tituloVeiculo.equals(""));
		boolean whereIdentificadorVeiculo = (identificadorVeiculo != null && !identificadorVeiculo.equals(""));

		String select = " SELECT solcadvei.id_sol_cadastro_veiculo, solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, pessoaies.nm_pessoa, ies.sg_instituicao_ensino, " +
					 " propprog.nm_programa, solicitacao.dh_solicitacao, solsit.st_solicitacao_alteracao, progmod.nm_programa_modalidade, propprog.id_prop_programa, programa.nm_programa as nomePrograma " +
					 ", solCadVei.nm_veiculo, ident.cd_identificador_registrado, identificadorVeiculo.CD_IDENTIFICADOR_VEICULO ";
					 
		String sql = " FROM PPG_GESTAO.solicitacao_alteracao solicitacao " +
					 " JOIN PPG_ONLINE.sol_cadastro_veiculo solCadVei ON solicitacao.id_solicitacao = solcadvei.id_solicitacao " +
					 " JOIN PPG_PCN.prop_programa propProg  ON solcadvei.id_prop_programa = propprog.id_prop_programa " +
					 " JOIN PPG_PCN.prop_programa_ies propProgIes  ON propprog.id_prop_programa = propprogies.id_prop_programa " +
					 " AND propprogies.in_ies_principal = :principal " +
					 " JOIN CORPORATIVO.pessoa pessoaIes ON propprogies.id_instituicao_ensino = pessoaies.id_pessoa " +
					 " JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoaies.id_pessoa " +
					 " JOIN PPG_GESTAO.sol_alteracao_situacao solSit  ON solsit.id_sol_alteracao_situacao = solicitacao.id_sol_alt_situacao_atual " +
					 " JOIN PPG_GESTAO.programa_modalidade progMod ON progmod.id_programa_modalidade = propprog.id_programa_modalidade " + 
					 " LEFT JOIN PPG_GESTAO.programa_ppg programa ON propprog.id_programa = programa.id_programa " +
					 
					 " LEFT JOIN ppg_online.identificador_sol_cad_veiculo ident on ident.ID_SOL_CADASTRO_VEICULO = solCadVei.ID_SOL_CADASTRO_VEICULO "+
					 
					 " LEFT JOIN ppg_qualis.VEICULO_PUBLICACAO veiculo ON veiculo.ID_VEICULO_PUBLICACAO = solcadvei.ID_VEICULO_PUBLICACAO " +
					 " LEFT JOIN ppg_qualis.IDENTIFICADOR_VEICULO identificadorVeiculo ON identificadorVeiculo.ID_IDENTIFICADOR_VEICULO = veiculo.ID_IDENTIFICADOR_VEICULO "+
					 
					 " WHERE 1 = 1 ";
		
		if (whereSituacao)
			sql += " AND " + SQLUtil.gerarStringIn("solsit.st_solicitacao_alteracao", idsSituacao);
		
		if(whereTituloVeiculo)
			sql += " AND " + SQLUtil.gerarLikeSemAcentos("solCadVei.nm_veiculo", "'%' || :tituloVeiculo || '%'") + " ";
		
		if(whereIdentificadorVeiculo)
			sql += " AND ident.CD_IDENTIFICADOR_REGISTRADO = :identificadorVeiculo ";
			
		if (whereNumeroSol)
			sql += " AND solicitacao.nr_solicitacao = :numSol "; 
		
		if (whereAnoSol)
			sql += " AND solicitacao.an_solicitacao = :anoSol  "; 
			
		if (whereNumProp)
			sql += " AND propprog.nr_solicitacao = :numProp ";
		
		if(whereAnoProp)
			sql += "AND propprog.an_solicitacao = :anoProp ";
			
		if (whereIes)
			sql += " AND propprogies.id_instituicao_ensino = :idIes ";
		
		if (whereNmPrograma) {
			sql += " AND (" + SQLUtil.gerarLikeSemAcentos("trim(propprog.nm_programa)", "trim(:nmPrograma)") + " " +
				   " OR " + SQLUtil.gerarLikeSemAcentos("trim(programa.nm_programa)", "trim(:nmPrograma)") + " ) ";
		}
		
		if (wherePeriodo){
			
			if(isNotEmpty(dataInicio) && isNotEmpty(dataFim) && CalendarUtil.equals(dataInicio, dataFim))
				sql += " AND TO_CHAR(solicitacao.dh_solicitacao,'dd-MM-yyyy') = TO_CHAR(:dataInicio, 'dd-MM-yyyy')";
			else if (isNotEmpty(dataInicio) && isNotEmpty(dataFim))
				sql += " AND solicitacao.dh_solicitacao BETWEEN :dataInicio AND :dataFim ";
			else if (isNotEmpty(dataInicio))
				sql += " AND solicitacao.dh_solicitacao >= :dataInicio ";
			else if (isNotEmpty(dataFim))
				sql += " AND solicitacao.dh_solicitacao <= :dataFim ";
		}
		
		if (whereModalidade)
			sql += " AND progmod.id_programa_modalidade = :idModalidade "; 
		
		sql += " ORDER BY solicitacao.an_solicitacao DESC, solicitacao.nr_solicitacao DESC ";
		
		Query q = getEntityManager().createNativeQuery(select+sql);
		q.setParameter("principal", Boolean.TRUE);
		
		if(whereTituloVeiculo)
			q.setParameter("tituloVeiculo", tituloVeiculo.toUpperCase());
		
		if(whereIdentificadorVeiculo)
			q.setParameter("identificadorVeiculo", identificadorVeiculo);
		
		if (whereNumeroSol)
			q.setParameter("numSol", numSol);
		
		if (whereAnoSol)
			q.setParameter("anoSol", anoSol);
			
		if (whereNumProp)
			q.setParameter("numProp", numProp);
		
		if (whereAnoProp)
			q.setParameter("anoProp", anoProp);
	
		if (whereIes)
			q.setParameter("idIes", idIes);
		
		if (whereNmPrograma)
			q.setParameter("nmPrograma", "%"+nmPrograma.toUpperCase()+"%");
		
		if (wherePeriodo){
			if(isNotEmpty(dataInicio) && isNotEmpty(dataFim) && CalendarUtil.equals(dataInicio, dataFim))
				q.setParameter("dataInicio", dataInicio);
			else if (isNotEmpty(dataInicio) && isNotEmpty(dataFim)) {
				q.setParameter("dataInicio", dataInicio);
				q.setParameter("dataFim", dataFim);
			} else if (isNotEmpty(dataInicio))
				q.setParameter("dataInicio", dataInicio);
			else if (isNotEmpty(dataFim))
				q.setParameter("dataFim", dataFim);
		}
		
		if (whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if(paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);
			count.setParameter("principal", Boolean.TRUE);
			if(whereNumeroSol)
				count.setParameter("numSol", numSol);
			
			if(whereAnoSol)
				count.setParameter("anoSol", anoSol);
				
			if(whereNumProp)
				count.setParameter("numProp", numProp);
			
			if(whereAnoProp)
				count.setParameter("anoProp", anoProp);
			
			if(whereIes)
				count.setParameter("idIes", idIes);
			
			if (whereNmPrograma)
				count.setParameter("nmPrograma", "%"+nmPrograma.toUpperCase()+"%");
			
			if(wherePeriodo){
				if(isNotEmpty(dataInicio) && isNotEmpty(dataFim) && CalendarUtil.equals(dataInicio, dataFim)) {
					count.setParameter("dataInicio", dataInicio);
				} else if(isNotEmpty(dataInicio) && isNotEmpty(dataFim)){
					count.setParameter("dataInicio", dataInicio, TemporalType.DATE);
					count.setParameter("dataFim", dataFim, TemporalType.DATE);
				} else if(dataInicio != null){
					count.setParameter("dataInicio", dataInicio, TemporalType.DATE);
				} else if(dataFim !=null)
					count.setParameter("dataFim", dataFim, TemporalType.DATE);
			}
			
			if(whereModalidade)		
				count.setParameter("idModalidade", idModalidade);
			
			if(whereTituloVeiculo)
				count.setParameter("tituloVeiculo", tituloVeiculo.toUpperCase());
			if(whereIdentificadorVeiculo)
				count.setParameter("identificadorVeiculo", identificadorVeiculo);		
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<Map<String, Object>> lista = new ArrayList<Map<String, Object>>();
		
		for (Object[] obj : result){
			Map<String, Object> mapa = new HashMap<String, Object>();
			int i = 0;
			mapa.put("idSolCadVei", ((BigDecimal) obj[i++]).longValue());
			mapa.put("idSolicitacao", ((BigDecimal) obj[i++]).longValue());
			mapa.put("nrSolicitacao", ((BigDecimal) obj[i++]).longValue());
			mapa.put("anoSolicitacao", obj[i++]);
			mapa.put("nmIes", obj[i++]);
			mapa.put("sgIes", obj[i++]);
			mapa.put("nmPrograma", obj[i++]);
			mapa.put("dataSolicitacao", obj[i++]);
			StatusSolicitacao statusSol = new StatusSolicitacao(((BigDecimal) obj[i++]).intValue());
			mapa.put("idStatus", statusSol.getStatus());
			mapa.put("status", statusSol.getDescricao());
			mapa.put("modalidade", obj[i++]);
			mapa.put("idPropostaPrograma", ((BigDecimal)obj[i++]).longValue());
			if (mapa.get("nmPrograma") == null || mapa.get("nmPrograma").equals(""))
				mapa.put("nmPrograma", obj[i++]);
			else
				i++;
			
			String nmVeiculo = ((String)obj[i++]);
			Object cdIdentSolicitacao = obj[i++];
			Object cdIdentVeiculo = obj[i++];
			
			String nomeIdentificadorVeiculo = nmVeiculo;
			
			if(!ValidatorUtil.isEmpty(cdIdentSolicitacao)){
				nomeIdentificadorVeiculo +=" ("+((String)cdIdentSolicitacao)+")";
			} else if (isNotEmpty(cdIdentVeiculo)){
				nomeIdentificadorVeiculo +=" ("+((String)cdIdentVeiculo)+")";
			}
			mapa.put("nomeIdentificadorVeiculo", nomeIdentificadorVeiculo);
			
			lista.add(mapa);
		}
		
		return lista;
	}

	public List<SolicitacaoCoordenador> findSolicitacoesByTipoSolicitacao(List<Long> idsTipoSolicitacao, long idIes, long idPrograma, long numero, long ano, long idAreaAvaliacao, long situacaoSolicitacao, 
			Date dataInicio, Date dataFim, long idModalidade, PaginacaoListagem paginacao) {
		
		boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
		boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma) ? true : false;
		boolean whereNumero = ValidatorUtil.isNotEmpty(numero) ? true : false;
		boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
		boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao) ? true : false;
		boolean whereSituacaoSolicitacao = ValidatorUtil.isNotEmpty(situacaoSolicitacao) ? true : false;
		boolean wherePeriodo = (ValidatorUtil.isNotEmpty(dataInicio) && ValidatorUtil.isNotEmpty(dataFim)) ? true : false;
		boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade) ? true : false;
		
		String projecao = " SELECT sol.ID_SOLICITACAO, sol.NR_SOLICITACAO, sol.AN_SOLICITACAO, sol.DH_SOLICITACAO, " +
			" 	sit.ID_SOL_ALTERACAO_SITUACAO, sit.ST_SOLICITACAO_ALTERACAO, " +
			" 	progIes.ID_PROGRAMA_INSTITUICAO_ENSINO, ies.ID_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " +
			" 	p.ID_PROGRAMA, p.NM_PROGRAMA, areaC.ID_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, m.ID_PROGRAMA_MODALIDADE, m.NM_PROGRAMA_MODALIDADE ";
		
		String dados = " FROM PPG_GESTAO.SOLICITACAO_ALTERACAO sol " +
			" 	JOIN PPG_GESTAO.TIPO_SOL_ALTERACAO tipo ON tipo.ID_TP_SOL_ALTERACAO = sol.ID_TIPO_SOLICITACAO_ALTERACAO " +
			" 	JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO sit ON sit.ID_SOL_ALTERACAO_SITUACAO = sol.ID_SOL_ALT_SITUACAO_ATUAL " + 

			" 	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = sol.ID_PROGRAMA_INSTITUICAO_ENSINO " +

			" 	JOIN PPG_GESTAO.PROGRAMA_PPG p ON p.ID_PROGRAMA = progIes.ID_PROGRAMA " +
			" 	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = p.ID_AREA_CONHECIMENTO_ATUAL " +
			" 	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
			" 	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE m ON m.ID_PROGRAMA_MODALIDADE = p.ID_PROGRAMA_MODALIDADE " +

			" 	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = progIes.ID_INSTITUICAO_ENSINO " +
			" 	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +

			" 	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = sol.ID_RELACIONAMENTO " +
			" 	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
			" 	JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = subPapel.ID_PESSOA ";
		
		String condicao = " WHERE progIes.IN_IES_PRINCIPAL = :principal ";
		
		if(idsTipoSolicitacao.size() > 0)
			condicao += " 	AND " + SQLUtil.gerarStringIn("sol.ID_TIPO_SOLICITACAO_ALTERACAO", idsTipoSolicitacao);
		
		if (whereIes)
			condicao += "	AND ies.ID_INSTITUICAO_ENSINO = :idIes ";
			
		if (wherePrograma)
			condicao += "	AND p.ID_PROGRAMA = :idPrograma ";
		
		if (whereNumero)
			condicao += " 	AND sol.NR_SOLICITACAO = :numero ";
		
		if (whereAno)
			condicao += " 	AND sol.AN_SOLICITACAO = :ano ";
		
		if (whereAreaAvaliacao)
			condicao += " 	AND areaA.ID_AREA_AVALIACAO = :idAreaAvaliacao ";
		
		if (whereSituacaoSolicitacao)
			condicao += " 	AND sit.ST_SOLICITACAO_ALTERACAO = :situacaoSolicitacao ";
		
		if (wherePeriodo)
			condicao += " 	AND sol.DH_SOLICITACAO BETWEEN :dataInicio AND :dataFim ";
		else if (ValidatorUtil.isNotEmpty(dataInicio))
			condicao += " 	AND sol.DH_SOLICITACAO >= :dataInicio ";
		else if (ValidatorUtil.isNotEmpty(dataFim))
			condicao += " 	AND sol.DH_SOLICITACAO <= :dataFim ";
		
		if (whereModalidade)
			condicao += " 	AND m.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		
		String ordenacao = " ORDER BY sol.AN_SOLICITACAO, sol.NR_SOLICITACAO ";
		
		Query q = em.createNativeQuery(projecao + dados + condicao + ordenacao);
		
		q.setParameter("principal", Boolean.TRUE);
		
		if (whereIes)
			q.setParameter("idIes", idIes);
			
		if (wherePrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if (whereNumero)
			q.setParameter("numero", numero);
		
		if (whereAno)
			q.setParameter("ano", ano);
		
		if (whereAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if (whereSituacaoSolicitacao)
			q.setParameter("situacaoSolicitacao", situacaoSolicitacao);
		
		if (wherePeriodo) {
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFim);
		} else if (ValidatorUtil.isNotEmpty(dataInicio))
			q.setParameter("dataInicio", dataInicio);
		else if (ValidatorUtil.isNotEmpty(dataFim))
			q.setParameter("dataFim", dataFim);
		
		if (whereModalidade)
			q.setParameter("idModalidade", idModalidade);
		
		if (paginacao != null) {
			Query count = em.createNativeQuery("SELECT COUNT(sol.ID_SOLICITACAO) " + dados + condicao + ordenacao);
			
			count.setParameter("principal", Boolean.TRUE);
			
			if (whereIes)
				count.setParameter("idIes", idIes);
				
			if (wherePrograma)
				count.setParameter("idPrograma", idPrograma);
			
			if (whereNumero)
				count.setParameter("numero", numero);
			
			if (whereAno)
				count.setParameter("ano", ano);
			
			if (whereAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if (whereSituacaoSolicitacao)
				count.setParameter("situacaoSolicitacao", situacaoSolicitacao);
			
			if (wherePeriodo) {
				count.setParameter("dataInicio", dataInicio);
				count.setParameter("dataFim", dataFim);
			} else if (ValidatorUtil.isNotEmpty(dataInicio))
				count.setParameter("dataInicio", dataInicio);
			else if (ValidatorUtil.isNotEmpty(dataFim))
				count.setParameter("dataFim", dataFim);
			
			if (whereModalidade)
				count.setParameter("idModalidade", idModalidade);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		
		List<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();
		
		for (Object[] obj : resultado) {
			int i = 0;
			
			SolicitacaoCoordenador s = new SolicitacaoCoordenador(parseLong(obj[i++]));
			s.setNumero(parseLong(obj[i++]));
			s.setAno(parseInteger(obj[i++]));
			s.setDataSolicitacao(parseDate(obj[i++]));
			
			s.setSituacao(new HistoricoSolicitacao(parseLong(obj[i++])));
			s.getSituacao().setStatus(parseInteger(obj[i++]));
			s.setStatus(new StatusSolicitacao(s.getSituacao().getStatus()));
			
			s.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			s.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			s.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			
			s.setPrograma(new Programa(parseLong(obj[i++])));
			s.getPrograma().setNome(parseString(obj[i++]));
			s.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
			s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
			s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			s.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
			s.getPrograma().getModalidade().setNome(parseString(obj[i++]));
			
			if (!solicitacoes.contains(s))
				solicitacoes.add(s);
		}
		
		return solicitacoes;
	}
	
	public boolean existeSolicitacaoPendente(long idPrograma) {
		return existeSolicitacaoByProgramaTipoSolicitacaoStatus(idPrograma, 0, false,
				new ArrayList<Integer>() {
					{
						add(StatusSolicitacao.RECUSADA);
						add(StatusSolicitacao.PUBLICADA);
						add(StatusSolicitacao.HOMOLOGADA);
					}
				});
	}


    /**
     *
     * @param numero
     * @param ano
     * @param idIes
     * @param idPrograma
     * @param idAreaAvaliacao
     * @param idTipo
     * @param idSituacoes
     * @param periodoInicial
     * @param periodoFinal
     * @param idModalidade
     * @param financiador
     * @param programaFomento
     * @param paginacao
     * @param tipoFinanciador
     * @param idTipoSolicitante
     * @param identificadorVeiculo
     * @param nomeVeiculo
     * @return
     * @throws Exception
     */
	public Collection<SolicitacaoCoordenador> findGeralPaginacao(Long numero, Integer ano, List<InstituicaoEnsino> idIes, Long idPrograma, Long idAreaAvaliacao,
                                                        Long idTipo, long[] idSituacoes, Date periodoInicial, Date periodoFinal, Long idModalidade, String financiador, String programaFomento,
                                                        PaginacaoListagem paginacao, String tipoFinanciador, Long idTipoSolicitante, String identificadorVeiculo, String nomeVeiculo) throws  Exception{
        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean whereIes = (idIes != null && idIes.size() > 0 ? true : false);
        boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
        boolean whereAreaAvaliacao = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
        boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
        boolean whereSituacao = (idSituacoes != null && idSituacoes.length > 0 ? true : false);
        boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
        boolean whereFinanciador = (financiador != null && !ValidatorUtil.isEmpty(financiador) ? true : false);
        boolean whereProgFomentoExterno = (programaFomento != null && !ValidatorUtil.isEmpty(programaFomento) ? true : false);
        boolean whereTipoFinanciador = (tipoFinanciador != null && !ValidatorUtil.isEmpty(tipoFinanciador) ? true : false);
        boolean whereIdentificadorVeiculo = (identificadorVeiculo != null && !ValidatorUtil.isEmpty(identificadorVeiculo) ? true : false);
        boolean whereNomeVeiculo = (nomeVeiculo != null && !ValidatorUtil.isEmpty(nomeVeiculo) ? true : false);


        boolean whereTipoSolicitante = (idTipoSolicitante != null && idTipoSolicitante > 0 ? true : false);

        String select = "SELECT distinct  progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
                "programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, area.id_area_conhecimento, area.nm_area_conhecimento, areaAv.id_area_avaliacao, areaAv.nm_area_avaliacao, ies.id_instituicao_ensino, ies.SG_INSTITUICAO_ENSINO, pessoa_ies.nm_pessoa, " +
                "status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
                "solicitacao.dh_solicitacao," +

                "rel_pessoa.id_relacionamento," +
                "pessoaSolicitante.id_pessoa as idSolicitante, pessoaSolicitante.nm_pessoa as nomeSolicitante, tpPapelSolicitante.id_tipo_papel, tpPapelSolicitante.ds_tipo_papel, " +
                " ( " +
                "	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
                "	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
                "	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
                "	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " +
                " ) as dt_hom_pro_reitor ";

        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
            select += ", scv.id_sol_cadastro_veiculo, scv.nm_veiculo, ident.ID_IDENTIFICADOR_SOLICITACAO, ident.cd_identificador_registrado ";
        }

        if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
			
        	if (tipoFinanciador == null) {
        		select += ", solFinan.id_solicitacao_agencia_fomento, dadosPJ.nm_pessoa as financiadorPJ, dadosPJ.ds_identificador_registrado irPJ, " +
						" dadosPJ.id_tp_identificador_registrado irTpPJ, dadosPJ.nm_fantasia, dadosPF.nm_pessoa as financiadorPF, dadosPF.ds_identificador_registrado irPF, " + 
						" dadosPF.id_tp_identificador_registrado irTpPF ";
        		
        	} else if(tipoFinanciador.equals(Pessoa.TIPO_JURIDICA))
				select += ", solFinan.id_solicitacao_agencia_fomento, dadosPJ.nm_pessoa as financiadorPJ, dadosPJ.ds_identificador_registrado, " +
						" dadosPJ.id_tp_identificador_registrado, dadosPJ.nm_fantasia  ";
			else
				select += ", solFinan.id_solicitacao_agencia_fomento, dadosPF.nm_pessoa as financiadorPF, dadosPF.ds_identificador_registrado, " +
						" dadosPF.id_tp_identificador_registrado";
			
			select += ", papelPre.id_papel_pessoa as papelPre, papelPre.id_tipo_papel as id_tp_papel_pre, pessoaPre.id_pessoa as pessoaPre, " +
                    "pessoaPre.nm_pessoa as financiador, irPre.DS_IDENTIFICADOR_REGISTRADO as irPre, irPre.ID_TIPO_IDENTIFICADOR as tpIrPre, " +
                    "tir.ds_tipo_identificador as dsIrPre ";
		}

        if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO)
            select += ", solFomen.ID_SOL_PROG_FOMENTO_EXTERNO, solFomen.NM_PROGRAMA_EXTERNO, pessoafinanciador.nm_pessoa as nmFinanciador ";

        String sql = " FROM ppg_gestao.solicitacao_alteracao solicitacao " +

                "INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
                "	(rel_pessoa.id_relacionamento = solicitacao.id_relacionamento) " +
                "INNER JOIN corporativo.papel_pessoa super_papel ON " +
                "	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
                "LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
                "	( pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO ) " +

                "INNER JOIN corporativo.papel_pessoa sub_papel ON " +
                "	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
                "INNER JOIN corporativo.pessoa pessoaSolicitante ON " +
                "	(sub_papel.id_pessoa = pessoaSolicitante.id_pessoa) " +
                "INNER JOIN corporativo.tipo_papel_pessoa tpPapelSolicitante on tpPapelSolicitante.id_tipo_papel = sub_papel.id_tipo_papel " +

                " left join ppg_gestao.sol_alteracao_programa sol_alt_prog on sol_alt_prog.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
                " left join ppg_gestao.sol_alteracao_curso sol_alt_curso on sol_alt_curso.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
                " left join curso.curso_ppg curso_sol on curso_sol.ID_curso = sol_alt_curso.ID_CURSO " +


                "LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa or sol_alt_prog.ID_PROGRAMA = programa.id_programa or curso_sol.id_programa = programa.id_programa) " +
                "LEFT JOIN PPG_GESTAO.programa_modalidade progModalidade ON" +
                "	progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +
                "LEFT JOIN corporativo.area_conhecimento area ON " +
                "	programa.ID_AREA_CONHECIMENTO_ATUAL = area.ID_AREA_CONHECIMENTO " +
                "LEFT JOIN corporativo.area_avaliacao areaAv ON " +
                "	areaAv.id_area_avaliacao = area.id_area_avaliacao " +
                "INNER JOIN corporativo.instituicao_ensino ies ON " +
                "	super_papel.ID_PESSOA = ies.id_instituicao_ensino " +
                "INNER JOIN corporativo.pessoa pessoa_ies ON " +
                "	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
                "INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON " +
                "	solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao " +
                " INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL  ";

        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){

            sql+=" LEFT JOIN ppg_online.sol_cadastro_veiculo scv on scv.id_solicitacao = solicitacao.id_solicitacao "+
                    " LEFT JOIN ppg_online.identificador_sol_cad_veiculo ident on ident.ID_SOL_CADASTRO_VEICULO = scv.ID_SOL_CADASTRO_VEICULO ";
        }
        
        if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
			sql += "INNER JOIN ppg_gestao.SOLICITACAO_AGENCIA_FOMENTO solFinan ON solFinan.ID_SOLICITACAO = solicitacao.id_solicitacao " +
				"LEFT JOIN PPG_GESTAO.SOL_AGENCIA_FOMENTO_PF dadosPF on solFinan.id_solicitacao_agencia_fomento = dadosPF.id_sol_agencia_fomento_pf " +
				"LEFT JOIN PPG_GESTAO.SOL_AGENCIA_FOMENTO_PJ dadosPJ on solFinan.id_solicitacao_agencia_fomento = dadosPJ.id_sol_agencia_fomento_pj ";
				
			sql += "LEFT JOIN ppg_gestao.SOLICITACAO_AGENCIA_FOMENTO solFinan ON solFinan.ID_SOLICITACAO = solicitacao.id_solicitacao " +
                    "LEFT JOIN CORPORATIVO_PRE.PAPEL_PESSOA papelPre on solFinan.id_papel_pessoa = papelPre.id_papel_pessoa " +
                    "LEFT JOIN CORPORATIVO_PRE.PESSOA pessoaPre on papelPre.id_pessoa = pessoaPre.id_pessoa " +
                    "LEFT JOIN CORPORATIVO_PRE.IDENTIFICADOR_REGISTRADO irPre on pessoaPre.id_pessoa = irPre.id_pessoa "+
                    "LEFT JOIN CORPORATIVO_PRE.PESSOA_FISICA pFisica on pessoaPre.id_pessoa = pFisica.id_pessoa_fisica " +
                    "LEFT JOIN CORPORATIVO_PRE.PESSOA_JURIDICA pJuridPre on pessoaPre.id_pessoa = pJuridPre.id_pessoa_juridica ";

            sql += "LEFT JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir on irPre.ID_TIPO_IDENTIFICADOR = tir.ID_TIPO_IDENTIFICADOR ";
		}
        
        if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO){
            sql += " INNER JOIN ppg_gestao.SOL_PROGRAMA_FOMENTO_EXTERNO solFomen ON solFomen.ID_SOLICITACAO = solicitacao.id_solicitacao " +
                    " LEFT JOIN CORPORATIVO.papel_pessoa papelFinanciador ON solfomen.id_agencia_fomento = papelfinanciador.id_papel_pessoa " +
                    " LEFT JOIN CORPORATIVO.pessoa pessoaFinanciador ON papelfinanciador.id_pessoa = pessoafinanciador.id_pessoa ";
        }

        sql += "WHERE 1 = 1 ";
        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
            if(whereIdentificadorVeiculo)
                sql += " AND REPLACE(ident.CD_IDENTIFICADOR_REGISTRADO, '-', '') = :identificadorVeiculo ";
            if(whereNomeVeiculo)
                sql += " AND " + SQLUtil.gerarLikeSemAcentos("scv.nm_veiculo", "'%' || :nomeVeiculo || '%'") + " ";
        }
        
        if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){	
			if(whereTipoFinanciador){
				if (tipoFinanciador != null) {
					if(tipoFinanciador.equals(Pessoa.TIPO_FISICA)){
						sql += 	" AND ( dadosPF.id_tp_identificador_registrado IN (" + TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") " +
								" OR   irPre.id_tipo_identificador IN (" + TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ) ";
					} else {
						sql +=  " AND ( dadosPJ.id_tp_identificador_registrado IN (" + TipoIdentificadorRegistrado.CNPJ + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") " +
								" OR   irPre.id_tipo_identificador IN (" + TipoIdentificadorRegistrado.CNPJ + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL + ") ) ";
					}
				}
			}		
		}

        if(whereNumero)
            sql += "AND solicitacao.nr_solicitacao = :numero ";

        if(whereTipoSolicitante)
            sql += "AND sub_papel.id_tipo_papel = :idTipoSolicitante ";

        if(whereAno)
            sql += "AND solicitacao.an_solicitacao = :ano ";

        if(whereIes)
            sql += "AND " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino", idIes);

        if(wherePrograma)
            sql += "AND programa.id_programa = :idPrograma ";

        if(whereFinanciador){
        	sql += " AND (" + SQLUtil.gerarLikeSemAcentos("pessoaPre.nm_pessoa", "'%' || :financiador || '%'") + " " +
                    " OR  " + SQLUtil.gerarLikeSemAcentos("irPre.ds_identificador_registrado", "'%' || :financiador || '%'") + " " +
                    " OR  " + SQLUtil.gerarLikeSemAcentos("pessoaPre.nm_pessoa", "'%' || :financiador || '%'") + " " +
                    " OR  " + SQLUtil.gerarLikeSemAcentos("pJuridPre.nm_fantasia_pessoa_juridica", "'%' || :financiador || '%'") + " ";
                    
        	if (tipoFinanciador == null) {
        		sql += 	" OR " +   SQLUtil.gerarLikeSemAcentos("dadosPF.nm_pessoa", "'%' || :financiador || '%'") + 
        				" OR " + SQLUtil.gerarLikeSemAcentos("dadosPF.ds_identificador_registrado", "'%' || :financiador || '%'") +
        				" OR " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_pessoa", "'%' || :financiador || '%'") +
        				" OR " + SQLUtil.gerarLikeSemAcentos("dadosPJ.ds_identificador_registrado", "'%' || :financiador || '%'") + 
        				" OR " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_fantasia", "'%' || :financiador || '%' ");
        	} else if(tipoFinanciador.equals(Pessoa.TIPO_FISICA)){
				sql += 	" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPF.nm_pessoa", "'%' || :financiador || '%'") + " " +
						" OR " + SQLUtil.gerarLikeSemAcentos("dadosPF.ds_identificador_registrado", "'%' || :financiador || '%'");
			} else {
				sql += 	" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_pessoa", "'%' || :financiador || '%'") + " " +
						" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.ds_identificador_registrado", "'%' || :financiador || '%'") + " " +
						" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_fantasia", "'%' || :financiador || '%' ");
			}
			sql += " ) ";
		}

        if(whereProgFomentoExterno)
            sql += " AND " + SQLUtil.gerarLikeSemAcentos("solFomen.NM_PROGRAMA_EXTERNO", "'%' || :programaFomento || '%'") + " ";

        if(whereAreaAvaliacao)
            sql += " AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";

        if(whereTipo && idTipo != TipoSolicitacao.MUDANCA_MODALIDADE) {
            sql += " AND solicitacao.id_tipo_solicitacao_alteracao = :idTipo ";
        }else {
        	sql += " AND " + SQLUtil.gerarStringIn("solicitacao.id_tipo_solicitacao_alteracao", TipoSolicitacao.MUDANCA_MODALIDADE, TipoSolicitacao.MUDANCA_MODALIDADE_ENSINO);
        }

        if( whereSituacao ) {
            sql += (" and status.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
        }

        if(whereModalidade) {
            sql+=" and progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
        }

        if(wherePeriodo){
            sql += " AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :periodoInicial AND :periodoFinal ";
        } else if(periodoInicial != null){
            sql += "AND :periodoInicial <= TRUNC(solicitacao.dh_solicitacao) ";
        } else if(periodoFinal !=null){
            sql += "AND TRUNC(solicitacao.dh_solicitacao) <= :periodoFinal ";
        }

        sql += " ORDER BY solicitacao.an_solicitacao DESC, solicitacao.dh_solicitacao , pessoa_ies.nm_pessoa, programa.nm_programa";

        Query q = getEntityManager().createNativeQuery(select+sql);
        q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);

        if(whereNumero)
            q.setParameter("numero", numero);

        if(whereTipoSolicitante)
            q.setParameter("idTipoSolicitante", idTipoSolicitante);

        if(whereAno)
            q.setParameter("ano", ano);

        if(wherePrograma)
            q.setParameter("idPrograma", idPrograma);

        if(whereFinanciador)
            q.setParameter("financiador", "%"+financiador.toUpperCase()+"%");

        if(whereProgFomentoExterno)
            q.setParameter("programaFomento", "%"+programaFomento.toUpperCase()+"%");

        if(whereAreaAvaliacao)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        if(whereTipo && idTipo != TipoSolicitacao.MUDANCA_MODALIDADE)
            q.setParameter("idTipo", idTipo);

        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
            if(whereIdentificadorVeiculo)
                q.setParameter("identificadorVeiculo", identificadorVeiculo);
            if(whereNomeVeiculo)
                q.setParameter("nomeVeiculo", nomeVeiculo.toUpperCase());
        }

        if(wherePeriodo){
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        } else if(periodoInicial != null){
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
        } else if(periodoFinal !=null){
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        }

        if(whereModalidade) {
            q.setParameter("idModalidade",  idModalidade);
        }

        if(paginacao != null){
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);

            if(whereNumero)
                count.setParameter("numero", numero);

            if(whereTipoSolicitante)
                count.setParameter("idTipoSolicitante", idTipoSolicitante);

            if(whereAno)
                count.setParameter("ano", ano);

            if(wherePrograma)
                count.setParameter("idPrograma", idPrograma);

            if(whereFinanciador)
                count.setParameter("financiador", "%"+financiador.toUpperCase()+"%");

            if(whereProgFomentoExterno)
                count.setParameter("programaFomento", "%"+programaFomento.toUpperCase()+"%");

            if(whereAreaAvaliacao)
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);

            if(whereTipo && idTipo != TipoSolicitacao.MUDANCA_MODALIDADE)
                count.setParameter("idTipo", idTipo);

            if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
                if(whereIdentificadorVeiculo)
                    count.setParameter("identificadorVeiculo", identificadorVeiculo);
                if(whereNomeVeiculo)
                    count.setParameter("nomeVeiculo", nomeVeiculo.toUpperCase());
            }

            if(wherePeriodo){
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            } else if(periodoInicial != null){
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            } else if(periodoFinal !=null){
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            }

            if(whereModalidade) {
                count.setParameter("idModalidade",  idModalidade);
            }

            paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

        for(Object[] obj: lista){
            int j = 0;
            SolicitacaoCoordenador s = new SolicitacaoCoordenador();
            s.setPrograma(new Programa());
            s.getPrograma().setAreaConhecimento(new AreaConhecimento());
            s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
            s.setIes(new InstituicaoEnsino());


            s.getPrograma().setModalidade(new ProgramaModalidade());

            Object idProgModalidade = (obj[j++]);
            Object 	nomeModalidade =  obj[j++];
            if(idProgModalidade != null) {

                s.getPrograma().getModalidade().setId(((BigDecimal) idProgModalidade).longValue());
                s.getPrograma().getModalidade().setNome(nomeModalidade.toString());
            }


            s.setId(((BigDecimal)obj[j++]).longValue());
            s.setNumero(((BigDecimal)obj[j++]).longValue());
            s.setAno(((BigDecimal)obj[j++]).intValue());



            Object idProg = (obj[j++]);
            Object nomeProg = (obj[j++]);
            Object 	codProg =  obj[j++];
            if(idProg != null){
                s.getPrograma().setId(((BigDecimal) idProg).longValue());
                s.getPrograma().setNome(nomeProg.toString());
                s.getPrograma().setCodigo(codProg.toString());
            }


            Object idAreaConhecimento = (obj[j++]);
            Object nomeAreaConhecimento = (obj[j++]);
            Object idAreaAv = (obj[j++]);
            Object nomeAreaAv = (obj[j++]);
            if(idAreaConhecimento != null) {
                s.getPrograma().getAreaConhecimento().setId(((BigDecimal)idAreaConhecimento).longValue());
                s.getPrograma().getAreaConhecimento().setNome((String)nomeAreaConhecimento);
                s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal)idAreaAv).longValue());
                s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)nomeAreaAv);
            }

            s.getIes().setId(((BigDecimal)obj[j++]).longValue());
            s.getIes().setSgInstituicaoEnsino((String)obj[j++]);
            s.getIes().setNmPessoa((String)obj[j++]);
            s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
            s.setTipo(((BigDecimal)obj[j++]).longValue());
            s.getTipo().setDescricao((String)obj[j++]);

            s.setDataSolicitacao((Date)obj[j++]);

            Long idRelacionamentoSolicitante = ((BigDecimal)obj[j++]).longValue();
            s.setRelacionamento(new RelacionamentoPessoa());
            s.getRelacionamento().setSubPapel(new PapelPessoa());
            s.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
            s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
            s.getRelacionamento().setId(idRelacionamentoSolicitante);
            s.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
            s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
            s.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
            s.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[j++]);

            s.setDataHomologacaoProReitor(parseDate(obj[j++]));

            if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
                SolicitacaoCadastroVeiculo scv = new SolicitacaoCadastroVeiculo();
                scv.setId(((BigDecimal)obj[j++]).longValue());
                scv.setNmVeiculo((String)obj[j++]);

                Object idIdentSolicitacao = obj[j++];
                Object cdIdentSolicitacao = obj[j++];

                scv.setIdentificadorSolicitacaoCadastroVeiculo(new IdentificadorSolicitacaoCadastroVeiculo());
                if(!ValidatorUtil.isEmpty(idIdentSolicitacao)){
                    scv.getIdentificadorSolicitacaoCadastroVeiculo().setId(((BigDecimal)idIdentSolicitacao).longValue());
                    scv.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado((String)cdIdentSolicitacao);
                }
                s.setSolicitacaoCadastroVeiculo(scv);
            }
            
            if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
				
				SolicitacaoFinanciador solFinan = new SolicitacaoFinanciador();
				
				if (tipoFinanciador == null) {
					
					long idSolFinanciador = parseLong(obj[j++]);
					String nomePJ = parseString(obj[j++]);
					String irPJ = parseString(obj[j++]);
					Long idTipoDocPJ = parseLong(obj[j++]);
					String nomeFantasia = parseString(obj[j++]);
					String nomePF = parseString(obj[j++]);
					String irPF = parseString(obj[j++]);
					Long idTipoDocPF = parseLong(obj[j++]);
					
					if (nomePJ != null) {
						solFinan.iniciarPessoaJuridica();
						solFinan.getDadosPessoaJuridica().setId(idSolFinanciador);
						solFinan.getDadosPessoaJuridica().setNomePessoa(nomePJ);
						solFinan.getDadosPessoaJuridica().setDsIdentificadorRegistrado(irPJ);
						solFinan.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(idTipoDocPJ));
						solFinan.getDadosPessoaJuridica().setNomeFantasia(nomeFantasia);
					} else if (nomePF != null) {
						solFinan.iniciarPessoaFisica();
						solFinan.getDadosPessoaFisica().setId(idSolFinanciador);
						solFinan.getDadosPessoaFisica().setNomePessoa(nomePF);
						solFinan.getDadosPessoaFisica().setDsIdentificadorRegistrado(irPF);
						solFinan.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(idTipoDocPF));
					}
						
					
					
				} else if(tipoFinanciador.equals(Pessoa.TIPO_JURIDICA)){
					
					solFinan.iniciarPessoaJuridica();
					solFinan.getDadosPessoaJuridica().setId(parseLong(obj[j++]));
					solFinan.getDadosPessoaJuridica().setNomePessoa(parseString(obj[j++]));
					solFinan.getDadosPessoaJuridica().setDsIdentificadorRegistrado(parseString(obj[j++]));
					solFinan.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[j++])));
					solFinan.getDadosPessoaJuridica().setNomeFantasia(parseString(obj[j++]));
					
				} else {

					solFinan.iniciarPessoaFisica();
					solFinan.getDadosPessoaFisica().setId(parseLong(obj[j++]));
					solFinan.getDadosPessoaFisica().setNomePessoa(parseString(obj[j++]));
					solFinan.getDadosPessoaFisica().setDsIdentificadorRegistrado(parseString(obj[j++]));
					solFinan.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[j++])));
					
				}
				
				if (solFinan.getDadosPessoaFisica() == null && solFinan.getDadosPessoaJuridica() == null) {
					PapelPessoaPre papelPre = new PapelPessoaPre();
					
	                papelPre.setId(((BigDecimal)obj[j++]).longValue());
	                papelPre.setTipoPapel(new TipoPapelPessoa());
	                papelPre.getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
	                papelPre.setPessoa(new PessoaPre());
	                papelPre.getPessoa().setId(((BigDecimal)obj[j++]).longValue());
	                papelPre.getPessoa().setNome((String)obj[j++]);
	                papelPre.getPessoa().setIdentificador(new IdentificadorRegistradoPre());
	                papelPre.getPessoa().getIdentificador().setNumero((String)obj[j++]);
	                papelPre.getPessoa().getIdentificador().setTipo(new TipoIdentificadorRegistrado(((BigDecimal)obj[j++]).longValue()));
	                papelPre.getPessoa().getIdentificador().getTipo().setDsTipoIdentificador((String)obj[j++]);
	
	                solFinan.setPapelPessoa(papelPre);
				} else
					j += 7;
                
                copiarDadosPessoaPre(solFinan);
                
				s.setSolicitacaoFinanciador(solFinan);
			}

            if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO){
                SolicitacaoProgramaFomentoExterno solProgFom = new SolicitacaoProgramaFomentoExterno();
                solProgFom.setFinanciador(new Financiador());
                solProgFom.getFinanciador().setPapelPessoa(new PapelPessoa());
                solProgFom.getFinanciador().getPapelPessoa().setPessoa(new PessoaFisica());
                solProgFom.setId(((BigDecimal)obj[j++]).longValue());
                solProgFom.setNmProgramaExterno((String)obj[j++]);
                solProgFom.getFinanciador().getPessoa().setNmPessoa((String) obj[j++]);

                s.setSolicitacaoProgramaFomentoExterno(solProgFom);
            }

            if( ! solicitacoes.contains(s)) {
                solicitacoes.add(s);
            }

        }

        return solicitacoes;

    }

	public Date findDataDeInicioPrevistaDoPrograma(long idPrograma) {
		StringBuilder sql = new StringBuilder(); 
		sql.append(" SELECT MAX(solAltCurso.novaDataFuncionamento) ");
		sql.append("   FROM SolicitacaoCoordenador solicitacao ");
		sql.append("        JOIN solicitacao.solicitacaoAlteracaoCurso solAltCurso ");
		sql.append("        JOIN solicitacao.programaInstituicaoEnsino programaIes ");
		sql.append("  WHERE programaIes.programa.id = :idPrograma ");
		sql.append("    AND solicitacao.situacao.status = :statusHomologado ");
		sql.append("    AND solicitacao.tipo.id = :tipoInicioFuncionamento ");
		
		Query q = getEntityManager().createQuery(sql.toString());
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("statusHomologado", StatusSolicitacao.HOMOLOGADA);
		q.setParameter("tipoInicioFuncionamento", TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO);
		
		return (Date) q.getSingleResult();
	}

	private void copiarDadosPessoaPre(SolicitacaoFinanciador solFinan) {
		if (	(solFinan.getDadosPessoaFisica() == null || solFinan.getDadosPessoaFisica().getNomePessoa() == null) && 
				(solFinan.getDadosPessoaJuridica() == null || solFinan.getDadosPessoaJuridica().getNomePessoa() == null) && 
				solFinan.getPapelPessoa() != null) {
			
        	if (solFinan.getPapelPessoa().getPessoa().getIdentificador().getTipo().isCPF() || solFinan.getPapelPessoa().getPessoa().getIdentificador().getTipo().isPassaporte()) {
        		solFinan.setDadosPessoaFisica(new SolAgenciaFomentoPF());
        		solFinan.getDadosPessoaFisica().setNomePessoa(solFinan.getPapelPessoa().getPessoa().getNome());
				solFinan.getDadosPessoaFisica().setDsIdentificadorRegistrado(solFinan.getPapelPessoa().getPessoa().getIdentificador().getNumero());
				solFinan.getDadosPessoaFisica().setTipoIdentificadorRegistrado(solFinan.getPapelPessoa().getPessoa().getIdentificador().getTipo());
        	} else {
        		solFinan.setDadosPessoaJuridica(new SolAgenciaFomentoPJ());
        		solFinan.getDadosPessoaJuridica().setNomePessoa(solFinan.getPapelPessoa().getPessoa().getNome());
				solFinan.getDadosPessoaJuridica().setDsIdentificadorRegistrado(solFinan.getPapelPessoa().getPessoa().getIdentificador().getNumero());
				solFinan.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(solFinan.getPapelPessoa().getPessoa().getIdentificador().getTipo());
        	}
        }
	}

	public long qtdSolicitacoesAutorizacao(long idIes, long tipoSolicitacao) {

        StringBuilder sql = null;
        boolean whereIes = ValidatorUtil.isNotEmpty(idIes);

        sql = new  StringBuilder (
                "  SELECT count (DISTINCT solCoordenador.id_solicitacao) " + 
                " 	FROM   ppg_gestao.solicitacao_alteracao solCoordenador  " + 
                " 			inner join ppg_gestao.tipo_sol_alteracao tipo    ON tipo.id_tp_sol_alteracao =   solCoordenador.id_tipo_solicitacao_alteracao " + 
                " 			inner join ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = solCoordenador.id_programa_instituicao_ensino " + 
                " 			inner join ppg_gestao.programa_ppg prog        ON prog.id_programa = pies.id_programa  " + 
                " 			inner join ppg_gestao.sol_alteracao_situacao sit       ON sit.id_sol_alteracao_situacao =     solCoordenador.id_sol_alt_situacao_atual " + 
                " 			inner join (" +
                "				SELECT sitInicial.ID_SOLICITACAO, sitInicial.ST_SOLICITACAO_ALTERACAO, pp.ID_TIPO_PAPEL " + 
                "				FROM ppg_gestao.sol_alteracao_situacao sitInicial " + 
            	"					inner join  (" +
            	"						SELECT MIN(sit.DH_SITUACAO) as DH_SITUACAO, sit.ID_SOLICITACAO " + 
            	"						FROM ppg_gestao.sol_alteracao_situacao sit GROUP BY sit.ID_SOLICITACAO) sit ON sit.ID_SOLICITACAO = sitInicial.ID_SOLICITACAO " + 
            	"					inner join  corporativo.papel_pessoa pp ON pp.ID_PAPEL_PESSOA =  sitInicial.ID_PAPEL_PESSOA " + 
            	"				WHERE sitInicial.DH_SITUACAO = sit.DH_SITUACAO) sitInicial ON sitInicial.id_solicitacao = solCoordenador.id_solicitacao" + 
                " WHERE  (sit.ST_SOLICITACAO_ALTERACAO = :enviada " +
                "		OR (sit.ST_SOLICITACAO_ALTERACAO = :retornada " + 
                " 			AND sitInicial.ST_SOLICITACAO_ALTERACAO = :autorizada " + 
                " 			AND sitInicial.id_tipo_papel = :papel))" + 
                " 	AND pies.ID_INSTITUICAO_ENSINO = :idIes " +
                "	AND tipo.id_tp_sol_alteracao = :idTipoSolicitacao "
        );


        Query q = getEntityManager().createNativeQuery(sql.toString());
        
        q.setParameter("enviada", StatusSolicitacao.ENVIADA);
        q.setParameter("retornada", StatusSolicitacao.RETORNADA);
        q.setParameter("autorizada", StatusSolicitacao.AUTORIZADA);
        q.setParameter("papel", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("idIes", idIes);
        q.setParameter("idTipoSolicitacao", tipoSolicitacao);
            
            
        return ((BigDecimal)q.getSingleResult()).longValue();
    }
	
	public List<TipoSolicitacao> findTipoSolicitacaoFimMinterDinterPci() {
		String sql = " SELECT tipo.ID_TP_SOL_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, tipo.AN_SEQUENCIA_NUMERO " + 
				"	FROM ppg_gestao.tipo_sol_alteracao tipo " + 
				"	where ( " +SQLUtil.gerarStringIn("tipo.ID_TP_SOL_ALTERACAO", TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, 
						TipoSolicitacao.FIM_MINTER_DINTER) + ")";				
		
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
	
	public String findById(long id) {
		String sql = "SELECT solicitacao.id_solicitacao,  " + 
				"            solicitacao.ds_solicitacao " + 
				" FROM ppg_gestao.solicitacao_alteracao solicitacao " + 
				" WHERE solicitacao.id_solicitacao = :id ";
		
		Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("id", id);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
		
		return parseString(lista.get(0)[1]);
	}
	
	public Map<TipoSolicitacao, List<SolicitacaoCoordenadorDto>> findByPrograma(long idPrograma, int anoBase) {
		
		String sql = " SELECT  sol.ID_SOLICITACAO,   " + 
				"       sol.DH_SOLICITACAO, " + 
				"       tipo.ID_TP_SOL_ALTERACAO, " + 
				"		sit.ST_SOLICITACAO_ALTERACAO, " + 
				"		EXTRACT(YEAR FROM sit.DH_SITUACAO) as anoSituacao, " + 
				"		solAlteracaoPpg.ID_AREA_CONHECIMENTO_ATUAL, " + 
				"		solAlteracaoPpg.ID_MODALIDADE_ORIGEM, " + 
				"		solMudancaNome.DS_CONTEUDO_ORIGEM,  " + 
				"		solMudancaNome.CD_TIPO_ENTIDADE,  " + 
				"		solMudancaNome.CD_ENTIDADE_ID, " +
				"  		solalteracaocurso.id_curso," +
				"       solAlteracaoCurso.dt_funcionamento_destino, " +
				"       solAlteracaoCurso.dt_funcionamento_origem " +
				" FROM ppg_gestao.solicitacao_alteracao sol    " + 
				" JOIN ppg_gestao.tipo_sol_alteracao tipo ON tipo.ID_TP_SOL_ALTERACAO = sol.ID_TIPO_SOLICITACAO_ALTERACAO    " + 
				" JOIN ppg_gestao.sol_alteracao_situacao sit ON sit.ID_SOL_ALTERACAO_SITUACAO = sol.ID_SOL_ALT_SITUACAO_ATUAL    " + 
				" LEFT JOIN ppg_gestao.sol_cadastro_alteracao solMudancaNome ON solMudancaNome.id_solicitacao = sol.id_solicitacao " + 
				" LEFT JOIN ppg_gestao.sol_alteracao_programa solAlteracaoPpg ON solAlteracaoPpg.id_solicitacao = sol.id_solicitacao " +
				" LEFT JOIN ppg_gestao.sol_alteracao_curso solAlteracaoCurso ON solAlteracaoCurso.id_solicitacao = sol.id_solicitacao " +
				" LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = sol.ID_PROGRAMA_INSTITUICAO_ENSINO    " + 
				" LEFT JOIN ppg_gestao.sol_alteracao_curso sol_alt_curso ON sol_alt_curso.ID_SOLICITACAO = sol.ID_SOLICITACAO    " + 
				" LEFT JOIN curso.curso_ppg curso_sol ON curso_sol.ID_curso = sol_alt_curso.ID_CURSO    " + 
				" LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa OR curso_sol.id_programa = programa.id_programa) " +
				" WHERE programa.ID_PROGRAMA = :idPrograma " +
				" AND EXTRACT(YEAR FROM sol.DH_SOLICITACAO) > :anoBase " +
				" AND " + SQLUtil.gerarStringIn("sit.ST_SOLICITACAO_ALTERACAO", Arrays.asList(StatusSolicitacao.HOMOLOGADA, StatusSolicitacao.PUBLICADA, StatusSolicitacao.A_PUBLICAR));
		
		sql += " ORDER BY sit.DH_SITUACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("anoBase", anoBase);
		
		Map<TipoSolicitacao, List<SolicitacaoCoordenadorDto>> mapa = new LinkedHashMap<TipoSolicitacao, List<SolicitacaoCoordenadorDto>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			SolicitacaoCoordenadorDto solicitacao = new SolicitacaoCoordenadorDto();
			solicitacao.setId(parseLong(obj[i++]));
			solicitacao.setDataSolicitacao(parseDate(obj[i++]));
			solicitacao.setTipoSolicitacao(parseLong(obj[i++]));
			
			TipoSolicitacao tipo = new TipoSolicitacao(solicitacao.getTipoSolicitacao());
			
			solicitacao.setSituacao(parseLong(obj[i++]));
			solicitacao.setAnoSituacao(parseInteger(obj[i++]));
			solicitacao.setIdAreaAntiga(parseLong(obj[i++]));
			solicitacao.setIdModalidadeAntiga(parseLong(obj[i++]));
			solicitacao.setNomeProgramaCursoAntigo(parseString(obj[i++]));
			solicitacao.setTipoEntidade(parseInteger(obj[i++]));
			solicitacao.setIdEntidade(parseLong(obj[i++]));
			solicitacao.setIdCursoAlteracao(parseLong(obj[i++]));
			solicitacao.setDataInicioCursoAntiga(parseDate(obj[i++]));
			solicitacao.setDataInicioCursoOrigem(parseDate(obj[i++]));
			
			if(!mapa.containsKey(tipo)){
				mapa.put(tipo, new ArrayList<SolicitacaoCoordenadorDto>());
			}
			
			mapa.get(tipo).add(solicitacao);
		}
		
		return mapa;
	}
	
	
	public List<SolicitacaoCoordenador> findRelatorioPendenciasDesativacaoPedido(Long idTipoSolicitacao, Long idIes, Long idPrograma, Long idAreaAvaliacao, 
																						Integer idStatusSituacao, Date dataInicio, Date dataFim) {
		boolean whereIdIes = isNotEmpty(idIes) ? true : false;
		boolean whereIdPrograma = isNotEmpty(idPrograma) ? true : false;
		boolean whereIdAreaAvaliacao = isNotEmpty(idAreaAvaliacao) ? true : false;
		boolean whereIdStatusSituacao = isNotEmpty(idStatusSituacao) ? true : false;
		boolean wherePeriodo = (isNotEmpty(dataInicio) && isNotEmpty(dataFim)) ? true : false;

		String sql = " SELECT DISTINCT(solicitacao.id_solicitacao),  " + 
				"		solicitacao.id_tipo_solicitacao_alteracao,  " + 
				"		tipo.ds_tipo_solicitacao_alteracao,  " + 
				"		solicitacao.nr_solicitacao,  " + 
				"		solicitacao.an_solicitacao,  " + 
				"		status.st_solicitacao_alteracao,  " + 
				"		solicitacao.dh_solicitacao,  " + 
				"		(SELECT MAX(sit.dh_situacao)  " + 
				" 		FROM ppg_gestao.sol_alteracao_situacao sit  " + 
				" 		WHERE sit.ST_SOLICITACAO_ALTERACAO = " + StatusSolicitacao.HOMOLOGADA +
				" 		AND sit.id_solicitacao = solicitacao.id_solicitacao) AS DT_HOMOLOGACAO_CAPES,  " + 
				"		(SELECT MAX(sit.dh_situacao)  " + 
				" 		FROM ppg_gestao.sol_alteracao_situacao sit  " + 
				" 		WHERE sit.ST_SOLICITACAO_ALTERACAO = " + StatusSolicitacao.AUTORIZADA +
				" 		AND sit.id_solicitacao = solicitacao.id_solicitacao) AS DT_HOMOLOGACAO_PRO_REITOR,  " + 
				"		ies.id_instituicao_ensino,  " + 
				"		pessoa_ies.nm_pessoa,  " + 
				"		ies.sg_instituicao_ensino,  " + 
				"		programa.id_programa,  " + 
				"		programa.nm_programa,  " + 
				"		programa.cd_programa_ppg,  " + 
				" 		(SELECT LISTAGG(grau.nm_grau_academico, ' | ')   " + 
				"    		WITHIN GROUP (ORDER BY grau.nm_grau_academico) AS grau  " + 
				"    		FROM curso.curso_ppg c1  " + 
				"    		JOIN corporativo.grau_academico grau ON c1.id_grau_academico = grau.id_grau_academico  " + 
				"    		WHERE c1.id_programa = programa.id_programa  " + 
				"		) AS NM_GRAU_PROGRAMA," +
				"		areaavaliacao.id_area_avaliacao,  " + 
				"		areaavaliacao.nm_area_avaliacao  " + 
				" FROM ppg_gestao.solicitacao_alteracao solicitacao  " + 
				" INNER JOIN corporativo.relacionamento_pessoa         rel_pessoa ON ( rel_pessoa.id_relacionamento = solicitacao.id_relacionamento )  " + 
				" INNER JOIN corporativo.papel_pessoa                  super_papel ON ( super_papel.id_papel_pessoa = rel_pessoa.id_super_papel )  " + 
				" LEFT JOIN ppg_gestao.programa_instituicao_ensino    pies ON ( solicitacao.id_programa_instituicao_ensino = pies.id_programa_instituicao_ensino)  " + 
				" LEFT JOIN ppg_gestao.sol_alteracao_programa         sol_alt_prog ON sol_alt_prog.id_solicitacao = solicitacao.id_solicitacao  " + 
				" LEFT JOIN ppg_gestao.sol_alteracao_curso            sol_alt_curso ON sol_alt_curso.id_solicitacao = solicitacao.id_solicitacao  " + 
				" LEFT JOIN curso.curso_ppg                           curso_sol ON curso_sol.id_curso = sol_alt_curso.id_curso  " + 
				" LEFT JOIN ppg_gestao.programa_ppg                   programa ON ( pies.id_programa = programa.id_programa  " + 
				"                                                OR sol_alt_prog.id_programa = programa.id_programa  " + 
				"                                                OR curso_sol.id_programa = programa.id_programa )  " + 
				" LEFT JOIN corporativo.area_conhecimento             areaconhecimento ON ( programa.id_area_conhecimento_atual = areaconhecimento.id_area_conhecimento )  " + 
				" LEFT JOIN corporativo.area_avaliacao                areaavaliacao ON ( areaconhecimento.id_area_avaliacao = areaavaliacao.id_area_avaliacao )  " + 
				" INNER JOIN corporativo.instituicao_ensino            ies ON ( super_papel.id_pessoa = ies.id_instituicao_ensino )  " + 
				" INNER JOIN corporativo.pessoa                        pessoa_ies ON ( ies.id_instituicao_ensino = pessoa_ies.id_pessoa )  " + 
				" INNER JOIN ppg_gestao.tipo_sol_alteracao             tipo ON ( solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao )  " + 
				" INNER JOIN ppg_gestao.sol_alteracao_situacao         status ON status.id_sol_alteracao_situacao = solicitacao.id_sol_alt_situacao_atual  " + 
				" LEFT JOIN ppg_gestao.programa_modalidade            modalidade ON modalidade.id_programa_modalidade = programa.id_programa_modalidade  " + 
				" WHERE solicitacao.id_tipo_solicitacao_alteracao = :idTipoSolicitacao  ";

		if (whereIdIes)
			sql += " AND ies.id_instituicao_ensino = :idIes ";

		if (whereIdPrograma)
			sql += " AND programa.id_programa = :idPrograma ";

		if (whereIdAreaAvaliacao)
			sql += " AND areaavaliacao.id_area_avaliacao = :idAreaAvaliacao ";

		if (whereIdStatusSituacao)
			sql += " AND status.ST_SOLICITACAO_ALTERACAO = :idStatusSituacao ";

		if (wherePeriodo)
			sql += "AND (solicitacao.dh_solicitacao BETWEEN :dataInicio AND :dataFim) ";
		else if (dataInicio != null)
			sql += " AND (:dataInicio <= solicitacao.dh_solicitacao) ";
		else if (dataFim != null)
			sql += " AND (solicitacao.dh_solicitacao <= :dataFim) ";

		sql += " ORDER BY solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, pessoa_ies.nm_pessoa, programa.id_programa, solicitacao.nr_solicitacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoSolicitacao", idTipoSolicitacao);
		
		if(whereIdIes)
			q.setParameter("idIes", idIes);
		
		if(whereIdPrograma)
			q.setParameter("idPrograma", idPrograma);
		
		if(whereIdAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if(whereIdStatusSituacao)
			q.setParameter("idStatusSituacao", idStatusSituacao);
		
		if(wherePeriodo) {
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFim);
		} else if (dataInicio != null) {
			q.setParameter("dataInicio", dataInicio);
		} else if (dataFim != null) {
			q.setParameter("dataFim", dataFim);
		}
		
		List<SolicitacaoCoordenador> solicitacoes = new ArrayList<>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();
			solicitacao.setId(parseLong(obj[i++]));
			solicitacao.getTipo().setId(parseLong(obj[i++]));
			solicitacao.getTipo().setDescricao(parseString(obj[i++]));
			solicitacao.setNumero(parseLong(obj[i++]));
			solicitacao.setAno(parseInteger(obj[i++]));
			solicitacao.setStatus(new StatusSolicitacao(parseInteger(obj[i++])));
			solicitacao.setDataSolicitacao(parseDate(obj[i++]));
			solicitacao.setDataHomologacaoDAV(parseDate(obj[i++]));
			solicitacao.setDataHomologacaoProReitor(parseDate(obj[i++]));
			solicitacao.setIes(new InstituicaoEnsino());
			solicitacao.getIes().setId(parseLong(obj[i++]));
			solicitacao.getIes().setNmPessoa(parseString(obj[i++]));
			solicitacao.getIes().setSgInstituicaoEnsino(parseString(obj[i++]));
			solicitacao.setPrograma(new Programa());
			solicitacao.getPrograma().setId(parseLong(obj[i++]));
			solicitacao.getPrograma().setNome(parseString(obj[i++]));
			solicitacao.getPrograma().setCodigo(parseString(obj[i++]));
			solicitacao.getPrograma().setNivelPrograma(parseString(obj[i++]));
			solicitacao.getPrograma().setAreaConhecimento(new AreaConhecimento());
			solicitacao.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			solicitacao.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(parseLong(obj[i++]));
			solicitacao.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
			
			solicitacoes.add(solicitacao);
		}
		
		return solicitacoes;
	}
	
	public Date findDataHomologacao(long idSolicitacao, long codigoTipoPapel) {
		
		String sql = "SELECT max(sit_sol.dh_situacao) "
				+ "FROM ppg_gestao.sol_alteracao_situacao sit_sol "
				+ "JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO sa ON sa.ID_SOLICITACAO = sit_sol.ID_SOLICITACAO "
				+ "JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = sit_sol.ID_PAPEL_PESSOA "
				+ "JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpp ON tpp.ID_TIPO_PAPEL = pp.ID_TIPO_PAPEL "
				+ "WHERE 1 = 1 "
				+ "AND sit_sol.id_solicitacao = sa.id_solicitacao";
		
				if(codigoTipoPapel == TipoPapelPessoa.TIPO_PAPEL_GESTOR_DAV || codigoTipoPapel == TipoPapelPessoa.TIPO_PAPEL_GESTOR_CAPES ||
						codigoTipoPapel == TipoPapelPessoa.USUARIO_SISTEMA) {
					sql +=" AND tpp.ID_TIPO_PAPEL IN (3,21,22,41) ";
				}else {
					sql +=" AND tpp.ID_TIPO_PAPEL = :codigoTipoPapel ";
				}
				sql += " AND sa.id_solicitacao = :idSolicitacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(codigoTipoPapel == TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR) {
			q.setParameter("codigoTipoPapel", codigoTipoPapel);
		}
		q.setParameter("idSolicitacao", idSolicitacao);
		
		Object lista = q.getSingleResult();
		
		return parseDate(lista);
		
	}
	
	public SolicitacaoCoordenador findParecerPorTipoPapel(long idSolicitacao, long codigoTipoPapel) {
		
		String sql = "SELECT DBMS_LOB.SUBSTR(sit_sol.ds_observacao, 40000, 1) "
				+ "FROM ppg_gestao.sol_alteracao_situacao sit_sol "
				+ "JOIN PPG_GESTAO.SOLICITACAO_ALTERACAO sa ON sa.ID_SOLICITACAO = sit_sol.ID_SOLICITACAO "
				+ "JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = sit_sol.ID_PAPEL_PESSOA "
				+ "JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tpp ON tpp.ID_TIPO_PAPEL = pp.ID_TIPO_PAPEL "
				+ "WHERE 1 = 1 ";
		
		if(codigoTipoPapel == TipoPapelPessoa.TIPO_PAPEL_GESTOR_DAV || codigoTipoPapel == TipoPapelPessoa.TIPO_PAPEL_GESTOR_CAPES ||
			codigoTipoPapel == TipoPapelPessoa.USUARIO_SISTEMA) {
				sql +=" AND tpp.ID_TIPO_PAPEL IN (3,21,22,41) ";
		}else {
				sql +=" AND tpp.ID_TIPO_PAPEL IN (262,20,18) ";
		}
		
		sql += " AND sa.id_solicitacao = :idSolicitacao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idSolicitacao", idSolicitacao);
		
		SolicitacaoCoordenador parecerAtual = new SolicitacaoCoordenador();
		StringBuilder texto = new StringBuilder();
		List<Object> lista = q.getResultList();
		
		if (lista != null && !lista.isEmpty()) {
			
	        for (Object obj : lista) {
	            if (obj != null) {
	            	String parecerTemp = obj.toString();
	                texto.append(parecerTemp);
	            }
	        }
	        parecerAtual.setObservacao(texto.toString());
	    }
		

		return parecerAtual;
	}

	
}