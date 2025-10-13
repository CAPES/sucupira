/**
 *
 */
package br.gov.capes.sucupira.gestaoppg.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProReitorDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;


/**
 * Responsável por realizar consultas referentes ao pro reitor
 *
 * @author Daniel Cunha
 *
 */
@Named
public class ProReitorDao extends GenericDao implements IProReitorDao {

    /**
     * Recupera o pró-reitor atual de acordo com a pessoa
     *
     * @param idPessoa
     * @return
     */
    public RelacionamentoPessoa findByPessoa(long idPessoa) {
        try {
            String hql = "SELECT relacionamento " +
                    "FROM RelacionamentoPessoa relacionamento " +
                    "JOIN relacionamento.subPapel papelPessoa " +
                    "JOIN papelPessoa.pessoa pessoa " +
                    "JOIN papelPessoa.tipoPapel tipoPapel " +
                    "JOIN relacionamento.relacionamentosOcorrencia relOcorrencia " +
                    "WHERE ( relOcorrencia.dtFimRelacionamento IS NULL OR relOcorrencia.dtFimRelacionamento >= SYSDATE ) AND pessoa.id = :idPessoa " +
                    "AND tipoPapel.id IN (:proreitor, :dirigente)";

            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idPessoa", idPessoa);
            q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
            q.setParameter("dirigente", TipoPapelPessoa.TIPO_PAPEL_DIRIGENTE_INSTITUICAO);

            q.getResultList();
            RelacionamentoPessoa proreitor = (RelacionamentoPessoa) q.getSingleResult();

            return proreitor;
        } catch (NoResultException e) {
            return null;
        }
    }


    public Long findIdRelacionamentoByPessoa(long idPessoa, long idIes) {
        try {
            String hql = "SELECT relacionamento.id " +
                    "FROM RelacionamentoPessoa relacionamento " +
                    "JOIN relacionamento.subPapel papelPessoa " +
                    "JOIN relacionamento.superPapel superPapel " +
                    "JOIN superPapel.pessoa pessoaIes " +
                    "JOIN papelPessoa.pessoa pessoa " +
                    "JOIN papelPessoa.tipoPapel tipoPapel " +
                    "JOIN relacionamento.relacionamentosOcorrencia relOcorrencia " +
                    "WHERE relOcorrencia.dtFimRelacionamento IS NULL AND pessoa.id = :idPessoa " +
                    "AND tipoPapel.id IN (:proreitor, :dirigente) " +
                    "AND pessoaIes.id = :idIes " +
                    " order by relacionamento.id desc ";

            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idPessoa", idPessoa);
            q.setParameter("idIes", idIes);
            q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
            q.setParameter("dirigente", TipoPapelPessoa.TIPO_PAPEL_DIRIGENTE_INSTITUICAO);


            List<Long> idsProreitor = (List<Long>) q.getResultList();
            if (ValidatorUtil.isNotEmpty(idsProreitor)) {
                return idsProreitor.get(0);
            }

            return 0L;
        } catch (NoResultException e) {
            return 0L;
        }
    }


    /**
     * Recupera o pró-reitor atual de acordo com a pessoa
     *
     * @param idPessoa
     * @return
     */
    public Map<Long, String> findByIes(List<Long> idsIes) {
        try {
            String hql = "SELECT super.pessoa.id, pessoa.nmPessoa " +
                    " FROM RelacionamentoPessoa relacionamento " +
                    " JOIN relacionamento.subPapel subPapel " +
                    " JOIN subPapel.pessoa pessoa " +
                    " JOIN relacionamento.superPapel super " +
                    " JOIN super.pessoa ies " +
                    " JOIN subPapel.tipoPapel tipoPapel " +
                    " JOIN relacionamento.relacionamentosOcorrencia relOcorrencia " +
                    " WHERE relOcorrencia.dtFimRelacionamento IS NULL " +
                    " AND " + SQLUtil.gerarStringIn("super.pessoa.id", idsIes) +
                    " AND tipoPapel.id = :proreitor ";

            Map<Long, String> mapa = new HashMap<Long, String>();

            Query q = getEntityManager().createQuery(hql);
            q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
            List<Object[]> result = q.getResultList();
            for (Object[] obj : result) {
                int i = 0;
                mapa.put((Long) obj[i++], (String) obj[i++]);
            }
            return mapa;
        } catch (NoResultException e) {
            return null;
        }
    }


