package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.cadastropessoas.modelo.ClasseCNAE;
import br.gov.capes.cadastropessoas.modelo.SubClasseCNAE;

/**
 * Entidade responsável por representar uma subclasse CNAE
 * (CNAE - Classificação Nacional de Atividades Econômicas)
 * 
 * @author Mário Melo
 *
 */

@Entity
@Table(name="cnae_subclasse", schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class CNAESubClasse implements PersistDB, DominioServicoPessoa<SubClasseCNAE>{

	/** Identificador da entidade */
	@Id
	@Column(name="id_subclasse_cnae")
	private long id;
	
	/** Representa a classe CNAE */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_classe_cnae")
	private CNAEClasse cnaeClasse;
	
	/** Indica o código da Sub classe CNAE */
	@Column(name="cd_subclasse_cnae")
	private String cdSubClasseCNAE;
	
	/** Nome da sub classe CNAE */
	@Column(name="nm_subclasse_cnae")
	private String nmSubClasseCNAE;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public CNAEClasse getCnaeClasse() {
		return cnaeClasse;
	}

	public void setCnaeClasse(CNAEClasse cnaeClasse) {
		this.cnaeClasse = cnaeClasse;
	}

	public String getCdSubClasseCNAE() {
		return cdSubClasseCNAE;
	}

	public void setCdSubClasseCNAE(String cdSubClasseCNAE) {
		this.cdSubClasseCNAE = cdSubClasseCNAE;
	}

	public String getNmSubClasseCNAE() {
		return nmSubClasseCNAE;
	}

	public void setNmSubClasseCNAE(String nmSubClasseCNAE) {
		this.nmSubClasseCNAE = nmSubClasseCNAE;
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
	public void dtoToDominio(SubClasseCNAE dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		this.setCdSubClasseCNAE(dto.getCodigo());
		this.setNmSubClasseCNAE(dto.getNome());
		
		if(dto.getClass() != null){
			this.setCnaeClasse(new CNAEClasse());
			this.getCnaeClasse().dtoToDominio(dto.getClasse());
		}
			
	}

	@Override
	public void dominioToDto(SubClasseCNAE dto) {
		if(this.getId() != 0)
			dto.setId(this.getId());
		
		dto.setCodigo(this.getCdSubClasseCNAE());
		dto.setNome(this.getNmSubClasseCNAE());
		
		if(this.getCnaeClasse() != null){
			dto.setClasse(new ClasseCNAE());
			this.getCnaeClasse().dominioToDto(dto.getClasse());
		}
		
	}
	
}
