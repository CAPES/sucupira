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
 * Entidade que representa a etnia da Pessoa
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="RACA_COR",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class RacaCor implements PersistDB, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.RacaCor>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_raca_cor")
	private long id;
	
	/** Nome */
	@Column(name="nm_cor",columnDefinition="char")
	private String nome;
	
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

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		
		if (obj instanceof RacaCor)
			return ((RacaCor) obj).getId() == this.id;
		
		return false;
	}
	
	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.RacaCor dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		this.setNome(dto.getNome());
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.RacaCor dto) {
		dto.setId(this.getId());
		dto.setNome(this.getNome());
		
	}
}
