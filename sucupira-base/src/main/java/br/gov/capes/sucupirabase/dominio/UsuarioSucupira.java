package br.gov.capes.sucupirabase.dominio;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlTransient;

import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SecretarioProgramaAdapter;
import br.gov.capes.corporativo.dominio.Consultor;
import br.gov.capes.corporativo.dominio.ConsultorCtc;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class UsuarioSucupira extends Usuario{
	
	/** Transient que indica pessoa física */
    @XmlTransient
	private PessoaFisica pessoaFisica;
    
    /** Transient que representa o coordenador de programa */
    @XmlTransient
    private CoordenadorProgramaAdapter coordenador;
    
    /** Transient que representa o coordenador de programa */
    @XmlTransient
    private SecretarioProgramaAdapter secretario;
    
    /** Transient que representa o coordenador de área */
    @XmlTransient
    private CoordenacaoArea coordenadorArea;
    
    /** Transient que representa o pró-reitor */
    @XmlTransient
    private ProReitorAdapter proReitor;
    
    /** Transient que representa o consultor */
    @XmlTransient
    private Consultor consultor;
    
    /** Transient que representa o consultor do CTC */
    @XmlTransient
    private ConsultorCtc consultorCtc;
    
    /** Transient que representa a Instituição de Ensino */
    @XmlTransient
    private InstituicaoEnsino ies;
    
    /** Transient que representa o programa de pós-graduação */
    @XmlTransient
    private ProgramaAdapter programa;
    
    /** Transient que representa os módulos de acesso */
    @XmlTransient
    private List<Modulo> modulosAcesso;
    
    public UsuarioSucupira(){
    	
    }
    
    public UsuarioSucupira(Usuario u){
    	setId(u.getId());
    	setCasosUso(u.getCasosUso());
    	setEmail(u.getEmail());
    	setFiltros(u.getFiltros());
    	setGrupos(u.getGrupos());
    	setId(u.getId());
    	setLogin(u.getLogin());
    	setNome(u.getNome());
    	setTransacoes(u.getTransacoes());
    	setRegistroEntrada(u.getRegistroEntrada());
    	setUsuarioLogado(u.getUsuarioLogado());
    	setAcessoPublico(u.isAcessoPublico());
    }
    
    public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public CoordenadorProgramaAdapter getCoordenador() {
		return coordenador;
	}

	public void setCoordenador(CoordenadorProgramaAdapter coordenador) {
		this.coordenador = (CoordenadorProgramaAdapter) coordenador;
	}
	
	public boolean coordenador(){
		return coordenador != null;
	}

	public CoordenacaoArea getCoordenadorArea() {
		return coordenadorArea;
	}

	public void setCoordenadorArea(CoordenacaoArea coordenadorArea) {
		this.coordenadorArea = coordenadorArea;
	}
	
	public boolean coordenadorArea(){
		return coordenadorArea != null;
	}

	public ProReitorAdapter getProReitor() {
		return proReitor;
	}

	public void setProReitor(ProReitorAdapter proReitor) {
		this.proReitor = (ProReitorAdapter) proReitor;
	}
	
	public boolean proReitor(){
		return proReitor != null;
	}

	public Consultor getConsultor() {
		return consultor;
	}

	public void setConsultor(Consultor consultor) {
		this.consultor = consultor;
	}
	
	public boolean consultor(){
		return consultor != null;
	}
	
	public ConsultorCtc getConsultorCtc() {
		return consultorCtc;
	}

	public void setConsultorCtc(ConsultorCtc consultorCtc) {
		this.consultorCtc = consultorCtc;
	}
	
	public boolean consultorCtc(){
		return consultorCtc != null;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public ProgramaAdapter getPrograma() {
		return programa;
	}

	public void setPrograma(ProgramaAdapter programa) {
		this.programa = (ProgramaAdapter) programa;
	}
	
	/**
	 * Indica que o usuário tem permissão de acesso à apenas um módulo
	 * 
	 * @return
	 */
	public boolean isPermissaoUnicoModulo() {
		return modulosAcesso != null && modulosAcesso.size() == 1;
	}
	
	/**
	 * Adiciona os módulos que o usuário tem acesso
	 */
	public void addAcessoModulo(long modulo){
		if(ValidatorUtil.isEmpty(modulosAcesso))
			modulosAcesso = new ArrayList<Modulo>();
		
		modulosAcesso.add(new Modulo(modulo));
	}
	
	/**
	 * Verifica se o usuário possui acesso a algum módulo do sistema
	 * 
	 * @return
	 */
	public boolean isPossuiAcessoModulos(){
		return !ValidatorUtil.isEmpty(modulosAcesso);
	}

	public SecretarioProgramaAdapter getSecretario() {
		return secretario;
	}

	public void setSecretario(SecretarioProgramaAdapter secretario) {
		this.secretario = secretario;
	}

	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		if(coordenador()) {
			return getCoordenador().getProgramaIes();
		}
		return getSecretario().getProgramaIes();
	}
	
	public List<ProgramaInstituicaoEnsinoAdapter> getProgramasIes() {
		if(coordenador()) {
			return getCoordenador().getProgramasIes();
		}
		return getSecretario().getProgramasIes();
	}

	public RelacionamentoPessoa getRelacionamento() {
		if(coordenador()) {
			return getCoordenador().getRelacionamento();
		}
		return getSecretario().getRelacionamento();
	}
	
}