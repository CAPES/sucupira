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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Entity
@Table(name="FORM_METADADOS_PROGRAMA",schema="ppg_online")
public class FormularioMetadadoPrograma  implements PersistDBLog {

	public static final int TODOS_ANOS = -1;
	
	/** Chave primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_FORM_METADADOS_PROGRAMA", allocationSize=1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_FORM_METADADOS_PROGRAMA")
	private long id;
	
	/** Nome do formuário */
	@Column(name="NM_FORM_METADADOS_PROGRAMA")
	private String nome;
	
	/** Ano do formulário */
	@Column(name="an_base")
	private int anoBase;
	
	/** Data de cadastro da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dhCadastro;

	/** Data de remoção da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_exclusao")
	private Date dhExclusao;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o evento associado ao formulário */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento")
	private Evento evento;
	
	@ManyToOne
	@JoinColumn(name="id_programa_modalidade")
	private ProgramaModalidade modalidade;
	
	/** Metadados associados ao formulario */
	@OneToMany(mappedBy="formulario", fetch=FetchType.LAZY)
	private List<MetadadosPrograma> metadados;
	
	@Column(name="in_em_rede")
	private boolean emRede;
	
	@Column(name="in_quadrienal")
	private boolean quadrienal;
	
	@Column(name="in_programa_formacao")
	private boolean programaFormacao;
	
	@Column(name="in_avancado")
	private boolean avancado;
	
	@Column(name="ID_PERIODO_AVALIACAO")
	private Long idPeriodoAvaliacao;
	
	@Transient
	private PeriodoAvaliacao periodoAvaliacao;
	
	@Transient
	private List<MetadadosPrograma> metadadosRemovidos;
	
	
	@Transient
	private String descricaoNomeAno;
	
	public void init(){
		setEvento(new Evento());
		setMetadados(new ArrayList<MetadadosPrograma>());
	}
	
	@Override
	public FormularioMetadadoPrograma clone(){
		FormularioMetadadoPrograma formulario = CloneUtil.clone(this);
		return formulario;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Evento getEvento() {
		return evento;
	}

	public void setEvento(Evento evento) {
		this.evento = evento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

	public Date getDhCadastro() {
		return dhCadastro;
	}

	public void setDhCadastro(Date dhCadastro) {
		this.dhCadastro = dhCadastro;
	}

	public Date getDhExclusao() {
		return dhExclusao;
	}

	public void setDhExclusao(Date dhExclusao) {
		this.dhExclusao = dhExclusao;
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

	public List<MetadadosPrograma> getMetadados() {
		return metadados;
	}

	public void setMetadados(List<MetadadosPrograma> metadados) {
		this.metadados = metadados;
	}

	public List<MetadadosPrograma> getMetadadosRemovidos() {
		return metadadosRemovidos;
	}

	public void setMetadadosRemovidos(List<MetadadosPrograma> metadadosRemovidos) {
		this.metadadosRemovidos = metadadosRemovidos;
	}
	
	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public boolean isEmRede() {
		return emRede;
	}

	public void setEmRede(boolean emRede) {
		this.emRede = emRede;
	}

	public boolean isProgramaFormacao() {
		return programaFormacao;
	}

	public void setProgramaFormacao(boolean programaFormacao) {
		this.programaFormacao = programaFormacao;
	}

	public String getDescricaoAnoBase() {
		if(idPeriodoAvaliacao == null)
			idPeriodoAvaliacao = 0l;
		
		return anoBase != TODOS_ANOS && ValidatorUtil.isEmpty(idPeriodoAvaliacao) ? anoBase + "" 
				: idPeriodoAvaliacao > 0 ? "-" : "Todos";
	}

	/**
	 * Retorna se deve mostrar ou não os itens do formulário
	 * @return
	 */
	public boolean isShowItens(){
		return this.getEvento() != null && !(this.getEvento().isAnaliseMerito());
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
		
		if(obj instanceof FormularioMetadadoPrograma){
			if(this.getId() != 0)
				return ((FormularioMetadadoPrograma)obj).getId() == this.getId();
		}
		return false;
	}

	public boolean isQuadrienal() {
		return quadrienal;
	}

	public void setQuadrienal(boolean quadrienal) {
		this.quadrienal = quadrienal;
	}

	public boolean isAvancado() {
		return avancado;
	}

	public void setAvancado(boolean avancado) {
		this.avancado = avancado;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public String getDescricaoNomeAno() {
			descricaoNomeAno = nome+" - "+anoBase;
		return descricaoNomeAno;
	}

	public void setDescricaoNomeAno(String descricaoNomeAno) {
		this.descricaoNomeAno = descricaoNomeAno;
	}

	public Long getIdPeriodoAvaliacao() {
		return idPeriodoAvaliacao;
	}

	public void setIdPeriodoAvaliacao(Long idPeriodoAvaliacao) {
		this.idPeriodoAvaliacao = idPeriodoAvaliacao;
	}

}
