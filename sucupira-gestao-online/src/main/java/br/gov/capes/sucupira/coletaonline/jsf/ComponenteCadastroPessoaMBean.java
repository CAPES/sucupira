package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.Transient;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.jsf.PaisMBean;
import br.gov.capes.corporativo.jsf.PessoaMBean;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@Named
public class ComponenteCadastroPessoaMBean implements Serializable, ComponenteCadastroPessoa {

	private static final long serialVersionUID = 7204248479949934835L;

	/** Representa os documentos de pessoa */
	private IdentificadorRegistrado identificadorRegistrado;
	
	/** Representa o ORCID de uma pessoa */
	private IdentificadorRegistrado orcid;
	
	/** Associa a pessoa física ao cadastro */
	private PessoaFisica pessoaFisica;
	
	/** Representa o email de pessoa */
	private CorreioEletronico correioEletronico;
	
	private EPortadorNecessidadesEspeciais portadorNecessidadesEspeciais;
	
	private String valueProdutividadePesquisa;
	
	/** Variáveis para abreviatura */
	private NomeAbnt abreviatura;
	private List<NomeAbnt> abreviaturas;
	private List<NomeAbnt> abreviaturasRemovidas;
	
	/** Indica a alteração de dados da pessoa */
	protected boolean alterarPessoa;
	
	/** Desabilita os dados */
	protected boolean disableDados;
	protected boolean disabledDataNascimento;
	protected boolean disabledSexo;
	protected boolean disabledRacaCor;
	protected boolean disabledPNE;
	protected boolean disabledIdentificador;
	protected boolean disabledTipoIdentificador;
	protected boolean disabledNome;
	protected boolean disabledNacionalidade;
	protected boolean disabledPaisExpedidor;
	protected boolean disabledCorreioEletronico;
	protected boolean disabledAbreviatura;
	
	/** Indica a renderização dos componentes de cadastro de pessoa */
	protected boolean renderizaAbreviatura;
	protected boolean renderizaEmail;
	protected boolean renderizaRacaCor;
	protected boolean renderizaPNE;
	protected boolean renderizaProdutividadePesquisa;
	protected boolean renderizalabelIdentificador;
	protected boolean renderizalabelNumero;
	protected boolean renderizaDivIdentificadorRegistrado;
	protected boolean renderizaPaisDocumento;
	protected boolean renderizaBuscaPorEmail;
	private boolean mostraMsgTemCpfOrcid;
	
	private List<TipoIdentificadorRegistrado> tiposIdentificador;
	
	private List<Pais> paises;
	
	/** Responsável pelas ações de gerenciamento de pessoa */
	@Inject
	protected ServicoPessoa servicoPessoa;
	
	@Inject
	private IdentificadorRegistradoDao identificadorRegistradoDao;
	
	@Inject
	private PessoaDao pessoaDao;
	
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	@Named("genericDao")
	private GenericDao genericDao;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoa;
	
	@PostConstruct
	public void init(){
		identificadorRegistrado = new IdentificadorRegistrado();
		identificadorRegistrado.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		identificadorRegistrado.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		
		disableDados = alterarPessoa = false;
		
		resetPessoa();
	}
	
	public void resetPessoa(){
		pessoaFisica = new PessoaFisica();
		pessoaFisica.inicializarVariaveis();
		pessoaFisica.setPais(new Pais());
		
		correioEletronico = new CorreioEletronico();
		
		abreviatura = new NomeAbnt();
		abreviaturas = new ArrayList<NomeAbnt>();
		abreviaturasRemovidas = new ArrayList<NomeAbnt>();
		
		portadorNecessidadesEspeciais = EPortadorNecessidadesEspeciais.NAO_INFORMADO;
		
		orcid = null;
	}
	
