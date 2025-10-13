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
 * Entidade que representa o tipo de situaÃ§Ã£o de indicadores
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema = "ppg_painel_indicadores" , name = "tipo_situacao_indicador")
public class TipoSituacaoIndicador implements PersistDB {
	
	/** Constante que indica que a situaÃ§Ã£o estÃ¡ pendente de publicaÃ§Ã£o */
	public final static long PENDENTE_PUBLICACAO = 1;
	
	/** Constante que indica que a situaÃ§Ã£o estÃ¡ publicado */
	public final static long PUBLICADO = 2;
	
	/** Constante que indica que a situaÃ§Ã£o estÃ¡ estornado */
	public final static long ESTORNADO = 3;
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_painel_indicadores.sq_tipo_situacao_indicador", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_situacao_indicador")
	private long id;
	
	/** Indica o nome do tipo do parÃ¢metro. */
	@Column(name="nm_tipo_situacao")
	private String nome;
	
	/** UsuÃ¡rio que realizou a Ãºltima alteraÃ§Ã£o. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da Ãºltima alteraÃ§Ã£o. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	
	public TipoSituacaoIndicador(long id) {
		this.id = id;
	}

	public TipoSituacaoIndicador() {		
	}
	
	public String getNomeDescricao(){
		if (id == PENDENTE_PUBLICACAO)
			return "Pendente de PublicaÃ§Ã£o";
		if (id == PUBLICADO)
			return "Publicado";
		if (id == ESTORNADO)
			return "Estornado";
		return "";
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
