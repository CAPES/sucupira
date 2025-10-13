package br.gov.capes.sucupira.qualis.dominio;


import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
/**
 * Representa os eventos criados para classificação das produções intelectuais.
 *
 * @author Marconi Costa
 *
 */
@Entity
@Table(name="qualis_evento",schema="ppg_classificacao_producao")
public class QualisEvento implements PersistDBLog, ICloneable<QualisEvento> {

    /**
     * Identificador da entidade
     */
    @Id
    @SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_classificacao_producao.sq_qualis_evento", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
    @Column(name = "id_evento_classificacao")
    private long id;

    /**
     * Indica qual o evento esse evento de classificação está associado.
     */
    @Column(name = "nm_evento_classificacao")
    private String nmEventoClassificacao;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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
        if (obj == null)
            return false;

        if (obj instanceof EventoClassificacao) {
            if (this.getId() != 0)
                return ((EventoClassificacao) obj).getId() == this.getId();
        }
        return false;
    }

    @Override
    public QualisEvento clone() {
        QualisEvento evento = CloneUtil.clone(this);
        return evento;
    }

    @Override
    public String getDsUsuarioUltimaAlteracao() {
        return null;
    }

    @Override
    public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {

    }

    @Override
    public Date getDhUltimaAlteracao() {
        return null;
    }

    @Override
    public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {

    }

    public String getNmEventoClassificacao() {
        return nmEventoClassificacao;
    }

    public void setNmEventoClassificacao(String nmEventoClassificacao) {
        this.nmEventoClassificacao = nmEventoClassificacao;
    }
}