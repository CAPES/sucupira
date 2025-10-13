package br.gov.capes.corporativo.dominio;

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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.ProgramaAvaliacao;
import br.gov.capes.cadastropessoas.modelo.TituloPessoa;

/**
 * Entidade que representa a titulação de pessoa física
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="titulo_pessoa", schema="corporativo")
@Immutable
public class TituloPessoaFisica implements PersistDBLog, DominioServicoPessoa<TituloPessoa>, ICloneable<TituloPessoaFisica> {

	private static final long serialVersionUID = 6171078317973419184L;

	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.sq_titulo_pessoa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_titulo_pessoa")
	private long id;
	
	/** Indica a pessoa física da titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoaFisica;
	
	/** Data de início da titulação */
	@Column(name="dt_inicio_titulo")
	private Date dataInicioTitulo;
	
	/** Data de fim da titulação */
	@Column(name="dt_fim_titulo")
	private Date dataFimTitulo;
	
	/** Indica o grau acadêmico associado a titulação da pessoa física */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_grau_academico")
	private GrauAcademico grauAcademico;
	
	/** Indica a área de conhecimento referente a titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_area_conhecimento")
	private AreaConhecimento areaConhecimento;
	
	/** Indica o programa associado a titulação */
	@Column(name="id_programa_snpg")
	private Long idProgramaSnpg;
	
	/** Indica a Instituição de Ensino de obtenção da titulação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public TituloPessoaFisica() {
		areaConhecimento = new AreaConhecimento();
		instituicaoEnsino = new InstituicaoEnsino();
		instituicaoEnsino.setPais(new Pais(Pais.PAIS_BRASIL));
		grauAcademico = new GrauAcademico();
		pessoaFisica = new PessoaFisica();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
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

	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializarObjs() {
		setPessoaFisica(new PessoaFisica());
		setAreaConhecimento(new AreaConhecimento());
		setInstituicaoEnsino(new InstituicaoEnsino());
		getInstituicaoEnsino().setPais(new Pais());
		setGrauAcademico(new GrauAcademico());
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
		
		if(obj instanceof TituloPessoaFisica){
			if(this.getId() != 0)
				return ((TituloPessoaFisica)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public void dtoToDominio(TituloPessoa dto) {
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		if(dto.getFim() != null)
			this.setDataFimTitulo(dto.getFim().toDate());
		if(dto.getInicio() != null)
			this.setDataInicioTitulo(dto.getInicio().toDate());
		if(dto.getDataUltimaAlteracao() != null)
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		
		this.setDsUsuarioUltimaAlteracao(dto.getUsuarioUltimaAlteracao());
		
		
		if(dto.getPessoa() != null && dto.getPessoa().getId() != null){
			this.setPessoaFisica(new PessoaFisica());
			this.getPessoaFisica().setId(dto.getPessoa().getId());
		}
		
		if(dto.getInstituicaoEnsino() != null && dto.getInstituicaoEnsino().getId() != null){
			if(ValidatorUtil.isEmpty(this.getInstituicaoEnsino()))
				this.setInstituicaoEnsino(new InstituicaoEnsino());
			this.getInstituicaoEnsino().setId(dto.getInstituicaoEnsino().getId());
		}
		
		if(dto.getAreaConhecimento() != null && dto.getAreaConhecimento().getId() != null){
			this.setAreaConhecimento(new AreaConhecimento());
			this.getAreaConhecimento().setId(dto.getAreaConhecimento().getId());
		}
		
		if(dto.getGrauAcademico() != null && dto.getGrauAcademico().getId() != null){
			this.setGrauAcademico(new GrauAcademico(dto.getGrauAcademico().getId()));
		}
		
		if(dto.getPrograma() !=null && dto.getPrograma().getId() != null && dto.getPrograma().getId() != 0){
			this.setIdProgramaSnpg(dto.getPrograma().getId());
		}
		
	}

	@Override
	public void dominioToDto(TituloPessoa dto) {
		if(this.getId() != 0)
			dto.setId(this.getId());
		if(this.getDataFimTitulo() != null)
			dto.setFim(LocalDateTime.fromDateFields(this.getDataFimTitulo()));
		if(this.getDataInicioTitulo() != null)
			dto.setInicio(LocalDateTime.fromDateFields(this.getDataInicioTitulo()));
		if(this.getDhUltimaAlteracao() != null)
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));	
		
		dto.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
		if(this.getIdProgramaSnpg() != null && this.getIdProgramaSnpg() != 0){
			dto.setPrograma(new ProgramaAvaliacao());
			dto.getPrograma().setId(this.getIdProgramaSnpg());
		}
		if(this.getPessoaFisica() != null && this.getPessoaFisica().getId() != 0){
			dto.setPessoa(new br.gov.capes.cadastropessoas.modelo.PessoaFisica());
			dto.getPessoa().setId(this.getPessoaFisica().getId());
		}
		
		if(this.getInstituicaoEnsino() != null && this.getInstituicaoEnsino().getId() != 0){
			dto.setInstituicaoEnsino(new br.gov.capes.cadastropessoas.modelo.InstituicaoEnsino());
			dto.getInstituicaoEnsino().setId(this.getInstituicaoEnsino().getId());
		}
		
		if(this.getAreaConhecimento() != null && this.getAreaConhecimento().getId() != 0){
			dto.setAreaConhecimento(new br.gov.capes.cadastropessoas.modelo.AreaConhecimento());
			dto.getAreaConhecimento().setId(this.getAreaConhecimento().getId());
		}
		
		if(this.getGrauAcademico() != null && this.getGrauAcademico().getId() != 0){
			dto.setGrauAcademico(new br.gov.capes.cadastropessoas.modelo.GrauAcademico());
			dto.getGrauAcademico().setId(this.getGrauAcademico().getId());
		}
		
	}

	public Long getIdProgramaSnpg() {
		return idProgramaSnpg;
	}

	public void setIdProgramaSnpg(Long idProgramaSnpg) {
		this.idProgramaSnpg = idProgramaSnpg;
	}
	
	public TituloPessoaFisica clone() {
		TituloPessoaFisica titulo = new TituloPessoaFisica();
		titulo.setId(this.id);
		titulo.setAreaConhecimento(CloneUtil.clone(this.areaConhecimento));
		titulo.setDataFimTitulo(this.dataFimTitulo);
		titulo.setDataInicioTitulo(this.dataInicioTitulo);
		titulo.setGrauAcademico(CloneUtil.clone(this.grauAcademico));
		titulo.setInstituicaoEnsino(CloneUtil.clone(this.instituicaoEnsino));
		titulo.getInstituicaoEnsino().setPais(CloneUtil.clone(this.instituicaoEnsino.getPais()));
		titulo.setIdProgramaSnpg(this.idProgramaSnpg);
		titulo.setPessoaFisica(CloneUtil.clone(this.pessoaFisica));
		titulo.getPessoaFisica().setIdentificadoresRegistrados(CloneUtil.clone(this.pessoaFisica.getIdentificadoresRegistrados()));
		
		return titulo;	
	}
	
}
