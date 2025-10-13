package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dto.RegimentoInternoProgramaDTO;

public class RegimentoInternoProgramaDao extends GenericDao {

    String sql = "select regimento.ID_REGIMENTO_INTERNO_PROGRAMA,\n " +
            "       pessoa_ies.NM_PESSOA,\n" +
            "       ies.SG_INSTITUICAO_ENSINO,\n" +
            "       programa.NM_PROGRAMA,\n" +
            "       programa.CD_PROGRAMA_PPG,\n" +
            "       regimento.DT_CADASTRO,\n" +
            "       regimento.DS_RESPONSAVEL_CADASTRO,\n" +
            "       regimento.NM_ARQUIVO,\n" +
            "       regimento.IN_ACUMULO_BOLSA,\n" +
            "       pessoa.NM_PESSOA as responsavelCadastro, \n" +
            "       regimento.DT_VIGENCIA, \n" +
            "      CASE\n" +
            "           WHEN (SELECT max(DT_VIGENCIA)\n" +
            "                 FROM PPG_GESTAO.REGIMENTO_INTERNO_PROGRAMA regimentoVigencia\n" +
            "                 WHERE programa.ID_PROGRAMA = regimentoVigencia.ID_PROGRAMA and regimento.ID_PROGRAMA = regimentoVigencia.ID_PROGRAMA) = regimento.DT_VIGENCIA\n" +
            "                THEN 'Sim' else 'Não' END AS vigente, \n" +
            "       regimento.ID_DOCUMENTO \n, " +
            "       programaies.IN_IES_PRINCIPAL " +
            "from PPG_GESTAO.REGIMENTO_INTERNO_PROGRAMA regimento\n" +
            "join PPG_GESTAO.PROGRAMA_PPG programa on regimento.ID_PROGRAMA = programa.ID_PROGRAMA\n" +
            "join PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaies on programa.ID_PROGRAMA = programaies.ID_PROGRAMA\n" +
            "JOIN corporativo.instituicao_ensino ies ON ies.id_instituicao_ensino = programaies.id_instituicao_ensino\n" +
            "JOIN corporativo.pessoa pessoa_ies ON pessoa_ies.id_pessoa = ies.id_instituicao_ensino\n" +
            "JOIN CORPORATIVO.PESSOA pessoa on pessoa.DS_IDENTIFICADOR_REGISTRADO = regimento.DS_RESPONSAVEL_CADASTRO\n" +
            "JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade on programa.ID_PROGRAMA_MODALIDADE = modalidade.ID_PROGRAMA_MODALIDADE\n" +
            "JOIN CORPORATIVO.AREA_CONHECIMENTO areaconhecimento ON areaconhecimento.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO_ATUAL\n" +
            "JOIN CORPORATIVO.AREA_AVALIACAO areaavaliacao ON areaconhecimento.ID_AREA_AVALIACAO = areaavaliacao.ID_AREA_AVALIACAO\n" +
            "WHERE 1=1 ";



