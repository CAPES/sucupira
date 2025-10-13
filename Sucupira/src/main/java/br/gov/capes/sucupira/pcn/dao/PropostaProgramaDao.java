package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_pcn.adapter.dao.IPropostaProgramaDao;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dto.PropostaProgramaDto;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;

/**
 * Responsável realizar as consultas que diz respeito às propostas de programa.
 *
 * @author Thalisson Muriel
 */
public class PropostaProgramaDao extends GenericDao implements IPropostaProgramaDao {


    /**
     * Método que realiza a consulta projetada para popular uma proposta
     *
     * @param idPropostaPrograma
     * @return
     */
    public PropostaPrograma findProjetadoByPrimaryKey(Long idPropostaPrograma) {
        String hql = "SELECT propostaIes.id, "
                + " instituicao.id, "
                + " instituicao.nmPessoa, "
                + " proposta.id, "
                + " proposta.ano, "
                + " proposta.numero,  "
                + " proposta.modalidadeEnsino.id, "
                + " modalidadeEnsino.nome, "
                + " municipio.nmMunicipio, "
                + " uf.sgUf, "
                + " pessoa.id, "
                + " pessoa.nmPessoa, "
                + " pessoa.dsIdentificadorRegistrado, "
                + " modalidade.id, "
                + " modalidade.nome, "
                + " prog.id, "
                + " prog.nome, "
                + " prog.codigo, "
                + " proposta.nomePrograma, "
                + " areaAvaliacao.id, "
                + " areaAvaliacao.nome, "
                + " situacao.id,"
                + " situacao.dataCadastro, "
                + " tipoSit.id, "
                + " tipoSit.nome, "
                + " areaConhecimento.id,"
                + " areaConhecimento.nome, "
                + " calendario.id, "
                + " evento.id, "
                + " calendario.dataInicial, "
                + " calendario.dataFinal, "
                + " calendario.dataExclusao,"
                + " calendario.denominacao, "
                + " calendario.anoBase, "
                + " areaAvaliacaoSubmissao.id, "
                + " areaAvaliacaoSubmissao.nome, "
                + " areaConhecimentoSubmissao.id,"
                + " areaConhecimentoSubmissao.nome "
                + " FROM PropostaInstituicaoEnsino propostaIes "
                + " JOIN propostaIes.instituicao instituicao "
                + " JOIN propostaIes.proposta proposta "
                + " JOIN proposta.pessoa pessoa "
                + " JOIN proposta.modalidade modalidade "
                + " JOIN proposta.modalidadeEnsino modalidadeEnsino "
                + " JOIN proposta.situacao situacao "
                + " LEFT JOIN proposta.municipioOfertado municipio "
                + " LEFT JOIN municipio.uf uf "
                + " JOIN situacao.tipo tipoSit "
                + " JOIN proposta.calendario calendario "
                + " JOIN calendario.evento evento "
                + " LEFT JOIN proposta.areaAvaliacao areaAvaliacao "
                + " LEFT JOIN proposta.areaConhecimento areaConhecimento "
                + " LEFT JOIN proposta.areaAvaliacaoSubmissao areaAvaliacaoSubmissao "
                + " LEFT JOIN proposta.areaConhecimentoSubmissao areaConhecimentoSubmissao "
                + " LEFT JOIN proposta.programa prog "
                + " WHERE propostaIes.principal = :principal "
                + " AND proposta.id = :idPropostaPrograma ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idPropostaPrograma", idPropostaPrograma);
        q.setParameter("principal", Boolean.TRUE);

        List<Object[]> lista = q.getResultList();

