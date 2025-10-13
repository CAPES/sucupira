package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Indica os consultores que estão presentes nas clientelas.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="comissao_clientela_qualis",schema="ppg_qualis")
public class ComissaoClientelaQualis implements PersistDBLog, ICloneable<ComissaoClientelaQualis>{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_comissao_clientela_qualis", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_comissao_clientela_qualis")
	private long id;
	
	/** Representa a clientela do qualis. */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_clientela_qualis")
	private ClientelaQualis clientela;
	
	/** Representa o relacionamento pessoa. */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	@Column(name="in_clientela")
	private boolean acessoClientela;
	
	@Column(name="in_acesso")
	private boolean acesso;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		clientela = new ClientelaQualis();
		relacionamento = new RelacionamentoPessoa();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ClientelaQualis getClientela() {
		return clientela;
	}

	public void setClientela(ClientelaQualis clientela) {
		this.clientela = clientela;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public boolean isAcessoClientela() {
		return acessoClientela;
	}

	public void setAcessoClientela(boolean acessoClientela) {
		this.acessoClientela = acessoClientela;
	}

	public boolean isAcesso() {
		return acesso;
	}

	public void setAcesso(boolean acesso) {
		this.acesso = acesso;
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
		
		if(obj instanceof ComissaoClientelaQualis){
			if(this.getId() != 0)
				return ((ComissaoClientelaQualis)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public ComissaoClientelaQualis clone(){
		ComissaoClientelaQualis comissao = CloneUtil.clone(this);
		comissao.clientela = CloneUtil.cloneCloneable(this.clientela);
		comissao.relacionamento = CloneUtil.cloneCloneable(this.relacionamento);
		return comissao;
	}
	
}