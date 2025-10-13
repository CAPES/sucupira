package br.gov.capes.sucupira.pcn.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.helper.CorporativoConverter;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.jsf.CadastrarPessoa;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaDocente;

/**
 * MBean responsável pelas consultas gerais envolvendo proposta relacionado a Docente
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaDocentesMBean extends AbstractPropostaMBean{
	
	private final static String PROPOSTA_DOCENTES = "/public/proposta/propostaDocentes";
	
	/** Responsável por realizar as validações de regra de negócio referente a proposta 
	 * de Docente */
	@EJB
	private ProcessadorPropostaDocente processador;
	
	/** Responsável pelo cadastro de pessoa */
	@Inject
	private CadastrarPessoa componente;
	
	/** Indica o docente a ser associado à proposta */
	private PropostaDocente docente;
	
	/** Indica a pessoa a ser associada à proposta */
	private PessoaFisica pessoa;
	
	private Integer index;
	
	/** Indica se é uma operação de alteração de um docente associado à proposta */
	private boolean alterarDocente;
	
	/** Indica o ano de titulação do Docente */
	private Integer anoTitulacao;
	
	/** Indica se o combobox categoria do docente sera habilitado */
	private boolean desabilitaComboCategoria ;

	/**
	 * Construtor padrão
	 */
	public PropostaDocentesMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		docente = new PropostaDocente();
		docente.inicializaDados();
		inicializaPessoa();
	}
	
	/**
	 * Responsável por inicializar os dados da pessoa
	 */
	private void inicializaPessoa(){
		pessoa = new PessoaFisica();
		pessoa.setIdentificadorRegistrado(new IdentificadorRegistrado());
		pessoa.setAbreviatura(new NomeAbnt());
		pessoa.setCorreioEletronico(new CorreioEletronico());
		
		pessoa.setPais(new Pais());
		pessoa.getPais().setId(Pais.PAIS_BRASIL);
		
		pessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		
		pessoa.setTituloPessoaFisica(new TituloPessoaFisica());
		pessoa.getTituloPessoaFisica().setAreaConhecimento(new AreaConhecimento());
		pessoa.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
		pessoa.getTituloPessoaFisica().getInstituicaoEnsino().setPais(new Pais());
		pessoa.getTituloPessoaFisica().setGrauAcademico(new GrauAcademico());
		
		pessoa.setNomesAbreviados(new ArrayList<NomeAbnt>());
		pessoa.setNomesAbreviadosRemovidos(new ArrayList<NomeAbnt>());
	}

	@Override
	public String iniciar() throws ArqException{
		reset();
		
		if(!isAtivo()){
			setAtivo(true);
			
			if(ValidatorUtil.isEmpty(proposta.getDocentes()))
				proposta.setDocentes(new ArrayList<PropostaDocente>());
		}
		componente.reset();
		componente.setBuscarCorporativo(false);
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(PROPOSTA_DOCENTES);
		
		carregarDadosListagem();
		alterarDocente = false;
		desabilitaComboCategoria = false;
		anoTitulacao = null;	
		
		return redirect(PROPOSTA_DOCENTES);
	}
	
	/**
	 * Valida os dados obrigatórios do docente
	 * 
	 * @return
	 */
	private boolean validaDocente(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado(), "Tipo de Documento", erros);
		ValidatorUtil.validateRequired(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), "Número do Documento", erros);
		ValidatorUtil.validateRequired(pessoa.getNmPessoa(), "Nome", erros);
		ValidatorUtil.validateRequired(pessoa.getDtNascimento(), "Data de Nascimento", erros);
		if(!ValidatorUtil.isEmpty(pessoa.getDtNascimento()))
			ValidatorUtil.validaDataMaiorDataAtual(pessoa.getDtNascimento(), "Data de Nascimento", erros);
		
		ValidatorUtil.validateRequired(pessoa.getTpGenero(), "Sexo", erros);
		ValidatorUtil.validateRequired(pessoa.getPais(), "Nacionalidade", erros);
		ValidatorUtil.validateRequired(pessoa.getCorreioEletronico().getDsCorreioEletronico(), "E-mail Institucional", erros);
		if(!ValidatorUtil.isEmpty(pessoa.getCorreioEletronico().getDsCorreioEletronico()))
			ValidatorUtil.validateEmail(pessoa.getCorreioEletronico().getDsCorreioEletronico(), erros);
		
		ValidatorUtil.validateRequired(pessoa.getNomesAbreviados(), "Abreviaturas", erros);
		
		ValidatorUtil.validateRequired(pessoa.getTituloPessoaFisica().getGrauAcademico(), "Nível", erros);
		ValidatorUtil.validateRequired(pessoa.getTituloPessoaFisica().getInstituicaoEnsino(), "Instituição da Titulação", erros);
		
		if(ValidatorUtil.validateRequired(anoTitulacao, "Ano da Titulação", erros)){
			if(Integer.toString(anoTitulacao).length() != 4){
				erros.addErro("Ano da Titulação: Não é um valor válido.");
			}else if(anoTitulacao > CalendarUtil.getAnoAtual()){
				erros.addErro("Ano da Titulação: Deve ser menor ou igual ao ano atual.");
			}
			Date anoTitulo = CalendarUtil.criarData(1,1,anoTitulacao);
			if(!ValidatorUtil.isEmpty(pessoa.getDtNascimento()) && CalendarUtil.isAfterAno(pessoa.getDtNascimento(), anoTitulo))
				erros.addErro("O ano da Titulação não pode ser menor que o ano de nascimento.");
		} else {
			erros.addErro("O docente não possui Ano de Titulação");
		}
		

		
		ValidatorUtil.validateRequired(docente.getCategoria(), "Categoria", erros);
		ValidatorUtil.validateRequired(docente.getHorasDedicacaoIes(), "Horas de dedicação semanal na instituição", erros);
		ValidatorUtil.validateRequired(docente.getHorasDedicacaoPrograma(), "Horas de dedicação semanal no programa", erros);
		
		ValidatorUtil.validateRequired(docente.getPessoaJuridica(), "Instituição", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}
		
		recuperaDadosPessoaisDocentes();
		
		for(PropostaDocente d : proposta.getDocentes()){
			
			if (d != null && d.getPessoa() != null && d.getPessoa().getIdentificador() != null &&
				    d.getPessoa().getIdentificador().getTipo() != null && d.getPessoa().getIdentificador().getNumero() != null &&
				    pessoa != null && pessoa.getIdentificadorRegistrado() != null && pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado() != null &&
				    pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado() != null) {
			
			if(d.getPessoa().getIdentificador().getTipo().equals(pessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado())
				&& d.getPessoa().getIdentificador().getNumero().equals(pessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
				if(!alterarDocente){
					erros.addErro("Este docente já foi adicionado.");
					addMensagens(erros);
					return false;
				}else{
					proposta.getDocentes().set(index, docente);
					return true;
				}
			}
			}
		}
		
		return true;
	}
	
	/**
	 * Responsável por adicionar um docente à proposta
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String adicionarDocente() throws Exception{
		if(!validaDocente())
			return null;
		
		for(NomeAbnt a : pessoa.getNomesAbreviados())
			a.setInPrincipal(a.isNomeAbntPrincipal() ? 'S' : 'N');
		
		docente.setPropostaPrograma(proposta);
		docente.setCategoria(getGenericDao().findByPrimaryKey(docente.getCategoria()));
		docente.setPessoa(CorporativoConverter.parsePessoaFisicaPreDocente(pessoa));
		docente.getPessoa().getTituloPessoaFisica().setDataFimTitulo(CalendarUtil.criarData(1, 1, anoTitulacao));

		String mensagem = null;
		
		if(docente.getId()>0)
			mensagem =  MensagensArquitetura.ALTERADO_COM_SUCESSO;
		else
			mensagem =  MensagensArquitetura.CADASTRADO_COM_SUCESSO;
		
		processador.cadastrarDocente(docente);
		addMensagemInformacao(mensagem, "Docente");
		
		alterarDocente = false;
		desabilitaComboCategoria = false;
		
		docente = new PropostaDocente();
		docente.inicializaDados();
		inicializaPessoa();
		anoTitulacao = null;
		
		componente.reset();
		
		carregarDadosListagem();
		
		return redirect(PROPOSTA_DOCENTES);
	}
	
	/**
	 * Método que realiza o carregamento dos dados pessoais dos docentes
	 */
	private void recuperaDadosPessoaisDocentes(){
		if(!ValidatorUtil.isEmpty(proposta.getDocentes())){
			Collection<Long> idsPessoa = new ArrayList<Long>();

			for(PropostaDocente d : proposta.getDocentes())
				idsPessoa.add(d.getPessoa().getId());

			Map<Long, IdentificadorRegistradoPre> identificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);
			Map<Long, List<NomeAbntPre>> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoas(idsPessoa);

			for(PropostaDocente d : proposta.getDocentes()){
				d.getPessoa().setIdentificador(identificadores.get(d.getPessoa().getId()));
				d.getPessoa().setNomesAbreviados(abreviaturas.get(d.getPessoa().getId()));
			}
		}
	}
	
	@Override
	public void carregarDadosListagem(){
		/* Carrega os dados dos docentes. */
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId(), getPaginacao()));
		recuperaDadosPessoaisDocentes();
	}
	
	
	/**
	 * Responsável por atualizar um docente já adicionado
	 * 
	 * @param d
	 * @throws Exception 
	 */
	public String atualizarDocente(PropostaDocente d) throws Exception{
		alterarDocente = true;
		desabilitaComboCategoria = true;
		index = getParameterInt("index_docente");
		inicializaPessoa();
		anoTitulacao = null;
		
		docente = CloneUtil.cloneCloneable(d);
		pessoa = CorporativoConverter.parsePessoaFisica(docente.getPessoa());
		
		if(!isEmpty(docente.getPessoa().getNome())){
			
			CorreioEletronicoPre emailPre = getDao(CorreioEletronicoPreDao.class).findCorreioEletronicoByPessoa(docente.getPessoa().getId());
			if(!ValidatorUtil.isEmpty(emailPre))
				pessoa.setCorreioEletronico(CorporativoConverter.parseCorreioEletronico(emailPre));
			
			TituloPessoaFisicaPre tituloPre = getDao(TituloPessoaFisicaPreDao.class).findTituloMaisRecenteByPessoa(docente.getPessoa().getId());
			if(!ValidatorUtil.isEmpty(tituloPre)){
				pessoa.setTituloPessoaFisica(CorporativoConverter.parseTituloPessoaFisica(tituloPre));
				anoTitulacao = CalendarUtil.getAno(pessoa.getTituloPessoaFisica().getDataFimTitulo());
			}
			
			pessoa.setAbreviatura(new NomeAbnt());
			componente.setIdentificador(pessoa.getIdentificadorRegistrado());
			
			componente.atualizaDados(pessoa);
		}else{
			componente.preencherPessoa(pessoa);
		}
		
		for(PropostaInstituicaoEnsino ies: proposta.getInstituicoes()){
			if(ies.getInstituicao().getId() == docente.getPessoaJuridica().getId())
				docente.setPertenceIesVinculadaProposta(true);
		}
		
		return null;
	}
	
	/**
	 * Responsável por remover um docente já adicionado
	 * 
	 * @param d
	 * @throws DAOException 
	 */
	public String removerDocente(PropostaDocente d) throws DAOException{
		
		try{
			processador.removerDocente(d);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Docente");
		}catch(NegocioException ne){
			addMensagemErro(ne.getMessage());
			return redirect(PROPOSTA_DOCENTES);
		}
		
		alterarDocente = false;
		desabilitaComboCategoria = false;
		cancelarAtualizarDocente();
		carregarDadosListagem();
		return redirect(PROPOSTA_DOCENTES);
	}
	
	/**
	 * Responsável por cancelar a atualização de um docente já adicionado
	 * 
	 * @throws DAOException 
	 */
	public void cancelarAtualizarDocente() throws DAOException{
		alterarDocente = false;
		desabilitaComboCategoria = false;
		
		docente = new PropostaDocente();
		docente.inicializaDados();
		inicializaPessoa();
		anoTitulacao = null;
		
		componente.reset();
	}
	
	@Override
	public ListaMensagens validate() throws ArqException{
		erros = new ListaMensagens();
		
		if(getGenericDao().countByField(PropostaDocente.class, "propostaPrograma.id", proposta.getId()) == 0){
			erros.addErro("É necessário informar pelo menos um docente.");
		} else {
			List<PropostaDocente> docentes = getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId());
			
			List<Long> idsDocentes = SucupiraUtil.getIdsObjetos(docentes, "pessoa.id"); 
			
			Map<Long, TituloPessoaFisicaPre> mapaTitulacao = getDao(TituloPessoaFisicaPreDao.class).findMapaTituloMaisRecenteByPessoa(idsDocentes);
			
			for(PropostaDocente pd : docentes){
				if(mapaTitulacao.containsKey(pd.getPessoa().getId())){
					TituloPessoaFisicaPre titulo = mapaTitulacao.get(pd.getPessoa().getId());
					int pdAnoTitulacao = CalendarUtil.getAno(titulo.getDataFimTitulo());
					
					if(Integer.toString(pdAnoTitulacao).length() != 4){
						erros.addErro("Ano da Titulação: Não é um valor válido.");
					} if(pdAnoTitulacao > CalendarUtil.getAnoAtual()){
						erros.addErro("Ano da Titulação: Deve ser menor ou igual ao ano atual.");
					} if(titulo.getDataFimTitulo().before(pd.getPessoa().getDtNascimento()))
						erros.addErro("Data de Início da Titulação não pode ser menor que a data de nascimento.");
				} else {
					erros.addErro("O Docente " + pd.getPessoa().getNome() + " não possui titulação, favor verificar.");
				}
			}
		}

		return erros;
	}
	
	@Override
	public String cadastrar() throws ArqException{
		try {
			processador.cadastrar(proposta);
			
			alterarDocente = false;
			desabilitaComboCategoria = false;
			reset();
			componente.reset();
			
			return redirect(PROPOSTA_DOCENTES);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por visualizar um docente associado à proposta
	 */
	public void visualizar(PropostaDocente propostaDocente){
		docente = propostaDocente;
		
		CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(pessoa.getId());
		if(!ValidatorUtil.isEmpty(email))
			pessoa.setCorreioEletronico(email);
		
		List<NomeAbnt> abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(pessoa.getId());
		if(!ValidatorUtil.isEmpty(abreviaturas))
			pessoa.setNomesAbreviados(abreviaturas);
		
		TituloPessoaFisica titulo = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(pessoa.getId());
		if(!ValidatorUtil.isEmpty(titulo))
			pessoa.setTituloPessoaFisica(titulo);
	}
	
	/**
	 * Responsável por inicializar a instituição do título ao selecionar o país deste
	 * 
	 * @param e
	 */
	public void selecionaPaisTitulacao(AjaxBehaviorEvent e){
		Pais paisSelecionado = pessoa.getTituloPessoaFisica().getInstituicaoEnsino().getPais();
		
		pessoa.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
		
		if(isEmpty(paisSelecionado)){
			pessoa.getTituloPessoaFisica().getInstituicaoEnsino().setPais(new Pais());
		}else{
			pessoa.getTituloPessoaFisica().getInstituicaoEnsino().setPais(paisSelecionado);
		}
	}
	
	/**
	 * Responsável por carregar os dados da instituição de ensino selecionada
	 * 
	 * @param a
	 * @throws DAOException 
	 */
	public void selecionaIes(AjaxBehaviorEvent e) throws DAOException{
		
	}
	
	public boolean isExisteTitulo(){
		return pessoa != null && pessoa.getTituloPessoaFisica() != null 
			&& !ValidatorUtil.isEmpty(pessoa.getTituloPessoaFisica().getGrauAcademico());
	}
	
	/**
	 * Responsável por recuperar as instituições vinculadas à proposta
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getInstituicoes() throws Exception{
		return toSelectItens(proposta.getInstituicoes(), "instituicao.id", "instituicao.nomeSigla");
	}
	
	/**
	 * Responsável por recuperar as categorias de Permanente e Colaborador
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getCategorias() throws Exception{
		long[] idsCategoria = {CategoriaDocente.PERMANENTE, CategoriaDocente.COLABORADOR};
		return toSelectItens(getDao(CategoriaDocenteDao.class).findByIds(idsCategoria), "id", "denominacao");
	}
	
	@Override
	public String getTitulo(){
		return "Corpo Docente";
	}
	
	/**
	 * Método responsável em recurperar a descrição do botão de adição
	 * 
	 * @return
	 */
	public String getDescricaoBotaoAdd() {
		if(alterarDocente)
			return "Atualizar Docente";
		else
			return "Inserir Docente";
	}

	/**
	 * Método que indica a alteração de Docente
	 * 
	 * @return
	 */
	public boolean isAlterarPessoa(){
		return isAlterarDocente();
	}
	
	public PropostaDocente getDocente() {
		return docente;
	}

	public void setDocente(PropostaDocente docente) {
		this.docente = docente;
	}

	public boolean isAlterarDocente() {
		return alterarDocente;
	}

	public void setAlterarDocente(boolean alterarDocente) {
		this.alterarDocente = alterarDocente;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public Integer getAnoTitulacao() {
		return anoTitulacao;
	}

	public void setAnoTitulacao(Integer anoTitulacao) {
		this.anoTitulacao = anoTitulacao;
	}
	
	public boolean isDesabilitaComboCategoria() {
		return desabilitaComboCategoria;
	}

	public void setDesabilitaComboCategoria(boolean desabilitaComboCategoria) {
		this.desabilitaComboCategoria = desabilitaComboCategoria;
	}

}
