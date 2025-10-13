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

import br.gov.capes.arq.dominio.PersistDBColeta;

@Entity
@Table(name="add_docente_minter_dinter", schema="ppg_coleta")
public class AddDocenteMinterDinter implements PersistDBColeta {


    /** Identificador da entidade */
    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_docente_minter_dinter", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="ID_ADD_DOCENTE_MINTER_DINTER")
    private long id;

    /** Representa os principais dados de programa */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_add_foto_programa")
    private AddPrograma addPrograma;

    /** Representa os principais dados do Docente */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_add_docente")
    private AddDocente addDocente;

    @ManyToOne
    @Fetch(FetchMode.JOIN)
    @JoinColumn(name="ID_ADD_MINTER_DINTER")
    private AddMinterDinter addMinterDinter;
    
    /** Indica a data de início da atuação */
    @Temporal(TemporalType.DATE)
    @Column(name="DT_INICIO")
    private Date dataInicio;
    
    /** Indica a data de fim da atuação */
    @Temporal(TemporalType.DATE)
    @Column(name="DT_FIM")
    private Date dataFim;

    /** Usuário que realizou a última alteração */
    @Column(name="ds_usuario_ultima_alteracao")
    private String dsUsuarioUltimaAlteracao;

    /** Data e hora da última alteração */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="dh_ultima_alteracao")
    private Date dhUltimaAlteracao;

    public AddPrograma getAddPrograma() {
        return addPrograma;
    }

    public void setAddPrograma(AddPrograma addPrograma) {
        this.addPrograma = addPrograma;
    }

    public AddDocente getAddDocente() {
        return addDocente;
    }

    public void setAddDocente(AddDocente addDocente) {
        this.addDocente = addDocente;
    }

    public AddMinterDinter getAddMinterDinter() {
        return addMinterDinter;
    }

    public void setAddMinterDinter(AddMinterDinter addMinterDinter) {
        this.addMinterDinter = addMinterDinter;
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

	@Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }
}