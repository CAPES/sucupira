package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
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
import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Entity
@Table(schema="PPG_AVALIACAO", name="RECURSO")
@Inheritance(strategy=InheritanceType.JOINED)
@DiscriminatorColumn(name="ID_TP_AVALIACAO", discriminatorType = DiscriminatorType.INTEGER)
public abstract class Recurso implements PersistDBLog,EntidadeComArquivo<RecursoDocumento> {

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_AVALIACAO.SQ_RECURSO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RECURSO",nullable=false)
	private long id;
	
	@Column(name="NR_RECURSO",nullable=false)
	private long numero;
	
	@Column(name="AN_RECURSO",nullable=false)
	private int ano;
	
	@Column(name="CD_PROCESSO_SEI",nullable=false,length=17)
	private String numeroProcessoSei;
	
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="ID_TP_AVALIACAO",nullable=false)
	private TipoAvaliacao tipoAvaliacao;
	
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="ID_PERIODO_AVALIACAO",nullable=false)
	private PeriodoAvaliacao periodoAvaliacao;
	
	@Enumerated(EnumType.STRING)
	@Column(name="ST_RECURSO")
	private StatusRecurso statusRecurso;
	
	@Column(name="DT_RECURSO")
	@Temporal(TemporalType.DATE)
	private Date dataRecurso;
	
	@Column(name="DT_PUBLICACAO")
	@Temporal(TemporalType.DATE)
	private Date dataPublicacao;
	
	@Lob
	@Column(name="TX_PARECER_COMISSAO", columnDefinition="clob",length=32000)
	private String parecerComissaoRecurso;
	
	@Lob
	@Column(name="TX_PARECER_FINAL", columnDefinition="clob",length=32000)
	private String parecerFinalMerito;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="recurso")
	private List<RecursoDocumento> documentos;

	@OneToMany(fetch=FetchType.LAZY, mappedBy ="recurso")
	private List<RecursoInformacaoAdicional> informacoesAdicionais;
	
	@Transient
	private List<Arquivo> arquivos;
	
	public abstract FichaAvaliacaoPreenchida getPreenchimentoFicha();
	
	public abstract AbstractFichaAvaliacao getFichaAvaliacao();
	
	public abstract InstituicaoEnsino getInstituicaoEnsino();
	
	public abstract String getNomePrograma();
	
	public abstract ProgramaModalidade getModalidade();
	
	public abstract AreaAvaliacao getAreaAvaliacao();
	
	public void inicializaDados(){
		tipoAvaliacao = new TipoAvaliacao();
		periodoAvaliacao = new PeriodoAvaliacao();
		documentos = new ArrayList<RecursoDocumento>();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public String getNumeroProcessoSei() {
		return numeroProcessoSei;
	}

	public void setNumeroProcessoSei(String numeroProcessoSei) {
		this.numeroProcessoSei = numeroProcessoSei;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public StatusRecurso getStatusRecurso() {
		return statusRecurso;
	}

	public void setStatusRecurso(StatusRecurso statusRecurso) {
		this.statusRecurso = statusRecurso;
	}

	public Date getDataRecurso() {
		return dataRecurso;
	}

	public void setDataRecurso(Date dataRecurso) {
		this.dataRecurso = dataRecurso;
	}
	
	public Date getDataPublicacao() {
		return dataPublicacao;
	}

	public void setDataPublicacao(Date dataPublicacao) {
		this.dataPublicacao = dataPublicacao;
	}

	public String getParecerComissaoRecurso() {
		return parecerComissaoRecurso;
	}
	
	public void setParecerComissaoRecurso(String parecerComissaoRecurso) {
		this.parecerComissaoRecurso = parecerComissaoRecurso;
	}
	
	public String getParecerFinalMerito() {
		return parecerFinalMerito;
	}
	
	public void setParecerFinalMerito(String parecerFinalMerito) {
		this.parecerFinalMerito = parecerFinalMerito;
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

	public void setDocumentos(List<RecursoDocumento> documentos){
		this.documentos = documentos;
	}
	
	public List<RecursoDocumento> getDocumentos() {
		return documentos;
	}
	

	public List<RecursoDocumento> getArquivos() {
		return null;
	}

	public List<RecursoDocumento> getArquivosRemovidos() {
		return null;
	}
	
	public String getDescritorArquivo() {
		
		return "documento_recurso_-_"+numero+"_"+ano+"_-_";
	}
	
	public String getNumeroAno(){
		return numero+"/"+ano;
	}

	public List<RecursoInformacaoAdicional> getInformacoesAdicionais() {
		return informacoesAdicionais;
	}

	public void setInformacoesAdicionais(List<RecursoInformacaoAdicional> informacoesAdicionais) {
		this.informacoesAdicionais = informacoesAdicionais;
	}

	public boolean isInconsistente(){
		return statusRecurso.equals(StatusRecurso.INCONSISTENTE);
	}
	
	public boolean isConsistente(){
		return statusRecurso.equals(StatusRecurso.CONSISTENTE);
	}
	
	public boolean isPublicado(){
		return statusRecurso.equals(StatusRecurso.PUBLICADO);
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
		Recurso other = (Recurso) obj;
		if (id != other.id)
			return false;
		return true;
	}

}