    public List<RegimentoInternoProgramaDTO> findRegimentoInterno(long idAreaAvaliacao, long idInstituicaoEnsino,
                                                               long idPrograma, Long idModalidade,
                                                               Boolean isAcumuloBolsa, Boolean isBuscaIesPrincipal, PaginacaoListagem paginacao) {

        List<RegimentoInternoProgramaDTO> listRegimento = new ArrayList<>();

        String sqlOrderBy = " order by pessoa_ies.NM_PESSOA, ies.SG_INSTITUICAO_ENSINO,  programa.NM_PROGRAMA, programa.CD_PROGRAMA_PPG, regimento.DT_VIGENCIA DESC ";

        if(ValidatorUtil.isNotEmpty(idAreaAvaliacao)){
            sql += " AND areaavaliacao.id_area_avaliacao = :idAreaAvaliacao ";

        }

        if(ValidatorUtil.isNotEmpty(idInstituicaoEnsino)){
            sql += " AND ies.id_instituicao_ensino = :idInstituicaoEnsino ";

        }
        if(ValidatorUtil.isNotEmpty(idPrograma)){
            sql += " AND programa.id_programa = :idPrograma";

        }
        if(ValidatorUtil.isNotEmpty(idModalidade)){
            sql += " AND modalidade.id_programa_modalidade = :idModalidade ";
        }
        if(isAcumuloBolsa){
            sql += " AND regimento.in_acumulo_bolsa = :isAcumuloBolsa ";
        }
        
        if (!isBuscaIesPrincipal) {
            sql += " AND programaies.IN_IES_PRINCIPAL = 1";
        }
        

        if (paginacao != null) {

            Query count = getEntityManager().createNativeQuery("SELECT COUNT(*) FROM (" + sql + ")");
            if(ValidatorUtil.isNotEmpty(idAreaAvaliacao)){
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
            }

            if(ValidatorUtil.isNotEmpty(idInstituicaoEnsino)){
                count.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
            }
            if(ValidatorUtil.isNotEmpty(idPrograma)){
                count.setParameter("idPrograma", idPrograma);
            }
            if(ValidatorUtil.isNotEmpty(idModalidade)){
                count.setParameter("idModalidade", idModalidade);
            }
            if(isAcumuloBolsa){
                count.setParameter("isAcumuloBolsa", isAcumuloBolsa);
            }

            Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
            
            count.setFirstResult(paginacao.getFirstResult());
            count.setMaxResults(paginacao.getMaxResult());

        }


        Query q = getEntityManager().createNativeQuery(sql+sqlOrderBy);

        if(ValidatorUtil.isNotEmpty(idAreaAvaliacao)){
           q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
        }

        if(ValidatorUtil.isNotEmpty(idInstituicaoEnsino)){
            q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);
        }
        if(ValidatorUtil.isNotEmpty(idPrograma)){
            q.setParameter("idPrograma", idPrograma);
        }
        if(ValidatorUtil.isNotEmpty(idModalidade)){
            q.setParameter("idModalidade", idModalidade);
        }
        if(isAcumuloBolsa){
            q.setParameter("isAcumuloBolsa", isAcumuloBolsa);
        }

        List<Object[]> list = q.getResultList();

        for(Object[] obj : list) {
            int i = 0;

            RegimentoInternoProgramaDTO regimentoInternoProgramaDTO = getRegimentoInternoProgramaDTO(obj, i);

            listRegimento.add(regimentoInternoProgramaDTO);

        }


        return listRegimento;
    }

    public RegimentoInternoProgramaDTO findById(Long idRegimentoPrograma) {
        int i = 0;

        sql += " AND regimento.id_regimento_programa = :idRegimentoPrograma ";

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idRegimentoPrograma", idRegimentoPrograma);

        Object[] obj = (Object[]) q.getSingleResult();

        return getRegimentoInternoProgramaDTO(obj, i);
    }

    public RegimentoInternoProgramaDTO findByNmArquivo(String nmArquivo, Long idPrograma) {

        int i = 0;

        sql += " AND regimento.nm_arquivo = :nmArquivo " +
                " AND regimento.id_programa = :idPrograma ";
        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("nmArquivo", nmArquivo);
        q.setParameter("idPrograma", idPrograma);

        try {
            Object[] obj = (Object[]) q.getSingleResult();

            return getRegimentoInternoProgramaDTO(obj, i);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    private RegimentoInternoProgramaDTO getRegimentoInternoProgramaDTO(Object[] obj, int i) {

        RegimentoInternoProgramaDTO regimentoInternoProgramaDTO = new RegimentoInternoProgramaDTO();

        regimentoInternoProgramaDTO.setIdRegimento(parseLong(obj[i++]));
        regimentoInternoProgramaDTO.setNmIes(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setSgIes(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setNmPrograma(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setCdPrograma(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setDtCadastro(parseDate(obj[i++]));
        regimentoInternoProgramaDTO.setDsCpfResponsavelCadastro(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setNmArquivo(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setInAcumuloBolsa(parseBoolean(obj[i++]));
        regimentoInternoProgramaDTO.setNmResponsavelCadastro(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setDtVigencia(parseDate(obj[i++]));
        regimentoInternoProgramaDTO.setVigencia(parseString(obj[i++]));
        regimentoInternoProgramaDTO.setIdDocumento(parseLong(obj[i++]));
        regimentoInternoProgramaDTO.setPrincipal(parseBoolean(obj[i++]));

        return regimentoInternoProgramaDTO;
    }


}
