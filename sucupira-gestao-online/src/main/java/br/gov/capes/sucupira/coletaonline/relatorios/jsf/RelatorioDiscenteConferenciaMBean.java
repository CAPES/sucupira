package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.IPessoaCategoriaMembro;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfDiscente;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Discentes
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioDiscenteConferenciaMBean")
@SessionScoped
public class RelatorioDiscenteConferenciaMBean extends TemplateRelatorioProgramaMBean<Discente>{
	
	private static final long serialVersionUID = -8616606660666595950L;

	private static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioDiscente";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelDiscente";
	
	/** Lista de discentes de vai iterar no relatório */
	private List<Discente> discentes;
	
	/** Mapa com os ids dos discentes e seus projetos de pesquisa */
	private Map<IPessoaCategoriaMembro, Set<ProjetoPesquisa>> projetosPesquisa;
	
	/** Mapa com os ids dos discentes e suas produções intelectuais */
	private Map<Discente, Set<Producao>> producoes;
	
	/** Responsável pela consulta de Discentes */
	@Inject
	private DiscenteDao dao;
	
	/** Indica se o programa é em associação. */
	private boolean emAssociacao;
	
	/** Tipo de Relatório */
	private Integer tipoRelatorioXLS;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfDiscente geradorRelatorio;
	
	private static final Integer TIPO_RELATORIO_XLS_SEM_ORIENTADORES = 1;
	private static final Integer TIPO_RELATORIO_XLS_COM_ORIENTADORES = 2;
	
	/**
	 * Método responsável pela consulta referente ao programa associado a Instituição de Ensino
	 * @throws IOException 
	 * @throws InterruptedException 
	 * @throws NegocioException 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, NegocioException, InterruptedException {
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio)
			return gerarXls(programaIes, ano, todosProReitor);
		
		discentes = dao.consultaConferencia(programaIes.getPrograma().getId(), programaIes.getInstituicaoEnsino().getId(), ano);

		if(ValidatorUtil.isEmpty(discentes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findGeralByMembros(ano, programaIes.getPrograma().getId(), 0, discentes);
		
		producoes = getDao(ProducaoDao.class).findProducoesByDiscente(discentes, programaIes.getPrograma().getId(), ano);
		
		preencherColecoes();

		return RELATORIO;
		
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
		long quantidade = getDao(DiscenteDao.class).findQuantitativoDiscente(ano, idIes, idPrograma);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if (TIPO_RELATORIO_XLS_SEM_ORIENTADORES == tipoRelatorioXLS)
			result = geradorRelatorio.gerarRelatorioSemOrientadores(ano, idPrograma, idIes);
		else if (TIPO_RELATORIO_XLS_COM_ORIENTADORES == tipoRelatorioXLS)
			result = geradorRelatorio.gerarRelatorioComOrientadores(ano, idPrograma, idIes);
	
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
		
	}
	
	/**
	 * Preenche as coleções que não são carregadas na consulta principal
	 */
	private void preencherColecoes() {
		Map<Long, List<IdentificadorRegistrado>> identificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(getPessoas());
		for(Discente d: discentes){
			d.getPessoa().setIdentificadoresRegistrados(identificadores.get(d.getPessoa().getId()));
		}
	}

	private Collection<Pessoa> getPessoas() {
		Collection<Pessoa> retorno = new ArrayList<Pessoa>();
		
		for(Discente d: discentes){
			retorno.add(d.getPessoa());
		}
		return retorno;
	}

	public List<Discente> getDiscentes() {
		return discentes;
	}

	public void setDiscentes(List<Discente> discentes) {
		this.discentes = discentes;
	}

	public Map<IPessoaCategoriaMembro, Set<ProjetoPesquisa>> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(Map<IPessoaCategoriaMembro, Set<ProjetoPesquisa>> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public Map<Discente, Set<Producao>> getProducoes() {
		return producoes;
	}

	public void setProducoes(Map<Discente, Set<Producao>> producoes) {
		this.producoes = producoes;
	}

	public boolean isEmAssociacao() {
		return emAssociacao;
	}

	public void setEmAssociacao(boolean emAssociacao) {
		this.emAssociacao = emAssociacao;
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