    /**
     * Responsável por recuperar as {@link InstituicaoEnsino} do pró-reitor
     *
     * @param idPessoa
     * @return
     */
    public List<InstituicaoEnsino> findInstituicoes(long idPessoa) {
        String hql = " SELECT DISTINCT ies.id, ies.cdInstituicaoEnsino, ies.sgInstituicaoEnsino, "
                + " ies.csSituacaoInstituicao, ies.csStatusJuridico, ies.cdInstituicaoCapes, "
                + " ies.anIgc, ies.nrFaixaIgc, ies.cdOrganizacaoAcademica, ies.nrContinuoIgc, "
                + " pessoaIes.nmPessoa, pessoaIes.tpPessoa, pessoaIes.idPessoaSybase, "
                + " pais.id, pais.nmPais, pais.sgPais "
                + " FROM RelacionamentoPessoa relacionamento "
                + " JOIN relacionamento.subPapel papelPessoa "
                + " JOIN papelPessoa.tipoPapel tipoPapelPessoa "
                + " JOIN papelPessoa.pessoa pessoa "
                + " JOIN relacionamento.superPapel papelIes "
                + " JOIN papelIes.pessoa pessoaIes "
                + " JOIN pessoaIes.pais pais "
                + " JOIN relacionamento.relacionamentosOcorrencia relOcorrencia, InstituicaoEnsino ies "
                + " WHERE ies.id = pessoaIes.id "
                + " AND relOcorrencia.dtFimRelacionamento IS NULL "
                + " AND pessoa.id = :idPessoa "
                + " AND tipoPapelPessoa.id in (:proreitor, :dirigente) "
                + " ORDER BY pessoaIes.nmPessoa ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idPessoa", idPessoa);
        q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("dirigente",
                TipoPapelPessoa.TIPO_PAPEL_DIRIGENTE_INSTITUICAO);

        List<InstituicaoEnsino> instituicoes = new ArrayList<InstituicaoEnsino>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0;

            InstituicaoEnsino ies = new InstituicaoEnsino();
            ies.setPais(new Pais());

            ies.setId((Long) obj[i++]);
            ies.setCdInstituicaoEnsino((String) obj[i++]);
            ies.setSgInstituicaoEnsino((String) obj[i++]);
            ies.setCsSituacaoInstituicao((String) obj[i++]);
            ies.setCsStatusJuridico((Character) obj[i++]);
            ies.setCdInstituicaoCapes((String) obj[i++]);
            ies.setAnIgc((Short) obj[i++]);
            ies.setNrFaixaIgc((Short) obj[i++]);
            ies.setCdOrganizacaoAcademica((Long) obj[i++]);
            ies.setNrContinuoIgc((BigDecimal) obj[i++]);
            ies.setNmPessoa((String) obj[i++]);
            ies.setTpPessoa((Character) obj[i++]);
            ies.setIdPessoaSybase((Long) obj[i++]);
            ies.getPais().setId((Long) obj[i++]);
            ies.getPais().setNmPais((String) obj[i++]);

