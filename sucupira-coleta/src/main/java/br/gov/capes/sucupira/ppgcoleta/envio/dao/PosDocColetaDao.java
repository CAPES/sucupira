package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;

public class PosDocColetaDao extends GenericDao {

	private static final long serialVersionUID = -1015760835642194495L;

	public Map<RelacionamentoPessoa, PosDoc> findMapaRelacionamentoPosDoc(Collection<Long> idsRelacionametos, int ano, long idPrograma) {
        return constroiMapaRelacionamentoPosDoc(consultaGeral(ano, idPrograma, 0, idsRelacionametos));
    }

    public List<PosDoc> findGeral(int ano, long idPrograma, long idInstituicaoEnsino) {
        return constroiListaResultados(consultaGeral(ano, idPrograma, idInstituicaoEnsino, null));
    }

    public List<Object[]> consultaGeral(int ano, long idPrograma, long idInstituicaoEnsino, Collection<Long> idsRelacionamentos) {

        boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
        boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma) ? true : false;
        boolean whereInstituicaoEnsino = ValidatorUtil.isNotEmpty(idInstituicaoEnsino) ? true : false;
        boolean whereIdsRelacionamentos = ValidatorUtil.isNotEmpty(idsRelacionamentos) ? true : false;

        String select = " SELECT " +
                "   posDoc.ID_POS_DOC, vinculo.DH_INICIO, vinculo.DH_FIM, " +
                "   relPessoa.ID_RELACIONAMENTO, relPessoa.ID_TIPO_RELACIONAMENTO, " +
                "   papelPosDoc.ID_PAPEL_PESSOA, papelPosDoc.ID_TIPO_PAPEL, " +
                "   pessoaPosDoc.ID_PESSOA, pessoaPosDoc.NM_PESSOA, pessoaFisicaPosDoc.DT_NASCIMENTO, pessoaFisicaPosDoc.TP_GENERO, pais.ID_PAIS, pais.NM_PAIS, " +
                "   programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO, progIesPeriodoAtual.dh_inicio as inicioProgIes, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
                "   iesOrigem.ID_INSTITUICAO_ENSINO AS ID_IES_ORIGEM, iesOrigem.SG_INSTITUICAO_ENSINO AS SG_IES_ORIGEM, pessoaIesOrigem.NM_PESSOA AS NM_IES_ORIGEM, paisIesOrigem.ID_PAIS AS ID_PAIS_ORIGEM, paisIesOrigem.NM_PAIS AS NM_PAIS_ORIGEM, " +
                "   orcid.ds_identificador_registrado as orcid " ;
	           

        String sql =
                " 	FROM PPG_ONLINE.POS_DOC posDoc " +
                "	JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON vinculo.id_pos_doc = posDoc.id_pos_doc " +
                "   JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relPessoa ON relPessoa.ID_RELACIONAMENTO = posDoc.ID_RELACIONAMENTO " +
                "   JOIN CORPORATIVO.PAPEL_PESSOA papelPosDoc ON papelPosDoc.ID_PAPEL_PESSOA = relPessoa.ID_SUB_PAPEL " +
                "   JOIN CORPORATIVO.PESSOA pessoaPosDoc ON pessoaPosDoc.ID_PESSOA = papelPosDoc.ID_PESSOA " +
                "   JOIN CORPORATIVO.PESSOA_FISICA pessoaFisicaPosDoc ON pessoaFisicaPosDoc.ID_PESSOA_FISICA = pessoaPosDoc.ID_PESSOA " +
                "   LEFT JOIN CORPORATIVO.PAIS pais ON pais.ID_PAIS = pessoaPosDoc.ID_PAIS " +
                "   JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON posDoc.ID_PROGRAMA_INSTITUICAO_ENSINO = programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO " +
                "	JOIN ppg_gestao.programa_ies_periodo progIesPeriodoAtual ON programaIes.id_programa_ies_periodo = progIesPeriodoAtual.id_programa_ies_periodo " +
                "   JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
                "   LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO iesOrigem ON iesOrigem.ID_INSTITUICAO_ENSINO = posDoc.ID_INSTITUICAO_ENSINO_ORIGEM " +
                "   LEFT JOIN CORPORATIVO.PESSOA pessoaIesOrigem ON iesOrigem.ID_INSTITUICAO_ENSINO = pessoaIesOrigem.ID_PESSOA " +
                "   LEFT JOIN CORPORATIVO.PAIS paisIesOrigem ON pessoaIesOrigem.ID_PAIS = paisIesOrigem.ID_PAIS " +
                "   LEFT JOIN corporativo.identificador_registrado orcid ON (orcid.id_pessoa = pessoaPosDoc.id_pessoa AND orcid.id_tipo_identificador = :idTipoDocumentoORCID) " +
                " WHERE 1 = 1 ";

