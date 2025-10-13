package br.gov.capes.sucupira.lattes.dominio;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class PessoaForaPrograma {
	
	private PessoaFisica pessoa;
	
	private IdentificadorRegistrado identificador;
	
	private NomeAbnt abreviatura;
	
	private RelacionamentoPessoa relacionamento;
	
	private Programa programa;
	
	private InstituicaoEnsino ies;
	
	private String categoria;
	
	private boolean exibirBtnVinculo;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		pessoa = new PessoaFisica();
		pessoa.setInstituicaoEnsino(new InstituicaoEnsino());
		
		identificador = new IdentificadorRegistrado();
		identificador.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
		
		abreviatura = new NomeAbnt();
		
		relacionamento = new RelacionamentoPessoa();
		relacionamento.setTipoRelacionamento(new TipoRelacionamentoPessoa());
		relacionamento.setSubPapel(new PapelPessoa());
		
		programa = new Programa();
		ies = new InstituicaoEnsino();
	}
	
	public void loadRelacionamentoPessoa(){
		pessoa.setIdentificadorRegistrado(getIdentificador());
		pessoa.setAbreviatura(getAbreviatura());
		pessoa.setPrograma(getPrograma().getNome());
		pessoa.setInstituicaoEnsino(getIes());
		pessoa.setCategoria(getCategoria());
		getRelacionamento().getSubPapel().setPessoa(getPessoa());
	}
	
	public String getNomeIes(){
		return ValidatorUtil.isNotEmpty(getIes().getNmPessoa()) ? getIes().getNmPessoa() : "-";
	}
	
	public String getNomePrograma(){
		return getPrograma().getNome();
	}
	
	public String getNome(){
		return getPessoa().getNmPessoa();
	}
	
	public String getDocumento(){
		return getIdentificador().getTipoIdentificadorRegistrado().getDescricao() + " - " + getIdentificador().getNumeroIdentificadorRegistrado();
	}
	
	public String getNomeAbreviatura(){
		return getAbreviatura().getNmAbreviadoAbnt();
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public IdentificadorRegistrado getIdentificador() {
		return identificador;
	}

	public void setIdentificador(IdentificadorRegistrado identificador) {
		this.identificador = identificador;
	}

	public NomeAbnt getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(NomeAbnt abreviatura) {
		this.abreviatura = abreviatura;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + getRelacionamento().getId());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof RelacionamentoPessoa){
			if(getRelacionamento().getId() != 0)
				return ((RelacionamentoPessoa)obj).getId() == getRelacionamento().getId();
		}
		
		return false;
	}

	public boolean isExibirBtnVinculo() {
		return exibirBtnVinculo;
	}

	public void setExibirBtnVinculo(boolean exibirBtnVinculo) {
		this.exibirBtnVinculo = exibirBtnVinculo;
	}
	
}