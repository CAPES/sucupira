package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;

/**
 * Classe Dao que centraliza as consultas dos telefones vinculados ao
 * {@link ProgramaInstituicaoEnsino}
 * 
 * @author Thiago Adelino
 *
 */
public class ProgramaInstituicaoEnsinoTelefoneDao extends GenericDao {

	/**
	 * Método que retorna os telefones cadastrados para o {@link ProgramaInstituicaoEnsino}
	 * 
	 * @param idProgramaIes
	 * @return
	 */
	public List<ProgramaInstituicaoEnsinoTelefone> findGeralProjetado(long idProgramaIes){
		
		String hql = 	" SELECT DISTINCT piet.id, " +
						" piet.tipoFinalidadeEndereco.id, " +
						" piet.instituicaoEnsino.id, " +
						" piet.programaInstituicaoEnsino.id, " +
						" telefone.id, telefone.csTipoFisico, telefone.cdPais, telefone.cdPrefixoNacional, " +
						" telefone.cdArea, telefone.nrTelefone, telefone.dsRamal, " +
						" telefone.nrVersao, telefone.inPrincipalFinalidade, " +
						" telefone.pessoa.id, telefone.tipoFinalidadeEndereco.id " +
						
						" FROM ProgramaInstituicaoEnsinoTelefone piet " +
						" JOIN piet.telefone telefone " +
						
						" WHERE piet.programaInstituicaoEnsino.id = :idProgramaIes ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idProgramaIes", idProgramaIes);
		
		List<ProgramaInstituicaoEnsinoTelefone> progIesTelefones = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object obj[] : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsinoTelefone progIesTel = new ProgramaInstituicaoEnsinoTelefone();			
			
			progIesTel.setId(parseLong(obj[i++]));
			progIesTel.setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(parseLong(obj[i++])));
			progIesTel.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			progIesTel.setProgramaInstituicaoEnsino(new ProgramaInstituicaoEnsino(parseLong(obj[i++])));
			
			progIesTel.setTelefone(new Telefone());
			progIesTel.getTelefone().setId(parseLong(obj[i++]));
			progIesTel.getTelefone().setCsTipoFisico(parseCharacter(obj[i++]));
			progIesTel.getTelefone().setCdPais(parseString(obj[i++]));
			progIesTel.getTelefone().setCdPrefixoNacional(parseCharacter(obj[i++]));
			progIesTel.getTelefone().setCdArea(parseString(obj[i++]));
			progIesTel.getTelefone().setNrTelefone(parseString(obj[i++]));
			progIesTel.getTelefone().setDsRamal(parseString(obj[i++]));
			progIesTel.getTelefone().setNrVersao(parseInteger(obj[i++]));
			progIesTel.getTelefone().setInPrincipalFinalidade(parseCharacter(obj[i++]));
			
			progIesTel.getTelefone().setPessoa(new InstituicaoEnsino(parseLong(obj[i++])));
			progIesTel.getTelefone().setTipoFinalidadeEndereco(new TipoFinalidadeEndereco(parseLong(obj[i++])));
			
			progIesTelefones.add(progIesTel);
		}
		
		return progIesTelefones;
	}
	
	/**
	 * Método que retorna os telefones cadastrados para o {@link ProgramaInstituicaoEnsino}
	 * 
	 * @param idProgramaIes
	 * @return
	 */
	public List<ProgramaInstituicaoEnsinoTelefone> findTelefonesByProgramaIes(Long idProgramaIes){
		
		String sql = 	" SELECT DISTINCT telefone.NR_TELEFONE, telefone.CD_AREA, nvl(telefone.ds_ramal, ' ') " +
						" FROM corporativo.telefone telefone " +
						" INNER JOIN ppg_gestao.PROG_INSTITUICAO_ENSINO_TEL pIesTel ON pIesTel.ID_TELEFONE = telefone.ID_TELEFONE " +
						" WHERE pIesTel.ID_PROGRAMA_INSTITUICAO_ENSINO = :idProgramaIes " +
						" AND telefone.id_finalidade_endereco = :tipo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProgramaIes", idProgramaIes);
		q.setParameter("tipo", TipoFinalidadeEndereco.CONTATO);
		

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<ProgramaInstituicaoEnsinoTelefone> progIesTelefones = new ArrayList<ProgramaInstituicaoEnsinoTelefone>();
		
		for(Object obj[] : lista){
			int i = 0;
			
			ProgramaInstituicaoEnsinoTelefone progIesTel = new ProgramaInstituicaoEnsinoTelefone();			
			progIesTel.setTelefone(new Telefone());
			
			progIesTel.setNumero((String) obj[i++]);
			progIesTel.setDdd((String) obj[i++]);
			progIesTel.setRamal((String) obj[i++]);
			
			progIesTelefones.add(progIesTel);
		}
		
		return progIesTelefones;
	}
	
	public Map<Long,List<ProgramaInstituicaoEnsinoTelefone>> findByProgramas(List<Long> idsPrograma) {
		String sql = " SELECT programaIes.ID_PROGRAMA," +
					 "		 pIesTelefone.ID_PROGRAMA_IES_TELEFONE," +
					 "		 telefone.ID_TELEFONE," +
					 "		 telefone.CD_AREA," +
					 "		 telefone.NR_TELEFONE," +
					 "		 telefone.DS_RAMAL " +
					 " FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO programaIes" +
					 "	JOIN PPG_GESTAO.PROG_INSTITUICAO_ENSINO_TEL pIesTelefone ON pIesTelefone.ID_PROGRAMA_INSTITUICAO_ENSINO = programaIes.ID_PROGRAMA_INSTITUICAO_ENSINO" +
					 "	JOIN CORPORATIVO.TELEFONE telefone ON telefone.ID_TELEFONE = pIesTelefone.ID_TELEFONE" +
					 " WHERE programaIes.IN_IES_PRINCIPAL = :principal " +
					 "	AND telefone.CS_TIPO_FISICO = :fixo " +
					 "	AND "+SQLUtil.gerarStringIn("programaIes.ID_PROGRAMA", idsPrograma);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("principal", Boolean.TRUE);
		q.setParameter("fixo",new Character('F'));
		
		Map<Long,List<ProgramaInstituicaoEnsinoTelefone>> resultado = new HashMap<Long,List<ProgramaInstituicaoEnsinoTelefone>>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			long idPrograma = parseLong(obj[i++]);
			ProgramaInstituicaoEnsinoTelefone telPrograma = new ProgramaInstituicaoEnsinoTelefone();
			telPrograma.setId(parseLong(obj[i++]));
			telPrograma.setTelefone(new Telefone());
			telPrograma.getTelefone().setId(parseLong(obj[i++]));
			telPrograma.getTelefone().setCdArea(parseString(obj[i++]));
			telPrograma.getTelefone().setNrTelefone(parseString(obj[i++]));
			telPrograma.getTelefone().setDsRamal(parseString(obj[i++]));
			
			if (!resultado.containsKey(idPrograma)){
				resultado.put(idPrograma, new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
			}
			
			resultado.get(idPrograma).add(telPrograma);
		}
		
		return resultado;
	}
	
}
