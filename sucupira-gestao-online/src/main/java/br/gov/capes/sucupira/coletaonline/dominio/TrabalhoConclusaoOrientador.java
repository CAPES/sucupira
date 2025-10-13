package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Entidade que relaciona o trabalho de conclusão e orientador
 * 
 * @author Thiago Adelino
 *
 */

@Entity
@Table(name="trabalho_conclusao_orientacao", schema="ppg_online")
public class TrabalhoConclusaoOrientador implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_TRABALHO_CONCLUSAO_ORIENTAC", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_trabalho_conc_orientador")
	private long id;
	
	/** Representa o trabalho de conclusão de curso */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_trabalho_conclusao")
	private TrabalhoConclusao trabalhoConclusao;
	
	/** Represente o relacionamento pessoa associado ao orientador */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_REL_AUTOR")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Representa a Orientação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_ORIENTACAO")
	private Orientacao orientacao;
	
	/** Indica se é o orientador principal */
	@Column(name="in_principal")
	private boolean inPrincipal;

	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor padrão
	 */
	public TrabalhoConclusaoOrientador(){
		
	}
	
	/**
	 * Construtor com parâmetros
	 */
	public TrabalhoConclusaoOrientador(long id, TrabalhoConclusao trabalhoConclusao,
			RelacionamentoPessoa relacionamentoPessoa, Orientacao orientacao, boolean inPrincipal) {
		super();
		this.id = id;
		this.trabalhoConclusao = trabalhoConclusao;
		this.relacionamentoPessoa = relacionamentoPessoa;
		this.orientacao = orientacao;
		this.inPrincipal = inPrincipal;
	}

	public void init(){
		setRelacionamentoPessoa(new RelacionamentoPessoa());
		getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
		getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
		setOrientacao(new Orientacao());
	}
	
	/**
	 * Retorna o relacionamento da orientação
	 * @return
	 */
	public RelacionamentoPessoa getRelacionamentoOrientador(){
		RelacionamentoPessoa rel = null;
		
		if(orientacao != null && orientacao.getRelacionamentoOrientador() != null)
			rel = orientacao.getRelacionamentoOrientador();
		
		return rel;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TrabalhoConclusao getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(TrabalhoConclusao trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
	}

	public boolean isInPrincipal() {
		return inPrincipal;
	}

	public void setInPrincipal(boolean inPrincipal) {
		this.inPrincipal = inPrincipal;
	}

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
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

	public Orientacao getOrientacao() {
		return orientacao;
	}

	public void setOrientacao(Orientacao orientacao) {
		this.orientacao = orientacao;
	}
	
}
