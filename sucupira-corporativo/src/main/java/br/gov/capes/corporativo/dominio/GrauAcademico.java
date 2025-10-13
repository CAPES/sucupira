package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.ValidatorUtil;
/**
 * Entidade que representa o grau acadêmico
 * 
 * @author taeko
 *
 */
@Entity
@Table(name="grau_academico", schema="corporativo")
public class GrauAcademico implements PersistDB, Comparable<GrauAcademico> {
	
	/** Constante que indica o Bacharelado */
	public final static long BACHARELADO = 2;
	
	/** Constante que indica o Mestrado Acadêmico */
	public final static long MESTRADO_ACADEMICO = 27;
	
	/** Constante que indica o Doutorado */
	public final static long DOUTORADO = 28;
	
	/** Constante que indica o Mestrado Profissional */
	public final static long MESTRADO_PROFISSIONAL = 30;
	
	/** Contante que indica o Doutorado Profissional */
	public final static long DOUTORADO_PROFISSIONAL = 31;

	public final static long POS_DOC = 29;
	
	@Id
	@Column(name="id_grau_academico")
	private long id;
	
	@Column(name="cd_grau_academico")
	private Long codigo;
	
	@Column(name="nm_grau_academico")
	private String nome;
	
	@ManyToOne
	@JoinColumn(name="id_nivel_academico")
	private NivelAcademico nivelAcademico;
	
	@ManyToOne
	@JoinColumn(name="id_grupo_grau_academico")
	private GrupoGrauAcademico grupoGrauAcedemico;
	
	@Column(name="nr_ordem_hierarquia")
	private int ordemHierarquia;
	
	public GrauAcademico() {
		super();
	}
	
	public GrauAcademico(long id) {
		this.id = id;
	}
	
