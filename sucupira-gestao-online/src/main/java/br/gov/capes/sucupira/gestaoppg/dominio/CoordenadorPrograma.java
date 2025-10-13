package br.gov.capes.sucupira.gestaoppg.dominio;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoProgramaIES;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Entidade que representa o coordenador do programa
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="relacionamento_programa_ies",schema="corporativo")
public class CoordenadorPrograma extends RelacionamentoProgramaIES implements CoordenadorProgramaAdapter{
	
	public static final String SIT_ATIVO = "A";
	
	public static final String SIT_INATIVO = "I";
	
	/** Representa o programa de pós-graduação */
	@Transient
	protected Programa programa;
	
	/** Transient que busca um programa de pós-graduação da instituição de ensino */
	@Transient
	private ProgramaInstituicaoEnsino programaIes;
	
	/** Transient que indica os programas que o coordenador está responsável */
	@Transient
	private List<ProgramaInstituicaoEnsinoAdapter> programasIes;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoa;
	
	/**
	 * Construtor
	 */
	public CoordenadorPrograma(){
		inicializaDados();
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		relacionamento = new RelacionamentoPessoa();
		relacionamento.setSubPapel(new PapelPessoa());
		relacionamento.getSubPapel().setTipoPapel(new TipoPapelPessoa());
		relacionamento.getSubPapel().setPessoa(new PessoaFisica());
		programa = new Programa();
		
		sicaBolsaPessoa = new SicaBolsaPessoa();
		sicaBolsaPessoa.inicializaDados();
	}
	
	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(ProgramaAdapter programa) {
		this.programa = (Programa) programa;
	}
	
	public Pessoa getPessoa(){
		return getRelacionamento().getSubPapel().getPessoa();
	}
	
	public PessoaFisica getPessoaFisica(){
		return (PessoaFisica)getRelacionamento().getSubPapel().getPessoa();
	}
	
	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}
	
	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = (ProgramaInstituicaoEnsino) programaIes;
	}
	
	public List<ProgramaInstituicaoEnsinoAdapter> getProgramasIes() {
		return programasIes;
	}
	
	public void setProgramasIes(List<ProgramaInstituicaoEnsinoAdapter> programasIes) {
		this.programasIes = programasIes;
	}

	public SicaBolsaPessoa getSicaBolsaPessoa() {
		return sicaBolsaPessoa;
	}

	public void setSicaBolsaPessoa(SicaBolsaPessoa sicaBolsaPessoa) {
		this.sicaBolsaPessoa = sicaBolsaPessoa;
	}
	
}