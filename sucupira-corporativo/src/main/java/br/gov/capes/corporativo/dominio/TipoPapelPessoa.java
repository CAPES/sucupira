package br.gov.capes.corporativo.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.cadastropessoas.modelo.TipoPapel;

/**
 * Entidade que representa o tipo de papel que uma pessoa vai ter
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_papel_pessoa", schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoPapelPessoa implements PersistDB, DominioServicoPessoa<TipoPapel>, ICloneable<TipoPapelPessoa>{
	
	/** Tipo do papel pessoa */
	public static final long TIPO_PAPEL_DISCENTE = 3;
	public static final long TIPO_PAPEL_IES = 4;
	public static final long TIPO_PAPEL_IES_MANTENEDOR = 13;
	public static final long TIPO_PAPEL_DOCENTE = 5;
	public static final long TIPO_PAPEL_VINCULO_TRABALHO = 6;
	public static final long TIPO_AGENCIA_FOMENTO = 7;
	public static final long TIPO_PAPEL_COORDENADOR_PROGRAMA = 14;
	public static final long TIPO_PAPEL_PRO_REITOR = 45;
	public static final long TIPO_PAPEL_DIRIGENTE_INSTITUICAO = 277;
	public static final long TIPO_PAPEL_COORDENADOR_AREA = 262;
	public static final long TIPO_PAPEL_FINANCIADOR = TIPO_AGENCIA_FOMENTO; 
	public static final long TIPO_PAPEL_PARTICIPANTE_EXTERNO = 286;
	public static final long ASSESSOR_TECNICO_PRO_REITORIA = 281;	
	public static final long TIPO_PAPEL_COORDENADOR_PROGRAMA_LOCAL = 282;
	public static final long ASSESSOR_TECNICO_PROGRAMA = 283;
	public static final long REPRESENTANTE_AREA = 20;
	public static final long TIPO_PAPEL_GESTOR_DAV = 21;
	public static final long TIPO_PAPEL_GESTOR_CAPES = 41;
	public static final long CONSULTOR = 18;
	public static final long REFERENCIA_CONSULTOR = 273;
	public static final long USUARIO_SISTEMA = 22;
	public static final long DIRIGENTE_SOCIEDADE_CIENTIFICA = 306;
	public static final long SOCIEDADE_CIENTIFICA = 305;
	public static final long TIPO_PAPEL_PESQUISADOR = 295;
    public static final long TIPO_PAPEL_EGRESSO = 307;
    public static final long TIPO_PAPEL_SECRETARIO_PROGRAMA = 308;
	
	/**
	 * Variável auxiliar usada quando não se sabe a categoria e uma busca deve ser 
	 * feita em várias categorias. Não existe no banco
	 */
	@Transient
	public static final long TODOS = -1;
	
	/**
	 * Variável auxiliar usada quando não se sabe a categoria e uma busca não deve ser 
	 * feita em categoria alguma. Não existe no banco
	 */
	@Transient
	public static final long SEM_CATEGORIA = -2;
	
	/** Identificador da Entidade */
	@Id
	@Column(name="id_tipo_papel")
	private long id;
	
	/** Descrição do Tipo do Papel */
	@Column(name="ds_tipo_papel")
	private String descricao;
	
	/** Setor Jurídico associado ao papel pessoa */
	@Column(name="st_juridico_pessoa_papel",columnDefinition="char")
	private char stJuridicoPessoaPapel;
	
	/** Indica se permite troca */
	@Column(name="st_permite_manutencao",columnDefinition="char")
	private char stPermiteManutencao;
	
	/** Representa a área de conhecimento da pessoa */ 
	@Column(name="in_inf_area_conhecimento",columnDefinition="char")
	private String inInfAreaConhecimento;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/**
	 * Construtor
	 */
	public TipoPapelPessoa(){
		
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param id
	 */
	public TipoPapelPessoa(long id){
		this.id = id;
	}
	
	@Override
	public TipoPapelPessoa clone(){
		return CloneUtil.clone(this);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getInInfAreaConhecimento() {
		return inInfAreaConhecimento;
	}

	public void setInInfAreaConhecimento(String inInfAreaConhecimento) {
		this.inInfAreaConhecimento = inInfAreaConhecimento;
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

	public char getStJuridicoPessoaPapel() {
		return stJuridicoPessoaPapel;
	}

	public void setStJuridicoPessoaPapel(char stJuridicoPessoaPapel) {
		this.stJuridicoPessoaPapel = stJuridicoPessoaPapel;
	}

	public char getStPermiteManutencao() {
		return stPermiteManutencao;
	}

	public void setStPermiteManutencao(char stPermiteManutencao) {
		this.stPermiteManutencao = stPermiteManutencao;
	}
	
	public boolean isDocente(){
		return id == TIPO_PAPEL_DOCENTE;
	}
	
	public static boolean isDocente(long idTipoPapelPessoa){
		return idTipoPapelPessoa == TIPO_PAPEL_DOCENTE;
	}
	
	public boolean isGestorCapes(){
		return id == TIPO_PAPEL_GESTOR_CAPES;
	}
	
	public boolean isDiscente(){
		return id == TIPO_PAPEL_DISCENTE;
	}
	
	public static boolean isDiscente(long idTipoPapelPessoa){
		return idTipoPapelPessoa == TIPO_PAPEL_DISCENTE;
	}
	
	public boolean isTodos(){
		return id == TODOS;
	}
	
	public boolean isSemCategoria(){
		return id == SEM_CATEGORIA;
	}
	
	public boolean isCoordenadorPrograma(){
		return id == TIPO_PAPEL_COORDENADOR_PROGRAMA;
	}
	
	public boolean isProReitor(){
		return id == TIPO_PAPEL_PRO_REITOR;
	}
	
	public boolean isParticipanteExterno(){
		return id == TIPO_PAPEL_PARTICIPANTE_EXTERNO;
	}

	public boolean isPosDoc() {
		return id == TIPO_PAPEL_PESQUISADOR;
	}

    public boolean isEgresso() {
        return id == TIPO_PAPEL_EGRESSO;
    }
	
	public static boolean isParticipanteExterno(long idTipoPapelPessoa){
		return idTipoPapelPessoa == TIPO_PAPEL_PARTICIPANTE_EXTERNO;
	}
	
	public boolean isCoordenadorArea(){
		return id == TIPO_PAPEL_COORDENADOR_AREA;
	}
	
	public boolean isDirigenteSociedadeCientifica(){
		return id == DIRIGENTE_SOCIEDADE_CIENTIFICA;
	}
	
	public boolean isSociedadeCientifica(){
		return id == SOCIEDADE_CIENTIFICA;
	}
	
	/**
	 * Retorna uma descrição estátiva do tipo do papel
	 * @return
	 */
	public String getDescricaoEstatica(){
		String retorno = "";
		
		if(isDocente())
			retorno = "Docente";
		else if(isDiscente())
			retorno = "Discente";
		else if(isParticipanteExterno())
			retorno = "Participante Externo";
		else if (isPosDoc())
			retorno = "Pós-Doc";
		else if (isEgresso()) {
            retorno = "Egresso";
        }
		
		return retorno;
	}
	
	@Override
	public void dtoToDominio(TipoPapel dto) {
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		this.setDescricao(dto.getNome());
		
	}

	@Override
	public void dominioToDto(TipoPapel dto) {
		if(this.getId() > 0){
			dto.setId(this.getId());
		}
		dto.setNome(this.getDescricao());
		
	}
	
	/**
	 * Retorna o tipo de papel pelo grupo
	 * 
	 * @param idsGrupo
	 * @return
	 */
	public static List<Long> getIdsTipoPapelByIdsGrupo(List<Long> idsGrupo){
		List<Long> retorno = new ArrayList<Long>();
		
		for(Long idGrupo : idsGrupo){
			if(idGrupo.longValue() == Grupo.COORDENADOR_PROGRAMA)
				retorno.add(TIPO_PAPEL_COORDENADOR_PROGRAMA);
			else if(idGrupo.longValue() == Grupo.PRO_REITOR)
				retorno.add(TIPO_PAPEL_PRO_REITOR);
			else if(idGrupo.longValue() == Grupo.GESTOR_DAV_CGAA || idGrupo.longValue() == Grupo.GESTOR_DAV_CGI || idGrupo.longValue() == Grupo.GESTOR_DAV_CGPA)
				retorno.add(TIPO_PAPEL_GESTOR_DAV);
		}
		
		return retorno;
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
		TipoPapelPessoa other = (TipoPapelPessoa) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
}