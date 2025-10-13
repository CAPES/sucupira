package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorRelConfDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * MBean responsável pela geração do relatório de conferência dos Docentes.
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class RelatorioDocenteConferenciaMBean extends TemplateRelatorioProgramaMBean<Docente>{

	private static final long serialVersionUID = -7153471135519878511L;

	public static final String RELATORIO = "/coleta_online/relatorios/conferencia/relatorioDocente";
	private static final String DOWNLOAD_RELATORIO = "/coleta_online/relatorios/conferencia/downloadRelDocente";
	
	/** Representa uma lista de Docente  */
	private List<Docente> docentes;
	
	/** Representa um mapa de titulações de pessoa física */
	private Map<Long, TituloPessoaFisica> mapPessoaTitulo;
	
	/** Representa um mapa de pessoa física */
	private Map<Long, PessoaFisica> mapPessoaFisica;
	
	/** Representa um mapa de emails */
	private Map<Long, String> mapPessoaEmail;
	
	/** Representa um mapa de relacionamento Docente categoria */
	private Map<CategoriaDocente, Set<Docente>> mapaCategoriaDocente;
	
	/** Representa o gerador do relatório */
	@EJB
	private ProcessadorRelConfDocente geradorRelatorio;

	/**
	 * Limpa os dados da listagem
	 */
	private void reset(){
		docentes = null;
		mapaCategoriaDocente = null;
	}
	
	/**
	 * Método responsável pela realização de consulta
	 * @throws IOException 
	 * @throws InterruptedException 
	 * @throws NegocioException 
	 */
	@Override
	public String realizarConsulta(ProgramaInstituicaoEnsino programaIes, Integer ano, Long[] params, int tipoExibicaoRelatorio, boolean todosProReitor) throws DAOException, ConfiguracaoAmbienteException, IOException, NegocioException, InterruptedException {
		
		reset();
		
		this.programaIes = programaIes;
		
		if (TemplateRelatorioProgramaMBean.XLS == tipoExibicaoRelatorio)
			return gerarXls(programaIes, ano, todosProReitor);
		
		docentes = getDao(DocenteDao.class).findGeral(ano, programaIes.getPrograma().getId(), null, null, this.programaIes.getInstituicaoEnsino().getId(), null, null, true);
		
		if(docentes.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}

		getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(docentes, ano, true);
		preencherMapas(docentes, programaIes.getPrograma());
		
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
		long quantidade = getDao(DocenteDao.class).findTotalDocente(idPrograma, idIes, ano);
		
		if(quantidade == 0){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		result = geradorRelatorio.gerarRelatorio(ano, idPrograma, idIes);
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		return redirect(DOWNLOAD_RELATORIO);		
	}
	
	

	/**
	 * Preenche todos os mapas necessários para a visualização dos docentes
	 * @param docentes
	 */
	private void preencherMapas(List<Docente> docentes, Programa programa) {
		List<Long> idsPessoa = SucupiraUtil.getIdsObjetos(docentes, "pessoa.id");
		List<Long> idsRelacionamento = SucupiraUtil.getIdsObjetos(docentes, "relacionamentoPessoa.id");
		List<Pessoa> pessoas = SucupiraUtil.getPropertyValueFromList(docentes, "pessoa");
		
		mapPessoaTitulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoasPrograma(idsPessoa, null);
		mapPessoaFisica = getDao(PessoaDao.class).findPessoaFisicabyIds(idsPessoa);
		mapPessoaEmail = getDao(CorreioEletronicoDao.class).findByPessoa(idsPessoa);
		
		Map<Long, List<IdentificadorRegistrado>> mapIdentificadores = getDao(IdentificadorRegistradoDao.class).findIdentRegisByPessoa(pessoas);
		Map<Long, VinculoEmprego> mapVinculoDocente = getDao(VinculoEmpregoDao.class).findByRelacionamentosPrograma(idsRelacionamento, programa.getId());
		
		mapaCategoriaDocente = new HashMap<CategoriaDocente, Set<Docente>>();
		for(Docente docente : docentes){
			
			docente.getPessoa().setIdentificadoresRegistrados(mapIdentificadores.get(docente.getPessoa().getId()));
			docente.setVinculoAtual(mapVinculoDocente.get(docente.getRelacionamentoPessoa().getId()));
			
			for(DocenteRelacionamentoCategoria relCategoria : docente.getCategorias()){
				if(!mapaCategoriaDocente.containsKey(relCategoria.getCategoriaDocente())){
					mapaCategoriaDocente.put(relCategoria.getCategoriaDocente(), new LinkedHashSet<Docente>());
				}
				mapaCategoriaDocente.get(relCategoria.getCategoriaDocente()).add(docente);
			}
		}
	}
	
	public Map<Long, TituloPessoaFisica> getMapPessoaTitulo() {
		return mapPessoaTitulo;
	}

	public void setMapPessoaTitulo(Map<Long, TituloPessoaFisica> mapPessoaTitulo) {
		this.mapPessoaTitulo = mapPessoaTitulo;
	}

	public Map<Long, PessoaFisica> getMapPessoaFisica() {
		return mapPessoaFisica;
	}

	public void setMapPessoaFisica(Map<Long, PessoaFisica> mapPessoaFisica) {
		this.mapPessoaFisica = mapPessoaFisica;
	}

	public Map<Long, String> getMapPessoaEmail() {
		return mapPessoaEmail;
	}

	public void setMapPessoaEmail(Map<Long, String> mapPessoaEmail) {
		this.mapPessoaEmail = mapPessoaEmail;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public Map<CategoriaDocente, Set<Docente>> getMapaCategoriaDocente() {
		return mapaCategoriaDocente;
	}

	public void setMapaCategoriaDocente(
			Map<CategoriaDocente, Set<Docente>> mapaCategoriaDocente) {
		this.mapaCategoriaDocente = mapaCategoriaDocente;
	}

}
