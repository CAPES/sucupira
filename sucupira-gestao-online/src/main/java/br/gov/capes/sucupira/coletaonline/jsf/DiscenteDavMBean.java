package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;
import static br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoDocumento.EXTENSAO_VALIDAS;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteCadastroDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscenteDav;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Responsável por realizar as operações que envolve discentes na DAV
 * 
 * @author Jusabe Samuel
 *
 */
@Named("discenteDavMBean")
@SessionScoped
public class DiscenteDavMBean extends AbstractCadastroPessoaMBean<Discente> implements ComponenteFileUploadListener, ComponenteCadastroPessoa {

	private static final long serialVersionUID = 4625759696961688168L;

	public final static String INDEX = "/coleta_online/index";
	public final static String CADASTRAR = "/coleta_online/discenteDav/formDiscenteDav";
	
	private static final String TRANSACAO = "coletaOnLine_discentes_gerenciarDAV";
	
	/** Responsável por realizar as validações das regras de negócio */
	@EJB
	private ProcessadorDiscenteDav processador;
	
	/** Responsável por realizar as consultas referentes ao Discente */
	@Inject
	DiscenteDao discenteDao;

	@Inject
	ProgramaInstituicaoEnsinoDao programaInstituicaoEnsinoDao;
	
	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoa;
	
	/** Representa uma lista de programas de cadastro */
	private List<SelectItem> programasCadastro;
	
	/**
	 * Objeto de Necessidades Especiais selecionado em tela.
	 */
	private EPortadorNecessidadesEspeciais portadorNecessidadesEspeciais;
	
	private UploadedFile uploadedFile;
	
	private List<DiscenteCadastroDocumento> anexos;
	
	/**
	 * Construtor padrão
	 */
	public DiscenteDavMBean(){
		resetDadosCadastro();
	}
	
	@PostConstruct
	public void init() throws NegocioException {
		resetDadosCadastro();
		componenteCadastroPessoa.init();
		componenteCadastroPessoa.setRenderizaEmail(false);
		componenteCadastroPessoa.setRenderizaAbreviatura(false);
		componenteCadastroPessoa.setRenderizaPNE(true);
		componenteCadastroPessoa.setRenderizaRacaCor(true);
		componenteCadastroPessoa.setAlterarPessoa(false);
		componenteCadastroPessoa.setDisableDados(false);
		componenteCadastroPessoa.setRenderizalabelIdentificador(true);
		componenteCadastroPessoa.setRenderizalabelNumero(true);
	}
	/**
	 * Limpa os dados para o cadastro do discente.
	 */
	private void resetDadosCadastro(){
		
		obj = new Discente();
		obj.setPrograma(new Programa());
		obj.setGrauAcademico(new GrauAcademico());
		obj.setIdentificador(new IdentificadorRegistrado());
		obj.getIdentificador().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
		obj.inicializarVariaveis();
		
		obj.setSituacao(new DiscenteSituacao(DiscenteSituacao.MATRICULADO));
		
		obj.setCorreioDiscente(null);
		
		portadorNecessidadesEspeciais = EPortadorNecessidadesEspeciais.NAO_INFORMADO;
		
		anexos = new ArrayList<DiscenteCadastroDocumento>();
		
		setAlterarPessoa(false);
		setDisableDados(false);
		setRenderizaAbreviatura(false);
		setRenderizaEmail(false);
		setOrcid(null);
		if(componenteCadastroPessoa!=null) {
			componenteCadastroPessoa.init();
			componenteCadastroPessoa.setRenderizaEmail(false);
			componenteCadastroPessoa.setRenderizaAbreviatura(false);
			componenteCadastroPessoa.setRenderizaPNE(true);
			componenteCadastroPessoa.setRenderizaRacaCor(true);
			componenteCadastroPessoa.setAlterarPessoa(false);
			componenteCadastroPessoa.setDisableDados(false);
			componenteCadastroPessoa.setRenderizalabelIdentificador(true);
			componenteCadastroPessoa.setRenderizalabelNumero(true);			
		}
	}
	
