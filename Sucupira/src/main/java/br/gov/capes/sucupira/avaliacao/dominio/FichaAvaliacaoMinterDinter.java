package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

/**
 * Representa a associação do que foi preenchido na ficha de avaliação de uma proposta 
 * minter/dinter
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_avaliacao_minter_dinter", schema="ppg_minter_dinter")
public class FichaAvaliacaoMinterDinter extends AbstractFichaAvaliacao{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_FICHA_AVALIAC_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_aval_minter_dinter")
	private long id;
	
	/** Representa uma proposta Minter/Dinter */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter proposta;
	
	@Transient
	private EtapaAvaliacao etapaAvaliacao;
	
	@Transient
	private List<DiligenciaPci> diligencias;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		preenchimentoFicha = new FichaAvaliacaoPreenchida();
		preenchimentoFicha.inicializaDados();
		proposta = new PropostaMinterDinter();
	}
	
	@Override
	public Long getTipoAvaliacao() {
		return TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
	}
	
	@Override
	public String getInstituicaoEnsino() {
		if(proposta.getIesPromotora() != null)
			return proposta.getIesPromotora().getNomeSigla();
		else
			return "";
	}

	@Override
	public String getNomePrograma() {
		return proposta.getPrograma().getNome();
	}

	@Override
	public String getModalidade() {
		return proposta.getPrograma().getModalidade().getNome();
	}

	@Override
	public String getAreaAvaliacao() {
		return proposta.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome();
	}
	
	@Override
	public String getSituacaoEntidade() {
		return proposta.getSituacao().getTipo().getNome();
	}
	
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaMinterDinter getProposta() {
		return proposta;
	}

	public void setProposta(PropostaMinterDinter proposta) {
		this.proposta = proposta;
	}

	@Override
	public String getNumeroAno() {
		return proposta.getNumeroAno();
	}	
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof FichaAvaliacaoMinterDinter){
			if(this.getId() != 0)
				return ((FichaAvaliacaoMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}

	public EtapaAvaliacao getEtapaAvaliacao() {
		return etapaAvaliacao;
	}

	public void setEtapaAvaliacao(EtapaAvaliacao etapaAvaliacao) {
		this.etapaAvaliacao = etapaAvaliacao;
	}

	@Override
	public Programa getPrograma() {
		return proposta.getPrograma();
	}

	public List<DiligenciaPci> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<DiligenciaPci> diligencias) {
		this.diligencias = diligencias;
	}
	
}