	/**
	 * Método responsável pela atualização de CPF
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void atualizarValoresPessoa(AjaxBehaviorEvent e ) throws DAOException {
		if(!ValidatorUtil.isEmpty(identificadorRegistrado))
			identificadorRegistrado.setId(0);
		else if(identificadorRegistrado == null){
			identificadorRegistrado = new IdentificadorRegistrado();
			TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
			tir.setId(TipoIdentificadorRegistrado.CPF);
			identificadorRegistrado.setTipoIdentificadorRegistrado(tir);
			identificadorRegistrado.setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
			
		}
		
		List<IdentificadorRegistrado> identificadores =  new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(identificadorRegistrado.getNumeroIdentificadorRegistrado())){
			identificadores.addAll(identificadorRegistradoDao.findAllIdentificadores(	identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), 
																									identificadorRegistrado.getNumeroIdentificadorRegistrado()));
		}

		PessoaFisica p;
		
		Pais pais = genericDao.findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL);
		if(!isEmpty(identificadores)){
			identificadorRegistrado = identificadores.get(0);
			p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(identificadorRegistrado.getPessoa().getId());
			p.setPaisExpedidor(identificadorRegistrado.getPaisExpedidor());
			p.setDsIdentificadorRegistrado(identificadorRegistrado.getNumeroIdentificadorRegistrado());
			p.setTipoIdentificador(identificadorRegistrado.getTipoIdentificadorRegistrado());
			
		}else{
			p = pessoaDao.findPessoaByIdentificadorRegistrado(
					identificadorRegistrado.getNumeroIdentificadorRegistrado(), 
					identificadorRegistrado.getTipoIdentificadorRegistrado().getId());
		}

		setPessoaFisica(p);
		
		if(isEmpty(getPessoaFisica())){
			
			resetPessoa();
			
			try {
				if(getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()){
					setDisableDados(true);

					getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

					//Se o identificador nao for vazio busca na receita
					if(!isEmpty(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
						servicoPessoa.carregarPessoaFisica(getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), getPessoaFisica(), 
								BeanUtil.getBean(InfoUsuarioBean.class).getUsuario().getLogin());

					atualizaAbreviatura();
				}else{

					setDisableDados(false);
					setPessoaFisica(new PessoaFisica());
					identificadorRegistrado.setPaisExpedidor(new Pais());
					
				}
				
				getPessoaFisica().setPaisExpedidor(new Pais());
				getPessoaFisica().setPais(new Pais());
				setCorreioEletronico(new CorreioEletronico());
				
				portadorNecessidadesEspeciais = EPortadorNecessidadesEspeciais.NAO_INFORMADO;			

			} catch (Exception e1) {
				// Caso não encontre o cpf, significa que a pessoa não existe
				ListaMensagemUtil.addMensagemErro("CPF informado é inválido e/ou não consta na base de dados da Receita Federal.");

				e1.printStackTrace();
				return;
			}
		}
		
		if(!isEmpty(getPessoaFisica())){
			setDisableDados(true);
			
			atualizaAbreviatura();
			
			//Devido o cache do hibernate
			if(getPessoaFisica().getPais()!= null) {
				getPessoaFisica().setPais(CloneUtil.clone(getPessoaFisica().getPais()));
			}else{
				getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
			}
			
			if(getPessoaFisica().getPaisExpedidor()!= null) {
				getPessoaFisica().setPaisExpedidor(CloneUtil.clone(getPessoaFisica().getPaisExpedidor()));
			}else{
				if(identificadorRegistrado.getTipoIdentificadorRegistrado().isCPF())
					getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
				else
					getPessoaFisica().setPaisExpedidor(new Pais());
				
			}
			
			portadorNecessidadesEspeciais = EPortadorNecessidadesEspeciais.valueOf(getPessoaFisica().getNecessidadeEspecial());
			
			CorreioEletronico ce = correioEletronicoDao.findCorreioEletronicoByPessoa(getPessoaFisica().getId());
			if( ! ValidatorUtil.isEmpty(ce)) {
				setCorreioEletronico(ce);
			} else {
				setCorreioEletronico(new CorreioEletronico());
			}		
			
			IdentificadorRegistrado orcid = identificadorRegistradoDao.findByPessoaTipoIdentificador(getPessoaFisica().getId(), TipoIdentificadorRegistrado.ORCID);
			if (ValidatorUtil.isNotEmpty(orcid)) {
				setOrcid(orcid);
			} else {
				setOrcid(null);
			}
		}
		
		
		carregarDemaisDados();
	}

	/**
	 * Método responsável pela limpeza dos dados
	 */
	public void limparDados(){
		setPessoaFisica(new PessoaFisica());
		getPessoaFisica().setPais(new Pais(Pais.PAIS_BRASIL));
		getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
		setCorreioEletronico(new CorreioEletronico());
		setIdentificadorRegistrado(new IdentificadorRegistrado());

		TipoIdentificadorRegistrado tir = new TipoIdentificadorRegistrado();
		tir.setId(TipoIdentificadorRegistrado.CPF);
		getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tir);
		
