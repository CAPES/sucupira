package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfTrabalhoConclusao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Trabalhos de Conclusão.
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioTrabalhoConclusaoConferenciaMBean")
@SessionScoped
public class RelatorioTrabalhoConclusaoConferenciaMBean extends TemplateRelatorioProgramaMBean<TrabalhoConclusao>{

	private static final long serialVersionUID = 8527663625462656376L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioTrabalhoConclusao";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelTrabalhoConclusao";
	
	/** Representa uma lista de trabalhos de conclusão que vão ser usados no relatório */
	private List<TrabalhoConclusao> trabalhosConclusao;
	
	/** Representa um HashMap com os trabalhos de conclusão associado ao financiador 
	 * usados no relatótio */
	private HashMap<Long, List<TrabalhoConclusaoFinanciador>> mapFinanciadores;
	
	/** Indica o ano de referência para a geração do relatório */
	private Integer ano;
	
	/** Tipo de Relatório */
	private Integer tipoRelatorioXLS;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfTrabalhoConclusao geradorRelatorio;
	
	private static final Integer TIPO_RELATORIO_XLS_SIMPLES = 1;
	private static final Integer TIPO_RELATORIO_XLS_COM_BANCA_EXAMINADORA = 2;
	private static final Integer TIPO_RELATORIO_XLS_COM_FINANCIADORES = 3;
		
	/**
	 * Método responsável pela consulta referente ao programa associado a Intituição de Ensino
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
		long quantidade = getDao(TrabalhoConclusaoDao.class).findQuantitativoTrabalhoConclusao(ano, idPrograma, idIes);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if (TIPO_RELATORIO_XLS_SIMPLES == getTipoRelatorioXLS()) {
			result = geradorRelatorio.gerarRelatorioSimples(ano, idPrograma, idIes);
		} else if (TIPO_RELATORIO_XLS_COM_BANCA_EXAMINADORA == getTipoRelatorioXLS()) {
			result = geradorRelatorio.gerarRelatorioComBanca(ano, idPrograma, idIes);
		} else if (TIPO_RELATORIO_XLS_COM_FINANCIADORES == getTipoRelatorioXLS()) {
			result = geradorRelatorio.gerarRelatorioComFinanciador(ano, idPrograma, idIes);
		}
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}

	private String gerarRelatorioHTML(ProgramaInstituicaoEnsino programaIes, Integer ano) throws IOException, SQLException {
		this.ano = ano;
		
		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findProjetadoByProgramaIes(programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId() ,ano,0);
		
		if(ValidatorUtil.isEmpty(trabalhosConclusao)) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		mapFinanciadores = getDao(TrabalhoConclusaoFinanciadorDao.class).findByTrabalhosConclusao(trabalhosConclusao);
		return RELATORIO;
	}
	
	/**
	 * Método responsável por retornar o número de {@link TrabalhoConclusao} relacionados a um {@link Programa}
	 * 
	 * @param idPrograma
	 * @param ano
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public long getTotalConclusoes() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return getDao(TrabalhoConclusaoDao.class).findTotalProjetadoByProgramaIes(programaIes.getPrograma().getId(), ano);
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public HashMap<Long, List<TrabalhoConclusaoFinanciador>> getMapFinanciadores() {
		return mapFinanciadores;
	}

	public void setMapFinanciadores(
			HashMap<Long, List<TrabalhoConclusaoFinanciador>> mapFinanciadores) {
		this.mapFinanciadores = mapFinanciadores;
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
