package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Calendar;
import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;

@SuppressWarnings("serial")
@Entity
@Table(name="COMPL_DOCENTE_MINTER_DINTER", schema="PPG_MINTER_DINTER")
public class ComplementoDocenteMinterDinter implements PersistDBLog {

	@Id
	@Column(name="ID_COMPL_DOCENTE_MINTER_DINTER")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_COMPL_DOCENTE_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	@ManyToOne
	@JoinColumn(name="ID_DOCENTE_MINTER_DINTER")
	private DocenteMinterDinter docenteMinterDinter;
	
	@ManyToOne
	@JoinColumn(name="ID_PAIS_TITULO")
	private Pais paisTitulo;
	
	@ManyToOne
	@JoinColumn(name="ID_GRAU_ACADEMICO_TITULO")
	private GrauAcademico grauTitulo;
	
	@ManyToOne
	@JoinColumn(name="ID_AREA_CONHECIMENTO_TITULO")
	private AreaConhecimento areaTitulo;
	
	@ManyToOne
	@JoinColumn(name="ID_IES_TITULO")
	private InstituicaoEnsino instituicaoTitulo;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_TITULO")
	private Date dataTitulo;
	
	@ManyToOne
	@JoinColumn(name="ID_CATEGORIA_DOCENTE")
	private CategoriaDocente categoria;
	
	@Column(name="DS_BOLSA_PRODUTIVIDADE")
	private String bolsaProdutividade;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private int anoTitulo;
	
	public ComplementoDocenteMinterDinter(DocenteMinterDinter d) {
		
		for (TituloPessoaFisica docentes : d.getTituloPessoaFisicaList()) {
			
			setPaisTitulo(new Pais(docentes.getInstituicaoEnsino().getPais().getId()));
			getPaisTitulo().setNmPais(docentes.getInstituicaoEnsino().getPais().getNmPais());
			setGrauTitulo(new GrauAcademico(docentes.getGrauAcademico().getId()));
			setGrauTitulo(new GrauAcademico(docentes.getGrauAcademico().getId(), docentes.getGrauAcademico().getNome()));
			setAreaTitulo(docentes.getAreaConhecimento());
			
			getAreaTitulo().setId(docentes.getAreaConhecimento().getId());
			getAreaTitulo().setNome(docentes.getAreaConhecimento().getNome());
			setInstituicaoTitulo(new InstituicaoEnsino());
			getInstituicaoTitulo().setId(docentes.getInstituicaoEnsino().getId());
			getInstituicaoTitulo().setNmPessoa(docentes.getInstituicaoEnsino().getNmPessoa());
			setDataTitulo(docentes.getDataFimTitulo());
			
			Date dataFimTitulo = docentes.getDataFimTitulo();
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(dataFimTitulo);
			int ano = calendar.get(Calendar.YEAR);
			setAnoTitulo(ano);
			
			}
		
			setCategoria(d.getCategoriaDocente());
				
	}
	

	public ComplementoDocenteMinterDinter() {
		//TODO Auto-generated constructor stub
	}

	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public DocenteMinterDinter getDocenteMinterDinter() {
		return docenteMinterDinter;
	}

	public void setDocenteMinterDinter(DocenteMinterDinter docenteMinterDinter) {
		this.docenteMinterDinter = docenteMinterDinter;
	}

	public Pais getPaisTitulo() {
		return paisTitulo;
	}

	public void setPaisTitulo(Pais paisTitulo) {
		this.paisTitulo = paisTitulo;
	}

	public GrauAcademico getGrauTitulo() {
		return grauTitulo;
	}

	public void setGrauTitulo(GrauAcademico grauTitulo) {
		this.grauTitulo = grauTitulo;
	}

	public AreaConhecimento getAreaTitulo() {
		return areaTitulo;
	}

	public void setAreaTitulo(AreaConhecimento areaTitulo) {
		this.areaTitulo = areaTitulo;
	}

	public InstituicaoEnsino getInstituicaoTitulo() {
		return instituicaoTitulo;
	}

	public void setInstituicaoTitulo(InstituicaoEnsino instituicaoTitulo) {
		this.instituicaoTitulo = instituicaoTitulo;
	}

	public Date getDataTitulo() {
		return dataTitulo;
	}

	public void setDataTitulo(Date dataTitulo) {
		this.dataTitulo = dataTitulo;
	}

	public CategoriaDocente getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaDocente categoria) {
		this.categoria = categoria;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public int getAnoTitulo() {
		return anoTitulo;
	}

	public void setAnoTitulo(int anoTitulo) {
		this.anoTitulo = anoTitulo;
	}

}