        for (Object[] obj : lista) {
            int i = 0;

            PropostaPrograma proposta = new PropostaPrograma();
            PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
            propostaIes.setId((Long) obj[i++]);
            propostaIes.setInstituicao(new InstituicaoEnsino((Long) obj[i++]));
            propostaIes.getInstituicao().setNmPessoa((String) obj[i++]);

            proposta = new PropostaPrograma();
            proposta.setIntituicaoEnsino(propostaIes);

            proposta.setId((Long) obj[i++]);
            proposta.setAno((Long) obj[i++]);
            proposta.setNumero((Long) obj[i++]);
            proposta.setModalidadeEnsino(new ModalidadeEnsino(parseLong(obj[i++])));
            proposta.getModalidadeEnsino().setNome(parseString(obj[i++]));
            proposta.setMunicipioOfertado(new Municipio());
            proposta.getMunicipioOfertado().setNmMunicipio(parseString(obj[i++]));
            proposta.getMunicipioOfertado().setUf(new Uf());
            proposta.getMunicipioOfertado().getUf().setSgUf(parseString(obj[i++]));

            proposta.setPessoa(new PessoaFisica());
            proposta.getPessoa().setId((Long) obj[i++]);
            proposta.getPessoa().setNmPessoa((String) obj[i++]);
            proposta.getPessoa().setDsIdentificadorRegistrado(parseString(obj[i++]));
            proposta.setModalidade(new ProgramaModalidade());
            proposta.getModalidade().setId((Long) obj[i++]);
            proposta.getModalidade().setNome((String) obj[i++]);

            proposta.setPrograma(new Programa());

            Object idPrograma = obj[i++];
            Object nomeProg = obj[i++];
            Object codProg = obj[i++];

            if (idPrograma != null) {
                proposta.getPrograma().setId((Long) idPrograma);
                proposta.getPrograma().setNome((String) nomeProg);
                proposta.getPrograma().setCodigo(parseString(codProg));
            }

            Object nomeProgProp = obj[i++];

            if (nomeProgProp != null)
                proposta.setNomePrograma((String) nomeProgProp);

            proposta.setAreaAvaliacao(new AreaAvaliacao());

            Object idAreaAv = obj[i++];
            Object nomeAreaAv = obj[i++];

            if (idAreaAv != null) {
                proposta.getAreaAvaliacao().setId((Long) idAreaAv);
                proposta.getAreaAvaliacao().setNome((String) nomeAreaAv);
            }

            proposta.setSituacao(new PropostaSituacao());
            Object idSituacao = obj[i++];
            proposta.getSituacao().setId((Long) idSituacao);
            proposta.getSituacao().setTipo(new TipoSituacaoProposta());
            proposta.getSituacao().setDataCadastro((Date) obj[i++]);


            Object idTipoSituacao = obj[i++];
            proposta.getSituacao().getTipo().setId((Long) idTipoSituacao);

            Object nomeTipoSit = obj[i++];
            proposta.getSituacao().getTipo().setNome((String) nomeTipoSit);


            proposta.setAreaConhecimento(new AreaConhecimento());

            Object idAreaConh = obj[i++];
            Object nmAreConh = obj[i++];

            if (idAreaConh != null) {
                proposta.getAreaConhecimento().setId((Long) idAreaConh);
                proposta.getAreaConhecimento().setNome((String) nmAreConh);
            }


            CalendarioEvento calendario = new CalendarioEvento();
            calendario.setId((Long) obj[i++]);
            calendario.setEvento(new Evento());
            calendario.getEvento().setId((Long) obj[i++]);
            calendario.setDataInicial((Date) obj[i++]);
            calendario.setDataFinal((Date) obj[i++]);
            calendario.setDataExclusao((Date) obj[i++]);
            calendario.setDenominacao((String) obj[i++]);
            calendario.setAnoBase((Integer) obj[i++]);

            proposta.setCalendario(calendario);

            proposta.setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));
            proposta.setAreaConhecimentoSubmissao(new AreaConhecimento(parseLong(obj[i++])));
            proposta.getAreaConhecimentoSubmissao().setNome(parseString(obj[i++]));
            proposta.getAreaConhecimento().setAreaAvaliacao(proposta.getAreaAvaliacaoSubmissao());

            return proposta;
        }
        return null;
    }

    /**
     * Responsável por recuperar o próximo número da proposta de programa
     *
     * @return
     * @throws DAOException
     */
    public long getNextNumeroProposta() throws DAOException {
        String hql = "SELECT MAX(proposta.numero) " +
                "FROM PropostaPrograma proposta " +
                "WHERE proposta.ano = :ano";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("ano", new Long(CalendarUtil.getAnoAtual()));

        Long numeroMaximo = (Long) q.getSingleResult();

        return numeroMaximo != null ? numeroMaximo + 1 : 1;
    }

    /**
     * Responsável por recuperar o nome da proposta de programa
     *
     * @param idProposta
     * @return
     */
    public String getNomePropostaPrograma(long idProposta) {
        try {

            String hql = "SELECT p.nomePrograma FROM PropostaPrograma p WHERE p.id = :idProposta ";
            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idProposta", idProposta);
            q.setMaxResults(1);

            return (String) q.getSingleResult();

        } catch (NoResultException nre) {
            return null;
        }
    }


    /**
     * Responsável por recuperar todas as propostas de um coordenador
     *
     * @param idPessoa
     * @return
     */
    public Map<InstituicaoEnsino, List<PropostaPrograma>> findByPessoa(long idPessoa) {
        try {
            String hql = "SELECT propostaIes.id, "
                    + " instituicao.id, "
                    + " instituicao.nmPessoa, "
                    + " proposta.id, "
                    + " proposta.ano, "
                    + " proposta.numero,  "
                    + " proposta.anoInicioGraduacao, "
                    + " pessoa.id, "
                    + " pessoa.nmPessoa, "
                    + " modalidade.id, "
                    + " modalidade.nome, "
                    + " prog.id, "
                    + " prog.nome, "
                    + " proposta.nomePrograma, "
                    + " areaAvaliacao.id, "
                    + " areaAvaliacao.nome, "
                    + " situacao.id,"
                    + " situacao.dataCadastro, "
                    + " tipoSit.id, "
                    + " tipoSit.nome, "
                    + " areaConhecimento.id,"
                    + " areaConhecimento.nome,"
                    + " calendario.id, "
                    + " evento.id, "
                    + " calendario.dataInicial, "
                    + " calendario.dataFinal, "
                    + " calendario.dataExclusao,"
                    + " calendario.denominacao, "
                    + " calendario.anoBase "
                    + " FROM PropostaInstituicaoEnsino propostaIes "
                    + " JOIN propostaIes.instituicao instituicao "
                    + " JOIN propostaIes.proposta proposta "
                    + " JOIN proposta.pessoa pessoa "
                    + " JOIN proposta.modalidade modalidade "
                    + " JOIN proposta.situacao situacao "
                    + " JOIN situacao.tipo tipoSit "
                    + " JOIN proposta.calendario calendario "
                    + " JOIN calendario.evento evento "
                    + " LEFT JOIN proposta.areaAvaliacaoSubmissao areaAvaliacao "
                    + " LEFT JOIN proposta.areaConhecimentoSubmissao areaConhecimento "
                    + " LEFT JOIN proposta.programa prog " +
                    "WHERE proposta.pessoa.id = :idPessoa " +
                    "AND propostaIes.principal = :principal " +
                    "ORDER BY proposta.ano DESC, proposta.numero DESC";

            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idPessoa", idPessoa);
            q.setParameter("principal", Boolean.TRUE);

            @SuppressWarnings("unchecked")
            List<Object[]> lista = q.getResultList();

            Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();

            for (Object[] obj : lista) {
                int i = 0;

                PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
                propostaIes.setId((Long) obj[i++]);
                propostaIes.setInstituicao(new InstituicaoEnsino((Long) obj[i++]));
                propostaIes.getInstituicao().setNmPessoa((String) obj[i++]);

                propostaIes.setProposta(new PropostaPrograma());
                propostaIes.getProposta().setId((Long) obj[i++]);
                propostaIes.getProposta().setAno((Long) obj[i++]);
                propostaIes.getProposta().setNumero((Long) obj[i++]);
                propostaIes.getProposta().setAnoInicioGraduacao((Long) obj[i++]);

                propostaIes.getProposta().setPessoa(new PessoaFisica());
                propostaIes.getProposta().getPessoa().setId((Long) obj[i++]);
                propostaIes.getProposta().getPessoa().setNmPessoa((String) obj[i++]);
                propostaIes.getProposta().setModalidade(new ProgramaModalidade());
                propostaIes.getProposta().getModalidade().setId((Long) obj[i++]);
                propostaIes.getProposta().getModalidade().setNome((String) obj[i++]);

                propostaIes.getProposta().setPrograma(new Programa());

                Object idPrograma = obj[i++];
                Object nomeProg = obj[i++];

                if (idPrograma != null) {
                    propostaIes.getProposta().getPrograma().setId((Long) idPrograma);
                    propostaIes.getProposta().getPrograma().setNome((String) nomeProg);
                }

                Object nomeProgProp = obj[i++];

                if (nomeProgProp != null)
                    propostaIes.getProposta().setNomePrograma((String) nomeProgProp);

                propostaIes.getProposta().setAreaAvaliacaoSubmissao(new AreaAvaliacao());

                Object idAreaAv = obj[i++];
                Object nomeAreaAv = obj[i++];

                if (idAreaAv != null) {
                    propostaIes.getProposta().getAreaAvaliacaoSubmissao().setId((Long) idAreaAv);
                    propostaIes.getProposta().getAreaAvaliacaoSubmissao().setNome((String) nomeAreaAv);
                }

                propostaIes.getProposta().setSituacao(new PropostaSituacao());
                Object idSituacao = obj[i++];
                propostaIes.getProposta().getSituacao().setId((Long) idSituacao);
                propostaIes.getProposta().getSituacao().setTipo(new TipoSituacaoProposta());
                propostaIes.getProposta().getSituacao().setDataCadastro((Date) obj[i++]);


                Object idTipoSituacao = obj[i++];
                propostaIes.getProposta().getSituacao().getTipo().setId((Long) idTipoSituacao);

                Object nomeTipoSit = obj[i++];
                propostaIes.getProposta().getSituacao().getTipo().setNome((String) nomeTipoSit);


                propostaIes.getProposta().setAreaConhecimentoSubmissao(new AreaConhecimento());
                Object idAreaConh = obj[i++];
                Object nmAreConh = obj[i++];

                if (idAreaConh != null) {
                    propostaIes.getProposta().getAreaConhecimentoSubmissao().setId((Long) idAreaConh);
                    propostaIes.getProposta().getAreaConhecimentoSubmissao().setNome((String) nmAreConh);
                }

                CalendarioEvento calendario = new CalendarioEvento();
                calendario.setId((Long) obj[i++]);
                calendario.setEvento(new Evento());
                calendario.getEvento().setId((Long) obj[i++]);
                calendario.setDataInicial((Date) obj[i++]);
                calendario.setDataFinal((Date) obj[i++]);
                calendario.setDataExclusao((Date) obj[i++]);
                calendario.setDenominacao((String) obj[i++]);
                calendario.setAnoBase((Integer) obj[i++]);

                propostaIes.getProposta().setCalendario(calendario);

                if (!mapaPropostas.containsKey(propostaIes.getInstituicao()))
                    mapaPropostas.put(propostaIes.getInstituicao(), new ArrayList<PropostaPrograma>());

                if (!mapaPropostas.get(propostaIes.getInstituicao()).contains(propostaIes.getProposta()))
                    mapaPropostas.get(propostaIes.getInstituicao()).add(propostaIes.getProposta());

            }

            return mapaPropostas;
        } catch (NoResultException e) {
            return null;
        }
    }

    /**
     * Responsável por recuperar os cursos vinculados à proposta
     *
     * @param idProposta
     * @return
     */
    public List<PropostaCurso> findPropostasCurso(long idProposta) {
        String hql = "SELECT DISTINCT(curso) " +
                "FROM PropostaCurso curso " +
                "LEFT JOIN FETCH curso.areasCurso " +
                "WHERE curso.propostaPrograma.id = :idProposta";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idProposta", idProposta);

        @SuppressWarnings("unchecked")
        List<PropostaCurso> cursos = q.getResultList();

        return cursos;
    }

    /**
     * Responsável por recuperar as últimas propostas de acordo com sua situação e instituição
     *
     * @param idIes
     * @param idSituacao
     * @param numSolicitacoes
     * @return
     */
    public List<PropostaPrograma> findUltimasSolicitacoes(Long idIes, Long idSituacao, int numSolicitacoes) {
        boolean whereIes = (idIes != null && idIes > 0 ? true : false);
        boolean whereSituacao = (idSituacao != null && idSituacao > 0 ? true : false);

        String hql = "SELECT proposta " +
                "FROM PropostaInstituicaoEnsino propostaIes " +
                "JOIN propostaIes.proposta proposta " +
                "WHERE 1 = 1 ";

        if (whereIes)
            hql += "AND propostaIes.instituicao.id = :idIes ";

        if (whereSituacao)
            hql += "AND proposta.situacao.tipo.id = :idSituacao ";

        hql += "ORDER BY proposta.situacao.dataCadastro DESC";

        Query q = getEntityManager().createQuery(hql);
        q.setMaxResults(numSolicitacoes);

        if (whereIes)
            q.setParameter("idIes", idIes);

        if (whereSituacao)
            q.setParameter("idSituacao", idSituacao);

        @SuppressWarnings("unchecked")
        List<Object> lista = q.getResultList();

        List<PropostaPrograma> propostas = new ArrayList<PropostaPrograma>();

        for (Object proposta : lista)
            if (!propostas.contains(proposta))
                propostas.add((PropostaPrograma) proposta);

        return propostas;
    }


    public List<PropostaSituacao> findHistoricoProposta(long idProposta) {

        String hql = " SELECT ps.id, "
                + " ps.tipo.id, "
                + " ps.tipo.nome, "
                + " ps.descricao, "
                + " ps.dataCadastro "
                + " FROM PropostaSituacao ps "
                + " WHERE ps.proposta.id = :idProposta "
                + " ORDER BY ps.dataCadastro DESC";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idProposta", idProposta);

        List<Object[]> result = q.getResultList();

        List<PropostaSituacao> propostas = new ArrayList<PropostaSituacao>();

        for (Object[] obj : result) {
            int i = 0;
            PropostaSituacao ps = new PropostaSituacao();
            ps.setId((Long) obj[i++]);
            ps.setTipo(new TipoSituacaoProposta());
            ps.getTipo().setId((Long) obj[i++]);
            ps.getTipo().setNome((String) obj[i++]);
            ps.setDescricao((String) obj[i++]);
            ps.setDataCadastro((Date) obj[i++]);

            propostas.add(ps);
        }

        return propostas;
    }


    /**
     * Responsável por realizar uma consulta geral das propostas
     *
     * @param numero
     * @param ano
     * @param listaIes
     * @param nomePrograma
     * @param idTipo
     * @param idModalidade
     * @param idCalendario
     * @param idSituacao
     * @param idAreaAvaliacao
     * @param periodoInicial
     * @param periodoFinal
     * @param paginacao
     * @return
     */


    public Map<InstituicaoEnsino, List<PropostaPrograma>> findGeral(Long numero, Long ano, List<Long> listaIes, String nomePrograma, Long idModalidade, Long idModalidadeEnsino, Long idEtapaAvaliacao,
                                                                    List<Long> idCalendario, boolean limitarSituacoesProposta, List<Long> Situacao, List<Long> idAreaAvaliacao, long idAreaAvaliacaoSubmissao, Date periodoInicial, Date periodoFinal, boolean encaminhadaCapes,
                                                                    boolean encaminhadaProReitoria, boolean inAcessoPermitido, long idTipoEtapa, long tipoAcesso, Collection<Long> eventosPermissao, long statusAdmissibilidade, String statusJuridico,
                                                                    PaginacaoListagem paginacao) {
        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
        boolean whereModalidadeEnsino = idModalidadeEnsino != null && idModalidadeEnsino > 0;
        boolean whereEtapa = (idEtapaAvaliacao != null && idEtapaAvaliacao > 0 ? true : false);
        boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
        boolean whereAreaSubmissao = ValidatorUtil.isNotEmpty(idAreaAvaliacaoSubmissao);
        boolean whereStatusAdmissibilidade = ValidatorUtil.isNotEmpty(statusAdmissibilidade);
        boolean whereStatuJuridico = ValidatorUtil.isNotEmpty(statusJuridico);

        String select = "SELECT propostaIes.id_prop_programa_ies, " +
                "		instituicao.id_instituicao_ensino, " +
                "		pessoaIes.nm_pessoa AS nmPessoaIes, " +
                "		instituicao.sg_instituicao_ensino, " +
                "		proposta.id_prop_programa, " +
                "		proposta.an_solicitacao, " +
                "		proposta.nr_solicitacao,    " +
                "		pessoa.id_pessoa,  " +
                "		pessoa.nm_pessoa,  " +
                "		modalidade.id_programa_modalidade, " +
                "		modalidade.nm_programa_modalidade,  " +
                "		prog.id_programa, " +
                "		prog.nm_programa AS nomePrograma," +
                "		prog.CD_PROGRAMA_PPG, conceito.DS_CONCEITO, " +
                "		proposta.nm_programa, " +
                "		areaAvaliacao.id_area_avaliacao, " +
                "		areaAvaliacao.nm_area_avaliacao, " +
                "		areaAvaliacaoSub.id_area_avaliacao AS ID_AREA_SUBMISSAO, " +
                "		areaAvaliacaoSub.nm_area_avaliacao AS NM_AREA_SUBMISSAO, " +
                "		situacao.id_prop_situacao," +
                "		tipoSit.id_prop_tp_situacao,  " +
                "		tipoSit.nm_prop_tp_situacao , " +
                "		proposta.id_calendario_evento ," +
                "		instituicao.CS_STATUS_JURIDICO ";

        String sqlFrom = "	FROM ppg_pcn.prop_programa_ies propostaIes " +
                "		JOIN corporativo.instituicao_ensino instituicao ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino " +
                "		JOIN corporativo.pessoa pessoaIes ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa " +
                "		JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa = proposta.id_prop_programa " +
                "		JOIN corporativo.pessoa pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa " +
                "		JOIN ppg_gestao.programa_modalidade modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade " +
                "		JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao " +
                "		JOIN ppg_pcn.prop_tp_situacao tipoSit ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao  " +
                "		LEFT JOIN corporativo.area_avaliacao areaAvaliacao ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao " +
                "		LEFT JOIN corporativo.area_avaliacao areaAvaliacaoSub ON proposta.id_area_avaliacao_submissao = areaAvaliacaoSub.id_area_avaliacao " +
                "		LEFT JOIN ppg_gestao.programa_ppg prog ON proposta.id_programa = prog.id_programa " +
                "		LEFT JOIN PPG_PCN.STATUS_ADMISSIBILIDADE status ON status.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA " +
                "		LEFT JOIN PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL conceito ON conceito.ID_PROGRAMA = prog.id_programa ";


        String sqlEtapa = " JOIN (	" +
                "	SELECT DISTINCT etapa.id_etapa_avaliacao, etapa.nm_etapa_avaliacao , entidade.id_prop_programa, contexto.id_contexto_avaliacao " +
                "	FROM ppg_avaliacao.contexto_avaliacao contexto " +
                "		JOIN ppg_avaliacao.entidade_avaliativa_proposta entidade ON entidade.id_contexto_avaliacao = contexto.id_contexto_avaliacao " +
                "		JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = contexto.id_etapa_avaliacao " +
                "		JOIN ( " +
                "				SELECT MAX(situacao.dh_cadastro) AS max_data_situacao, " +
                "					   situacao.id_prop_tp_situacaO, " +
                "					   situacao.id_prop_programa " +
                "				FROM ppg_pcn.prop_situacao situacao " +
                "				WHERE situacao.id_prop_tp_situacao IN (" + TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA + "," + TipoSituacaoProposta.PENDENTE_ANALISE_MERITO + "," + TipoSituacaoProposta.PENDENTE_ANALISE_CTC + "," + TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO + "," + TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC + ") " +
                "				GROUP BY situacao.id_prop_tp_situacao, situacao.id_prop_programa " +
                "			) situacao ON situacao.id_prop_programa = entidade.id_prop_programa " +
                "		WHERE situacao.max_data_situacao BETWEEN contexto.dh_inicio_contexto AND contexto.dh_fim_contexto " +
                " ) etapa ON etapa.id_prop_programa = proposta.id_prop_programa";

        String sqlWhere = "	WHERE propostaIes.in_ies_principal = :principal ";

        if (limitarSituacoesProposta)
            sqlWhere += " AND " + SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", PropostaProgramaHelper.idsSitPropostasConsideradosParaCancelamento);

        if (whereNumero)
            sqlWhere += "AND proposta.nr_solicitacao = :numero ";

        if (whereAno)
            sqlWhere += "AND proposta.an_solicitacao = :ano ";

        if (ValidatorUtil.isNotEmpty(listaIes))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("instituicao.id_instituicao_ensino", listaIes);

        if (wherePrograma)
            sqlWhere += "AND (" +
                    "	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    ") ";

        if (whereModalidade)
            sqlWhere += "AND modalidade.id_programa_modalidade = :idModalidade ";

        if (whereModalidadeEnsino)
            sqlWhere += "AND proposta.id_modalidade_ensino = :idModalidadeEnsino ";

        if (whereEtapa)
            sqlWhere += "AND etapa.id_etapa_avaliacao = :idEtapaAvaliacao ";

        if (ValidatorUtil.isNotEmpty(idCalendario))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("proposta.id_calendario_evento", idCalendario);

        if (ValidatorUtil.isNotEmpty(Situacao))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", Situacao);

        if (ValidatorUtil.isNotEmpty(idAreaAvaliacao))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("areaAvaliacao.id_area_avaliacao", idAreaAvaliacao);

        if (wherePeriodo) {
            sqlWhere += "AND TRUNC(proposta.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
        } else if (periodoInicial != null) {
            sqlWhere += "AND :periodoInicial <= TRUNC(proposta.dh_cadastro) ";
        } else if (periodoFinal != null) {
            sqlWhere += "AND TRUNC(proposta.dh_cadastro) <= :periodoFinal ";
        }

        if (whereAreaSubmissao)
            sqlWhere += " AND areaAvaliacaoSub.ID_AREA_AVALIACAO = :areaSubmissao ";

        if (whereStatuJuridico)
            sqlWhere += " AND instituicao.CS_STATUS_JURIDICO = :statusJuridico ";


        if (encaminhadaCapes || encaminhadaProReitoria) {
            sqlWhere += " AND EXISTS(SELECT 1 FROM PPG_PCN.PROP_SITUACAO sit " +
                    "				JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO" +
                    "			WHERE sit.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA" +
                    "				AND tpSit.ID_PROP_TP_SITUACAO = :situacaoEncaminhamento) ";
        }

        if (inAcessoPermitido) {
            sqlWhere += " AND EXISTS ( " +
                    "	SELECT 1 " +
                    "	FROM ppg_pcn.permissao_proposta_coord_area acesso " +
                    "	WHERE acesso.id_prop_programa = proposta.id_prop_programa " +
                    "	AND acesso.id_tipo_etapa = :idTipoEtapa " +
                    "	AND acesso.tp_acesso = :tipoAcesso " +
                    "	AND ( " +
                    "		acesso.dt_inicial <= :hoje " +
                    "		AND (	" +
                    "			acesso.dt_final IS NULL " +
                    "			OR acesso.dt_final >= :hoje " +
                    "		) " +
                    "	) ";

            if (isNotEmpty(eventosPermissao)) {
                sqlWhere += " AND " + SQLUtil.gerarStringIn("acesso.id_evento_sae", eventosPermissao);
            }

            sqlWhere += " ) ";
        }

        if (whereStatusAdmissibilidade)
            sqlWhere += " AND status.ST_ADMISSIBILIDADE = :statusAdmissibilidade ";

        if (whereStatuJuridico)
            sqlWhere += " AND instituicao.CS_STATUS_JURIDICO = :statusJuridico ";

        sqlWhere += "ORDER BY proposta.an_solicitacao, proposta.nr_solicitacao DESC, pessoaIes.nm_pessoa ASC";

        Query q;
        if (whereEtapa) {
            q = getEntityManager().createNativeQuery(select + sqlFrom + sqlEtapa + sqlWhere);
        } else {
            q = getEntityManager().createNativeQuery(select + sqlFrom + sqlWhere);
        }

        setParametrosQueryFindGeral(numero, ano, nomePrograma, idModalidade, idModalidadeEnsino, idEtapaAvaliacao, periodoInicial, periodoFinal,
                encaminhadaCapes, encaminhadaProReitoria, inAcessoPermitido, idTipoEtapa, tipoAcesso, statusAdmissibilidade, statusJuridico, whereNumero,
                whereAno, wherePrograma, whereModalidade, whereModalidadeEnsino, wherePeriodo, whereStatusAdmissibilidade, whereEtapa, whereStatuJuridico, q);

        if (whereAreaSubmissao)
            q.setParameter("areaSubmissao", idAreaAvaliacaoSubmissao);

        if (whereStatuJuridico)
            q.setParameter("statusJuridico", statusJuridico);

        if (paginacao != null) {
            Query count;
            if (whereEtapa)
                count = getEntityManager().createNativeQuery("SELECT COUNT(proposta.id_prop_programa) " + sqlFrom + sqlEtapa + sqlWhere);
            else {
                count = getEntityManager().createNativeQuery("SELECT COUNT(proposta.id_prop_programa) " + sqlFrom + sqlWhere);
            }

            setParametrosQueryFindGeral(numero, ano, nomePrograma, idModalidade, idModalidadeEnsino, idEtapaAvaliacao, periodoInicial, periodoFinal,
                    encaminhadaCapes, encaminhadaProReitoria, inAcessoPermitido, idTipoEtapa, tipoAcesso, statusAdmissibilidade, statusJuridico, whereNumero,
                    whereAno, wherePrograma, whereModalidade, whereModalidadeEnsino, wherePeriodo, whereStatusAdmissibilidade, whereEtapa, whereStatuJuridico, count);

            if (whereAreaSubmissao)
                count.setParameter("areaSubmissao", idAreaAvaliacaoSubmissao);

            paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();

        for (Object[] obj : lista) {
            int i = 0;

            PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
            propostaIes.setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.setInstituicao(new InstituicaoEnsino(((BigDecimal) obj[i++]).longValue()));
            propostaIes.getInstituicao().setNmPessoa((String) obj[i++]);
            propostaIes.getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);

            int posicaoStatusJuridico = 24;
            Character statusJuridicoT = (Character) obj[posicaoStatusJuridico];

            propostaIes.getInstituicao().setStatusJuridico(String.valueOf(statusJuridicoT));


            propostaIes.setProposta(new PropostaPrograma());
            propostaIes.getProposta().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());

            propostaIes.getProposta().setPessoa(new PessoaFisica());
            propostaIes.getProposta().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getPessoa().setNmPessoa((String) obj[i++]);
            propostaIes.getProposta().setModalidade(new ProgramaModalidade());
            propostaIes.getProposta().getModalidade().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getModalidade().setNome((String) obj[i++]);

            propostaIes.getProposta().setPrograma(new Programa());

            Object idPrograma = obj[i++];
            Object nomeProg = obj[i++];
            Object cdProg = obj[i++];
            Object notaProg = obj[i++];

            if (idPrograma != null) {
                propostaIes.getProposta().getPrograma().setId(((BigDecimal) idPrograma).longValue());
                propostaIes.getProposta().getPrograma().setNome((String) nomeProg);
                propostaIes.getProposta().getPrograma().setCodigo(parseString(cdProg));
                propostaIes.getProposta().getPrograma().setNotaPrograma(parseString(notaProg));
            }

            Object nomeProgProp = obj[i++];

            if (nomeProgProp != null)
                propostaIes.getProposta().setNomePrograma((String) nomeProgProp);

            propostaIes.getProposta().setAreaAvaliacao(new AreaAvaliacao());

            Object idAreaAv = obj[i++];
            Object nomeAreaAv = obj[i++];

            if (idAreaAv != null) {
                propostaIes.getProposta().getAreaAvaliacao().setId(((BigDecimal) idAreaAv).longValue());
                propostaIes.getProposta().getAreaAvaliacao().setNome((String) nomeAreaAv);
            }

            propostaIes.getProposta().setAreaAvaliacaoSubmissao(new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));

            propostaIes.getProposta().setSituacao(new PropostaSituacao());
            propostaIes.getProposta().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getSituacao().setTipo(new TipoSituacaoProposta());
            propostaIes.getProposta().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getSituacao().getTipo().setNome((String) obj[i++]);
            propostaIes.getProposta().setCalendario(new CalendarioEvento(parseLong(obj[i++])));

            propostaIes.getProposta().setIntituicaoEnsino(propostaIes);

            if (!mapaPropostas.containsKey(propostaIes.getInstituicao()))
                mapaPropostas.put(propostaIes.getInstituicao(), new ArrayList<PropostaPrograma>());

            if (!mapaPropostas.get(propostaIes.getInstituicao()).contains(propostaIes.getProposta()))
                mapaPropostas.get(propostaIes.getInstituicao()).add(propostaIes.getProposta());

        }

        return mapaPropostas;
    }

    public List<PropostaPrograma> findPropostasOrigem(Long idPrograma) {

        String select =
                " SELECT " +
                        " prop.ID_PROP_PROGRAMA, prop.NR_SOLICITACAO, prop.AN_SOLICITACAO, coordenadorProp.ID_PESSOA, coordenadorProp.NM_PESSOA, " +
                        " prog.ID_PROGRAMA, prog.NM_PROGRAMA, prog.CD_PROGRAMA_PPG, modalidade.ID_PROGRAMA_MODALIDADE, modalidade.NM_PROGRAMA_MODALIDADE, " +
                        " fichaAvalProp.ID_FICHA_AVALIACAO_PROPOSTA, curso.ID_CURSO, grau.ID_GRAU_ACADEMICO, grau.NM_GRAU_ACADEMICO ";

        String sql =
                " FROM PPG_GESTAO.PROGRAMA_PPG prog " +
                        "   JOIN CURSO.CURSO_PPG curso ON curso.ID_PROGRAMA = prog.ID_PROGRAMA " +
                        "   JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = curso.ID_PROP_PROGRAMA " +
                        "   JOIN PPG_PCN.PROP_SITUACAO sitProp ON sitProp.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
                        "   JOIN PPG_PCN.PROP_TP_SITUACAO tpSitProp ON tpSitProp.ID_PROP_TP_SITUACAO = sitProp.ID_PROP_TP_SITUACAO " +
                        "   JOIN PPG_PCN.PROP_PROGRAMA_IES propProgIes ON propProgIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                        "   JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propProgIes.ID_INSTITUICAO_ENSINO " +
                        "   JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PROPOSTA fichaAvalProp ON fichaAvalProp.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                        "   JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = prog.ID_PROGRAMA_MODALIDADE " +
                        "   JOIN CORPORATIVO.GRAU_ACADEMICO grau ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +
                        "   JOIN CORPORATIVO.PESSOA coordenadorProp ON coordenadorProp.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR " +
                        " WHERE 1 = 1 " +
                        "   AND propProgIes.IN_IES_PRINCIPAL = :principal " +
                        "   AND tpSitProp.ID_PROP_TP_SITUACAO = :recomendada " +
                        "	AND prog.ID_PROGRAMA = :idPrograma " +
                        " ORDER BY prop.AN_SOLICITACAO, prop.NR_SOLICITACAO ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        q.setParameter("principal", Boolean.TRUE);
        q.setParameter("recomendada", TipoSituacaoProposta.PROPOSTA_RECOMENDADA);
        q.setParameter("idPrograma", idPrograma);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        List<PropostaPrograma> listaPropostas = new ArrayList<>();

        for (Object[] obj : lista) {
            int i = 0;

            PropostaPrograma prop = new PropostaPrograma(parseLong(obj[i++]));
            prop.setNumero(parseLong(obj[i++]));
            prop.setAno(parseLong(obj[i++]));

            prop.setPessoa(new PessoaFisica(parseLong(obj[i++])));
            prop.getPessoa().setNmPessoa(parseString(obj[i++]));

            prop.setPrograma(new Programa(parseLong(obj[i++])));
            prop.getPrograma().setNome(parseString(obj[i++]));
            prop.getPrograma().setCodigo(parseString(obj[i++]));

            prop.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
            prop.getModalidade().setNome(parseString(obj[i++]));

            prop.setAbstractFichaAvaliacao(new FichaAvaliacaoProposta());
            prop.getAbstractFichaAvaliacao().setId(parseLong(obj[i++]));

            Curso curso = new Curso();
            curso.setId(parseLong(obj[i++]));
            curso.setGrauAcademico(new GrauAcademico(parseLong(obj[i++]), parseString(obj[i++])));

            if (!listaPropostas.contains(prop))
                listaPropostas.add(prop);

            if (ValidatorUtil.isEmpty(listaPropostas.get(listaPropostas.indexOf(prop)).getPrograma().getCursos()))
                listaPropostas.get(listaPropostas.indexOf(prop)).getPrograma().setCursos(new ArrayList<Curso>());

            if (!listaPropostas.get(listaPropostas.indexOf(prop)).getPrograma().getCursos().contains(curso))
                listaPropostas.get(listaPropostas.indexOf(prop)).getPrograma().getCursos().add(curso);
        }

        return listaPropostas;
    }

    /**
     * Seta os parametros da query usada no método findGeral
     *
     * @param numero
     * @param ano
     * @param nomePrograma
     * @param idModalidade
     * @param periodoInicial
     * @param periodoFinal
     * @param encaminhadaCapes
     * @param encaminhadaProReitoria
     * @param inAcessoPermitido
     * @param idTipoEtapa
     * @param tipoAcesso
     * @param whereNumero
     * @param whereAno
     * @param wherePrograma
     * @param whereModalidade
     * @param wherePeriodo
     * @param q
     */
    private void setParametrosQueryFindGeral(Long numero, Long ano, String nomePrograma, Long idModalidade, Long idModalidadeEnsino, Long idEtapaAvaliacao,
                                             Date periodoInicial, Date periodoFinal, boolean encaminhadaCapes, boolean encaminhadaProReitoria,
                                             boolean inAcessoPermitido, long idTipoEtapa, long tipoAcesso, long statusAdmissibilidade, String statuJuridico, boolean whereNumero, boolean whereAno,
                                             boolean wherePrograma, boolean whereModalidade, boolean whereModalidadeEnsino, boolean wherePeriodo, boolean whereStatusAdmissibilidade, boolean whereEtapa, boolean whereStatusJuridico, Query q) {
        q.setParameter("principal", Boolean.TRUE);

        if (inAcessoPermitido) {
            q.setParameter("hoje", new Date());
            q.setParameter("idTipoEtapa", idTipoEtapa);
            q.setParameter("tipoAcesso", tipoAcesso);
        }

        if (whereNumero)
            q.setParameter("numero", numero);

        if (whereAno)
            q.setParameter("ano", ano);

        if (wherePrograma)
            q.setParameter("nomePrograma", nomePrograma.toUpperCase());

        if (whereModalidade)
            q.setParameter("idModalidade", idModalidade);

        if (whereModalidadeEnsino)
            q.setParameter("idModalidadeEnsino", idModalidadeEnsino);

        if (whereEtapa)
            q.setParameter("idEtapaAvaliacao", idEtapaAvaliacao);

        if (wherePeriodo) {
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        } else if (periodoInicial != null) {
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
        } else if (periodoFinal != null) {
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        }

        if (encaminhadaCapes)
            q.setParameter("situacaoEncaminhamento", TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);

        if (encaminhadaProReitoria)
            q.setParameter("situacaoEncaminhamento", TipoSituacaoProposta.ENVIADA);

        if (whereStatusAdmissibilidade)
            q.setParameter("statusAdmissibilidade", statusAdmissibilidade);

        if (whereStatusJuridico)
            q.setParameter("statusJuridico", statuJuridico);

    }


    /**
     * Método que retorna a quantidade de solicitações/proposta de cursos novos com base nos parâmetros
     * passados como parâmetro
     *
     * @param principal
     * @param listaIes
     * @param idSituacao
     * @return
     */
    public long qtdSolicitacoesPropostaCursosNovos(Boolean principal, List<InstituicaoEnsino> listaIes, long idSituacao) {

        String hql = "SELECT COUNT(proposta.id) " +
                " FROM PropostaInstituicaoEnsino propostaIes " +
                " JOIN propostaIes.proposta proposta " +
                " JOIN proposta.situacao situacao " +
                " JOIN situacao.tipo tipo " +

                " WHERE 1 = 1 " +
                " AND tipo.id = :idSituacao ";

        if (listaIes != null && !listaIes.isEmpty())
            hql += " AND " + SQLUtil.gerarStringInPersistDB("propostaIes.instituicao.id", listaIes);

        if (principal != null)
            hql += " AND propostaIes.principal = :principal ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idSituacao", idSituacao);

        if (principal != null)
            q.setParameter("principal", principal);

        return (long) q.getSingleResult();
    }

    /**
     * Responsável por realizar uma consulta das propostas enviadas
     *
     * @param idIes
     * @param nomePrograma
     * @param idGrauAcademico
     * @param idAreaAvaliacao
     * @param dataInicial
     * @param dataFinal
     * @param apenasHomologados
     * @return
     */
    public Map<InstituicaoEnsino, List<PropostaPrograma>> findEnviadas(Long idIes, String nomePrograma, Long idGrauAcademico, Long idAreaAvaliacao, Date dataInicial, Date dataFinal, boolean apenasHomologados, String statusJuridico) {

        boolean whereIes = ValidatorUtil.isNotEmpty(idIes);
        boolean wherePrograma = ValidatorUtil.isNotEmpty(nomePrograma);
        boolean whereGrauAcademico = ValidatorUtil.isNotEmpty(idGrauAcademico);
        boolean whereArea = ValidatorUtil.isNotEmpty(idAreaAvaliacao);
        boolean wherePeriodo = (ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal));
        boolean whereStatusJuridico = ValidatorUtil.isNotEmpty(statusJuridico);

        String select = " SELECT ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, ies.CS_STATUS_JURIDICO, pessoaIes.NM_PESSOA, prop.ID_PROP_PROGRAMA, " +
                " prop.NR_SOLICITACAO, prop.AN_SOLICITACAO, COALESCE(prop.NM_PROGRAMA, programa.NM_PROGRAMA) AS NM_PROGRAMA, prop.DH_CADASTRO, " +
                " histHom.ID_PROP_SITUACAO, histHom.DH_CADASTRO AS DH_HOM, propCurso.ID_PROP_CURSO, propCurso.NM_PROP_CURSO, nivel.ID_GRAU_ACADEMICO, nivel.NM_GRAU_ACADEMICO ";

        String sql = " FROM PPG_PCN.PROP_PROGRAMA prop " +
                " LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = prop.ID_PROGRAMA " +
                " JOIN PPG_PCN.PROP_SITUACAO sitProp ON prop.ID_PROP_SITUACAO = sitProp.ID_PROP_SITUACAO " +
                " JOIN PPG_PCN.PROP_CURSO propCurso ON propCurso.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                " JOIN CORPORATIVO.GRAU_ACADEMICO nivel ON nivel.ID_GRAU_ACADEMICO = propCurso.ID_GRAU_ACADEMICO " +
                " JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                " JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
                " JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
                " LEFT JOIN (SELECT MAX(ID_PROP_SITUACAO) AS ID_PROP_SITUACAO, ID_PROP_PROGRAMA FROM PPG_PCN.PROP_SITUACAO WHERE ID_PROP_TP_SITUACAO = 3 GROUP BY ID_PROP_PROGRAMA) hist ON hist.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                " LEFT JOIN PPG_PCN.PROP_SITUACAO histHom ON histHom.ID_PROP_SITUACAO = hist.ID_PROP_SITUACAO " +
                " WHERE propIes.IN_IES_PRINCIPAL = :principal " +
                " AND sitProp.ID_PROP_TP_SITUACAO IN (:enviada, :homologada) ";

        if (whereIes)
            sql += " AND ies.ID_INSTITUICAO_ENSINO = :idIes ";

        if (whereStatusJuridico)
            sql += " AND ies.CS_STATUS_JURIDICO = :statusJuridico ";

        if (wherePrograma)
            sql += " AND (" +
                    "	" + SQLUtil.gerarLikeSemAcentos("prop.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " " +
                    " ) ";

        if (whereGrauAcademico)
            sql += " AND propCurso.ID_GRAU_ACADEMICO = :idGrauAcademico ";

        if (whereArea)
            sql += " AND prop.ID_AREA_AVALIACAO = :idAreaAvaliacao ";

        if (wherePeriodo)
            sql += " AND prop.DH_CADASTRO BETWEEN :dataInicial AND :dataFinal ";
        else if (ValidatorUtil.isNotEmpty(dataInicial))
            sql += " AND prop.DH_CADASTRO >= :dataInicial ";
        else if (ValidatorUtil.isNotEmpty(dataFinal))
            sql += " AND prop.DH_CADASTRO <= :dataFinal ";

        if (apenasHomologados)
            sql += " AND hist.ID_PROP_PROGRAMA IS NOT NULL ";

        String order = " ORDER BY pessoaIes.NM_PESSOA, prop.AN_SOLICITACAO DESC, prop.NR_SOLICITACAO ";

        Query q = getEntityManager().createNativeQuery(select + sql + order);

        q.setParameter("principal", Boolean.TRUE);
        q.setParameter("enviada", TipoSituacaoProposta.ENVIADA);
        q.setParameter("homologada", TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR);

        if (whereIes)
            q.setParameter("idIes", idIes);

        if (whereStatusJuridico)
            q.setParameter("statusJuridico", statusJuridico);

        if (wherePrograma)
            q.setParameter("nomePrograma", nomePrograma.toUpperCase());

        if (whereGrauAcademico)
            q.setParameter("idGrauAcademico", idGrauAcademico);

        if (whereArea)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        if (wherePeriodo) {
            q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
            q.setParameter("dataFinal", dataFinal, TemporalType.DATE);
        } else if (ValidatorUtil.isNotEmpty(dataInicial))
            q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
        else if (ValidatorUtil.isNotEmpty(dataFinal))
            q.setParameter("dataFinal", dataFinal, TemporalType.DATE);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Map<InstituicaoEnsino, List<PropostaPrograma>> mapa = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();

        for (Object[] obj : lista) {
            int i = 0;

            InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
            ies.setSgInstituicaoEnsino(parseString(obj[i++]));
            String statusJuridicoConverter = parseString(obj[i++]);
            ies.setCsStatusJuridico(parseCharacter(statusJuridicoConverter));
            ies.setNmPessoa(parseString(obj[i++]));


            PropostaPrograma p = new PropostaPrograma(parseLong(obj[i++]));
            p.setNumero(parseLong(obj[i++]));
            p.setAno(parseLong(obj[i++]));
            p.setNomePrograma(parseString(obj[i++]));
            p.setDataCadastro(parseDate(obj[i++]));

            p.setSituacaoAnterior(new PropostaSituacao(parseLong(obj[i++])));
            p.getSituacaoAnterior().setDataCadastro(parseDate(obj[i++]));
            p.setPropostasCurso(new ArrayList<PropostaCurso>());

            PropostaCurso pC = new PropostaCurso();
            pC.setId(parseLong(obj[i++]));
            pC.setNomeCurso(parseString(obj[i++]));
            pC.setGrauAcademico(new GrauAcademico(parseLong(obj[i++])));
            pC.getGrauAcademico().setNome(parseString(obj[i++]));

            if (!mapa.containsKey(ies))
                mapa.put(ies, new ArrayList<PropostaPrograma>());

            if (!mapa.get(ies).contains(p))
                mapa.get(ies).add(p);

            if (!mapa.get(ies).get(mapa.get(ies).indexOf(p)).getPropostasCurso().contains(pC))
                mapa.get(ies).get(mapa.get(ies).indexOf(p)).getPropostasCurso().add(pC);
        }

        return mapa;
    }

    /**
     * Responsável por recuperar as {@link PropostaPrograma} pela área de modalidade
     *
     * @param idAreaAvaliacao
     * @param idModalidade
     * @param tiposSituacao
     * @param triagem
     * @return
     */
    public List<PropostaPrograma> findPropostasByAreaModalidadeSituacao(Long idAreaAvaliacao, Long idModalidade, List<Long> tiposSituacao) {

        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
        boolean whereArea = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
        boolean whereSituacao = (tiposSituacao != null && !tiposSituacao.isEmpty() ? true : false);

        String hql = "SELECT propostaIes.id, "
                + " instituicao.id, "
                + " instituicao.nmPessoa, "
                + " instituicao.sgInstituicaoEnsino, "
                + " proposta.id, "
                + " proposta.ano, "
                + " proposta.numero,  "
                + " pessoa.id, "
                + " pessoa.nmPessoa, "
                + " modalidade.id, "
                + " modalidade.nome, "
                + " prog.id, "
                + " prog.nome, "
                + " proposta.nomePrograma, "
                + " areaAvaliacao.id, "
                + " areaAvaliacao.nome, "
                + " situacao.id,"
                + " tipoSit.id, "
                + " tipoSit.nome "
                + " FROM PropostaInstituicaoEnsino propostaIes "
                + " 	JOIN propostaIes.instituicao instituicao "
                + " 	JOIN propostaIes.proposta proposta "
                + " 	JOIN proposta.pessoa pessoa "
                + " 	JOIN proposta.modalidade modalidade "
                + " 	JOIN proposta.situacao situacao "
                + " 	JOIN situacao.tipo tipoSit "
                + " 	LEFT JOIN proposta.areaAvaliacao areaAvaliacao "
                + " 	LEFT JOIN proposta.programa prog "
                + " WHERE propostaIes.principal = :principal ";

        if (whereModalidade)
            hql += "AND modalidade.id = :idModalidade ";
        if (whereSituacao)
            hql += "AND situacao.tipo.id IN (:idSituacao) ";

        if (whereArea)
            hql += "AND areaAvaliacao.id = :idAreaAvaliacao ";

        hql += "ORDER BY proposta.ano, proposta.numero DESC";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("principal", Boolean.TRUE);

        if (whereModalidade)
            q.setParameter("idModalidade", idModalidade);

        if (whereSituacao)
            q.setParameter("idSituacao", tiposSituacao);

        if (whereArea)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        List<PropostaPrograma> mapaPropostas = new ArrayList<PropostaPrograma>();

        for (Object[] obj : lista) {
            int i = 0;

            PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
            propostaIes.setId((Long) obj[i++]);
            propostaIes.setInstituicao(new InstituicaoEnsino((Long) obj[i++]));
            propostaIes.getInstituicao().setNmPessoa((String) obj[i++]);
            propostaIes.getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);

            PropostaPrograma proposta = new PropostaPrograma();
            proposta.setId((Long) obj[i++]);
            proposta.setAno((Long) obj[i++]);
            proposta.setNumero((Long) obj[i++]);

            proposta.setPessoa(new PessoaFisica());
            proposta.getPessoa().setId((Long) obj[i++]);
            proposta.getPessoa().setNmPessoa((String) obj[i++]);
            proposta.setModalidade(new ProgramaModalidade());
            proposta.getModalidade().setId((Long) obj[i++]);
            proposta.getModalidade().setNome((String) obj[i++]);

            proposta.setPrograma(new Programa());

            Object idPrograma = obj[i++];
            Object nomeProg = obj[i++];

            if (idPrograma != null) {
                proposta.getPrograma().setId((Long) idPrograma);
                proposta.getPrograma().setNome((String) nomeProg);
            }

            Object nomeProgProp = obj[i++];

            if (nomeProgProp != null)
                proposta.setNomePrograma((String) nomeProgProp);

            proposta.setAreaAvaliacao(new AreaAvaliacao());

            Object idAreaAv = obj[i++];
            Object nomeAreaAv = obj[i++];

            if (idAreaAv != null) {
                proposta.getAreaAvaliacao().setId((Long) idAreaAv);
                proposta.getAreaAvaliacao().setNome((String) nomeAreaAv);
            }

            proposta.setSituacao(new PropostaSituacao());
            proposta.getSituacao().setId((Long) obj[i++]);
            proposta.getSituacao().setTipo(new TipoSituacaoProposta());
            proposta.getSituacao().getTipo().setId((Long) obj[i++]);
            proposta.getSituacao().getTipo().setNome((String) obj[i++]);

            proposta.setIntituicaoEnsino(propostaIes);

            if (!mapaPropostas.contains(proposta))
                mapaPropostas.add(proposta);
        }

        return mapaPropostas;
    }

    /**
     * Responsável em recuperar o número de propostas
     *
     * @param numero
     * @param ano
     * @param idIes
     * @param nomePrograma
     * @param nomeCoord
     * @param idSituacao
     * @param idAreaAvaliacao
     * @return
     */
    public Map<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>> quantitativosProposta(Long numero, Long ano, Long idIes, String nomePrograma, String nomeCoord,
                                                                                                             Long idSituacao, Long idAreaAvaliacao) {

        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean whereIes = (idIes != null && idIes > 0 ? true : false);
        boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
        boolean whereNomeCoord = (nomeCoord != null && !nomeCoord.isEmpty() ? true : false);
        boolean whereSituacao = (idSituacao != null && idSituacao > 0 ? true : false);
        boolean whereArea = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);

        String select = "SELECT propostaIes.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, "
                + " coalesce(area.id_area_avaliacao, 0), coalesce(area.nm_area_avaliacao, 'NÃO INFORMADA'), "
                + " situacao.id_prop_tp_situacao , situacao_tp.nm_prop_tp_situacao , COUNT(situacao.id_prop_tp_situacao) as totalTipo "
                + "FROM ppg_pcn.prop_programa_ies propostaIes "
                + " INNER JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa=proposta.id_prop_programa "
                + " LEFT JOIN corporativo.area_avaliacao area ON proposta.id_area_avaliacao=area.id_area_avaliacao "
                + " INNER JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao=situacao.id_prop_situacao "
                + " INNER JOIN ppg_pcn.prop_tp_situacao situacao_tp ON situacao.id_prop_tp_situacao=situacao_tp.id_prop_tp_situacao "
                + " INNER JOIN CORPORATIVO.PESSOA pessoaCoord ON proposta.id_pessoa_fisica_coordenador = pessoaCoord.ID_PESSOA "
                + " INNER JOIN corporativo.instituicao_ensino ies ON propostaIes.id_instituicao_ensino=ies.id_instituicao_ensino "
                + " INNER JOIN corporativo.pessoa pessoaIes ON ies.id_instituicao_ensino=pessoaIes.id_pessoa "
                + " LEFT JOIN ppg_gestao.programa_ppg programa ON  proposta.id_programa = programa.id_programa ";

        String where = " WHERE propostaIes.in_ies_principal = :principal ";

        if (whereNumero)
            where += " AND proposta.nr_solicitacao = :numero ";

        if (whereAno)
            where += " AND proposta.an_solicitacao = :ano ";

        if (whereIes)
            where += " AND ies.id_instituicao_ensino = :ies ";

        if (wherePrograma)
            where += "AND (" +
                    "	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("programa.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    ") ";

        if (whereNomeCoord)
            where += "AND (" +
                    "	" + SQLUtil.gerarLikeSemAcentos("pessoaCoord.nm_pessoa", "'%' || :nomeCoord || '%'") + " " +
                    ") ";

        if (whereSituacao)
            where += "AND situacao_tp.id_prop_tp_situacao = :idSituacao ";

        if (whereArea)
            where += "AND area.id_area_avaliacao = :idAreaAvaliacao ";


        String group = " GROUP BY propostaIes.id_instituicao_ensino, pessoaIes.nm_pessoa, ies.sg_instituicao_ensino, "
                + " area.id_area_avaliacao, area.nm_area_avaliacao, "
                + " situacao.id_prop_tp_situacao , situacao_tp.nm_prop_tp_situacao ";
        String order = " ORDER BY pessoaIes.nm_pessoa, area.nm_area_avaliacao ASC ";

        Query q = getEntityManager().createNativeQuery(select + where + group + order);

        q.setParameter("principal", 1);

        if (whereNumero)
            q.setParameter("numero", numero);

        if (whereAno)
            q.setParameter("ano", ano);

        if (wherePrograma)
            q.setParameter("nomePrograma", nomePrograma.toUpperCase());

        if (whereIes)
            q.setParameter("ies", idIes);

        if (whereNomeCoord)
            q.setParameter("nomeCoord", nomeCoord.toUpperCase());

        if (whereSituacao)
            q.setParameter("idSituacao", idSituacao);

        if (whereArea)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Map<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>> resultado = new LinkedHashMap<InstituicaoEnsino, Map<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>>();

        for (Object[] obj : lista) {

            Long idIES = ((BigDecimal) obj[0]).longValue();
            String nmIes = (String) obj[1];
            String sgIes = (String) obj[2];
            InstituicaoEnsino instituicao = new InstituicaoEnsino();
            instituicao.setId(idIES);
            instituicao.setNmPessoa(nmIes);
            instituicao.setSgInstituicaoEnsino(sgIes);

            Long idArea = ((BigDecimal) obj[3]).longValue();
            String nmArea = (String) obj[4];
            AreaAvaliacao area = new AreaAvaliacao();

            if (idArea != 0)
                area.setId(idArea);
            else
                area.setId(-1);

            area.setNome(nmArea);

            Long idTipo = ((BigDecimal) obj[5]).longValue();
            String tp = (String) obj[6];
            Long countTipo = ((BigDecimal) obj[7]).longValue();

            TipoSituacaoProposta tipo = new TipoSituacaoProposta();
            tipo.setId(idTipo);
            tipo.setNome(tp);

            if (!resultado.containsKey(instituicao))
                resultado.put(instituicao, new LinkedHashMap<AreaAvaliacao, Map<TipoSituacaoProposta, Long>>());

            if (!resultado.get(instituicao).containsKey(area))
                resultado.get(instituicao).put(area, new LinkedHashMap<TipoSituacaoProposta, Long>());

            if (!resultado.get(instituicao).get(area).containsKey(tipo))
                resultado.get(instituicao).get(area).put(tipo, countTipo);

        }

        return resultado;
    }

    /**
     * Método responsável na consulta de todas as propostas
     *
     * @param idsPropostas
     * @return
     */
    public List<PropostaPrograma> findAllPropostaByPropostas(List<Long> idsPropostas) {
        String sql = "SELECT prop.ID_PROP_PROGRAMA, " +
                "			 prop.NR_SOLICITACAO, " +
                "			 prop.AN_SOLICITACAO, " +
                "			 sit.ID_PROP_SITUACAO, " +
                "			 tpSit.ID_PROP_TP_SITUACAO, " +
                "			 tpSit.NM_PROP_TP_SITUACAO " +
                "	  FROM PPG_PCN.PROP_PROGRAMA prop " +
                "		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA AND propIes.IN_IES_PRINCIPAL = :principal " +
                "		JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
                "		JOIN PPG_PCN.PROP_TP_SITUACAO tpSit ON tpSit.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO " +
                "	  WHERE prop.ID_PROP_PROGRAMA IN :listaProposta";

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("principal", Boolean.TRUE);
        q.setParameter("listaProposta", idsPropostas);

        List<Object[]> result = q.getResultList();

        List<PropostaPrograma> resultado = new ArrayList<PropostaPrograma>();

        for (Object[] obj : result) {

            int i = 0;

            PropostaPrograma prop = new PropostaPrograma();
            prop.inicializaDados();

            prop.setId(((BigDecimal) obj[i++]).longValue());
            prop.setNumero(((BigDecimal) obj[i++]).longValue());
            prop.setAno(((BigDecimal) obj[i++]).longValue());
            prop.getSituacao().inicializaDados();
            prop.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
            prop.getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
            prop.getSituacao().getTipo().setNome((String) obj[i++]);

            if (!resultado.contains(prop))
                resultado.add(prop);

        }
        return resultado;
    }

    /**
     * Retorna o id do documento a partir da proposta e do tipo de documento
     *
     * @param idProposta
     * @param tipoDocumento
     * @return
     */
    public long findIdDocumentoAnaliseByProposta(long idProposta) {

        String sql = " SELECT doc.id_documento FROM PPG_PCN.prop_documento propDoc " +
                " JOIN DOC.documento doc ON propdoc.id_documento = doc.id_documento " +
                " WHERE id_prop_programa = :idProposta " +
                " AND doc.id_tipo_documento = :idTipoDocumento " +
                " ORDER BY propdoc.dh_ultima_alteracao desc ";

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idProposta", idProposta);
        q.setParameter("idTipoDocumento", TipoDocumento.ANALISE_TECNICA_CURSOS_NOVOS);

        List<Object> idsResultado = q.getResultList();

        if (ValidatorUtil.isEmpty(idsResultado))
            return 0;

        return ((BigDecimal) idsResultado.get(0)).longValue();
    }

    public Map<PropostaPrograma, Programa> findProgramasCriadosByPropostas(List<Long> idProposta) {

        String sql = "SELECT DISTINCT programa.ID_PROGRAMA, " +
                "			 prop.ID_PROP_PROGRAMA " +
                "	  FROM PPG_GESTAO.PROGRAMA_PPG programa " +
                "		JOIN CURSO.CURSO_PPG curso ON curso.ID_PROGRAMA = programa.ID_PROGRAMA " +
                "		JOIN PPG_PCN.PROP_PROGRAMA prop ON prop.ID_PROP_PROGRAMA = curso.ID_PROP_PROGRAMA " +
                "	  WHERE " + SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", idProposta);

        Query q = getEntityManager().createNativeQuery(sql);

        List<Object[]> lista = q.getResultList();

        Map<PropostaPrograma, Programa> resultado = new HashMap<PropostaPrograma, Programa>();

        for (Object[] obj : lista) {

            int i = 0;

            Programa p = new Programa(((BigDecimal) obj[i++]).longValue());
            PropostaPrograma prop = new PropostaPrograma();
            prop.setId(((BigDecimal) obj[i++]).longValue());

            if (!resultado.containsKey(prop))
                resultado.put(prop, p);

        }

        return resultado;
    }

    public Map<Long, List<PropostaProgramaAdapter>> findPropostasModalidadeByCalendarioEvento(long calendario) {
        String sql = "SELECT prop.ID_PROGRAMA_MODALIDADE, " +
                "			 prop.ID_PROP_PROGRAMA " +
                "	  FROM PPG_PCN.PROP_PROGRAMA prop " +
                "		JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = prop.ID_CALENDARIO_EVENTO" +
                "		JOIN PPG_GESTAO.CALENDARIO_MODALIDADE_PROGRAMA calMod ON calMod.ID_CALENDARIO_EVENTO = cal.ID_CALENDARIO_EVENTO " +
                "	  WHERE cal.ID_CALENDARIO_EVENTO = :calendario ";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("calendario", calendario);

        @SuppressWarnings("unchecked")
        List<Object[]> objetos = q.getResultList();

        Map<Long, List<PropostaProgramaAdapter>> resultado = new HashMap<Long, List<PropostaProgramaAdapter>>();

        for (Object[] obj : objetos) {

            int i = 0;

            Long idModalidade = parseLong(obj[i++]);
            PropostaPrograma p = new PropostaPrograma();
            p.setId(parseLong(obj[i++]));

            if (!resultado.containsKey(idModalidade))
                resultado.put(idModalidade, new ArrayList<PropostaProgramaAdapter>());

            if (!resultado.get(idModalidade).contains(p))
                resultado.get(idModalidade).add(p);

        }

        return resultado;
    }

    public Map<InstituicaoEnsino, List<PropostaPrograma>> findPropostaAnaliseTecnica(Long numero, Long ano, List<InstituicaoEnsino> listaIes, String nomePrograma, Long idModalidade,
                                                                                     Long idCalendario, List<Long> Situacao, Long idAreaAvaliacao, Date periodoInicial, Date periodoFinal, PaginacaoListagem paginacao) {

        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean whereIes = (listaIes != null && !listaIes.isEmpty() ? true : false);
        boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
        boolean whereCalendario = (idCalendario != null && idCalendario > 0 ? true : false);
        boolean whereArea = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
        boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);

        String select = "SELECT prop.ID_PROP_PROGRAMA," +
                "			 prop.NR_SOLICITACAO," +
                "			 prop.AN_SOLICITACAO," +
                "			 ies.ID_INSTITUICAO_ENSINO," +
                "			 ies.SG_INSTITUICAO_ENSINO," +
                "			 pIes.NM_PESSOA AS nmIes," +
                "			 area.ID_AREA_AVALIACAO," +
                "			 area.NM_AREA_AVALIACAO," +
                "			 areaC.ID_AREA_CONHECIMENTO," +
                "			 areaC.NM_AREA_CONHECIMENTO," +
                "			 modalidade.ID_PROGRAMA_MODALIDADE," +
                "			 modalidade.NM_PROGRAMA_MODALIDADE," +
                "			 coord.ID_PESSOA AS idCoord," +
                "			 coord.NM_PESSOA AS nmCoord," +
                "			 COALESCE(prop.NM_PROGRAMA,'') AS nmProposta," +
                "			 COALESCE(programa.ID_PROGRAMA,0) AS idPrograma," +
                "			 COALESCE(programa.NM_PROGRAMA,'') AS nmPrograma," +
                "			 COALESCE(programa.CD_PROGRAMA_PPG,'') AS codPrograma," +
                "			 sitAtual.ID_PROP_SITUACAO," +
                "			 sitAtual.DH_CADASTRO, " +
                "			 tpAtual.ID_PROP_TP_SITUACAO," +
                "			 tpAtual.NM_PROP_TP_SITUACAO ";

        String sql = "FROM PPG_PCN.PROP_PROGRAMA prop " +
                "		JOIN PPG_PCN.PROP_PROGRAMA_IES propIes ON propIes.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                "			AND propIes.IN_IES_PRINCIPAL = :principal " +
                "		JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = propIes.ID_INSTITUICAO_ENSINO " +
                "		JOIN CORPORATIVO.PESSOA pIes ON pIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
                "		JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = prop.ID_AREA_AVALIACAO " +
                "		JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = prop.ID_AREA_CONHECIMENTO " +
                "		JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON modalidade.ID_PROGRAMA_MODALIDADE = prop.ID_PROGRAMA_MODALIDADE " +
                "		JOIN CORPORATIVO.PESSOA coord ON coord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR " +
                "		JOIN PPG_PCN.PROP_SITUACAO sitAtual ON sitAtual.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
                "		JOIN PPG_PCN.PROP_TP_SITUACAO tpAtual ON tpAtual.ID_PROP_TP_SITUACAO = sitAtual.ID_PROP_TP_SITUACAO " +
                "		JOIN PPG_PCN.PROP_SITUACAO sit ON sit.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA " +
                "		JOIN PPG_PCN.PROP_TP_SITUACAO tp ON tp.ID_PROP_TP_SITUACAO = sit.ID_PROP_TP_SITUACAO " +
                "		LEFT JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = prop.ID_PROGRAMA" +
                "	   WHERE " + SQLUtil.gerarStringIn("tp.ID_PROP_TP_SITUACAO", Situacao);

        if (whereNumero)
            sql += " AND prop.NR_SOLICITACAO = :numero ";
        if (whereAno)
            sql += " AND prop.AN_SOLICITACAO = :ano ";
        if (whereIes)
            sql += " AND " + SQLUtil.gerarStringInPersistDB("ies.ID_INSTITUICAO_ENSINO", listaIes);
        if (whereModalidade)
            sql += " AND modalidade.ID_PROGRAMA_MODALIDADE = :modalidade ";
        if (wherePrograma)
            sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("prop.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("programa.NM_PROGRAMA", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("programa.CD_PROGRAMA_PPG", "'%' || :nomePrograma || '%'") + " )";
        if (whereArea)
            sql += " AND area.ID_AREA_AVALIACAO = :area ";
        if (whereCalendario)
            sql += " AND prop.ID_CALENDARIO_EVENTO = :calendario ";
        if (wherePeriodo)
            sql += "AND TRUNC(prop.DH_CADASTRO) BETWEEN :periodoInicial AND :periodoFinal ";
        else if (periodoInicial != null)
            sql += "AND :periodoInicial <= TRUNC(prop.DH_CADASTRO) ";
        else if (periodoFinal != null)
            sql += "AND TRUNC(prop.DH_CADASTRO) <= :periodoFinal ";

        sql += "	   ORDER BY  prop.AN_SOLICITACAO ASC, prop.NR_SOLICITACAO ASC ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        q.setParameter("principal", Boolean.TRUE);

        if (whereNumero)
            q.setParameter("numero", numero);
        if (whereAno)
            q.setParameter("ano", ano);
        if (whereModalidade)
            q.setParameter("modalidade", idModalidade);
        if (wherePrograma)
            q.setParameter("nomePrograma", nomePrograma.toUpperCase());
        if (whereArea)
            q.setParameter("area", idAreaAvaliacao);
        if (whereCalendario)
            q.setParameter("calendario", idCalendario);
        if (wherePeriodo) {
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        } else if (periodoInicial != null)
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
        else if (periodoFinal != null)
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);

        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT prop.ID_PROP_PROGRAMA) " + sql);

            count.setParameter("principal", Boolean.TRUE);

            if (whereNumero)
                count.setParameter("numero", numero);
            if (whereAno)
                count.setParameter("ano", ano);
            if (whereModalidade)
                count.setParameter("modalidade", idModalidade);
            if (wherePrograma)
                count.setParameter("nomePrograma", nomePrograma.toUpperCase());
            if (whereArea)
                count.setParameter("area", idAreaAvaliacao);
            if (whereCalendario)
                count.setParameter("calendario", idCalendario);
            if (wherePeriodo) {
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            } else if (periodoInicial != null)
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            else if (periodoFinal != null)
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);

            paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        Map<InstituicaoEnsino, List<PropostaPrograma>> resultado = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();

        List<Object[]> objetos = q.getResultList();

        for (Object[] obj : objetos) {

            int i = 0;

            PropostaPrograma prop = new PropostaPrograma();
            prop.setId(parseLong(obj[i++]));
            prop.setNumero(parseLong(obj[i++]));
            prop.setAno(parseLong(obj[i++]));

            InstituicaoEnsino ies = new InstituicaoEnsino(parseLong(obj[i++]));
            ies.setSgInstituicaoEnsino(parseString(obj[i++]));
            ies.setNmPessoa(parseString(obj[i++]));

            prop.setIntituicaoEnsino(new PropostaInstituicaoEnsino());
            prop.getIntituicaoEnsino().setInstituicao(ies);
            prop.setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
            prop.getAreaAvaliacao().setNome(parseString(obj[i++]));
            prop.setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
            prop.getAreaConhecimento().setNome(parseString(obj[i++]));
            prop.setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
            prop.getModalidade().setNome(parseString(obj[i++]));
            prop.setPessoa(new PessoaFisica(parseLong(obj[i++])));
            prop.getPessoa().setNmPessoa(parseString(obj[i++]));
            prop.setNomePrograma(parseString(obj[i++]));
            prop.setPrograma(new Programa(parseLong(obj[i++])));
            prop.getPrograma().setNome(parseString(obj[i++]));
            prop.getPrograma().setCodigo(parseString(obj[i++]));
            prop.setSituacao(new PropostaSituacao());
            prop.getSituacao().setId(parseLong(obj[i++]));
            prop.getSituacao().setDataCadastro(parseDate(obj[i++]));
            prop.getSituacao().setTipo(new TipoSituacaoProposta(parseLong(obj[i++]), parseString(obj[i++])));

            if (!resultado.containsKey(ies))
                resultado.put(ies, new ArrayList<PropostaPrograma>());

            if (!resultado.get(ies).contains(prop))
                resultado.get(ies).add(prop);

        }

        return resultado;
    }

    public List<PropostaPrograma> findPropostaDiligenciaTecnicaPrazoExpirado(int diasMaxResposta) {
        String sql = "SELECT prop.ID_PROP_PROGRAMA, " +
                "			 propSit.ID_PROP_SITUACAO, " +
                "			 propTpSit.ID_PROP_TP_SITUACAO, " +
                "			 propTpSit.NM_PROP_TP_SITUACAO, " +
                "			 pessoaCoord.ID_PESSOA, " +
                "			 pessoaCoord.NM_PESSOA " +
                "	  FROM PPG_PCN.PROP_PROGRAMA prop " +
                "		JOIN PPG_PCN.PROP_SITUACAO propSit ON propSit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
                "		JOIN PPG_PCN.PROP_TP_SITUACAO propTpSit ON propTpSit.ID_PROP_TP_SITUACAO = propSit.ID_PROP_TP_SITUACAO" +
                "		JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR" +
                "	  WHERE propSit.ID_PROP_TP_SITUACAO = :emDiligenciaTecnica " +
                "		AND (trunc(:hoje) - trunc(propSit.DH_CADASTRO)) > :numDias";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("emDiligenciaTecnica", TipoSituacaoProposta.EM_DILIGENCIA_TECNICA);
        q.setParameter("hoje", new Date(), TemporalType.DATE);
        q.setParameter("numDias", diasMaxResposta);

        List<Object[]> objetos = q.getResultList();
        List<PropostaPrograma> resultados = new ArrayList<PropostaPrograma>();

        for (Object[] obj : objetos) {

            int i = 0;

            PropostaPrograma proposta = new PropostaPrograma();
            proposta.setId(parseLong(obj[i++]));
            proposta.setSituacao(new PropostaSituacao());
            proposta.getSituacao().setId(parseLong(obj[i++]));
            proposta.getSituacao().setTipo(new TipoSituacaoProposta(parseLong(obj[i++])));
            proposta.getSituacao().getTipo().setNome(parseString(obj[i++]));
            proposta.setPessoa(new PessoaFisica(parseLong(obj[i++])));
            proposta.getPessoa().setNmPessoa(parseString(obj[i++]));

            if (!resultados.contains(proposta))
                resultados.add(proposta);

        }

        return resultados;
    }

    public List<PropostaPrograma> findPropostaPrazoExpirado(int diasMaxResposta) {
        String sql = "SELECT prop.ID_PROP_PROGRAMA, " +
                "			 propSit.ID_PROP_SITUACAO, " +
                "			 propTpSit.ID_PROP_TP_SITUACAO, " +
                "			 propTpSit.NM_PROP_TP_SITUACAO, " +
                "			 pessoaCoord.ID_PESSOA, " +
                "			 pessoaCoord.NM_PESSOA " +
                "	  FROM PPG_PCN.PROP_PROGRAMA prop " +
                "		JOIN PPG_PCN.PROP_SITUACAO propSit ON propSit.ID_PROP_SITUACAO = prop.ID_PROP_SITUACAO " +
                "		JOIN PPG_PCN.PROP_TP_SITUACAO propTpSit ON propTpSit.ID_PROP_TP_SITUACAO = propSit.ID_PROP_TP_SITUACAO" +
                "		JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = prop.ID_PESSOA_FISICA_COORDENADOR" +
                "	  WHERE propSit.ID_PROP_TP_SITUACAO = :diligencia " +
                "		AND (trunc(:hoje) - trunc(propSit.DH_CADASTRO)) > :numDias";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("diligencia", TipoSituacaoProposta.EM_DILIGENCIA);
        q.setParameter("hoje", new Date(), TemporalType.DATE);
        q.setParameter("numDias", diasMaxResposta);

        List<Object[]> objetos = q.getResultList();
        List<PropostaPrograma> resultados = new ArrayList<PropostaPrograma>();

        for (Object[] obj : objetos) {

            int i = 0;

            PropostaPrograma proposta = new PropostaPrograma();
            proposta.setId(parseLong(obj[i++]));
            proposta.setSituacao(new PropostaSituacao());
            proposta.getSituacao().setId(parseLong(obj[i++]));
            proposta.getSituacao().setTipo(new TipoSituacaoProposta(parseLong(obj[i++])));
            proposta.getSituacao().getTipo().setNome(parseString(obj[i++]));
            proposta.setPessoa(new PessoaFisica(parseLong(obj[i++])));
            proposta.getPessoa().setNmPessoa(parseString(obj[i++]));
            if (!resultados.contains(proposta))
                resultados.add(proposta);

        }

        return resultados;
    }

    /**
     * Esse método realiza a consulta de Cursos presentes em uma Proposta, buscando pelos ids da Proposta
     *
     * @param idsProposta
     * @return
     */
    public Map<PropostaPrograma, List<Curso>> findCursoByProposta(List<Long> idsProposta) {

        String sql = " SELECT prop.ID_PROP_PROGRAMA, " +
                " curso.ID_CURSO,  " +
                " grau.ID_grau_academico,  " +
                " grau.NM_grau_academico  " +
                " FROM PPG_PCN.PROP_PROGRAMA prop  " +
                " JOIN CURSO.CURSO_PPG curso ON curso.ID_PROP_PROGRAMA = prop.ID_PROP_PROGRAMA  " +
                " JOIN CORPORATIVO.grau_academico grau ON grau.ID_grau_academico = curso.ID_grau_academico  " +
                " WHERE " + SQLUtil.gerarStringIn("prop.ID_PROP_PROGRAMA", idsProposta);

        Query q = getEntityManager().createNativeQuery(sql);

        @SuppressWarnings("unchecked")
        List<Object[]> result = q.getResultList();
        Map<PropostaPrograma, List<Curso>> resultado = new HashMap<PropostaPrograma, List<Curso>>();

        for (Object[] obj : result) {

            int i = 0;

            PropostaPrograma prop = new PropostaPrograma();
            prop.setId(parseLong(obj[i++]));

            Curso curso = new Curso();
            curso.setId(parseLong(obj[i++]));
            curso.setGrauAcademico(new GrauAcademico());
            curso.getGrauAcademico().setId(parseLong(obj[i++]));
            curso.getGrauAcademico().setNome(parseString(obj[i++]));

            if (!resultado.containsKey(prop.getId()))
                resultado.put(prop, new ArrayList<Curso>());

            resultado.get(prop).add(curso);
        }

        return resultado;
    }

    /**
     * Método responsável por buscar quantas propostas de Cursos Novos um Coordenador possui de acordo com o calendário de submissão
     *
     * @param idPessoaFisica
     * @param idCalendario
     * @return Quantidade de Propostas Associadas ao Coordenador e ao Calendário
     */
    public long findQuantidadePropostasByPessoa(long idPessoaFisica, long idCalendario) {
        String sql = " SELECT COUNT(proposta.ID_PROP_PROGRAMA) " +
                " FROM PPG_PCN.PROP_PROGRAMA proposta " +
                " JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = proposta.ID_CALENDARIO_EVENTO " +
                " JOIN CORPORATIVO.PESSOA_FISICA pessoaF ON pessoaF.ID_PESSOA_FISICA = proposta.ID_PESSOA_FISICA_COORDENADOR " +
                " WHERE pessoaF.ID_PESSOA_FISICA = :idPessoaFisica " +
                " AND calendario.ID_CALENDARIO_EVENTO = :idCalendario " +
                " ORDER BY proposta.ID_PROP_PROGRAMA ";

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idPessoaFisica", idPessoaFisica);
        q.setParameter("idCalendario", idCalendario);

        long quantidadePropostas = parseLong(q.getSingleResult());

        return quantidadePropostas;
    }

    /**
     * Consulta geral resumida para recuperar proposta de curso novo
     *
     * @param numero
     * @param ano
     * @param listaIes
     * @param nomePrograma
     * @param idModalidade
     * @param idCalendario
     * @param Situacao
     * @param idAreaAvaliacao
     * @param paginacao
     * @return
     */
    public List<PropostaPrograma> findGeral(Long numero, Long ano, List<Long> listaIes, String nomePrograma, Long idModalidade,
                                            Long idCalendario, List<Long> Situacao, List<Long> idAreaAvaliacao, PaginacaoListagem paginacao) {

        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);

        String select = "SELECT propostaIes.id_prop_programa_ies, " +
                "		instituicao.id_instituicao_ensino, " +
                "		pessoaIes.nm_pessoa AS nmPessoaIes, " +
                "		instituicao.sg_instituicao_ensino, " +
                "		proposta.id_prop_programa, " +
                "		proposta.an_solicitacao, " +
                "		proposta.nr_solicitacao,    " +
                "		pessoa.id_pessoa,  " +
                "		pessoa.nm_pessoa,  " +
                "		modalidade.id_programa_modalidade, " +
                "		modalidade.nm_programa_modalidade,  " +
                "		prog.id_programa, " +
                "		prog.nm_programa AS nomePrograma," +
                "		prog.CD_PROGRAMA_PPG," +
                "		proposta.nm_programa, " +
                "		areaAvaliacao.id_area_avaliacao, " +
                "		areaAvaliacao.nm_area_avaliacao, " +
                "		situacao.id_prop_situacao," +
                "		tipoSit.id_prop_tp_situacao,  " +
                "		tipoSit.nm_prop_tp_situacao";

        String sql = "	FROM ppg_pcn.prop_programa_ies propostaIes " +
                "		JOIN corporativo.instituicao_ensino instituicao ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino " +
                "		JOIN corporativo.pessoa pessoaIes ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa " +
                "		JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa = proposta.id_prop_programa " +
                "		JOIN corporativo.pessoa pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa " +
                "		JOIN ppg_gestao.programa_modalidade modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade " +
                "		JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao " +
                "		JOIN ppg_pcn.prop_tp_situacao tipoSit ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao  " +
                "		LEFT JOIN corporativo.area_avaliacao areaAvaliacao ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao " +
                "		LEFT JOIN ppg_gestao.programa_ppg prog ON proposta.id_programa = prog.id_programa " +
                "	WHERE propostaIes.in_ies_principal = :principal ";

        if (whereNumero)
            sql += "AND proposta.nr_solicitacao = :numero ";

        if (whereAno)
            sql += "AND proposta.an_solicitacao = :ano ";

        if (ValidatorUtil.isNotEmpty(listaIes))
            sql += "AND " + SQLUtil.gerarStringIn("instituicao.id_instituicao_ensino", listaIes);

        if (wherePrograma)
            sql += "AND (" +
                    "	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    ") ";

        if (whereModalidade)
            sql += "AND modalidade.id_programa_modalidade = :idModalidade ";

        if (ValidatorUtil.isNotEmpty(idCalendario))
            sql += "AND " + SQLUtil.gerarStringIn("proposta.id_calendario_evento", idCalendario);

        if (ValidatorUtil.isNotEmpty(Situacao))
            sql += "AND " + SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", Situacao);

        if (ValidatorUtil.isNotEmpty(idAreaAvaliacao))
            sql += "AND " + SQLUtil.gerarStringIn("areaAvaliacao.id_area_avaliacao", idAreaAvaliacao);

        sql += "ORDER BY proposta.an_solicitacao, proposta.nr_solicitacao DESC, pessoaIes.nm_pessoa ASC";

        Query q = getEntityManager().createNativeQuery(select + sql);

        //22/10/21 - alterado novo parametro statusJuridico
        setParametrosQueryFindGeral(numero, ano, nomePrograma, idModalidade, null, null, null, null,
                false, false, false, 0, 0, 0, "", whereNumero,
                whereAno, wherePrograma, whereModalidade, false, false, false, false, false, q);


        if (paginacao != null) {
            Query
                    count = getEntityManager().createNativeQuery("SELECT COUNT(proposta.id_prop_programa) " + sql);

            //22/10/21 - alterado novo parametro statusJuridico
            setParametrosQueryFindGeral(numero, ano, nomePrograma, idModalidade, null, null, null, null,
                    false, false, false, 0, 0, 0, "", whereNumero, whereAno, wherePrograma, whereModalidade, false, false, false, false, false, count);

            paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        List<PropostaPrograma> listaPropostas = new ArrayList<PropostaPrograma>();

        for (Object[] obj : lista) {
            int i = 0;

            PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
            propostaIes.setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.setInstituicao(new InstituicaoEnsino(((BigDecimal) obj[i++]).longValue()));
            propostaIes.getInstituicao().setNmPessoa((String) obj[i++]);
            propostaIes.getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);

            PropostaPrograma proposta = new PropostaPrograma();
            proposta.setId(((BigDecimal) obj[i++]).longValue());
            proposta.setAno(((BigDecimal) obj[i++]).longValue());
            proposta.setNumero(((BigDecimal) obj[i++]).longValue());

            proposta.setPessoa(new PessoaFisica());
            proposta.getPessoa().setId(((BigDecimal) obj[i++]).longValue());
            proposta.getPessoa().setNmPessoa((String) obj[i++]);
            proposta.setModalidade(new ProgramaModalidade());
            proposta.getModalidade().setId(((BigDecimal) obj[i++]).longValue());
            proposta.getModalidade().setNome((String) obj[i++]);

            proposta.setPrograma(new Programa());

            Object idPrograma = obj[i++];
            Object nomeProg = obj[i++];
            Object cdProg = obj[i++];

            if (idPrograma != null) {
                proposta.getPrograma().setId(((BigDecimal) idPrograma).longValue());
                proposta.getPrograma().setNome((String) nomeProg);
                proposta.getPrograma().setCodigo(parseString(cdProg));
            }

            Object nomeProgProp = obj[i++];

            if (nomeProgProp != null)
                proposta.setNomePrograma((String) nomeProgProp);

            proposta.setAreaAvaliacao(new AreaAvaliacao());

            Object idAreaAv = obj[i++];
            Object nomeAreaAv = obj[i++];

            if (idAreaAv != null) {
                proposta.getAreaAvaliacao().setId(((BigDecimal) idAreaAv).longValue());
                proposta.getAreaAvaliacao().setNome((String) nomeAreaAv);
            }

            proposta.setSituacao(new PropostaSituacao());
            proposta.getSituacao().setId(((BigDecimal) obj[i++]).longValue());
            proposta.getSituacao().setTipo(new TipoSituacaoProposta());
            proposta.getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
            proposta.getSituacao().getTipo().setNome((String) obj[i++]);

            proposta.setIntituicaoEnsino(propostaIes);

            listaPropostas.add(proposta);

        }

        return listaPropostas;
    }

    public boolean existePropostaProgramaEmTramitacaoByPrograma(long idPrograma) {
        String sql = " SELECT COUNT(*) " +
                " FROM PPG_PCN.PROP_PROGRAMA proposta " +
                "	JOIN PPG_PCN.PROP_SITUACAO situacao ON situacao.ID_PROP_SITUACAO = proposta.ID_PROP_SITUACAO " +
                " WHERE proposta.ID_PROGRAMA = :idPrograma " +
                "	AND " + SQLUtil.gerarStringNotIn("situacao.ID_PROP_TP_SITUACAO", TipoSituacaoProposta.EM_PREENCHIMENTO,
                TipoSituacaoProposta.PROPOSTA_CANCELADA, TipoSituacaoProposta.RECUSADA_CAPES,
                TipoSituacaoProposta.RECUSADA_PRO_REITORIA, TipoSituacaoProposta.RETORNADA_PRO_REITORIA,
                TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProposta.PROPOSTA_RECOMENDADA,
                TipoSituacaoProposta.PROPOSTA_NAO_RECOMENDADA);

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);

        return parseLong(q.getSingleResult()) > 0;

    }

    public Municipio findMunicipioOfertadoByProposta(long idProposta) {

        String sql = " SELECT municipio.ID_MUNICIPIO, municipio.NM_MUNICIPIO, municipio.ID_UF" +
                " FROM PPG_PCN.PROP_PROGRAMA prop " +
                " JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = prop.ID_MUNICIPIO_OFERTADO " +
                " WHERE prop.ID_PROP_PROGRAMA = :idProposta ";

        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idProposta", idProposta);

        List<Object[]> lista = q.getResultList();
        Municipio municipio = new Municipio();
        municipio.setUf(new Uf());

        for (Object[] obj : lista) {
            int i = 0;

            municipio.setId(parseLong(obj[i++]));
            municipio.setNmMunicipio(parseString(obj[i++]));
            municipio.getUf().setId(parseLong(obj[i++]));

            break;
        }

        return municipio;
    }

    public List<PropostaPrograma> findPropostasByPropostasIds(List<Long> idsPropostas) {

        String hql = "SELECT prop " +
                " FROM PropostaPrograma prop " +
                " WHERE " + SQLUtil.gerarStringIn("prop.id", idsPropostas);

        Query q = getEntityManager().createQuery(hql);

        @SuppressWarnings("unchecked")
        List<PropostaPrograma> propostas = q.getResultList();

        return propostas;
    }

    @Override
    public Long existePropostaCursoByIes(List<Long> ids) {
        String sql = "SELECT count(1)  " +
                " FROM ppg_pcn.prop_programa_ies propostaies  " +
                " JOIN corporativo.instituicao_ensino    instituicao ON propostaies.id_instituicao_ensino = instituicao.id_instituicao_ensino  " +
                " JOIN corporativo.pessoa                pessoaies ON instituicao.id_instituicao_ensino = pessoaies.id_pessoa  " +
                " JOIN ppg_pcn.prop_programa             proposta ON propostaies.id_prop_programa = proposta.id_prop_programa  " +
                " JOIN corporativo.pessoa                pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa  " +
                " JOIN ppg_gestao.programa_modalidade    modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade  " +
                " JOIN ppg_pcn.prop_situacao             situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao  " +
                " JOIN ppg_pcn.prop_tp_situacao          tiposit ON situacao.id_prop_tp_situacao = tiposit.id_prop_tp_situacao  " +
                " WHERE propostaies.in_ies_principal = :principal  " +
                " AND " + SQLUtil.gerarStringIn("instituicao.id_instituicao_ensino", ids) +
                " AND tiposit.id_prop_tp_situacao <> " + TipoSituacaoProposta.EM_PREENCHIMENTO;

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("principal", Boolean.TRUE);

        return parseLong(q.getResultList().get(0));
    }

    public Map<InstituicaoEnsino, List<PropostaPrograma>> findGeralDiligencia(Long numero, Long ano, Long numeroDil, Long anoDiligencia, Long idTipoDiligencia, Long idSubtipoDiligencia,
                                                                              String idColegio, List<Long> listaIes, String nomePrograma, Long idModalidade, String idNomeCurso,
                                                                              String idNivel, Long idModalidadeEnsino, Long idEtapaAvaliacao, List<Long> idCalendario, List<Long> Situacao, List<Long> idAreaAvaliacao, long idAreaAvaliacaoSubmissao,
                                                                              Date periodoInicial, Date periodoFinal, long idTipoEtapa, long tipoAcesso, PaginacaoListagem paginacao) {
        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean whereNumeroDiligencia = (numeroDil != null && numeroDil > 0 ? true : false);
        boolean whereAnoDiligencia = (anoDiligencia != null && anoDiligencia > 0 ? true : false);
        boolean whereNivel = (idNivel != null && idNivel.isEmpty() ? true : false);
        boolean whereNomeCurso = (idNomeCurso != null && idNomeCurso.isEmpty() ? true : false);
        boolean wherePrograma = (nomePrograma != null && !nomePrograma.isEmpty() ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
        boolean whereTipoDiligencia = (idTipoDiligencia != null && idTipoDiligencia > 0 ? true : false);
        boolean whereSubtipoDiligencia = (idSubtipoDiligencia != null && idSubtipoDiligencia > 0 ? true : false);
        boolean whereColegio = ValidatorUtil.isNotEmpty(idColegio);
        boolean whereModalidadeEnsino = idModalidadeEnsino != null && idModalidadeEnsino > 0;
        boolean whereEtapa = (idEtapaAvaliacao != null && idEtapaAvaliacao > 0 ? true : false);
        boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
        boolean whereAreaSubmissao = ValidatorUtil.isNotEmpty(idAreaAvaliacaoSubmissao);


        String select = "SELECT DISTINCT propostaIes.id_prop_programa_ies, " +
                "   instituicao.id_instituicao_ensino ,   " +
                "   pessoaIes.nm_pessoa AS nmPessoaIes, " +
                "   instituicao.sg_instituicao_ensino,  " +
                "   proposta.id_prop_programa,  " +
                "   proposta.an_solicitacao,    " +
                "   proposta.nr_solicitacao,    " +
                "(SELECT DISTINCT siTSubDil.DH_CADASTRO" +
                " FROM PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA siTSubDil" +
                " WHERE siTSubDil.ID_SUB_DILIGENCIA = subDiligencia.ID_SUB_DILIGENCIA" +
                " AND siTSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA IN (1,8)" +
                " AND sitSubDil.DH_CADASTRO = ( SELECT MAX(sitSubDil.DH_CADASTRO)" +
                " FROM PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil" +
                " WHERE sitSubDil.ID_SUB_DILIGENCIA = subDiligencia.ID_SUB_DILIGENCIA" +
                " AND siTSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA IN (1,8) )" +
                ") AS DATA_HOMOLOGACAO_DAV, " +
                "        dil.DH_CADASTRO, " +
                "        c.NM_COLEGIO, " +
                "        nivel.NM_GRAU_ACADEMICO, " +
                "        CASE dil.ST_DILIGENCIA WHEN 1 THEN 'EM PROCESSO DE DILIGÊNCIA' " +
                "                       WHEN 2 THEN 'DILIGÊNCIA RESPONDIDA - HOMOLOGADA' " +
                "               WHEN 3 THEN 'DILIGÊNCIA RESPONDIDA - RECUSADA' " +
                "        END AS SITUACAO_DILIGENCIA," +
                "        COALESCE(proposta.nm_programa, prog.nm_programa ||' ('||prog.CD_PROGRAMA_PPG||')') AS nomePrograma, " +
                "        etapa.NM_TP_ETAPA,  " +
                "        dil.AN_DILIGENCIA AS anoDiligencia, " +
                "        dil.NR_DILIGENCIA, " +
                "        tpSubDil.NM_TP_SUB_DILIGENCIA, " +
                "        pessoa.id_pessoa AS ID_PESSOA_COORD," +
                "        pessoa.nm_pessoa AS NM_COORD,   " +
                 "        modalidade.id_programa_modalidade, " +
                "        modalidade.nm_programa_modalidade,   " +
                "        prog.id_programa," +
                "        prog.CD_PROGRAMA_SNPG, " +
                "        conceito.DS_CONCEITO,  " +
                "        areaAvaliacao.id_area_avaliacao, " +
                "        areaAvaliacao.nm_area_avaliacao, " +
                "        areaAvaliacaoSub.id_area_avaliacao AS ID_AREA_SUBMISSAO, " +
                "        areaAvaliacaoSub.nm_area_avaliacao AS NM_AREA_SUBMISSAO, " +
               "        situacao.id_prop_situacao, " +
                "        tipoSit.id_prop_tp_situacao,   " +
                "        tipoSit.nm_prop_tp_situacao , " +
                "        proposta.id_calendario_evento , " +
                "        instituicao.CS_STATUS_JURIDICO, " +
                "        propostaCr.NM_PROP_CURSO, " +
                "        me.NM_MODALIDADE_ENSINO, " +
                "        tpSitSubDil.NM_TP_SITUACAO_SUB_DILIGENCIA, " +
                "   proReitor.nomeProReitor,    " +
                "   telCoord.telefoneCoord, " +
                "   COALESCE(proReitor.DS_CORREIO_ELETRONICO,'-') AS EMAIL_PRO_REITOR,  " +
                "   telProReitor.telefoneProReitor, " +
                "   COALESCE(emailContatoCoord.DS_CORREIO_ELETRONICO, emailComercialCoord.DS_CORREIO_ELETRONICO, '-') AS EMAIL_COORD,   " +
                "   mun.NM_MUNICIPIO,   " +
                "   uf.SG_UF,   " +
                "   r.NM_REGIAO ," +
                " CASE WHEN proposta.ID_PROGRAMA IS NULL THEN 'SIM' ELSE 'NÃO' END proposta_em_ppg_existente";


        String sqlFrom = "  FROM PPG_AVALIACAO.DILIGENCIA dil " +
                "  JOIN PPG_AVALIACAO.DILIGENCIA_PROPOSTA dilProp ON dilProp.ID_DILIGENCIA = dil.ID_DILIGENCIA  " +
                "  JOIN ppg_pcn.prop_programa_ies propostaIes ON propostaIes.ID_PROP_PROGRAMA = dilProp.ID_PROP_PROGRAMA    " +
                "  JOIN corporativo.instituicao_ensino instituicao ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino     " +
                "  LEFT JOIN ( SELECT ID_PESSOA_PRO_REITOR, " +
                "                    telefoneProReitor, " +
                "    ROW_NUMBER() OVER (PARTITION BY ID_PESSOA_PRO_REITOR ORDER BY DH_ULTIMA_ALTERACAO DESC) AS rnum    " +
                "   FROM ( SELECT foneContatoProReitor.ID_PESSOA AS ID_PESSOA_PRO_REITOR,   " +
                "                 CASE WHEN foneContatoProReitor.CD_AREA IS NOT NULL AND foneContatoProReitor.NR_TELEFONE IS NOT NULL   " +
                "   THEN '('||TO_CHAR(TRIM(foneContatoProReitor.CD_AREA))||') '|| TO_CHAR(TRIM(foneContatoProReitor.NR_TELEFONE))   " +
                "      WHEN foneContatoProReitor.CD_AREA IS NULL AND foneContatoProReitor.NR_TELEFONE IS NOT NULL   " +
                "       THEN TO_CHAR(TRIM(foneContatoProReitor.NR_TELEFONE))    " +
                "       ELSE '-'    " +
                "                 END AS telefoneProReitor, " +
                "     foneContatoProReitor.DH_ULTIMA_ALTERACAO  " +
                "    FROM CORPORATIVO.TELEFONE foneContatoProReitor " +
                "        JOIN ppg_pcn.prop_programa_ies propostaIes ON propostaIes.id_instituicao_ensino = foneContatoProReitor.ID_PESSOA   " +
                "   WHERE foneContatoProReitor.ID_FINALIDADE_ENDERECO = 5   " +
                "             ) subquery    " +
                "        ORDER BY ID_PESSOA_PRO_REITOR, DH_ULTIMA_ALTERACAO DESC    " +
                "      ) telProReitor ON telProReitor.ID_PESSOA_PRO_REITOR = instituicao.id_instituicao_ensino AND telProReitor.rnum = 1    " +
                "  LEFT JOIN ( SELECT DISTINCT relPessoa.id_relacionamento AS relPessoa, " +
                "                     papelIes.id_pessoa AS id_pessoa_ies,  " +
                "                    pessoa.id_pessoa AS idPessoa,  " +
                "                    pessoa.nm_pessoa AS nomeProreitor, " +
                "                    pessoa.ds_identificador_registrado,    " +
                "                    email.ID_CORREIO_ELETRONICO,   " +
                "                    email.DS_CORREIO_ELETRONICO    " +
                "                FROM corporativo.relacionamento_pessoa relPessoa   " +
                "                JOIN corporativo.papel_pessoa papelPessoa ON relPessoa.id_sub_papel = papelPessoa.id_papel_pessoa  " +
                "                JOIN corporativo.pessoa pessoa ON papelPessoa.id_pessoa = pessoa.id_pessoa " +
                "                JOIN corporativo.papel_pessoa papelIes ON relPessoa.id_super_papel = papelIes.id_papel_pessoa  " +
                "                JOIN corporativo.relacionamento_ocorrencia relOcorrencia ON relPessoa.id_relacionamento = relOcorrencia.id_relacionamento                      " +
                "   JOIN ppg_pcn.prop_programa_ies propostaIes ON propostaIes.id_instituicao_ensino = papelIes.id_pessoa    " +
                "                LEFT JOIN CORPORATIVO.correio_eletronico email ON (pessoa.id_pessoa = email.id_pessoa  " +
                "                       AND email.id_finalidade_endereco = 5 AND email.in_principal_finalidade = 'S' )  " +
                "               WHERE (relOcorrencia.dt_fim_relacionamento IS NULL OR relOcorrencia.DT_FIM_RELACIONAMENTO > SYSDATE)    " +
                "                 AND papelPessoa.id_tipo_papel = 45    " +
                "        ) proReitor ON proReitor.id_pessoa_ies = instituicao.id_instituicao_ensino " +
                "        JOIN corporativo.pessoa pessoaIes ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa   " +
                "    JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa = proposta.id_prop_programa    " +
                "    LEFT JOIN ( SELECT ID_PESSOA_COORDENADOR,  " +
                "           telefoneCoord,  " +
                "   ROW_NUMBER() OVER (PARTITION BY ID_PESSOA_COORDENADOR ORDER BY DH_ULTIMA_ALTERACAO DESC) AS rnum    " +
                "      FROM ( SELECT foneContatoCoord.ID_PESSOA AS ID_PESSOA_COORDENADOR,   " +
                "            CASE WHEN foneContatoCoord.CD_AREA IS NOT NULL AND foneContatoCoord.NR_TELEFONE IS NOT NULL    " +
                "             THEN '('||TO_CHAR(TRIM(foneContatoCoord.CD_AREA))||') '|| TO_CHAR(TRIM(foneContatoCoord.NR_TELEFONE)) " +
                "         WHEN foneContatoCoord.CD_AREA IS NULL AND foneContatoCoord.NR_TELEFONE IS NOT NULL    " +
                "             THEN TO_CHAR(TRIM(foneContatoCoord.NR_TELEFONE))  " +
                "            ELSE '-'   " +
                "            END AS telefoneCoord,  " +
                "    foneContatoCoord.DH_ULTIMA_ALTERACAO   " +
                "       FROM CORPORATIVO.TELEFONE foneContatoCoord  " +
                "                   JOIN PPG_PCN.PROP_PROGRAMA proposta ON proposta.ID_PESSOA_FISICA_COORDENADOR = foneContatoCoord.ID_PESSOA   " +
                "          WHERE foneContatoCoord.ID_FINALIDADE_ENDERECO = 5    " +
                "             ) subquery    " +
                "   ORDER BY ID_PESSOA_COORDENADOR, DH_ULTIMA_ALTERACAO DESC    " +
                "               ) telCoord ON telCoord.ID_PESSOA_COORDENADOR = proposta.ID_PESSOA_FISICA_COORDENADOR AND telCoord.rnum = 1  " +
                "  JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO ir ON ir.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR AND ir.ID_TIPO_IDENTIFICADOR = 1    " +
                "  LEFT JOIN CORPORATIVO.MUNICIPIO mun ON mun.ID_MUNICIPIO = proposta.ID_MUNICIPIO_OFERTADO " +
                "  LEFT JOIN CORPORATIVO.UF uf ON uf.ID_UF = mun.ID_UF  " +
                "  LEFT JOIN CORPORATIVO.REGIAO r ON r.ID_REGIAO = uf.ID_REGIAO " +
                "  LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO emailContatoCoord ON emailContatoCoord.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR AND emailContatoCoord.ID_FINALIDADE_ENDERECO = 5   " +
                "   AND emailContatoCoord.IN_PRINCIPAL_FINALIDADE = 'S' " +
                "  LEFT JOIN CORPORATIVO.CORREIO_ELETRONICO emailComercialCoord ON emailComercialCoord.ID_PESSOA = proposta.ID_PESSOA_FISICA_COORDENADOR AND emailComercialCoord.ID_FINALIDADE_ENDERECO = 1 " +
                "        AND emailComercialCoord.IN_PRINCIPAL_FINALIDADE = 'S'  " +
                "  JOIN ppg_pcn.PROP_CURSO propostaCr ON propostaCr.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA    " +
                "  JOIN CORPORATIVO.GRAU_ACADEMICO nivel ON nivel.ID_GRAU_ACADEMICO = propostaCr.ID_GRAU_ACADEMICO  " +
                "  JOIN PPG_GESTAO.PROGRAMA_MODALIDADE pm ON pm.ID_PROGRAMA_MODALIDADE = proposta.ID_PROGRAMA_MODALIDADE    " +
                "  JOIN CORPORATIVO.MODALIDADE_ENSINO me ON me.ID_MODALIDADE_ENSINO = proposta.ID_MODALIDADE_ENSINO " +
                "  JOIN PPG_AVALIACAO.TP_ETAPA etapa ON etapa.ID_TP_ETAPA = dil.ID_TP_ETAPA " +
                "  JOIN PPG_AVALIACAO.SUBTP_ETAPA subetapa ON subetapa.ID_SUBTP_ETAPA = dil.ID_SUBTP_ETAPA  " +
                "  JOIN PPG_AVALIACAO.SUB_DILIGENCIA subDiligencia ON subDiligencia.ID_DILIGENCIA = dil.ID_DILIGENCIA   " +
                "  LEFT JOIN PPG_AVALIACAO.DILIGENCIA_DOCUMENTO dilDocSubDil ON dilDocSubDil.ID_SUB_DILIGENCIA = subDiligencia.ID_SUB_DILIGENCIA    " +
                "  LEFT JOIN DOC.DOCUMENTO docSubDil ON docSubDil.ID_DOCUMENTO = dilDocSubDil.ID_DOCUMENTO  " +
                "  JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA tpSubDil ON tpSubDil.ID_TP_SUB_DILIGENCIA = subDiligencia.ID_TP_SUB_DILIGENCIA  " +
                "  JOIN PPG_AVALIACAO.SITUACAO_SUB_DILIGENCIA sitSubDil ON sitSubDil.ID_SITUACAO_SUB_DILIGENCIA = subDiligencia.ID_SITUACAO_SUB_DILIGENCIA  " +
                "  JOIN PPG_AVALIACAO.TP_SITUACAO_SUB_DILIGENCIA tpSitSubDil ON tpSitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA = sitSubDil.ID_TP_SITUACAO_SUB_DILIGENCIA     " +
                "  JOIN corporativo.pessoa pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa   " +
                "  JOIN ppg_gestao.programa_modalidade modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade    " +
                "  JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao " +
                "  JOIN ppg_pcn.prop_tp_situacao tipoSit ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao      " +
                "  LEFT JOIN corporativo.area_avaliacao areaAvaliacao ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao   " +
                "  LEFT JOIN corporativo.area_avaliacao areaAvaliacaoSub ON proposta.id_area_avaliacao_submissao = areaAvaliacaoSub.id_area_avaliacao   " +
                "  LEFT JOIN CORPORATIVO.COLEGIO_AREA_AVALIACAO cav ON cav.id_area_avaliacao = areaAvaliacao.id_area_avaliacao      " +
                "  LEFT JOIN CORPORATIVO.COLEGIO c ON c.id_colegio = cav.id_colegio     " +
                "  LEFT JOIN ppg_gestao.programa_ppg prog ON proposta.id_programa = prog.id_programa    " +
                "  LEFT JOIN PPG_PCN.STATUS_ADMISSIBILIDADE status ON status.ID_PROP_PROGRAMA = proposta.ID_PROP_PROGRAMA   " +
                "  LEFT JOIN PPG_GESTAO.V_PROGRAMA_PPG_CONCEITO_ATUAL conceito ON conceito.ID_PROGRAMA = prog.id_programa";

        String sqlEtapa = " JOIN (	" +
                "	SELECT DISTINCT etapa.id_etapa_avaliacao, etapa.nm_etapa_avaliacao , entidade.id_prop_programa, contexto.id_contexto_avaliacao " +
                "	FROM ppg_avaliacao.contexto_avaliacao contexto " +
                "		JOIN ppg_avaliacao.entidade_avaliativa_proposta entidade ON entidade.id_contexto_avaliacao = contexto.id_contexto_avaliacao " +
                "		JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = contexto.id_etapa_avaliacao " +
                "		JOIN ( " +
                "				SELECT MAX(situacao.dh_cadastro) AS max_data_situacao, " +
                "					   situacao.id_prop_tp_situacaO, " +
                "					   situacao.id_prop_programa " +
                "				FROM ppg_pcn.prop_situacao situacao " +
                "				GROUP BY situacao.id_prop_tp_situacao, situacao.id_prop_programa " +
                "			) situacao ON situacao.id_prop_programa = entidade.id_prop_programa " +
                "		WHERE situacao.max_data_situacao BETWEEN contexto.dh_inicio_contexto AND contexto.dh_fim_contexto " +
                " ) etapa ON etapa.id_prop_programa = proposta.id_prop_programa";

        String sqlWhere = " WHERE propostaIes.in_ies_principal = :principal ";

        if (whereNumero)
            sqlWhere += "AND proposta.nr_solicitacao = :numero ";

        if (whereAno)
            sqlWhere += "AND proposta.an_solicitacao = :ano ";

        if (ValidatorUtil.isNotEmpty(listaIes))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("instituicao.id_instituicao_ensino", listaIes);

        if (wherePrograma)
            sqlWhere += "AND (" +
                    "	" + SQLUtil.gerarLikeSemAcentos("proposta.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    "	OR " + SQLUtil.gerarLikeSemAcentos("prog.nm_programa", "'%' || :nomePrograma || '%'") + " " +
                    ") ";

        if (whereNumeroDiligencia)
            sqlWhere += "AND dil.NR_DILIGENCIA = :numeroDil";

        if (whereAnoDiligencia)
            sqlWhere += "AND dil.AN_DILIGENCIA = :anoDiligencia ";

        if (whereTipoDiligencia)
            sqlWhere += "AND dil.ID_TP_SUB_DILIGENCIA = :idTipoDiligencia ";
        if (whereSubtipoDiligencia)
            sqlWhere += "AND dil.ID_TP_SITUACAO_DILIGENCIA = :idSubtipoDiligencia ";

        if (whereColegio)
            sqlWhere += "AND proposta.ID_COLEGIO = :idColegio";

        if (whereModalidade)
            sqlWhere += "AND modalidade.id_programa_modalidade = :idModalidade ";

        if (idNomeCurso != null) {
            sqlWhere += "AND UPPER(propostaCr.NM_PROP_CURSO) LIKE UPPER(:idNomeCurso)";
        }
        if (idNivel != null) {
            sqlWhere += "AND nivel.ID_NIVEL_ACADEMICO = :idNivel";
        }

        if (whereModalidadeEnsino)
            sqlWhere += "AND proposta.id_modalidade_ensino = :idModalidadeEnsino ";

        if (whereEtapa)
            sqlWhere += "AND etapa.id_etapa_avaliacao = :idEtapaAvaliacao ";

        if (ValidatorUtil.isNotEmpty(idCalendario))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("proposta.id_calendario_evento", idCalendario);

        if (ValidatorUtil.isNotEmpty(Situacao))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("tipoSit.id_prop_tp_situacao", Situacao);

        if (ValidatorUtil.isNotEmpty(idAreaAvaliacao))
            sqlWhere += "AND " + SQLUtil.gerarStringIn("areaAvaliacao.id_area_avaliacao", idAreaAvaliacao);
        if (whereAreaSubmissao)
            sqlWhere += " AND areaAvaliacaoSub.ID_AREA_AVALIACAO = :areaSubmissao ";
        if (wherePeriodo) {
            sqlWhere += "AND TRUNC(proposta.dh_cadastro) BETWEEN :periodoInicial AND :periodoFinal ";
        } else if (periodoInicial != null) {
            sqlWhere += "AND :periodoInicial <= TRUNC(proposta.dh_cadastro) ";
        } else if (periodoFinal != null) {
            sqlWhere += "AND TRUNC(proposta.dh_cadastro) <= :periodoFinal ";
        }
        if (idTipoEtapa != 0) {
            sqlWhere += "AND cal.ID_TIPO_ETAPA = :idTipoEtapa";
        }
        if (tipoAcesso != 0) {
            sqlWhere += "AND cal.ID_TIPO_ACESSO = :tipoAcesso";
        }
        sqlWhere += "ORDER BY proposta.an_solicitacao, proposta.nr_solicitacao DESC, pessoaIes.nm_pessoa ASC";

        Query q;
        if (whereEtapa) {
            q = getEntityManager().createNativeQuery(select + sqlFrom + sqlEtapa + sqlWhere);
        } else {
            q = getEntityManager().createNativeQuery(select + sqlFrom + sqlWhere);
        }

        setParametrosQueryFindGeralDiligencia(numero, ano, numeroDil, anoDiligencia, idTipoDiligencia,
                idSubtipoDiligencia, idColegio, nomePrograma, idNomeCurso,
                idNivel, idModalidade, idModalidadeEnsino, idEtapaAvaliacao, periodoInicial,
                periodoFinal, idTipoEtapa, tipoAcesso, whereNumero, whereAno, whereNumeroDiligencia, whereAnoDiligencia,
                whereTipoDiligencia, whereSubtipoDiligencia, whereColegio, whereNomeCurso, whereNivel,
                wherePrograma, whereModalidade, whereModalidadeEnsino, wherePeriodo, whereEtapa, q);
        if (whereAreaSubmissao)
            q.setParameter("areaSubmissao", idAreaAvaliacaoSubmissao);
            q.setParameter("principal", Boolean.TRUE);
        if (paginacao != null) {
            Query count;
            if (whereEtapa)
                count = getEntityManager().createNativeQuery("SELECT COUNT(1) FROM ( " + select + sqlFrom + sqlEtapa +  sqlWhere + ")" );
            else {
                count = getEntityManager().createNativeQuery("SELECT COUNT(1) FROM ( " + select + sqlFrom + sqlWhere + ")" );
            }

            setParametrosQueryFindGeralDiligencia(numero, ano, numeroDil, anoDiligencia, idTipoDiligencia, idSubtipoDiligencia, idColegio, nomePrograma, idNomeCurso, idNivel, idModalidade, idModalidadeEnsino, idEtapaAvaliacao, periodoInicial, periodoFinal, idTipoEtapa,
                    tipoAcesso, whereNumero, whereAno, whereNumeroDiligencia, whereAnoDiligencia, whereTipoDiligencia, whereSubtipoDiligencia, whereColegio, whereNomeCurso, whereNivel, wherePrograma, whereModalidade, whereModalidadeEnsino, wherePeriodo, whereEtapa, count);


            paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }
        @SuppressWarnings("unchecked")

        List<Object[]> lista = q.getResultList();
        Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();

        for (Object[] obj : lista) {
            int i = 0;

            PropostaInstituicaoEnsino propostaIes = new PropostaInstituicaoEnsino();
            propostaIes.setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.setInstituicao(new InstituicaoEnsino(((BigDecimal) obj[i++]).longValue()));
            propostaIes.getInstituicao().setNmPessoa((String) obj[i++]);
            propostaIes.getInstituicao().setSgInstituicaoEnsino((String) obj[i++]);
            propostaIes.setProposta(new PropostaPrograma());

            propostaIes.getProposta().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setAno(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setNumero(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setDataHomologacaoDAV((Date) obj[i++]);
            propostaIes.getProposta().setDataSolicitacaoDiligencia((Date) obj[i++]);
            propostaIes.getProposta().setColegio((String) obj[i++]);
            propostaIes.getProposta().setNomeNivel((String) obj[i++]);
            propostaIes.getProposta().setSituacaoDiligencia((String) obj[i++]);
            propostaIes.getProposta().setNomePrograma((String) obj[i++]);

            propostaIes.getProposta().setTipoEtapa(new TipoEtapa());
            propostaIes.getProposta().getTipoEtapa().setNmTipoEtapa((String) obj[i++]);
            propostaIes.getProposta().setAnoDiligencia(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setNumeroDiligencia(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().setTipoSituacaoDiligencia((String) obj[i++]);

            propostaIes.getProposta().setPessoa(new PessoaFisica());
            propostaIes.getProposta().getPessoa().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getPessoa().setNmPessoa((String) obj[i++]);
            propostaIes.getProposta().setModalidade(new ProgramaModalidade());
            propostaIes.getProposta().getModalidade().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getModalidade().setNome((String) obj[i++]);

          propostaIes.getProposta().setPrograma(new Programa());

            Object idPrograma = obj[i++];
//            Object nomeProg = obj[i++];
            Object cdProg = obj[i++];
            Object notaProg = obj[i++];

            if (idPrograma != null) {
                propostaIes.getProposta().getPrograma().setId(((BigDecimal) idPrograma).longValue());
//                propostaIes.getProposta().getPrograma().setNome((String) nomeProg);
                propostaIes.getProposta().getPrograma().setCodigo(parseString(cdProg));
                propostaIes.getProposta().getPrograma().setNotaPrograma(parseString(notaProg));
            }

            propostaIes.getProposta().setAreaAvaliacao(new AreaAvaliacao());

            Object idAreaAv = obj[i++];
            Object nomeAreaAv = obj[i++];

            if (idAreaAv != null) {
                propostaIes.getProposta().getAreaAvaliacao().setId(((BigDecimal) idAreaAv).longValue());
                propostaIes.getProposta().getAreaAvaliacao().setNome((String) nomeAreaAv);
            }
            propostaIes.getProposta().setAreaAvaliacaoSubmissao
                    (new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++])));

            propostaIes.getProposta().setSituacao(new PropostaSituacao());
            propostaIes.getProposta().getSituacao().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getSituacao().setTipo(new TipoSituacaoProposta());
            propostaIes.getProposta().getSituacao().getTipo().setId(((BigDecimal) obj[i++]).longValue());
            propostaIes.getProposta().getSituacao().getTipo().setNome((String) obj[i++]);


            propostaIes.getProposta().setIntituicaoEnsino(propostaIes);


            if (!mapaPropostas.containsKey(propostaIes.getInstituicao()))
                mapaPropostas.put(propostaIes.getInstituicao(), new ArrayList<PropostaPrograma>());


            if ((!mapaPropostas.get(propostaIes.getInstituicao()).contains(propostaIes.getProposta().getAnoDiligencia()))
                    && ( !mapaPropostas.get(propostaIes.getInstituicao()).contains(propostaIes.getProposta().getNumeroDiligencia()))){
                 mapaPropostas.get(propostaIes.getInstituicao()).add(propostaIes.getProposta());
            }

        }

        return mapaPropostas;
    }


    private void setParametrosQueryFindGeralDiligencia(Long numero, Long ano, Long numeroDil, Long anoDiligencia, Long idTipoDiligencia, Long idSubtipoDiligencia, String colegio, String nomePrograma, String nomeCurso, String nivel, Long idModalidade, Long idModalidadeEnsino, Long idEtapaAvaliacao,
                                                       Date periodoInicial, Date periodoFinal, long idTipoEtapa, long tipoAcesso, boolean whereNumero, boolean whereAno, boolean wherenNumeroDiligencia, boolean whereAnoDiligencia, boolean whereTipoDiligencia,
                                                       boolean whereSubtipoDiligencia, boolean whereColegio, boolean whereNomeCurso, boolean whereNivel,
                                                       boolean wherePrograma, boolean whereModalidade, boolean whereModalidadeEnsino, boolean wherePeriodo, boolean whereEtapa, Query q) {

        q.setParameter("principal", Boolean.TRUE);

          if (whereNumero)
            q.setParameter("numero", numero);

        if (whereAno)
            q.setParameter("ano", ano);
        if (wherePrograma)
            q.setParameter("nomePrograma", nomePrograma.toUpperCase());
        if (wherenNumeroDiligencia)
            q.setParameter("numeroDil", numeroDil);

        if (whereAnoDiligencia)
            q.setParameter("anoDiligencia", anoDiligencia);

        if (whereTipoDiligencia)
            q.setParameter("idTipoDiligencia", idTipoDiligencia);

        if (whereSubtipoDiligencia)
            q.setParameter("idSubtipoDiligencia", idSubtipoDiligencia);
        if (whereColegio)
            q.setParameter("colegio", colegio);


        if (whereNomeCurso)
            q.setParameter("nomeCurso", nomeCurso);

        if (whereNivel)
            q.setParameter("nivel", nivel);

        if (whereModalidade)
            q.setParameter("idModalidade", idModalidade);

        if (whereModalidadeEnsino)
            q.setParameter("idModalidadeEnsino", idModalidadeEnsino);

        if (whereEtapa)
            q.setParameter("idEtapaAvaliacao", idEtapaAvaliacao);

        if (wherePeriodo) {
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        } else if (periodoInicial != null) {
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
        } else if (periodoFinal != null) {
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        }
    }


	public List<PropostaProgramaDto> findPropostasSuspensao(long numero, long ano, long idIes, String nomePrograma, 
			long idEtapaAvaliacao, long idModalidade, long idModalidadeEnsino, long idCalendario, long idSituacao, 
			long idAreaAvaliacao, Date dataInicial, Date dataFinal, boolean isSuspensa, PaginacaoListagem paginacao) {
		
		String sql = " SELECT proposta.id_prop_programa, " +
				"		instituicao.id_instituicao_ensino,  " + 
				"		pessoaIes.nm_pessoa AS nmPessoaIes,  " + 
				"		instituicao.sg_instituicao_ensino,  " + 
				"		proposta.an_solicitacao,  " + 
				"		proposta.nr_solicitacao,     " + 
				"		pessoa.nm_pessoa,   " + 
				"		modalidade.nm_programa_modalidade,   " + 
				"       COALESCE(prog.nm_programa, proposta.nm_programa) AS nmPrograma, " + 
				"		areaAvaliacao.id_area_avaliacao,  " + 
				"		areaAvaliacao.nm_area_avaliacao,  " + 
				"		tipoSit.nm_prop_tp_situacao, " +
				"		proposta.dh_suspensao,   " +
				" 		proposta.tx_justificativa_suspensao ";
		
		String from = " FROM ppg_pcn.prop_programa_ies propostaIes  " + 
				" JOIN corporativo.instituicao_ensino instituicao ON propostaIes.id_instituicao_ensino = instituicao.id_instituicao_ensino  " + 
				" JOIN corporativo.pessoa pessoaIes ON instituicao.id_instituicao_ensino = pessoaIes.id_pessoa  " + 
				" JOIN ppg_pcn.prop_programa proposta ON propostaIes.id_prop_programa = proposta.id_prop_programa  " + 
				" JOIN corporativo.pessoa pessoa ON proposta.id_pessoa_fisica_coordenador = pessoa.id_pessoa  " + 
				" JOIN ppg_gestao.programa_modalidade modalidade ON proposta.id_programa_modalidade = modalidade.id_programa_modalidade  " + 
				" JOIN corporativo.modalidade_ensino modalidadeEnsino ON modalidadeEnsino.id_modalidade_ensino = proposta.id_modalidade_ensino" + 
				" JOIN ppg_pcn.prop_situacao situacao ON proposta.id_prop_situacao = situacao.id_prop_situacao  " + 
				" JOIN ppg_pcn.prop_tp_situacao tipoSit ON situacao.id_prop_tp_situacao = tipoSit.id_prop_tp_situacao   " + 
				" LEFT JOIN corporativo.area_avaliacao areaAvaliacao ON proposta.id_area_avaliacao = areaAvaliacao.id_area_avaliacao  " + 
				" LEFT JOIN ppg_gestao.programa_ppg prog ON proposta.id_programa = prog.id_programa ";
		
		if(idEtapaAvaliacao > 0) {
			from += "JOIN ppg_avaliacao.entidade_avaliativa_proposta entidade ON entidade.id_prop_programa = proposta.id_prop_programa " + 
					"JOIN ppg_avaliacao.contexto_avaliacao contexto ON contexto.id_contexto_avaliacao = entidade.id_contexto_avaliacao " + 
					"JOIN ppg_avaliacao.etapa_avaliacao etapa ON etapa.id_etapa_avaliacao = contexto.id_etapa_avaliacao ";
		}
		
		from += " WHERE propostaIes.in_ies_principal = :principal " +
				" AND proposta.in_suspensa = :isSuspensa ";
		
		if(!isSuspensa) {
			from += " AND tipoSit.id_prop_tp_situacao IN (" + 
				TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO + ", " +
				TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO + ", " +
				TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO + ", " +
				TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC + ", " +
				TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO_CTC + ", " +
				TipoSituacaoProposta.ANALISE_AREA_ESTORNADA + ", " +
				TipoSituacaoProposta.ANALISE_RECONSIDERACAO_CTC_ESTORNADA + ", " +
				TipoSituacaoProposta.ANALISE_RECONSIDERACAO_ESTORNADA + ", " +
				TipoSituacaoProposta.ANALISE_CTC_ESTORNADA + ", " +
				TipoSituacaoProposta.EM_ANALISE_MERITO + ", " +
				TipoSituacaoProposta.EM_DILIGENCIA + ", " +
				TipoSituacaoProposta.EM_DILIGENCIA_A_AREA + ", " +
				TipoSituacaoProposta.EM_DILIGENCIA_PROGRAMA + ", " +
				TipoSituacaoProposta.EM_DILIGENCIA_TECNICA + ", " +
				TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO + ", " +
				TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR + ", " +
				TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA + ", " +
				TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO + ", " +
				TipoSituacaoProposta.MUDANCAO_AREA_AVALIACAO_CTC + ", " +
				TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC + ", " +
				TipoSituacaoProposta.PENDENTE_ANALISE_MERITO + ", " +
				TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA + ", " +
				TipoSituacaoProposta.PENDENTE_ANALISE_CTC + ", " +
				TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO + ", " +
				TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO + ", " +
				TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA + ", " +
				TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO + ", " +
				TipoSituacaoProposta.ESTORNADA_ANALISE_TECNICA + ", " +
				TipoSituacaoProposta.RECUSADA_ADMISSIBILIDADE + ", " +
				TipoSituacaoProposta.RECONSIDERACAO_ANALISADA_AREA + ", " +
//				TipoSituacaoProposta.RECUSADA_CAPES + ", " +
//				TipoSituacaoProposta.RECUSADA_PRO_REITORIA + ", " +
//				TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA + ", " +
				TipoSituacaoProposta.RETORNADA_PRO_REITORIA + ", " +
				TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA + ", " +
//				TipoSituacaoProposta.PROPOSTA_SOLICITADA_CANCELAMENTO + ", " +
				TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO + ", " +
				TipoSituacaoProposta.VALIDADO_TECNICAMENTE + ", " +
				TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS + ")";
		}
		
		if(numero > 0)
			from += " AND proposta.nr_solicitacao = :numero";
		
		if(ano > 0)
			from += " AND proposta.an_solicitacao = :ano";
		
		if(idIes > 0)
			from += " AND instituicao.id_instituicao_ensino = :idIes";
		
		if(ValidatorUtil.isNotEmpty(nomePrograma)) {
			from += " AND (prog.nm_programa LIKE '%'||:nomePrograma ||'%' " 
				 + "  OR proposta.nm_programa LIKE '%'||:nomePrograma ||'%' )";
		}
		
		if(idEtapaAvaliacao > 0)
			from += " AND etapa.id_etapa_avaliacao = :idEtapaAvaliacao";
		
		if(idModalidade > 0)
			from += " AND modalidade.id_programa_modalidade = :idModalidade";
		
		if(idModalidadeEnsino > 0)
			from += " AND modalidadeEnsino.id_modalidade_ensino = :idModalidadeEnsino";
		
		if(idCalendario > 0)
			from += " AND proposta.id_calendario_evento = :idCalendario";
		
		if(idSituacao > 0)
			from += " AND tipoSit.id_prop_tp_situacao = :idSituacao";
		
		if(idAreaAvaliacao > 0)
			from += " AND areaAvaliacao.id_area_avaliacao = :idAreaAvaliacao";
		
		boolean datasIguais = false;
		if(ValidatorUtil.isNotEmpty(dataInicial) && ValidatorUtil.isNotEmpty(dataFinal)
				&& CalendarUtil.descartarHoras(dataInicial).equals(CalendarUtil.descartarHoras(dataFinal)))
			datasIguais = true;
		
		if(ValidatorUtil.isNotEmpty(dataInicial) && !datasIguais) 
			from += " and TRUNC(proposta.dh_cadastro) >= TRUNC(:dataInicial) ";
		
        if(ValidatorUtil.isNotEmpty(dataFinal) && !datasIguais)
        	from += " and TRUNC(proposta.dh_cadastro) <= TRUNC(:dataFinal) ";
        
        if(datasIguais)
        	from += " and TRUNC(proposta.dh_cadastro) = TRUNC(:dataInicial) ";
        
        from += " ORDER BY proposta.an_solicitacao, proposta.nr_solicitacao ASC ";
		
		Query q = getEntityManager().createNativeQuery(sql + from);
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("isSuspensa", isSuspensa);
		
		if(numero > 0)
			q.setParameter("numero", numero);
		
		if(ano > 0)
			q.setParameter("ano", ano);
		
		if(idIes > 0)
			q.setParameter("idIes", idIes);
		
		if(ValidatorUtil.isNotEmpty(nomePrograma))
			q.setParameter("nomePrograma", nomePrograma.trim());
		
		if(idEtapaAvaliacao > 0)
			q.setParameter("idEtapaAvaliacao", idEtapaAvaliacao);
		
		if(idModalidade > 0)
			q.setParameter("idModalidade", idModalidade);
		
		if(idModalidadeEnsino > 0)
			q.setParameter("idModalidadeEnsino", idModalidadeEnsino);
		
		if(idCalendario > 0)
			q.setParameter("idCalendario", idCalendario);
		
		if(idSituacao > 0)
			q.setParameter("idSituacao", idSituacao);
		
		if(idAreaAvaliacao > 0)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		
		if(ValidatorUtil.isNotEmpty(dataInicial) && !datasIguais) 
			q.setParameter("dataInicial", dataInicial);
		
        if(ValidatorUtil.isNotEmpty(dataFinal) && !datasIguais)
        	q.setParameter("dataFinal", dataFinal);
        
        if(datasIguais)
        	q.setParameter("dataInicial", dataInicial);
        
        if (paginacao != null){
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(proposta.id_prop_programa) " + from);
			count.setParameter("principal", Boolean.TRUE);
			count.setParameter("isSuspensa", isSuspensa);
			
			if(numero > 0)
				count.setParameter("numero", numero);
			
			if(ano > 0)
				count.setParameter("ano", ano);
			
			if(idIes > 0)
				count.setParameter("idIes", idIes);
			
			if(ValidatorUtil.isNotEmpty(nomePrograma))
				count.setParameter("nomePrograma", nomePrograma);
			
			if(idEtapaAvaliacao > 0)
				count.setParameter("idEtapaAvaliacao", idEtapaAvaliacao);
			
			if(idModalidade > 0)
				count.setParameter("idModalidade", idModalidade);
			
			if(idModalidadeEnsino > 0)
				count.setParameter("idModalidadeEnsino", idModalidadeEnsino);
			
			if(idCalendario > 0)
				count.setParameter("idCalendario", idCalendario);
			
			if(idSituacao > 0)
				count.setParameter("idSituacao", idSituacao);
			
			if(idAreaAvaliacao > 0)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			
			if(ValidatorUtil.isNotEmpty(dataInicial) && !datasIguais) 
				count.setParameter("dataInicial", dataInicial);
			
	        if(ValidatorUtil.isNotEmpty(dataFinal) && !datasIguais)
	        	count.setParameter("dataFinal", dataFinal);
	        
	        if(datasIguais)
	        	count.setParameter("dataInicial", dataInicial);
			
			paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
        
        List<PropostaProgramaDto> propostas = new ArrayList();
        List<Object[]> result = q.getResultList();
		
        for(Object[] obj: result){
			int i = 0;
			
			PropostaProgramaDto proposta = new PropostaProgramaDto();
			proposta.setIdProposta(parseLong(obj[i++]));
			proposta.setIdIes(parseLong(obj[i++]));
			proposta.setNomeIes(parseString(obj[i++]));
			proposta.setSiglaIes(parseString(obj[i++]));
			proposta.setAnoProposta(parseInteger(obj[i++]));
			proposta.setNumeroProposta(parseLong(obj[i++]));
			proposta.setNomeCoordenador(parseString(obj[i++]));
			proposta.setModalidade(parseString(obj[i++]));
			proposta.setNomePrograma(parseString(obj[i++]));
			proposta.setIdAreaAvaliacao(parseLong(obj[i++]));
			proposta.setNomeAreaAvaliacao(parseString(obj[i++]));
			proposta.setTpSituacao(parseString(obj[i++]));
			proposta.setDtSuspensao(parseDate(obj[i++]));
			proposta.setJustificativaSuspensao(parseString(obj[i++]));
			
			propostas.add(proposta);
			
		}
        
	
		return propostas;
		
	}
	
	public List<PropostaPrograma> findPropostasById(List<Long> idPropostas){
		
		String hql = " SELECT proposta" +
				" FROM PropostaInstituicaoEnsino propostaIes " + 
				" JOIN propostaIes.proposta proposta " +
				" WHERE propostaIes.principal = :principal " +
				" AND " + SQLUtil.gerarStringIn("proposta.id", idPropostas);
				
				
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("principal", Boolean.TRUE);
		
		return q.getResultList();
	}
		
		
	
}