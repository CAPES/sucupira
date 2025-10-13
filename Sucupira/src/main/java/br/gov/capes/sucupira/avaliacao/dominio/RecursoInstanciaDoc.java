package br.gov.capes.sucupira.avaliacao.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.corporativo.dominio.TipoDocumento;

@Entity
@Table(schema="PPG_AVALIACAO",name="RECURSO_INSTANCIA_DOC")
public class RecursoInstanciaDoc implements EntidadeArquivo {
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;
	
	public static final long TIPO_DOCUMENTO = TipoDocumento.RECURSO_INSTANCIA_SUPERIOR_PPG;
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RECURSO_INSTANCIA_DOC", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RECURSO_INSTANCIA_DOC",nullable=false)
	private long id;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_RECURSO_INSTANCIA_SUPERIOR")
	private RecursoInstanciaSuperior recurso;
	
	@Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
	@Transient
	private Arquivo arquivo;
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RecursoInstanciaDoc other = (RecursoInstanciaDoc) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public RecursoInstanciaSuperior getRecurso() {
		return recurso;
	}

	public void setRecurso(RecursoInstanciaSuperior recurso) {
		this.recurso = recurso;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public static long getTamanhoMaximoArquivoByte() {
		return TAMANHO_MAXIMO_ARQUIVO_BYTE;
	}

	public static long getTipoDocumento() {
		return TIPO_DOCUMENTO;
	}

	@Override
	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO_ARQUIVO_BYTE;
	}

	@Override
	public void setLimiteArquivo(Long limite) {		
		// Auto-generated method stub
	}
	
	
}
