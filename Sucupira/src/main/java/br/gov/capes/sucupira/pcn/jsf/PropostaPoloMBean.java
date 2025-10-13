package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;
import br.gov.capes.sucupira.pcn.dto.PoloSisuabDTO;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPolo;

/**
 * MBean responsável pela configuração dos polos de uma proposta
 */
@Named
@SessionScoped
public class PropostaPoloMBean extends AbstractPropostaMBean {
	
	private static final long serialVersionUID = -3547253843138224314L;

	private final static String PROPOSTA_POLO = "/public/proposta/propostaPolos";
	
	private List<PropostaPolo> polos;
	
	private List<PoloSisuabDTO> polosSisuab;
	
	private List<String> tiposPolo;
	
	private PropostaPolo poloCadastro;
	
	private Boolean isPropostaEAD;
	
	private Boolean isPoloEncontrado;
	
	private long idUF;
	
	@EJB
	private ProcessadorPropostaPolo processador;

	private PropostaPolo poloVisualizacao;
	
	public PropostaPoloMBean(){
		reset(true);
	}
	
	private void reset(boolean isTelaInicial){
		setIdUF(0l);
		setPoloCadastro(null);
		getPoloCadastro().setMunicipio(new Municipio());
		setIsPoloEncontrado(true);
		if (isTelaInicial) {
			setPolos(null);
		}
	}

	@Override
	public String iniciar() throws DAOException{
		setAtivo(true);
		reset(true);
		definirComboDeTiposDePolo();
		definirPolosDaPropostaParaFormulario();
		return redirect(PROPOSTA_POLO);
	}
	
	public void visualizar(PropostaPolo propostaPolo){
		this.poloVisualizacao = propostaPolo;
	}

	private void definirComboDeTiposDePolo() {
		setTiposPolo(processador.findTiposDePoloSisuab());
	}

	private void definirPolosDaPropostaParaFormulario() {
		if (getProposta().getModalidadeEnsino() != null && ModalidadeEnsino.MODALIDADE_EAD == getProposta().getModalidadeEnsino().getId()) {
			setIsPropostaEAD(true);
			setPolos(processador.findPolosDeProposta(getProposta()));
		} else {
			setIsPropostaEAD(false);
		}
	}

	@Override
	public String getTitulo() {
		return "Polos EAD";
	}

	@Override
	public ListaMensagens validate() throws ArqException {
		List<PropostaPolo> polos = processador.findPolosDeProposta(getProposta());
		return processador.validarPolosParaAtualizacao(getProposta(), polos, false);
	}

	@Override
	public String cadastrar() throws ArqException {
		if (getIsPropostaEAD()) {
			processador.atualizarPolosDoPrograma(getProposta(), getPolos());
		}
		return null;
	}
	
	public String adicionarPolo() throws ArqException {
		processador.validarPoloParaAdicaoAProposta(getPoloCadastro(), getPolos(), getIsPoloEncontrado());
		configurarPoloParaAdicao();
		getPolos().add(getPoloCadastro());
		reset(false);
		return null;
	}
	
