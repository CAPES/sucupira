package br.gov.capes.sucupira.coletaonline.dominio;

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
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Where;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * Entidade que representa um Formulário de Produção
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="formulario_producao", schema="ppg_online")
public class FormularioProducao implements PersistDBLog, ICloneable<FormularioProducao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_formulario_producao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_formulario_producao")
	private long id;
	
	/** Representa o nome do formulário de produção */
	@Column(name="NM_FORMULARIO_PRODUCAO")
	private String nome;
	
	/** Representa o tipo de produção no qual vai ser vinculado ao formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_producao")
	private TipoProducao tipo;
	
	/** Representa o sub tipo de produção no qual vai ser vinculado ao formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipo;
	
	/** Data de início de vigência do formulário de produção */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_inicio")
	private Date dataInicio;
	
	/** Ano de referência para identificação do formulário a ser preenchido */
	@Column(name = "an_referencia")
	private Integer anoReferencia;
	
	/** Data de fim da vigência do formulário de produção */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_fim")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa uma lista dos itens do formulário de produção */
	@OneToMany(mappedBy = "formulario", fetch= FetchType.LAZY)
	@Where(clause="in_ativo = 1 AND dh_exclusao IS NULL")
	@OrderBy("numeroOrdem ASC")
	private List<ItemFormularioProducao> itens;
	
	/** O formulário pode está vinculado a uma ou mais áreas de avaliação. Se não tiver vinculo com nenhuma área, ele servirá para todas */
	@Transient
	private List<AreaAvaliacao> areas;
	
	/** Representa uma coleção dos itens do formulário de produção */
	@Transient
	private Collection<ItemFormularioProducao> itensRemovidos;
	
	/**
	 * Construtor padrão
	 */
	public FormularioProducao(){
		tipo = new TipoProducao();
		subtipo = new SubtipoProducao();
		itens = new ArrayList<ItemFormularioProducao>();
	}
	
	@Override
	public FormularioProducao clone(){
		FormularioProducao formulario = CloneUtil.clone(this);
		formulario.tipo = CloneUtil.cloneCloneable(this.tipo);
		formulario.subtipo = CloneUtil.cloneCloneable(this.subtipo);
		formulario.itens = (List<ItemFormularioProducao>) CloneUtil.clone(this.itens);
		return formulario;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public TipoProducao getTipo() {
		return tipo;
	}

	public void setTipo(TipoProducao tipo) {
		this.tipo = tipo;
	}

	public SubtipoProducao getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(SubtipoProducao subtipo) {
		this.subtipo = subtipo;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public List<ItemFormularioProducao> getItens() {
		return itens;
	}

	public void setItens(List<ItemFormularioProducao> itens) {
		this.itens = itens;
	}

	public Collection<ItemFormularioProducao> getItensRemovidos() {
		return itensRemovidos;
	}

	public void setItensRemovidos(Collection<ItemFormularioProducao> itensRemovidos) {
		this.itensRemovidos = itensRemovidos;
	}
	
	/**
	 * Recupera a situação do formulário
	 * 
	 * @return
	 */
	public String getSituacao(){
		if(dataFim == null)
			return "ATIVO";
		else
			return "INATIVO";
	}
	
	public boolean isAtivo(){
		if(dataFim == null)
			return true;
		else
			return false;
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

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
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
		FormularioProducao other = (FormularioProducao) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public Integer getAnoReferencia() {
		return anoReferencia;
	}

	public void setAnoReferencia(Integer anoReferencia) {
		this.anoReferencia = anoReferencia;
	}
	
	/**
	 * Remove os itens condicionais que não estão sendo utilizados
	 */
	public void removerCondicionaisFalso() {
		List<ItemFormularioProducao> itensIgnorados = new ArrayList<ItemFormularioProducao>();
		for (ItemFormularioProducao item : getItens()) {
			if (!isMostrarItemCondicional(item)) {
				itensIgnorados.add(item);
			}
		}
		if (ValidatorUtil.isNotEmpty(itensIgnorados))
			getItens().removeAll(itensIgnorados);
	}
	
	public boolean isMostrarItemCondicional(ItemFormularioProducao item) {
		
		if (item == null)
			return false;			
		
		if(ValidatorUtil.isEmpty(item.getIdItemCondicional()) || ValidatorUtil.isEmpty(item.getValorItemCondicional()))
			return true;
		
		if(ValidatorUtil.isNotEmpty(item.getIdItemCondicional())) {
			for(ItemFormularioProducao i : getItens()) {
				if(item.getIdItemCondicional() == i.getId()) {
					try {
						Long valor = Long.parseLong(item.getValorItemCondicional());
						return valor == i.getIdValor();
					} catch (Exception e) {
						if(item.getValorItemCondicional().equals(i.getValor()))
							return true;						
						return false;
					}
				}
			}
		}
		
		return false;
	}

}
