package br.gov.capes.eleicao.dominio;

import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class DadosPessoaElegivel {
	
	private RelacionamentoPessoa relacionamento;
	
	private String identificador;
	
	private Programa programa;
	
	private InstituicaoEnsino ies;
	
	private Docente docente;
	
	private String categoriaDocente;
	
	public DadosPessoaElegivel(){
		inicializaDados();
	}
	
	public void inicializaDados(){
		relacionamento = new RelacionamentoPessoa();
		programa = new Programa();
		ies = new InstituicaoEnsino();
		docente = new Docente();
		identificador = new String();
		categoriaDocente = new String();
	}
	
	public String getDescricao(){
		return "(" + programa.getNome() + " - " + programa.getCodigo() + ")";
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public String getIdentificador() {
		return identificador;
	}

	public void setIdentificador(String identificador) {
		this.identificador = identificador;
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

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public String getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(String categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

}
