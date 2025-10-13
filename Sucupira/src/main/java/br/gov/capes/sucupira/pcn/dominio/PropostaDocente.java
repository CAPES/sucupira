package br.gov.capes.sucupira.pcn.dominio;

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
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.PessoaFisicaPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;

/**
 * Representa uma proposta de curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_docente", schema="ppg_pcn")
public class PropostaDocente implements PersistDBLog, ICloneable<PropostaDocente>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_docente", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_docente")
	private long id;
	
	/** Representa a proposta de programa */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma propostaPrograma;
	
	/** Representa os dados de pessoa física */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisicaPre pessoa;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_pessoa_juridica")
	private PessoaJuridica pessoaJuridica;
	
	/** Representa a quantidade de horas de dedicação a Instituição de Enisno */
	@Column(name="qt_hora_dedicacao_ies")
	private long horasDedicacaoIes;
	
	/** Representa a quantidade de horas de dedicação ao programa de pós-graduação */
	@Column(name="qt_hora_dedicacao_programa")
	private long horasDedicacaoPrograma;
	
	/** Representa a categoria associada ao Docente */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_categoria_docente")
	private CategoriaDocente categoria;
	
	/** Representa dedicação exclusiva */
	@Column(name="in_dedicacao_exclusiva")
	private boolean dedicacaoExclusiva;
	
	/** Representa a quantidade de horas de orientação em iniciação de curso */
	@Column(name="qt_orientando_iniciacao_cienti")
	private long qtdOrientandoIniciacao;
	
	/** Representa a quantidade de horas de orientação em projeto final de curso */
	@Column(name="qt_orientando_projeto_final")
	private long qtdOrientandoProjetoFinal;
	
	/** Representa a quantidade de horas de orientação em especialização */
	@Column(name="qt_orientando_especializacao")
	private long qtdOrientandoEspecializacao;
	
	/** Representa a quantidade de horas de orientação em mestrado */
	@Column(name="qt_orientando_mestrado")
	private long qtdOrientandoMestrado;
	
	/** Representa a quantidade de horas de orientação em Doutorado */
	@Column(name="qt_orientando_doutorado")
	private long qtdOrientandoDoutorado;
	
	/** Representa a quantidade de horas de orientação em mestrado profissinal */
	@Column(name="qt_orientando_mestrado_prof")
	private long qtdOrientandoMestradoProf;

	/** Representa a quantidade de horas de orientação em mestrado profissinal */
	@Column(name="qt_orientando_doutorado_prof")
	private long qtdOrientandoDoutoradoProf;
	
	/** Represenmta a quantidade de participações em projeto */
	@Column(name="qt_participacao_projeto")
	private long qtdParticipacaoProjeto;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Data e hora do inicio do vínculo do docente com a ies */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio_vinculo_ies")
	private Date dtInicioVinculoIes;
	
	
	/** Transient que indica se pertence a uma Instituição de Ensino vinculada a uma proposta */
	@Transient
	private boolean pertenceIesVinculadaProposta;
	
	/** Transient que indica propostas de produções complementares associadas a o Docente */
	@Transient
	private List<PropostaQuantProducaoDocente> producoesComplementares;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		propostaPrograma = new PropostaPrograma();
		pessoaJuridica = new PessoaJuridica();
		categoria = new CategoriaDocente();
		producoesComplementares = new ArrayList<PropostaQuantProducaoDocente>();
		inicializaPessoa();
	}

	public PropostaDocente clone(){
		PropostaDocente propDocente = CloneUtil.clone(this);
		
		propDocente.pessoa = CloneUtil.clone(this.pessoa);
		propDocente.propostaPrograma = CloneUtil.clone(this.propostaPrograma);
		propDocente.pessoaJuridica = CloneUtil.clone(this.pessoaJuridica);
		
		return propDocente;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public PessoaFisicaPre getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisicaPre pessoa) {
		this.pessoa = pessoa;
	}
	
	/**
	 * Responsável por inicializar os dados da pessoa
	 */
	public void inicializaPessoa(){
		pessoa = new PessoaFisicaPre();
		pessoa.setIdentificador(new IdentificadorRegistradoPre());
		pessoa.setAbreviatura(new NomeAbntPre());
		pessoa.setCorreioEletronico(new CorreioEletronicoPre());
		
		pessoa.setPais(new Pais());
		pessoa.getPais().setId(Pais.PAIS_BRASIL);
		
		pessoa.getIdentificador().setTipo(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		
		pessoa.setTituloPessoaFisica(new TituloPessoaFisicaPre());
		pessoa.getTituloPessoaFisica().setAreaConhecimento(new AreaConhecimento());
		pessoa.getTituloPessoaFisica().setInstituicaoEnsino(new InstituicaoEnsino());
		pessoa.getTituloPessoaFisica().setGrauAcademico(new GrauAcademico());
		pessoa.getTituloPessoaFisica().setPais(new Pais());
		
		pessoa.setNomesAbreviados(new ArrayList<NomeAbntPre>());
		pessoa.setNomesAbreviadosRemovidos(new ArrayList<NomeAbntPre>());
	}

	public PessoaJuridica getPessoaJuridica() {
		return pessoaJuridica;
	}

	public void setPessoaJuridica(PessoaJuridica pessoaJuridica) {
		this.pessoaJuridica = pessoaJuridica;
	}

	public long getHorasDedicacaoIes() {
		return horasDedicacaoIes;
	}

	public void setHorasDedicacaoIes(long horasDedicacaoIes) {
		this.horasDedicacaoIes = horasDedicacaoIes;
	}

	public long getHorasDedicacaoPrograma() {
		return horasDedicacaoPrograma;
	}

	public void setHorasDedicacaoPrograma(long horasDedicacaoPrograma) {
		this.horasDedicacaoPrograma = horasDedicacaoPrograma;
	}

	public CategoriaDocente getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaDocente categoria) {
		this.categoria = categoria;
	}

	public boolean isDedicacaoExclusiva() {
		return dedicacaoExclusiva;
	}

	public void setDedicacaoExclusiva(boolean dedicacaoExclusiva) {
		this.dedicacaoExclusiva = dedicacaoExclusiva;
	}

	public long getQtdOrientandoIniciacao() {
		return qtdOrientandoIniciacao;
	}

	public void setQtdOrientandoIniciacao(long qtdOrientandoIniciacao) {
		this.qtdOrientandoIniciacao = qtdOrientandoIniciacao;
	}

	public long getQtdOrientandoProjetoFinal() {
		return qtdOrientandoProjetoFinal;
	}

	public void setQtdOrientandoProjetoFinal(long qtdOrientandoProjetoFinal) {
		this.qtdOrientandoProjetoFinal = qtdOrientandoProjetoFinal;
	}

	public long getQtdOrientandoEspecializacao() {
		return qtdOrientandoEspecializacao;
	}

	public void setQtdOrientandoEspecializacao(long qtdOrientandoEspecializacao) {
		this.qtdOrientandoEspecializacao = qtdOrientandoEspecializacao;
	}

	public long getQtdOrientandoMestrado() {
		return qtdOrientandoMestrado;
	}

	public void setQtdOrientandoMestrado(long qtdOrientandoMestrado) {
		this.qtdOrientandoMestrado = qtdOrientandoMestrado;
	}

	public long getQtdOrientandoDoutorado() {
		return qtdOrientandoDoutorado;
	}

	public void setQtdOrientandoDoutorado(long qtdOrientandoDoutorado) {
		this.qtdOrientandoDoutorado = qtdOrientandoDoutorado;
	}

	public long getQtdOrientandoMestradoProf() {
		return qtdOrientandoMestradoProf;
	}

	public void setQtdOrientandoMestradoProf(long qtdOrientandoMestradoProf) {
		this.qtdOrientandoMestradoProf = qtdOrientandoMestradoProf;
	}

	public long getQtdParticipacaoProjeto() {
		return qtdParticipacaoProjeto;
	}

	public void setQtdParticipacaoProjeto(long qtdParticipacaoProjeto) {
		this.qtdParticipacaoProjeto = qtdParticipacaoProjeto;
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

	public boolean isPertenceIesVinculadaProposta() {
		return pertenceIesVinculadaProposta;
	}

	public void setPertenceIesVinculadaProposta(boolean pertenceIesVinculadaProposta) {
		this.pertenceIesVinculadaProposta = pertenceIesVinculadaProposta;
	}
	
	public List<PropostaQuantProducaoDocente> getProducoesComplementares() {
		return producoesComplementares;
	}

	public void setProducoesComplementares(
			List<PropostaQuantProducaoDocente> producoesComplementares) {
		this.producoesComplementares = producoesComplementares;
	}

	public Date getDtInicioVinculoIes() {
		return dtInicioVinculoIes;
	}

	public void setDtInicioVinculoIes(Date dtInicioVinculoIes) {
		this.dtInicioVinculoIes = dtInicioVinculoIes;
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
		
		if(obj instanceof PropostaDocente){
			if(this.getId() != 0)
				return ((PropostaDocente)obj).getId() == this.getId();
		}
		return false;
	}

	public long getQtdOrientandoDoutoradoProf() {
		return qtdOrientandoDoutoradoProf;
	}

	public void setQtdOrientandoDoutoradoProf(long qtdOrientandoDoutoradoProf) {
		this.qtdOrientandoDoutoradoProf = qtdOrientandoDoutoradoProf;
	}

}
