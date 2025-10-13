package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Representa um item a ser preenchido pelos coordenadores de programa de pós graduação
 * 
 * @author Bernardo Souza
 *
 */
@Entity
@Table(name="metadados_programa",schema="ppg_online")
public class MetadadosPrograma implements PersistDBLog, ICloneable<MetadadosPrograma> {

	/** Chave primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_METADADOS_PROGRAMA", allocationSize=1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_metadados_programa")
	private long id;
	
	/** Descrição textual do item */
	@Column(name="nm_metadados_programa")
	private String nmItemPropostaPrograma;
	
	/** Texto de ajuda para o quesito */
	@Column(name="tx_ajuda")
	private String textoAjuda;
	
	/** Ordem de apresentação do item para preenchimento */
	@Column(name="nr_ordem_apresentacao")
	private long nrOrdemApresentacao;
	
	/** Detalhes associados a entidade */
	@OneToMany(mappedBy="metadadoPrograma", fetch=FetchType.LAZY)
	private List<DetalheMetadadoPrograma> detalhesMetadadoPrograma;
	
	/** Itens Avancados associados a entidade */
	@OneToMany(mappedBy="metadado", fetch=FetchType.LAZY)
	private List<ItemFormularioDinamico> itens;
	
	/** Data de cadastro da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dhInicio;

	/** Data de remoção da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o formulário associado ao metadado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_form_metadados_programa")
	private FormularioMetadadoPrograma formulario;
	
	/** Transient que representa uma coleção de detalhe dos metadados do programa */
	@Transient
	private List<DetalheMetadadoPrograma> detalhesRemovidos;
	
	@Transient
	private List<ItemFormularioDinamico> itensRemovidos;
	
	@Transient
	private boolean selecionado;

	public MetadadosPrograma clone() {
		MetadadosPrograma m = new MetadadosPrograma();
		m.id = id;
		m.nmItemPropostaPrograma = nmItemPropostaPrograma;
		m.textoAjuda = textoAjuda;
		m.nrOrdemApresentacao = nrOrdemApresentacao;
		m.dhInicio = dhInicio;
		m.dhFim = dhFim;
		
		m.formulario = CloneUtil.clone(formulario);
		m.detalhesMetadadoPrograma = new ArrayList<DetalheMetadadoPrograma>(CloneUtil.cloneCloneable(detalhesMetadadoPrograma));
		
		return m;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmItemPropostaPrograma() {
		return nmItemPropostaPrograma;
	}

	public void setNmItemPropostaPrograma(String nmItemPropostaPrograma) {
		this.nmItemPropostaPrograma = nmItemPropostaPrograma;
	}

	public long getNrOrdemApresentacao() {
		return nrOrdemApresentacao;
	}

	public void setNrOrdemApresentacao(long nrOrdemApresentacao) {
		this.nrOrdemApresentacao = nrOrdemApresentacao;
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public List<DetalheMetadadoPrograma> getDetalhesMetadadoPrograma() {
		return detalhesMetadadoPrograma;
	}

	public void setDetalhesMetadadoPrograma(List<DetalheMetadadoPrograma> detalhesMetadadoPrograma) {
		this.detalhesMetadadoPrograma = detalhesMetadadoPrograma;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
	}

	public String getTextoAjuda() {
		return textoAjuda;
	}

	public void setTextoAjuda(String textoAjuda) {
		this.textoAjuda = textoAjuda;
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
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof MetadadosPrograma)
			return ((MetadadosPrograma)obj).getId() == id;
		
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}

	public FormularioMetadadoPrograma getFormulario() {
		return formulario;
	}

	public void setFormulario(FormularioMetadadoPrograma formulario) {
		this.formulario = formulario;
	}

	public List<DetalheMetadadoPrograma> getDetalhesRemovidos() {
		return detalhesRemovidos;
	}

	public void setDetalhesRemovidos(List<DetalheMetadadoPrograma> detalhesRemovidos) {
		this.detalhesRemovidos = detalhesRemovidos;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public List<ItemFormularioDinamico> getItens() {
		return itens;
	}

	public void setItens(List<ItemFormularioDinamico> itens) {
		this.itens = itens;
	}

	public List<ItemFormularioDinamico> getItensRemovidos() {
		return itensRemovidos;
	}

	public void setItensRemovidos(List<ItemFormularioDinamico> itensRemovidos) {
		this.itensRemovidos = itensRemovidos;
	}

}
