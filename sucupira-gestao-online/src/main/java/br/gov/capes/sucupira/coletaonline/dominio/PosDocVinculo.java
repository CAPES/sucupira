package br.gov.capes.sucupira.coletaonline.dominio;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * 
 * Entidade que armazena um vínculo do Pós-Doc com o programa
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="POS_DOC_VINCULO", schema="PPG_ONLINE")
public class PosDocVinculo implements PersistDBLog{
	
	/** Identificador único da entidade Pós-Doc. */
    @Id
    @SequenceGenerator(name="seqGenerator", sequenceName="PPG_ONLINE.SQ_POS_DOC_VINCULO", allocationSize=1)
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
    @Column(name="ID_POS_DOC_VINCULO", nullable=false)
    private long id;
    
    /** Pós-Doc do vínculo */
    @ManyToOne
    @JoinColumn(name="ID_POS_DOC", nullable=false)
    private PosDoc posDoc;

    /** Data/hora que representa o ínicio do período de associação entre o Pós-Doc e o programa. */
    @Column(name="DH_INICIO", nullable=false)
    @Temporal(TemporalType.DATE)
    private Date dataInicio;

    /** Data/hora que representa o fim do período de associação entre o Pós-Doc e o programa. Pode ser vazio, representando que o período do Pós-Doc não tem um fim previsto. */
    @Column(name="DH_FIM")
    @Temporal(TemporalType.DATE)
    private Date dataFim;

    /** Data e Hora da ultima alteração feita na entidade. */
    @Column(name="DH_ULTIMA_ALTERACAO", nullable=false)
    private Date dhUltimaAlteracao;

    /** Usuário que fez ultima alteração na entidade. */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO", nullable=false)
    private String dsUsuarioUltimaAlteracao;
    
    @Transient
	private int index;

	public PosDocVinculo() {
		posDoc = new PosDoc();
		index = -1;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PosDoc getPosDoc() {
		return posDoc;
	}

	public void setPosDoc(PosDoc posDoc) {
		this.posDoc = posDoc;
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

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}
    
    
    
    
}