	/**
	 * Responsável por carregar os dados da pessoa ao digitar o CPF
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws ArqException 
	 */
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		if(isEmpty(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
			return;
		
		List<IdentificadorRegistrado> identificadores = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
			identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(	componenteCadastroPessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(),
					componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
		}
		
		PessoaFisica p;
		
		if(!isEmpty(identificadores)){
			componenteCadastroPessoa.setIdentificadorRegistrado(identificadores.get(0));
			p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(componenteCadastroPessoa.getIdentificadorRegistrado().getPessoa().getId());
			p.setPaisExpedidor(componenteCadastroPessoa.getIdentificadorRegistrado().getPaisExpedidor());
			p.setDsIdentificadorRegistrado(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			p.setTipoIdentificador(componenteCadastroPessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());
			
		}else{
			p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
					componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), 
					componenteCadastroPessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		}
		
		if(!isEmpty(p)){
			
			
			componenteCadastroPessoa.setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais.valueOf(p.getNecessidadeEspecial()));
			componenteCadastroPessoa.setAbreviaturas(getDao(NomeAbntDao.class).findAllByPessoaFisica(p.getId()));
			componenteCadastroPessoa.setPessoaFisica(p);
			componenteCadastroPessoa.getPessoaFisica();
			componenteCadastroPessoa.setDisableDados(true);
			
			IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(p.getId(), TipoIdentificadorRegistrado.ORCID);
			if (ValidatorUtil.isNotEmpty(orcid)) {
				componenteCadastroPessoa.setOrcid(orcid);
			} else {
				componenteCadastroPessoa.setOrcid(null);
			}
			
			obj.setPessoa(p);
			obj.setIdentificador(componenteCadastroPessoa.getIdentificadorRegistrado());
			portadorNecessidadesEspeciais = componenteCadastroPessoa.getPortadorNecessidadesEspeciais();
			
			
		}else{

			componenteCadastroPessoa.resetPessoa();
			
			try {
				if(componenteCadastroPessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()){
					componenteCadastroPessoa.setDisableDados(true);

					componenteCadastroPessoa.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

					//Se o identificador nao for vazio busca na receita
					if(!isEmpty(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
						servicoPessoa.carregarPessoaFisica(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), componenteCadastroPessoa.getPessoaFisica(), getUsuarioLogado().getLogin());

				}else{
					componenteCadastroPessoa.setDisableDados(false);
					componenteCadastroPessoa.getPessoaFisica().setPaisExpedidor(new Pais());
					componenteCadastroPessoa.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
				}

			} catch (Exception e1) {
				// Caso não encontre o cpf, significa que a pessoa não existe
				addMensagemErro("CPF informado é inválido e/ou não consta na base de dados da Receita Federal.");

				e1.printStackTrace();
				return;
			}
		}
				
		
	}
	
	/**
	 * Inicia o caso de uso
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		resetDadosCadastro();
		return CADASTRAR;
	}
	
	@Override
	public String preAlterar() throws Exception {
		return null;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		PessoaFisica pessoa = (PessoaFisica)obj.getPessoa();
		
		if(obj.getPessoa()!= null && 
				obj.getPessoa().getPais()!= null &&
					obj.getIdentificador()!= null &&
						obj.getIdentificador().getTipoIdentificadorRegistrado() != null) {
			
			if(	obj.getPessoa().getPais().getId() == Pais.PAIS_BRASIL &&
					!obj.getIdentificador().getTipoIdentificadorRegistrado().isCPF()) {
				lista.addErro("Não é possível cadastrar o discente com nacionalidade brasileira e tipo de documento passaporte.");
			}
		}
		
		if (portadorNecessidadesEspeciais.equals(EPortadorNecessidadesEspeciais.NAO_INFORMADO))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Portador de Deficiência");
		
		ValidatorUtil.validateRequired(obj.getIdentificador().getNumeroIdentificadorRegistrado(), "Número do Documento", lista);
		ValidatorUtil.validateRequired(pessoa.getNmPessoa(), "Nome", lista);
		
		if (pessoa.getRacaCor() == null)
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Raça/Cor");
		
		ValidatorUtil.validateRequiredData(pessoa.getDtNascimento(), "Data de Nascimento", lista);
		ValidatorUtil.validaDataMaiorDataAtual(pessoa.getDtNascimento(), "Data de Nascimento", lista);
		ValidatorUtil.validateRequired(pessoa.getTpGenero(), "Sexo", lista);
		ValidatorUtil.validateRequired(pessoa.getPais(), "Nacionalidade", lista);
		
		if(isEmpty(pessoa.getPaisExpedidor()))
			pessoa.setPaisExpedidor(componenteCadastroPessoa.getPessoaFisica().getPaisExpedidor());
		
		ValidatorUtil.validateRequired(pessoa.getPaisExpedidor(), "País do Documento", lista);

		ValidatorUtil.validateRequired(obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino(), "Instituição de Ensino", lista);
		ValidatorUtil.validateRequired(obj.getPrograma(), "Programa", lista);
		
		ValidatorUtil.validateRequired(obj.getGrauAcademico(), "Nível", lista);
		
		if(!obj.getGrauAcademico().isGraduacao())
			ValidatorUtil.validateRequired(obj.getCurso(), "Curso", lista);
		
		ValidatorUtil.validateRequired(obj.getSituacao(), "Situação", lista);
		
		ValidatorUtil.validateRequiredData(obj.getDataMatricula(), "Data da Matrícula", lista);
		ValidatorUtil.validaDataMaiorDataAtual(obj.getDataMatricula(), "Data da Matrícula", lista);
		
		ValidatorUtil.validateRequired(anexos, "Arquivos", lista);
		
		if(!isEmpty(obj.getDataMatricula()) && !isEmpty(pessoa.getDtNascimento()))
			if(obj.getDataMatricula().before(pessoa.getDtNascimento()))
				lista.addErro("Data da Situação deve ser posterior à Data de Nascimento.");
		
		if(!isEmpty(obj.getPrograma())){
			for (Curso curso : getDao(CursoDao.class).findByPrograma(obj.getPrograma().getId())) {
				if(curso.isEmDesativacao() && curso.getGrauAcademico().getId() == obj.getGrauAcademico().getId()){
					lista.addErro("Não é possível inserir discentes para este nível, pois o curso está em desativação.");
				}
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();	
	}
	
	/**
	 * Responsável por cadastrar o Discente
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrar() throws NegocioException, DAOException {
		checkTransacao(TRANSACAO);
		
		try{
			if(componenteCadastroPessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isPassaporte()) {
				PessoaFisica pessoa = componenteCadastroPessoa.getPessoaFisica();
				pessoa.setIdentificadorRegistrado(componenteCadastroPessoa.getIdentificadorRegistrado());
				pessoa.setNecessidadeEspecial(componenteCadastroPessoa.getPortadorNecessidadesEspeciais().getOpcao());
				pessoa.setCorreioEletronico(componenteCadastroPessoa.getCorreioEletronico());
				pessoa.setNomesAbreviados(componenteCadastroPessoa.getAbreviaturas());
				pessoa.setNomesAbreviadosRemovidos(componenteCadastroPessoa.getAbreviaturasRemovidas());
				if(ValidatorUtil.isEmpty(pessoa.getPaisExpedidor())) {
					pessoa.setPaisExpedidor(componenteCadastroPessoa.getIdentificadorRegistrado().getPaisExpedidor());
				}
				
				obj.setPessoaFisica(pessoa);
			}
			if(componenteCadastroPessoa.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {				
				PessoaFisica pessoa = componenteCadastroPessoa.getPessoaFisica();
				
				pessoa.setNacionalidade(componenteCadastroPessoa.getIdentificadorRegistrado().getPessoa().getPais());
				
				if(!validate())
					return null;
				
				pessoa.setNecessidadeEspecial(portadorNecessidadesEspeciais.getOpcao());

			}
			if(obj.getPessoa().getIdentificadoresRegistrados()!=null)
				definirORCid(obj);
			
			if(ValidatorUtil.isNotEmpty(anexos))
				obj.setArquivosDeCadastroPelaDav(anexos);
			
			processador.cadastrar(obj);
			
			finalizarOperacao();
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Discente");
			
			setAlterarPessoa(false);
			
			return redirect(INDEX);
		
		} catch (NegocioException e) {
			addMensagemErro(e.getListaMensagens());
			return null;
		}catch (FalhaDeValidacao fe) {
			addMensagemErro(fe.getMessage());
			return null;
		}
	}
	
	private void definirORCid(Discente obj) {
		if (getOrcid().getId() == 0) {
			for (IdentificadorRegistrado ir : obj.getPessoa().getIdentificadoresRegistrados()) {
				if (ir.getTipoIdentificadorRegistrado() != null && TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
					ir.setNumeroIdentificadorRegistrado(getOrcid().getNumeroIdentificadorRegistrado());
				}
			}
		}		
	}

	/**
	 * Método utilizado por retorna a listagem de programa associados a IES selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramasCadastro(AjaxBehaviorEvent a) throws Exception {
		
		obj.setCurso(new Curso());
		obj.setPrograma(new Programa());
		obj.setGrauAcademico(new GrauAcademico());

		if(obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino() != null && obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId() > 0)
			programasCadastro = toSelectItens(getDao(ProgramaDao.class).findSuspensaoTemporariaByIES(obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), null, true), "id", "descricao");
		else
			programasCadastro = toSelectItens(new ArrayList<Programa>(), "id", "descricao");



	}



	/**
	 * Seleciona o programa no combo
	 * 
	 * @param a
	 * @throws Exception
	 */
	public void selecionaPrograma(AjaxBehaviorEvent a) throws Exception {
		obj.setCurso(new Curso());
		obj.setGrauAcademico(new GrauAcademico());
	}
	
	/**
	 * Responsável por carregar o curso e a situação de um determinado nível
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void carregaCurso(AjaxBehaviorEvent e) throws Exception{
		
		obj.setCurso(new Curso());
		
		if(!isEmpty(obj.getPrograma()) && !isEmpty(obj.getGrauAcademico()) && !obj.getGrauAcademico().isGraduacao())
			obj.setCurso(getDao(CursoDao.class).findCursoNaoDesativado(obj.getPrograma().getId(), obj.getGrauAcademico().getId()));
			
	}

	public List<SelectItem> getComboSituacaoCadastro() {
		List<SelectItem> combo = new ArrayList<SelectItem>();
		combo.add(new SelectItem(DiscenteSituacao.MATRICULADO, "MATRICULADO"));
		return combo;
	}


	/**
	 * Combo de nível usado no cadastro do Discente
	 * 
	 * @return
	 */
	public List<SelectItem> getComboNivelCadastro() {
		if(isEmpty(obj.getPrograma()))
			return new ArrayList<SelectItem>();
		
		ComboBoxMBean comboBox = new ComboBoxMBean();
		return comboBox.getGrausDiscente(obj.getPrograma().getId());
	}

	public List<SelectItem> getProgramasCadastro() {
		return programasCadastro;
	}

	public void setProgramasCadastro(List<SelectItem> programasCadastro) {
		this.programasCadastro = programasCadastro;
	}

	public EPortadorNecessidadesEspeciais getPortadorNecessidadesEspeciais() {
		return portadorNecessidadesEspeciais;
	}

	public void setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais portadorNecessidadesEspeciais) {
		this.portadorNecessidadesEspeciais = portadorNecessidadesEspeciais;
	}

