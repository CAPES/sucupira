package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroDao;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.AreaConcentracaoProgramaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.LinhaPesquisaColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria de linha de pesquisa
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaLinhaPesquisa extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private ParametroDao parametroDao;
	
	@Inject
	private LinhaPesquisaColetaDao linhaPesquisaColetaDao;
	
	@Inject
	private AreaConcentracaoProgramaColetaDao areaConcentracaoProgramaColetaDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.LINHAPESQUISA;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() throws SQLException {
		
		List<LinhaPesquisa> linhas = linhaPesquisaColetaDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario(), false);
		
		if(isEmpty(linhas)){
			
			addPendenciaErro("O programa deve possuir ao menos uma linha de pesquisa associada.");
			
		}else{
			
			HashSet<AreaConcentracaoPrograma> areasPrograma = areaConcentracaoProgramaColetaDao.findAreasConcentracaoByPrograma(getIdPrograma(), getAnoBaseCalendario(), false);
			
			String nomeLinhaSemArea = parametroDao.findByCodigo(ParametrosGerais.LINHA_PESQUISA_SEM_AREA).getValor();
			
			for(LinhaPesquisa linha : linhas){
				
				Pendencia pendencia = criarPendencia(linha.getNome().toUpperCase(), linha);
				
				validateCamposObrigatorios(linha, nomeLinhaSemArea, pendencia);
				
				validateAreaConcentracao(areasPrograma, linha, pendencia);
				
				addPendencia(pendencia);
			}
		}
		
	}

	/**
	 * Verifica se a área de concentração associado à linha de pesquisa ainda pertence ao programa.
	 * @param areasPrograma
	 * @param linha
	 * @param pendencia
	 */
	private void validateAreaConcentracao(HashSet<AreaConcentracaoPrograma> areasPrograma, LinhaPesquisa linha, Pendencia pendencia) {
		if(isNotEmpty(linha.getAreaConcentracaoPrograma())){
			AreaConcentracaoPrograma area = linha.getAreaConcentracaoPrograma();
			if(!areasPrograma.contains(area)){
				pendencia.addMensagemErro("A linha de pesquisa não possui área de concentração associada ou a mesma não está vigente para o ano da coleta.");
			}else{
				if(!PeriodoUtil.isInicioFimContidoPeriodo(linha.getDhInicio(), linha.getDhFim(), area.getDataInclusao(), area.getDataExclusao())){
					pendencia.addMensagemErro("A data de início da linha de pesquisa não deve ser anterior à data de início da área de concentração.");
				}
			}
		}
	}

	/**
	 * Valida os campos obrigatórios da linha de pesquisa
	 * @param linha
	 * @param nomeLinhaSemArea
	 * @param pendencia
	 */
	private void validateCamposObrigatorios(LinhaPesquisa linha, String nomeLinhaSemArea, Pendencia pendencia) {
		
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(linha.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(linha.getDescricao(), "Descrição", lista);
		ValidatorUtil.validateCampoDate(linha.getDhInicio(), "Data de Início", lista);

		if(linha.getNome() != null && !nomeLinhaSemArea.equalsIgnoreCase(linha.getNome())) {
			ValidatorUtil.validateRequired(linha.getAreaConcentracaoPrograma(), "Área de Concentração", lista);
		}
		
		if(!lista.isEmpty()){
			pendencia.addMensagemErro("Há dados obrigatórios que não foram informados.");
		}
	}

}
