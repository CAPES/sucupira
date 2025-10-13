package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;

public class MinterDinterColetaDao extends GenericDao {
	
	public List<ProgramaMinterDinter> findByAnoProgramaIes(int ano, long idPrograma, long idInstituicaoEnsino){
		boolean whereInstituicaoEnsino = ValidatorUtil.isNotEmpty(idInstituicaoEnsino) ? true : false;

		String select =
				" SELECT " +
				" md.ID_MINTER_DINTER, md.ID_TIPO_MINTER_DINTER, md.CD_PROPOSTA, md.DT_INICIO, md.DT_FIM, md.TX_OBSERVACOES, " +
				" mdDetal.ID_MINTER_DINTER_DETALHAMENTO, mdDetal.NR_VAGA_PREVISTO, mdDetal.DT_INICIO_PREVISTO, mdDetal.DT_FIM_PREVISTO, " +
				" mdDetal.TX_PLANO_ACADEMICO, mdDetal.TX_INFRAESTRUTURA_RECEPTORA, mdDetal.TX_CRONOGRAMA_ATIVIDADE, " +
				" municipio.ID_MUNICIPIO, municipio.NM_MUNICIPIO, " +
				" uf.ID_UF, uf.NM_UF, uf.SG_UF, " +
				" coordProm.ID_MINTER_DINTER_COORD_PROMO, pessoaCoordProm.ID_PESSOA AS ID_PESSOA_PROM, pessoaCoordProm.NM_PESSOA AS NM_PESSOA_PROM, pessoaCoordProm.DS_IDENTIFICADOR_REGISTRADO AS DS_IDENTIFICADOR_PROM, " +
				" tpIdentCoordProm.ID_TIPO_IDENTIFICADOR as ID_TP_IDENTIFICADOR_PROM, tpIdentCoordProm.DS_TIPO_IDENTIFICADOR AS DS_TIPO_IDENTIFICADOR_PROM, " +
				" programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO, ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, " +
				" mdInstRecep.ID_MINTER_DINTER_INSTITUICAO, pessoaInstRecep.ID_PESSOA, pessoaInstRecep.NM_PESSOA, instIesRecep.CD_INSTITUICAO_CAPES, instIesRecep.SG_INSTITUICAO_ENSINO AS SG_IES_RECEP, " +
				" coordRecep.ID_MINTER_DINTER_COORD_RECEP, pessoaCoordRecep.ID_PESSOA AS ID_PESSOA_RECEP, pessoaCoordRecep.NM_PESSOA AS NM_PESSOA_RECEP, pessoaCoordRecep.DS_IDENTIFICADOR_REGISTRADO AS DS_IDENTIFICADOR_RECEP, " +
				" tpIdentCoordRecep.ID_TIPO_IDENTIFICADOR AS ID_TP_IDENTIFICADOR_RECEP, tpIdentCoordRecep.DS_TIPO_IDENTIFICADOR AS DS_TIPO_IDENTIFICADOR_RECEP ";
		
		String sql =
				" FROM PPG_GESTAO.MINTER_DINTER md " +
				" 	LEFT JOIN PPG_GESTAO.MINTER_DINTER_DETALHAMENTO mdDetal ON md.ID_MINTER_DINTER = mdDetal.ID_MINTER_DINTER " +
				" 	JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes ON programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO = md.ID_PROGRAMA_INSTITUICAO_ENSINO AND programaIes.IN_IES_PRINCIPAL = :principal " +
				" 	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies ON ies.ID_INSTITUICAO_ENSINO = programaIes.ID_INSTITUICAO_ENSINO " +
				" 	LEFT JOIN CORPORATIVO.MUNICIPIO municipio ON municipio.ID_MUNICIPIO = mdDetal.ID_MUNICIPIO " +
				" 	LEFT JOIN CORPORATIVO.UF uf ON uf.ID_UF = municipio.ID_UF " +
				" 	LEFT JOIN PPG_GESTAO.MINTER_DINTER_COORD_PROMO coordProm ON coordProm.ID_MINTER_DINTER = md.ID_MINTER_DINTER AND coordProm.DT_FIM IS NULL " +

				" 	LEFT JOIN CORPORATIVO.PESSOA pessoaCoordProm ON pessoaCoordProm.ID_PESSOA = coordProm.ID_PESSOA_FISICA " +
				" 	LEFT JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tpIdentCoordProm ON tpIdentCoordProm.ID_TIPO_IDENTIFICADOR = pessoaCoordProm.ID_TIPO_IDENTIFICADOR " +
				" 	LEFT JOIN PPG_GESTAO.MINTER_DINTER_INSTITUICAO mdInstRecep ON mdInstRecep.ID_MINTER_DINTER = md.ID_MINTER_DINTER " +
				" 	LEFT JOIN CORPORATIVO.PESSOA pessoaInstRecep ON pessoaInstRecep.ID_PESSOA = mdInstRecep.ID_PESSOA_JURIDICA " +
				" 	LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO instIesRecep ON instIesRecep.ID_INSTITUICAO_ENSINO = mdInstRecep.ID_PESSOA_JURIDICA " +
				" 	LEFT JOIN PPG_GESTAO.MINTER_DINTER_COORD_RECEP coordRecep ON coordRecep.ID_MINTER_DINTER_INSTITUICAO = mdInstRecep.ID_MINTER_DINTER_INSTITUICAO " +



				" 	LEFT JOIN CORPORATIVO.PESSOA pessoaCoordRecep ON pessoaCoordRecep.ID_PESSOA = coordRecep.ID_PESSOA_FISICA " +
				" 	LEFT JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO tpIdentCoordRecep ON tpIdentCoordRecep.ID_TIPO_IDENTIFICADOR = pessoaCoordRecep.ID_TIPO_IDENTIFICADOR " +
				" WHERE ( " +
				" 			EXTRACT(YEAR FROM md.DT_INICIO) <= :ano " +
				" 			AND (md.DT_FIM IS NULL OR EXTRACT(YEAR FROM md.DT_FIM) >= :ano) " +
				" 		) " +
				" 	AND programaIes.ID_PROGRAMA = :idPrograma ";

		if (whereInstituicaoEnsino)
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :idInstituicaoEnsino ";

        sql +=  " AND ((md.DT_INICIO is not null AND md.DT_FIM is not null AND md.DT_INICIO <> md.DT_FIM) "
                + " OR (md.DT_INICIO is null AND md.DT_FIM is null) "
                + " OR (md.DT_INICIO is null OR md.DT_FIM is null)) ";


        sql += " AND (coordRecep.dt_inicio is null OR coordRecep.dt_inicio = ( " +
               " SELECT max(coordRecep_aux.dt_inicio) as max_dh_inicio " +
        " FROM PPG_GESTAO.MINTER_DINTER_COORD_RECEP coordRecep_aux " +
        " WHERE coordRecep_aux.id_minter_dinter_instituicao = mdInstRecep.id_minter_dinter_instituicao )) ";




		Query q = getEntityManager().createNativeQuery(select + sql);

		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);

