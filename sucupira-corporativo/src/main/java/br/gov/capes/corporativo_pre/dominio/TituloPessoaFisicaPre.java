package br.gov.capes.corporativo_pre.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;

/**
 * Indica a titulação de uma pessoa física
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="titulo_pessoa", schema="corporativo_pre")
public class TituloPessoaFisicaPre implements PersistDBLog{

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_titulo_pessoa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_titulo_pessoa")
	private long id;
	
	/** Pessoa que possui a titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisicaPre pessoaFisica;
	
	/** Data de início da titulação */
	@Column(name="dt_inicio_titulo")
	private Date dataInicioTitulo;
	
	/** Data de fim da titulação */
	@Column(name="dt_fim_titulo")
	private Date dataFimTitulo;
	
	/** Indica a área de conhecimento referente a titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_area_conhecimento")
	private AreaConhecimento areaConhecimento;
	
	/** Indica a Instituição de Ensino associada com a titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Indica o país onde recebeu a titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pais_instituicao_exterior")
	private Pais pais;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e Hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica o grau acadêmico associado a titulação da pessoa*/
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_grau_academico")
	private GrauAcademico grauAcademico;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		setPessoaFisica(new PessoaFisicaPre());
		setAreaConhecimento(new AreaConhecimento());
		setPais(new Pais());
		setInstituicaoEnsino(new InstituicaoEnsino());
		setGrauAcademico(new GrauAcademico());
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaFisicaPre getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisicaPre pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public Date getDataInicioTitulo() {
		return dataInicioTitulo;
	}

	public void setDataInicioTitulo(Date dataInicioTitulo) {
		this.dataInicioTitulo = dataInicioTitulo;
	}

	public Date getDataFimTitulo() {
		return dataFimTitulo;
	}

	public void setDataFimTitulo(Date dataFimTitulo) {
		this.dataFimTitulo = dataFimTitulo;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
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
	
	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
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
		
		if(obj instanceof TituloPessoaFisicaPre){
			if(this.getId() != 0)
				return ((TituloPessoaFisicaPre)obj).getId() == this.getId();
		}
		return false;
	}
	
}