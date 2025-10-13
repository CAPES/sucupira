package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.cadastropessoas.modelo.FinalidadeEndereco;

/**
 * Entidade que representa a finalidade do endereço
 * 
 * @author Mário Melo, Thiago Adelino
 */
@Entity
@Table(name="tipo_finalidade_endereco",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoFinalidadeEndereco implements DominioServicoPessoa<FinalidadeEndereco> {
	
	/** Indica qual o tipo de endereço */
	public static final long COMERCIAL = 1;
	public static final long RESIDENCIAL = 2;
	public static final long COBRANCA = 3;
	public static final long CONTATO = 5;
	public static final long URL_LATTES = 6;
	public static final long URL_FREIRE = 7;
	public static final long REFERENCIA_PROGRAMA = 8;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_tipo_finalidade_endereco")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_finalidade_endereco")
	private long id;
	
	/** Código da finalidade de endereço */
	@Column(name="cd_finalidade_endereco",columnDefinition="char")
	private String cdFinalidadeEndereco;
	
	/** Finalidade do endereço */
	@Column(name="ds_finalidade_endereco")
	private String dsFinalidadeEndereco;
	
	/**
	 * Construtor
	 */
	public TipoFinalidadeEndereco(){
		
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 */
	public TipoFinalidadeEndereco(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getCdFinalidadeEndereco() {
		return cdFinalidadeEndereco;
	}

	public void setCdFinalidadeEndereco(String cdFinalidadeEndereco) {
		this.cdFinalidadeEndereco = cdFinalidadeEndereco;
	}

	public String getDsFinalidadeEndereco() {
		return dsFinalidadeEndereco;
	}

	public void setDsFinalidadeEndereco(String dsFinalidadeEndereco) {
		this.dsFinalidadeEndereco = dsFinalidadeEndereco;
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
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoFinalidadeEndereco){
			if(this.getId() != 0)
				return ((TipoFinalidadeEndereco)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public void dtoToDominio(FinalidadeEndereco finaldiadeDTO) {
		this.setCdFinalidadeEndereco(finaldiadeDTO.getCodigoFinalidadeEndereco());
		if(finaldiadeDTO.getId() != null){
			this.setId(finaldiadeDTO.getId());
		}
		this.setDsFinalidadeEndereco(finaldiadeDTO.getDescricaoFinalidadeEndereco());
	}

	@Override
	public void dominioToDto(FinalidadeEndereco finaldiadeDTO) {
		finaldiadeDTO.setCodigoFinalidadeEndereco(this.getCdFinalidadeEndereco());
		finaldiadeDTO.setDescricaoFinalidadeEndereco(this.getDsFinalidadeEndereco());
		if(this.getId() > 0){
			finaldiadeDTO.setId(this.getId());
		}
	}
}
