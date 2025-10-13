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
 * Entidade que representa qual o tipo de instituição de ensino
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_instituicao",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoInstituicao implements PersistDB, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.TipoInstituicao>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tipo_instituicao")
	private long id;
	
	/** Descrição da instituição */
	@Column(name="ds_tipo_instituicao")
	private String descricao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
	public void dtoToDominio(
			br.gov.capes.cadastropessoas.modelo.TipoInstituicao dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		this.setDescricao(dto.getNome());
		
	}

	@Override
	public void dominioToDto(
			br.gov.capes.cadastropessoas.modelo.TipoInstituicao dto) {
		if(this.getId() > 0)
			dto.setId(this.getId());
		dto.setNome(this.getDescricao());
		
	}
}
