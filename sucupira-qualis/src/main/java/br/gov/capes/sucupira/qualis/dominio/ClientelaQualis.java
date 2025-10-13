package br.gov.capes.sucupira.qualis.dominio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Representa uma clientela do Qualis.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="clientela_qualis",schema="ppg_qualis")
public class ClientelaQualis implements PersistDBLog, ICloneable<ClientelaQualis>{
	
	/** Identificador da entidade. */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_clientela_qualis", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_clientela_qualis")
	private long id;
	
	/** Representa o evento de classificação. */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_evento_classificacao")
	private EventoClassificacao evento;
	
	/** Representa a área de avaliação. */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao area;
	
	/** Data de início da clientela do qualis. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_inicio_clientela")
	private Date dataInicial;
	
	/** Data de fim da clientela do qualis. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim_clientela")
	private Date dataFinal;
	
	/** Indica o evento do SAE que a clientela está associada. */
	@Column(name = "id_evento_sae")
	private Long idEventoSAE;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa a comissão da clientela do qualis. */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="clientela")
	private Collection<ComissaoClientelaQualis> comissao;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public Long getIdEventoSAE() {
		return idEventoSAE;
	}

	public void setIdEventoSAE(Long idEventoSAE) {
		this.idEventoSAE = idEventoSAE;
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

	public Collection<ComissaoClientelaQualis> getComissao() {
		return comissao;
	}
	
	public List<RelacionamentoPessoa> getRelacionamentosComissao() {
		List<RelacionamentoPessoa> relacionamentos = new ArrayList<RelacionamentoPessoa>();
		for(ComissaoClientelaQualis c : comissao)
			relacionamentos.add(c.getRelacionamento());
		return relacionamentos;
	}

	public void setComissao(Collection<ComissaoClientelaQualis> comissao) {
		this.comissao = comissao;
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
		
		if(obj instanceof ClientelaQualis){
			if(this.getId() != 0)
				return ((ClientelaQualis)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public ClientelaQualis clone(){
		ClientelaQualis clientela = CloneUtil.clone(this);
		clientela.evento = CloneUtil.cloneCloneable(this.evento);
		clientela.area = CloneUtil.clone(this.area);
		clientela.comissao = CloneUtil.cloneCloneable(this.comissao);
		return clientela;
	}
	
}