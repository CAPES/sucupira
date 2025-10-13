package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.TipoProducaoAdapter;

/**
 * Entidade que representa um Tipo de Produção.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tp_producao", schema="ppg_online")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoProducao implements TipoProducaoAdapter, ICloneable<TipoProducao>, Comparator<TipoProducao>, Comparable<TipoProducao>{
	
	/** Constante que indica que o tipo da produção é Artística. */
	public final static long ARTISTICA = 1;
	
	/** Constante que indica que o tipo da produção é Bibliográfica. */
	public final static long BIBLIOGRAFICA = 2;
	
	/** Constante que indica que o tipo da produção é Técnica. */
	public final static long TECNICA = 3;
	
	/** Constante que indica que o tipo da produção é Trabalho de Conclusão. */
	public final static long TRABALHO_CONCLUSAO = 4;
	
	/** Identificador da entidade */
	@Id
	@Column(name="ID_TP_PRODUCAO")
	private long id;
	
	/** Denominação da produção */
	@Column(name="NM_TP_PRODUCAO")
	private String nome;
	
	/** Informações do do campo Lattes */
	@Column(name="TX_CAMPO_LATTES")
	private String campoLattes;
	
	/** Indica a data de início da produção */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_inicio")
	private Date dataInicio;
	
	/** Indica a data de fim da produção */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_fim")
	private Date dataFim;
	
	/** Representa uma lista de sub tipos de produção */
	@OneToMany(mappedBy = "tipo", fetch= FetchType.LAZY)
	private List<SubtipoProducao> subTipos;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public TipoProducao(){
		
	}
	
	/**
	 * Retorna um tipo de produção
	 * 
	 * @param id
	 */
	public TipoProducao(long id){
		this.id = id;
		
		if(isArtistica())
			nome = "Artística";
		else if(isBibliografica())
			nome = "Bibliográfica";
		else if(isTecnica())
			nome = "Técnica";
		else if(isTrabalhoConclusao())
			nome = "Trabalho de Conclusão";
		else
			nome = "Desconhecida";
	}

	@Override
	public TipoProducao clone(){
		return CloneUtil.clone(this);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCampoLattes() {
		return campoLattes;
	}

	public void setCampoLattes(String campoLattes) {
		this.campoLattes = campoLattes;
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

	public List<SubtipoProducao> getSubTipos() {
		return subTipos;
	}

	public void setSubTipos(List<SubtipoProducao> subTipos) {
		this.subTipos = subTipos;
	}
	
	/**
	 * Retorna a situação da produção
	 * 
	 * @return
	 */
	public String getSituacao(){
		if(dataFim == null)
			return "ATIVO";
		else
			return "INATIVO";
	}
	
	public boolean isAtivo(){
		if(dataFim == null)
			return true;
		else
			return false;
	}
	
	public boolean isArtistica(){
		return id == ARTISTICA;
	}
	
	public boolean isBibliografica(){
		return id == BIBLIOGRAFICA;
	}
	
	public boolean isTecnica(){
		return id == TECNICA;
	}
	
	public boolean isTrabalhoConclusao(){
		return id == TRABALHO_CONCLUSAO;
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
		
		if(obj instanceof TipoProducao){
			if(this.getId() != 0)
				return ((TipoProducao)obj).getId() == this.getId();
		}
		return false;
	}
	
	public static String getTiposProducao(){
		return "("+ARTISTICA + ", " + BIBLIOGRAFICA +"," +TECNICA+")";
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

	public int compare(TipoProducao o1, TipoProducao o2) {
		if (o1 == null || o2 == null)
			return 0;
		
		if (o1.getNome() == null || o2.getNome() == null)
			return 0;
		
		return o1.getNome().compareToIgnoreCase(o2.getNome());
	}

	@Override
	public int compareTo(TipoProducao o) {
		if (this == null || o == null)
			return 0;
		
		if (this.getId() <= 0 || o.getId() <= 0)
			return 0;
		
		return new Long(this.getId()- o.getId()).intValue();
	}

}
