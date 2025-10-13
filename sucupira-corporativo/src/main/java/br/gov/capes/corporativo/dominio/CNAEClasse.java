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
import br.gov.capes.cadastropessoas.modelo.ClasseCNAE;

/**
 * Entidade responsável por representar a classe CNAE
 * (CNAE - Classificação Nacional de Atividades Econômicas)
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="cnae_classe", schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class CNAEClasse implements PersistDB, DominioServicoPessoa<ClasseCNAE>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_classe_cnae")
	private long id;
	
	/** Código da Classe CNAE */
	@Column(name="cd_classe_cnae")
	private String cdClasseCNAE;
	
	/** Nome da Classe CNAE */
	@Column(name="nm_classe_cnae")
	private String nmClasseCNAE;
	
	public long getId(){
		return id;
	}
	
	public void setId(long id){
		this.id = id;
	}

	public String getCdClasseCNAE() {
		return cdClasseCNAE;
	}

	public void setCdClasseCNAE(String cdClasseCNAE) {
		this.cdClasseCNAE = cdClasseCNAE;
	}

	public String getNmClasseCNAE() {
		return nmClasseCNAE;
	}

	public void setNmClasseCNAE(String nmClasseCNAE) {
		this.nmClasseCNAE = nmClasseCNAE;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {		
		return null;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return null;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
	}

	@Override
	public void dtoToDominio(ClasseCNAE dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		
		this.setCdClasseCNAE(dto.getCodigo());
		this.setNmClasseCNAE(dto.getNome());
		
	}

	@Override
	public void dominioToDto(ClasseCNAE dto) {
		if(this.getId() != 0)
			dto.setId(this.getId());
		dto.setCodigo(this.getCdClasseCNAE());
		dto.setNome(nmClasseCNAE);
		
	}
	
}
