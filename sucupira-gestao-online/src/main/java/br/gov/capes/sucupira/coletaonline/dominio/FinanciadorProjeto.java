package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;

/**
 * Entidade que relaciona um Financiador a um Projeto de Pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="agencia_fomento_projeto", schema="ppg_online")
public class FinanciadorProjeto implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_AGENCIA_FOMENTO_PROJETO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_financiador_projeto")
	private long id;
	
	/** Representa a natureza do financiamento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_natureza_financiamento")
	private NaturezaFinanciamento natureza;
	
	/** Representa o projeto de pesquisa no qual o financiador vai ser responsável */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_projeto_pesquisa")
	private ProjetoPesquisa projeto;
	
	/** Representa o programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o programa financiador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_financiador")
	private ProgramaFinanciador programaFinanciador;
	
	/** Data de início do financiamento do projeto de pesquisa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_INICIO")
	private Date dataInicio;
	
	/** Data de fim do financiamento do projeto de pesquisa */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		natureza = new NaturezaFinanciamento();
		projeto = new ProjetoPesquisa();
		programa = new Programa();
		programaFinanciador = new ProgramaFinanciador();
		programaFinanciador.setProgramaCapes(new ProgramaCapes());
		programaFinanciador.setProgramaExterno(new ProgramaFomentoExterno());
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
		
		if(obj instanceof FinanciadorProjeto){
			if(this.getId() != 0)
				return ((FinanciadorProjeto)obj).getId() == this.getId();
		}
		return false;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public NaturezaFinanciamento getNatureza() {
		return natureza;
	}

	public void setNatureza(NaturezaFinanciamento natureza) {
		this.natureza = natureza;
	}

	public ProjetoPesquisa getProjeto() {
		return projeto;
	}

	public void setProjeto(ProjetoPesquisa projeto) {
		this.projeto = projeto;
	}

	public ProgramaFinanciador getProgramaFinanciador() {
		return programaFinanciador;
	}
	
	public Pessoa getPessoa() {
		return programaFinanciador.getFinanciador().getPessoa();
	}

	public void setProgramaFinanciador(ProgramaFinanciador programaFinanciador) {
		this.programaFinanciador = programaFinanciador;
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

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

}
