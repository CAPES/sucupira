package br.gov.capes.sucupira.ppgcoleta.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaJuridica;

/**
 * Tabela que armazena os dados pertinentes a associação entre um programa minter dinter com Instituições (Pessoa Juridica), que são as Instituições receptoras para o programa Minter Dinter.
 * 
 * @author Gabriel Rodrigues
 *
 */
@Entity
@Table(name="ADD_MINTER_DINTER_INSTITUICAO", schema="PPG_COLETA")
public class AddMinterDinterInstituicao implements PersistDBLog {

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_COLETA.SQ_ADD_MINTER_DINTER_INST", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator ="seqGenerator")
	@Column(name="ID_ADD_MINTER_DINTER_INST")
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_ADD_MINTER_DINTER")
	private AddMinterDinter addMinterDinter;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_PESSOA_JURIDICA")
	private PessoaJuridica instituicao;
	
	@Column(name="NM_INSTITUICAO_RECEPTORA")
	private String nmInstituicaoReceptora;
	
	@Column(name="CD_INSTITUICAO_RECEPTORA")
	private String cdInstituicaoReceptora;
	
	@Column(name="SG_INSTITUICAO_RECEPTORA")
	private String sgInstituicaoReceptora;

	@Column(name="ID_PESSOA_COORD_RECEP")
	private Long idPessoaCoordRecep;

	@Column(name="NM_PESSOA_COORD_RECEP")
	private String nmPessoaCoordRecep;

	@Column(name="ID_TP_IDENT_COORD_RECEP")
	private Long idTpIdentCoordRecep;

	@Column(name="NM_TP_IDENT_COORD_RECEP")
	private String nmTpIdentCoordRecep;

	@Column(name="DS_IDENT_COORD_RECEP")
	private String dsIdentCoordRecep;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	public AddMinterDinterInstituicao() {
		this.addMinterDinter = new AddMinterDinter();
		this.instituicao = new PessoaJuridica();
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
		AddMinterDinterInstituicao other = (AddMinterDinterInstituicao) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddMinterDinter getAddMinterDinter() {
		return addMinterDinter;
	}

	public void setAddMinterDinter(AddMinterDinter addMinterDinter) {
		this.addMinterDinter = addMinterDinter;
	}

	public PessoaJuridica getInstituicao() {
		return instituicao;
	}

	public void setInstituicao(PessoaJuridica instituicao) {
		this.instituicao = instituicao;
	}

	public String getNmInstituicaoReceptora() {
		return nmInstituicaoReceptora;
	}

	public void setNmInstituicaoReceptora(String nmInstituicaoReceptora) {
		this.nmInstituicaoReceptora = nmInstituicaoReceptora;
	}

	public String getCdInstituicaoReceptora() {
		return cdInstituicaoReceptora;
	}

	public void setCdInstituicaoReceptora(String cdInstituicaoReceptora) {
		this.cdInstituicaoReceptora = cdInstituicaoReceptora;
	}

	public String getSgInstituicaoReceptora() {
		return sgInstituicaoReceptora;
	}

	public void setSgInstituicaoReceptora(String sgInstituicaoReceptora) {
		this.sgInstituicaoReceptora = sgInstituicaoReceptora;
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

	public Long getIdPessoaCoordRecep() {
		return idPessoaCoordRecep;
	}

	public void setIdPessoaCoordRecep(Long idPessoaCoordRecep) {
		this.idPessoaCoordRecep = idPessoaCoordRecep;
	}

	public String getNmPessoaCoordRecep() {
		return nmPessoaCoordRecep;
	}

	public void setNmPessoaCoordRecep(String nmPessoaCoordRecep) {
		this.nmPessoaCoordRecep = nmPessoaCoordRecep;
	}

	public Long getIdTpIdentCoordRecep() {
		return idTpIdentCoordRecep;
	}

	public void setIdTpIdentCoordRecep(Long idTpIdentCoordRecep) {
		this.idTpIdentCoordRecep = idTpIdentCoordRecep;
	}

	public String getNmTpIdentCoordRecep() {
		return nmTpIdentCoordRecep;
	}

	public void setNmTpIdentCoordRecep(String nmTpIdentCoordRecep) {
		this.nmTpIdentCoordRecep = nmTpIdentCoordRecep;
	}

	public String getDsIdentCoordRecep() {
		return dsIdentCoordRecep;
	}

	public void setDsIdentCoordRecep(String dsIdentCoordRecep) {
		this.dsIdentCoordRecep = dsIdentCoordRecep;
	}
}