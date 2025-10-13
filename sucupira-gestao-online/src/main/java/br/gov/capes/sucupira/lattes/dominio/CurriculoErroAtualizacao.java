package br.gov.capes.sucupira.lattes.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.Pessoa;

/**
 * 
 * Entidade que armazena os erros causados ao tentar atualizar um currículo Lattes.
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name = "CURRICULO_ERRO_ATUALIZACAO", schema = "PPG_INTEGRACAO_LATTES")
public class CurriculoErroAtualizacao implements PersistDB{
	
	public final static String SEM_IDENTIFICADOR = "SEM IDENTIFICADOR";
	public final static String ERRO_BUSCAR_IDENTIFICADOR = "ERRO AO BUSCAR IDENTIFICADOR";
	public final static String IDENTIFICADOR_INCORRETO = "IDENTIFICADOR INCORRETO";
	public final static String VERIFICACAO_DATA = "ERRO AO VERIFICAR DATA";
	public final static String ATUALIZACAO_CURRICULO = "ERRO AO ATUALIZAR CURRICULO";
	public final static String ATUALIZACAO_INDIVIDUAL = "ERRO AO ATUALIZAR INDIVIDUALMENTE";
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_INTEGRACAO_LATTES.SQ_CURRICULO_ERRO_ATUALIZACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_CURRICULO_ERRO_ATUALIZACAO")
	private long id;
	
	/** Data e hora que o erro ocorreu */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ERRO")
	private Date dataErro;
	
	/** Pessoa dona do currículo */
	@ManyToOne
	@JoinColumn(name="id_pessoa")
	private Pessoa pessoa;
	
	@Column(name="MOTIVO_ERRO")
	private String motivo;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica quantos erros esta pessoa tem atualmente na tabela */
	@Transient
	private int quantidade;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getDataErro() {
		return dataErro;
	}

	public void setDataErro(Date dataErro) {
		this.dataErro = dataErro;
	}

	public String getDataErroFormatada() {
		
		if (dataErro != null)
			return CalendarUtil.format(dataErro, "dd/MM/yyy HH:mm");
		
		return "";
	}

	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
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

	public int getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(int quantidade) {
		this.quantidade = quantidade;
	}
	
	
	
}
