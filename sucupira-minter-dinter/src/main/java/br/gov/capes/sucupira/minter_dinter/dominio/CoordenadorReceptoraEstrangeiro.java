package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pais;

/**
 * Entidade que representa o coordenador na ies receptora, no caso de ser uma pessoa estrangeira 
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name = "COORDENADOR_IES_RECEPTORA_ESTR", schema = "ppg_minter_dinter")
public class CoordenadorReceptoraEstrangeiro implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_MINTER_DINTER.SQ_COORD_IES_RECEPTORA_ESTR", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_COORD_IES_RECEPTORA_ESTR")
	private long id;

	/** País do coordenador */
	@ManyToOne
	@JoinColumn(name="ID_PAIS_COORDENADOR")
	private Pais pais;
	
	/** Projeto minter/dinter no qual o coordenador está vinculado */
	@ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter projeto;
	
	/** Guarda o número do identificador registrado */
	@Column(name = "DS_IDENTIF_REGIST_COORDENADOR")
	private String nrDocumento;
	
	/** Nome do coordenador */
	@Column(name = "NM_COORDENADOR")
	private String nome;
	
	/** E-mail do coordenador */
	@Column(name = "DS_EMAIL_COORDENADOR")
	private String email;
	
	/** Endereço do coordenador */
	@Column(name = "DS_ENDERECO_COORDENADOR")
	private String endereco;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public PropostaMinterDinter getProjeto() {
		return projeto;
	}

	public void setProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}

	public String getNrDocumento() {
		return nrDocumento;
	}

	public void setNrDocumento(String nrDocumento) {
		this.nrDocumento = nrDocumento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEndereco() {
		return endereco;
	}

	public void setEndereco(String endereco) {
		this.endereco = endereco;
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

	
	
}
