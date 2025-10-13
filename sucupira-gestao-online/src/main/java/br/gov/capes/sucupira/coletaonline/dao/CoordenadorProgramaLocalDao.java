package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.CoordenadorProgramaLocal;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Dao responsável por realizar consultas referente ao Coordenador de Programa 
 * Local 
 * 
 * @author Igor Linnik
 *
 */
public class CoordenadorProgramaLocalDao extends GenericDao{
	
	/**
	 * Recupera todos os {@link CoordenadorProgramaLocal}
	 * 
	 * @param idPrograma
	 * @return
	 */
	public List<CoordenadorProgramaLocal> getlAllCoordenacoesLocaisByPrograma(Long idPrograma) {
		
		String hql = 	" SELECT coordenacao " +
						" FROM CoordenadorProgramaLocal coordenacao " +
						" JOIN coordenacao.programaInstituicaoEnsino pies " +
						" JOIN pies.programa programa " +						
						" WHERE programa.id = :idPrograma ";

		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPrograma", idPrograma);		
		return (List<CoordenadorProgramaLocal>) q.getResultList();
		
	}

	/**
	 * Método responsável por realizar a de {@link CoordenadorProgramaLocal}
	 * 
	 * @param idProgIes
	 * @return
	 */
	public List<CoordenadorProgramaLocal> consultar(Long idProgIes) {
		
		boolean whereProgIes = idProgIes != null && idProgIes > 0 ? true : false;
		
		
		String hql = 	" SELECT coordenacao.id, coordenacao.dataInicio, coordenacao.dataFim, rel.id, pessoa.id, pessoa.nmPessoa, pies.id, ies.id, ies.nmPessoa, programa.id, programa.nome, programa.codigo  " +
						" FROM CoordenadorProgramaLocal coordenacao " +
						" JOIN coordenacao.programaInstituicaoEnsino pies " +
						" JOIN coordenacao.relacionamentoPessoa rel " +
						" JOIN rel.subPapel pp " +
						" JOIN pp.pessoa pessoa " +
						" JOIN pies.instituicaoEnsino ies " +						
						" JOIN  pies.programa programa " +						
						" WHERE 1 = 1 ";
		
		if(whereProgIes) {
			hql += " AND pies.id = :idProgIes ";
		}		

		Query q = getEntityManager().createQuery(hql);
		
		if(whereProgIes) {
			q.setParameter("idProgIes", idProgIes);
		}	
		
		List<CoordenadorProgramaLocal> coordenacoes = new ArrayList<CoordenadorProgramaLocal>();
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		for (int i = 0; i < lista.size(); i++) {
			
			Object[] obj = (Object[]) lista.get(i);
			
			CoordenadorProgramaLocal c = new CoordenadorProgramaLocal();
			c.setRelacionamentoPessoa(new RelacionamentoPessoa());
			c.getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
			c.getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
			c.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino());
			
			int j = 0;
			
			Long 	idCoordenacao = ((BigDecimal) obj[j++]).longValue();
			Date 	dataInicioCoord = (Date) obj[j++];
			Date 	dataFimCoord = (Date) obj[j++];
			Long 	idRel = ((BigDecimal) obj[j++]).longValue();
			Long 	idpessoa = ((BigDecimal) obj[j++]).longValue();
			String 	nomePessoa = (String) obj[j++];
			Long 	idProgramaIes = ((BigDecimal) obj[j++]).longValue();
			Long 	idIes = ((BigDecimal) obj[j++]).longValue();
			String 	nomeIes = (String) obj[j++];
			Long 	idprog = ((BigDecimal) obj[j++]).longValue();
			String 	nomeprog = (String) obj[j++];
			String 	codProg = (String) obj[j++];
			
			c.setId(idCoordenacao);
			c.setDataInicio(dataInicioCoord);
			c.setDataFim(dataFimCoord);
			c.getRelacionamentoPessoa().setId(idRel);
			c.getRelacionamentoPessoa().getSubPapel().getPessoa().setId(idpessoa);
			c.getRelacionamentoPessoa().getSubPapel().getPessoa().setNmPessoa(nomePessoa);
			c.getProgramaInstituicaoEnsino().setId(idProgramaIes);
			c.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setId(idIes);
			c.getProgramaInstituicaoEnsino().getInstituicaoEnsino().setNmPessoa(nomeIes);
			c.getProgramaInstituicaoEnsino().getPrograma().setId(idprog);
			c.getProgramaInstituicaoEnsino().getPrograma().setNome(nomeprog);
			c.getProgramaInstituicaoEnsino().getPrograma().setCodigo(codProg);
			
			coordenacoes.add(c);
		}
			
