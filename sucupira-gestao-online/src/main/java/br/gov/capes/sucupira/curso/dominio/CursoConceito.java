package br.gov.capes.sucupira.curso.dominio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.faces.model.SelectItem;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade que relacionada um curso com o seu conceito.
 * 
 * @author Jusabe Samuel
 */
@Entity
@Table(name="curso_conceito", schema="curso")
public class CursoConceito implements PersistDBLog{

	
	public static final List<Character> CONCEITOS_PERMITIDOS = new ArrayList<Character>(Arrays.asList('1', '2', '3', '4', '5', '6', '7', 'A'));
	
	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "curso.sq_curso_conceito", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_curso_conceito")
	private long id;
	
	/** Representa o programa que o curso é associado */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o curso que possui o conceito */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_curso")
	private Curso curso;
	
	/** Origem da criação do conceito */
	@Column(name="ds_origem_conceito")
	private String origemConceito;
	
	/** Número do conceito */
	@Column(name="cs_conceito")
	private String csConceito;
	
	/** Ano base que o conceito foi concebido */
	@Column(name="an_base")
	private int anoBase;
	
	/** Data de cadastro do conceito. O ano da data deve obedecer o ano base. */
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Cria uma lista dos conceitos para ser populado por um comboBox
	 * @return
	 */
	public static List<SelectItem> getAllComboCursoConceito() {
		List<SelectItem> conceitos = new ArrayList<SelectItem>();
		
		for(Character con: CONCEITOS_PERMITIDOS)
			conceitos.add(new SelectItem("" + con, "" + (con)));

		return conceitos;
	}
	
	public static List<SelectItem> getComboCursoConceitoAvaliacao(){
		List<SelectItem> conceitos = new ArrayList<SelectItem>();
		
		for(Character con: CONCEITOS_PERMITIDOS) {
			if(!con.equals('A'))
				conceitos.add(new SelectItem("" + con, "" + (con)));
		}

		return conceitos;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
	}

	public String getOrigemConceito() {
		return origemConceito;
	}

	public void setOrigemConceito(String origemConceito) {
		this.origemConceito = origemConceito;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null){
			return false;
		}
		
		if(obj instanceof CursoConceito){
			return ((CursoConceito)obj).getId() == this.getId();
		}
		
		return false;
	}

	public String getCsConceito() {
		return csConceito;
	}
	
	public void setCsConceito(String csConceito) {
		this.csConceito = csConceito;
	}
	
	public int getNrConceito(){
		return this.csConceito.equals("A") ? -1 : Integer.parseInt(this.csConceito);
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}
	
}
