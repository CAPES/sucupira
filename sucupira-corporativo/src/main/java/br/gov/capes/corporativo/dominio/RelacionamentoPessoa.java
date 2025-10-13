package br.gov.capes.corporativo.dominio;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDateTime;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.cadastropessoas.modelo.HistoricoRelacionamento;
import br.gov.capes.cadastropessoas.modelo.Papel;
import br.gov.capes.cadastropessoas.modelo.Relacionamento;
import br.gov.capes.cadastropessoas.modelo.TipoRelacionamento;

/**
 * Entidade representa o relacionamento Pessoa
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Immutable
@Table(name="relacionamento_pessoa", schema="corporativo")
public class RelacionamentoPessoa implements PersistDBLog, DominioServicoPessoa<Relacionamento>, ICloneable<RelacionamentoPessoa> {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_RELACIONAMENTO_PESSOA", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_relacionamento")
	private long id;
	
	/** Representa o sub papel */				
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_sub_papel",referencedColumnName="id_papel_pessoa")
	private PapelPessoa subPapel;
	
	/** Associa o papel pessoa ao relacionamento pessoa (superPapel) */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_super_papel",referencedColumnName="id_papel_pessoa")
	private PapelPessoa superPapel;
	
	/** Representa o tipo de relacionamento */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_relacionamento")
	private TipoRelacionamentoPessoa tipoRelacionamento;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o relacionamento de ocorrência */
	@OneToMany(mappedBy="relacionamento",fetch=FetchType.LAZY)
	private List<RelacionamentoOcorrencia> relacionamentosOcorrencia;
	
	/** Transient que indica seleção */
	@Transient
	private boolean selecionado;
	
	/** Transient que indica relator */
	@Transient
	private boolean relator;
	
	/**
	 * Construtor
	 */
	public RelacionamentoPessoa() {

	}
	
	/**
	 * Responsável por inicializar os dados
	 */
	public void inicializarDados(){
		subPapel = new PapelPessoa();
		superPapel = new PapelPessoa();
		tipoRelacionamento = new TipoRelacionamentoPessoa();
	}
	
	public RelacionamentoPessoa(long id) {
		this.id = id;
	}
	
	@Override
	public RelacionamentoPessoa clone() {
		RelacionamentoPessoa relacionamento = CloneUtil.clone(this);
		relacionamento.relacionamentosOcorrencia = null;
		relacionamento.subPapel = CloneUtil.cloneCloneable(this.subPapel);
		relacionamento.superPapel = CloneUtil.cloneCloneable(this.superPapel);
		relacionamento.tipoRelacionamento = CloneUtil.cloneCloneable(this.tipoRelacionamento);
		return relacionamento;
	}
	
	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public PapelPessoa getSuperPapel() {
		return superPapel;
	}

	public void setSuperPapel(PapelPessoa superPapel) {
		this.superPapel = superPapel;
	}

	public PapelPessoa getSubPapel() {
		return subPapel;
	}

	public void setSubPapel(PapelPessoa subPapel) {
		this.subPapel = subPapel;
	}
	
	public Pessoa getPessoa(){
		if(subPapel != null)
			return subPapel.getPessoa();
		
		return null;
	}
	
	/**
	 *  Responsável por retornar pessoa física
	 * 
	 * @return
	 */
	public PessoaFisica getPessoaFisica(){
		if(subPapel != null && subPapel.getPessoa() != null)
			return (PessoaFisica)subPapel.getPessoa();
		else
			return null;
	}
	
	/**
	 * Responsável por retornar pessoa jurídica
	 * 
	 * @return
	 */
	public PessoaJuridica getPessoaJuridica(){
		if(subPapel != null && subPapel.getPessoa() != null)
			return (PessoaJuridica)subPapel.getPessoa();
		else
			return null;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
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

	public TipoRelacionamentoPessoa getTipoRelacionamento() {
		return tipoRelacionamento;
	}

	public void setTipoRelacionamento(TipoRelacionamentoPessoa tipoRelacionamento) {
		this.tipoRelacionamento = tipoRelacionamento;
	}

	public List<RelacionamentoOcorrencia> getRelacionamentosOcorrencia() {
		return relacionamentosOcorrencia;
	}

	public void setRelacionamentosOcorrencia(
			List<RelacionamentoOcorrencia> relacionamentosOcorrencia) {
		this.relacionamentosOcorrencia = relacionamentosOcorrencia;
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
		
		if(obj instanceof RelacionamentoPessoa){
			if(this.getId() != 0)
				return ((RelacionamentoPessoa)obj).getId() == this.getId();
		}
		return false;
	}
	
	/**
	 * Verifica se é Docente
	 * 
	 * @return
	 */
	public boolean isDocente(){
		return tipoRelacionamento != null && tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA;
	}
	
	/**
	 * Verifica se é Discente
	 * 
	 * @return
	 */
	public boolean isDiscente(){
		return tipoRelacionamento != null &&  tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_DISCENCIA;
	}


    public boolean isEgresso(){
        return tipoRelacionamento != null &&  tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_EGRESSO;
    }
	
	/**
	 * Verifica se é Participante Exteno
	 * 
	 * @return
	 */
	public boolean isParticipanteExterno(){
		return tipoRelacionamento != null &&  tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO;
	}

	public boolean isPosDoc() {
		return tipoRelacionamento != null && tipoRelacionamento.getId() == TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC;
	}
	

	@Override
	public void dtoToDominio(Relacionamento dto) {
		if(dto.getId() != null)
			this.setId(dto.getId());
		if(dto.getSubPapel() != null){
			this.setSubPapel(new PapelPessoa());
			this.getSubPapel().dtoToDominio(dto.getSubPapel());
		}
		if(dto.getSuperPapel() != null){
			this.setSuperPapel(new PapelPessoa());
			this.getSuperPapel().dtoToDominio(dto.getSuperPapel());
		}
		if(dto.getTipoRelacionamento() != null){
			this.setTipoRelacionamento(new TipoRelacionamentoPessoa());
			this.getTipoRelacionamento().dtoToDominio(dto.getTipoRelacionamento());
		}
		
		if (dto.getDataUltimaAlteracao() != null) {
			this.setDhUltimaAlteracao(dto.getDataUltimaAlteracao().toDate());
		}
		
		if(dto.getHistorico() != null){
			this.setRelacionamentosOcorrencia(new ArrayList<RelacionamentoOcorrencia>());
			for (HistoricoRelacionamento ocorrenciaDTO : dto.getHistorico()) {
				RelacionamentoOcorrencia ocorrencia = new RelacionamentoOcorrencia();
				ocorrencia.dtoToDominio(ocorrenciaDTO);
				ocorrencia.setRelacionamento(this);
				this.getRelacionamentosOcorrencia().add(ocorrencia);
			}
		}
		
	}

	@Override
	public void dominioToDto(Relacionamento dto) {
		if(this.getId() > 0)
			dto.setId(this.getId());
		if(this.getSubPapel() != null){
			dto.setSubPapel(new Papel());
			this.getSubPapel().dominioToDto(dto.getSubPapel());
		}
		if(this.getSuperPapel() != null){
			dto.setSuperPapel(new Papel());
			this.getSuperPapel().dominioToDto(dto.getSuperPapel());
		}
		
		if(this.getTipoRelacionamento() != null){
			dto.setTipoRelacionamento(new TipoRelacionamento());
			this.getTipoRelacionamento().dominioToDto(dto.getTipoRelacionamento());
		}
		if(this.getDhUltimaAlteracao() != null)
			dto.setDataUltimaAlteracao(LocalDateTime.fromDateFields(this.getDhUltimaAlteracao()));
		dto.setUsuarioUltimaAlteracao(this.getDsUsuarioUltimaAlteracao());
		
		if(this.getRelacionamentosOcorrencia() != null){
			for (RelacionamentoOcorrencia ocorrencia : relacionamentosOcorrencia) {
				HistoricoRelacionamento ocorrenciaDTO = new HistoricoRelacionamento();
				ocorrencia.dominioToDto(ocorrenciaDTO);
				dto.getHistorico().add(ocorrenciaDTO);
			}
		}
		
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public boolean isRelator() {
		return relator;
	}

	public void setRelator(boolean relator) {
		this.relator = relator;
	}

}