	public GrauAcademico(long id, String nome) {
		this.id = id;
		this.nome = nome;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Long getCodigo() {
		return codigo;
	}

	public void setCodigo(Long codigo) {
		this.codigo = codigo;
	}

	/**
	 * Método é depeciado para que seja usado o "getDenominacao", 
	 * pois todos os níveis de graduação serão mapeados para bacharelado
	 * @return
	 */
	@Deprecated
	public String getNome() {
		return nome;
	}
	
	/**
	 * Retorna a denominacao do grau academico
	 * @return
	 */
	public String getDenominacao(){
		if(id == 0)
			throw new IllegalStateException("Para obter a denominação é necessário preencher o ID do grau acadêmico.");
		
		if(isBacharelado()){
			return "Graduação";
		}else{
			return nome;
		}
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public NivelAcademico getNivelAcademico() {
		return nivelAcademico;
	}

	public void setNivelAcademico(NivelAcademico nivelAcademico) {
		this.nivelAcademico = nivelAcademico;
	}

	public GrupoGrauAcademico getGrupoGrauAcedemico() {
		return grupoGrauAcedemico;
	}

	public void setGrupoGrauAcedemico(GrupoGrauAcademico grupoGrauAcedemico) {
		this.grupoGrauAcedemico = grupoGrauAcedemico;
	}

	public int getOrdemHierarquia() {
		return ordemHierarquia;
	}

	public void setOrdemHierarquia(int ordemHierarquia) {
		this.ordemHierarquia = ordemHierarquia;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof GrauAcademico){
			if(this.getId() != 0)
				return ((GrauAcademico)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public int compareTo(GrauAcademico o) {
		Long id1 = new Long(this.id);
		Long id2 = new Long(o.getId());
		
		return id1.compareTo(id2);
	}
	
	@Override
	public String toString() {
		return nome;
	}
	
	public Character getIdentificadorLetra(){
		if (isDoutorado())
			return 'D';
		else if (isMestradoAcademico())
			return 'M';
		else if (isMestradoProfissional())
			return 'F';
		else if (isDoutoradoProfissional())
			return 'R';
		else
			return null;
	}
	
	public static String getDescricao(Long id){
		if(ValidatorUtil.isEmpty(id))
			return "";
		
		if(id == GrauAcademico.BACHARELADO)
			return "Bacharelado";
		else if(id == GrauAcademico.MESTRADO_ACADEMICO)
			return "Mestrado";
		else if(id == GrauAcademico.DOUTORADO)
			return "Doutorado";
		else if(id == GrauAcademico.MESTRADO_PROFISSIONAL)
			return "Mestrado Profissional";
		else if(id == GrauAcademico.DOUTORADO_PROFISSIONAL)
			return "Doutorado Profissional";
		return "";
	}
	
	public static String getSigla(Long id){
		if(ValidatorUtil.isEmpty(id))
			return "";

		else if(id == GrauAcademico.MESTRADO_ACADEMICO)
			return "ME";
		else if(id == GrauAcademico.DOUTORADO)
			return "DO";
		else if(id == GrauAcademico.MESTRADO_PROFISSIONAL)
			return "MP";
		else if(id == GrauAcademico.DOUTORADO_PROFISSIONAL)
			return "DP";
		return "";
	}
	
	/**
	 * Retorna os graus academicos de pós graduação
	 * @return
	 */
	public static List<GrauAcademico> getGrausPosGraduacao(){
		List<GrauAcademico> graus = new ArrayList<GrauAcademico>();
		graus.add(new GrauAcademico(MESTRADO_ACADEMICO));
		graus.add(new GrauAcademico(MESTRADO_PROFISSIONAL));
		graus.add(new GrauAcademico(DOUTORADO));
		graus.add(new GrauAcademico(DOUTORADO_PROFISSIONAL));
		return graus;
	}
	
	/**
	 * Retorna os graus academicos da titulação
	 * @return
	 */
	public static List<GrauAcademico> getGrausTitulacao(){
		List<GrauAcademico> graus = getGrausPosGraduacao();
		graus.add(new GrauAcademico(BACHARELADO));
		return graus;
	}
	
	public boolean isGraduacao(){
		return isBacharelado() || (ValidatorUtil.isNotEmpty(nivelAcademico) && nivelAcademico.isGraduacao());
	}
	
	public boolean isMestradoOrDoutorado(){
		return isMestradoAcademicoOrProfissional() || isDoutoradoAcademicoOrProfissional();
	}
	
	public boolean isMestradoAcademicoOrProfissional() {
		return isMestradoAcademico() || isMestradoProfissional();
	}
	
	public boolean isBacharelado() {
		return id == BACHARELADO;
	}
	
	public boolean isMestradoProfissional() {
		return id == MESTRADO_PROFISSIONAL;
	}

	public boolean isMestradoAcademico() {
		return id == MESTRADO_ACADEMICO;
	}

	public boolean isDoutorado() {
		return id == DOUTORADO;
	}

	public boolean isDoutoradoProfissional(){
		return id == DOUTORADO_PROFISSIONAL;
	}
	
	public boolean isDoutoradoAcademicoOrProfissional(){
		return isDoutorado() || isDoutoradoProfissional();
	}
	
	public boolean isGrauModalidadeAcademica(){
		return isMestradoAcademico() || isDoutorado();
	}
	
	public boolean isGrauModalidadeProfissional(){
		return isMestradoProfissional() || isDoutoradoProfissional();
		
	}
	
	public static GrauAcademico getGrauAcademico(long idGrauAcademico) {
		if(idGrauAcademico == MESTRADO_ACADEMICO)
			return new GrauAcademico(MESTRADO_PROFISSIONAL, getDescricao(MESTRADO_PROFISSIONAL));
		else if(idGrauAcademico == MESTRADO_PROFISSIONAL)
			return new GrauAcademico(MESTRADO_ACADEMICO, getDescricao(MESTRADO_ACADEMICO));
		else if(idGrauAcademico == DOUTORADO)
			return new GrauAcademico(DOUTORADO_PROFISSIONAL, getDescricao(DOUTORADO_PROFISSIONAL));
		else if(idGrauAcademico == DOUTORADO_PROFISSIONAL)
			return new GrauAcademico(DOUTORADO, getDescricao(DOUTORADO));
		else 
			return new GrauAcademico(BACHARELADO, getDescricao(BACHARELADO));
	}
}
