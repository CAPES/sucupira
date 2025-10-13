package br.gov.capes.corporativo.dominio;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Immutable;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.cadastropessoas.modelo.TipoPapel;
import br.gov.capes.cadastropessoas.modelo.TipoRelacionamento;

/**
 * Entidade que representa o tipo de relacionamento pessoa
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_relacionamento_pessoa", schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
@Immutable
public class TipoRelacionamentoPessoa implements PersistDB, DominioServicoPessoa<TipoRelacionamento>, ICloneable<TipoRelacionamentoPessoa>{
	
	public static final long COORDENADOR_PROGRAMA_GERAL = 1;
	
	public static final long TIPO_DISCENCIA = 2;
	
	public static final long TIPO_DOCENCIA = 3;

	public static final long TIPO_BOLSA = 4;
	
	public static final long TIPO_PARTICIPANTE_EXTERNO = 45;
	
	public static final long ASSESSOR_TECNICO_PRO_REITORIA = 41;
	
	public static final long ASSESSOR_TECNICO_PROGRAMA = 42;
	
	public static final long REPRESENTACAO_AREA = 13;
	
	public static final long CONSULTORIA = 12;
	
	public static final long TIPO_PRO_REITOR = 11;

	public static final long TIPO_RELACIONAMENTO_PESQUISA_POS_DOC = 59;

    public static final long TIPO_RELACIONAMENTO_EGRESSO = 60;
    
    public static final long TIPO_RELACIONAMENTO_SECRETARIO_PPG = 61;
	
	private static Map<Long, String> descricao;
	
	static{
		descricao = new HashMap<Long, String>();
		descricao.put(TIPO_DISCENCIA, "DISCENTE");
		descricao.put(TIPO_DOCENCIA, "DOCENTE");
		descricao.put(TIPO_PARTICIPANTE_EXTERNO, "PARTICIPANTE EXTERNO");
		descricao.put(COORDENADOR_PROGRAMA_GERAL, "COORDENADOR DE PROGRAMA");
		descricao.put(TIPO_BOLSA, "BOLSISTA");
		descricao.put(TIPO_RELACIONAMENTO_PESQUISA_POS_DOC, "PÓS-DOC");
        descricao.put(TIPO_RELACIONAMENTO_EGRESSO, "EGRESSO");
	}
	
	/** Identificador da entidade */
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(name="id_tipo_relacionamento")
	private long id;
	
	/** Tipo do relacionamento */
	@Column(name="ds_tipo_relacionamento")
	private String dsTipoRelacionamento;
	
	/** Representa o tipo sub papel pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_sub_papel", referencedColumnName="id_tipo_papel")
	private TipoPapelPessoa tipoSubPapel;
	
	/** Representa o tipo super papel pessoa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_super_papel", referencedColumnName="id_tipo_papel")
	private TipoPapelPessoa tipoSuperPapel;
	
	/** Indica informações sobre a área de avaliação */
	@Column(name="in_informacao_area_aval",columnDefinition="char")
	private char inInformacaoAreaAval;
	
	/** Indica informações sobre o programa de pós-graduação da Instituição de Ensino */
	@Column(name="in_informacao_prog_ies",columnDefinition="char")
	private char inInformacaoProgIes;
	
	/** Indica informações sobre o programa de pós-graduação sendo CAPES */
	@Column(name="IN_INFORMACAO_PROG_CAPES",columnDefinition="char")
	private char inInformacaoProgCapes;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/**
	 * Construtor
	 */
	public TipoRelacionamentoPessoa(){
		
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 */
	public TipoRelacionamentoPessoa(long id){
		this.id = id;
	}
	
	@Override
	public TipoRelacionamentoPessoa clone(){
		TipoRelacionamentoPessoa tipoRelacionamento = CloneUtil.clone(this);
		tipoRelacionamento.tipoSubPapel = CloneUtil.cloneCloneable(this.tipoSubPapel);
		tipoRelacionamento.tipoSuperPapel = CloneUtil.cloneCloneable(this.tipoSuperPapel);
		return tipoRelacionamento;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDsTipoRelacionamento() {
		return dsTipoRelacionamento;
	}

	public void setDsTipoRelacionamento(String dsTipoRelacionamento) {
		this.dsTipoRelacionamento = dsTipoRelacionamento;
	}

	public TipoPapelPessoa getTipoSubPapel() {
		return tipoSubPapel;
	}

	public void setTipoSubPapel(TipoPapelPessoa tipoSubPapel) {
		this.tipoSubPapel = tipoSubPapel;
	}

	public TipoPapelPessoa getTipoSuperPapel() {
		return tipoSuperPapel;
	}

	public void setTipoSuperPapel(TipoPapelPessoa tipoSuperPapel) {
		this.tipoSuperPapel = tipoSuperPapel;
	}

	public char getInInformacaoAreaAval() {
		return inInformacaoAreaAval;
	}

	public void setInInformacaoAreaAval(char inInformacaoAreaAval) {
		this.inInformacaoAreaAval = inInformacaoAreaAval;
	}

	public char getInInformacaoProgIes() {
		return inInformacaoProgIes;
	}

	public void setInInformacaoProgIes(char inInformacaoProgIes) {
		this.inInformacaoProgIes = inInformacaoProgIes;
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

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public char getInInformacaoProgCapes() {
		return inInformacaoProgCapes;
	}

	public void setInInformacaoProgCapes(char inInformacaoProgCapes) {
		this.inInformacaoProgCapes = inInformacaoProgCapes;
	}
	
	@Override
	public void dtoToDominio(TipoRelacionamento dto) {
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		this.setDsTipoRelacionamento(dto.getNome());
		
		if(dto.getTipoSubPapel() != null){
			this.setTipoSubPapel(new TipoPapelPessoa());
			this.getTipoSubPapel().dtoToDominio(dto.getTipoSubPapel());
		}
		
		if(dto.getTipoSuperPapel() != null){
			this.setTipoSuperPapel(new TipoPapelPessoa());
			this.getTipoSuperPapel().dtoToDominio(dto.getTipoSuperPapel());
		}
		
	}

	@Override
	public void dominioToDto(TipoRelacionamento dto) {
		if(this.getId() > 0)
			dto.setId(this.getId());
		dto.setNome(this.getDsTipoRelacionamento());
		
		if(this.getTipoSubPapel() != null){
			dto.setTipoSubPapel(new TipoPapel());
			this.getTipoSubPapel().dominioToDto(dto.getTipoSubPapel());
		}

		if(this.getTipoSuperPapel() != null){
			dto.setTipoSuperPapel(new TipoPapel());
			this.getTipoSuperPapel().dominioToDto(dto.getTipoSuperPapel());
		}
		
	}
	
	public static String getTipoDescricao(long id){
		return descricao.get(id);
	}
	
}
