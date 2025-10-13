package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade responsável pelas informações de tipo Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Entity
@Table(schema = "ppg_gestao" , name = "tipo_minter_dinter")
public class TipoMinterDinter implements PersistDBLog {

	/** Constante que indica que é do tipo Minter */
	public final static int MINTER = 1;
	
	/** Constante que indica que é do tipo Dinter */
	public final static int DINTER = 2;
	
	/** Constante que indica que é do tipo Minter/Dinter */
	public final static int MINTER_DINTER = 3;
	
	/** Constante que indica que é do tipo Minter Internacional */
	public final static int MINTER_INTERNACIONAL = 4;
	
	/** Constante que indica que é do tipo Dinter Internacional */
	public final static int DINTER_INTERNACIONAL = 5;
	
	public final static int TURMA_FORA_SEDE_MESTRADO = 6;
	
	public final static int TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO = 7;
	
	public final static int TURMA_FORA_SEDE_DOUTORADO = 8;
	
	public final static int TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO = 9;
	
	public final static int PCI_MESTRADO = 10;
	
	public final static int PCI_DOUTORADO = 11;
	
	public final static int PCI_MESTRADO_INTERNACIONAL = 12; 
	
	public final static int PCI_DOUTORADO_INTERNACIONAL = 13;
	
	public final static int PCI_MINTER = 14;
	
	public final static int PCI_MINTER_INTERNACIONAL = 15;
	
	public final static int PCI_DINTER = 16;
	
	public final static int PCI_DINTER_INTERNACIONAL = 17;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_TIPO_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tipo_minter_dinter")
	private long id;
	
	/** Representa o tipo de denominação */
	@Column(name = "ds_tipo_minter_dinter")
	private String denominacao;
	
	/** Indica a sigla de nome de tipo Minter/Dinter */
	@Column(name = "sg_tipo_minter_dinter")
	private String sigla;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public TipoMinterDinter(long id){
		this.id = id;
	}

	public TipoMinterDinter(long id, String denominacao){
		this.id = id;
		this.denominacao = denominacao;
	}
	
	public TipoMinterDinter() {
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}
	
	public boolean isMestrado(){
		return sigla.equals("M") || sigla.equals("MI") || sigla.equals("MD");
	}
	
	public boolean isDoutorado(){
		return sigla.equals("D") || sigla.equals("DI") || sigla.equals("MD");
	}

	public boolean isTipoMestrado(){
		return id == MINTER || id == MINTER_INTERNACIONAL || id == MINTER_DINTER || id == PCI_MINTER || id == PCI_MINTER_INTERNACIONAL
				|| id == PCI_MESTRADO || id == PCI_MESTRADO_INTERNACIONAL;
	}
	
	public boolean isTipoDoutorado(){
		return id == DINTER || id == DINTER_INTERNACIONAL || id == MINTER_DINTER || id == PCI_DINTER || id == PCI_DINTER_INTERNACIONAL
				|| id == PCI_DOUTORADO || id == PCI_DOUTORADO_INTERNACIONAL;
	}
	
	public boolean isTurmaForaSede() {
		return id == TURMA_FORA_SEDE_MESTRADO || id == TURMA_FORA_SEDE_DOUTORADO || id == TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO || id == TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO;
	}
	
	public boolean isTipoInternacional() {
		return id == PCI_MESTRADO_INTERNACIONAL || id == PCI_DOUTORADO_INTERNACIONAL || id == PCI_DINTER_INTERNACIONAL || id == PCI_MINTER_INTERNACIONAL;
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
	
	public String getDescricao(){
		
		if (id == MINTER)
			return "Minter";
		if (id == DINTER)
			return "Dinter";
		if (id == MINTER_DINTER)
			return "Minter/Dinter";
		if (id == MINTER_INTERNACIONAL)
			return "Minter Internacional";
		if (id == DINTER_INTERNACIONAL)
			return "Dinter Internacional";
		if (id == TURMA_FORA_SEDE_MESTRADO)
			return "Turma Fora de Sede - Mestrado";
		if (id == TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO)
			return "Turma Fora de Sede Internacional - Mestrado";
		if (id == TURMA_FORA_SEDE_DOUTORADO)
			return "Turma Fora de Sede - Doutorado";
		if (id == TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO)
			return "Turma Fora de Sede Internacional - Doutorado";
		if (id == PCI_DOUTORADO)
			return "Projeto de Cooperação entre Instituições - Doutorado";
		if (id == PCI_MESTRADO)
			return "Projeto de Cooperação entre Instituições - Mestrado";
		if (id == PCI_DOUTORADO_INTERNACIONAL)
			return "Projeto de Cooperação entre Instituições - Doutorado Internacional";
		if (id == PCI_MESTRADO_INTERNACIONAL)
			return "Projeto de Cooperação entre Instituições - Mestrado Internacional";
		if (id == PCI_MINTER)
			return "PCI - Minter";
		if (id == PCI_MINTER_INTERNACIONAL)
			return "PCI - Minter Internacional";
		if (id == PCI_DINTER)
			return "PCI - Dinter";
		if (id == PCI_DINTER_INTERNACIONAL)
			return "PCI - Dinter Internacional";
		
		return "";
	}
	
	@Override
	public String toString() {
		return denominacao;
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
		
		if(obj instanceof TipoMinterDinter){
			if(this.getId() != 0)
				return ((TipoMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}
}
