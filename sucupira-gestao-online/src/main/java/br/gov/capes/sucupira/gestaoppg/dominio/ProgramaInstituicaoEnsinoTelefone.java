package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Entidade que representa a lista de telefones das instituições de ensino
 * 
 * @author Igor Linnik 
 *
 */

@Entity
@Table(name="PROG_INSTITUICAO_ENSINO_TEL",schema="ppg_gestao")
public class ProgramaInstituicaoEnsinoTelefone implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROG_INSTITUICAO_ENSINO_TEL", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA_IES_TELEFONE")
	private long id;
	
	/** Associa a entidade Telefone a entidade ProgramaInstituicaoEnsinoTelefone */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_TELEFONE")
	private Telefone telefone;
	
	/** Associa a entidade TipoFinalidadeEndereco do telefone ProgramaInstituicaoEnsinoTelefone */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipoFinalidadeEndereco;
	
	/** Associa a entidade InstituicaoEnsino presente em ProgramaInstituicaoEnsino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_instituicao_ensino")
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Associa a entidade ProgramaInstituicaoEnsino a entidade 
	 * ProgramaInstituicaoEnsinoTelefone */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA_INSTITUICAO_ENSINO")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public void init(){
		telefone = new Telefone();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDdd() {
		return ValidatorUtil.isNotEmpty(telefone.getCdArea()) ? telefone.getCdArea().trim() : "";
	}

	public void setDdd(String ddd) {
		telefone.setCdArea(ddd);
	}

	public String getNumero() {
		return telefone.getNrTelefone();
	}

	public void setNumero(String numero) {
		telefone.setNrTelefone(numero);
	}
	
	/**
	 * Método que recupera o código de área de um número de telefone  
	 * 
	 * @return
	 */
	public String getDddNumero(){
		String numero = " ";
		
		if(getNumero().length() == 8)
			numero = (String) getNumero().subSequence(0, 4) + "-" + getNumero().substring(4);
		
		if(getNumero().length() == 9)
			numero = (String) getNumero().subSequence(0, 5) + "-" + getNumero().substring(5);
		
		if(getDdd()!= null && !getDdd().isEmpty()){
			return " (" + getDdd().trim() +") " + numero;
		}
		
		return numero;
	}
	
	/**
	 * Método que recupera o número de telefone formatado
	 * 
	 * @return
	 */
	public String getNumeroFormatado(){
		String numero = " ";
		
		if(getNumero() != null){
			if(getNumero().length() == 8){
				numero = getNumero().subSequence(0, 4) + "-" + getNumero().substring(4);
			}else if(getNumero().length() == 9){
				numero = getNumero().subSequence(0, 5) + "-" + getNumero().substring(5);
			}else{
				numero = getNumero();
			}
		}
		return numero;
	}

	public String getRamal() {
		return telefone.getDsRamal();
	}

	public void setRamal(String ramal) {
		telefone.setDsRamal(ramal);
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}

	public Telefone getTelefone() {
		return telefone;
	}

	public void setTelefone(Telefone telefone) {
		this.telefone = telefone;
	}
	
	public boolean isFax() {
		return (telefone.getCsTipoFisico() == 'X');
	}
	
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ProgramaInstituicaoEnsinoTelefone)
			return ((ProgramaInstituicaoEnsinoTelefone)obj).getId() == id;
		
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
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

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public TipoFinalidadeEndereco getTipoFinalidadeEndereco() {
		return tipoFinalidadeEndereco;
	}

	public void setTipoFinalidadeEndereco(
			TipoFinalidadeEndereco tipoFinalidadeEndereco) {
		this.tipoFinalidadeEndereco = tipoFinalidadeEndereco;
	}

}
