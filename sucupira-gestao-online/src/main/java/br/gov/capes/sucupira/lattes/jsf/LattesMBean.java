package br.gov.capes.sucupira.lattes.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.jsf.CategoriaDocenteMBean;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.lattes.dao.CurriculoDao;
import br.gov.capes.sucupira.lattes.dominio.CurriculoErroAtualizacao;
import br.gov.capes.sucupira.lattes.dominio.CurriculoLattes;
import br.gov.capes.sucupira.lattes.dominio.ParametrosLattes;
import br.gov.capes.sucupira.lattes.negocio.PacoteAtualizacaoLattes;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorCurriculoErroAtualizacao;
import br.gov.capes.sucupira.lattes.negocio.ProcessadorSincronizacaoCurriculoLattes;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class LattesMBean extends ProgramaIesMBean<Docente>{
	
	private static final String TRANSACAO = "portais.coordPrograma.importarCurriculoLattes";
	
	public final static String LISTAGEM = "/lattes/listaDocentes";
	
	@EJB
	private ProcessadorSincronizacaoCurriculoLattes processadorCurriculoLattes;
	
	@EJB
	private ProcessadorCurriculoErroAtualizacao processadorCurriculoErroAtualizacao;
	
	private boolean checkNomeDocente;

	private boolean checkCategoria;
	
	private String nomeDocente;
	
	private CategoriaDocente categoria;
	
	private String nomeDocenteConsulta;
	
	private long idCategoriaConsulta;
	
	private List<Docente> docentes;

    private LinkedHashMap<Long, List<Docente>> mapDocentes;

    /** Indica se o programa está em rede */
    private boolean programaEmRede;
	
	private HashMap<Long, String> curriculosDocentes;
	
	private Integer anoParaImportacao;
	
	private Docente docenteSelecionado;
	
	/**
	 * Construtor padrão.
	 */
	public LattesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new Docente();

        programaEmRede = false;
		checkNomeDocente = false;
		checkCategoria = false;
		
		nomeDocente = new String();
		categoria = new CategoriaDocente();
		
		docentes = new ArrayList<Docente>();
		curriculosDocentes = new HashMap<Long, String>();
		
		resetModalDocente();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	private void resetModalDocente(){
		anoParaImportacao = null;
		docenteSelecionado = new Docente();
	}
	
	public String iniciar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao(TRANSACAO);
		reset();
        programaEmRede = getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),null, null).size() > 1;
		
		if(getProgramaAtual().getId() == 0){
			addMensagemAviso("Favor selecionar um programa.");
			return "";
		}
		
		consultar();
		
		return redirect(LISTAGEM);
	}
	
	public String atualizarCurriculo() {
		checkTransacao(TRANSACAO);
		
		long idPessoa = getParameterLong("id_pessoa");
		PessoaFisica pessoa = new PessoaFisica(idPessoa);
		
		PacoteAtualizacaoLattes pacote = new PacoteAtualizacaoLattes();
		pacote.setUsuario(getUsuarioLogado());
		pacote.setEmailErro(ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO));
		
		try {
			processadorCurriculoLattes.atualizarCurriculo(pessoa, pacote, true);
			processadorCurriculoErroAtualizacao.remover(pessoa);
			
			CurriculoLattes curriculo = getDao(CurriculoDao.class).findCurriculoCompletoByPessoa(idPessoa);
			curriculosDocentes.put(pessoa.getId(), CalendarUtil.formatDate(curriculo.getDataUltimaAtualizacaoCurriculo()));
			
		} catch (Exception e) {
			processadorCurriculoErroAtualizacao.cadastrar(pessoa, getUsuarioLogado().getLogin(), CurriculoErroAtualizacao.ATUALIZACAO_INDIVIDUAL);
			
			if (e.getMessage().equals(CurriculoErroAtualizacao.IDENTIFICADOR_INCORRETO) || e.getMessage().equals(CurriculoErroAtualizacao.SEM_IDENTIFICADOR))
				addMensagemErro("O Identificador lattes do docente não foi encontrado. Caso o docente possua Currículo Lattes, solicitamos o envio do número identificador para o e-mail sucupira.coleta@capes.gov.br.");
			else
				addMensagemErro("Ocorreu um erro ao tentar atualizar o currículo. Por favor, tente novamente.");
			
			e.printStackTrace();
			return null;
		}
		
		addMensagemInformacao("Currículo atualizado com sucesso.");
		return null;
	}
	
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validarFiltros())
			return "";
		
		nomeDocenteConsulta = "";
		idCategoriaConsulta =  0;
		
		if(checkNomeDocente)
			nomeDocenteConsulta = nomeDocente;
		
		if(checkCategoria)
			idCategoriaConsulta = categoria.getId();
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(isEmpty(docentes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Valida os filtros para consulta dos docentes
	 * 
	 * @return
	 */
	private boolean validarFiltros() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNomeDocente)
			ValidatorUtil.validateRequiredFiltroBusca(nomeDocente, "Docente", lista);
		
		if(checkCategoria)
			ValidatorUtil.validateRequiredFiltroBusca(categoria, "Categoria", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Realiza a consulta dos docentes
	 */
	@Override
	public void carregarDadosListagem() throws DAOException{
		Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);
        mapDocentes = new LinkedHashMap<Long, List<Docente>>();
		
		long idIes = 0;		
		if(getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes)
			idIes = getProgramaIesAtual().getInstituicaoEnsino().getId();

		docentes = getDao(DocenteDao.class).findGeral(CalendarUtil.getAnoAtual(), getProgramaAtual().getId(), nomeDocenteConsulta, idCategoriaConsulta > 0 ? Arrays.asList(idCategoriaConsulta) : null, idIes, null, getPaginacao(), false);

		
		if(ValidatorUtil.isNotEmpty(docentes)){
			getDao(DocenteRelacionamentoCategoriaDao.class).fillCategorias(docentes, CalendarUtil.getAnoAtual(), false);
			recuperaDatasAtualizacaoCurriculos();
		}

        for(Docente d : docentes){
            if(!mapDocentes.containsKey(d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()))
                mapDocentes.put(d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId(), new ArrayList<Docente>());

            mapDocentes.get(d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getId()).add(d);
        }


	}
	
	private void recuperaDatasAtualizacaoCurriculos(){
		if(ValidatorUtil.isNotEmpty(docentes)){
			List<Long> idsPessoa = new ArrayList<Long>();
			for(Docente d : docentes)
				if(!curriculosDocentes.containsKey(d.getPessoa().getId()))
					idsPessoa.add(d.getPessoa().getId());
			
			HashMap<Long, String> mapaCurriculosDocentes = getDao(CurriculoDao.class).findDataUltimaAtualizacaoCurriculoLattesByDocentes(idsPessoa);
			
			for(Docente d : docentes)
				if(!curriculosDocentes.containsKey(d.getPessoa().getId()))
					curriculosDocentes.put(d.getPessoa().getId(), mapaCurriculosDocentes.get(d.getPessoa().getId()));
		}
	}
	
	public String getDataUltimaAtualizacaoCurriculoLattes(long idPessoa){
		if(ValidatorUtil.isEmpty(curriculosDocentes))
			return "";
		
		if(curriculosDocentes.containsKey(idPessoa))
			return curriculosDocentes.get(idPessoa);
		else
			return "";
	}
	
	public String selecionaDocenteModal(Docente docente) throws DAOException {
		resetModalDocente();
		docenteSelecionado = docente;
		return null;
	}
	
	public String preImportar() throws Exception{
		if(ValidatorUtil.isEmpty(anoParaImportacao)){
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ano Referência para Importação");
			return redirect(LISTAGEM);
		}
		
		if(anoParaImportacao < ParametrosLattes.ANO_REFERENCIA_IMPORTACAO){
			addMensagemErro("Ano Referência para Importação: Disponível a partir de " + ParametrosLattes.ANO_REFERENCIA_IMPORTACAO + ".");
			return redirect(LISTAGEM);
		}
		
		if(anoParaImportacao > CalendarUtil.getAnoAtual()){
			addMensagemErro("Ano Referência para Importação: Deve ser anterior ou igual ao ano atual.");
			return redirect(LISTAGEM);
		}
		
		return getMBean(ImportacaoLattesMBean.class).iniciar(anoParaImportacao, docenteSelecionado);
	}
	
	public List<SelectItem> getCategorias() throws Exception{
		return getMBean(CategoriaDocenteMBean.class).getComboCategoriaDocenteAtivo();
	}

	public boolean isCheckNomeDocente() {
		return checkNomeDocente;
	}

	public void setCheckNomeDocente(boolean checkNomeDocente) {
		this.checkNomeDocente = checkNomeDocente;
	}

	public boolean isCheckCategoria() {
		return checkCategoria;
	}

	public void setCheckCategoria(boolean checkCategoria) {
		this.checkCategoria = checkCategoria;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public CategoriaDocente getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaDocente categoria) {
		this.categoria = categoria;
	}

	public List<Docente> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<Docente> docentes) {
		this.docentes = docentes;
	}

	public Integer getAnoParaImportacao() {
		return anoParaImportacao;
	}

	public void setAnoParaImportacao(Integer anoParaImportacao) {
		this.anoParaImportacao = anoParaImportacao;
	}

	public Docente getDocenteSelecionado() {
		return docenteSelecionado;
	}

	public void setDocenteSelecionado(Docente docenteSelecionado) {
		this.docenteSelecionado = docenteSelecionado;
	}

    public LinkedHashMap<Long, List<Docente>> getMapDocentes() {return mapDocentes;}

    public void setMapDocentes(LinkedHashMap<Long, List<Docente>> mapDocentes) {this.mapDocentes = mapDocentes;}

    public boolean isProgramaEmRede() {   return programaEmRede;  }

    public void setProgramaEmRede(boolean programaEmRede) {     this.programaEmRede = programaEmRede;  }
}