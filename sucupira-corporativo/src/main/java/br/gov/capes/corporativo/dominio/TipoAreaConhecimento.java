package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Esta entidade armazena os tipos de Área de Conhecimento
 * 
 * @author Igor Linnik
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_area_conhecimento",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoAreaConhecimento implements PersistDB {
	
	/** Constante que indica a Grande Área */
	public final static long GRANDE_AREA = 1;
	
	/** Constante que indica a Área */
	public final static long AREA = 2;
	
	/** Constante que indica a Sub-Área */
	public final static long SUB_AREA = 3;
	
	/** Constante que indica a especialidade */
	public final static long ESPECIALIDADE = 4;

	/** Chave Primária */
	@Id
	@Column(name="id_tipo_area_conhecimento")
	private long id;

	/** Armazena o nome do tipo em questão */
	@Column(name="NM_TIPO_AREA_CONHECIMENTO")
	private String denominacao;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}
	
	/**
	 * Indica que é uma grande área
	 * 
	 * @return
	 */
	public boolean isGrandeArea(){
		return id == GRANDE_AREA;
	}
	
	/**
	 * Indica que é uma Área
	 * 
	 * @return
	 */
	public boolean isArea(){
		return id == AREA;
	}
	
	/**
	 * Indica que é uma Sub Área
	 * 
	 * @return
	 */
	public boolean isSubArea(){
		return id == SUB_AREA;
	}
	
	/**
	 * Indica que é uma especialidade
	 * 
	 * @return
	 */
	public boolean isEspecialidade(){
		return id == ESPECIALIDADE;
	}
	
	@Override
	public String toString(){
		if(denominacao != null && !denominacao.isEmpty())
			return denominacao;
		else
			return "";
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
}
