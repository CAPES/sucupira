package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

public class AssociacaoDocenteMinterDinterDao extends GenericDao {

    /**
     * Responsável por recuperar associações dos docentes com respectivos projetos minter dinter.
     *
     * DEVE SER UTILIZADO APENAS PELO ENVIO DOS DADOS DO COLETA.
     *
     * @param idsDocente
     * @return
     */
    public Map<Docente, List<AssociacaoDocenteMinterDinter>> findUltimasAssociacoesByDocentesAno(Collection<Long> idsDocente, int ano){

        String sql = "SELECT distinct dmd.id_minter_dinter, dmd.id_docente, dmd.DT_INICIO as dmdInicio, dmd.DT_FIM as dmdFim, md.dt_inicio as mdInicio, md.dt_fim as mdFim, md.ID_TIPO_MINTER_DINTER " +
                " FROM ppg_online.DOCENTE_MINTER_DINTER dmd " +
        		" JOIN PPG_GESTAO.MINTER_DINTER md ON md.ID_MINTER_DINTER = dmd.ID_MINTER_DINTER " +
                " WHERE " + SQLUtil.gerarStringIn("dmd.id_docente", idsDocente) +
                " AND EXTRACT(year from dmd.DT_INICIO) <= :ano " +
                " AND (dmd.DT_FIM is null OR EXTRACT (YEAR FROM dmd.DT_FIM) >= :ano) " +
                " ORDER BY dmd.DT_INICIO desc ";

        Query q = getEntityManager().createNativeQuery(sql);
        
        q.setParameter("ano", ano);

        Map<Docente, List<AssociacaoDocenteMinterDinter>> mapa = new HashMap<Docente, List<AssociacaoDocenteMinterDinter>>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            AssociacaoDocenteMinterDinter associacao = new AssociacaoDocenteMinterDinter();
            associacao.setDocente(new Docente());
            associacao.setProgramaMinterDinter(new ProgramaMinterDinter());

            int j = 0;

            associacao.getProgramaMinterDinter().setId(((BigDecimal)obj[j++]).longValue());
            associacao.getDocente().setId(((BigDecimal)obj[j++]).longValue());
            associacao.setDataInicio(parseDate(obj[j++]));
            associacao.setDataFim(parseDate(obj[j++]));
            associacao.getProgramaMinterDinter().setInicio(parseDate(obj[j++]));
            associacao.getProgramaMinterDinter().setFim(parseDate(obj[j++]));
            associacao.getProgramaMinterDinter().setTipoPrograma(new TipoMinterDinter(parseLong(obj[j++])));

            if( ! mapa.containsKey(associacao.getDocente())) {
                mapa.put(associacao.getDocente(), new ArrayList<AssociacaoDocenteMinterDinter>());
            }

            boolean isUltima = true;
            for (AssociacaoDocenteMinterDinter ass : mapa.get(associacao.getDocente()))
            	if (ass.getProgramaMinterDinter().getId() == associacao.getProgramaMinterDinter().getId() &&
            		ass.getProgramaMinterDinter().getTipoPrograma().getId() == associacao.getProgramaMinterDinter().getTipoPrograma().getId())
            		isUltima = false;
            
            if (isUltima)
            	mapa.get(associacao.getDocente()).add(associacao);
        }

        return mapa;
    }

    public List<Long> findDocentesPossuiAssociacaoInicioVazioByDocente(Collection<Long> idsDocente){
    	
    	String sql = " SELECT distinct(ID_DOCENTE) " + 
    				 " FROM PPG_ONLINE.DOCENTE_MINTER_DINTER " + 
    				 " WHERE " + SQLUtil.gerarStringIn("ID_DOCENTE", idsDocente) +
    				 " AND DT_INICIO is null ";
    	
    	Query q = getEntityManager().createNativeQuery(sql);
    	
    	return q.getResultList();    	
    }

}
