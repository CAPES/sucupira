package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;
import java.util.List;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;

/**
 * 
 * Entidade que representa o docente de um projeto minter dinter
 * @author Rafael Amorim
 *
 */
@Entity
@Table(schema="ppg_minter_dinter", name="docente_minter_dinter")
public class DocenteMinterDinter implements PersistDBLog, ICloneable<DocenteMinterDinter> {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_DOCENTE_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_docente_minter_dinter")
	private long id;
	
	/** Indica o projeto minter dinter no qual o docente esta vinculado */
	@ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter proposta;
	
	@Column(name="id_docente")
	private Long idDocente;
	
	/** Instituição de Ensino do docente */
	@ManyToOne
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino ies;
	
	/** Quantidade de horas de dedicação semanal na ies */
	@Column(name="qt_hora_dedicacao_ies")
	private long qtHorasIes;
	
	/** Quantidade de horas de dedicação semanal no programa */
	@Column(name="qt_hora_dedicacao_programa")
	private long qtHorasPrograma;
	
	/** Indica se o docente é da ies promotora ou receptora */
	@Column(name="in_docente_ies_promotora")
	private boolean docenteIesPromotora;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	@ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoaFisica;
	
	/** Quantitativos de docente minter/dinter */
	@Transient
	private List<QuantitativoDocenteMinterDinter> quantitativos;
	
	@Transient
	private ComplementoDocenteMinterDinter complemento;
	
	@Transient
	private List<TituloPessoaFisica> tituloPessoaFisicaList;
	
	@Transient 
	private CategoriaDocente categoriaDocente;
	
	
	@Transient
	private boolean selecionado;
	
	@Transient
	private String tipoIdentificadorRegistrado;
	
	@Transient
	private String dsIdentificadorRegistrado;
	
	
	
	public DocenteMinterDinter() {
		
	}
	
	public DocenteMinterDinter(AddDocente docente) {
		setIdDocente(docente.getIdDocente());
		setIes(new InstituicaoEnsino(docente.getAddProgramaIes().getIdIes()));
		if (docente.getCategorias().isEmpty())
			setQtHorasPrograma(0);
		else
			setQtHorasPrograma(docente.getCategorias().iterator().next().getCargaHorariaSemanal());
		carregarPessoa(docente);
	}
	
	
	public DocenteMinterDinter(Docente docente) {
		setIdDocente(docente.getId());
		setCategoriaDocente(docente.getCategoriaDocente());
		setIes(new InstituicaoEnsino(docente.getIdIES()));
		if (docente.getCategoriaDocente().isEmpty())
			setQtHorasPrograma(0);
		else
			setQtHorasPrograma(docente.getCategoriaDocente().getQtdCargaHorariaSemanal());
		carregarPessoa(docente);
		
	}
	
	
	

	private void carregarPessoa(AddDocente docente){
		setPessoaFisica(new PessoaFisica(docente.getIdPessoa()));
		getPessoaFisica().setNmPessoa(docente.getNome());
		getPessoaFisica().setIdentificadorRegistrado(new IdentificadorRegistrado());
		getPessoaFisica().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(docente.getTipoDocumento()));
		getPessoaFisica().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(docente.getNumeroDocumento());
	}
	
	private void carregarPessoa(Docente docente){
		setPessoaFisica(new PessoaFisica(docente.getPessoa().getId()));
		getPessoaFisica().setNmPessoa(docente.getNome());
		getPessoaFisica().setIdentificadorRegistrado(new IdentificadorRegistrado());
		getPessoaFisica().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(docente.getTipoIdentificadorRegistrado()));
		getPessoaFisica().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(docente.getdSIdentificadorRegistrado());
	}
	
	
	
	public void inicializarDados() {
		pessoaFisica = new PessoaFisica();
		pessoaFisica.setCorreioEletronico(new CorreioEletronico());
		ies = new InstituicaoEnsino();
		quantitativos = QuantitativoDocenteMinterDinter.construirQuantitativos();
		complemento = new ComplementoDocenteMinterDinter();
	}
	
	public DocenteMinterDinter clone(){
		DocenteMinterDinter docente = CloneUtil.clone(this);
		docente.ies = CloneUtil.clone(this.ies);
		docente.proposta = CloneUtil.clone(this.proposta);
		docente.pessoaFisica = CloneUtil.clone(this.pessoaFisica);
		docente.complemento = CloneUtil.clone(this.complemento);
		docente.quantitativos = (List<QuantitativoDocenteMinterDinter>) CloneUtil.clone(this.quantitativos);
		
		return docente;
	}
	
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

	public Long getIdDocente() {
		return idDocente;
	}
	
	

	public void setIdDocente(Long idDocente) {
		this.idDocente = idDocente;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public long getQtHorasIes() {
		return qtHorasIes;
	}

	public void setQtHorasIes(long qtHorasIes) {
		this.qtHorasIes = qtHorasIes;
	}

	public long getQtHorasPrograma() {
		return qtHorasPrograma;
	}

	public void setQtHorasPrograma(long qtHorasPrograma) {
		this.qtHorasPrograma = qtHorasPrograma;
	}

	public boolean isDocenteIesPromotora() {
		return docenteIesPromotora;
	}

	public void setDocenteIesPromotora(boolean docenteIesPromotora) {
		this.docenteIesPromotora = docenteIesPromotora;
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

	public List<QuantitativoDocenteMinterDinter> getQuantitativos() {
		return quantitativos;
	}

	public void setQuantitativos(List<QuantitativoDocenteMinterDinter> quantitativos) {
		this.quantitativos = quantitativos;
	}

	public ComplementoDocenteMinterDinter getComplemento() {
		return complemento;
	}

	public void setComplemento(ComplementoDocenteMinterDinter complemento) {
		this.complemento = complemento;
	}
	
	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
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
		
		if(obj instanceof DocenteMinterDinter){
			if(this.getId() != 0)
				return ((DocenteMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}
	
	public String getDenominacao(){
		return getPessoaFisica().getNmPessoa() 
				+ " ("+(isDocenteIesPromotora() ? "Promotora" : "Receptora")+")";
	}

	public List<TituloPessoaFisica> getTituloPessoaFisicaList() {
		return tituloPessoaFisicaList;
	}

	public void setTituloPessoaFisicaList(List<TituloPessoaFisica> tituloPessoaFisicaList) {
		this.tituloPessoaFisicaList = tituloPessoaFisicaList;
	}

	public CategoriaDocente getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(CategoriaDocente categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

	public String getTipoIdentificadorRegistrado() {
		return tipoIdentificadorRegistrado;
	}

	public void setTipoIdentificadorRegistrado(String tipoIdentificadorRegistrado) {
		this.tipoIdentificadorRegistrado = tipoIdentificadorRegistrado;
	}

	public String getDsIdentificadorRegistrado() {
		return dsIdentificadorRegistrado;
	}

	public void setDsIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		this.dsIdentificadorRegistrado = dsIdentificadorRegistrado;
	}

	

	
}
