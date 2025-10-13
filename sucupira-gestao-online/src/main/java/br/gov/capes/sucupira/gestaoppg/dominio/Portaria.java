package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.PortariaAdapter;

/**
 * Entidade que representa a portaria
 * 
 * @author Cristiano Alves
 *
 */
@Entity
@Table(name="PORTARIA",schema="ppg_gestao")
public class Portaria implements PortariaAdapter {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_portaria", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PORTARIA")
	private long id;
	
	/** Indica o assunto normativo da portaria */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_assunto_normativo")
	private AssuntoNormativo assuntoNormativo;
	
	/** Indica o tipo do assunto normativo da portaria */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_assunto_normativo")
	private TipoAssuntoNormativo tipoAssuntoNormativo;
	
	/** Indica a norma regulamentadora da portaria */
	@Column(name="NR_PORTARIA",columnDefinition="char")
	private String nrPortaria;
	
	/** Indica a descrição da portaria */
	@Column(name="DS_DESCRICAO")
	private String descricao;
	
	/** Indica a data da portaria */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_PORTARIA")
	private Date dataPortaria;
	
	/** Indica a data de publicação da portaria */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_PUBLICACAO")
	private Date dataPubicacao;
	
	/** Indica o endereço eletrônico da publicação da portaria */
	@Column(name="DS_URL_PORTARIA")
	private String urlPortaria;
	
	/** Indica uma observação sobre a portaria */
	@Lob
	@Column(name="DS_OBSERVACAO", columnDefinition="CLOB")
	private String observacao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Identificador do documento */
	@Column(name="ID_DOCUMENTO")
	private Long idDocumento;
	
	/** Representa o relacionamento da portaria com os seus detalhes */
	@OneToMany(mappedBy="portaria",fetch=FetchType.LAZY)
	private List<DetalhePortaria> detalhes;
	
	@Transient
	private String siglaIes;
	
	@Transient
	private String nomeInstituicaoEnsino;
	
	@Transient
	private Programa programa;
	
	/** Representa o arquivo */
	@Transient
	private Arquivo arquivo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNrPortaria() {
		return nrPortaria;
	}

	public void setNrPortaria(String nrPortaria) {
		this.nrPortaria = nrPortaria;
	}
	
	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataPortaria() {
		return dataPortaria;
	}

	public void setDataPortaria(Date dataPortaria) {
		this.dataPortaria = dataPortaria;
	}

	public Date getDataPubicacao() {
		return dataPubicacao;
	}

	public void setDataPubicacao(Date dataPubicacao) {
		this.dataPubicacao = dataPubicacao;
	}

	public String getUrlPortaria() {
		return urlPortaria;
	}

	public void setUrlPortaria(String urlPortaria) {
		this.urlPortaria = urlPortaria;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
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

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public List<DetalhePortaria> getDetalhes() {
		return detalhes;
	}

	public void setDetalhes(List<DetalhePortaria> detalhes) {
		this.detalhes = detalhes;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public AssuntoNormativo getAssuntoNormativo() {
		return assuntoNormativo;
	}

	public void setAssuntoNormativo(AssuntoNormativo assuntoNormativo) {
		this.assuntoNormativo = assuntoNormativo;
	}

	public TipoAssuntoNormativo getTipoAssuntoNormativo() {
		return tipoAssuntoNormativo;
	}

	public void setTipoAssuntoNormativo(TipoAssuntoNormativo tipoAssuntoNormativo) {
		this.tipoAssuntoNormativo = tipoAssuntoNormativo;
	}
	
	public String getNomeInstituicaoEnsino() {
		return nomeInstituicaoEnsino;
	}

	public void setNomeInstituicaoEnsino(String nomeInstituicaoEnsino) {
		this.nomeInstituicaoEnsino = nomeInstituicaoEnsino;
	}

	public String getSiglaIes() {
		return siglaIes;
	}

	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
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
		
		if(obj instanceof Portaria){
			if(this.getId() != 0)
				return ((Portaria)obj).getId() == this.getId();
		}
		return false;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
}