package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.IdentificadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoOrigemSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;

/**
 * Realiza as consultas que diz respeito as solicitações de alteração de programa/curso.
 *
 * @author Thalisson Muriel
 *
 */
public class SolicitacaoDao extends GenericDao {

    @Inject
    private EntityManager em;

    public Map<TipoSolicitacao, List<SolicitacaoCoordenador>> findByPrograma(long idPrograma, long... idsTipoSolicitacao){

        String hql = " SELECT solicitacao.id, " +
                " solicitacao.descricao, solicitacao.dataSolicitacao, " +
                " solicitacao.numero, solicitacao.ano, " +
                " tipo.id, tipo.descricao, " +
                " situacao.id, situacao.status, situacao.dataCadastro " +

                " FROM SolicitacaoCoordenador solicitacao " +
                " JOIN solicitacao.tipo tipo " +
                " JOIN solicitacao.situacao situacao " +
                " JOIN solicitacao.programaInstituicaoEnsino programaIes " +

                " WHERE programaIes.programa.id = :idPrograma ";

        if(idsTipoSolicitacao != null && idsTipoSolicitacao.length > 0){
            hql += " AND " + SQLUtil.gerarStringIn("tipo.id", idsTipoSolicitacao);
        }

        hql += " ORDER BY tipo.descricao, solicitacao.dataSolicitacao ";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idPrograma", idPrograma);

        Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapa = new LinkedHashMap<TipoSolicitacao, List<SolicitacaoCoordenador>>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista){
            int i = 0;

            SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();
            solicitacao.setId(parseLong(obj[i++]));
            solicitacao.setDescricao(parseString(obj[i++]));
            solicitacao.setDataSolicitacao(parseDate(obj[i++]));
            solicitacao.setNumero(parseLong(obj[i++]));
            solicitacao.setAno(parseInteger(obj[i++]));

            solicitacao.setTipo(new TipoSolicitacao());
            solicitacao.getTipo().setId(parseLong(obj[i++]));
            solicitacao.getTipo().setDescricao(parseString(obj[i++]));

            solicitacao.setSituacao(new HistoricoSolicitacao());
            solicitacao.getSituacao().setId(parseLong(obj[i++]));
            solicitacao.getSituacao().setStatus(parseInteger(obj[i++]));
            solicitacao.getSituacao().setDataCadastro(parseDate(obj[i++]));

            if(!mapa.containsKey(solicitacao.getTipo())){
                mapa.put(solicitacao.getTipo(), new ArrayList<SolicitacaoCoordenador>());
            }

            mapa.get(solicitacao.getTipo()).add(solicitacao);
        }

        if(!mapa.isEmpty()){
            fillPendenciasSolicitacao(mapa);
        }

