package br.gov.capes.sucupira.indicadores.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa o tipo de parâmetro de indicadores
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema = "ppg_painel_indicadores" , name = "tipo_parametro")
public class TipoParametro implements PersistDB{
	
	/** Constante que indica que o parâmetro é do tipo texto */
	public final static long TEXTO = 1;
	
	/** Constante que indica que o parâmetro é do tipo programa */
	public final static long PROGRAMA = 2;
	
	/** Constante que indica que o parâmetro é do tipo ies */
	public final static long IES = 3;
	
	/** Constante que indica que o parâmetro é do tipo área */
	public final static long AREA_AVALIACAO = 4;
	
	/** Constante que indica que o parâmetro é do tipo nivel */
	public final static long NIVEL = 5;
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_tipo_parametro", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_parametro")
	private long id;
	
	/** Indica o nome do tipo do parâmetro. */
	@Column(name="nm_tipo_parametro")
	private String nome;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public TipoParametro(long id) {
		this.id = id;
	}
	
	public TipoParametro() {
	
	}
	
	public String getNomeTipo(){
		if (id == TEXTO)
			return "Texto";
		else if (id == PROGRAMA)
			return "Programa";
		else if (id == IES)
			return "Instituição de Ensino";
		else if (id == AREA_AVALIACAO)
			return "Área de Avaliação";
		else if (id == NIVEL)
			return "Nível";
		else
			return "";
	}
	
	public boolean isTexto(){
		return id == TEXTO;
	}
	
	public boolean isPrograma(){
		return id == PROGRAMA;
	}
	
	public boolean isIes(){
		return id == IES;
	}
	
	public boolean isAreaAvaliacao(){
		return id == AREA_AVALIACAO;
	}
	
	public boolean isNivel(){
		return id == NIVEL;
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

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}
	
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	
}