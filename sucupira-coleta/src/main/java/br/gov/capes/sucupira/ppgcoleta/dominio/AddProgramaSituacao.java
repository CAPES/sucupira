package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBColeta;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa a situação da foto do programa.
 * 
 * @author Jusabe Samuel
 */
@Entity
@Table(name="add_foto_programa_situacao", schema="ppg_coleta")
public class AddProgramaSituacao implements PersistDBColeta{

	/** Identificador da entidade*/
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_FOTO_PROGRAMA_SIT", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_foto_programa_situacao")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do Papel Pessoa */
	@Column(name = "id_papel_pessoa")
	private long idPapelPessoa;
	
	/** Descrição do Papel Pessoa */
	@Column(name = "ds_tipo_papel")
	private String dsTipoPapel;
	
	/** Nome da Papel Pessoa */
	@Column(name = "nm_pessoa")
	private String nmPessoa;
	
	/** Indica a data da situação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "dh_situacao")
	private Date dataSituacao;
	
	/** Indica o tipo da situação */
	@Column(name = "tp_situacao")
	private long tipoSituacao;
	
	/** Observação sobre a situação */
	@Lob
	@Column(name = "ds_observacao",columnDefinition = "clob")
	private String observacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public AddProgramaSituacao(){
		
	}
	
	public AddProgramaSituacao(long id){
		this.id = id;
	}

	/**
	 * Retorna a descrição do usuário que realizou a operação
	 * @return
	 */
	public String getDescricaoUsuario(){
		StringBuilder builder = new StringBuilder();
		if(ValidatorUtil.isNotEmpty(nmPessoa)){
			builder.append(nmPessoa);
		}
		if(ValidatorUtil.isNotEmpty(dsTipoPapel)){
			builder.append(" (" + dsTipoPapel + ")");
		}
		return builder.toString();
	}

	public boolean isHomologada(){
		return tipoSituacao == ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId();
	}
	
	public boolean isNegada(){
		return tipoSituacao == ETipoSituacaoAddPrograma.NEGADA.getId();
	}
	
	public boolean isRetornada(){
		return tipoSituacao == ETipoSituacaoAddPrograma.RETORNADA.getId();
	}
	
	public boolean isEnviada(){
		return tipoSituacao == ETipoSituacaoAddPrograma.ENVIADA.getId();
	}
	
	public String getNomeSituacao(){
		return ETipoSituacaoAddPrograma.getNomeById(tipoSituacao);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public long getIdPapelPessoa() {
		return idPapelPessoa;
	}

	public void setIdPapelPessoa(long idPapelPessoa) {
		this.idPapelPessoa = idPapelPessoa;
	}

	public String getDsTipoPapel() {
		return dsTipoPapel;
	}

	public void setDsTipoPapel(String dsTipoPapel) {
		this.dsTipoPapel = dsTipoPapel;
	}

	public String getNmPessoa() {
		return nmPessoa;
	}

	public void setNmPessoa(String nmPessoa) {
		this.nmPessoa = nmPessoa;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public long getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(long tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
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

}