        return mapa;
    }

    public void fillPendenciasSolicitacao(Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapa) {
        Map<Long, SolicitacaoCoordenador> mapaParaAlteracaoCurso = new HashMap<Long, SolicitacaoCoordenador>();
        Map<Long, SolicitacaoCoordenador> mapaParaAlteracaoPrograma = new HashMap<Long, SolicitacaoCoordenador>();

        for(TipoSolicitacao tipoSolicitacao : mapa.keySet()){
            if(tipoSolicitacao.isDescredenciamento() || tipoSolicitacao.isMudancaNomeCurso() || tipoSolicitacao.isMudancaDataCurso() || tipoSolicitacao.isInicioFuncionamentoCurso()){
                for(SolicitacaoCoordenador solicitacao : mapa.get(tipoSolicitacao)){
                    mapaParaAlteracaoCurso.put(solicitacao.getId(), solicitacao);
                }
            }else if(tipoSolicitacao.isMudancaArea() || tipoSolicitacao.isMudancaNomePrograma() || tipoSolicitacao.isMudancaModalidade() ){
                for(SolicitacaoCoordenador solicitacao : mapa.get(tipoSolicitacao)){
                    mapaParaAlteracaoPrograma.put(solicitacao.getId(), solicitacao);
                }
            }
        }

        if(!mapaParaAlteracaoCurso.isEmpty()){
            fillSolicitacaoAlteracaoCurso(mapaParaAlteracaoCurso);
        }

        if(!mapaParaAlteracaoPrograma.isEmpty()){
            fillSolicitacaoAlteracaoPrograma(mapaParaAlteracaoPrograma);
        }
    }

    public void fillSolicitacaoAlteracaoPrograma(Map<Long, SolicitacaoCoordenador> mapaSolicitacao) {
        String hql = " SELECT solicitacaoPrograma.id, " +
                " solicitacaoPrograma.nomeAntigoPrograma, solicitacaoPrograma.nomeNovoPrograma, " +
                " areaAntiga.id, areaAntiga.nome, areaAntiga.codigo, " +
                " novaAreaConhecimento.id, novaAreaConhecimento.nome, novaAreaConhecimento.codigo, " +
                " modalidadeOrigem.id, modalidadeOrigem.nome, " +
                " modalidadeDestino.id, modalidadeDestino.nome, " +
                " solicitacaoPrograma.solicitacao.id " +

                " FROM SolicitacaoAlteracaoPrograma solicitacaoPrograma " +
                " LEFT JOIN solicitacaoPrograma.areaAntiga areaAntiga " +
                " LEFT JOIN solicitacaoPrograma.novaAreaConhecimento novaAreaConhecimento " +
                " LEFT JOIN solicitacaoPrograma.modalidadeOrigem modalidadeOrigem " +
                " LEFT JOIN solicitacaoPrograma.modalidadeDestino modalidadeDestino " +
                " WHERE " + SQLUtil.gerarStringInPersistDB("solicitacaoPrograma.solicitacao.id", mapaSolicitacao.values());

        Query q = getEntityManager().createQuery(hql);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for(Object[] obj: lista){
            int i = 0;

            SolicitacaoAlteracaoPrograma solicitacaoAlteracaoPrograma = new SolicitacaoAlteracaoPrograma();
            solicitacaoAlteracaoPrograma.setId(parseLong(obj[i++]));
            solicitacaoAlteracaoPrograma.setNomeAntigoPrograma(parseString(obj[i++]));
            solicitacaoAlteracaoPrograma.setNomeNovoPrograma(parseString(obj[i++]));

            solicitacaoAlteracaoPrograma.setAreaAntiga(new AreaConhecimento());
            solicitacaoAlteracaoPrograma.getAreaAntiga().setId(parseLong(obj[i++]));
            solicitacaoAlteracaoPrograma.getAreaAntiga().setNome(parseString(obj[i++]));
            solicitacaoAlteracaoPrograma.getAreaAntiga().setCodigo(parseString(obj[i++]));

            solicitacaoAlteracaoPrograma.setNovaAreaConhecimento(new AreaConhecimento());
            solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().setId(parseLong(obj[i++]));
            solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().setNome(parseString(obj[i++]));
            solicitacaoAlteracaoPrograma.getNovaAreaConhecimento().setCodigo(parseString(obj[i++]));

            solicitacaoAlteracaoPrograma.setModalidadeOrigem(new ProgramaModalidade(parseLong(obj[i++])));
            solicitacaoAlteracaoPrograma.getModalidadeOrigem().setNome(parseString(obj[i++]));
            solicitacaoAlteracaoPrograma.setModalidadeDestino(new ProgramaModalidade(parseLong(obj[i++])));
            solicitacaoAlteracaoPrograma.getModalidadeDestino().setNome(parseString(obj[i++]));

            long idSolicitacao = parseLong(obj[i++]);

            SolicitacaoCoordenador solicitacao = mapaSolicitacao.get(idSolicitacao);
            solicitacao.setSolicitacaoAlteracaoPrograma(solicitacaoAlteracaoPrograma);
        }
    }

    public void fillSolicitacaoAlteracaoCurso(Map<Long, SolicitacaoCoordenador> mapaSolicitacao) {
        String hql = " SELECT solicitacaoCurso.id, " +
                " solicitacaoCurso.nomeAntigoCurso, solicitacaoCurso.nomeNovoCurso, " +
                " solicitacaoCurso.novaDataFuncionamento, solicitacaoCurso.antigaDataFuncionamento, " +
                " curso.id, curso.nome, curso.codigo, " +
                " grau.id, grau.nome, " +
                " solicitacaoCurso.solicitacao.id " +

                " FROM SolicitacaoAlteracaoCurso solicitacaoCurso " +
                " JOIN solicitacaoCurso.curso curso " +
                " JOIN curso.grauAcademico grau " +

                " WHERE " + SQLUtil.gerarStringInPersistDB("solicitacaoCurso.solicitacao.id", mapaSolicitacao.values());

        Query q = getEntityManager().createQuery(hql);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for(Object[] obj: lista){
            int i = 0;

            SolicitacaoAlteracaoCurso solicitacaoCurso = new SolicitacaoAlteracaoCurso();
            solicitacaoCurso.setId(parseLong(obj[i++]));
            solicitacaoCurso.setNomeAntigoCurso(parseString(obj[i++]));
            solicitacaoCurso.setNomeNovoCurso(parseString(obj[i++]));
            solicitacaoCurso.setNovaDataFuncionamento(parseDate(obj[i++]));
            solicitacaoCurso.setAntigaDataFuncionamento(parseDate(obj[i++]));

            solicitacaoCurso.setCurso(new Curso());
            solicitacaoCurso.getCurso().setId(parseLong(obj[i++]));
            solicitacaoCurso.getCurso().setNome(parseString(obj[i++]));
            solicitacaoCurso.getCurso().setCodigo(parseString(obj[i++]));

            solicitacaoCurso.getCurso().setGrauAcademico(new GrauAcademico());
            solicitacaoCurso.getCurso().getGrauAcademico().setId(parseLong(obj[i++]));
            solicitacaoCurso.getCurso().getGrauAcademico().setNome(parseString(obj[i++]));

            long idSolicitacao = parseLong(obj[i++]);

            SolicitacaoCoordenador solicitacao = mapaSolicitacao.get(idSolicitacao);
            if(isEmpty(solicitacao.getSolicitacaoAlteracaoCurso())){
                solicitacao.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
            }

            solicitacao.getSolicitacaoAlteracaoCurso().add(solicitacaoCurso);
        }
    }



    /**
     * Responsável por recuperar o próximo número da solicitação
     *
     * @return
     * @throws DAOException
     */
    public long getNextNumeroSolicitacao(TipoSolicitacao tipoSolicitacao) {

        String sql = 	" select max(nr_solicitacao) " +
                " from ppg_gestao.solicitacao_alteracao " +
                " where ID_TIPO_SOLICITACAO_ALTERACAO = :tipo and an_solicitacao = :anoAtual ";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("tipo", tipoSolicitacao.getId());
        q.setParameter("anoAtual", CalendarUtil.getAnoAtual());

        BigDecimal max = ((BigDecimal)q.getSingleResult());

        if(max == null || max.longValue() == 0) {
            return 1;
        } else {
            return max.longValue()+1;
        }

    }

    /**
     * Retorna a quantidade de solicitações pendentes de homologação da CAPES com base no {@link TipoSolicitacao}
     * @param tipo
     * @return
     */
    public long qtdSolicitacoesPendentesHomologacaoCapes(long tipo){
        return privateQtdSolicitacoesPendentesHomologacaoCapes(tipo, false);
    }




    /**
     * Retorna a quantidade de solicitaÃ§Ãµes pendentes de homologaÃ§Ã£o da CAPES
     * com base no {@link TipoSolicitacao}. Se for CADASTRO_VEICULO, entÃ£o a flag do pÃºblico Ã© usada
     * @param tipo
     * @param publico
     * @return
     */
    private long privateQtdSolicitacoesPendentesHomologacaoCapes(long tipo, boolean publico){

        long[] status = null;
        if(tipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO) {
            status = new long[] {StatusSolicitacao.AUTORIZADA};
        } else if (tipo == TipoSolicitacao.CADASTRO_VEICULO) {
            status = new long[] {StatusSolicitacao.AUTORIZADA};
        } else {
            status = new long[] {StatusSolicitacao.AUTORIZADA, StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO};
        }

        String sql = " SELECT COUNT(DISTINCT solicitacao.id_solicitacao) " +
                " FROM ppg_gestao.solicitacao_alteracao solicitacao " +
                " JOIN ppg_gestao.sol_alteracao_situacao status ON status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL  ";

        if(tipo == TipoSolicitacao.CADASTRO_VEICULO){
            sql += " JOIN ppg_online.sol_cadastro_veiculo solCadVei ON solcadvei.id_solicitacao = solicitacao.id_solicitacao ";
        }

        sql += 	" WHERE solicitacao.id_tipo_solicitacao_alteracao = :tipo " +
                " AND status.ST_SOLICITACAO_ALTERACAO IN "+ SQLUtil.gerarStringIn(status);

        if(tipo == TipoSolicitacao.CADASTRO_VEICULO){
            if(publico){
                sql += " AND solcadvei.id_prop_programa IS NOT NULL ";
            }else{
                sql += " AND solcadvei.id_prop_programa IS NULL ";
            }
        }

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("tipo", tipo);

        long qtd = ((BigDecimal)q.getSingleResult()).longValue();

        return qtd;
    }

    /**
     * Retorna a quantidade de solicitações pendentes de homologação do pró-reitor
     *
     * @param tipo
     * @param idIes
     * @return
     */
    public long qtdSolicitacoesPendentesHomologacaoProReitor(long tipo, List<InstituicaoEnsino> Ies){
        String sql = 	" SELECT COUNT( distinct solicitacao.id_solicitacao) " +
                " FROM   ppg_gestao.solicitacao_alteracao solicitacao " +
                " INNER JOIN corporativo.relacionamento_pessoa rel_pessoa " +
                " ON ( rel_pessoa.id_relacionamento = solicitacao.id_relacionamento ) " +
                " INNER JOIN corporativo.papel_pessoa super_papel " +
                " ON ( super_papel.id_papel_pessoa = rel_pessoa.id_super_papel ) " +
                " INNER JOIN corporativo.instituicao_ensino ies " +
                " ON ies.id_instituicao_ensino = super_papel.ID_PESSOA " +
                " INNER JOIN ppg_gestao.sol_alteracao_situacao status " +
                " on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL "+
                " WHERE " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino",Ies) +
                " AND solicitacao.id_tipo_solicitacao_alteracao = :tipo" +
                " AND status.ST_SOLICITACAO_ALTERACAO = :status";

        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("tipo", tipo);
        q.setParameter("status", StatusSolicitacao.ENVIADA);

        return ((BigDecimal)q.getSingleResult()).longValue();
    }



    /**
     * Verifica se já existe alguma solicitação realizada por um coordenador
     *
     * @return
     * @throws DAOException
     */
    public boolean existeSolicitacaoGeralCoodernador(long idCoordenador) throws DAOException{
        String sql = " select COUNT(relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES) "+
                " FROM PPG_GESTAO.SOLICITACAO_ALTERACAO solicitacao "+
                "  JOIN corporativo.relacionamento_pessoa rel_pessoa "+
                "     ON ( rel_pessoa.id_relacionamento = solicitacao.id_relacionamento ) " +
                "  JOIN corporativo.papel_pessoa super_papel "+
                "     ON ( super_papel.id_papel_pessoa = rel_pessoa.id_super_papel ) "+
                "  JOIN ppg_gestao.programa_instituicao_ensino pIes "+
                "     ON ( solicitacao.id_programa_instituicao_ensino =  pIes.id_programa_instituicao_ensino "+
                "            AND pIes.id_instituicao_ensino = super_papel.id_pessoa ) "+
                "  JOIN corporativo.relacionamento_programa_ies relacionamento "+
                "  		ON ( relacionamento.id_programa_snpg = pIes.id_programa AND "+
                " 			pIes.ID_INSTITUICAO_ENSINO = super_papel.id_pessoa) "+
                " WHERE relacionamento.ID_RELACIONAMENTO_PROGRAMA_IES= :idCoordenador "+
                " AND rel_pessoa.id_relacionamento = relacionamento.id_relacionamento ";
        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idCoordenador", idCoordenador);
        Long solicitacao = ((BigDecimal)q.getSingleResult()).longValue();

        if(solicitacao > 0)
            return true;

        return false;
    }

    /**
     * Recupera a data de desativacao do programa
     *
     * @param idPrograma
     * @return
     */
    public List<Date> findDataDesativacaoPrograma(long idPrograma) {
        String sql = "SELECT DISTINCT historico.DH_SITUACAO, solAltCur.DT_FUNCIONAMENTO_DESTINO " +
                " FROM PPG_GESTAO.SOL_ALTERACAO_SITUACAO historico " +
        		" JOIN PPG_GESTAO.solicitacao_alteracao solicitacao ON solicitacao.id_solicitacao = historico.id_solicitacao " +
                " JOIN PPG_GESTAO.tipo_sol_alteracao tipoSol ON tipoSol.ID_TP_SOL_ALTERACAO = solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO " +
                " JOIN PPG_GESTAO.programa_instituicao_ensino progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO " +
                " JOIN PPG_GESTAO.PROGRAMA_PPG programa ON programa.ID_PROGRAMA = progIes.ID_PROGRAMA " +
                " JOIN PPG_GESTAO.SOL_ALTERACAO_CURSO solAltCur ON solAltCur.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
                " WHERE programa.ID_PROGRAMA = :idPrograma AND tipoSol.ID_TP_SOL_ALTERACAO= "+TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA + 
                " AND historico.st_solicitacao_alteracao= " + StatusSolicitacao.HOMOLOGADA;


        Query q = getEntityManager().createNativeQuery(sql);

        q.setParameter("idPrograma", idPrograma);
        
        Date retorno = null;
        List<Date> resultado = new ArrayList<>();
        try {
            List<Object[]> lista = q.getResultList();
            for(Object[] obj : lista) {
                int i = 0;
                resultado.add((Date)obj[i++]);
                resultado.add((Date)obj[i++]);
            }

            return resultado;
        } catch (NoResultException e) {
            return null;
        }

    }
    
    



    /**
     * Verifica se já existe alguma solicitação de mudança
     *
     * @return
     * @throws DAOException
     */
    private boolean existeSolicitacaoByProgramaTipoSolicitacaoStatus(long idPrograma, long tipoSolicitacao, boolean in, List<Integer> statusSolicitacao) {
        String sql = "SELECT COUNT(solicitacao.id_solicitacao) " +
                " FROM ppg_gestao.solicitacao_alteracao solicitacao " +
                " INNER JOIN ppg_gestao.sol_alteracao_programa sol_programa ON " +
                "	solicitacao.id_solicitacao = sol_programa.id_solicitacao " +
                " INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
                " WHERE sol_programa.id_programa = :idPrograma ";

        if (ValidatorUtil.isNotEmpty(tipoSolicitacao))
            sql += " AND solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipo ";

        if (in)
            sql += " AND " + SQLUtil.gerarStringIn("status.ST_SOLICITACAO_ALTERACAO", statusSolicitacao);
        else
            sql += " AND " + SQLUtil.gerarStringNotIn("status.ST_SOLICITACAO_ALTERACAO", statusSolicitacao);

        Query q = getEntityManager().createNativeQuery(sql);

        if (ValidatorUtil.isNotEmpty(tipoSolicitacao))
            q.setParameter("idTipo", tipoSolicitacao);

        q.setParameter("idPrograma", idPrograma);

        Long solicitacoes = parseLong(q.getSingleResult());

        if(solicitacoes > 0)
            return true;
        else
            return false;
    }



    /**
     * Responsável por recuperar as últimas solicitações de acordo com sua situação
     *
     * @param idPrograma
     * @param idSituacao
     * @param numSolicitacoes
     * @return
     * @throws SQLException
     * @throws IOException
     */
    public Collection<SolicitacaoCoordenador> findUltimasSolicitacoes(Long idIes, Long idPrograma, Integer idSituacao, int numSolicitacoes) throws IOException, SQLException{
        boolean whereIes = (idIes != null && idIes > 0 ? true : false);
        boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
        boolean whereSituacao = (idSituacao != null && idSituacao > 0 ? true : false);

        String sql = "SELECT solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
                "programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, " +
                "status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
                "solicitacao.ds_solicitacao, solicitacao.dh_solicitacao, " +

                "rel_pessoa.id_relacionamento " +

                "FROM ppg_gestao.solicitacao_alteracao solicitacao " +
                "INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
                "	solicitacao.id_relacionamento = rel_pessoa.id_relacionamento " +


                "INNER JOIN corporativo.papel_pessoa super_papel ON " +
                "	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +

                "INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
                "	( pIes.ID_INSTITUICAO_ENSINO = super_papel.id_pessoa and solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO = pIes.ID_PROGRAMA_INSTITUICAO_ENSINO) " +

                "INNER JOIN ppg_gestao.programa_ppg programa ON " +
                "	pIes.id_programa = programa.id_programa " +

                "INNER JOIN corporativo.instituicao_ensino ies ON " +
                "	pIes.id_instituicao_ensino = ies.id_instituicao_ensino " +
                "INNER JOIN corporativo.pessoa pessoa_ies ON " +
                "	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
                "INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON " +
                "	solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = tipo.ID_TP_SOL_ALTERACAO " +
                " INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
                " WHERE 1 = 1 ";

        if(whereIes)
            sql += "AND ies.id_instituicao_ensino = :idIes ";

        if(wherePrograma)
            sql += "AND programa.id_programa = :idPrograma ";

        if(whereSituacao)
            sql += "AND status.ST_SOLICITACAO_ALTERACAO = :idSituacao ";

        sql += "ORDER BY solicitacao.dh_solicitacao DESC, pessoa_ies.nm_pessoa, programa.nm_programa";

        Query q = getEntityManager().createNativeQuery(sql);

        if(whereIes)
            q.setParameter("idIes", idIes);

        if(wherePrograma)
            q.setParameter("idPrograma", idPrograma);

        if(whereSituacao)
            q.setParameter("idSituacao", idSituacao);

        q.setMaxResults(numSolicitacoes);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Collection<SolicitacaoCoordenador> solicitacoes =
                new ArrayList<SolicitacaoCoordenador>();

        for(Object[] obj: lista){
            int j = 0;

            SolicitacaoCoordenador s = new SolicitacaoCoordenador();
            s.setPrograma(new Programa());
            s.setIes(new InstituicaoEnsino());

            s.setId(((BigDecimal)obj[j++]).longValue());
            s.setNumero(((BigDecimal)obj[j++]).longValue());
            s.setAno(((BigDecimal)obj[j++]).intValue());
            s.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
            s.getPrograma().setNome((String)obj[j++]);
            s.getPrograma().setCodigo((String)obj[j++]);
            s.getIes().setId(((BigDecimal)obj[j++]).longValue());
            s.getIes().setNmPessoa((String)obj[j++]);
            s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
            s.setTipo(((BigDecimal)obj[j++]).longValue());
            s.getTipo().setDescricao((String) obj[j++]);
            s.setDescricao(parseString(obj[j++]));
            s.setDataSolicitacao((Date)obj[j++]);
            s.setRelacionamento(new RelacionamentoPessoa());
            s.getRelacionamento().setId( ((BigDecimal) obj[j++]).longValue());

            solicitacoes.add(s);
        }

        return solicitacoes;
    }

    /**
     * Método responsável por realizar o Relatório de Solicitações Pendentes
     *
     * @param idTipoSolicitacao
     * @param idIes
     * @param idPrograma
     * @param idAreaAvaliacao
     * @param idStatusSituacao
     * @param dataInicio
     * @param dataFim
     * @return
     * @throws Exception
     */
    @SuppressWarnings("unchecked")
    public Map<String, Map<String, List<SolicitacaoCoordenador>>> findGeralRelatorioPendencias(Long idTipoSolicitacao, Long idIes, Long idPrograma, Long idAreaAvaliacao, Integer idStatusSituacao, Date dataInicio, Date dataFim) {
        boolean whereIdTipoSolicitacao = isNotEmpty(idTipoSolicitacao) ? true : false;
        boolean whereIdIes = isNotEmpty(idIes) ? true : false;
        boolean whereIdPrograma = isNotEmpty(idPrograma) ? true : false;
        boolean whereIdAreaAvaliacao = isNotEmpty(idAreaAvaliacao) ? true : false;
        boolean whereIdStatusSituacao = isNotEmpty(idStatusSituacao) ? true : false;
        boolean wherePeriodo = (isNotEmpty(dataInicio) && isNotEmpty(dataFim)) ? true : false;

        String select = " SELECT tipo.DS_TIPO_SOLICITACAO_ALTERACAO, pessoa_ies.nm_pessoa, ies.sg_instituicao_ensino," +
                " 	solicitacao.id_solicitacao, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO,  " +
                " 	solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
                " 	solicitacao.dh_solicitacao, solicitacao.ds_solicitacao, " +
                " 	programa.id_programa, programa.nm_programa, programa.CD_PROGRAMA_PPG, status.ST_SOLICITACAO_ALTERACAO, "	+
                " 	areaavaliacao.id_area_avaliacao, areaavaliacao.nm_area_avaliacao, ";

        String selectAreaModalidade	= " modalidade.id_programa_modalidade, modalidade.nm_programa_modalidade, " +
                " modalidadeOrigem.NM_PROGRAMA_MODALIDADE as modalidadeInicial, modalidadeOrigem.id_programa_modalidade as id_modalidade_origem, " +
                " modalidadeDestino.NM_PROGRAMA_MODALIDADE as modalidadeDestino, modalidadeOrigem.id_programa_modalidade as id_modalidade_destino, " +
                " areaAtual.NM_AREA_CONHECIMENTO AS nm_area_atual, areaAtual.ID_AREA_CONHECIMENTO AS id_area_atual, " +
                " areaNova.NM_AREA_CONHECIMENTO AS nm_area_nova, areaNova.ID_AREA_CONHECIMENTO AS id_area_nova, " +
                " origem.nm_tipo_origem_solicitacao, " +
                " ( " +
                "	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
                "	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
                "	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
                "	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " +
                " ) as dt_hom_pro_reitor, ";

        String sql = " ies.id_instituicao_ensino " +

                " FROM ppg_gestao.solicitacao_alteracao solicitacao " +
                " INNER JOIN corporativo.relacionamento_pessoa rel_pessoa " +
                " 		ON ( rel_pessoa.id_relacionamento =  " +
                "    			solicitacao.id_relacionamento ) " +
                " INNER JOIN corporativo.papel_pessoa super_papel " +
                " 	ON (super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
                " INNER JOIN ppg_gestao.programa_instituicao_ensino pIes " +
                " 	ON (solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO = pIes.ID_PROGRAMA_INSTITUICAO_ENSINO "+
                "					AND pIes.ID_INSTITUICAO_ENSINO = super_papel.id_pessoa" +
                "					AND pIes.in_ies_principal = 1) " +
                " INNER JOIN ppg_gestao.programa_ppg programa " +
                " 	ON (pIes.id_programa = programa.id_programa) " +
                " INNER JOIN corporativo.area_conhecimento areaconhecimento " +
                "	ON (programa.ID_AREA_CONHECIMENTO_ATUAL = areaconhecimento.id_area_conhecimento) " +
                " INNER JOIN corporativo.area_avaliacao areaavaliacao " +
                "	ON (areaconhecimento.id_area_avaliacao = areaavaliacao.id_area_avaliacao) "	+
                " INNER JOIN corporativo.instituicao_ensino ies " +
                " 	ON (pIes.id_instituicao_ensino = ies.id_instituicao_ensino) " +
                " INNER JOIN corporativo.pessoa pessoa_ies " +
                " 	ON (ies.id_instituicao_ensino = pessoa_ies.id_pessoa) " +
                " INNER JOIN ppg_gestao.tipo_sol_alteracao tipo " +
                " 	ON (solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = tipo.ID_TP_SOL_ALTERACAO) " +
                " INNER JOIN ppg_gestao.sol_alteracao_situacao status ON " +
                " status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
                " INNER JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidade ON" +
                " modalidade.ID_PROGRAMA_MODALIDADE = programa.ID_PROGRAMA_MODALIDADE " ;

        String sqlAreaModalidade = " INNER JOIN PPG_GESTAO.SOL_ALTERACAO_PROGRAMA SAP ON " +
                "	SAP.ID_SOLICITACAO = status.ID_SOLICITACAO " +
                " LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadeOrigem ON " +
                "	modalidadeOrigem.ID_PROGRAMA_MODALIDADE = sap.ID_MODALIDADE_ORIGEM " +
                " LEFT JOIN PPG_GESTAO.PROGRAMA_MODALIDADE modalidadeDestino ON "	+
                "	modalidadeDestino.ID_PROGRAMA_MODALIDADE = sap.ID_MODALIDADE_DESTINO " +

                " LEFT JOIN CURSO.CURSO_PPG curso ON " +
                " curso.ID_PROGRAMA = programa.ID_PROGRAMA " +
                " LEFT JOIN CORPORATIVO.GRAU_ACADEMICO grau ON " +
                " grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO " +

                " LEFT JOIN PPG_GESTAO.CURSO_SITUACAO situacao ON "	+
                "	situacao.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL " +

                " LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaAtual ON " +
                " 	areaAtual.ID_AREA_CONHECIMENTO = sap.ID_AREA_CONHECIMENTO_ATUAL " +
                " LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO areaNova ON " +
                " 	areaNova.ID_AREA_CONHECIMENTO = sap.ID_AREA_CONHECIMENTO_NOVA " +

                " LEFT JOIN PPG_GESTAO.TIPO_ORIGEM_SOLICITACAO origem ON origem.ID_TIPO_ORIGEM_SOLICITACAO = solicitacao.ID_TIPO_ORIGEM_SOLICITACAO ";

        String where = " WHERE 1 = 1 ";

        if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE)))
            where += " AND situacao.ID_TIPO_SITUACAO <> " + TipoSituacao.DESATIVADO + " ";

        if (whereIdTipoSolicitacao)
            where += " AND solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipoSolicitacao ";

        if (whereIdIes)
            where += " AND ies.id_instituicao_ensino = :idIes ";

        if (whereIdPrograma)
            where += " AND programa.id_programa = :idPrograma ";

        if (whereIdAreaAvaliacao)
            where += " AND areaavaliacao.id_area_avaliacao = :idAreaAvaliacao ";

        if (whereIdStatusSituacao)
            where += " AND status.ST_SOLICITACAO_ALTERACAO = :idStatusSituacao ";

        if (wherePeriodo)
            where += "AND (solicitacao.dh_solicitacao BETWEEN :dataInicio AND :dataFim) ";
        else if (dataInicio != null)
            where += " AND (:dataInicio <= solicitacao.dh_solicitacao) ";
        else if (dataFim != null)
            where += " AND (solicitacao.dh_solicitacao <= :dataFim) ";

        where += " ORDER BY solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, pessoa_ies.nm_pessoa, programa.id_programa, solicitacao.nr_solicitacao ";

        Query q;

        if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE))) {
            q = getEntityManager().createNativeQuery(select + selectAreaModalidade + sql + sqlAreaModalidade + where);
            q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);
        }  else
            q = getEntityManager().createNativeQuery(select+sql+where);

        if(whereIdTipoSolicitacao)
            q.setParameter("idTipoSolicitacao", idTipoSolicitacao);

        if(whereIdIes)
            q.setParameter("idIes", idIes);

        if(whereIdPrograma)
            q.setParameter("idPrograma", idPrograma);

        if(whereIdAreaAvaliacao)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        if(whereIdStatusSituacao)
            q.setParameter("idStatusSituacao", idStatusSituacao);

        if(wherePeriodo) {
            q.setParameter("dataInicio", dataInicio);
            q.setParameter("dataFim", dataFim);
        } else if (dataInicio != null) {
            q.setParameter("dataInicio", dataInicio);
        } else if (dataFim != null) {
            q.setParameter("dataFim", dataFim);
        }

        return montarResultado(q.getResultList(), idTipoSolicitacao);
    }

    /**
     * Método responsável pela exibição do resultado das solicitações do coordenador
     *
     * @param lista
     * @param idTipoSolicitacao
     * @return
     * @throws Exception
     */
    private Map<String, Map<String, List<SolicitacaoCoordenador>>> montarResultado(List<Object[]> lista, Long idTipoSolicitacao) {

        Map<String, Map<String, List<SolicitacaoCoordenador>>> mapa = new HashMap<String, Map<String, List<SolicitacaoCoordenador>>>();
        for (Object[] obj : lista) {

            int i = 0;

            SolicitacaoCoordenador solicitacao = new SolicitacaoCoordenador();

            solicitacao.setPrograma(new Programa());
            solicitacao.setIes(new InstituicaoEnsino());
            solicitacao.getPrograma().setAreaConhecimento(new AreaConhecimento());
            solicitacao.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
            solicitacao.getPrograma().setModalidade(new ProgramaModalidade());
            solicitacao.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
            solicitacao.setSituacao(new HistoricoSolicitacao());

            String nomeTipoSolicitacao = parseString(obj[i++]);
            String nomeIes = parseString(obj[i++]);
            String siglasIes = parseString(obj[i++]);

            solicitacao.setId(parseLong(obj[i++]));
            solicitacao.getTipo().setId(parseLong(obj[i++]));
            solicitacao.getTipo().setDescricao(nomeTipoSolicitacao);
            solicitacao.setNumero(parseLong(obj[i++]));
            solicitacao.setAno(parseInteger(obj[i++]));
            solicitacao.setDataSolicitacao(parseDate(obj[i++]));
            solicitacao.setDescricao(parseString(obj[i++]));

            solicitacao.getIes().setSgInstituicaoEnsino(siglasIes);
            solicitacao.getIes().setNmPessoa(nomeIes);

            solicitacao.getPrograma().setId(parseLong(obj[i++]));
            solicitacao.getPrograma().setNome(parseString(obj[i++]));
            solicitacao.getPrograma().setCodigo(parseString(obj[i++]));

            solicitacao.setStatus(new StatusSolicitacao(parseInteger(obj[i++])));

            solicitacao.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(parseLong(obj[i++]));
            solicitacao.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));

            if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && (idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA) || idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE))){
                solicitacao.getPrograma().getModalidade().setId(parseLong(obj[i++]));
                solicitacao.getPrograma().getModalidade().setNome(parseString(obj[i++]));

                solicitacao.getSolicitacaoAlteracaoPrograma().setModalidadeOrigem(new ProgramaModalidade());
                solicitacao.getSolicitacaoAlteracaoPrograma().setModalidadeDestino(new ProgramaModalidade());

                if (ValidatorUtil.isNotEmpty(idTipoSolicitacao) && idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_MODALIDADE)) {
                    solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().setNome(parseString(obj[i++]));
                    solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().setId(parseLong(obj[i++]));
                    solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino().setNome(parseString(obj[i++]));
                    solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino().setId(parseLong(obj[i++]));
                } else
                    i += 4;

                solicitacao.getSolicitacaoAlteracaoPrograma().setAreaAntiga(new AreaConhecimento());
                solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().setAreaAvaliacao(new AreaAvaliacao());
                solicitacao.getSolicitacaoAlteracaoPrograma().setNovaAreaConhecimento(new AreaConhecimento());
                solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());

                if (ValidatorUtil.isNotEmpty(idTipoSolicitacao)
                        && idTipoSolicitacao.equals(TipoSolicitacao.MUDANCA_AREA_BASICA)) {
                    solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().setNome(parseString(obj[i++]));
                    solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().setId(parseLong(obj[i++]));
                    solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
                    solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getAreaAvaliacao().setId(parseLong(obj[i++]));
                } else
                    i += 4;

                solicitacao.setTipoOrigemSolicitacao(new TipoOrigemSolicitacao());
                solicitacao.getTipoOrigemSolicitacao().setNome(parseString(obj[i++]));
                solicitacao.setDataHomologacaoProReitor(parseDate(obj[i++]));
            }

            solicitacao.getIes().setId(parseLong(obj[i++]));

            if(!mapa.containsKey(nomeTipoSolicitacao))
                mapa.put(nomeTipoSolicitacao, new HashMap<String, List<SolicitacaoCoordenador>>());

            if(!mapa.get(nomeTipoSolicitacao).containsKey(nomeIes))
                mapa.get(nomeTipoSolicitacao).put(nomeIes, new ArrayList<SolicitacaoCoordenador>());

            if(!mapa.get(nomeTipoSolicitacao).get(nomeIes).contains(solicitacao))
                mapa.get(nomeTipoSolicitacao).get(nomeIes).add(solicitacao);
        }

        return mapa;
    }

    /**
     * Responsável por realizar uma consulta geral das solicitações
     *
     * @param numero
     * @param ano
     * @param idIes
     * @param idPrograma
     * @param idTipo
     * @param idSituacao
     * @param periodoInicial
     * @param periodoFinal
     * @param paginacao
     * @param tipoFinanciador
     * @return
     * @throws Exception
     * @throws
     */
    public Collection<SolicitacaoCoordenador> findGeral(Long numero, Integer ano, List<InstituicaoEnsino> idIes, Long idPrograma, Long idAreaAvaliacao,
                                                        Long idTipo, long[] idSituacoes, Date periodoInicial, Date periodoFinal, Long idModalidade, String financiador, String programaFomento,
                                                        PaginacaoListagem paginacao, String tipoFinanciador, Long idTipoSolicitante, String identificadorVeiculo, String nomeVeiculo) throws  Exception{
        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean whereIes = (idIes != null && idIes.size() > 0 ? true : false);
        boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
        boolean whereAreaAvaliacao = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
        boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
        boolean whereSituacao = (idSituacoes != null && idSituacoes.length > 0 ? true : false);
        boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);
        boolean whereFinanciador = (financiador != null && !ValidatorUtil.isEmpty(financiador) ? true : false);
        boolean whereProgFomentoExterno = (programaFomento != null && !ValidatorUtil.isEmpty(programaFomento) ? true : false);
        boolean whereTipoFinanciador = (tipoFinanciador != null && !ValidatorUtil.isEmpty(tipoFinanciador) ? true : false);
        boolean whereIdentificadorVeiculo = (identificadorVeiculo != null && !ValidatorUtil.isEmpty(identificadorVeiculo) ? true : false);
        boolean whereNomeVeiculo = (nomeVeiculo != null && !ValidatorUtil.isEmpty(nomeVeiculo) ? true : false);


        boolean whereTipoSolicitante = (idTipoSolicitante != null && idTipoSolicitante > 0 ? true : false);

        String select = "SELECT  progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
                "programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, area.id_area_conhecimento, area.nm_area_conhecimento, areaAv.id_area_avaliacao, areaAv.nm_area_avaliacao, ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, " +
                "status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
                "solicitacao.ds_solicitacao, solicitacao.dh_solicitacao," +

                "rel_pessoa.id_relacionamento," +
                "pessoaSolicitante.id_pessoa as idSolicitante, pessoaSolicitante.nm_pessoa as nomeSolicitante, tpPapelSolicitante.id_tipo_papel, tpPapelSolicitante.ds_tipo_papel, " +
                " ( " +
                "	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
                "	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
                "	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
                "	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " +
                " ) as dt_hom_pro_reitor ";

        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
            select += ", scv.id_sol_cadastro_veiculo, scv.nm_veiculo, ident.ID_IDENTIFICADOR_SOLICITACAO, ident.cd_identificador_registrado ";
        }

        if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
        	if(tipoFinanciador.equals(Pessoa.TIPO_JURIDICA))
				select += ", solFinan.id_solicitacao_agencia_fomento, dadosPJ.nm_pessoa as financiadorPJ, dadosPJ.ds_identificador_registrado, " +
						" dadosPJ.id_tp_identificador_registrado, dadosPJ.nm_fantasia ";
			else
				select += ", solFinan.id_solicitacao_agencia_fomento, dadosPF.nm_pessoa as financiadorPF, dadosPF.ds_identificador_registrado, " +
						" dadosPF.id_tp_identificador_registrado";
		}

        if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO)
            select += ", solFomen.ID_SOL_PROG_FOMENTO_EXTERNO, solFomen.NM_PROGRAMA_EXTERNO, pessoafinanciador.nm_pessoa as nmFinanciador ";

        String sql = " FROM ppg_gestao.solicitacao_alteracao solicitacao " +

                "INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
                "	(rel_pessoa.id_relacionamento = solicitacao.id_relacionamento) " +
                "INNER JOIN corporativo.papel_pessoa super_papel ON " +
                "	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
                "LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
                "	( pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO ) " +

                "INNER JOIN corporativo.papel_pessoa sub_papel ON " +
                "	(sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
                "INNER JOIN corporativo.pessoa pessoaSolicitante ON " +
                "	(sub_papel.id_pessoa = pessoaSolicitante.id_pessoa) " +
                "INNER JOIN corporativo.tipo_papel_pessoa tpPapelSolicitante on tpPapelSolicitante.id_tipo_papel = sub_papel.id_tipo_papel " +

                " left join ppg_gestao.sol_alteracao_programa sol_alt_prog on sol_alt_prog.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
                " left join ppg_gestao.sol_alteracao_curso sol_alt_curso on sol_alt_curso.ID_SOLICITACAO = solicitacao.ID_SOLICITACAO " +
                " left join curso.curso_ppg curso_sol on curso_sol.ID_curso = sol_alt_curso.ID_CURSO " +


                "LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa or sol_alt_prog.ID_PROGRAMA = programa.id_programa or curso_sol.id_programa = programa.id_programa) " +
                "LEFT JOIN PPG_GESTAO.programa_modalidade progModalidade ON" +
                "	progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +
                "LEFT JOIN corporativo.area_conhecimento area ON " +
                "	programa.ID_AREA_CONHECIMENTO_ATUAL = area.ID_AREA_CONHECIMENTO " +
                "LEFT JOIN corporativo.area_avaliacao areaAv ON " +
                "	areaAv.id_area_avaliacao = area.id_area_avaliacao " +
                "INNER JOIN corporativo.instituicao_ensino ies ON " +
                "	super_papel.ID_PESSOA = ies.id_instituicao_ensino " +
                "INNER JOIN corporativo.pessoa pessoa_ies ON " +
                "	ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
                "INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON " +
                "	solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao " +
                " INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL  ";

        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){

            sql+=" LEFT JOIN ppg_online.sol_cadastro_veiculo scv on scv.id_solicitacao = solicitacao.id_solicitacao "+
                    " LEFT JOIN ppg_online.identificador_sol_cad_veiculo ident on ident.ID_SOL_CADASTRO_VEICULO = scv.ID_SOL_CADASTRO_VEICULO ";
        }

        if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
			sql += "INNER JOIN ppg_gestao.SOLICITACAO_AGENCIA_FOMENTO solFinan ON solFinan.ID_SOLICITACAO = solicitacao.id_solicitacao " +
				"LEFT JOIN PPG_GESTAO.SOL_AGENCIA_FOMENTO_PF dadosPF on solFinan.id_solicitacao_agencia_fomento = dadosPF.id_sol_agencia_fomento_pf " +
				"LEFT JOIN PPG_GESTAO.SOL_AGENCIA_FOMENTO_PJ dadosPJ on solFinan.id_solicitacao_agencia_fomento = dadosPJ.id_sol_agencia_fomento_pj ";
		}

        if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO){
            sql += " INNER JOIN ppg_gestao.SOL_PROGRAMA_FOMENTO_EXTERNO solFomen ON solFomen.ID_SOLICITACAO = solicitacao.id_solicitacao " +
                    " LEFT JOIN CORPORATIVO.papel_pessoa papelFinanciador ON solfomen.id_agencia_fomento = papelfinanciador.id_papel_pessoa " +
                    " LEFT JOIN CORPORATIVO.pessoa pessoaFinanciador ON papelfinanciador.id_pessoa = pessoafinanciador.id_pessoa ";
        }

        sql += "WHERE 1 = 1 ";
        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
            if(whereIdentificadorVeiculo)
                sql += " AND REPLACE(ident.CD_IDENTIFICADOR_REGISTRADO, '-', '') = :identificadorVeiculo ";
            if(whereNomeVeiculo)
                sql += " AND " + SQLUtil.gerarLikeSemAcentos("scv.nm_veiculo", "'%' || :nomeVeiculo || '%'") + " ";
        }

        if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){	
			if(whereTipoFinanciador){
				if(tipoFinanciador.equals(Pessoa.TIPO_FISICA)){
					sql += "AND dadosPF.id_tp_identificador_registrado IN (" +
							 TipoIdentificadorRegistrado.CPF + "," + TipoIdentificadorRegistrado.PASSAPORTE + ") ";
				} else {
					sql += "AND dadosPJ.id_tp_identificador_registrado IN (" +
							  TipoIdentificadorRegistrado.CNPJ + "," + TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL+ ") ";
				}
			}		
		}

        if(whereNumero)
            sql += "AND solicitacao.nr_solicitacao = :numero ";

        if(whereTipoSolicitante)
            sql += "AND sub_papel.id_tipo_papel = :idTipoSolicitante ";

        if(whereAno)
            sql += "AND solicitacao.an_solicitacao = :ano ";

        if(whereIes)
            sql += "AND " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino", idIes);

        if(wherePrograma)
            sql += "AND programa.id_programa = :idPrograma ";

        if(whereFinanciador){
			if(tipoFinanciador.equals(Pessoa.TIPO_FISICA)){
				sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("dadosPF.nm_pessoa", "'%' || :financiador || '%'") + " " +
					" OR " + SQLUtil.gerarLikeSemAcentos("dadosPF.ds_identificador_registrado", "'%' || :financiador || '%') ");
			} else {
				sql += " AND ( " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_pessoa", "'%' || :financiador || '%'") + " " +
					" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.ds_identificador_registrado", "'%' || :financiador || '%'") + " " +
					" OR  " + SQLUtil.gerarLikeSemAcentos("dadosPJ.nm_fantasia", "'%' || :financiador || '%' ) ");
			}
		}

        if(whereProgFomentoExterno)
            sql += "AND " + SQLUtil.gerarLikeSemAcentos("solFomen.NM_PROGRAMA_EXTERNO", "'%' || :programaFomento || '%'") + " ";

        if(whereAreaAvaliacao)
            sql += "AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";

        if(whereTipo)
            sql += "AND solicitacao.id_tipo_solicitacao_alteracao = :idTipo ";

        if( whereSituacao ) {
            sql += (" and status.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
        }

        if(whereModalidade) {
            sql+=" and progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
        }

        if(wherePeriodo){
            sql += "AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :periodoInicial AND :periodoFinal ";
        } else if(periodoInicial != null){
            sql += "AND :periodoInicial <= TRUNC(solicitacao.dh_solicitacao) ";
        } else if(periodoFinal !=null){
            sql += "AND TRUNC(solicitacao.dh_solicitacao) <= :periodoFinal ";
        }

        sql += "ORDER BY solicitacao.an_solicitacao DESC, solicitacao.dh_solicitacao , pessoa_ies.nm_pessoa, programa.nm_programa";

        Query q = getEntityManager().createNativeQuery(select+sql);
        q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);

        if(whereNumero)
            q.setParameter("numero", numero);

        if(whereTipoSolicitante)
            q.setParameter("idTipoSolicitante", idTipoSolicitante);

        if(whereAno)
            q.setParameter("ano", ano);

        if(wherePrograma)
            q.setParameter("idPrograma", idPrograma);

        if(whereFinanciador)
            q.setParameter("financiador", "%"+financiador.toUpperCase()+"%");

        if(whereProgFomentoExterno)
            q.setParameter("programaFomento", "%"+programaFomento.toUpperCase()+"%");

        if(whereAreaAvaliacao)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        if(whereTipo)
            q.setParameter("idTipo", idTipo);

        if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
            if(whereIdentificadorVeiculo)
                q.setParameter("identificadorVeiculo", identificadorVeiculo);
            if(whereNomeVeiculo)
                q.setParameter("nomeVeiculo", nomeVeiculo.toUpperCase());
        }

        if(wherePeriodo){
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        } else if(periodoInicial != null){
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
        } else if(periodoFinal !=null){
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        }

        if(whereModalidade) {
            q.setParameter("idModalidade",  idModalidade);
        }

        if(paginacao != null){
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);

            if(whereNumero)
                count.setParameter("numero", numero);

            if(whereTipoSolicitante)
                count.setParameter("idTipoSolicitante", idTipoSolicitante);

            if(whereAno)
                count.setParameter("ano", ano);

            if(wherePrograma)
                count.setParameter("idPrograma", idPrograma);

            if(whereFinanciador)
                count.setParameter("financiador", "%"+financiador.toUpperCase()+"%");

            if(whereProgFomentoExterno)
                count.setParameter("programaFomento", "%"+programaFomento.toUpperCase()+"%");

            if(whereAreaAvaliacao)
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);

            if(whereTipo)
                count.setParameter("idTipo", idTipo);

            if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
                if(whereIdentificadorVeiculo)
                    count.setParameter("identificadorVeiculo", identificadorVeiculo);
                if(whereNomeVeiculo)
                    count.setParameter("nomeVeiculo", nomeVeiculo.toUpperCase());
            }

            if(wherePeriodo){
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            } else if(periodoInicial != null){
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            } else if(periodoFinal !=null){
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            }

            if(whereModalidade) {
                count.setParameter("idModalidade",  idModalidade);
            }

            paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

        for(Object[] obj: lista){
            int j = 0;
            SolicitacaoCoordenador s = new SolicitacaoCoordenador();
            s.setPrograma(new Programa());
            s.getPrograma().setAreaConhecimento(new AreaConhecimento());
            s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
            s.setIes(new InstituicaoEnsino());


            s.getPrograma().setModalidade(new ProgramaModalidade());

            Object idProgModalidade = (obj[j++]);
            Object 	nomeModalidade =  obj[j++];
            if(idProgModalidade != null) {

                s.getPrograma().getModalidade().setId(((BigDecimal) idProgModalidade).longValue());
                s.getPrograma().getModalidade().setNome(nomeModalidade.toString());
            }


            s.setId(((BigDecimal)obj[j++]).longValue());
            s.setNumero(((BigDecimal)obj[j++]).longValue());
            s.setAno(((BigDecimal)obj[j++]).intValue());



            Object idProg = (obj[j++]);
            Object nomeProg = (obj[j++]);
            Object 	codProg =  obj[j++];
            if(idProg != null){
                s.getPrograma().setId(((BigDecimal) idProg).longValue());
                s.getPrograma().setNome(nomeProg.toString());
                s.getPrograma().setCodigo(codProg.toString());
            }


            Object idAreaConhecimento = (obj[j++]);
            Object nomeAreaConhecimento = (obj[j++]);
            Object idAreaAv = (obj[j++]);
            Object nomeAreaAv = (obj[j++]);
            if(idAreaConhecimento != null) {
                s.getPrograma().getAreaConhecimento().setId(((BigDecimal)idAreaConhecimento).longValue());
                s.getPrograma().getAreaConhecimento().setNome((String)nomeAreaConhecimento);
                s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal)idAreaAv).longValue());
                s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)nomeAreaAv);
            }

            s.getIes().setId(((BigDecimal)obj[j++]).longValue());
            s.getIes().setNmPessoa((String)obj[j++]);
            s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
            s.setTipo(((BigDecimal)obj[j++]).longValue());
            s.getTipo().setDescricao((String)obj[j++]);
            s.setDescricao(parseString(obj[j++]));
            s.setDataSolicitacao((Date)obj[j++]);

            Long idRelacionamentoSolicitante = ((BigDecimal)obj[j++]).longValue();
            s.setRelacionamento(new RelacionamentoPessoa());
            s.getRelacionamento().setSubPapel(new PapelPessoa());
            s.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
            s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
            s.getRelacionamento().setId(idRelacionamentoSolicitante);
            s.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
            s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
            s.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
            s.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[j++]);

            s.setDataHomologacaoProReitor(parseDate(obj[j++]));

            if(idTipo == TipoSolicitacao.CADASTRO_VEICULO){
                SolicitacaoCadastroVeiculo scv = new SolicitacaoCadastroVeiculo();
                scv.setId(((BigDecimal)obj[j++]).longValue());
                scv.setNmVeiculo((String)obj[j++]);

                Object idIdentSolicitacao = obj[j++];
                Object cdIdentSolicitacao = obj[j++];

                scv.setIdentificadorSolicitacaoCadastroVeiculo(new IdentificadorSolicitacaoCadastroVeiculo());
                if(!ValidatorUtil.isEmpty(idIdentSolicitacao)){
                    scv.getIdentificadorSolicitacaoCadastroVeiculo().setId(((BigDecimal)idIdentSolicitacao).longValue());
                    scv.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado((String)cdIdentSolicitacao);
                }
                s.setSolicitacaoCadastroVeiculo(scv);
            }

            if(idTipo == TipoSolicitacao.CADASTRO_FINANCIADOR){
				
				SolicitacaoFinanciador solFinan = new SolicitacaoFinanciador();
				
				if(tipoFinanciador.equals(Pessoa.TIPO_JURIDICA)){
					
					solFinan.iniciarPessoaJuridica();
					solFinan.getDadosPessoaJuridica().setId(parseLong(obj[j++]));
					solFinan.getDadosPessoaJuridica().setNomePessoa(parseString(obj[j++]));
					solFinan.getDadosPessoaJuridica().setDsIdentificadorRegistrado(parseString(obj[j++]));
					solFinan.getDadosPessoaJuridica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[j++])));
					solFinan.getDadosPessoaJuridica().setNomeFantasia(parseString(obj[j++]));
					// Pula os campos referentes a PF
					j += 3;
					
				} else {

					solFinan.iniciarPessoaFisica();
					solFinan.getDadosPessoaFisica().setId(parseLong(obj[j++]));
					// Pula os campos referentes a PJ
					j += 4;
					solFinan.getDadosPessoaFisica().setNomePessoa(parseString(obj[j++]));
					solFinan.getDadosPessoaFisica().setDsIdentificadorRegistrado(parseString(obj[j++]));
					solFinan.getDadosPessoaFisica().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(parseLong(obj[j++])));
					
				}
				
				s.setSolicitacaoFinanciador(solFinan);
			}

            if(idTipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO){
                SolicitacaoProgramaFomentoExterno solProgFom = new SolicitacaoProgramaFomentoExterno();
                solProgFom.setFinanciador(new Financiador());
                solProgFom.getFinanciador().setPapelPessoa(new PapelPessoa());
                solProgFom.getFinanciador().getPapelPessoa().setPessoa(new PessoaFisica());
                solProgFom.setId(((BigDecimal)obj[j++]).longValue());
                solProgFom.setNmProgramaExterno((String)obj[j++]);
                solProgFom.getFinanciador().getPessoa().setNmPessoa((String) obj[j++]);

                s.setSolicitacaoProgramaFomentoExterno(solProgFom);
            }

            if( ! solicitacoes.contains(s)) {
                solicitacoes.add(s);
            }

        }

        return solicitacoes;

    }

    /**
     * Responsável por recuperar todos os cursos de uma solicitação de descredenciamento
     *
     * @param idSolicitacao
     * @return
     */
    public Collection<SolicitacaoAlteracaoCurso> findCursosBySolicitacao(long idSolicitacao){
        String hql = "SELECT DISTINCT(solAltCurso) " +
                "FROM SolicitacaoCoordenador solicitacao " +
                "JOIN solicitacao.solicitacaoAlteracaoCurso solAltCurso " +
                "WHERE solicitacao.id = :idSolicitacao";

        Query q = getEntityManager().createQuery(hql);
        q.setParameter("idSolicitacao", idSolicitacao);

        @SuppressWarnings("unchecked")
        List<SolicitacaoAlteracaoCurso> lista = q.getResultList();

        return lista;
    }





    /**
     * Responsável por recuperar as solicitações com mudança de nome de programa de um curso
     *
     * @param idPrograma
     * @param idIes
     * @param tipoSolicitacao
     * @param idSituacoes
     * @param paginacao
     * @return
     */
    public Collection<SolicitacaoCoordenador> findSolicitacoesMudancaNomePrograma(Long idPrograma, Long idIes, Long tipoSolicitacao, long[] idSituacoes,PaginacaoListagem paginacao) {


        String select = " SELECT DISTINCT prog.id_programa, prog.nm_programa, prog.CD_PROGRAMA_PPG, " +
                " area.nm_area_conhecimento, areaAv.nm_area_avaliacao,  " +
                " solCoordenador.id_solicitacao, solCoordenador.id_tipo_solicitacao_alteracao, " +
                " sit.id_sol_alteracao_situacao, sit.st_solicitacao_alteracao, " +
                " solAltProg.id_solicitacao_alt_programa, solAltProg.nm_programa_destino, solAltProg.nm_programa_origem, " +
                " ies.id_instituicao_ensino, pessoa.nm_pessoa, solCoordenador.dh_solicitacao, pessoaCoord.nm_pessoa as nomeCoord ";


        //Solicitação do coordenador e situação
        String sql = 	" FROM ppg_gestao.solicitacao_alteracao solCoordenador " +
                " JOIN ppg_gestao.tipo_sol_alteracao tipo on tipo.ID_TP_SOL_ALTERACAO = solCoordenador.id_tipo_solicitacao_alteracao " +
                " JOIN ppg_gestao.sol_alteracao_situacao sit on sit.id_sol_alteracao_situacao = solCoordenador.ID_SOL_ALT_SITUACAO_ATUAL" +

                //Solicitação alteração Programa
                " LEFT JOIN ppg_gestao.sol_alteracao_programa solAltProg on solAltProg.id_solicitacao = solCoordenador.id_solicitacao " +

                //Pessoa Coordenador
                " JOIN corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = solCoordenador.id_relacionamento " +
                " JOIN corporativo.papel_pessoa papelPessoa on papelPessoa.id_papel_pessoa = relPessoa.id_sub_papel   " +
                " JOIN corporativo.pessoa pessoaCoord on pessoaCoord.id_pessoa = papelPessoa.id_pessoa    " +

                //Instituicao de Ensino
                " JOIN corporativo.papel_pessoa super_papel on super_papel.id_papel_pessoa = relPessoa.id_super_papel " +
                " JOIN corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = super_papel.id_pessoa   " +
                " JOIN corporativo.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino   " +

                //Programa, áreas
                " LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes on pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solCoordenador.ID_PROGRAMA_INSTITUICAO_ENSINO " +
                " LEFT JOIN ppg_gestao.PROGRAMA_PPG prog on (prog.id_programa = pIes.id_programa or prog.id_programa = solAltProg.ID_PROGRAMA)   " +
                " LEFT JOIN corporativo.area_conhecimento area on area.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL   " +
                " LEFT JOIN corporativo.area_avaliacao areaAv on area.id_area_avaliacao = areaAv.id_area_avaliacao  " +

                " WHERE 1=1 ";


        if( ! ValidatorUtil.isEmpty(idPrograma))
            sql += " AND prog.id_programa = :idPrograma ";

        if( ! ValidatorUtil.isEmpty(idIes))
            sql += " AND ies.id_instituicao_ensino = :idIes ";

        if( ! ValidatorUtil.isEmpty(tipoSolicitacao))
            sql += " AND solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao ";

        if( ! ValidatorUtil.isEmpty(idSituacoes) )
            sql += " AND sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes);

        Query q = getEntityManager().createNativeQuery(select + sql.toString());

        if( ! ValidatorUtil.isEmpty(idPrograma))
            q.setParameter("idPrograma", idPrograma);

        if( ! ValidatorUtil.isEmpty(idIes))
            q.setParameter("idIes", idIes);

        if( ! ValidatorUtil.isEmpty(tipoSolicitacao))
            q.setParameter("tipoSolicitacao", tipoSolicitacao);

        if(paginacao != null) {
            Query count = getEntityManager().createNativeQuery(" SELECT COUNT(solCoordenador.id_solicitacao) " + sql);

            if( ! ValidatorUtil.isEmpty(tipoSolicitacao))
                count.setParameter("tipoSolicitacao", tipoSolicitacao);

            if( ! ValidatorUtil.isEmpty(idIes))
                count.setParameter("idIes", idIes);

            if( ! ValidatorUtil.isEmpty(idPrograma))
                count.setParameter("idPrograma", idPrograma);

            paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista) {

            SolicitacaoCoordenador s = new SolicitacaoCoordenador();
            s.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
            s.setPrograma(new Programa());
            s.getPrograma().setAreaConhecimento(new AreaConhecimento());
            s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
            s.setIes(new InstituicaoEnsino());
            s.setStatus(new StatusSolicitacao(-1));
            s.setSituacao(new HistoricoSolicitacao());
            s.setTipo(new TipoSolicitacao());

            int i = 0;
            s.getPrograma().setId(((BigDecimal)obj[i++]).longValue());
            s.getPrograma().setNome((String)(obj[i++]));
            s.getPrograma().setCodigo((obj[i++]).toString());
            s.getPrograma().getAreaConhecimento().setNome((String)(obj[i++]));
            s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)(obj[i++]));
            s.setId(((BigDecimal)obj[i++]).longValue());
            s.getTipo().setId(((BigDecimal)obj[i++]).longValue());

            s.getSituacao().setId(((BigDecimal)obj[i++]).intValue());
            int status = ((BigDecimal)obj[i++]).intValue();
            s.getStatus().setStatus(status);
            s.getSituacao().setStatus(status);
            s.getSolicitacaoAlteracaoPrograma().setId(((BigDecimal)obj[i++]).longValue());
            s.getSolicitacaoAlteracaoPrograma().setNomeNovoPrograma((String)(obj[i++]));
            s.getSolicitacaoAlteracaoPrograma().setNomeAntigoPrograma((String)(obj[i++]));
            s.getIes().setId(((BigDecimal)obj[i++]).longValue());
            s.getIes().setNmPessoa((String)(obj[i++]));

            s.setDataSolicitacao((Date)(obj[i++]));
            s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[i++]);

            solicitacoes.add(s);
        }

        return solicitacoes;
    }

    /**
     * Responsável por recuperar as solicitações de mudança de curso
     *
     * @param idPrograma
     * @param idIes
     * @param tipoSolicitacao
     * @param idSituacoes
     * @return
     */
    public Collection<SolicitacaoCoordenador> findSolicitacoesMudancaCurso(Long idPrograma, Long idIes, Long tipoSolicitacao, long[] idSituacoes) {
        StringBuilder sql = new  StringBuilder(
                " select distinct solCoordenador.id_solicitacao, pessoaCoord.nm_pessoa as nomeCoord, solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO, solCoordenador.dh_solicitacao, ies.id_instituicao_ensino, pessoa.nm_pessoa, prog.id_programa, prog.nm_programa, prog.CD_PROGRAMA_PPG, area.nm_area_conhecimento, areaAv.nm_area_avaliacao, " +
                        " sit.ST_SOLICITACAO_ALTERACAO, solAltCurso.ID_SOL_ALTERACAO_CURSO, solAltCurso.nm_curso_origem, solAltCurso.nm_curso_destino, solAltCurso.DT_FUNCIONAMENTO_ORIGEM , solAltCurso.DT_FUNCIONAMENTO_DESTINO, " +
                        " grau.id_grau_academico, grau.nm_grau_academico, " +
                        " cursoPpg.id_curso, cursoPpg.nm_curso, cursoPpg.DT_FUNCIONAMENTO_PREVISTA "+
                        " from ppg_gestao.solicitacao_alteracao solCoordenador " +



                        " inner join ppg_online.docente docente on docente.id_docente = solCoordenador.id_relacionamento " +
                        " inner join corporativo.relacionamento_pessoa relPessoa on relPessoa.id_relacionamento = docente.id_docente " +
                        " inner join corporativo.papel_pessoa papelPessoa on papelPessoa.id_papel_pessoa = relPessoa.id_sub_papel " +
                        " inner join corporativo.pessoa pessoaCoord on pessoaCoord.id_pessoa = papelPessoa.id_pessoa "+
                        " inner join ppg_gestao.sol_alteracao_curso solAltCurso on solAltCurso.id_solicitacao = solCoordenador.id_solicitacao "+
                        " inner join curso.curso_ppg cursoPpg on cursoPpg.id_curso = solAltCurso.id_curso "+
                        " inner join curso.curso curso on cursoPpg.id_curso = curso.id_curso  "+
                        " inner join corporativo.grau_academico grau on cursoPpg.id_grau_academico = grau.id_grau_academico " +
                        " inner join ppg_gestao.tipo_sol_alteracao tipo on tipo.ID_TP_SOL_ALTERACAO = solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO "+



                        " inner join ppg_gestao.programa_instituicao_ensino pIes on pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solCoordenador.ID_PROGRAMA_INSTITUICAO_ENSINO "+
                        " inner join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.ID_INSTITUICAO_ENSINO "+
                        " inner join corporativo.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino "+
                        " inner join ppg_gestao.PROGRAMA_PPG prog on prog.id_programa = pIes.id_programa "+
                        " inner join corporativo.area_conhecimento area on area.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL " +
                        " inner join corporativo.area_avaliacao areaAv on area.id_area_avaliacao = areaAv.id_area_avaliacao "+
                        " inner join ppg_gestao.sol_alteracao_situacao sit on sit.id_solicitacao = solCoordenador.id_solicitacao " +
                        " inner join "+

                        " ( "+
                        " select max(subSolicitacao.ID_SOL_ALTERACAO_SITUACAO) as id, subSolicitacao.id_solicitacao as id_solicitacao "+
                        " from ppg_gestao.sol_alteracao_situacao subSolicitacao "+
                        " group by subSolicitacao.id_solicitacao "+
                        " ) subsit on (subsit.id = sit.id_sol_alteracao_situacao ) "+
                        " where 1 = 1 ");

        if( ! ValidatorUtil.isEmpty(idPrograma)) {
            sql.append(" and prog.id_programa = :idPrograma ");
        }


        if( ! ValidatorUtil.isEmpty(idIes)) {
            sql.append(" and ies.id_instituicao_ensino = :idIes ");
        }

        if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
            sql.append("and solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO = :tipoSolicitacao");
        }

        if( ! ValidatorUtil.isEmpty(idSituacoes) ) {
            sql.append(" and sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
        }


        Query q = getEntityManager().createNativeQuery(sql.toString());


        if( ! ValidatorUtil.isEmpty(idPrograma)) {
            q.setParameter("idPrograma", idPrograma);
        }

        if( ! ValidatorUtil.isEmpty(idIes)) {
            q.setParameter("idIes", idIes);
        }

        if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
            q.setParameter("tipoSolicitacao", tipoSolicitacao);
        }


        @SuppressWarnings("unchecked")
        List<Object> lista = q.getResultList();

        HashMap<Long, SolicitacaoCoordenador> solicitacoes = new HashMap<Long,SolicitacaoCoordenador>();

        for(int i = 0; i < lista.size(); i++) {

            Object[] obj = (Object[])lista.get(i);

            int j = 0;

            long idSolicitacao = ((BigDecimal)obj[j++]).longValue();

            SolicitacaoCoordenador solCoordenador = null;

            if(solicitacoes.containsKey(idSolicitacao)) {
                solCoordenador = solicitacoes.get(idSolicitacao);
            } else {
                solCoordenador = new SolicitacaoCoordenador();
                solCoordenador.setPrograma(new Programa());
                solCoordenador.getPrograma().setAreaConhecimento(new AreaConhecimento());
                solCoordenador.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
                solCoordenador.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
                solCoordenador.setStatus(new StatusSolicitacao(-1));
                solCoordenador.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
                solCoordenador.setIes(new InstituicaoEnsino());
                solCoordenador.setTipo(new TipoSolicitacao());
                solCoordenador.setId(idSolicitacao);
                solCoordenador.setSituacao(new HistoricoSolicitacao());
                solicitacoes.put(idSolicitacao, solCoordenador);

            }

            SolicitacaoAlteracaoCurso solAltCurso = new SolicitacaoAlteracaoCurso();
            solAltCurso.setCurso(new Curso());

            solCoordenador.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
            solCoordenador.getTipo().setId(((BigDecimal)obj[j++]).longValue());
            solCoordenador.setDataSolicitacao((Date)obj[j++]);
            solCoordenador.getIes().setId(((BigDecimal)obj[j++]).longValue());
            solCoordenador.getIes().setNmPessoa((String)obj[j++]);
            solCoordenador.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
            solCoordenador.getPrograma().setNome((String)obj[j++]);
            solCoordenador.getPrograma().setCodigo((((String)obj[j++])));
            solCoordenador.getPrograma().getAreaConhecimento().setNome((String)obj[j++]);
            solCoordenador.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)obj[j++]);
            Integer idSituacao = ((BigDecimal)obj[j++]).intValue();
            solCoordenador.getStatus().setStatus(idSituacao);
            solCoordenador.getSituacao().setStatus(idSituacao);

            solAltCurso.setId(((BigDecimal)obj[j++]).longValue());
            solAltCurso.setNomeAntigoCurso((String)obj[j++]);
            solAltCurso.setNomeNovoCurso((String)obj[j++]);
            solAltCurso.setAntigaDataFuncionamento((Date)obj[j++]);
            solAltCurso.setNovaDataFuncionamento((Date)obj[j++]);
            solAltCurso.getCurso().getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
            solAltCurso.getCurso().getGrauAcademico().setNome((String)obj[j++]);
            solAltCurso.getCurso().setId(((BigDecimal)obj[j++]).longValue());
            solAltCurso.getCurso().setNome((String)obj[j++]);
            solAltCurso.getCurso().setInicioFuncionamento((Date)obj[j++]);

            if( ! solCoordenador.getSolicitacaoAlteracaoCurso().contains(solAltCurso)) {
                solCoordenador.getSolicitacaoAlteracaoCurso().add(solAltCurso);
            }



        }

        return solicitacoes.values();
    }

    /**
     * Responsável por recuperar as solicitações de mudança de nome e programa de um curso
     *
     * @param idPrograma
     * @param idAreaAvaliacao
     * @param idIes
     * @param tipoSolicitacao
     * @param idSituacoes
     * @param dataInicial
     * @param dataFinal
     * @param paginacao
     * @return
     */
    public Collection<SolicitacaoCoordenador> findSolicitacoesMudancaNomeDataProgramaCurso(Long idPrograma, Long idAreaAvaliacao, Long idIes, Long tipoSolicitacao, long[] idSituacoes, Date dataInicial, Date dataFinal, PaginacaoListagem paginacao) {

        boolean wherePeriodo = (dataInicial != null && dataFinal != null ? true : false);


        String select = " select distinct solCoordenador.id_solicitacao, solCoordenador.nr_solicitacao, solCoordenador.an_solicitacao, solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, solCoordenador.dh_solicitacao, " +
                " ies.id_instituicao_ensino, pessoa.nm_pessoa, prog.id_programa, prog.nm_programa, "  +
                " prog.CD_PROGRAMA_PPG, area.nm_area_conhecimento, areaAv.nm_area_avaliacao, " +
                " sit.ST_SOLICITACAO_ALTERACAO, solAltCurso.id_sol_alteracao_curso, solAltCurso.nm_curso_destino, solAltCurso.dt_funcionamento_destino, " +
                " grau.id_grau_academico, grau.nm_grau_academico, " +
                " cursoPpg.id_curso, cursoPpg.nm_curso, cursoPpg.DT_FUNCIONAMENTO_PREVISTA, "+
                " solAltProg.id_solicitacao_alt_programa, solAltProg.nm_programa_destino, solAltProg.nm_programa_origem ";

        StringBuilder sql = new  StringBuilder (

                " from ppg_gestao.solicitacao_alteracao solCoordenador "+
                        " left join ppg_gestao.sol_alteracao_programa solAltProg on solAltProg.id_solicitacao = solCoordenador.id_solicitacao "+
                        " left join ppg_gestao.sol_alteracao_curso solAltCurso on solAltCurso.id_solicitacao = solCoordenador.id_solicitacao " +
                        " left join curso.curso_ppg cursoPpg on solAltCurso.id_curso = cursoPpg.id_curso " +
                        " left join curso.curso curso on cursoPpg.id_curso = curso.id_curso " +
                        " left join corporativo.grau_academico grau on cursoPpg.id_grau_academico = grau.id_grau_academico "+
                        " inner join ppg_gestao.tipo_sol_alteracao tipo on tipo.ID_TP_SOL_ALTERACAO = solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO "+
                        " inner join corporativo.relacionamento_programa_ies coord on coord.id_relacionamento_programa_ies = solCoordenador.id_relacionamento_programa_ies "+

                        " INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON " +
                        "	(rel_pessoa.id_relacionamento = coord.id_relacionamento) " +
                        " INNER JOIN corporativo.papel_pessoa super_papel ON " +
                        "	(super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +

                        " INNER JOIN ppg_gestao.programa_instituicao_ensino pIes ON " +
                        "	(coord.id_programa_snpg = pIes.id_programa AND super_papel.id_pessoa = pIes.ID_INSTITUICAO_ENSINO) " +

                        " inner join corporativo.instituicao_ensino ies on ies.id_instituicao_ensino = pIes.ID_INSTITUICAO_ENSINO " +
                        " inner join corporativo.pessoa pessoa on pessoa.id_pessoa = ies.id_instituicao_ensino " +
                        " inner join ppg_gestao.PROGRAMA_PPG prog on prog.id_programa = pIes.id_programa "+
                        " inner join corporativo.area_conhecimento area on area.id_area_conhecimento = prog.ID_AREA_CONHECIMENTO_ATUAL "+
                        " inner join corporativo.area_avaliacao areaAv on area.id_area_avaliacao = areaAv.id_area_avaliacao " +
                        " inner join ppg_gestao.sol_alteracao_situacao sit on sit.id_solicitacao = solCoordenador.id_solicitacao "+
                        " inner join " +

                        " ( "+
                        " select max(subSolicitacao.ID_SOL_ALTERACAO_SITUACAO) as id, subSolicitacao.id_solicitacao as id_solicitacao "+
                        " from ppg_gestao.sol_alteracao_situacao subSolicitacao "+
                        " group by subSolicitacao.id_solicitacao "+
                        " ) subsit on (subsit.id = sit.ID_SOL_ALTERACAO_SITUACAO ) "+
                        " where solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO in (3,4,5)   ");

        if( ! ValidatorUtil.isEmpty(idPrograma)) {
            sql.append(" and prog.id_programa = :idPrograma ");
        }

        if( ! ValidatorUtil.isEmpty(idAreaAvaliacao)) {
            sql.append(" and areaAv.id_area_avaliacao = :idAreaAvaliacao ");
        }


        if( ! ValidatorUtil.isEmpty(idIes)) {
            sql.append(" and ies.id_instituicao_ensino = :idIes ");
        }

        if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
            sql.append("and solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO = :tipoSolicitacao");
        }

        if( ! ValidatorUtil.isEmpty(idSituacoes) ) {
            sql.append(" and sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
        }

        if(wherePeriodo)
            sql.append(" AND solCoordenador.dh_solicitacao BETWEEN :dataInicial AND :dataFinal ");


        sql.append(" order by solCoordenador.ID_TIPO_SOLICITACAO_ALTERACAO asc ");
        Query q = getEntityManager().createNativeQuery(select + sql.toString());


        if( ! ValidatorUtil.isEmpty(idPrograma)) {
            q.setParameter("idPrograma", idPrograma);
        }

        if( ! ValidatorUtil.isEmpty(idAreaAvaliacao)) {
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
        }

        if( ! ValidatorUtil.isEmpty(idIes)) {
            q.setParameter("idIes", idIes);
        }

        if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
            q.setParameter("tipoSolicitacao", tipoSolicitacao);
        }

        if(wherePeriodo){
            q.setParameter("dataInicial", dataInicial, TemporalType.DATE);
            q.setParameter("dataFinal", dataFinal, TemporalType.DATE);
        }


        if(paginacao != null) {
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(solCoordenador.id_solicitacao) " + sql);

            if( ! ValidatorUtil.isEmpty(idSituacoes) ) {
                sql.append(" and sit.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
            }

            if( ! ValidatorUtil.isEmpty(tipoSolicitacao)) {
                count.setParameter("tipoSolicitacao", tipoSolicitacao);
            }

            if( ! ValidatorUtil.isEmpty(idIes)) {
                count.setParameter("idIes", idIes);
            }

            if( ! ValidatorUtil.isEmpty(idPrograma)) {
                count.setParameter("idPrograma", idPrograma);
            }

            if(wherePeriodo){
                count.setParameter("dataInicial", dataInicial, TemporalType.DATE);
                count.setParameter("dataFinal", dataFinal, TemporalType.DATE);
            }

            paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }


        @SuppressWarnings("unchecked")
        List<Object> lista = q.getResultList();

        HashMap<Long, SolicitacaoCoordenador> solicitacoes = new HashMap<Long,SolicitacaoCoordenador>();

        for(int i = 0; i < lista.size(); i++) {

            Object[] obj = (Object[])lista.get(i);

            int j = 0;

            long idSolicitacao = ((BigDecimal)obj[j++]).longValue();

            SolicitacaoCoordenador solCoordenador = null;

            if(solicitacoes.containsKey(idSolicitacao)) {
                solCoordenador = solicitacoes.get(idSolicitacao);
            } else {
                solCoordenador = new SolicitacaoCoordenador();
                solCoordenador.setPrograma(new Programa());
                solCoordenador.getPrograma().setAreaConhecimento(new AreaConhecimento());
                solCoordenador.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
                solCoordenador.setSolicitacaoAlteracaoPrograma(new SolicitacaoAlteracaoPrograma());
                solCoordenador.setStatus(new StatusSolicitacao(-1));
                solCoordenador.setSolicitacaoAlteracaoCurso(new ArrayList<SolicitacaoAlteracaoCurso>());
                solCoordenador.setIes(new InstituicaoEnsino());
                solCoordenador.setTipo(new TipoSolicitacao());


                solCoordenador.setId(idSolicitacao);
                solicitacoes.put(idSolicitacao, solCoordenador);

            }

            SolicitacaoAlteracaoCurso solAltCurso = new SolicitacaoAlteracaoCurso();
            solAltCurso.setCurso(new Curso());

            solCoordenador.setNumero(((BigDecimal)obj[j++]).longValue());
            solCoordenador.setAno(((BigDecimal)obj[j++]).intValue());

            solCoordenador.getTipo().setId(((BigDecimal)obj[j++]).longValue());
            solCoordenador.getTipo().setDescricao(((String)obj[j++]));
            solCoordenador.setDataSolicitacao((Date)obj[j++]);
            solCoordenador.getIes().setId(((BigDecimal)obj[j++]).longValue());
            solCoordenador.getIes().setNmPessoa((String)obj[j++]);
            solCoordenador.getPrograma().setId(((BigDecimal)obj[j++]).longValue());
            solCoordenador.getPrograma().setNome((String)obj[j++]);
            solCoordenador.getPrograma().setCodigo((obj[j++]).toString());
            solCoordenador.getPrograma().getAreaConhecimento().setNome((String)obj[j++]);
            solCoordenador.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)obj[j++]);
            solCoordenador.getStatus().setStatus(((BigDecimal)obj[j++]).intValue());


            if(solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO || solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO){
                solAltCurso.setId(((BigDecimal)obj[j++]).longValue());
                solAltCurso.setNomeNovoCurso((String)obj[j++]);
                solAltCurso.setNovaDataFuncionamento((Date)obj[j++]);
                solAltCurso.getCurso().getGrauAcademico().setId(((BigDecimal)obj[j++]).longValue());
                solAltCurso.getCurso().getGrauAcademico().setNome((String)obj[j++]);
                solAltCurso.getCurso().setId(((BigDecimal)obj[j++]).longValue());
                solAltCurso.getCurso().setNome((String)obj[j++]);
                solAltCurso.getCurso().setInicioFuncionamento((Date)obj[j++]);
            } else {
                j+=8;
            }

            if(solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_PROGRAMA) {
                solCoordenador.getSolicitacaoAlteracaoPrograma().setId(((BigDecimal)obj[j++]).longValue());
                solCoordenador.getSolicitacaoAlteracaoPrograma().setNomeNovoPrograma((String)(obj[j++]));
                solCoordenador.getSolicitacaoAlteracaoPrograma().setNomeAntigoPrograma((String)(obj[j++]));
            }

            if((solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO || solCoordenador.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) &&
                    ! solCoordenador.getSolicitacaoAlteracaoCurso().contains(solAltCurso)) {
                solCoordenador.getSolicitacaoAlteracaoCurso().add(solAltCurso);
            }
        }

        return solicitacoes.values();
    }

    /**
     * Recupera a quantidade de solicitações de mudaça de nome de programa ou curso para o
     * coordenador de area homologar
     *
     * @param idAreaAvaliacao
     * @param tipoSolicitacao
     * @param idSituacao
     * @return
     */
    public long qtdSolicitacoesHomologacaoMudancaNomeProgramaCursoCoordenadorArea(Long idAreaAvaliacao, Long tipoSolicitacao, Integer idSituacao) {

        StringBuilder sql = null;

        if(tipoSolicitacao == TipoSolicitacao.MUDANCA_NOME_PROGRAMA || tipoSolicitacao == TipoSolicitacao.MUDANCA_MODALIDADE) {
            sql = new  StringBuilder (
                    " SELECT count (DISTINCT solCoordenador.id_solicitacao) " +
                            " FROM   ppg_gestao.solicitacao_alteracao solCoordenador  " +
                            "        inner join ppg_gestao.sol_alteracao_programa solAltProg     ON solAltProg.id_solicitacao = solCoordenador.id_solicitacao " +
                            "        inner join ppg_gestao.tipo_sol_alteracao tipo    ON tipo.id_tp_sol_alteracao =   solCoordenador.id_tipo_solicitacao_alteracao " +
                            "        inner join ppg_gestao.programa_ppg prog        ON prog.id_programa = solAltProg.id_programa  " +
                            "        inner join corporativo.area_conhecimento area       ON area.id_area_conhecimento = prog.id_area_conhecimento_atual " +
                            "        inner join corporativo.area_avaliacao areaAv      ON area.id_area_avaliacao = areaAv.id_area_avaliacao  " +
                            "        inner join ppg_gestao.sol_alteracao_situacao sit       ON sit.id_sol_alteracao_situacao =     solCoordenador.id_sol_alt_situacao_atual " +
                            " WHERE  areaAv.id_area_avaliacao = :idAreaAvaliacao  AND solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao  AND sit.st_solicitacao_alteracao = :idSituacao  "
            );
        } else {
            sql = new  StringBuilder (
                    " SELECT count (DISTINCT solCoordenador.id_solicitacao) " +
                            " FROM   ppg_gestao.solicitacao_alteracao solCoordenador " +
                            "       inner join ppg_gestao.sol_alteracao_curso solAltCurso     ON solAltCurso.id_solicitacao = solCoordenador.id_solicitacao " +
                            "      inner join curso.curso_ppg cursoPpg   ON solAltCurso.id_curso = cursoPpg.id_curso  " +
                            "      inner join curso.curso curso  ON cursoPpg.id_curso = curso.id_curso        " +
                            "      inner join ppg_gestao.tipo_sol_alteracao tipo    ON tipo.id_tp_sol_alteracao =   solCoordenador.id_tipo_solicitacao_alteracao " +
                            "      inner join ppg_gestao.programa_ppg prog        ON prog.id_programa = cursoppg.id_programa  " +
                            "      inner join corporativo.area_conhecimento area       ON area.id_area_conhecimento = prog.id_area_conhecimento_atual " +
                            "      inner join corporativo.area_avaliacao areaAv      ON area.id_area_avaliacao = areaAv.id_area_avaliacao  " +
                            "      inner join ppg_gestao.sol_alteracao_situacao sit       ON sit.id_sol_alteracao_situacao =     solCoordenador.id_sol_alt_situacao_atual " +
                            " WHERE areaAv.id_area_avaliacao = :idAreaAvaliacao " +
                            "      AND solCoordenador.id_tipo_solicitacao_alteracao = :tipoSolicitacao " +
                            "      AND sit.st_solicitacao_alteracao = :idSituacao  "

            );
        }

        Query q = getEntityManager().createNativeQuery(sql.toString());

        q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
        q.setParameter("tipoSolicitacao", tipoSolicitacao);
        q.setParameter("idSituacao", idSituacao);

        return ((BigDecimal)q.getSingleResult()).longValue();
    }



    public List<SolicitacaoCoordenador> findSolicitacoesByTipoSolicitacao(long idTipoSolicitacao, long idIes, long idPrograma, long numero, long ano, long idAreaAvaliacao, long situacaoSolicitacao,
                                                                          Date dataInicio, Date dataFim, long idModalidade, PaginacaoListagem paginacao) {

        boolean whereIes = ValidatorUtil.isNotEmpty(idIes) ? true : false;
        boolean wherePrograma = ValidatorUtil.isNotEmpty(idPrograma) ? true : false;
        boolean whereNumero = ValidatorUtil.isNotEmpty(numero) ? true : false;
        boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
        boolean whereAreaAvaliacao = ValidatorUtil.isNotEmpty(idAreaAvaliacao) ? true : false;
        boolean whereSituacaoSolicitacao = ValidatorUtil.isNotEmpty(situacaoSolicitacao) ? true : false;
        boolean wherePeriodo = (ValidatorUtil.isNotEmpty(dataInicio) && ValidatorUtil.isNotEmpty(dataFim)) ? true : false;
        boolean whereModalidade = ValidatorUtil.isNotEmpty(idModalidade) ? true : false;

        String projecao = " SELECT sol.ID_SOLICITACAO, sol.NR_SOLICITACAO, sol.AN_SOLICITACAO, sol.DH_SOLICITACAO, " +
                " 	sit.ID_SOL_ALTERACAO_SITUACAO, sit.ST_SOLICITACAO_ALTERACAO, " +
                " 	progIes.ID_PROGRAMA_INSTITUICAO_ENSINO, ies.ID_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " +
                " 	p.ID_PROGRAMA, p.NM_PROGRAMA, areaC.ID_AREA_CONHECIMENTO, areaA.ID_AREA_AVALIACAO, areaA.NM_AREA_AVALIACAO, m.ID_PROGRAMA_MODALIDADE, m.NM_PROGRAMA_MODALIDADE ";

        String dados = " FROM PPG_GESTAO.SOLICITACAO_ALTERACAO sol " +
                " 	JOIN PPG_GESTAO.TIPO_SOL_ALTERACAO tipo ON tipo.ID_TP_SOL_ALTERACAO = sol.ID_TIPO_SOLICITACAO_ALTERACAO " +
                " 	JOIN PPG_GESTAO.SOL_ALTERACAO_SITUACAO sit ON sit.ID_SOL_ALTERACAO_SITUACAO = sol.ID_SOL_ALT_SITUACAO_ATUAL " +

                " 	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO progIes ON progIes.ID_PROGRAMA_INSTITUICAO_ENSINO = sol.ID_PROGRAMA_INSTITUICAO_ENSINO " +

                " 	JOIN PPG_GESTAO.PROGRAMA_PPG p ON p.ID_PROGRAMA = progIes.ID_PROGRAMA " +
                " 	JOIN CORPORATIVO.AREA_CONHECIMENTO areaC ON areaC.ID_AREA_CONHECIMENTO = p.ID_AREA_CONHECIMENTO_ATUAL " +
                " 	JOIN CORPORATIVO.AREA_AVALIACAO areaA ON areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO " +
                " 	JOIN PPG_GESTAO.PROGRAMA_MODALIDADE m ON m.ID_PROGRAMA_MODALIDADE = p.ID_PROGRAMA_MODALIDADE " +

                " 	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = progIes.ID_INSTITUICAO_ENSINO " +
                " 	JOIN CORPORATIVO.PESSOA pessoaIes ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +

                " 	JOIN CORPORATIVO.RELACIONAMENTO_PESSOA rel ON rel.ID_RELACIONAMENTO = sol.ID_RELACIONAMENTO " +
                " 	JOIN CORPORATIVO.PAPEL_PESSOA subPapel ON subPapel.ID_PAPEL_PESSOA = rel.ID_SUB_PAPEL " +
                " 	JOIN CORPORATIVO.PESSOA pessoaCoord ON pessoaCoord.ID_PESSOA = subPapel.ID_PESSOA ";

        String condicao = " WHERE progIes.IN_IES_PRINCIPAL = :principal " +
                " 	AND sol.ID_TIPO_SOLICITACAO_ALTERACAO = :idTipoSolicitacao ";

        if (whereIes)
            condicao += "	AND ies.ID_INSTITUICAO_ENSINO = :idIes ";

        if (wherePrograma)
            condicao += "	AND p.ID_PROGRAMA = :idPrograma ";

        if (whereNumero)
            condicao += " 	AND sol.NR_SOLICITACAO = :numero ";

        if (whereAno)
            condicao += " 	AND sol.AN_SOLICITACAO = :ano ";

        if (whereAreaAvaliacao)
            condicao += " 	AND areaA.ID_AREA_AVALIACAO = :idAreaAvaliacao ";

        if (whereSituacaoSolicitacao)
            condicao += " 	AND sit.ST_SOLICITACAO_ALTERACAO = :situacaoSolicitacao ";

        if (wherePeriodo)
            condicao += " 	AND sol.DH_SOLICITACAO BETWEEN :dataInicio AND :dataFim ";
        else if (ValidatorUtil.isNotEmpty(dataInicio))
            condicao += " 	AND sol.DH_SOLICITACAO >= :dataInicio ";
        else if (ValidatorUtil.isNotEmpty(dataFim))
            condicao += " 	AND sol.DH_SOLICITACAO <= :dataFim ";

        if (whereModalidade)
            condicao += " 	AND m.ID_PROGRAMA_MODALIDADE = :idModalidade ";

        String ordenacao = " ORDER BY sol.AN_SOLICITACAO, sol.NR_SOLICITACAO ";

        Query q = em.createNativeQuery(projecao + dados + condicao + ordenacao);

        q.setParameter("principal", Boolean.TRUE);
        q.setParameter("idTipoSolicitacao", idTipoSolicitacao);

        if (whereIes)
            q.setParameter("idIes", idIes);

        if (wherePrograma)
            q.setParameter("idPrograma", idPrograma);

        if (whereNumero)
            q.setParameter("numero", numero);

        if (whereAno)
            q.setParameter("ano", ano);

        if (whereAreaAvaliacao)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        if (whereSituacaoSolicitacao)
            q.setParameter("situacaoSolicitacao", situacaoSolicitacao);

        if (wherePeriodo) {
            q.setParameter("dataInicio", dataInicio);
            q.setParameter("dataFim", dataFim);
        } else if (ValidatorUtil.isNotEmpty(dataInicio))
            q.setParameter("dataInicio", dataInicio);
        else if (ValidatorUtil.isNotEmpty(dataFim))
            q.setParameter("dataFim", dataFim);

        if (whereModalidade)
            q.setParameter("idModalidade", idModalidade);

        if (paginacao != null) {
            Query count = em.createNativeQuery("SELECT COUNT(sol.ID_SOLICITACAO) " + dados + condicao + ordenacao);

            count.setParameter("principal", Boolean.TRUE);
            count.setParameter("idTipoSolicitacao", idTipoSolicitacao);

            if (whereIes)
                count.setParameter("idIes", idIes);

            if (wherePrograma)
                count.setParameter("idPrograma", idPrograma);

            if (whereNumero)
                count.setParameter("numero", numero);

            if (whereAno)
                count.setParameter("ano", ano);

            if (whereAreaAvaliacao)
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);

            if (whereSituacaoSolicitacao)
                count.setParameter("situacaoSolicitacao", situacaoSolicitacao);

            if (wherePeriodo) {
                count.setParameter("dataInicio", dataInicio);
                count.setParameter("dataFim", dataFim);
            } else if (ValidatorUtil.isNotEmpty(dataInicio))
                count.setParameter("dataInicio", dataInicio);
            else if (ValidatorUtil.isNotEmpty(dataFim))
                count.setParameter("dataFim", dataFim);

            if (whereModalidade)
                count.setParameter("idModalidade", idModalidade);

            paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> resultado = q.getResultList();

        List<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

        for (Object[] obj : resultado) {
            int i = 0;

            SolicitacaoCoordenador s = new SolicitacaoCoordenador(parseLong(obj[i++]));
            s.setNumero(parseLong(obj[i++]));
            s.setAno(parseInteger(obj[i++]));
            s.setDataSolicitacao(parseDate(obj[i++]));

            s.setSituacao(new HistoricoSolicitacao(parseLong(obj[i++])));
            s.getSituacao().setStatus(parseInteger(obj[i++]));
            s.setStatus(new StatusSolicitacao(s.getSituacao().getStatus()));

            s.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
            s.getProgramaInstituicaoEnsino().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
            s.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));

            s.setPrograma(new Programa(parseLong(obj[i++])));
            s.getPrograma().setNome(parseString(obj[i++]));
            s.getPrograma().setAreaConhecimento(new AreaConhecimento(parseLong(obj[i++])));
            s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao(parseLong(obj[i++])));
            s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome(parseString(obj[i++]));
            s.getPrograma().setModalidade(new ProgramaModalidade(parseLong(obj[i++])));
            s.getPrograma().getModalidade().setNome(parseString(obj[i++]));

            if (!solicitacoes.contains(s))
                solicitacoes.add(s);
        }

        return solicitacoes;
    }

    public boolean existeSolicitacaoPendente(long idPrograma) {
        return existeSolicitacaoByProgramaTipoSolicitacaoStatus(idPrograma, 0, false,
                new ArrayList<Integer>() {
                    {
                        add(StatusSolicitacao.RECUSADA);
                        add(StatusSolicitacao.PUBLICADA);
                        add(StatusSolicitacao.HOMOLOGADA);
                    }
                });
    }


    /**
     *
     */
    public Collection<SolicitacaoCoordenador> findGeralPaginacao(Long numero, Integer ano, List<InstituicaoEnsino> idIes, Long idPrograma, Long idAreaAvaliacao,
                                                                 Long idTipo, long[] idSituacoes, Date periodoInicial, Date periodoFinal, Long idModalidade,
                                                                 PaginacaoListagem paginacao) throws  Exception{
        boolean whereNumero = (numero != null && numero > 0 ? true : false);
        boolean whereAno = (ano != null && ano > 0 ? true : false);
        boolean whereIes = (idIes != null && idIes.size() > 0 ? true : false);
        boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
        boolean whereAreaAvaliacao = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
        boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
        boolean whereSituacao = (idSituacoes != null && idSituacoes.length > 0 ? true : false);
        boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
        boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);


        String select = "SELECT distinct  progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
                "programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, area.id_area_conhecimento, area.nm_area_conhecimento, areaAv.id_area_avaliacao, areaAv.nm_area_avaliacao, ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, " +
                "status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
                "solicitacao.dh_solicitacao," +

                "rel_pessoa.id_relacionamento," +
                "pessoaSolicitante.id_pessoa as idSolicitante, pessoaSolicitante.nm_pessoa as nomeSolicitante, tpPapelSolicitante.id_tipo_papel, tpPapelSolicitante.ds_tipo_papel, " +
                " ( " +
                "	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
                "	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
                "	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
                "	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " +
                " ) as dt_hom_pro_reitor ";



        String sql = "  FROM ppg_gestao.solicitacao_alteracao solicitacao " +
                     "  INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON   (rel_pessoa.id_relacionamento = solicitacao.id_relacionamento) " +
                     "  INNER JOIN corporativo.papel_pessoa super_papel ON  (super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
                     "  LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON   ( pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO ) " +
                "       INNER JOIN corporativo.papel_pessoa sub_papel ON    (sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
                "       INNER JOIN corporativo.pessoa pessoaSolicitante ON   (sub_papel.id_pessoa = pessoaSolicitante.id_pessoa) " +
                "       INNER JOIN corporativo.tipo_papel_pessoa tpPapelSolicitante on tpPapelSolicitante.id_tipo_papel = sub_papel.id_tipo_papel " +

                "       left join ppg_gestao.sol_cadastro_alteracao sol_alt_prog on sol_alt_prog.id_solicitacao = solicitacao.id_solicitacao and sol_alt_prog.cd_tipo_entidade = 1 " +
                "       left join ppg_gestao.sol_cadastro_alteracao sol_alt_curso on sol_alt_curso.id_solicitacao = solicitacao.id_solicitacao and sol_alt_curso.cd_tipo_entidade = 2 " +

                "       left join curso.curso_ppg curso_sol on curso_sol.ID_curso = sol_alt_curso.cd_entidade_id " +
                "       LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa or sol_alt_prog.cd_entidade_id = programa.id_programa or curso_sol.id_programa = programa.id_programa) " +

                "       LEFT JOIN PPG_GESTAO.programa_modalidade progModalidade ON   progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +
                "       LEFT JOIN corporativo.area_conhecimento area ON    programa.ID_AREA_CONHECIMENTO_ATUAL = area.ID_AREA_CONHECIMENTO " +
                "       LEFT JOIN corporativo.area_avaliacao areaAv ON    areaAv.id_area_avaliacao = area.id_area_avaliacao " +

                "       INNER JOIN corporativo.instituicao_ensino ies ON  super_papel.ID_PESSOA = ies.id_instituicao_ensino " +
                "       INNER JOIN corporativo.pessoa pessoa_ies ON   ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
                "       INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON     solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao " +
                "       INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
                "		inner join (" +
                "			SELECT sitInicial.ID_SOLICITACAO, sitInicial.ST_SOLICITACAO_ALTERACAO, pp.ID_TIPO_PAPEL " + 
                "           FROM ppg_gestao.sol_alteracao_situacao sitInicial " + 
                "           	inner join  (" +
                "					SELECT MIN(sit.DH_SITUACAO) as DH_SITUACAO, sit.ID_SOLICITACAO " + 
                "                 	FROM ppg_gestao.sol_alteracao_situacao sit GROUP BY sit.ID_SOLICITACAO) sit ON sit.ID_SOLICITACAO = sitInicial.ID_SOLICITACAO " + 
                "               inner join  corporativo.papel_pessoa pp ON pp.ID_PAPEL_PESSOA =  sitInicial.ID_PAPEL_PESSOA " + 
                "           WHERE sitInicial.DH_SITUACAO = sit.DH_SITUACAO) sitInicial ON sitInicial.id_solicitacao = solicitacao.id_solicitacao ";


        sql += "WHERE 1 = 1 ";

        if(whereNumero)
            sql += "AND solicitacao.nr_solicitacao = :numero ";


        if(whereAno)
            sql += "AND solicitacao.an_solicitacao = :ano ";

        if(whereIes)
            sql += "AND " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino", idIes);

        if(wherePrograma)
            sql += "AND programa.id_programa = :idPrograma ";


        if(whereAreaAvaliacao)
            sql += "AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";

        if(whereTipo) {

            if( idTipo == TipoSolicitacao.MUDANCA_NOME_PROGRAMA ) {
                sql += " AND ( sol_alt_prog.ID_SOL_CADASTRO_ALTERACAO is not null and sol_alt_curso.ID_SOL_CADASTRO_ALTERACAO is null ) ";
            } else if ( idTipo == TipoSolicitacao.MUDANCA_NOME_CURSO ) {
                sql += " AND ( sol_alt_prog.ID_SOL_CADASTRO_ALTERACAO is null and sol_alt_curso.ID_SOL_CADASTRO_ALTERACAO is not null ) ";
            } else {
                sql += " AND solicitacao.id_tipo_solicitacao_alteracao = :idTipo ";
            }

        }

        if( whereSituacao ) {
            sql += (" and status.ST_SOLICITACAO_ALTERACAO IN " + SQLUtil.gerarStringIn(idSituacoes) + " ");
        }

        if(whereModalidade) {
            sql+=" and progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
        }

        if(wherePeriodo){
            sql += "AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :periodoInicial AND :periodoFinal ";
        } else if(periodoInicial != null){
            sql += "AND :periodoInicial <= TRUNC(solicitacao.dh_solicitacao) ";
        } else if(periodoFinal !=null){
            sql += "AND TRUNC(solicitacao.dh_solicitacao) <= :periodoFinal ";
        }

        sql += "ORDER BY solicitacao.an_solicitacao DESC, solicitacao.dh_solicitacao , pessoa_ies.nm_pessoa, programa.nm_programa";

        Query q = getEntityManager().createNativeQuery(select+sql);
        q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);

        if(whereNumero)
            q.setParameter("numero", numero);

        if(whereAno)
            q.setParameter("ano", ano);

        if(wherePrograma)
            q.setParameter("idPrograma", idPrograma);

        if(whereAreaAvaliacao)
            q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

        if(whereTipo) {
            if(idTipo != TipoSolicitacao.MUDANCA_NOME_PROGRAMA && idTipo != TipoSolicitacao.MUDANCA_NOME_CURSO) {
                q.setParameter("idTipo", idTipo);
            }
        }


        if(wherePeriodo){
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        } else if(periodoInicial != null){
            q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
        } else if(periodoFinal !=null){
            q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
        }

        if(whereModalidade) {
            q.setParameter("idModalidade",  idModalidade);
        }

        if(paginacao != null){
            Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);

            if(whereNumero)
                count.setParameter("numero", numero);

            if(whereAno)
                count.setParameter("ano", ano);

            if(wherePrograma)
                count.setParameter("idPrograma", idPrograma);

            if(whereAreaAvaliacao)
                count.setParameter("idAreaAvaliacao", idAreaAvaliacao);

            if(whereTipo) {
                if (idTipo != TipoSolicitacao.MUDANCA_NOME_PROGRAMA && idTipo != TipoSolicitacao.MUDANCA_NOME_CURSO) {
                    count.setParameter("idTipo", idTipo);
                }
            }

            if(wherePeriodo){
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            } else if(periodoInicial != null){
                count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
            } else if(periodoFinal !=null){
                count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
            }

            if(whereModalidade) {
                count.setParameter("idModalidade",  idModalidade);
            }

            paginacao.setTotalRegistros(((BigDecimal)count.getSingleResult()).intValue());

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

        for(Object[] obj: lista){

            int j = 0;
            SolicitacaoCoordenador s = new SolicitacaoCoordenador();
            s.setPrograma(new Programa());
            s.getPrograma().setAreaConhecimento(new AreaConhecimento());
            s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
            s.setIes(new InstituicaoEnsino());


            s.getPrograma().setModalidade(new ProgramaModalidade());

            Object idProgModalidade = (obj[j++]);
            Object 	nomeModalidade =  obj[j++];
            if(idProgModalidade != null) {

                s.getPrograma().getModalidade().setId(((BigDecimal) idProgModalidade).longValue());
                s.getPrograma().getModalidade().setNome(nomeModalidade.toString());
            }


            s.setId(((BigDecimal)obj[j++]).longValue());
            s.setNumero(((BigDecimal)obj[j++]).longValue());
            s.setAno(((BigDecimal)obj[j++]).intValue());



            Object idProg = (obj[j++]);
            Object nomeProg = (obj[j++]);
            Object 	codProg =  obj[j++];
            if(idProg != null){
                s.getPrograma().setId(((BigDecimal) idProg).longValue());
                s.getPrograma().setNome(nomeProg.toString());
                s.getPrograma().setCodigo(codProg.toString());
            }


            Object idAreaConhecimento = (obj[j++]);
            Object nomeAreaConhecimento = (obj[j++]);
            Object idAreaAv = (obj[j++]);
            Object nomeAreaAv = (obj[j++]);
            if(idAreaConhecimento != null) {
                s.getPrograma().getAreaConhecimento().setId(((BigDecimal)idAreaConhecimento).longValue());
                s.getPrograma().getAreaConhecimento().setNome((String)nomeAreaConhecimento);
                s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal)idAreaAv).longValue());
                s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String)nomeAreaAv);
            }

            s.getIes().setId(((BigDecimal)obj[j++]).longValue());
            s.getIes().setNmPessoa((String)obj[j++]);
            s.setStatus(new StatusSolicitacao(((BigDecimal)obj[j++]).intValue()));
            s.setTipo(((BigDecimal)obj[j++]).longValue());
            s.getTipo().setDescricao((String)obj[j++]);

            s.setDataSolicitacao((Date)obj[j++]);

            Long idRelacionamentoSolicitante = ((BigDecimal)obj[j++]).longValue();
            s.setRelacionamento(new RelacionamentoPessoa());
            s.getRelacionamento().setSubPapel(new PapelPessoa());
            s.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
            s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
            s.getRelacionamento().setId(idRelacionamentoSolicitante);
            s.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal)obj[j++]).longValue());
            s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String)obj[j++]);
            s.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal)obj[j++]).longValue());
            s.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String)obj[j++]);

            s.setDataHomologacaoProReitor(parseDate(obj[j++]));


            if( ! solicitacoes.contains(s)) {
                solicitacoes.add(s);
            }

        }

        return solicitacoes;

    }


    public Collection<SolicitacaoCoordenador> findGeralAutorizacao(Long numero, Integer ano, List<InstituicaoEnsino> idIes, Long idPrograma, Long idAreaAvaliacao,
            Long idTipo, Date periodoInicial, Date periodoFinal, Long idModalidade,
            PaginacaoListagem paginacao) throws  Exception{
    	
		boolean whereNumero = (numero != null && numero > 0 ? true : false);
		boolean whereAno = (ano != null && ano > 0 ? true : false);
		boolean whereIes = (idIes != null && idIes.size() > 0 ? true : false);
		boolean wherePrograma = (idPrograma != null && idPrograma > 0 ? true : false);
		boolean whereAreaAvaliacao = (idAreaAvaliacao != null && idAreaAvaliacao > 0 ? true : false);
		boolean whereTipo = (idTipo != null && idTipo > 0 ? true : false);
		boolean wherePeriodo = (periodoInicial != null && periodoFinal != null ? true : false);
		boolean whereModalidade = (idModalidade != null && idModalidade > 0 ? true : false);

		String select = "SELECT distinct  progModalidade.ID_PROGRAMA_MODALIDADE, progModalidade.NM_PROGRAMA_MODALIDADE, solicitacao.id_solicitacao, solicitacao.nr_solicitacao, solicitacao.an_solicitacao, " +
				"programa.id_programa, programa.nm_programa, programa.cd_programa_ppg, area.id_area_conhecimento, area.nm_area_conhecimento, areaAv.id_area_avaliacao, areaAv.nm_area_avaliacao, ies.id_instituicao_ensino, pessoa_ies.nm_pessoa, " +
				"status.ST_SOLICITACAO_ALTERACAO, solicitacao.ID_TIPO_SOLICITACAO_ALTERACAO, tipo.DS_TIPO_SOLICITACAO_ALTERACAO, " +
				"solicitacao.dh_solicitacao," +

				"rel_pessoa.id_relacionamento," +
				"pessoaSolicitante.id_pessoa as idSolicitante, pessoaSolicitante.nm_pessoa as nomeSolicitante, tpPapelSolicitante.id_tipo_papel, tpPapelSolicitante.ds_tipo_papel, " +
				" ( " + "	SELECT MAX(sit_sol.dh_situacao) as max_dt_homolog " +
				"	FROM ppg_gestao.sol_alteracao_situacao sit_sol " +
				"	WHERE sit_sol.id_solicitacao = solicitacao.id_solicitacao " +
				"	AND sit_sol.ST_SOLICITACAO_ALTERACAO = :autorizado " + " ) as dt_hom_pro_reitor ";

		String sql = "  FROM ppg_gestao.solicitacao_alteracao solicitacao " +
				"  INNER JOIN corporativo.relacionamento_pessoa rel_pessoa ON   (rel_pessoa.id_relacionamento = solicitacao.id_relacionamento) " +
				"  INNER JOIN corporativo.papel_pessoa super_papel ON  (super_papel.id_papel_pessoa = rel_pessoa.id_super_papel) " +
				"  LEFT JOIN ppg_gestao.programa_instituicao_ensino pIes ON   ( pIes.ID_PROGRAMA_INSTITUICAO_ENSINO = solicitacao.ID_PROGRAMA_INSTITUICAO_ENSINO ) " +
				"       INNER JOIN corporativo.papel_pessoa sub_papel ON    (sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel) " +
				"       INNER JOIN corporativo.pessoa pessoaSolicitante ON   (sub_papel.id_pessoa = pessoaSolicitante.id_pessoa) " +
				"       INNER JOIN corporativo.tipo_papel_pessoa tpPapelSolicitante on tpPapelSolicitante.id_tipo_papel = sub_papel.id_tipo_papel " +

				"       left join ppg_gestao.sol_cadastro_alteracao sol_alt_prog on sol_alt_prog.id_solicitacao = solicitacao.id_solicitacao and sol_alt_prog.cd_tipo_entidade = 1 " +
				"       left join ppg_gestao.sol_cadastro_alteracao sol_alt_curso on sol_alt_curso.id_solicitacao = solicitacao.id_solicitacao and sol_alt_curso.cd_tipo_entidade = 2 " +

				"       left join curso.curso_ppg curso_sol on curso_sol.ID_curso = sol_alt_curso.cd_entidade_id " +
				"       LEFT JOIN ppg_gestao.programa_ppg programa ON ( pIes.id_programa = programa.id_programa or sol_alt_prog.cd_entidade_id = programa.id_programa or curso_sol.id_programa = programa.id_programa) " +

				"       LEFT JOIN PPG_GESTAO.programa_modalidade progModalidade ON   progModalidade.ID_PROGRAMA_MODALIDADE = programa.id_programa_modalidade " +
				"       LEFT JOIN corporativo.area_conhecimento area ON    programa.ID_AREA_CONHECIMENTO_ATUAL = area.ID_AREA_CONHECIMENTO " +
				"       LEFT JOIN corporativo.area_avaliacao areaAv ON    areaAv.id_area_avaliacao = area.id_area_avaliacao " +

				"       INNER JOIN corporativo.instituicao_ensino ies ON  super_papel.ID_PESSOA = ies.id_instituicao_ensino " +
				"       INNER JOIN corporativo.pessoa pessoa_ies ON   ies.id_instituicao_ensino = pessoa_ies.id_pessoa " +
				"       INNER JOIN ppg_gestao.tipo_sol_alteracao tipo ON     solicitacao.id_tipo_solicitacao_alteracao = tipo.id_tp_sol_alteracao " +
				"       INNER JOIN ppg_gestao.sol_alteracao_situacao status on status.ID_SOL_ALTERACAO_SITUACAO = solicitacao.ID_SOL_ALT_SITUACAO_ATUAL " +
				"		inner join (" +
				"			SELECT sitInicial.ID_SOLICITACAO, sitInicial.ST_SOLICITACAO_ALTERACAO, pp.ID_TIPO_PAPEL " +
				"           FROM ppg_gestao.sol_alteracao_situacao sitInicial " + "           	inner join  (" +
				"					SELECT MIN(sit.DH_SITUACAO) as DH_SITUACAO, sit.ID_SOLICITACAO " +
				"                 	FROM ppg_gestao.sol_alteracao_situacao sit GROUP BY sit.ID_SOLICITACAO) sit ON sit.ID_SOLICITACAO = sitInicial.ID_SOLICITACAO " +
				"               inner join  corporativo.papel_pessoa pp ON pp.ID_PAPEL_PESSOA =  sitInicial.ID_PAPEL_PESSOA " +
				"           WHERE sitInicial.DH_SITUACAO = sit.DH_SITUACAO) sitInicial ON sitInicial.id_solicitacao = solicitacao.id_solicitacao ";

		sql += "WHERE 1 = 1 ";

		if (whereNumero)
			sql += "AND solicitacao.nr_solicitacao = :numero ";

		if (whereAno)
			sql += "AND solicitacao.an_solicitacao = :ano ";

		if (whereIes)
			sql += "AND " + SQLUtil.gerarStringInPersistDB("ies.id_instituicao_ensino", idIes);

		if (wherePrograma)
			sql += "AND programa.id_programa = :idPrograma ";

		if (whereAreaAvaliacao)
			sql += "AND areaAv.id_area_avaliacao = :idAreaAvaliacao ";

		if (whereTipo) {

			if (idTipo == TipoSolicitacao.MUDANCA_NOME_PROGRAMA) {
				sql += " AND ( sol_alt_prog.ID_SOL_CADASTRO_ALTERACAO is not null and sol_alt_curso.ID_SOL_CADASTRO_ALTERACAO is null ) ";
			} else if (idTipo == TipoSolicitacao.MUDANCA_NOME_CURSO) {
				sql += " AND ( sol_alt_prog.ID_SOL_CADASTRO_ALTERACAO is null and sol_alt_curso.ID_SOL_CADASTRO_ALTERACAO is not null ) ";
			} else {
				sql += " AND solicitacao.id_tipo_solicitacao_alteracao = :idTipo ";
			}

		}

		sql += (" AND (status.ST_SOLICITACAO_ALTERACAO = :enviada " +
				"	OR (status.ST_SOLICITACAO_ALTERACAO = :retornada " + 
				" 		AND sitInicial.ST_SOLICITACAO_ALTERACAO = :autorizado " + 
				"  		AND sitInicial.id_tipo_papel = :papel)) ");

		if (whereModalidade) {
			sql += " and progModalidade.ID_PROGRAMA_MODALIDADE = :idModalidade ";
		}

		if (wherePeriodo) {
			sql += "AND TRUNC(solicitacao.dh_solicitacao) BETWEEN :periodoInicial AND :periodoFinal ";
		} else if (periodoInicial != null) {
			sql += "AND :periodoInicial <= TRUNC(solicitacao.dh_solicitacao) ";
		} else if (periodoFinal != null) {
			sql += "AND TRUNC(solicitacao.dh_solicitacao) <= :periodoFinal ";
		}

		sql += "ORDER BY solicitacao.an_solicitacao DESC, solicitacao.dh_solicitacao , pessoa_ies.nm_pessoa, programa.nm_programa";

		Query q = getEntityManager().createNativeQuery(select + sql);
		q.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);
		q.setParameter("enviada", StatusSolicitacao.ENVIADA);
		q.setParameter("retornada", StatusSolicitacao.RETORNADA);
		q.setParameter("papel", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);

		if (whereNumero)
			q.setParameter("numero", numero);

		if (whereAno)
			q.setParameter("ano", ano);

		if (wherePrograma)
			q.setParameter("idPrograma", idPrograma);

		if (whereAreaAvaliacao)
			q.setParameter("idAreaAvaliacao", idAreaAvaliacao);

		if (whereTipo) {
			if (idTipo != TipoSolicitacao.MUDANCA_NOME_PROGRAMA && idTipo != TipoSolicitacao.MUDANCA_NOME_CURSO) {
				q.setParameter("idTipo", idTipo);
			}
		}

		if (wherePeriodo) {
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		} else if (periodoInicial != null) {
			q.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
		} else if (periodoFinal != null) {
			q.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
		}

		if (whereModalidade) {
			q.setParameter("idModalidade", idModalidade);
		}

		if (paginacao != null) {
			Query count = getEntityManager()
					.createNativeQuery("SELECT COUNT(DISTINCT(solicitacao.id_solicitacao)) " + sql);

			count.setParameter("autorizado", StatusSolicitacao.AUTORIZADA);
			count.setParameter("enviada", StatusSolicitacao.ENVIADA);
			count.setParameter("retornada", StatusSolicitacao.RETORNADA);
			count.setParameter("papel", TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR);
			
			if (whereNumero)
				count.setParameter("numero", numero);

			if (whereAno)
				count.setParameter("ano", ano);

			if (wherePrograma)
				count.setParameter("idPrograma", idPrograma);

			if (whereAreaAvaliacao)
				count.setParameter("idAreaAvaliacao", idAreaAvaliacao);

			if (whereTipo) {
				if (idTipo != TipoSolicitacao.MUDANCA_NOME_PROGRAMA && idTipo != TipoSolicitacao.MUDANCA_NOME_CURSO) {
					count.setParameter("idTipo", idTipo);
				}
			}

			if (wherePeriodo) {
				count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
				count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			} else if (periodoInicial != null) {
				count.setParameter("periodoInicial", periodoInicial, TemporalType.DATE);
			} else if (periodoFinal != null) {
				count.setParameter("periodoFinal", periodoFinal, TemporalType.DATE);
			}

			if (whereModalidade) {
				count.setParameter("idModalidade", idModalidade);
			}

			paginacao.setTotalRegistros(((BigDecimal) count.getSingleResult()).intValue());

			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		Collection<SolicitacaoCoordenador> solicitacoes = new ArrayList<SolicitacaoCoordenador>();

		for (Object[] obj : lista) {

			int j = 0;
			SolicitacaoCoordenador s = new SolicitacaoCoordenador();
			s.setPrograma(new Programa());
			s.getPrograma().setAreaConhecimento(new AreaConhecimento());
			s.getPrograma().getAreaConhecimento().setAreaAvaliacao(new AreaAvaliacao());
			s.setIes(new InstituicaoEnsino());

			s.getPrograma().setModalidade(new ProgramaModalidade());

			Object idProgModalidade = (obj[j++]);
			Object nomeModalidade = obj[j++];
			if (idProgModalidade != null) {

				s.getPrograma().getModalidade().setId(((BigDecimal) idProgModalidade).longValue());
				s.getPrograma().getModalidade().setNome(nomeModalidade.toString());
			}

			s.setId(((BigDecimal) obj[j++]).longValue());
			s.setNumero(((BigDecimal) obj[j++]).longValue());
			s.setAno(((BigDecimal) obj[j++]).intValue());

			Object idProg = (obj[j++]);
			Object nomeProg = (obj[j++]);
			Object codProg = obj[j++];
			if (idProg != null) {
				s.getPrograma().setId(((BigDecimal) idProg).longValue());
				s.getPrograma().setNome(nomeProg.toString());
				s.getPrograma().setCodigo(codProg.toString());
			}

			Object idAreaConhecimento = (obj[j++]);
			Object nomeAreaConhecimento = (obj[j++]);
			Object idAreaAv = (obj[j++]);
			Object nomeAreaAv = (obj[j++]);
			if (idAreaConhecimento != null) {
				s.getPrograma().getAreaConhecimento().setId(((BigDecimal) idAreaConhecimento).longValue());
				s.getPrograma().getAreaConhecimento().setNome((String) nomeAreaConhecimento);
				s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setId(((BigDecimal) idAreaAv).longValue());
				s.getPrograma().getAreaConhecimento().getAreaAvaliacao().setNome((String) nomeAreaAv);
			}

			s.getIes().setId(((BigDecimal) obj[j++]).longValue());
			s.getIes().setNmPessoa((String) obj[j++]);
			s.setStatus(new StatusSolicitacao(((BigDecimal) obj[j++]).intValue()));
			s.setTipo(((BigDecimal) obj[j++]).longValue());
			s.getTipo().setDescricao((String) obj[j++]);

			s.setDataSolicitacao((Date) obj[j++]);

			Long idRelacionamentoSolicitante = ((BigDecimal) obj[j++]).longValue();
			s.setRelacionamento(new RelacionamentoPessoa());
			s.getRelacionamento().setSubPapel(new PapelPessoa());
			s.getRelacionamento().getSubPapel().setPessoa(new PessoaFisica());
			s.getRelacionamento().getSubPapel().setTipoPapel(new TipoPapelPessoa());
			s.getRelacionamento().setId(idRelacionamentoSolicitante);
			s.getRelacionamento().getSubPapel().getPessoa().setId(((BigDecimal) obj[j++]).longValue());
			s.getRelacionamento().getSubPapel().getPessoa().setNmPessoa((String) obj[j++]);
			s.getRelacionamento().getSubPapel().getTipoPapel().setId(((BigDecimal) obj[j++]).longValue());
			s.getRelacionamento().getSubPapel().getTipoPapel().setDescricao((String) obj[j++]);

			s.setDataHomologacaoProReitor(parseDate(obj[j++]));

			if (!solicitacoes.contains(s)) {
				solicitacoes.add(s);
			}

		}

		return solicitacoes;

	}

}