        if (whereAno) {
            sql += " AND ( " +
                    "    EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
                    "    AND (vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano) " +
                    " ) ";
        }

        if (wherePrograma)
            sql += " AND posDoc.ID_PROGRAMA = :idPrograma ";

        if (whereInstituicaoEnsino)
            sql += " AND ies.ID_INSTITUICAO_ENSINO = :idInstituicaoEnsino ";

        if (whereIdsRelacionamentos)
            sql += " AND " + SQLUtil.gerarStringIn("relPessoa.ID_RELACIONAMENTO", idsRelacionamentos) + " ";

        sql += " ORDER BY vinculo.DH_INICIO DESC, pessoaPosDoc.NM_PESSOA ";

        Query q = getEntityManager().createNativeQuery(select + sql);
        q.setParameter("idTipoDocumentoORCID", TipoIdentificadorRegistrado.ORCID);

        if (whereAno)
            q.setParameter("ano", ano);

        if (wherePrograma)
            q.setParameter("idPrograma", idPrograma);

        if (whereInstituicaoEnsino)
            q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);

        return q.getResultList();
    }

    private List<PosDoc> constroiListaResultados(List<Object[]> lista) {
        List<PosDoc> listaPosDocs = new ArrayList<>();
        List<Long> ids = new ArrayList<>();

        for (Object[] obj : lista) {
            PosDoc posDoc = constroiPosDoc(obj);
            
            if (!ids.contains(posDoc.getId())){
            	listaPosDocs.add(posDoc);
            	ids.add(posDoc.getId());
            }
        }

        return listaPosDocs;
    }

    private Map<RelacionamentoPessoa, PosDoc> constroiMapaRelacionamentoPosDoc(List<Object[]> lista) {
        Map<RelacionamentoPessoa, PosDoc> mapaRelacionamentoPosDoc = new HashMap<>();
        List<Long> ids = new ArrayList<>();

        for (Object[] obj : lista) {
            PosDoc posDoc = constroiPosDoc(obj);
            
            if (!ids.contains(posDoc.getId())){
            	mapaRelacionamentoPosDoc.put(posDoc.getRelacionamentoPessoa(), posDoc);
            	ids.add(posDoc.getId());
            }
        }

        return mapaRelacionamentoPosDoc;
    }

    private PosDoc constroiPosDoc(Object[] obj) {
        int i = 0;

        PosDoc posDoc = new PosDoc();
        posDoc.setVinculoAtual(new PosDocVinculo());
        posDoc.setId(parseLong(obj[i++]));
        
        posDoc.getVinculoAtual().setDataInicio(parseDate(obj[i++]));
        posDoc.getVinculoAtual().setDataFim(parseDate(obj[i++]));

        posDoc.getRelacionamentoPessoa().setId(parseLong(obj[i++]));
        posDoc.getRelacionamentoPessoa().setTipoRelacionamento(new TipoRelacionamentoPessoa(parseLong(obj[i++])));
        posDoc.getRelacionamentoPessoa().getSubPapel().setId(parseLong(obj[i++]));
        posDoc.getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa(parseLong(obj[i++])));
        posDoc.getRelacionamentoPessoa().getPessoaFisica().setId(parseLong(obj[i++]));
        posDoc.getRelacionamentoPessoa().getPessoaFisica().setNmPessoa(parseString(obj[i++]));
        posDoc.getRelacionamentoPessoa().getPessoaFisica().setDtNascimento(parseDate(obj[i++]));
        posDoc.getRelacionamentoPessoa().getPessoaFisica().setTpGenero(parseString(obj[i++]));
        posDoc.getRelacionamentoPessoa().getPessoaFisica().setPais(new Pais(parseLong(obj[i++])));
        posDoc.getRelacionamentoPessoa().getPessoaFisica().getPais().setNmPais(parseString(obj[i++]));

        posDoc.getProgramaInstituicaoEnsino().setId(parseLong(obj[i++]));
        posDoc.getProgramaInstituicaoEnsino().setPeriodoAtual(new ProgramaIesPeriodo());
        posDoc.getProgramaInstituicaoEnsino().getPeriodoAtual().setDataInclusao(parseDate(obj[i++]));
        posDoc.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
        posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));

        posDoc.getInstituicaoEnsinoOrigem().setId(parseLong(obj[i++]));
        posDoc.getInstituicaoEnsinoOrigem().setSgInstituicaoEnsino(parseString(obj[i++]));
        posDoc.getInstituicaoEnsinoOrigem().setNmPessoa(parseString(obj[i++]));
        posDoc.getInstituicaoEnsinoOrigem().setPais(new Pais(parseLong(obj[i++])));
        posDoc.getInstituicaoEnsinoOrigem().getPais().setNmPais(parseString(obj[i++]));
        
        String irOrcid = (String)obj[i++];
        if (ValidatorUtil.isNotEmpty(irOrcid)) {
        	IdentificadorRegistrado orcid = new IdentificadorRegistrado();
        	orcid.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.ORCID));
        	orcid.setNumeroIdentificadorRegistrado(irOrcid);
        	if (posDoc.getPessoaFisica().getIdentificadoresRegistrados() == null) {
        		posDoc.getPessoaFisica().setIdentificadoresRegistrados(new ArrayList<IdentificadorRegistrado>());
        	}
        	posDoc.getPessoaFisica().getIdentificadoresRegistrados().add(orcid);
        }

        return posDoc;
    }

    public Map<Pessoa, List<Pair<Date, Date>>> findDatasPosDocsByPessoaProgramaAno(Collection<Long> idsPessoa, long idPrograma, int ano) {
        String sql = " SELECT papelPosDoc.ID_PESSOA, vinculo.DH_INICIO, vinculo.DH_FIM " +
                " FROM PPG_ONLINE.POS_DOC posDoc " +
                "	JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON vinculo.id_pos_doc = posDoc.id_pos_doc " +
                "   JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento ON relacionamento.ID_RELACIONAMENTO = posDoc.ID_RELACIONAMENTO " +
                "   JOIN CORPORATIVO.PAPEL_PESSOA papelPosDoc ON papelPosDoc.ID_PAPEL_PESSOA = relacionamento.ID_SUB_PAPEL " +
                " WHERE " + SQLUtil.gerarStringIn("papelPosDoc.ID_PESSOA", idsPessoa) + " " +
                "   AND posDoc.ID_PROGRAMA = :idPrograma " +
                "   AND ( " +
                "       EXTRACT(YEAR FROM vinculo.DH_INICIO) <= :ano " +
                "       AND (vinculo.DH_FIM IS NULL OR EXTRACT(YEAR FROM vinculo.DH_FIM) >= :ano ) " +
                "   ) ";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("ano", ano);

        List<Object[]> lista = q.getResultList();
        Map<Pessoa, List<Pair<Date, Date>>> mapa = new HashMap<>();
        for (Object[] obj : lista) {
        	int i = 0;
            Pessoa pessoa = new PessoaFisica(parseLong(obj[i++]));
            Date dtInicial = parseDate(obj[i++]);
            Date dtFinal = parseDate(obj[i++]);

            if (!mapa.containsKey(pessoa)) {
                List<Pair<Date, Date>> lista2 = new ArrayList<>();
                lista2.add(new Pair<>(dtInicial, dtFinal));
                mapa.put(pessoa, lista2);
            } else
                mapa.get(pessoa).add(new Pair<>(dtInicial, dtFinal));
        }

        return mapa;
    }

    public Map<PosDoc, List<Pair<Date, Date>>> findDatasPosDoc(Collection<Long> idsPosDocs) {
        String sql = " SELECT posDoc.ID_POS_DOC, vinculo.DH_INICIO, vinculo.DH_FIM " +
                " FROM PPG_ONLINE.POS_DOC posDoc " +
                "	JOIN PPG_ONLINE.POS_DOC_VINCULO vinculo ON vinculo.id_pos_doc = posDoc.id_pos_doc " +
                " WHERE " + SQLUtil.gerarStringIn("posDoc.ID_POS_DOC", idsPosDocs) + " ";

        Query q = getEntityManager().createNativeQuery(sql);

        List<Object[]> lista = q.getResultList();

        Map<PosDoc, List<Pair<Date, Date>>> mapa = new HashMap<>();

        for(Object[] obj : lista){

            int i = 0;

            PosDoc posDoc = new PosDoc(parseLong(obj[i++]));
            if (!mapa.containsKey(posDoc))
                mapa.put(posDoc, new ArrayList<Pair<Date, Date>>());

            mapa.get(posDoc).add(new Pair<>(parseDate(obj[i++]), parseDate(obj[i++])));
        }

        return mapa;
    }
}