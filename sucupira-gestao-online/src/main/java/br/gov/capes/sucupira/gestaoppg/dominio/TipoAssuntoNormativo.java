package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;

/**
 * Entidade que representa o tipo do assunto normativo da portaria
 * @author Jusabe Samuel
 */
@Entity
@Table(name="tp_assunto_normativo",schema="ppg_gestao")
public class TipoAssuntoNormativo implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_tp_assunto_normativo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tp_assunto_normativo")
	private long id;
	
	/** Indica o nome do tipo do assunto da portaria */
	@Column(name="nm_tp_assunto_normativo")
	private String nome;
	
	/** Indica a descrição de um tipo assunto normativo */
	@Column(name="ds_descricao")
	private String descricao;
	
	/** Indica se o assunto está ativo ou não */
	@Column(name="in_ativo")
	private boolean inAtivo;

	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public TipoAssuntoNormativo(){
		
	}
	
	public TipoAssuntoNormativo(long id, String nome, String descricao, boolean inAtivo) {
		super();
		this.id = id;
		this.nome = nome;
		this.descricao = descricao;
		this.inAtivo = inAtivo;
	}
	
	public String getDescricaoSituacao(){
		return inAtivo ? "Ativo" : "Inativo";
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public boolean isInAtivo() {
		return inAtivo;
	}

	public void setInAtivo(boolean inAtivo) {
		this.inAtivo = inAtivo;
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
		if(obj == null)
			return false;
		
		if(obj instanceof Discente){
			if(this.getId() != 0)
				return ((TipoAssuntoNormativo)obj).getId() == this.getId();
		}
		return false;
	}
	
}