		sicaBolsaPessoa = new SicaBolsaPessoa();
		sicaBolsaPessoa.inicializaDados();
		
		sicaBolsaPessoa.setPessoa(getPessoaFisica());
	}
	
	public void alteraTipoIdentificador(){
		TipoIdentificadorRegistrado tir = getIdentificadorRegistrado().getTipoIdentificadorRegistrado();

		resetPessoa();
		
		setIdentificadorRegistrado(new IdentificadorRegistrado());
		getIdentificadorRegistrado().setTipoIdentificadorRegistrado(tir);
		
		if (getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
			getIdentificadorRegistrado().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
			renderizaPaisDocumento = true;
		} else {
			getIdentificadorRegistrado().setPaisExpedidor(new Pais());
			renderizaPaisDocumento = false;
		}
	}
	
	private void carregarDemaisDados() {
		
	}
	
	/**
	 * Método que retorna uma lista de SelectItem para popular um combobox com os valores possíveis de Necessidades Especiais.
	 */
	public List<SelectItem> getComboPNE(){
		return ComboBoxUtil.toSelectItens(Arrays.asList(EPortadorNecessidadesEspeciais.values()), "descricao");
	}
	
	public List<SelectItem> getComboTipoDocumento(){
		if (ValidatorUtil.isNotEmpty(tiposIdentificador))
			return ComboBoxUtil.toSelectItens(tiposIdentificador, "id", "dsTipoIdentificador");
		
		List<SelectItem> comboTipoIdentificador = BeanUtil.getBean(PessoaMBean.class).getComboPessoaFisica();
		if(getPessoaFisica() != null && getPessoaFisica().getTipoIdentificador() != null){
			
			return comboTipoIdentificador;
		}
	
		return BeanUtil.getBean(PessoaMBean.class).getComboPessoaFisicaSemIdentificador();
	}

	public  List<SelectItem> getBrasileiro(){
		if (ValidatorUtil.isNotEmpty(tiposIdentificador))
			return ComboBoxUtil.toSelectItens(tiposIdentificador, "id", "dsTipoIdentificador");

		List<SelectItem> comboTipoIdentificador = BeanUtil.getBean(PessoaMBean.class).getComboParticipanteBrasileiro();
		if(getPessoaFisica() != null && getPessoaFisica().getTipoIdentificador() != null){

			return comboTipoIdentificador;
		}

		return BeanUtil.getBean(PessoaMBean.class).getComboParticipanteBrasileiro();
	}
	
	public List<SelectItem> getComboPais(){
		if (ValidatorUtil.isNotEmpty(paises))
			return ComboBoxUtil.toSelectItens(paises, "id", "nmPais");
	
		return BeanUtil.getBean(PaisMBean.class).getAllCombo();
	}
	
	/**
	 * Método que retorna o id relativo ao tipo de identificador CPF, utilizado na renderização 
	 * dos componentes na tela
	 * 
	 * @return
	 */
	public Long getCpfId(){
		return TipoIdentificadorRegistrado.CPF;
	}
	
	/**
	 * Método que adiciona uma abreviatura
	 * 
	 * @param e
	 */
	public void adicionarAbreviatura(AjaxBehaviorEvent e){

		if(!validateAbreviatura(e))
			return;

		abreviatura.setNomeAbntPrincipal(abreviaturas.isEmpty());

		abreviaturas.add(abreviatura);

		abreviatura = new NomeAbnt();
	}

	/**
	 * Método que remove uma abreviatura
	 * 
	 * @param e
	 */
	public void removerAbreviatura(AjaxBehaviorEvent e){
		String 	nomeAbreviatura 	= getParameter("nome_abreviatura");
		Long 	idAbreviatura 		= getParameterLong("id_abreviatura");

		for(int i =0; i<abreviaturas.size(); i++){
			if( abreviaturas.get(i).getNmAbreviadoAbntASCII().toLowerCase().equals(nomeAbreviatura.toLowerCase()) || (idAbreviatura!=null && idAbreviatura>0 && abreviaturas.get(i).getId() == idAbreviatura)  ){
				abreviatura = abreviaturas.remove(i);
				break;
			}
		}

		if(abreviatura.getId() > 0)
			abreviaturasRemovidas.add(abreviatura);

		abreviatura = new NomeAbnt();
	}

	public boolean temCpfOrcId(long idPessoa) {
		List<IdentificadorRegistrado> listaIdentificador = identificadorRegistradoDao.findAllIdentificadores(idPessoa);
		boolean temCpfOuOrcId = false;
		for(IdentificadorRegistrado identificador : listaIdentificador) {
			if (identificador.getTipoIdentificadorRegistrado().equals(TipoIdentificadorRegistrado.CPF) || 
				identificador.getTipoIdentificadorRegistrado().equals(TipoIdentificadorRegistrado.ORCID)) {
				temCpfOuOrcId=true;
			}
		}
		return temCpfOuOrcId;
	}

	private String getParameter(String param) {
		return getCurrentRequest().getParameter(param);
	}
	
	private Long getParameterLong(String param) {
		String value = getParameter(param);
		Long result = null;

		try {
			result = Long.parseLong(value);
		} catch(Exception e) {	
			result = new Long(0);
		}

		return result;
	}
	
	private HttpServletRequest getCurrentRequest() {
		return (HttpServletRequest) getExternalContext().getRequest();
	}
	
	private ExternalContext getExternalContext() {
		if(FacesContext.getCurrentInstance() != null)
			return FacesContext.getCurrentInstance().getExternalContext();
		
		return null;
	}
	
	/**
	 * Método que valida a abreviatura antes de ser inserida
	 * 
	 * @param e
	 * @return
	 */
	private boolean validateAbreviatura(AjaxBehaviorEvent e) {

		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(abreviatura.getNmAbreviadoAbnt(), "Abreviatura", lista);
		ValidatorUtil.validateMaxCaracteres(abreviatura.getNmAbreviadoAbnt(), 255, "Abreviatura", lista);

		if(lista.isEmpty()){

			abreviatura.setNmAbreviadoAbnt(abreviatura.getNmAbreviadoAbnt().trim());

			for(NomeAbnt n : abreviaturas){
				if(n.getNmAbreviadoAbnt().toLowerCase().equals(abreviatura.getNmAbreviadoAbnt().toLowerCase())){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Abreviatura");
					break;
				}
			}
		}

		if(!lista.isEmpty())
			ListaMensagemUtil.addMensagens(e.getComponent().getClientId(), lista);

		return lista.isEmpty();
	}
	
	public void atualizaAbreviatura(){
		abreviaturas = BeanUtil.getBean(NomeAbntDao.class).findAllByPessoaFisica(getPessoaFisica().getId());
		if (ValidatorUtil.isNotEmpty(abreviaturas)) {
			for (NomeAbnt abr : abreviaturas) {
				abr.setNomeAbntPrincipal(abr.isPrincipal());
			}
		} else {
			if(isEmpty(abreviatura.getNmAbreviadoAbnt()) && !isEmpty(pessoaFisica.getNmPessoa()))
				abreviatura.setNmAbreviadoAbnt(StringUtil.geraAbreviaturaNome(pessoaFisica.getNmPessoa()));
		}
	}
	
	public void setRenderizaAbreviatura(boolean renderizaAbreviatura) {
		this.renderizaAbreviatura = renderizaAbreviatura;
	}
	
	public boolean isRenderizaAbreviatura(){
		return renderizaAbreviatura;
	}
	
	public IdentificadorRegistrado getIdentificadorRegistrado() {
		return identificadorRegistrado;
	}
	
	public void setIdentificadorRegistrado(
			IdentificadorRegistrado identificadorRegistrado) {
		this.identificadorRegistrado = identificadorRegistrado;
	}
	
	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}
	
	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}
	
	public CorreioEletronico getCorreioEletronico() {
		return correioEletronico;
	}
	
	public void setCorreioEletronico(CorreioEletronico correioEletronico) {
		this.correioEletronico = correioEletronico;
	}

	public boolean isAlterarPessoa() {
		return alterarPessoa;
	}

	public void setAlterarPessoa(boolean alterarPessoa) {
		this.alterarPessoa = alterarPessoa;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public boolean isRenderizaEmail() {
		return renderizaEmail;
	}

	public void setRenderizaEmail(boolean renderizaEmail) {
		this.renderizaEmail = renderizaEmail;
	}

	public SicaBolsaPessoa getSicaBolsaPessoa() {
		return sicaBolsaPessoa;
	}

	public void setSicaBolsaPessoa(SicaBolsaPessoa sicaBolsaPessoa) {
		this.sicaBolsaPessoa = sicaBolsaPessoa;
	}

	public EPortadorNecessidadesEspeciais getPortadorNecessidadesEspeciais() {
		return portadorNecessidadesEspeciais;
	}

	public void setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais portadorNecessidadesEspeciais) {
		this.portadorNecessidadesEspeciais = portadorNecessidadesEspeciais;
	}

	public NomeAbnt getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(NomeAbnt abreviatura) {
		this.abreviatura = abreviatura;
	}

	public List<NomeAbnt> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public List<NomeAbnt> getAbreviaturasRemovidas() {
		return abreviaturasRemovidas;
	}

	public void setAbreviaturasRemovidas(List<NomeAbnt> abreviaturasRemovidas) {
		this.abreviaturasRemovidas = abreviaturasRemovidas;
	}

	public String getValueProdutividadePesquisa() {
		return valueProdutividadePesquisa;
	}

	public void setValueProdutividadePesquisa(String valueProdutividadePesquisa) {
		this.valueProdutividadePesquisa = valueProdutividadePesquisa;
	}

	public boolean isDisabledDataNascimento() {
		return disabledDataNascimento;
	}

	public void setDisabledDataNascimento(boolean disabledDataNascimento) {
		this.disabledDataNascimento = disabledDataNascimento;
	}

	public boolean isDisabledSexo() {
		return disabledSexo;
	}

	public void setDisabledSexo(boolean disabledSexo) {
		this.disabledSexo = disabledSexo;
	}

	public boolean isRenderizaRacaCor() {
		return renderizaRacaCor;
	}

	public void setRenderizaRacaCor(boolean renderizaRacaCor) {
		this.renderizaRacaCor = renderizaRacaCor;
	}

	public boolean isRenderizaPNE() {
		return renderizaPNE;
	}

	public void setRenderizaPNE(boolean renderizaPNE) {
		this.renderizaPNE = renderizaPNE;
	}

	public boolean isRenderizaProdutividadePesquisa() {
		return renderizaProdutividadePesquisa;
	}

	public void setRenderizaProdutividadePesquisa(boolean renderizaProdutividadePesquisa) {
		this.renderizaProdutividadePesquisa = renderizaProdutividadePesquisa;
	}

	public List<TipoIdentificadorRegistrado> getTiposIdentificador() {
		return tiposIdentificador;
	}

	public void setTiposIdentificador(List<TipoIdentificadorRegistrado> tiposIdentificador) {
		this.tiposIdentificador = tiposIdentificador;
	}

	public List<Pais> getPaises() {
		return paises;
	}

	public void setPaises(List<Pais> paises) {
		this.paises = paises;
	}

	public boolean isDisabledIdentificador() {
		return disabledIdentificador;
	}

	public void setDisabledIdentificador(boolean disabledIdentificador) {
		this.disabledIdentificador = disabledIdentificador;
	}

	public boolean isDisabledTipoIdentificador() {
		return disabledTipoIdentificador;
	}

	public void setDisabledTipoIdentificador(boolean disabledTipoIdentificador) {
		this.disabledTipoIdentificador = disabledTipoIdentificador;
	}

	public boolean isDisabledNome() {
		return disabledNome;
	}

	public void setDisabledNome(boolean disabledNome) {
		this.disabledNome = disabledNome;
	}

	public boolean isDisabledNacionalidade() {
		return disabledNacionalidade;
	}

	public void setDisabledNacionalidade(boolean disabledNacionalidade) {
		this.disabledNacionalidade = disabledNacionalidade;
	}

	public boolean isDisabledPaisExpedidor() {
		return disabledPaisExpedidor;
	}

	public void setDisabledPaisExpedidor(boolean disabledPaisExpedidor) {
		this.disabledPaisExpedidor = disabledPaisExpedidor;
	}

	public boolean isDisabledCorreioEletronico() {
		return disabledCorreioEletronico;
	}

	public void setDisabledCorreioEletronico(boolean disabledCorreioEletronico) {
		this.disabledCorreioEletronico = disabledCorreioEletronico;
	}

	public boolean isDisabledAbreviatura() {
		return disabledAbreviatura;
	}

	public void setDisabledAbreviatura(boolean disabledAbreviatura) {
		this.disabledAbreviatura = disabledAbreviatura;
	}

	public boolean isDisabledRacaCor() {
		return disabledRacaCor;
	}

	public void setDisabledRacaCor(boolean disabledRacaCor) {
		this.disabledRacaCor = disabledRacaCor;
	}

	public boolean isDisabledPNE() {
		return disabledPNE;
	}

	public void setDisabledPNE(boolean disabledPNE) {
		this.disabledPNE = disabledPNE;
	}

	public IdentificadorRegistrado getOrcid() {
		if (orcid == null) {
			orcid = new IdentificadorRegistrado();
		}
		return orcid;
	}

	public void setOrcid(IdentificadorRegistrado orcid) {
		this.orcid = orcid;
	}

	public boolean isRenderizalabelIdentificador() {
		return renderizalabelIdentificador;
	}

	public void setRenderizalabelIdentificador(boolean renderizalabelIdentificador) {
		this.renderizalabelIdentificador = renderizalabelIdentificador;
	}

	public boolean isRenderizalabelNumero() {
		return renderizalabelNumero;
	}

	public void setRenderizalabelNumero(boolean renderizalabelNumero) {
		this.renderizalabelNumero = renderizalabelNumero;
	}

	public boolean isRenderizaDivIdentificadorRegistrado() {
		return renderizaDivIdentificadorRegistrado;
	}

	public void setRenderizaDivIdentificadorRegistrado(boolean renderizaDivIdentificadorRegistrado) {
		this.renderizaDivIdentificadorRegistrado = renderizaDivIdentificadorRegistrado;
	}

	public boolean isRenderizaPaisDocumento() {
		return renderizaPaisDocumento;
	}

	public void setRenderizaPaisDocumento(boolean renderizaPaisDocumento) {
		this.renderizaPaisDocumento = renderizaPaisDocumento;
	}

	public boolean isRenderizaBuscaPorEmail() {
		return renderizaBuscaPorEmail;
	}

	public void setRenderizaBuscaPorEmail(boolean renderizaBuscaPorEmail) {
		this.renderizaBuscaPorEmail = renderizaBuscaPorEmail;
	}

	public boolean isMostraMsgTemCpfOrcid() {
		return mostraMsgTemCpfOrcid;
	}

	public void setMostraMsgTemCpfOrcid(boolean mostraMsgTemCpfOrcid) {
		this.mostraMsgTemCpfOrcid = mostraMsgTemCpfOrcid;
	}
	
	
}
