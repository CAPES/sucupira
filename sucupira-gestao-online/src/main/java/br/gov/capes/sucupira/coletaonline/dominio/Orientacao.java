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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;

/**
 * Entidade que representa a orientação
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="orientacao", schema="ppg_online")
public class Orientacao implements PersistDBLog, ICloneable<Orientacao> {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_ORIENTACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_orientacao")
	private long id;

	/** Representa o relacionamento pessoa associado ao orientador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_rel_orientador")
	private RelacionamentoPessoa relacionamentoOrientador;

	/** Representa o relacionamento pessoa associado ao Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_rel_discente")
	private RelacionamentoPessoa relacionamentoDiscente;
	
	/** Representa o Discente associado a orientação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_discente")
	private Discente discente;
	
	/** Representa a data de início da orientação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio_orientacao")
	private Date inicio;
	
	/** Representa a data de fim da orientação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim_orientacao")
	private Date fim;
	
	/** Indica se é o principal orientador */
	@Column(name="in_principal")
	private boolean inPrincipal;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Date de exclusão da orientação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_EXCLUSAO")
	private Date dataExclusao;
	
	/** Data usada na lista de orientadores do discente */
	@Transient	
	private int indexColecao;
	
	/**
	 * Construtor padrão
	 */
	public Orientacao(){
		relacionamentoOrientador = new RelacionamentoPessoa();
		relacionamentoDiscente = new RelacionamentoPessoa();
	}
	
	public Orientacao(long id){
		this.id = id;
	}
	
	@Override
	public Orientacao clone(){
		Orientacao orientacao = new Orientacao();
		orientacao.id = this.id;
		orientacao.relacionamentoDiscente = CloneUtil.cloneCloneable(this.relacionamentoDiscente);
		orientacao.relacionamentoOrientador = CloneUtil.cloneCloneable(this.relacionamentoOrientador);
		orientacao.discente = CloneUtil.clone(this.discente);
		orientacao.inicio = this.inicio;
		orientacao.fim = this.fim;
		orientacao.inPrincipal = this.inPrincipal;
		orientacao.dataExclusao = this.dataExclusao;
		
		return orientacao;
	}
	
	/**
	 * Retorna o tipo de orientador
	 * 
	 * @return
	 */
	public String dsTipoOrientacaoOrientador(){
		if(relacionamentoOrientador == null || relacionamentoOrientador.getTipoRelacionamento() == null)
			return "";
		
		if(relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA)
			return "Docente";
		else if(relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO)
			return "Participante Externo";
		else if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC)
			return "Pós-Doc";
		else if (relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO)
			return "Egresso";
	
		return "";
	}
	
	public boolean isDocente(){
		if (relacionamentoOrientador != null && relacionamentoOrientador.getTipoRelacionamento() != null)
			return relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA;
		
		return false;
	}
	
	public boolean isParticipanteExterno(){
		if (relacionamentoOrientador != null && relacionamentoOrientador.getTipoRelacionamento() != null)
			return relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO;
		
		return false;
	}

	public boolean isPosDoc() {
		if (relacionamentoOrientador != null && relacionamentoOrientador.getTipoRelacionamento() != null)
			return relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC;
		return false;
	}
	public boolean isPosDocOrDocente() {
		if (relacionamentoOrientador != null && relacionamentoOrientador.getTipoRelacionamento() != null)
			return relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC
					| relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA;
		return false;
	}
	
	public boolean isEgresso(){
		if (relacionamentoOrientador != null && relacionamentoOrientador.getTipoRelacionamento() != null)
			return relacionamentoOrientador.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO;
		return false;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public boolean isInPrincipal() {
		return inPrincipal;
	}

	public void setInPrincipal(boolean inPrincipal) {
		this.inPrincipal = inPrincipal;
	}
	

	public Pessoa getPessoaOrientador(){
		if(relacionamentoOrientador != null && relacionamentoOrientador.getSubPapel() != null)
			return relacionamentoOrientador.getSubPapel().getPessoa();
		
		return null;
	}

	public RelacionamentoPessoa getRelacionamentoOrientador() {
		return relacionamentoOrientador;
	}

	public void setRelacionamentoOrientador(RelacionamentoPessoa relacionamentoOrientador) {
		this.relacionamentoOrientador = relacionamentoOrientador;
	}

	public RelacionamentoPessoa getRelacionamentoDiscente() {
		return relacionamentoDiscente;
	}

	public void setRelacionamentoDiscente(RelacionamentoPessoa relacionamentoDiscente) {
		this.relacionamentoDiscente = relacionamentoDiscente;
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
		
		if(obj instanceof Orientacao){
			if(this.getId() != 0)
				return ((Orientacao)obj).getId() == this.getId();
		}
		return false;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	public int getIndexColecao() {
		return indexColecao;
	}

	public void setIndexColecao(int indexColecao) {
		this.indexColecao = indexColecao;
	}

	/**
	 * Retorna se o orientador está vigente
	 * 
	 * @return
	 */
	public boolean isVigente() {
		Date dataAtual = CalendarUtil.descartarHoras(new Date());
		
		if(inicio.after(dataAtual))
			return false;
		else if(fim != null && fim.before(dataAtual))
			return false;
		
		return true;
	}

	/**
	 * Retorna o tipo de orientador
	 * 
	 * @return
	 */
	public String getNomeCategoriaOrientador(){
		if(relacionamentoOrientador == null || ValidatorUtil.isEmpty(relacionamentoOrientador.getPessoa().getId()))
			return "";
		
		String tipo = dsTipoOrientacaoOrientador();
		
		if(ValidatorUtil.isNotEmpty(relacionamentoOrientador.getPessoa().getId()))
			return relacionamentoOrientador.getPessoa().getNmPessoa() + ((tipo.isEmpty()) ? "" : " ("+tipo+")");
		
		return "";

	}
	
}
