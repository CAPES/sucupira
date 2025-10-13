package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Representa a relação entre o contexto e o relacionamento do consultor da avaliação
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="contexto_relacionamento", schema = "PPG_AVALIACAO")
public class ContextoRelacionamento implements PersistDBLog{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_contexto_relacionamento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_contexto_relacionamento")
	private long id;
	
	/** Representa o contexto de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_contexto_avaliacao")
	private ContextoAvaliacao contextoAvaliacao;
	
	/** Representa o relacionamento pessoa */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica se a pessoa selecionada é relator do CTC */
	@Column(name="in_relator_ctc")
	private boolean relatorCtc;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	@Transient
	private boolean coordenadorArea;
	
	@Transient
	private boolean coordenadorAdjunto;
	
	@Transient
	private boolean coordenadorAdjuntoProfissional;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ContextoAvaliacao getContextoAvaliacao() {
		return contextoAvaliacao;
	}

	public void setContextoAvaliacao(ContextoAvaliacao contextoAvaliacao) {
		this.contextoAvaliacao = contextoAvaliacao;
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

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}
	
	public boolean isRelatorCtc() {
		return relatorCtc;
	}

	public void setRelatorCtc(boolean relatorCtc) {
		this.relatorCtc = relatorCtc;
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
		
		if(obj instanceof ContextoRelacionamento){
			if(this.getId() != 0)
				return ((ContextoRelacionamento)obj).getId() == this.getId();
		}
		
		return false;
	}

	public boolean isCoordenadorArea() {
		return coordenadorArea;
	}

	public void setCoordenadorArea(boolean coordenadorArea) {
		this.coordenadorArea = coordenadorArea;
	}

	public boolean isCoordenadorAdjunto() {
		return coordenadorAdjunto;
	}

	public void setCoordenadorAdjunto(boolean coordenadorAdjunto) {
		this.coordenadorAdjunto = coordenadorAdjunto;
	}

	public boolean isCoordenadorAdjuntoProfissional() {
		return coordenadorAdjuntoProfissional;
	}

	public void setCoordenadorAdjuntoProfissional(boolean coordenadorAdjuntoProfissional) {
		this.coordenadorAdjuntoProfissional = coordenadorAdjuntoProfissional;
	}
	
	public String getNomeConsultor(){

		if (ValidatorUtil.isNotEmpty(relacionamento) && ValidatorUtil.isNotEmpty(relacionamento.getPessoa()))
			return relacionamento.getPessoa().getNmPessoa();
				
		return "";
	}
	
	public String getFuncaoConsultor(){
		if (coordenadorArea)
			return CoordenacaoArea.getTituloFuncaoCoordenador(CoordenacaoArea.TIPO_COORDENADOR);
		if (coordenadorAdjunto)
			return CoordenacaoArea.getTituloFuncaoCoordenador(CoordenacaoArea.TIPO_ADJUNTO);
		if (coordenadorAdjuntoProfissional)
			return CoordenacaoArea.getTituloFuncaoCoordenador(CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL);
		
		return "";
	}
	
	@Override
	public String toString() {
		
		if (!getNomeConsultor().trim().isEmpty()){
			if (!getFuncaoConsultor().trim().isEmpty())
				return getNomeConsultor() + " ("+getFuncaoConsultor()+")";
			else
				return getNomeConsultor();
		}
			
		return "";
	}
}