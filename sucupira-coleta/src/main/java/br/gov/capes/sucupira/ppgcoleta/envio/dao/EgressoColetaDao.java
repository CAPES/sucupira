package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

public class EgressoColetaDao extends GenericDao {


    public List<Egresso> findGeral(Integer ano, String nome, Long idNivel, Long idProgramaParam, PaginacaoListagem paginacao) {

        boolean whereAno = ValidatorUtil.isNotEmpty(ano) ? true : false;
        boolean whereNome = ValidatorUtil.isNotEmpty(nome) ? true : false;
        boolean whereIdNivel = ValidatorUtil.isNotEmpty(idNivel) ? true : false;
        boolean whereIdPrograma = ValidatorUtil.isNotEmpty(idProgramaParam) ? true : false;

        String select = " select distinct e.id_discente, e.id_egresso, e.id_programa, e.id_programa_instituicao_ensino, e.id_relacionamento, " +
                " e.AN_EGRESSO, pessoa.NM_PESSOA, p.id_pessoa_fisica, p.dt_nascimento, p.tp_genero,  grau.nm_grau_academico, " +
                " grau.id_grau_academico, pessoa_ies.nm_pessoa as nomeIes, pies.id_instituicao_ensino, " +
                " pais.nm_pais, pais.id_pais ";
        String sql =    " from ppg_online.egresso e " +
                " inner join CORPORATIVO.relacionamento_pessoa rel on rel.id_relacionamento = e.id_relacionamento " +
                " inner join CORPORATIVO.papel_pessoa pp on pp.id_papel_pessoa = rel.id_sub_papel " +
                " inner join CORPORATIVO.pessoa_fisica p on p.id_pessoa_fisica =  pp.id_pessoa " +
                " inner join CORPORATIVO.pessoa pessoa on p.id_pessoa_fisica =  pessoa.id_pessoa " +

                " inner join CORPORATIVO.pais pais on pais.id_pais =  pessoa.id_pais " +

                " inner join PPG_ONLINE.discente discente on discente.id_discente = e.id_discente " +
                " inner join CORPORATIVO.grau_academico grau on grau.id_grau_academico = discente.id_grau_academico " +
                " inner join ppg_gestao.programa_instituicao_ensino pies on pies.id_programa_instituicao_ensino = e.id_programa_instituicao_ensino " +
                " inner join corporativo.pessoa pessoa_ies on pessoa_ies.id_pessoa = pies.id_instituicao_ensino " +
                " WHERE 1 = 1 ";

        if (whereIdPrograma) {
            sql += " AND e.ID_PROGRAMA = :idProgramaParam ";
        }

        if (whereNome) {
            sql += " AND " + SQLUtil.gerarLikeSemAcentos("pessoa.NM_PESSOA", ":nome") + " ";
        }

        if (whereIdNivel) {
            sql += " AND discente.id_grau_academico = :idNivel ";
        }
        
        if(whereAno)
        	sql += "AND e.AN_EGRESSO <= :ano";
        
        sql += " ORDER BY pessoa.NM_PESSOA ";

        Query q = getEntityManager().createNativeQuery(select + sql);

        if (whereIdPrograma) {
            q.setParameter("idProgramaParam", idProgramaParam);
        }

        if (whereNome)
            q.setParameter("nome", "%" + nome.toUpperCase() + "%");

        if (whereIdNivel)
            q.setParameter("idNivel", idNivel);

        if(whereAno)
        	q.setParameter("ano", ano);
        	
        if (paginacao != null) {
            Query count = getEntityManager().createNativeQuery(" SELECT COUNT(DISTINCT e.id_discente) " + sql);

            if (whereAno)
                count.setParameter("ano", ano);

            if (whereIdPrograma) {
                count.setParameter("idProgramaParam", idProgramaParam);
            }

            if (whereNome)
                count.setParameter("nome", "%" + nome.toUpperCase() + "%");

            if (whereIdNivel)
                count.setParameter("idNivel", idNivel);

            paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));

