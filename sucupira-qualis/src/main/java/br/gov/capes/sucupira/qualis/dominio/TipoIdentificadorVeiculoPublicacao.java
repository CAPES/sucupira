package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;

/**
 * Representa os tipos de identificadores utilizados pelo Qualis.
 * Refere-se a livros, publicações, documentos, dentre outros.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tipo_identificador_veiculo", schema="ppg_qualis")
public class TipoIdentificadorVeiculoPublicacao implements TipoIdentificadorVeiculoPublicacaoAdapter {
	
	public static final int ISSN = 1;
	
	public static final int ISBN = 2;
	
	public static final int DOID = 3;
	
	public static final int CDU = 4;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tipo_identificador")
	private long id;
	
	@Column(name="sg_tipo_identificador")
	private String sigla;
	
	@Column(name="ds_tipo_identificador")
	private String descricao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public TipoIdentificadorVeiculoPublicacao(){
		
	}
	
	public TipoIdentificadorVeiculoPublicacao(Integer id){
		this.id = id;
	}
	
	public boolean isIssn() {
		return id == ISSN;
	}
	
	public boolean isIsbn() {
		return id == ISBN;
	}
	
	public boolean isDoid() {
		return id == DOID;
	}

	public boolean isCdu() {
		return id == CDU;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
		
		if(obj instanceof TipoIdentificadorVeiculoPublicacao){
			if(this.getId() != 0)
				return ((TipoIdentificadorVeiculoPublicacao)obj).getId() == this.getId();
		}
		return false;
	}

	public int getISSN() {
		return ISSN;
	}

	public int getISBN() {
		return ISBN;
	}

	public int getDOID() {
		return DOID;
	}

	public int getCDU() {
		return CDU;
	}
	
}