	@Override
	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	@Override
	public void setUploadedFile(UploadedFile uploaded) {
		this.uploadedFile = uploaded;
	}

	@Override
	public List<DiscenteCadastroDocumento> getAnexos() {
		return anexos;
	}

	public void setAnexos(List<DiscenteCadastroDocumento> anexos) {
		this.anexos = anexos;
	}

	@Override
	public void adicionaAnexo() {
		
		if(uploadedFile == null) {
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return;
		}
		
		try {
			Arquivo arquivo = new Arquivo(uploadedFile);
			
			if (!validaAnexo(arquivo))
				return;
			
			DiscenteCadastroDocumento doc = new DiscenteCadastroDocumento();
			doc.setArquivo(arquivo);
			doc.getArquivo().setTipo(TipoDocumento.OUTRO_DOCUMENTO);
			anexos.add(doc);
			
			uploadedFile = null;
		}catch (Exception e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}
	}

	private boolean validaAnexo(Arquivo arquivo) {
		
		ListaMensagens erroAnexo = new ListaMensagens();
		
		if (arquivo.getTamanho() > ArquivoUtil.mbyteToByte(DiscenteCadastroDocumento.TAMANHO_MAXIMO_ANEXO_MB))
			erroAnexo.addErro("Não é possível enviar um arquivo cujo tamanho seja superior a %d MB.",DiscenteCadastroDocumento.TAMANHO_MAXIMO_ANEXO_MB);
		
		if (!EXTENSAO_VALIDAS.contains(arquivo.getExtensao().toLowerCase()))
			erroAnexo.addErro("Não é possível anexar o arquivo. Extensão inválida.");
		
		for ( int i = 0; i < anexos.size(); i++){
			if (anexos.get(i).getArquivo().getNome().equalsIgnoreCase(arquivo.getNome())){
				erroAnexo.addErro("O arquivo já foi anexado anteriormente.");
				break;
			}
		}
		
		if (!erroAnexo.isEmpty()){
			addMensagens(erroAnexo);
			return false;
		}
		
		return true;
	}

	@Override
	public void removeAnexo(EntidadeArquivo a) {
		
		if (a.getId() != 0) {
			anexos.remove(a);
			return;
		}
		
		for (int i = 0; i < anexos.size(); i++) {
			if(anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
		
	}

	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoa() {
		return componenteCadastroPessoa;
	}

	public void setComponenteCadastroPessoa(ComponenteCadastroPessoaMBean componenteCadastroPessoa) {
		this.componenteCadastroPessoa = componenteCadastroPessoa;
	}


}
