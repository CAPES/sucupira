package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfProducaoIntelectual;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência das Produções Intelectual.
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioProducaoIntelectualConferenciaMBean")
@SessionScoped
public class RelatorioProducaoIntelectualConferenciaMBean extends TemplateRelatorioProgramaMBean<Producao>{

	private static final long serialVersionUID = -3420756289001633012L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioProducaoIntelectual";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelProducaoXls";
	
	/** Representa uma lista de produções intelectuais */
	private List<Producao> producoes;
	
	/** Representa uma lista de produções relevantes */
	private List<ProducaoRelevante> producoesRelevantes;
	
	/** Armazena os valores de cada produção */
	private HashMap<Long, List<ValorItemFormularioProducao>> mapProducaoValores;
	
	/** Indica o total de Produções Intelectuais existentes no programa */
	private int totalProducao;
	
	/** Armazena as referências em trabalho de conclusão as produções */
	private Map<Long, List<TrabalhoConclusao>> mapProducaoRefTrabConclusao;
	
	/** Tipo de Relatório */
	private Integer tipoRelatorioXLS;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfProducaoIntelectual geradorRelatorio;
	
	private static final Integer TIPO_RELATORIO_XLS_SIMPLES = 1;
	private static final Integer TIPO_RELATORIO_XLS_COM_AUTORES = 2;
	private static final Integer TIPO_RELATORIO_XLS_COM_DETALHES = 3;
	
	/**
	 * Método responsável pela realização de relatório
	 * @throws InterruptedException 
	 * @throws NegocioException 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] ids, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException, NegocioException, InterruptedException {
		this.programaIes = programaIes;
		
		Long idTipoProducao = null;
		Long idSubTipoProducao = null;
		
		if(!ValidatorUtil.isEmpty(ids)){
			idTipoProducao = ids[0];
			idSubTipoProducao = ids[1];
		}
		
		if (TemplateRelatorioProgramaMBean.HTML == tipoExibicaoRelatorio) {
			return gerarRelatorioHTML(programaIes, ano, ids);
		} else if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio) {
			return gerarXls(programaIes, ano, idTipoProducao, idSubTipoProducao, todosProReitor);
		}
		
		return null;
	}
	
	private String gerarXls(ProgramaInstituicaoEnsino programaIes, Integer ano, Long idTipoProducao, Long idSubTipoProducao, boolean todosProReitor) throws IOException, NegocioException, InterruptedException {

		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
				
		arquivo = null;
		erro = false;
		
		long idIes = programaIes.getInstituicaoEnsino().getId();
		long idPrograma = todosProReitor && isModuloProReitor() ? 0 : programaIes.getPrograma().getId();		
		long quantidade = getDao(ProducaoDao.class).findTotalProducoes(idPrograma, idIes, ano, idTipoProducao, idSubTipoProducao);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if (TIPO_RELATORIO_XLS_SIMPLES == getTipoRelatorioXLS())
			result = geradorRelatorio.gerarRelatorioSimples(ano, idPrograma, idIes, idTipoProducao, idSubTipoProducao);
		else if (TIPO_RELATORIO_XLS_COM_AUTORES == getTipoRelatorioXLS()) 
			result = geradorRelatorio.gerarRelatorioComAutores(ano, idPrograma, idIes, idTipoProducao, idSubTipoProducao);
		else if (TIPO_RELATORIO_XLS_COM_DETALHES == getTipoRelatorioXLS())
			result = geradorRelatorio.gerarRelatorioComDetalhes(ano, idPrograma, idIes, idTipoProducao, idSubTipoProducao);
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}
	
	private String gerarRelatorioHTML(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] ids) {
		producoes = getDao(ProducaoDao.class).findProjetadoByProgramaIes(programaIes.getPrograma().getId(), this.programaIes.getInstituicaoEnsino().getId(), ano,0, ids);
		
		if(ValidatorUtil.isEmpty(producoes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		totalProducao = producoes.size();
		producoesRelevantes = getDao(ProducaoRelevanteDao.class).findByProducoes(producoes);
		mapProducaoValores = getDao(ProducaoDao.class).findValoresItensByProducoes(producoes);
		mapProducaoRefTrabConclusao = getDao(TrabalhoConclusaoProducaoDao.class).findTrabalhoConclusaoAssociadoProducaoByProducao(SucupiraUtil.getIdsObjetos(producoes));
		
		return RELATORIO;
	}

	public void realizarConsultaAssinc(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] ids) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException {
		this.programaIes = programaIes;
		
		producoes = getDao(ProducaoDao.class).findProjetadoByProgramaIes(programaIes.getPrograma().getId(), 0, ano,0, ids);
		
		totalProducao = producoes.size();
		
		if(!ValidatorUtil.isEmpty(producoes)){
			totalProducao = producoes.size();
			producoesRelevantes = getDao(ProducaoRelevanteDao.class).findByProducoes(producoes);
			mapProducaoValores = new HashMap<Long, List<ValorItemFormularioProducao>>();
			mapProducaoRefTrabConclusao = getDao(TrabalhoConclusaoProducaoDao.class).findTrabalhoConclusaoAssociadoProducaoByProducao(SucupiraUtil.getIdsObjetos(producoes));
		}
	}
	
	public int getTotalProducao() {
		return totalProducao;
	}

	public void setTotalProducao(int totalProducao) {
		this.totalProducao = totalProducao;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<ProducaoRelevante> getProducoesRelevantes() {
		return producoesRelevantes;
	}

	public void setProducoesRelevantes(List<ProducaoRelevante> producoesRelevantes) {
		this.producoesRelevantes = producoesRelevantes;
	}

	public HashMap<Long, List<ValorItemFormularioProducao>> getMapProducaoValores() {
		return mapProducaoValores;
	}

	public void setMapProducaoValores(HashMap<Long, List<ValorItemFormularioProducao>> mapProducaoValores) {
		this.mapProducaoValores = mapProducaoValores;
	}

	public Map<Long, List<TrabalhoConclusao>> getMapProducaoRefTrabConclusao() {
		return mapProducaoRefTrabConclusao;
	}

	public void setMapProducaoRefTrabConclusao(
			Map<Long, List<TrabalhoConclusao>> mapProducaoRefTrabConclusao) {
		this.mapProducaoRefTrabConclusao = mapProducaoRefTrabConclusao;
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
