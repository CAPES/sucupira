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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;

@Entity
@Table(name="DOCENTE_MINTER_DINTER", schema="ppg_online")
public class AssociacaoDocenteMinterDinter implements PersistDBLog {

    /** Identificador da entidade */
    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_DOCENTE_MINTER_DINTER", allocationSize=1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name="ID_DOCENTE_MINTER_DINTER")
    private long id;

    /** Representa um programa Minter/Dinter */
    @Fetch(FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_minter_dinter")
    private ProgramaMinterDinter programaMinterDinter;

    @Fetch(FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_docente")
    private Docente docente;

    @Column(name="dt_inicio")
    private Date dataInicio;
    
    @Column(name="dt_fim")
    private Date dataFim;

    /** Data e Hora da ultima alteração feita na entidade */
    @Column(name="dh_ultima_alteracao")
    private Date dhUltimaAlteracao;

    /** Usuário que fez ultima alteração na entidade */
    @Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
    private String dsUsuarioUltimaAlteracao;
    
    @Transient
    private int index;
    
    


    public AssociacaoDocenteMinterDinter() {
		index = -1;
	}

	@Override
    public long getId() {
        return id;
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }

    public ProgramaMinterDinter getProgramaMinterDinter() {
        return programaMinterDinter;
    }

    public void setProgramaMinterDinter(ProgramaMinterDinter programaMinterDinter) {
        this.programaMinterDinter = programaMinterDinter;
    }

    public Docente getDocente() {
        return docente;
    }

    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    @Override
    public Date getDhUltimaAlteracao() {
        return dhUltimaAlteracao;
    }

    @Override
    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
        this.dhUltimaAlteracao = dhUltimaAlteracao;
    }

    @Override
    public String getDsUsuarioUltimaAlteracao() {
        return dsUsuarioUltimaAlteracao;
    }

    @Override
    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
        this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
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

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}	
    
}
