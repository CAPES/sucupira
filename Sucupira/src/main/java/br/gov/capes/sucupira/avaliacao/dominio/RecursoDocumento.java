package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.List;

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

/**
 * Entidade responsável por armazenar os documentos anexados ao pedido de recurso.
 * <p>É composta do {@link Recurso} em questão, {@link TipoDocumento} e o identificador do documento retornado pelo Cadastro de Documento.</p>
 * 
 * @author taekob
 *
 */
@Entity
@Table(schema="PPG_AVALIACAO",name="RECURSO_DOCUMENTO")
public class RecursoDocumento implements EntidadeArquivo {

	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;
	
	public static final List<String> EXTENSOES_COMPATIVEIS = new ArrayList<String>(){
		{
			add("doc");add("docx");add("odt");add("pdf");
		}
	};
	
	public static final long TIPO_DOCUMENTO = TipoDocumento.OFICIO_SOLICITACAO_REVISAO_NOTA;
	
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RECURSO_DOCUMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RECURSO_DOCUMENTO",nullable=false)
	private long id;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_RECURSO")
	private Recurso recurso;
	
	@Column(name="TP_RECURSO_DOCUMENTO")
	private int tipoRecursoDocumento;
	
	@Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
	@Column(name="IN_EXIBIR_PORTAL_PUBLICO")
	private Boolean exibirPortalPublico;
	
	@Transient
	private Arquivo arquivo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Recurso getRecurso() {
		return recurso;
	}

	public void setRecurso(Recurso recurso) {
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

	public Long getLimiteArquivo() {
		return TAMANHO_MAXIMO_ARQUIVO_BYTE;
	}

	public void setLimiteArquivo(Long limite) {
	}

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
		RecursoDocumento other = (RecursoDocumento) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public Boolean getExibirPortalPublico() {
		return exibirPortalPublico;
	}

	public void setExibirPortalPublico(Boolean exibirPortalPublico) {
		this.exibirPortalPublico = exibirPortalPublico;
	}
	
	public String getTituloTipoRecursoDocumento() {
		return TipoRecursoDocumento.getTipoRecursoDocumento(tipoRecursoDocumento).getNome();
	}

	public int getTipoRecursoDocumento() {
		return tipoRecursoDocumento;
	}

	public void setTipoRecursoDocumento(int tipoRecursoDocumento) {
		this.tipoRecursoDocumento = tipoRecursoDocumento;
	}
}