		if (whereInstituicaoEnsino)
			q.setParameter("idInstituicaoEnsino", idInstituicaoEnsino);

		List<ProgramaMinterDinter> resultado = new ArrayList<>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista) {
			int i = 0;

			ProgramaMinterDinter programaMinterDinter = new ProgramaMinterDinter();
			programaMinterDinter.setId(parseLong(obj[i++]));
			programaMinterDinter.setTipoPrograma(new TipoMinterDinter(parseLong(obj[i++])));
			programaMinterDinter.setCodigoProposta(parseString(obj[i++]));
			programaMinterDinter.setInicio(parseDate(obj[i++]));
			programaMinterDinter.setFim(parseDate(obj[i++]));
			programaMinterDinter.setObservacao(parseString(obj[i++]));

			programaMinterDinter.getDetalhamento().setId(parseLong(obj[i++]));
			programaMinterDinter.getDetalhamento().setNumeroVagasPrevisto(parseLong(obj[i++]));
			programaMinterDinter.getDetalhamento().setInicioPrevisto(parseDate(obj[i++]));
			programaMinterDinter.getDetalhamento().setFimPrevisto(parseDate(obj[i++]));
			programaMinterDinter.getDetalhamento().setPlanoAcademico(parseString(obj[i++]));
			programaMinterDinter.getDetalhamento().setInfraestrutura(parseString(obj[i++]));
			programaMinterDinter.getDetalhamento().setCronograma(parseString(obj[i++]));
			programaMinterDinter.getDetalhamento().setMunicipio(new Municipio(parseLong(obj[i++])));
			programaMinterDinter.getDetalhamento().getMunicipio().setNmMunicipio(parseString(obj[i++]));
			programaMinterDinter.getDetalhamento().getMunicipio().setUf(new Uf());
			programaMinterDinter.getDetalhamento().getMunicipio().getUf().setId(parseLong(obj[i++]));
			programaMinterDinter.getDetalhamento().getMunicipio().getUf().setNmUf(parseString(obj[i++]));
			programaMinterDinter.getDetalhamento().getMunicipio().getUf().setSgUf(parseString(obj[i++]));

			programaMinterDinter.setCoordenadorAtual(new MinterDinterCoordenadorPromotor(parseLong(obj[i++])));
			programaMinterDinter.getCoordenadorAtual().setCoordenador(new PessoaFisica(parseLong(obj[i++])));
			programaMinterDinter.getCoordenadorAtual().getCoordenador().setNmPessoa(parseString(obj[i++]));
			programaMinterDinter.getCoordenadorAtual().getCoordenador().setIdentificadorRegistrado(new IdentificadorRegistrado());
			programaMinterDinter.getCoordenadorAtual().getCoordenador().setDsIdentificadorRegistrado(parseString(obj[i++]));
			programaMinterDinter.getCoordenadorAtual().getCoordenador().setTipoIdentificador(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			programaMinterDinter.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setDsTipoIdentificador(parseString(obj[i++]));

			programaMinterDinter.getProgramaIes().setId(parseLong(obj[i++]));
			programaMinterDinter.getProgramaIes().setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			programaMinterDinter.getProgramaIes().getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));

			if (!resultado.contains(programaMinterDinter))
				resultado.add(programaMinterDinter);

			MinterDinterInstituicao minterDinterInstituicao = new MinterDinterInstituicao();
			minterDinterInstituicao.setId(parseLong(obj[i++]));
			minterDinterInstituicao.setInstituicao(new InstituicaoEnsino());
			minterDinterInstituicao.getInstituicao().setId(parseLong(obj[i++]));
			minterDinterInstituicao.getInstituicao().setNmPessoa(parseString(obj[i++]));
			minterDinterInstituicao.setCdInstituicao(parseString(obj[i++]));
			minterDinterInstituicao.setSgInstituicao(parseString(obj[i++]));

			minterDinterInstituicao.setCoordenadorAtual(new MinterDinterCoordenadorReceptor());
			minterDinterInstituicao.getCoordenadorAtual().setId(parseLong(obj[i++]));
			minterDinterInstituicao.getCoordenadorAtual().setCoordenador(new PessoaFisica(parseLong(obj[i++])));
			minterDinterInstituicao.getCoordenadorAtual().getCoordenador().setNmPessoa(parseString(obj[i++]));
			minterDinterInstituicao.getCoordenadorAtual().getCoordenador().setDsIdentificadorRegistrado(parseString(obj[i++]));
            minterDinterInstituicao.getCoordenadorAtual().getCoordenador().setIdentificadorRegistrado(new IdentificadorRegistrado());
			minterDinterInstituicao.getCoordenadorAtual().getCoordenador().setTipoIdentificador(new TipoIdentificadorRegistrado(parseLong(obj[i++])));
			minterDinterInstituicao.getCoordenadorAtual().getCoordenador().getTipoIdentificador().setDsTipoIdentificador(parseString(obj[i++]));

			if (!resultado.get(resultado.indexOf(programaMinterDinter)).getInstituicoes().contains(minterDinterInstituicao))
				resultado.get(resultado.indexOf(programaMinterDinter)).getInstituicoes().add(minterDinterInstituicao);
		}
		
		return resultado;
	}

    public List<AddMinterDinter> findByAddPrograma(Long idAddProg){
        String sql =    "   SELECT md   " +
                        "   FROM AddMinterDinter md " +
                        "   JOIN md.addPrograma addPrograma " +
                        "   WHERE addPrograma.id =  :idAddProg ";
        Query q = getEntityManager().createQuery(sql);
        q.setParameter("idAddProg", idAddProg);
        return (List<AddMinterDinter>)q.getResultList();
    }

    public long findQtdMinterDinter(long idAddPrograma) {
        try {
            String hql =
                    "   SELECT COUNT(md.id)   " +
                    "   FROM AddMinterDinter md " +
                    "   JOIN md.addPrograma addPrograma " +
                    "   WHERE addPrograma.id =  :idAddPrograma ";

            Query q = getEntityManager().createQuery(hql);
            q.setParameter("idAddPrograma", idAddPrograma);

            return parseLong(q.getSingleResult());
        } catch (NoResultException e) {
            return 0;
        }
    }


}