            instituicoes.add(ies);
        }



        return instituicoes;
    }

    public  Map<Long, Boolean> findMantenedora(List<InstituicaoEnsino> instituicoes) {
            Map<Long, Boolean> matriz = new TreeMap<>();
            String sql = " SELECT ies.ID_INSTITUICAO_ENSINO, relP.ID_TIPO_RELACIONAMENTO " +
                    " FROM CORPORATIVO.INSTITUICAO_ENSINO ies " +
                    " INNER JOIN CORPORATIVO.PAPEL_PESSOA papelM  ON papelM.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
                    " INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relP on papelM.ID_PAPEL_PESSOA = relP.ID_SUPER_PAPEL " +
                    " AND relP.ID_TIPO_RELACIONAMENTO = 20 " +
                    " INNER join CORPORATIVO.PESSOA p on ies.ID_INSTITUICAO_ENSINO = p.ID_PESSOA "
                    + " WHERE " + SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", instituicoes);

            Query q = getEntityManager().createNativeQuery(sql);
            List<Object[]> result = q.getResultList();
            for (Object[] obj : result) {
                int i = 0;
                matriz.put(ParserUtil.parseLong(obj[i++]), obj[i++] != null ? true : false);
            }
        return matriz;
    }

    /**
     * Responsável por realizar uma consulta geral dos {@link ProReitor}
     * @param nomeIes
     * @param nomeProReitor
     * @param considerarSomenteIesComProgramaAtivo
     * @param paginacao
     * @return
     */
    @SuppressWarnings("unchecked")
    public Collection<ProReitor> findGeral(String nomeIes, String nomeProReitor, boolean considerarSomenteIesComProgramaAtivo, PaginacaoListagem paginacao) {
        boolean whereIes = !ValidatorUtil.isEmpty(nomeIes);
        boolean whereProReitor = !ValidatorUtil.isEmpty(nomeProReitor);

        String select = " SELECT DISTINCT relacao.ID_RELACIONAMENTO AS cod_relac_ies_proreitor, " +
                " pes.ID_PESSOA AS id_pessoa, pes.NM_PESSOA AS nome_proreitor, " +
                " ir.ds_identificador_registrado AS num_documento, " +
                " ies.ID_INSTITUICAO_ENSINO AS id_ies, pIes.NM_PESSOA AS nome_ies, " +
                " ies.SG_INSTITUICAO_ENSINO AS sigla_ies ";

        String hql = " FROM corporativo.PESSOA pes " +
                " JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pes.id_pessoa and ir.id_tipo_identificador= :cpf) " +
                " JOIN corporativo.PESSOA_FISICA pesf ON (pes.ID_PESSOA = pesf.ID_PESSOA_FISICA) " +
                " JOIN CORPORATIVO.PAPEL_PESSOA papel ON (pesf.ID_PESSOA_FISICA = papel.ID_PESSOA) " +
                " JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tp_papel ON (papel.ID_TIPO_PAPEL = tp_papel.ID_TIPO_PAPEL) " +
                " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacao ON (relacao.ID_SUB_PAPEL = papel.ID_PAPEL_PESSOA) " +
                " JOIN CORPORATIVO.PAPEL_PESSOA papelIES ON (papelIES.ID_PAPEL_PESSOA = relacao.ID_SUPER_PAPEL) " +
                " JOIN CORPORATIVO.TIPO_PAPEL_PESSOA tp_papelIES ON (papelIES.ID_TIPO_PAPEL = tp_papelIES.ID_TIPO_PAPEL) " +
                " JOIN corporativo.INSTITUICAO_ENSINO ies ON (ies.ID_INSTITUICAO_ENSINO = papelIES.ID_PESSOA) " +
                " JOIN corporativo.PESSOA pIes ON (ies.ID_INSTITUICAO_ENSINO = pIes.ID_PESSOA) " +
                " JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relacao.id_relacionamento = relOcorrencia.id_relacionamento " +

                " WHERE relOcorrencia.dt_fim_relacionamento IS NULL " +
                " AND tp_papel.ID_TIPO_PAPEL = :proreitor ";

        if (whereIes) {
            hql += " AND (	UPPER(pIes.NM_PESSOA) LIKE :nomeIes  " +
                    " 		OR UPPER(ies.sg_instituicao_ensino) LIKE :nomeIes " +
                    "		OR UPPER(ies.cd_instituicao_ensino) LIKE :nomeIes " +
                    " ) ";
        }

        if (whereProReitor) {
            hql += " AND (	UPPER(pes.NM_PESSOA) LIKE :nomeProReitor OR (UPPER(ir.ds_identificador_registrado) LIKE :nomeProReitor )) ";
        }

        if (considerarSomenteIesComProgramaAtivo) {
            hql += " AND EXISTS ( " +
                    "	SELECT 1 " +
                    "	FROM ppg_gestao.programa_instituicao_ensino programaIes " +
                    " 	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = programaIes.id_programa_ies_periodo " +
                    "	JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = programaIes.id_programa " +
                    "	JOIN ppg_gestao.programa_situacao programa_situacao on programa_situacao.id_programa_situacao = programa.id_programa_situacao_atual " +
                    "	WHERE programaIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
                    "	AND (periodo.dh_fim IS NULL or periodo.dh_fim > sysdate) " +
                    "	AND programa_situacao.id_tp_situacao_programa IN " + SQLUtil.gerarStringIn(TipoSituacao.EM_FUNCIONAMENTO,
                    TipoSituacao.PROJETO,
                    TipoSituacao.EM_DESATIVACAO) +
                    " ) ";
        }

        hql += " ORDER BY pIes.NM_PESSOA, pes.NM_PESSOA";

        Query q = getEntityManager().createNativeQuery(select + hql.toString());
        q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
        
        if (whereIes)
            q.setParameter("nomeIes", "%" + nomeIes.toUpperCase() + "%");

        if (whereProReitor) {
            q.setParameter("nomeProReitor", "%" + nomeProReitor.toUpperCase() + "%");
        }

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT relacao.id_relacionamento) " + hql.toString());
            count.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
            count.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
            
            if (whereIes)
                count.setParameter("nomeIes", "%" + nomeIes.toUpperCase() + "%");

            if (whereProReitor) {
                count.setParameter("nomeProReitor", "%" + nomeProReitor.toUpperCase() + "%");    
            }

            paginacao.setTotalRegistros(Integer.parseInt("" + count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Object[]> resultados = q.getResultList();

        Collection<ProReitor> proReitores = new ArrayList<ProReitor>();

        for (Object[] obj : resultados) {
            int i = 0;

            ProReitor p = new ProReitor();
            p.inicializaDados();

            p.setId(((BigDecimal) obj[i++]).longValue());
            p.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
            p.getPessoa().setNmPessoa((String) obj[i++]);
            p.getPessoa().setDsIdentificadorRegistrado((String) obj[i++]);
            p.getIesAtual().setId(((BigDecimal) obj[i++]).longValue());
            p.getIesAtual().setNmPessoa((String) obj[i++]);
            p.getIesAtual().setSgInstituicaoEnsino((String) obj[i++]);

            proReitores.add(p);
        }

        return proReitores;
    }

    /**
     * Consulta que retorna os dados do endereço da pessoa passada como parâmetro
     *
     * @param idPessoa
     * @return
     */
    @SuppressWarnings("unchecked")
    public EnderecoFisico findEnderecoFisicoPessoa(Long idPessoa) {

        List<EnderecoFisico> enderecos = new ArrayList<EnderecoFisico>();

        String hql = " SELECT ef " +
                " FROM EnderecoFisico ef " +
                " WHERE ef.pessoa.id = :idPessoa ";

        Query q = getEntityManager().createNativeQuery(hql);
        q.setParameter("idPessoa", idPessoa);

        enderecos = q.getResultList();

        if (!ValidatorUtil.isEmpty(enderecos))
            return enderecos.get(0);

        return null;
    }

    /**
     * Recupera o {@link ProReitor} vigente de uma determinada instituição de ensino.
     *
     * @param idIes
     * @return
     */
    public ProReitor findByIes(long idIes) {
        String sql = " SELECT relPessoa.id_relacionamento AS relPessoa, " +
                "		  pessoa.id_pessoa AS idPessoa, " +
                "		  pessoa.nm_pessoa AS nomeProreitor, " +
                "		  pessoa.ds_identificador_registrado, " +
                "		  email.ID_CORREIO_ELETRONICO," +
                "		  email.DS_CORREIO_ELETRONICO " +
                " FROM corporativo.relacionamento_pessoa relPessoa " +
                "	JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
                "	JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
                "	JOIN corporativo.papel_pessoa papelIes ON relPessoa.id_super_papel = papelIes.id_papel_pessoa " +
                "	JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
                "	LEFT JOIN CORPORATIVO.correio_eletronico email ON (pessoa.id_pessoa = email.id_pessoa " +
                "		AND email.id_finalidade_endereco = :contato AND email.in_principal_finalidade = :finalidade ) " +
                " WHERE (relOcorrencia.dt_fim_relacionamento IS NULL OR relOcorrencia.DT_FIM_RELACIONAMENTO > :hoje)  " +
                "	AND papelPessoa.id_tipo_papel = :proreitor " +
                "	AND papelIes.id_pessoa = :idIes";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("hoje", new Date(), TemporalType.DATE);
        q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
        q.setParameter("finalidade", new Character('S'));
        q.setParameter("idIes", idIes);

        @SuppressWarnings("unchecked")
        List<Object[]> resultados = q.getResultList();

        ProReitor proReitor = new ProReitor();

        for (Object[] obj : resultados) {
            int i = 0;
            proReitor.inicializaDados();
            proReitor.setId(((BigDecimal) obj[i++]).longValue());
            proReitor.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
            proReitor.getPessoa().setNmPessoa((String) obj[i++]);
            proReitor.getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
            proReitor.getPessoa().setCorreioEletronico(new CorreioEletronico());
            proReitor.getPessoa().getCorreioEletronico().setId(parseLong(obj[i++]));
            proReitor.getPessoa().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));
        }

        return proReitor;
    }

    /**
     * Recupera o {@link ProReitor} vigente de uma determinada instituição de ensino.
     *
     * @param idIes
     * @return
     */
    public Map<InstituicaoEnsino, ProReitor> findAllByIes(List<Long> idsIes) {
        String sql = " SELECT relPessoa.id_relacionamento AS relPessoa, " +
                "		  papelIes.id_pessoa AS idIes, " +
                "		  pessoa.id_pessoa AS idPessoa, " +
                "		  pessoa.nm_pessoa AS nomeProreitor," +
                "		  email.ID_CORREIO_ELETRONICO," +
                "		  email.DS_CORREIO_ELETRONICO " +
                " FROM corporativo.relacionamento_pessoa relPessoa " +
                "	JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa " +
                "	JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
                "	JOIN corporativo.papel_pessoa papelIes ON relPessoa.id_super_papel = papelIes.id_papel_pessoa " +
                "	JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
                "	LEFT JOIN CORPORATIVO.correio_eletronico email ON (pessoa.id_pessoa = email.id_pessoa " +
                "		AND email.id_finalidade_endereco = :contato AND email.in_principal_finalidade = :finalidade ) " +
                " WHERE relOcorrencia.DT_INICIO_RELACIONAMENTO <= :hoje " +
                "	AND (relOcorrencia.dt_fim_relacionamento IS NULL OR relOcorrencia.DT_FIM_RELACIONAMENTO > :hoje) " +
                "	AND papelPessoa.id_tipo_papel = :proreitor " +
                "	AND " + SQLUtil.gerarStringIn("papelIes.id_pessoa", idsIes);

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("hoje", new Date(), TemporalType.DATE);
        q.setParameter("proreitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("contato", TipoFinalidadeEndereco.CONTATO);
        q.setParameter("finalidade", new Character('S'));

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        Map<InstituicaoEnsino, ProReitor> resultado = new HashMap<>();

        for (Object[] obj : lista) {
            int i = 0;

            ProReitor proReitor = new ProReitor();
            proReitor.inicializaDados();
            proReitor.setId(((BigDecimal) obj[i++]).longValue());

            InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));

            proReitor.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
            proReitor.getPessoa().setNmPessoa((String) obj[i++]);
            proReitor.getPessoa().setCorreioEletronico(new CorreioEletronico());
            proReitor.getPessoa().getCorreioEletronico().setId(parseLong(obj[i++]));
            proReitor.getPessoa().getCorreioEletronico().setDsCorreioEletronico(parseString(obj[i++]));

            if (!resultado.containsKey(ies))
                resultado.put(ies, proReitor);
        }

        return resultado;
    }

    public List<ProReitor> findProReitorRelatorio(String nomeIes, String nomeProReitor, boolean considerarSomenteIesComProgramaAtivo) {

        boolean whereIes = !ValidatorUtil.isEmpty(nomeIes);
        boolean whereProReitor = !ValidatorUtil.isEmpty(nomeProReitor);

        String sql = " SELECT DISTINCT " +
                "	relPessoa.id_relacionamento, " +
                "	pessoaProReitor.id_pessoa, " +
                "	pessoaproreitor.nm_pessoa as nomeProReitor, " +
                "   ir.ds_identificador_registrado as identificador, " +
                "  bolsa.categoria, " +
                " 	ies.id_instituicao_ensino, " +
                "	ies.sg_instituicao_ensino, " +
                "	ies.CD_INSTITUICAO_CAPES, " +
                "	ies.CD_INSTITUICAO_ENSINO as cd_emec, " +
                "	pessoaies.nm_pessoa as nomeies, " +
                "	cnpj.ds_identificador_registrado as cnpj_ies," +
                "	ies.an_igc, " +
                "	ies.nr_continuo_igc, " +
                "	ies.nr_faixa_igc, " +
                " 	ies.nr_latitude, " +
                "	ies.nr_longitude, " +
                "	ies.cs_status_juridico " +

                //Relacionamento, Pessoa Pro-Reitor
                " FROM CORPORATIVO.relacionamento_pessoa relPessoa " +
                " JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
                " JOIN CORPORATIVO.papel_pessoa papelpessoa ON relpessoa.id_sub_papel = papelpessoa.id_papel_pessoa " +
                " JOIN CORPORATIVO.pessoa pessoaProReitor ON papelpessoa.id_pessoa = pessoaProReitor.id_pessoa " +
                " JOIN corporativo.identificador_registrado ir ON (ir.id_pessoa = pessoaProReitor.id_pessoa and ir.id_tipo_identificador= :cpf) " +

                //Instituição de Ensino
                " JOIN CORPORATIVO.papel_pessoa papelIes ON relpessoa.id_super_papel = papelies.id_papel_pessoa " +
                " JOIN CORPORATIVO.pessoa pessoaIes ON papelies.id_pessoa = pessoaies.id_pessoa " +
                " JOIN CORPORATIVO.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoaies.id_pessoa " +

                //CNPJ IES
                " LEFT JOIN corporativo.identificador_registrado cnpj ON (" +
                "	cnpj.id_tipo_identificador = :idCnpj " +
                "	AND cnpj.id_pessoa = ies.id_instituicao_ensino " +
                " )" +

                //Bolsa de Produtividade e Pesquisa
                " LEFT JOIN sac_legado.sica_dados_pessoais dados_pessoais ON dados_pessoais.documento = ir.ds_identificador_registrado " +
                " LEFT JOIN sac_legado.sica_bolsa bolsa ON bolsa.identificador = dados_pessoais.identificador " +

                " WHERE relOcorrencia.dt_fim_relacionamento IS NULL " +
                " AND papelpessoa.id_tipo_papel = :tp_proReitor ";

        if (whereIes) {
            sql += " AND (	UPPER(pessoaIes.NM_PESSOA) LIKE :nomeIes  " +
                    " 		OR UPPER(ies.sg_instituicao_ensino) LIKE :nomeIes " +
                    "		OR UPPER(ies.cd_instituicao_ensino) LIKE :nomeIes " +
                    " ) ";
        }

        if (whereProReitor) {
            sql += " AND UPPER(pessoaProReitor.NM_PESSOA) LIKE :nomeProReitor  ";
        }

        if (considerarSomenteIesComProgramaAtivo) {
            sql += " AND EXISTS ( " +
                    "	SELECT 1 " +
                    "	FROM ppg_gestao.programa_instituicao_ensino programaIes " +
                    " 	JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo ON periodo.id_programa_ies_periodo = programaIes.id_programa_ies_periodo " +
                    "	JOIN ppg_gestao.programa_ppg programa ON programa.id_programa = programaIes.id_programa " +
                    "	JOIN ppg_gestao.programa_situacao programa_situacao on programa_situacao.id_programa_situacao = programa.id_programa_situacao_atual " +
                    "	WHERE programaIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
                    "	AND (periodo.dh_fim IS NULL or periodo.dh_fim > sysdate) " +
                    "	AND programa_situacao.id_tp_situacao_programa IN " + SQLUtil.gerarStringIn(TipoSituacao.EM_FUNCIONAMENTO,
                    TipoSituacao.PROJETO,
                    TipoSituacao.EM_DESATIVACAO) +
                    " ) ";
        }

        sql += " ORDER BY pessoaIes.NM_PESSOA, pessoaProReitor.NM_PESSOA ";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("tp_proReitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
        q.setParameter("idCnpj", TipoIdentificadorRegistrado.CNPJ);

        if (whereIes) {
            q.setParameter("nomeIes", "%" + nomeIes.toUpperCase() + "%");
        }
        if (whereProReitor) {
            q.setParameter("nomeProReitor", "%" + nomeProReitor.toUpperCase() + "%");
        }

        List<ProReitor> proReitores = new ArrayList<>();

        @SuppressWarnings("unchecked")
        List<Object[]> resultado = q.getResultList();
        for (Object[] obj : resultado) {

            int i = 0;

            ProReitor pro = new ProReitor();
            pro.setSubPapel(new PapelPessoa());
            pro.getSubPapel().setPessoa(new PessoaFisica());
            pro.setSuperPapel(new PapelPessoa());
            pro.setSicaBolsaPessoa(new SicaBolsaPessoa());
            pro.getSicaBolsaPessoa().setSicaBolsa(new SicaBolsa());

            pro.setId(parseLong(obj[i++]));
            pro.getSubPapel().getPessoa().setId(parseLong(obj[i++]));
            pro.getSubPapel().getPessoa().setNmPessoa(parseString(obj[i++]));
            pro.getSubPapel().getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
            pro.getSubPapel().getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
            pro.getSubPapel().getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(parseString(obj[i++]));
            pro.getSicaBolsaPessoa().getSicaBolsa().setCategoria(parseString(obj[i++]));

            InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
            ies.setSgInstituicaoEnsino(parseString(obj[i++]));
            ies.setCdInstituicaoCapes(parseString(obj[i++]));
            ies.setCdInstituicaoEnsino(parseString(obj[i++]));
            ies.setNmPessoa(parseString(obj[i++]));
            ies.setDsIdentificadorRegistrado(parseString(obj[i++]));

            Object anIgc = obj[i++];
            if (anIgc != null) {
                ies.setAnIgc(parseShort(anIgc));
            }

            ies.setNrContinuoIgc((BigDecimal) obj[i++]);

            Object neFaixa = obj[i++];
            if (neFaixa != null) {
                ies.setNrFaixaIgc(parseShort(neFaixa));
            }

            Object nrLati = obj[i++];
            if (nrLati != null) {
                ies.setNrLatitude(parseDouble(nrLati));
            }

            Object nrLongi = obj[i++];
            if (nrLongi != null) {
                ies.setNrLongitude(parseDouble(nrLongi));
            }

            ies.setStatusJuridicoIes(parseCharacter(obj[i++]));
            pro.getSuperPapel().setPessoa(ies);

            proReitores.add(pro);
        }

        return proReitores;
    }

    /**
     * Recupera o relacionamento do {@link ProReitor} atual de acordo com a instituicao
     *
     * @param idPessoa
     * @return
     */
    public Map<Long, ProReitor> findProReitorByIes(List<Long> idsIes) {

        String sql = "SELECT DISTINCT ies.ID_INSTITUICAO_ENSINO, relPessoa.id_relacionamento, pessoaProReitor.id_pessoa," +
                " pessoaproreitor.nm_pessoa as nomeProReitor, COALESCE(email.ds_correio_eletronico, '-') as emailProReitor, " +
                " COALESCE(tel.cd_area, '-') as cdTelProReitor, COALESCE(tel.nr_telefone, '-') as telProReitor, " +
                " ir.DS_IDENTIFICADOR_REGISTRADO, tir.ID_TIPO_IDENTIFICADOR " +
                " FROM CORPORATIVO.relacionamento_pessoa relPessoa " +
                " JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento " +
                " JOIN CORPORATIVO.papel_pessoa papelpessoa ON relpessoa.id_sub_papel = papelpessoa.id_papel_pessoa " +
                " JOIN CORPORATIVO.pessoa pessoaProReitor ON papelpessoa.id_pessoa = pessoaProReitor.id_pessoa " +
                " JOIN corporativo.identificador_registrado ir ON ir.id_pessoa = pessoaProReitor.id_pessoa " +
                " JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tir ON (ir.ID_TIPO_IDENTIFICADOR = tir.ID_TIPO_IDENTIFICADOR and tir.ID_TIPO_IDENTIFICADOR IN (1,3) ) " +
                " JOIN CORPORATIVO.papel_pessoa papelIes ON relpessoa.id_super_papel = papelies.id_papel_pessoa " +
                " JOIN CORPORATIVO.pessoa pessoaIes ON papelies.id_pessoa = pessoaies.id_pessoa " +
                " JOIN CORPORATIVO.instituicao_ensino ies ON ies.id_instituicao_ensino = pessoaies.id_pessoa " +
                " LEFT JOIN CORPORATIVO.correio_eletronico email ON (pessoaproreitor.id_pessoa = email.id_pessoa AND (email.id_finalidade_endereco IN (:finalidadeContato, :finalidadeComercial)) " +
                "						AND email.in_principal_finalidade = 'S' ) " +
                " LEFT JOIN CORPORATIVO.telefone tel ON (tel.id_pessoa = pessoaproreitor.id_pessoa AND (tel.id_finalidade_endereco IN (:finalidadeContato, :finalidadeComercial)) " +
                "						AND tel.in_principal_finalidade = 'S') " +
                "WHERE relOcorrencia.dt_fim_relacionamento IS NULL " +
                " AND papelpessoa.id_tipo_papel = :papelProReitor " +
                " AND " + SQLUtil.gerarStringIn("ies.ID_INSTITUICAO_ENSINO", idsIes);

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("papelProReitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
        q.setParameter("finalidadeContato", TipoFinalidadeEndereco.CONTATO);
        q.setParameter("finalidadeComercial", TipoFinalidadeEndereco.COMERCIAL);

        @SuppressWarnings("unchecked")
        List<Object[]> result = q.getResultList();

        HashMap<Long, ProReitor> resultado = new HashMap<Long, ProReitor>();

        for (Object[] obj : result) {

            int i = 0;

            ProReitor p = new ProReitor();

            Long idIes = ((BigDecimal) obj[i++]).longValue();
            p.inicializaDados();
            p.setId(((BigDecimal) obj[i++]).longValue());
            p.setPessoa(new PessoaFisica(((BigDecimal) obj[i++]).longValue()));
            p.getPessoa().setNmPessoa((String) obj[i++]);
            p.getPessoa().setTelefone(new Telefone());
            p.getPessoa().setCorreioEletronico(new CorreioEletronico());
            p.getPessoa().getCorreioEletronico().setDsCorreioEletronico((String) obj[i++]);
            p.getPessoa().getTelefone().setCdArea((String) obj[i++]);
            p.getPessoa().getTelefone().setNrTelefone((String) obj[i++]);
            p.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
            p.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado((String) obj[i++]);
            p.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
            p.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().setId(((BigDecimal) obj[i++]).longValue());

            if (resultado.get(idIes) == null)
                resultado.put(idIes, p);

        }
        return resultado;

    }

    public List<HashMap<String, Object>> consultaPUBLICO(long idIes, String nomeProReitor, PaginacaoListagem paginacao) {

        String select = " SELECT distinct relacionamento.id_relacionamento, pessoa.id_pessoa, pessoaies.nm_pessoa AS nomeIes, pessoa.nm_pessoa AS nomeProReitor, ies.id_instituicao_ensino ";

        String sql = " FROM CORPORATIVO.pessoa pessoa " +
                " JOIN corporativo.identificador_registrado ir " +
                " ON ir.id_pessoa = pessoa.id_pessoa " +
                " JOIN CORPORATIVO.pessoa_fisica pessoafisica " +
                " ON pessoa.id_pessoa = pessoafisica.id_pessoa_fisica " +
                " JOIN CORPORATIVO.papel_pessoa papelpessoa " +
                " ON papelpessoa.id_pessoa = pessoa.id_pessoa " +
                " JOIN CORPORATIVO.tipo_papel_pessoa tipopapelpessoa " +
                " ON papelpessoa.id_tipo_papel = tipopapelpessoa.id_tipo_papel " +
                " JOIN CORPORATIVO.relacionamento_pessoa relacionamento " +
                " ON relacionamento.id_sub_papel = papelpessoa.id_papel_pessoa " +
                " JOIN CORPORATIVO.papel_pessoa papelIes " +
                " ON papelIes.id_papel_pessoa = relacionamento.id_super_papel " +
                " JOIN CORPORATIVO.tipo_papel_pessoa tipopapelIes " +
                " ON papelIes.id_tipo_papel = tipopapelIes.id_tipo_papel " +
                " JOIN CORPORATIVO.instituicao_ensino ies " +
                " ON ies.id_instituicao_ensino = papelies.id_pessoa " +
                " JOIN CORPORATIVO.pessoa pessoaIes " +
                " ON ies.id_instituicao_ensino = pessoaIes.id_pessoa " +
                " JOIN CORPORATIVO.relacionamento_ocorrencia relOcorrencia " +
                " ON relacionamento.id_relacionamento = relOcorrencia.id_relacionamento " +
                " WHERE relocorrencia.dt_fim_relacionamento IS NULL " +
                " AND tipopapelpessoa.id_tipo_papel = :tipoProReitor ";

        if (idIes > 0)
            sql += " AND ies.id_instituicao_ensino = :idIes ";

        if (!nomeProReitor.equals(""))
            sql += "AND (LOWER(pessoa.NM_PESSOA) LIKE LOWER('%' || :nomeProReitor || '%' ) " +
                    "OR (LOWER(ir.ds_identificador_registrado) LIKE LOWER('%' || :nomeProReitor || '%') " +
                    "AND ir.id_tipo_identificador IN (:cpf, :passaporte))) ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        q.setParameter("tipoProReitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);

        if (idIes > 0)
            q.setParameter("idIes", idIes);

        if (!nomeProReitor.equals("")) {
            q.setParameter("nomeProReitor", "%" + nomeProReitor.toUpperCase() + "%");
            q.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
            q.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
        }

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT relacionamento.id_relacionamento) " + sql);

            count.setParameter("tipoProReitor", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);

            if (idIes > 0)
                count.setParameter("idIes", idIes);

            if (!nomeProReitor.equals("")) {
                count.setParameter("nomeProReitor", "%" + nomeProReitor.toUpperCase() + "%");
                count.setParameter("cpf", TipoIdentificadorRegistrado.CPF);
                count.setParameter("passaporte", TipoIdentificadorRegistrado.PASSAPORTE);
            }

            paginacao.setTotalRegistros(Integer.parseInt("" + count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        List<HashMap<String, Object>> proReitores = new ArrayList<HashMap<String, Object>>();
        for (Object[] obj : lista) {
            HashMap<String, Object> pr = new HashMap<String, Object>();
            pr.put("idPessoa", ((BigDecimal) obj[1]).longValue());
            pr.put("nomeIes", (String) obj[2]);
            pr.put("nome", (String) obj[3]);
            pr.put("idIes", ((BigDecimal) obj[4]).longValue());

            proReitores.add(pr);
        }

        return proReitores;
    }
    
    public List<String> findEmailsAllProReitores() {
		
		String sql = " SELECT pes.ID_PESSOA AS id_pessoa, email.DS_CORREIO_ELETRONICO " + 
				"FROM corporativo.PESSOA pes " + 
				"JOIN CORPORATIVO.PAPEL_PESSOA papel ON (pes.ID_PESSOA = papel.ID_PESSOA) " + 
				"JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacao ON (relacao.ID_SUB_PAPEL = papel.ID_PAPEL_PESSOA) " + 
				"JOIN CORPORATIVO.PAPEL_PESSOA papelIES ON (papelIES.ID_PAPEL_PESSOA = relacao.ID_SUPER_PAPEL) " + 
				"JOIN corporativo.INSTITUICAO_ENSINO ies ON (ies.ID_INSTITUICAO_ENSINO = papelIES.ID_PESSOA) " +
				"JOIN CORPORATIVO.CORREIO_ELETRONICO email ON (email.ID_PESSOA = papel.ID_PESSOA " + 
				"            AND email.IN_PRINCIPAL_FINALIDADE = 'S' " + 
				"            AND email.id_finalidade_endereco  = " + TipoFinalidadeEndereco.CONTATO + ")" +
				"JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relacao.id_relacionamento = relOcorrencia.id_relacionamento " + 
				"WHERE relOcorrencia.dt_fim_relacionamento IS NULL " + 
				"AND papel.ID_TIPO_PAPEL = " + TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR + 
				"AND EXISTS " + 
				"  (SELECT 1" + 
				"  FROM ppg_gestao.programa_instituicao_ensino programaIes " + 
				"  JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO periodo " + 
				"  ON periodo.id_programa_ies_periodo = programaIes.id_programa_ies_periodo " + 
				"  JOIN ppg_gestao.programa_ppg programa " + 
				"  ON programa.id_programa = programaIes.id_programa " + 
				"  JOIN ppg_gestao.programa_situacao programa_situacao " + 
				"  ON programa_situacao.id_programa_situacao      = programa.id_programa_situacao_atual " + 
				"  WHERE programaIes.id_instituicao_ensino        = ies.id_instituicao_ensino " + 
				"  AND (periodo.dh_fim IS NULL " + 
				"  OR periodo.dh_fim > :hoje) " + 
				"  AND " + SQLUtil.gerarStringIn("programa_situacao.id_tp_situacao_programa", TipoSituacao.EM_FUNCIONAMENTO,
	                    TipoSituacao.PROJETO,
	                    TipoSituacao.EM_DESATIVACAO) + 
				")";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<String> emails = new ArrayList<>();
		for(Object[] obj : lista){
			int i = 0;
			
			BigDecimal idAreaAvaliacao = (BigDecimal)obj[i++];
			String dsEmail = (String) obj[i++];
				
			emails.add(dsEmail);
			}
					
		return emails;
	}

    @Override
    public boolean isProReitorPrincipalByProgramaAndPessoa(long idPrograma, long idPessoa) {
        final String sql =
                "SELECT 1 " +
                "FROM CORPORATIVO.RELACIONAMENTO_PESSOA rp " +
                "JOIN CORPORATIVO.PAPEL_PESSOA pp ON pp.ID_PAPEL_PESSOA = rp.ID_SUB_PAPEL " +
                "JOIN CORPORATIVO.PAPEL_PESSOA superPapel ON superPapel.ID_PAPEL_PESSOA = rp.ID_SUPER_PAPEL " +
                "JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = superPapel.ID_PESSOA " +
                "JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO pie ON pie.ID_INSTITUICAO_ENSINO = ies.ID_INSTITUICAO_ENSINO " +
                "JOIN PPG_GESTAO.PROGRAMA_IES_PERIODO pip ON pip.ID_PROGRAMA_IES_PERIODO = pie.ID_PROGRAMA_IES_PERIODO " +
                "WHERE rp.ID_TIPO_RELACIONAMENTO = 11 " +          // relacionamento pró-reitor x IES
                "  AND pp.ID_TIPO_PAPEL = 45 " +                   // pró-reitor
                "  AND pp.ID_PESSOA = :idPessoa " +
                "  AND pie.ID_PROGRAMA = :idPrograma " +
                "  AND pip.DH_INICIO <= SYSDATE " +
                "  AND (pip.DH_FIM IS NULL OR pip.DH_FIM >= SYSDATE) " +
                "  AND pie.IN_IES_PRINCIPAL = :principal " +
                "  AND EXISTS ( " +
                "        SELECT 1 FROM CORPORATIVO.RELACIONAMENTO_OCORRENCIA ro " +
                "        WHERE ro.ID_RELACIONAMENTO = rp.ID_RELACIONAMENTO " +
                "          AND ro.DT_INICIO_RELACIONAMENTO <= SYSDATE " +
                "          AND (ro.DT_FIM_RELACIONAMENTO IS NULL OR ro.DT_FIM_RELACIONAMENTO >= SYSDATE) " +
                "      ) " +
                "  AND ROWNUM = 1";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPessoa",   idPessoa);
        q.setParameter("idPrograma", idPrograma);
        q.setParameter("principal", Boolean.TRUE);

        @SuppressWarnings("unchecked")
        java.util.List<?> result = q.getResultList();
        return !result.isEmpty();
    }


}
