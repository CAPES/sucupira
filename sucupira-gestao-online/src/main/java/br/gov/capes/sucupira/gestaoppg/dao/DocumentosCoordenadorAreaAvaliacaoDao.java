package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentoCoordenadorAreaAvaliacao;

public class DocumentosCoordenadorAreaAvaliacaoDao extends GenericDao {

    public List<DocumentoCoordenadorAreaAvaliacao> findAllDocumentosCoordAreaAvaliacaoWithDocumentoName(
            Long idAreaAvaliacao,
            Integer anoDocumento,
            Date dataInicio,
            Date dataFim,
            String assunto,
            String palavrasChave,
            PaginacaoListagem paginacao
    ) {
        String sql = "select documentoAvaliacao.ID_DOCUMENTO_COORD_AREA_AVALIACAO, " +
                "       areaAvaliacao.ID_AREA_AVALIACAO, " +
                "       areaAvaliacao.NM_AREA_AVALIACAO, " +
                "       documentoAvaliacao.ID_DOCUMENTO, " +
                "       documento.NM_ARQUIVO, " +
                "       documentoAvaliacao.AN_DOCUMENTO, " +
                "       documentoAvaliacao.DS_ASSUNTO_DOCUMENTO, " +
                "       documentoAvaliacao.DS_PALAVRA_CHAVE, " +
                "       documentoAvaliacao.DS_USUARIO_ULTIMA_ALTERACAO, " +
                "       documentoAvaliacao.DH_ULTIMA_ALTERACAO " +
                "from PPG_AVALIACAO.DOCUMENTO_COORDENADOR_AREA_AVALIACAO documentoAvaliacao " +
                "         join CORPORATIVO.AREA_AVALIACAO areaAvaliacao " +
                "              on documentoAvaliacao.ID_AREA_AVALIACAO = areaAvaliacao.ID_AREA_AVALIACAO " +
                "         left join DOC.DOCUMENTO documento on documento.ID_DOCUMENTO = documentoAvaliacao.ID_DOCUMENTO ";

        StringBuilder where = new StringBuilder("where 1 = 1 ");
        String order = " order by documentoAvaliacao.AN_DOCUMENTO DESC, documentoAvaliacao.DS_ASSUNTO_DOCUMENTO ";
        boolean datasIguais = false;
        
        if(ValidatorUtil.isNotEmpty(dataInicio) && ValidatorUtil.isNotEmpty(dataFim) 
        		&& CalendarUtil.descartarHoras(dataInicio).equals(CalendarUtil.descartarHoras(dataFim)))
        	datasIguais = true;

        if (idAreaAvaliacao != null && idAreaAvaliacao > 0) where.append(" and documentoAvaliacao.ID_AREA_AVALIACAO = :idAreaAvaliacao ");
        if (anoDocumento != null && anoDocumento > 0) where.append(" and documentoAvaliacao.AN_DOCUMENTO = :anoDocumento ");
        if (dataInicio != null && !datasIguais) where.append(" and TRUNC(documentoAvaliacao.DH_ULTIMA_ALTERACAO) >= TRUNC(:dataInicio) ");
        if (dataFim != null && !datasIguais) where.append(" and TRUNC(documentoAvaliacao.DH_ULTIMA_ALTERACAO) <= TRUNC(:dataFim) ");
        if (datasIguais) where.append(" and TRUNC(documentoAvaliacao.DH_ULTIMA_ALTERACAO) = TRUNC(:dataInicio) ");
        if (assunto != null && !assunto.isEmpty()) where.append(" and ").append(SQLUtil.gerarLikeSemAcentos("documentoAvaliacao.DS_ASSUNTO_DOCUMENTO", "'%" + assunto + "%'"));
        if (palavrasChave != null && !palavrasChave.isEmpty()) {
            where.append(" and ( ");
            List<String> palavras = Arrays.asList(palavrasChave.split(";"));
            for (String palavraChave : palavras) {
                int index = palavras.indexOf(palavraChave);
                where.append(" ").append(SQLUtil.gerarLikeSemAcentos("documentoAvaliacao.DS_PALAVRA_CHAVE", "'%" + palavraChave.trim() + "%'"));
                if (index < (palavras.size() - 1)) where.append(" or ");
            }
            where.append(" ) ");
        }

        Query q = getEntityManager().createNativeQuery(sql + where + order);

        if (idAreaAvaliacao != null && idAreaAvaliacao > 0) q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
        if (anoDocumento != null && anoDocumento > 0) q.setParameter("anoDocumento", anoDocumento);
        if (dataInicio != null) q.setParameter("dataInicio", dataInicio);
        if (dataFim != null && !datasIguais) q.setParameter("dataFim", dataFim);


        if (paginacao != null) {

            Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM (" + sql + where + " )");

            if(ValidatorUtil.isNotEmpty(idAreaAvaliacao)){
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
            }

            if(ValidatorUtil.isNotEmpty(anoDocumento)){
                count.setParameter("anoDocumento", anoDocumento);
            }
            if(ValidatorUtil.isNotEmpty(dataInicio)){
                count.setParameter("dataInicio", dataInicio);
            }
            if(ValidatorUtil.isNotEmpty(dataFim) && !datasIguais){
                count.setParameter("dataFim", dataFim);
            }

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }
        List<Object[]> lista = q.getResultList();
        List<DocumentoCoordenadorAreaAvaliacao> resultado = new ArrayList<DocumentoCoordenadorAreaAvaliacao>();

        for (Object[] obj : lista) {
            int i = 0;
            DocumentoCoordenadorAreaAvaliacao documentoAreaAvaliacao = new DocumentoCoordenadorAreaAvaliacao();
            documentoAreaAvaliacao.setId(parseLong(obj[i++]));

            documentoAreaAvaliacao.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
            documentoAreaAvaliacao.getAreaAvaliacao().setNome(parseString(obj[i++]));

            documentoAreaAvaliacao.setIdDocumento(parseLong(obj[i++]));
            documentoAreaAvaliacao.setNomeDocumento(parseString(obj[i++]));
            documentoAreaAvaliacao.setAnoDocumento(parseLong(obj[i++]));
            documentoAreaAvaliacao.setDsAssuntoDocumento(parseString(obj[i++]));
            documentoAreaAvaliacao.setDsPalavrachave(parseString(obj[i++]));
            documentoAreaAvaliacao.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
            documentoAreaAvaliacao.setDhUltimaAlteracao((Date)obj[i++]);
            resultado.add(documentoAreaAvaliacao);
        }
        return resultado;
    }


