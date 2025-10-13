package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.persistence.Transient;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;

/**
 * MBean responsável pela abstração do cadastro pessoa
 * 
 * @author Thiago Adelino
 *
 * @param <T>
 */
public abstract class AbstractCadastroPessoaMBean<T> extends ColetaOnlineMBean<T>{
	
	private static final long serialVersionUID = 2620989123464935757L;

	/** Representa os documentos de pessoa */
	private IdentificadorRegistrado identificadorRegistrado;
	
	/** Representa o ORCid da pessoa */
	private IdentificadorRegistrado orcid;
	
	/** Define se o valor do campo orcid deve ser bloqueado para alterações */
	private boolean bloqueiaORCid;
	
	/** Associa a pessoa física ao cadastro */
	private PessoaFisica pessoaFisica;
	
	/** Representa o email de pessoa */
	private CorreioEletronico correioEletronico;
	
	/** Indica a alteração de dados da pessoa */
	protected boolean alterarPessoa;
	
	/** Desabilita os dados */
	protected boolean disableDados;
	
	/** Indica a renderização da abreviatura */
	protected boolean renderizaAbreviatura;
	
	/** Indica a renderização do email */
	protected boolean renderizaEmail;
	
	/** Responsável pelas ações de gerenciamento de pessoa */
	@Inject
	protected ServicoPessoa servicoPessoa;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoa;
	
	/**
	 * Método responsável pela atualização de CPF
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void atualizarValoresPessoaCPF(AjaxBehaviorEvent e ) throws DAOException {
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
			identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(	identificadorRegistrado.getTipoIdentificadorRegistrado().getId(), 
																									identificadorRegistrado.getNumeroIdentificadorRegistrado()));
		}

		PessoaFisica p;
		
		Pais pais = getGenericDao().findByPrimaryKey(Pais.class, Pais.PAIS_BRASIL);
		if(!isEmpty(identificadores)){
			identificadorRegistrado = identificadores.get(0);
			p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(identificadorRegistrado.getPessoa().getId());
			p.setPaisExpedidor(identificadorRegistrado.getPaisExpedidor());
			p.setDsIdentificadorRegistrado(identificadorRegistrado.getNumeroIdentificadorRegistrado());
			p.setTipoIdentificador(identificadorRegistrado.getTipoIdentificadorRegistrado());
			
		}else{
			p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
					identificadorRegistrado.getNumeroIdentificadorRegistrado(), 
					identificadorRegistrado.getTipoIdentificadorRegistrado().getId());
		}

		setPessoaFisica(p);
		
		if(isEmpty(getPessoaFisica())){
			setPessoaFisica(new PessoaFisica());
			
			getPessoaFisica().setPaisExpedidor(CloneUtil.clone(pais));
			
			if(identificadorRegistrado.getTipoIdentificadorRegistrado().isCPF())
				getPessoaFisica().setPais(CloneUtil.clone(pais));
			else
				getPessoaFisica().setPais(new Pais());
			setCorreioEletronico(new CorreioEletronico());
			
			setOrcid(null);
			
		}else{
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
			
			
			CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(getPessoaFisica().getId());
			if( ! ValidatorUtil.isEmpty(ce)) {
				setCorreioEletronico(ce);
			} else {
				setCorreioEletronico(new CorreioEletronico());
			}
			
			IdentificadorRegistrado orcid = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(getPessoaFisica().getId(), TipoIdentificadorRegistrado.ORCID);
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
	
	private void carregarDemaisDados() {
		
	}
	
	/**
	 * Método que retorna uma lista de SelectItem para popular um combobox com os valores possíveis de Necessidades Especiais.
	 */
	public List<SelectItem> getAllComboPNE(){
		return toSelectItens(Arrays.asList(EPortadorNecessidadesEspeciais.values()), "descricao");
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
	
	public void setRenderizaAbreviatura(boolean renderizaAbreviatura) {
		this.renderizaAbreviatura = renderizaAbreviatura;
	}
	
	public boolean isRenderizaAbreviatura(){
		return renderizaAbreviatura;
	}
	
	public void atualizaAbreviatura(){
		if(isEmpty(pessoaFisica.getSgAbreviatura()))
			pessoaFisica.setSgAbreviatura(StringUtil.geraAbreviaturaNome(pessoaFisica.getNmPessoa()));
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

	public IdentificadorRegistrado getOrcid() {
		if (orcid == null) {
			orcid = new IdentificadorRegistrado();
			orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
		}
		return orcid;
	}

	public void setOrcid(IdentificadorRegistrado orcid) {
		this.orcid = orcid;
	}

	public boolean isBloqueiaORCid() {
		return bloqueiaORCid;
	}

	public void setBloqueiaORCid(boolean bloqueiaORCid) {
		this.bloqueiaORCid = bloqueiaORCid;
	}
	
}