		return coordenacoes;
		
	}
	
	/**
	 * Método responsável por verificar se existe coordenador local vingente
	 * 
	 * @param idProgIes
	 * @param idCoordenacao
	 * @return
	 */
	public boolean temCoordenadorLocalVigente(Long idProgIes, Long idCoordenacao) {
		

		boolean whereProgIes = idProgIes != null && idProgIes > 0 ? true : false;
		boolean whereCoordenador = idCoordenacao != null && idCoordenacao > 0 ? true : false;
		
		
		String hql = 	" SELECT count ( distinct coordenacao.id ) " +
						" FROM CoordenadorProgramaLocal coordenacao " +
						" JOIN coordenacao.programaInstituicaoEnsino pies " +
						" JOIN pies.programa programa " +						
						" WHERE ( " +
						"			( trunc(sysdate) between trunc(coordenacao.dataInicio) and trunc(coordenacao.dataFim)  )  " +
						"		)  ";
		
		
		if(whereCoordenador) {
			hql += " AND coordenacao.id <> :idCoordenacao  ";
		}	
		
		if(whereProgIes) {
			hql += " AND pies.id = :idProgIes ";
		}		

		Query q = getEntityManager().createQuery(hql);
		
		if(whereCoordenador) {
			q.setParameter("idCoordenacao", idCoordenacao);
		}	
		
		if(whereProgIes) {
			q.setParameter("idProgIes", idProgIes);
		}
		
		return (Long)q.getSingleResult() > 0;	
	}
	
	public boolean isCoordenadorIesPrincipal(long idPessoaCoordenador, long idPrograma, long idIes){
		
		StringBuilder sql = new StringBuilder();
		sql.append( " SELECT pessoa_coord.ID_PESSOA " +
					" FROM   corporativo.relacionamento_programa_ies coordenacao " +
						" INNER JOIN ppg_gestao.programa_ppg prog  ON coordenacao.id_programa_snpg = prog.id_programa " +
						" INNER JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.ID_PROGRAMA = prog.ID_PROGRAMA " +
						" INNER JOIN corporativo.relacionamento_pessoa rel_coordenador ON coordenacao.id_relacionamento =    rel_coordenador.id_relacionamento " +
						" INNER JOIN corporativo.papel_pessoa pp_coordenador  ON rel_coordenador.id_sub_papel = pp_coordenador.id_papel_pessoa " +
						" INNER JOIN corporativo.pessoa pessoa_coord ON pp_coordenador.id_pessoa = pessoa_coord.id_pessoa " +
						" INNER JOIN corporativo.papel_pessoa super_papel ON rel_coordenador.id_super_papel = super_papel.id_papel_pessoa " +
						" INNER JOIN corporativo.pessoa pessoa_ies ON super_papel.id_pessoa = pessoa_ies.id_pessoa " +
					" WHERE  1=1 " +
						" AND prog.ID_PROGRAMA = :idPrograma " +
						" AND pessoa_coord.ID_PESSOA = :idPessoaCoordenador " +
						" AND pessoa_ies.ID_PESSOA = :idIes " +
						" AND pies.IN_IES_PRINCIPAL = :True " +
						" AND pies.id_instituicao_ensino = :idIes ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString()); 
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("idPessoaCoordenador", idPessoaCoordenador);
		q.setParameter("idIes", idIes);
		q.setParameter("True", Boolean.TRUE);		
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = q.getResultList();
		return  (resultado.size() > 0 );
	}

}