            q.setFirstResult(paginacao.getFirstResult());
            q.setMaxResults(paginacao.getMaxResult());
        }

        List<Egresso> listaEgresso = new ArrayList<Egresso>();

        List<Object[]> lista = q.getResultList();
        for (Object[] obj : lista) {
            int i = 0 ;



            Long idDiscente = parseLong(obj[i++]);
            Long idEgresso = parseLong(obj[i++]);
            Long idPrograma = parseLong(obj[i++]);
            Long idProgIes = parseLong(obj[i++]);
            Long idRelPessoa = parseLong(obj[i++]);
            Integer anoEgresso = parseInteger(obj[i++]);
            String nmEgresso = parseString(obj[i++]);
            Long idPessoa = parseLong(obj[i++]);
            Date nasc = parseDate(obj[i++]);
            String sexo = parseString(obj[i++]);
            String nivelDiscente = parseString(obj[i++]);
            Long idGrauAcademico = parseLong(obj[i++]);
            String nmIes = parseString(obj[i++]);
            Long idIes = parseLong(obj[i++]);
            String nacionalidade = parseString(obj[i++]);
            Long idPaisNacionalidade = parseLong(obj[i++]);


            Egresso egresso = new Egresso();
            egresso.setId(idEgresso);

            egresso.getRelacionamentoPessoa().setId(idRelPessoa);
            egresso.getRelacionamentoPessoa().getSuperPapel().getPessoa().setNmPessoa(nmIes);
            egresso.getPessoa().setId(idPessoa);
            egresso.getPessoa().setNmPessoa(nmEgresso);
            egresso.getPessoa().setPais(new Pais());
            egresso.getPessoa().getPais().setNmPais(nacionalidade);
            egresso.getPessoa().getPais().setId(idPaisNacionalidade);
            ((PessoaFisica) egresso.getPessoa()).setDtNascimento(nasc);
            ((PessoaFisica) egresso.getPessoa()).setTpGenero(sexo);
            egresso.getPrograma().setId(idPrograma);
            egresso.setAno(anoEgresso);
            egresso.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
            egresso.getProgramaInstituicaoEnsino().setId(idProgIes);
            egresso.getProgramaInstituicaoEnsino().setInstituicaoEnsino( new InstituicaoEnsino(idIes));
            egresso.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(nmIes);
            egresso.getProgramaInstituicaoEnsino().setPrograma(new Programa());
            egresso.getProgramaInstituicaoEnsino().getPrograma().setId(idPrograma);
            egresso.setDiscente(new Discente(idDiscente));
            egresso.getDiscente().setGrauAcademico(new GrauAcademico());
            egresso.getDiscente().getGrauAcademico().setNome(nivelDiscente);
            egresso.getDiscente().getGrauAcademico().setId(idGrauAcademico);



            listaEgresso.add(egresso);
        }

        return listaEgresso;
    }



    public Map<Long,Long> getQuantidadeParticipacoesTurma(List<Long> idsEgresso, int anoBaseCalendario) {
        String sql = " SELECT dt.ID_EGRESSO,  count( distinct dt.id_turma ) " +
                " FROM ppg_online.docente_turma dt " +
                " JOIN ppg_online.turma turma ON turma.id_turma = dt.id_turma " +
                " WHERE " + SQLUtil.gerarStringIn("dt.ID_EGRESSO", idsEgresso) +
                " AND turma.an_turma = " + anoBaseCalendario +
        " GROUP BY  dt.ID_EGRESSO ";
        Query q = getEntityManager().createNativeQuery(sql);
        Map<Long,Long> mapaTotais = new HashMap<Long,Long>();
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista) {
            int i = 0;
            Long idEgresso = parseLong(obj[i++]);
            Long total = parseLong(obj[i++]);
            mapaTotais.put(idEgresso,total);
        }
        return mapaTotais;
    }


    public Map<Long,Long> getQuantidadeParticipacoesBancaExaminadora(List<Long> idsEgresso, int anoBaseCalendario) {
        String sql = " SELECT b.ID_EGRESSO,  count( distinct b.id_trabalho_conclusao ) " +
                " FROM ppg_online.banca_examinadora b " +
                " JOIN ppg_online.trabalho_conclusao t ON t.id_trabalho_conclusao = b.id_trabalho_conclusao " +
                " JOIN ppg_online.producao p ON p.ID_PRODUCAO_INTELECTUAL = T.ID_TRABALHO_CONCLUSAO " +
                " WHERE " + SQLUtil.gerarStringIn("b.ID_EGRESSO", idsEgresso) +
                " AND EXTRACT(YEAR FROM p.dt_producao) = " + anoBaseCalendario +
                " GROUP BY  b.ID_EGRESSO ";
        Query q = getEntityManager().createNativeQuery(sql);
        Map<Long,Long> mapaTotais = new HashMap<Long,Long>();
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista) {
            int i = 0;
            Long idEgresso = parseLong(obj[i++]);
            Long total = parseLong(obj[i++]);
            mapaTotais.put(idEgresso,total);
        }
        return mapaTotais;
    }

    public Map<Long,Long> getQuantidadeParticipacoesMembroProjeto(List<Long> idsEgresso, int anoBaseCalendario) {
        String sql =  " SELECT mp.ID_EGRESSO,  count( distinct proj.id_projeto_pesquisa ) " +
                      " FROM ppg_online.membro_projeto mp " +
                      " JOIN ppg_online.projeto_pesquisa proj ON proj.id_projeto_pesquisa = mp.id_projeto_pesquisa " +
                      " WHERE " + SQLUtil.gerarStringIn("mp.ID_EGRESSO", idsEgresso) +
                      " AND (extract(year from mp.dt_inicio) = " + anoBaseCalendario +
                      " OR (extract(year from mp.dt_inicio) <= " + anoBaseCalendario +
                      " AND (mp.DT_FIM IS NULL OR extract(year from mp.DT_FIM) >= " + anoBaseCalendario + ")))" +
                      " GROUP BY  mp.ID_EGRESSO ";
        Query q = getEntityManager().createNativeQuery(sql);
        Map<Long,Long> mapaTotais = new HashMap<Long,Long>();
        List<Object[]> lista = q.getResultList();
        for(Object[] obj : lista) {
            int i = 0;
            Long idEgresso = parseLong(obj[i++]);
            Long total = parseLong(obj[i++]);
            mapaTotais.put(idEgresso,total);
        }
        return mapaTotais;
    }

    public Map<Long,Long> getQuantidadeParticipacoesAutorProducao(List<Long> idsRelacionamento, int anoBaseCalendario, long idPrograma) {
        String sql =    " SELECT autor.ID_REL_AUTOR,  count( distinct autor.id_producao_intelectual ) " +
                        " FROM ppg_online.producao producao " +
                        " JOIN ppg_online.autor autor ON autor.id_producao_intelectual =  producao.ID_PRODUCAO_INTELECTUAL " +
                        " JOIN CORPORATIVO.relacionamento_pessoa rel_pessoa ON rel_pessoa.id_relacionamento = autor.ID_REL_AUTOR " +
                        " JOIN corporativo.papel_pessoa sub_papel on sub_papel.id_papel_pessoa = rel_pessoa.id_sub_papel " +
                        " JOIN corporativo.pessoa pess on pess.id_pessoa = sub_papel.id_pessoa " +
                        " WHERE producao.dh_exclusao IS NULL " +
                        " AND producao.id_tp_producao <> " + TipoProducao.TRABALHO_CONCLUSAO +
                        " AND producao.ID_PROGRAMA = :idPrograma " +
                        " AND " + SQLUtil.gerarStringIn("autor.ID_REL_AUTOR", idsRelacionamento) +
                        " AND EXTRACT(YEAR FROM dt_producao) = " + anoBaseCalendario +
                        " group by autor.ID_REL_AUTOR ";
        Query q = getEntityManager().createNativeQuery(sql);
        q.setParameter("idPrograma", idPrograma);
        
        Map<Long,Long> mapaTotais = new HashMap<Long,Long>();
        List<Object[]> lista = q.getResultList();
        
        for(Object[] obj : lista) {
            int i = 0;
            Long id = parseLong(obj[i++]);
            Long total = parseLong(obj[i++]);
            mapaTotais.put(id,total);
        }
        return mapaTotais;
    }






}