package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Collection;
import java.util.Date;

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
 * Representa um quesito a ser preenchido pelos coordenadores de programa de pós graduação 
 * dentro de um {@link MetadadosPrograma}
 * 
 * @author Bernardo Souza
 *
 */
@Entity
@Table(name="detalhe_metadado_programa",schema="ppg_online")
public class DetalheMetadadoPrograma implements PersistDBLog, ICloneable<DetalheMetadadoPrograma> {

	/** Chave primária da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_DETALHE_METADADO_PROGRAMA", allocationSize=1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_detalhe_metadado_programa")
	private long id;
	
	/** Descrição textual do quesito */
	@Column(name="nm_detalhe_metadado_programa")
	private String nmDetalheMetadadoPrograma;
	
	/** Ordem de apresentação para preenchimento */
	@Column(name="nr_ordem_apresentacao")
	private long nrOrdemApresentacao;
	
	/** Texto de ajuda para o quesito */
	@Column(name="tx_ajuda")
	private String textoAjuda;
	
	/** Quantidade de caracteres que o quesito pode ter */
	@Column(name="QT_CARACTER")
	private long qtCaracteres;
	
	/** Indica se o quesito possui uma justificativa textual */
	@Column(name="in_habilita_conteudo")
	private boolean inHabilitaConteudo;
	
	/** Indica a descrição do programa */
	@Column(name="ds_detalhe_metadado_programa")
	private String descricao;
	
	/** Metadados do programa associado ao quesito */
	@ManyToOne
	@JoinColumn(name="id_metadado_programa")
	private MetadadosPrograma metadadoPrograma;
	
	/** Conjunto de respostas dadas ao quesito */
	@OneToMany(mappedBy="detalheMetadado", fetch=FetchType.LAZY)
	private Collection<ConteudoMetadado> conteudosMetadado;
	
	/** Data de cadastro da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dhInicio;

	/** Data de remoção da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Representa os tipos de dados */
	@Column(name="cs_tipo_dado")
	private String tipoDado;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Atributo transiente para indicar se o usuário respondeu sim e deve apresentar 
	 * uma justificativa. */
	@Transient
	private boolean inRespostaSim;
	
	@Transient
	private boolean possuiInforAdicional;
	
	/** Atributo transiente para guardar o conteúdo metadado a ser utilizado na resposta do quesito. */
	@Transient
	private ConteudoMetadado conteudoMetadadoAtual;
	
	@Transient
	private boolean selecionado;
	
	public DetalheMetadadoPrograma clone(){
		DetalheMetadadoPrograma d = new DetalheMetadadoPrograma();
		d.id = id;
		d.nmDetalheMetadadoPrograma = nmDetalheMetadadoPrograma;
		d.nrOrdemApresentacao = nrOrdemApresentacao;
		d.textoAjuda = textoAjuda;
		d.qtCaracteres = qtCaracteres;
		d.inHabilitaConteudo = inHabilitaConteudo;
		d.descricao = descricao;
		d.dhInicio = dhInicio;
		d.dhFim = dhFim;
		d.tipoDado = tipoDado;
		d.metadadoPrograma = CloneUtil.clone(metadadoPrograma);
		
		return d;
	}
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		metadadoPrograma = new MetadadosPrograma();
		conteudoMetadadoAtual = new ConteudoMetadado();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmDetalheMetadadoPrograma() {
		return nmDetalheMetadadoPrograma;
	}

	public void setNmDetalheMetadadoPrograma(String nmDetalheMetadadoPrograma) {
		this.nmDetalheMetadadoPrograma = nmDetalheMetadadoPrograma;
	}

	public long getNrOrdemApresentacao() {
		return nrOrdemApresentacao;
	}

	public void setNrOrdemApresentacao(long nrOrdemApresentacao) {
		this.nrOrdemApresentacao = nrOrdemApresentacao;
	}

	public boolean isInHabilitaConteudo() {
		return inHabilitaConteudo;
	}

	public void setInHabilitaConteudo(boolean inHabilitaConteudo) {
		this.inHabilitaConteudo = inHabilitaConteudo;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public MetadadosPrograma getMetadadoPrograma() {
		return metadadoPrograma;
	}

	public void setMetadadoPrograma(MetadadosPrograma metadadoPrograma) {
		this.metadadoPrograma = metadadoPrograma;
	}

	public Collection<ConteudoMetadado> getConteudosMetadado() {
		return conteudosMetadado;
	}

	public void setConteudosMetadado(Collection<ConteudoMetadado> conteudosMetadado) {
		this.conteudosMetadado = conteudosMetadado;
	}

	public Date getDhInicio() {
		return dhInicio;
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

	public boolean isInRespostaSim() {
		return inRespostaSim;
	}

	public void setInRespostaSim(boolean inRespostaSim) {
		this.inRespostaSim = inRespostaSim;
	}

	public ConteudoMetadado getConteudoMetadadoAtual() {
		return conteudoMetadadoAtual;
	}

	public void setConteudoMetadadoAtual(ConteudoMetadado conteudoMetadadoAtual) {
		this.conteudoMetadadoAtual = conteudoMetadadoAtual;
	}

	public String getTextoAjuda() {
		return textoAjuda;
	}

	public void setTextoAjuda(String textoAjuda) {
		this.textoAjuda = textoAjuda;
	}
	
	public long getQtCaracteres() {
		return qtCaracteres;
	}

	public void setQtCaracteres(long qtCaracteres) {
		this.qtCaracteres = qtCaracteres;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DetalheMetadadoPrograma)
			return ((DetalheMetadadoPrograma)obj).getId() == id;
		
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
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

	public String getTipoDado() {
		return tipoDado;
	}

	public void setTipoDado(String tipoDado) {
		this.tipoDado = tipoDado;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public boolean isPossuiInforAdicional() {
		return possuiInforAdicional;
	}

	public void setPossuiInforAdicional(boolean possuiInforAdicional) {
		this.possuiInforAdicional = possuiInforAdicional;
	}

}