	private void configurarPoloParaAdicao() {
		if (getIsPoloEncontrado()) {
			PoloSisuabDTO poloSisuab = processador.findPoloSisuabPorId(getPoloCadastro().getIdPoloSisuab());
			getPoloCadastro().setMunicipio(new Municipio());
			getPoloCadastro().getMunicipio().setNmMunicipio(poloSisuab.getNomeMunicipio());
			getPoloCadastro().getMunicipio().setUf(new Uf());
			getPoloCadastro().getMunicipio().getUf().setSgUf(poloSisuab.getUf());;
			getPoloCadastro().getMunicipio().setId(poloSisuab.getIdMunicipio());
			getPoloCadastro().setBairro(poloSisuab.getNomeBairro());
			getPoloCadastro().setDescricaoTipoPolo(poloSisuab.getDescricaoTipoPolo());
			getPoloCadastro().setIdPoloSisuab(poloSisuab.getIdPolo());
			getPoloCadastro().setMantenedor(new PessoaJuridica());
			getPoloCadastro().getMantenedor().setId(poloSisuab.getIdPessoaMantenedora());
			getPoloCadastro().getMantenedor().setNmPessoa(poloSisuab.getNomePessoaMantenedora());
			getPoloCadastro().setLatitude(poloSisuab.getLatitude());
			getPoloCadastro().setLongitude(poloSisuab.getLongitude());
			getPoloCadastro().setNomePolo(poloSisuab.getNomePolo());
		} else {
			Municipio municipio = getGenericDao().findByPrimaryKey(Municipio.class, getPoloCadastro().getMunicipio().getId());
			getPoloCadastro().setMunicipio(new Municipio());
			getPoloCadastro().getMunicipio().setId(municipio.getId());
			getPoloCadastro().getMunicipio().setNmMunicipio(municipio.getNmMunicipio());
			getPoloCadastro().getMunicipio().setUf(new Uf());
			getPoloCadastro().getMunicipio().getUf().setSgUf(municipio.getUf().getSgUf());;
			getPoloCadastro().setNomePolo(municipio.getNmMunicipio().toUpperCase() + "/" + municipio.getUf().getSgUf() 
					+ " " + getPoloCadastro().getBairro().toUpperCase() + "/" + getPoloCadastro().getDescricaoTipoPolo().toUpperCase());
		}
	}

	public String removerPolo(PropostaPolo polo) throws ArqException {
		getPolos().remove(polo);
		return null;
	}
	
	public void definirComboDePolosSisuab() {
		getPoloCadastro().setIdPoloSisuab(0);
		if (getPoloCadastro().getMunicipio().getId() == 0) {
			setPolosSisuab(null);
		} else {
			setPolosSisuab(processador.findPolosSisuabPorMunicipio(getPoloCadastro().getMunicipio().getId()));
		}
		setIsPoloEncontrado(true);
	}
	
	public void limparDadoDeMunicipio() {
		getPoloCadastro().getMunicipio().setId(0l);
		definirComboDePolosSisuab();
	}
	
	public void definirPoloEncontrado() {
		setIsPoloEncontrado(true);
	}
	
	/* Getters & Setters */

	public List<PropostaPolo> getPolos() {
		if (polos == null) {
			polos = new ArrayList<>();
		}
		return polos;
	}

	public void setPolos(List<PropostaPolo> polos) {
		this.polos = polos;
	}

	public PropostaPolo getPoloCadastro() {
		if (poloCadastro == null) {
			poloCadastro = new PropostaPolo();
		}
		return poloCadastro;
	}

	public void setPoloCadastro(PropostaPolo poloCadastro) {
		this.poloCadastro = poloCadastro;
	}

	public Boolean getIsPropostaEAD() {
		return isPropostaEAD;
	}

	public void setIsPropostaEAD(Boolean isPropostaEAD) {
		this.isPropostaEAD = isPropostaEAD;
	}

	public long getIdUF() {
		return idUF;
	}

	public void setIdUF(long idUF) {
		this.idUF = idUF;
	}

	public List<PoloSisuabDTO> getPolosSisuab() {
		if (polosSisuab == null) {
			polosSisuab = new ArrayList<>();
		}
		return polosSisuab;
	}

	public void setPolosSisuab(List<PoloSisuabDTO> polosSisuab) {
		this.polosSisuab = polosSisuab;
	}

	public Boolean getIsPoloEncontrado() {
		if (isPoloEncontrado == null) {
			isPoloEncontrado = true;
		}
		return isPoloEncontrado;
	}

	public void setIsPoloEncontrado(Boolean isPoloEncontrado) {
		this.isPoloEncontrado = isPoloEncontrado;
	}

	public List<String> getTiposPolo() {
		if (tiposPolo == null) {
			tiposPolo = new ArrayList<>();
		}
		return tiposPolo;
	}

	public void setTiposPolo(List<String> tiposPolo) {
		this.tiposPolo = tiposPolo;
	}

	public PropostaPolo getPoloVisualizacao() {
		return poloVisualizacao;
	}

	public void setPoloVisualizacao(PropostaPolo propostaPolo) {
		this.poloVisualizacao = propostaPolo;
	}

}
