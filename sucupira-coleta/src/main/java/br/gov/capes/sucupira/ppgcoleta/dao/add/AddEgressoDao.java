package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;

public class AddEgressoDao extends GenericDao {

    public List<AddEgresso> findEgressos(long idAddPrograma) {
        String hql = " SELECT " +
                " addEgresso.id, addEgresso.ano, addEgresso.nome,  " +
                " addEgresso.abreviatura, addEgresso.paisNacionalidade, addEgresso.dataNascimento, addEgresso.sexo, addEgresso.email, " +
                " addEgresso.idTipoDocumento, addEgresso.tipoDocumento, addEgresso.numeroDocumento, addEgresso.paisDocumento, " +
                " addEgresso.nmGrauAcademico, " +
                " addPrograma.codigoPrograma, addPrograma.nomePrograma, addPrograma.dataFoto,addPrograma.nomeAreaAvaliacao, addProgramaIes.siglaIes, addProgramaIes.nomeIes," +
                " calendario.denominacao, calendario.anoBase  " +
                " FROM AddEgresso addEgresso  " +
                " JOIN addEgresso.addProgramaIes addProgramaIes " +
                " JOIN addProgramaIes.addPrograma addPrograma " +
                " JOIN addPrograma.calendario calendario " +
                " WHERE addPrograma.id = :idAddPrograma " +
                " ORDER BY addEgresso.nome ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idAddPrograma", idAddPrograma);

        List<AddEgresso> egressos = new ArrayList<>();
        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0;
            AddEgresso addEgresso = new AddEgresso();
            addEgresso.setAddPrograma(new AddPrograma());
            addEgresso.setAddProgramaIes(new AddProgramaIes());
            addEgresso.getAddPrograma().setCalendario(new CalendarioEvento());

            addEgresso.setId(parseLong(obj[i++]));
            addEgresso.setAno(parseInteger(obj[i++]));
            addEgresso.setNome(parseString(obj[i++]));

            addEgresso.setAbreviatura(parseString(obj[i++]));
            addEgresso.setPaisNacionalidade(parseString(obj[i++]));
            addEgresso.setDataNascimento(parseDate(obj[i++]));
            addEgresso.setSexo(parseString(obj[i++]));
            addEgresso.setEmail( parseString(obj[i++] ));
            addEgresso.setIdTipoDocumento(parseLong(obj[i++]));
            addEgresso.setTipoDocumento(parseString(obj[i++]));
            addEgresso.setNumeroDocumento(parseString(obj[i++]));
            addEgresso.setPaisDocumento(parseString(obj[i++]));
            addEgresso.setNmGrauAcademico(parseString(obj[i++]));

            addEgresso.getAddPrograma().setCodigoPrograma(parseString(obj[i++]));
            addEgresso.getAddPrograma().setNomePrograma(parseString(obj[i++]));
            addEgresso.getAddPrograma().setDataFoto(parseDate(obj[i++]));
            addEgresso.getAddPrograma().setNomeAreaAvaliacao(parseString(obj[i++]));
            addEgresso.getAddProgramaIes().setSiglaIes(parseString(obj[i++]));
            addEgresso.getAddProgramaIes().setNomeIes(parseString(obj[i++]));

            addEgresso.getAddPrograma().getCalendario().setDenominacao(parseString(obj[i++]));
            addEgresso.getAddPrograma().getCalendario().setAnoBase(parseInteger(obj[i++]));

            addEgresso.getAddProgramaIes().setAddPrograma(addEgresso.getAddPrograma());


            egressos.add(addEgresso);
        }

        return egressos;
    }


}