    public List<DocumentoCoordenadorAreaAvaliacao> findAllDocumentosCoordAreaAvaliacao(
            Long idAreaAvaliacao,
            Integer anoDocumento,
            Date dataInicio,
            Date dataFim,
            String assunto,
            String palavrasChave,
            PaginacaoListagem paginacao
    ) {
        String sql = "select documentoAvaliacao.ID_DOCUMENTO_COORD_AREA_AVALIACAO, " +
                "       areaAvaliacao.ID_AREA_AVALIACAO, " +
                "       areaAvaliacao.NM_AREA_AVALIACAO, " +
                "       documentoAvaliacao.ID_DOCUMENTO, " +
                "       documentoAvaliacao.AN_DOCUMENTO, " +
                "       documentoAvaliacao.DS_ASSUNTO_DOCUMENTO, " +
                "       documentoAvaliacao.DS_PALAVRA_CHAVE, " +
                "       documentoAvaliacao.DS_USUARIO_ULTIMA_ALTERACAO, " +
                "       documentoAvaliacao.DH_ULTIMA_ALTERACAO " +
                "from PPG_AVALIACAO.DOCUMENTO_COORDENADOR_AREA_AVALIACAO documentoAvaliacao " +
                "         join CORPORATIVO.AREA_AVALIACAO areaAvaliacao " +
                "              on documentoAvaliacao.ID_AREA_AVALIACAO = areaAvaliacao.ID_AREA_AVALIACAO ";

        StringBuilder where = new StringBuilder("where 1 = 1 ");
        String order = " order by documentoAvaliacao.AN_DOCUMENTO DESC, documentoAvaliacao.DS_ASSUNTO_DOCUMENTO ";
        boolean datasIguais = false;
        
        if(ValidatorUtil.isNotEmpty(dataInicio) && ValidatorUtil.isNotEmpty(dataFim) 
        		&& CalendarUtil.descartarHoras(dataInicio).equals(CalendarUtil.descartarHoras(dataFim)))
        	datasIguais = true;

        if (idAreaAvaliacao != null && idAreaAvaliacao > 0) where.append(" and documentoAvaliacao.ID_AREA_AVALIACAO = :idAreaAvaliacao ");
        if (anoDocumento != null && anoDocumento > 0) where.append(" and documentoAvaliacao.AN_DOCUMENTO = :anoDocumento ");
        if (dataInicio != null && !datasIguais) where.append(" and TRUNC(documentoAvaliacao.DH_ULTIMA_ALTERACAO) >= TRUNC(:dataInicio) ");
        if (dataFim != null && !datasIguais) where.append(" and TRUNC(documentoAvaliacao.DH_ULTIMA_ALTERACAO) <= TRUNC(:dataFim) ");
        if (datasIguais) where.append(" and TRUNC(documentoAvaliacao.DH_ULTIMA_ALTERACAO) = TRUNC(:dataInicio) ");
        if (assunto != null && !assunto.isEmpty()) where.append(" and ").append(SQLUtil.gerarLikeSemAcentos("documentoAvaliacao.DS_ASSUNTO_DOCUMENTO", "'%" + assunto + "%'"));
        if (palavrasChave != null && !palavrasChave.isEmpty()) {
            where.append(" and ( ");
            List<String> palavras = Arrays.asList(palavrasChave.split(";"));
            for (String palavraChave : palavras) {
                int index = palavras.indexOf(palavraChave);
                where.append(" ").append(SQLUtil.gerarLikeSemAcentos("documentoAvaliacao.DS_PALAVRA_CHAVE", "'%" + palavraChave.trim() + "%'"));
                if (index < (palavras.size() - 1)) where.append(" or ");
            }
            where.append(" ) ");
        }

        Query q = getEntityManager().createNativeQuery(sql + where + order);

        if (idAreaAvaliacao != null && idAreaAvaliacao > 0) q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
        if (anoDocumento != null && anoDocumento > 0) q.setParameter("anoDocumento", anoDocumento);
        if (dataInicio != null) q.setParameter("dataInicio", dataInicio);
        if (dataFim != null && !datasIguais) q.setParameter("dataFim", dataFim);
        
        if (paginacao != null) {

            Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM (" + sql + where + " )");

            if(ValidatorUtil.isNotEmpty(idAreaAvaliacao)){
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
            }

            if(ValidatorUtil.isNotEmpty(anoDocumento)){
                count.setParameter("anoDocumento", anoDocumento);
            }
            if(ValidatorUtil.isNotEmpty(dataInicio)){
                count.setParameter("dataInicio", dataInicio);
            }
            if(ValidatorUtil.isNotEmpty(dataFim) && !datasIguais){
                count.setParameter("dataFim", dataFim);
            }

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> lista = q.getResultList();
        List<DocumentoCoordenadorAreaAvaliacao> resultado = new ArrayList<DocumentoCoordenadorAreaAvaliacao>();

        for (Object[] obj : lista) {
            int i = 0;
            DocumentoCoordenadorAreaAvaliacao documentoAreaAvaliacao = new DocumentoCoordenadorAreaAvaliacao();
            documentoAreaAvaliacao.setId(parseLong(obj[i++]));

            documentoAreaAvaliacao.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
            documentoAreaAvaliacao.getAreaAvaliacao().setNome(parseString(obj[i++]));

            documentoAreaAvaliacao.setIdDocumento(parseLong(obj[i++]));
            documentoAreaAvaliacao.setAnoDocumento(parseLong(obj[i++]));
            documentoAreaAvaliacao.setDsAssuntoDocumento(parseString(obj[i++]));
            documentoAreaAvaliacao.setDsPalavrachave(parseString(obj[i++]));
            documentoAreaAvaliacao.setDsUsuarioUltimaAlteracao(parseString(obj[i++]));
            documentoAreaAvaliacao.setDhUltimaAlteracao((Date)obj[i++]);
            resultado.add(documentoAreaAvaliacao);
        }
        return resultado;
    }
}
