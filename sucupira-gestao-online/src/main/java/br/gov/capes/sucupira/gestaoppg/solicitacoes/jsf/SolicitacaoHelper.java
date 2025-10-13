package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.util.HashMap;
import java.util.Map;

import br.gov.capes.comum.ppg_minter_dinter.adapter.mbean.ISolicitacaoProgramaMinterDinterMBean;
import br.gov.capes.comum.ppg_online.adapter.mbean.IConsultadorSolicitacao;
import br.gov.capes.sucupira.coletaonline.jsf.SolicitacaoProgramaFomentoExternoMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Responsável por identificar os MBeans responsáveis pelas solicitações e homologações
 * 
 * @author Thalisson Muriel
 *
 */
public class SolicitacaoHelper {
	
	/**
	 * Indica os MBens das solicitações existentes.
	 */
	public static Map<Long, Class<? extends IConsultadorSolicitacao>> solicitacoes;
	
	/**
	 * Indica os MBens das homologações existentes.
	 */
	public static Map<Long, Class<? extends IConsultadorSolicitacao>> homologacoes;
	
	static{
		solicitacoes = new HashMap<Long, Class<? extends IConsultadorSolicitacao>>();
		solicitacoes.put(TipoSolicitacao.CADASTRO_FINANCIADOR, SolicitarFinanciadorMBean.class);
		solicitacoes.put(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO, SolicitacaoProgramaFomentoExternoMBean.class);
		solicitacoes.put(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, SolicitarDescredenciamentoMBean.class);
		solicitacoes.put(TipoSolicitacao.MUDANCA_AREA_BASICA, SolicitarMudancaAreaMBean.class);
		solicitacoes.put(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, SolicitarAlteracaoProgCursoMBean.class);
        solicitacoes.put(TipoSolicitacao.MUDANCA_NOME, SolicitacaoProgramaCursoMBean.class);
		solicitacoes.put(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, SolicitarCadastroInicioFuncCursoMBean.class);
		solicitacoes.put(TipoSolicitacao.CADASTRO_VEICULO, SolicitarCadastroVeiculoMBean.class);
		solicitacoes.put(TipoSolicitacao.INICIO_MINTER_DINTER, SolicitarInicioProgMinterDinterMBean.class);
		solicitacoes.put(TipoSolicitacao.FIM_MINTER_DINTER, SolicitarInicioProgMinterDinterMBean.class);
		solicitacoes.put(TipoSolicitacao.MUDANCA_MODALIDADE, SolicitarMudancaModalidadeMBean.class);
		solicitacoes.put(TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE, ISolicitacaoProgramaMinterDinterMBean.class);
		solicitacoes.put(TipoSolicitacao.PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, ISolicitacaoProgramaMinterDinterMBean.class);
		solicitacoes.put(TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, SolicitarInicioProgMinterDinterMBean.class);
		
		homologacoes = new HashMap<Long, Class<? extends IConsultadorSolicitacao>>();
		homologacoes.put(TipoSolicitacao.CADASTRO_FINANCIADOR, HomologarFinanciadorMBean.class);
		homologacoes.put(TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO, HomologarProgFomentoExternoMBean.class);
		homologacoes.put(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, HomologarDescredenciamentoMBean.class);
		homologacoes.put(TipoSolicitacao.MUDANCA_AREA_BASICA, HomologarMudancaAreaMBean.class);
		homologacoes.put(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, HomologarAlteracaoProgCursoMBean.class);
		homologacoes.put(TipoSolicitacao.MUDANCA_NOME, HomologarSolicitacaoProgCursoMBean.class);
		homologacoes.put(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, HomologarInicioFuncCursoMBean.class);
		homologacoes.put(TipoSolicitacao.CADASTRO_VEICULO, HomologarCadastroVeiculoMBean.class);
		homologacoes.put(TipoSolicitacao.INICIO_MINTER_DINTER, HomologarDataMinterDinterMBean.class);
		homologacoes.put(TipoSolicitacao.FIM_MINTER_DINTER, HomologarDataMinterDinterMBean.class);
		homologacoes.put(TipoSolicitacao.MUDANCA_MODALIDADE, HomologarMudancaModalidadeMBean.class);
		homologacoes.put(TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES, HomologarDataMinterDinterMBean.class);
	}
	
	/**
	 * Recupera o MBean de solicitação de acordo com seu tipo
	 * 
	 * @param id
	 * @return
	 */
	public static Class<? extends IConsultadorSolicitacao> getSolicitacao(long id){
		return solicitacoes.get(id);
	}
	
	/**
	 * Recupera o MBean de homologação de acordo com seu tipo
	 * 
	 * @param id
	 * @return
	 */
	public static Class<? extends IConsultadorSolicitacao> getHomologacao(long id){
		return homologacoes.get(id);
	}
	
}
