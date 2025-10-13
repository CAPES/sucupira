package br.gov.capes.sucupira.gestaoppg.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.corporativo.dominio.GrauAcademico;

/**
 * Entidade que representa a modalidade do programa
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="programa_modalidade",schema="PPG_GESTAO")
public class ProgramaModalidade implements PersistDB{
	
	/** Constantes que indicam modalidade Acadêmico ou Profissional. */
	public final static long ACADEMICO = 1;
	public final static long PROFISSIONAL = 2;
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_PROGRAMA_MODALIDADE")
	private long id;
	
	/** Indica o nome do Programa */
	@Column(name="NM_PROGRAMA_MODALIDADE")
	private String nome;
	
	/** Indica a sigla do nome do Programa */
	@Column(name="SG_PROGRAMA_MODALIDADE")
	private char sigla;
	
	/** Construtor padrão */
	public ProgramaModalidade(){
		
	}
	
	public ProgramaModalidade(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public char getSigla() {
		return sigla;
	}

	public void setSigla(char sigla) {
		this.sigla = sigla;
	}
	
	/**
	 * Retorna o nome da modalidade
	 * 
	 * @param idModalidade
	 * @return
	 */
	static public String getNomeById(long idModalidade){
		if(idModalidade == 1){
			return "Acadêmico";
		}else if(idModalidade == 2){
			return "Profissional";
		}
		
		return "";
	}
	
	/**
	 * Recupera o tipo de modalidade
	 * 
	 * @param idGrauAcademico
	 * @param idModalidade
	 * @return
	 */
	public static boolean isGrauAcademicoModalidadeOk(long idGrauAcademico, long idModalidade){
		if(idModalidade == ACADEMICO){
			return (idGrauAcademico == GrauAcademico.MESTRADO_ACADEMICO || idGrauAcademico == GrauAcademico.DOUTORADO);
		}else if(idModalidade == PROFISSIONAL){
			return (idGrauAcademico == GrauAcademico.MESTRADO_PROFISSIONAL || idGrauAcademico == GrauAcademico.DOUTORADO_PROFISSIONAL);
		}
		
		return false;
	}
	
	public boolean isAcademica(){
		return id == ACADEMICO;
	}
	
	public boolean isProfissional(){
		return id == PROFISSIONAL;
	}
	
	/**
	 * Retorna a sigla da modalidade
	 * 
	 * @param idModalidade
	 * @return
	 */
	public String getSiglaModalidade (Long idModalidade){
		if(idModalidade == ProgramaModalidade.ACADEMICO)
			return "Aca.";
		else{
			if(idModalidade == ProgramaModalidade.PROFISSIONAL)
				return "Prof.";
		}
		return null;
	}
	
	static public long getModalidadeDestino(long idModalidadeOrigem) {
		if (idModalidadeOrigem == ACADEMICO)
			return PROFISSIONAL;
		return ACADEMICO;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ProgramaModalidade other = (ProgramaModalidade) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
}