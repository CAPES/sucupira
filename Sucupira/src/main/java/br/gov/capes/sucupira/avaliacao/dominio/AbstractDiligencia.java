package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que representa o abstract referente a Diligência
 * 
 * @author Thalisson Muriel
 *
 */
@MappedSuperclass
public abstract class AbstractDiligencia implements PersistDBLog{
	
	/** Associa a entidade Diligência ao Abstract */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_diligencia")
	protected Diligencia diligencia;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	protected String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	protected Date dhUltimaAlteracao;
	
	/** Transient das sub diligências */
	@Transient
	protected List<SubDiligencia> subDiligencias;
	
	/** Transient que representa a comissão solicitante de diligência */
	@Transient
	protected List<ContextoRelacionamento> ComissaoSolicitante;
	
	public abstract long getTipoDiligencia();
	
	public Diligencia getDiligencia() {
		return diligencia;
	}

	public void setDiligencia(Diligencia diligencia) {
		this.diligencia = diligencia;
	}

	public List<SubDiligencia> getSubDiligencias() {
		return subDiligencias;
	}

	public void setSubDiligencias(List<SubDiligencia> subDiligencias) {
		this.subDiligencias = subDiligencias;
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

	public boolean isDiligenciaProposta(){
		return getTipoDiligencia() == TipoDiligencia.DILIGENCIA_PROPOSTA;
	}
	
	/**
	 * Indica qual o tipo de sub diligência
	 * 
	 * @return
	 */
	public String getTiposSubDiligencia() {
		String resultado = null;
		if (ValidatorUtil.isNotEmpty(getSubDiligencias())){
			for (SubDiligencia sub : getSubDiligencias()){
				if (resultado != null)
					resultado += " / "+sub.getTipoSubDiligencia().getNome();
				else
					resultado = sub.getTipoSubDiligencia().getNome();
			}
		} else {
			resultado = "Não disponível";
		}
		return resultado;
	}
	
	/**
	 * Verifica se é permitido a alteração
	 * 
	 * @return
	 */
	public boolean isPermiteAlterar(){
		boolean permite = false;
		
		if (diligencia.isEmProcessoDiligencia()){
		
			if (subDiligencias != null && !subDiligencias.isEmpty()){
				for (SubDiligencia sub : subDiligencias){
					
					if (sub.getTipoSubDiligencia().isSubDiligenciaDocumental()){
						permite = sub.getSituacaoSubDiligencia().getTipo().isEnviada() || sub.getSituacaoSubDiligencia().getTipo().isRetornadaProReitor() || sub.getSituacaoSubDiligencia().getTipo().isRetornadaCoordArea();
					} else if (sub.getTipoSubDiligencia().isSubDiligenciaVisita()) {
						permite = sub.getSituacaoSubDiligencia().getTipo().isAguardandoDefinicaoDataVisita() || sub.getSituacaoSubDiligencia().getTipo().isRetornadaProReitor() || sub.getSituacaoSubDiligencia().getTipo().isRetornadaCoordArea();
					}
					
					if (permite)
						break;
					
				}
			}
		}
		return permite;
	}

	public List<ContextoRelacionamento> getComissaoSolicitante() {
		return ComissaoSolicitante;
	}

	public void setComissaoSolicitante(
			List<ContextoRelacionamento> comissaoSolicitante) {
		ComissaoSolicitante = comissaoSolicitante;
	}
	
}
