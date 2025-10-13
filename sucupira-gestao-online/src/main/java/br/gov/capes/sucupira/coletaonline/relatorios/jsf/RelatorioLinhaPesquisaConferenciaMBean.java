package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfLinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência das Linhas de Pesquisa
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioLinhaPesquisaConferenciaMBean")
@SessionScoped
public class RelatorioLinhaPesquisaConferenciaMBean extends TemplateRelatorioProgramaMBean<LinhaPesquisa>{

	private static final long serialVersionUID = 419727026990801822L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioLinhaPesquisa";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelLinhaPesquisa";

	/** Representa uma lista de linhas de pesquisa */
	private List<LinhaPesquisa> linhasPesquisa;
	
	/** Mapa de produções para cada linha de pesquisa */
	private Map<Long, List<Producao>> producoes;
	
	/** Mapa de trabalhos de conclusão para cada linha de pesquisa */
	private Map<Long, List<TrabalhoConclusao>> trabalhosConclusao;
	
	/** Tipo de Relatório */
	private Integer tipoRelatorioXLS;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfLinhaPesquisa geradorRelatorio;
	
	private static final Integer TIPO_RELATORIO_XLS_COM_PROJETOS = 1;
	private static final Integer TIPO_RELATORIO_XLS_COM_PRODUCOES = 2;
	private static final Integer TIPO_RELATORIO_XLS_COM_TCCS = 3;
	
	/**
	 * Método responsável por realizar a consulta referente a linha de Pesquisa
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws Exception {
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.HTML == tipoExibicaoRelatorio) {
			return gerarRelatorioHTML(programaIes, ano);
		} else if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio) {
			return gerarXls(programaIes, ano, todosProReitor);
		}
		return null;
	}
	
	private String gerarXls(ProgramaInstituicaoEnsino programaIes, Integer ano, boolean todosProReitor) throws IOException, NegocioException, InterruptedException {

		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
				
		arquivo = null;
		erro = false;
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();
		
		if (TIPO_RELATORIO_XLS_COM_PROJETOS == getTipoRelatorioXLS()) {

			long quantidade = getDao(ProjetoLinhaPesquisaDao.class).findQuantitativoProjetoLinhaPesquisa(ano, idIes, idPrograma);
			
			if(quantidade == 0){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			result = geradorRelatorio.gerarRelatorioComProjetos(ano, idPrograma, idIes);
			
		} else if (TIPO_RELATORIO_XLS_COM_PRODUCOES == getTipoRelatorioXLS()) {
			
			long quantidade = getDao(LinhaPesquisaDao.class).findQuantitativoProducaoLinhaPesquisa(ano, idIes, idPrograma, false);
			
			if(quantidade == 0){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			result = geradorRelatorio.gerarRelatorioComProducoes(ano, idPrograma, idIes);
			
		} else if (TIPO_RELATORIO_XLS_COM_TCCS == getTipoRelatorioXLS()) {
			
			long quantidade = getDao(LinhaPesquisaDao.class).findQuantitativoProducaoLinhaPesquisa(ano, idIes, idPrograma, true);
			
			if(quantidade == 0){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			result = geradorRelatorio.gerarRelatorioComTCCs(ano, idPrograma, idIes);
		}
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}

	private String gerarRelatorioHTML(ProgramaInstituicaoEnsino programaIes, Integer ano) {
		linhasPesquisa = getDao(LinhaPesquisaDao.class).findGeral(programaIes.getPrograma().getId(), ano);
		
		List<Long> idsLinhaPesquisa = new ArrayList<Long>();
		for (LinhaPesquisa linha : linhasPesquisa){
			if (!idsLinhaPesquisa.contains(linha.getId()))
				idsLinhaPesquisa.add(linha.getId());
		}
		
		if(!idsLinhaPesquisa.isEmpty()){
			producoes = getDao(ProducaoDao.class).findByListaIdsLinha(idsLinhaPesquisa,ano);
			trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByListaIdsLinha(idsLinhaPesquisa,ano);
		}
		
		if(ValidatorUtil.isEmpty(linhasPesquisa)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		
		return RELATORIO;
	}

	/**
	 * Recupera as linhas de pesquisa selecionadas
	 * 
	 * @return
	 */
	public List<LinhaPesquisa> getLinhasPesquisa() {
		for(LinhaPesquisa linha: linhasPesquisa){
			if (linha.getAreaConcentracaoPrograma().getId() == 0){
				linhasPesquisa.remove(linha);
				break;
			}
		}
		return linhasPesquisa;
	}

	public void setLinhasPesquisa(List<LinhaPesquisa> linhasPesquisa) {
		this.linhasPesquisa = linhasPesquisa;
	}

	public Map<Long, List<Producao>> getProducoes() {
		return producoes;
	}

	public void setProducoes(Map<Long, List<Producao>> producoes) {
		this.producoes = producoes;
	}

	public Map<Long, List<TrabalhoConclusao>> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(
			Map<Long, List<TrabalhoConclusao>> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public Integer getTipoRelatorioXLS() {
		if (tipoRelatorioXLS == null) {
			tipoRelatorioXLS = 1;
		}
		return tipoRelatorioXLS;
	}

	public void setTipoRelatorioXLS(Integer tipoRelatorioXLS) {
		this.tipoRelatorioXLS = tipoRelatorioXLS;
	}
	
	
	
}
