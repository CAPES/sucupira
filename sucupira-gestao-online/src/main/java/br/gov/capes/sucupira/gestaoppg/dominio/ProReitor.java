package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Transient;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProReitorAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Entidade que representa um Pró-reitor
 * 
 * @author Thalisson Muriel
 *
 */
public class ProReitor extends RelacionamentoPessoa implements ProReitorAdapter{
	
	/** Indica as instituições de ensino que o pró-reitor está responsável */
	private List<InstituicaoEnsino> instituicoes;
	
	/** Indica o programa/instituição selecionado */
	protected ProgramaInstituicaoEnsino programaIes;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoa;
	
	/**
	 * Construtor
	 */
	public ProReitor(){
		
	}
	
	/**
	 * Responsável por recurperar o tipo de relacionamento do Pró-Reitor
	 * 
	 * @param relacionamento
	 */
	public ProReitor(RelacionamentoPessoa relacionamento){
		setSubPapel(relacionamento.getSubPapel());
		setSuperPapel(relacionamento.getSuperPapel());
		setId(relacionamento.getId());
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		instituicoes = new ArrayList<InstituicaoEnsino>();
		programaIes = new ProgramaInstituicaoEnsino();
		if (getSubPapel() == null) {
			setSubPapel(new PapelPessoa());
			getSubPapel().setTipoPapel(new TipoPapelPessoa());
			getSubPapel().setPessoa(new PessoaFisica());
		}
	}
	/**
	 * Responsável por recuperar os nomes
	 * 
	 * @return
	 */
	public String getNome(){
		if(!ValidatorUtil.isEmpty(getPessoa()))
			return getPessoa().getNmPessoa();
		else
			return "";
	}
	
	public Pessoa getPessoa(){
		return getSubPapel().getPessoa();
	}
	
	public void setPessoa(Pessoa pessoa){
		getSubPapel().setPessoa(pessoa);
	}

	public InstituicaoEnsino getInstituicaoEnsino(){
		if(getSuperPapel() != null){
			return (InstituicaoEnsino)getSuperPapel().getPessoa();
		}
		return null;
	}
	
	public List<InstituicaoEnsino> getInstituicoes() {
		return instituicoes;
	}

	public void setInstituicoes(List<InstituicaoEnsino> instituicoes) {
		this.instituicoes = instituicoes;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = (ProgramaInstituicaoEnsino) programaIes;
	}
	
	/**
	 * Responsável por recuperar os programas das instituições de ensino
	 * 
	 * @return
	 */
	public Programa getPrograma() {
		if(!ValidatorUtil.isEmpty(programaIes))
			return programaIes.getPrograma();
		else
			return null;
	}
	
	public InstituicaoEnsino getIesAtual() {
		return programaIes.getInstituicaoEnsino();
	}

	public void setIesAtual(InstituicaoEnsino ies) {
		programaIes.setInstituicaoEnsino(ies);
	}

	public SicaBolsaPessoa getSicaBolsaPessoa() {
		return sicaBolsaPessoa;
	}

	public void setSicaBolsaPessoa(SicaBolsaPessoa sicaBolsaPessoa) {
		this.sicaBolsaPessoa = sicaBolsaPessoa;
	}

}
