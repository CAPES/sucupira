package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Entidade que representa a situação da proposta Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Entity
@Table(schema = "ppg_minter_dinter", name = "situacao_prop_minter_dinter")
public class PropostaSituacaoMinterDinter implements PersistDBLog,Comparable<PropostaSituacaoMinterDinter>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.sq_prop_sit_minter_dinter", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_situacao_prop_minter_dinter")
	private long id;
	
	/** Representa a proposta Minter/Dinter */
	@ManyToOne
	@JoinColumn(name = "id_proposta_minter_dinter")
	private PropostaMinterDinter proposta;
	
	/** Representa a situação do tipo de proposta */
	@ManyToOne
	@JoinColumn(name="id_prop_tp_situacao")
	private TipoSituacaoProjeto tipo;
	
	/** Representa a pessoa física */
	@ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoa;
	
	/** Indica a descrição da proposta */
	@Lob
	@Column(name="ds_prop_situacao",columnDefinition = "clob")
	private String descricao;
	
	/** Representa a data de cadastro da proposta */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Indica o usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	@Column(name="id_documento")
	private Long idDocumento;

	/** Armazena o arquivo anexado */
	@Transient
	private Arquivo arquivo;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
	}

	public TipoSituacaoProjeto getTipo() {
		return tipo;
	}

	public void setTipo(TipoSituacaoProjeto tipo) {
		this.tipo = tipo;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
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
		
		if(obj instanceof PropostaSituacaoMinterDinter){
			if(this.getId() != 0)
				return ((PropostaSituacaoMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int compareTo(PropostaSituacaoMinterDinter o) {
		return dataCadastro.compareTo(o.getDataCadastro());
	}
	
}