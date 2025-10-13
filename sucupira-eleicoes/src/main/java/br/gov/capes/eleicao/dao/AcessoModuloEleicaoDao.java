package br.gov.capes.eleicao.dao;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.comum.ppg_eleicao.adapter.dao.IAcessoModuloEleicaoDao;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class AcessoModuloEleicaoDao extends GenericDao implements IAcessoModuloEleicaoDao{
	
	@Override
	public boolean isEleitor(long idPessoa){
		String sql = "SELECT COUNT(evento.id_evento_indicacao) " +
				"FROM ppg_eleicao.evento_indicacao evento " +
				"JOIN ppg_eleicao.pessoa_eleitor eleitor " +
				"	ON evento.id_evento_indicacao = eleitor.id_evento_indicacao " +
				"WHERE eleitor.id_pessoa_fisica = :idPessoa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		Long qtdEventos = parseLong(q.getSingleResult());
		
		return qtdEventos > 0;
	}
	
	@Override
	public boolean isSociedadeCientifica(long idPessoa){
		String sql = " SELECT COUNT (sociedade.id_sociedade_cientifica) " +
					 " FROM corporativo.pessoa pessoa " + 
					 " JOIN corporativo.papel_pessoa papelPessoa " + 
					 " ON papelPessoa.id_pessoa = pessoa.id_pessoa " + 
					 " JOIN CORPORATIVO.RELACIONAMENTO_PESSOA relacionamento " +
					 " ON relacionamento.ID_SUB_PAPEL = papelPessoa.ID_PAPEL_PESSOA " +
					 " JOIN CORPORATIVO.PAPEL_PESSOA papelSoc " +
					 " ON papelSoc.ID_PAPEL_PESSOA = relacionamento.ID_SUPER_PAPEL " +
					 " JOIN INSTITUICAO.SOCIEDADE_CIENTIFICA sociedade " +
					 " ON sociedade.ID_PAPEL_PESSOA = papelSoc.ID_PAPEL_PESSOA " +
					 " JOIN INSTITUICAO.SOCIEDADE_CIENTIFICA_AREA_AVAL sociedadeArea " +
					 " ON sociedadeArea.ID_SOCIEDADE_CIENTIFICA = sociedade.ID_SOCIEDADE_CIENTIFICA " +
					 " WHERE pessoa.id_pessoa = :idPessoa " +
					 " AND papelPessoa.ID_TIPO_PAPEL = :tipoDir " +
					 " AND papelSoc.ID_TIPO_PAPEL = :tipoSoc ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("tipoDir", TipoPapelPessoa.DIRIGENTE_SOCIEDADE_CIENTIFICA);
		q.setParameter("tipoSoc", TipoPapelPessoa.SOCIEDADE_CIENTIFICA);
		
		Long qtdSociedades = parseLong(q.getSingleResult());
		
		return qtdSociedades > 0;
	}
	
}