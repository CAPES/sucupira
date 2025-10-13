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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;

/**
 * Entidade que relaciona o participante externo e programaIes
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="participante_ppg_ies",schema="ppg_online")
public class ParticipanteProgramaIes implements PersistDBLog, IPessoaCategoriaMembro{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_PARTICIPANTE_PPG_IES", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PARTICIPANTE_PPG_IES")
	private long id;

	/** Indica a intituição de ensino de origem de um participante externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_instituicao_ensino_origem", referencedColumnName="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsinoOrigem;
	
	/** Representa o relacionamento pessoa associado ao participante externo */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Representa programa de pós-graduação da Instituição de Ensino */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	/** Indica o programa que o participante externo pertence */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	/** Lista os tipos de participação referentes aos participantes externos */
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "participanteProgramaIes")
	private List<TipoParticipacaoParticipanteExterno> tiposParticipacao;
	
	/** Transient que representa uma lista de produções intelectuais */
	@Transient
	private List<Producao> producoes;
	
	/** Indica o identificador referente a foto de participantes externos */
	@Transient
	private long idAddParticipante;
	
	@Transient
	private SicaBolsaPessoa sicaBolsaPessoa;
	
	/**
	 * Construtor padrão
	 */
	public ParticipanteProgramaIes(){
		
	}
	
	/**
	 * Incicializador dos objetos
	 */
	public void inicializaObjs(){
		this.relacionamentoPessoa = new RelacionamentoPessoa();
		this.relacionamentoPessoa.setSubPapel(new PapelPessoa());
		this.relacionamentoPessoa.getSubPapel().setPessoa(new PessoaFisica());
	}
	
	public ParticipanteProgramaIes(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}
	
	public Programa getPrograma(){
		if(programaInstituicaoEnsino != null)
			return programaInstituicaoEnsino.getPrograma();
		
		return null;
	}
	
	public InstituicaoEnsino getInstituicaoEnsino(){
		if(programaInstituicaoEnsino != null)
			return programaInstituicaoEnsino.getInstituicaoEnsino();
		
		return null;
	}

	public void setProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}

	public List<TipoParticipacaoParticipanteExterno> getTiposParticipacao() {
		return tiposParticipacao;
	}

	public void setTiposParticipacao(
			List<TipoParticipacaoParticipanteExterno> tiposParticipacao) {
		this.tiposParticipacao = tiposParticipacao;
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
		ParticipanteProgramaIes other = (ParticipanteProgramaIes) obj;
		if (id != other.id)
			return false;
		return true;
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

	public InstituicaoEnsino getInstituicaoEnsinoOrigem() {
		return instituicaoEnsinoOrigem;
	}

	public void setInstituicaoEnsinoOrigem(InstituicaoEnsino instituicaoEnsinoOrigem) {
		this.instituicaoEnsinoOrigem = instituicaoEnsinoOrigem;
	}

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
	}
	
	public Pessoa getPessoa() {
		if (relacionamentoPessoa != null)
			return relacionamentoPessoa.getPessoa();
		return null;
	}
	
	public PessoaFisica getPessoaFisica() {
		PessoaFisica fisica = null;
		if(relacionamentoPessoa != null)
			fisica = relacionamentoPessoa.getPessoaFisica();
		return fisica;
	}

	/**
	 * Retorna a descrição dos tipos de participação do participante externo
	 * 
	 * @return
	 */
	public String getDescricaoTipoParticipacao(){
		String retorno = "";
		
		if(tiposParticipacao != null && !tiposParticipacao.isEmpty()){
			
			List<TipoParticipacao> tipos = new ArrayList<TipoParticipacao>();
			for(TipoParticipacaoParticipanteExterno tpp : tiposParticipacao){
				if(!tipos.contains(tpp.getTipoParticipacao()))
					tipos.add(tpp.getTipoParticipacao());
			}
			
			for(int i=0; i<tipos.size(); i++){
				retorno += tipos.get(i).getNome() + (i == (tipos.size()-1) ? "" : ", ");
			}
		}
		
		return retorno;
	}
	
	/**
	 * Verifica se o participante externo está vinculado ao programa em um deterninado ano
	 * 
	 * @param ano
	 * @return
	 */
	public boolean isVinculado(int ano){
		
		if(tiposParticipacao == null)
			return true;		
		
		for(TipoParticipacaoParticipanteExterno tppe : tiposParticipacao) {
			if(CalendarUtil.getAno(tppe.getDataInicio()) <= ano) {
				if(tppe.getDataFim() == null) {
					return true;
				}
			}
		}
		
		return false;
	}
	
	public Long anoDesativacao() {
		if (ValidatorUtil.isEmpty(tiposParticipacao))
			return null;
		
		long anoDesativacao = 0;
		
		for (TipoParticipacaoParticipanteExterno tpp : tiposParticipacao) {
			if (ValidatorUtil.isNotEmpty(tpp.getDataFim())) {
				if (tpp.getDataFim().after(new Date()))
					return null;
				if (CalendarUtil.getAno(tpp.getDataFim()) > anoDesativacao)
					anoDesativacao = CalendarUtil.getAno(tpp.getDataFim());
			} else
				return null;
		}
		
		return anoDesativacao;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public long getIdAddParticipante() {
		return idAddParticipante;
	}

	public void setIdAddParticipante(long idAddParticipante) {
		this.idAddParticipante = idAddParticipante;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public SicaBolsaPessoa getSicaBolsaPessoa() {
		return sicaBolsaPessoa;
	}

	public void setSicaBolsaPessoa(SicaBolsaPessoa sicaBolsaPessoa) {
		this.sicaBolsaPessoa = sicaBolsaPessoa;
	}

	public SicaBolsa getSicaBolsa() {
		if(sicaBolsaPessoa != null)
			return sicaBolsaPessoa.getSicaBolsa();
		return null;
	}
	
}