package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoCodigoDiscenteSituacao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Classe Helper responsável pelas funcionalidades do Discente
 * 
 * @author Jusabe Samuel
 *
 */
public class DiscenteHelper {

	/**
	 * Método responsável pela geração de fluxo referente aos Discentes 
	 * 
	 * @param programa
	 * @param anoBaseConsulta
	 */
	public static void gerarFluxoDiscente(Programa programa, int anoBaseConsulta){
		
		HashMap<Character, List<DiscenteSituacao>> hashCodigoDicenteSituacao = BeanUtil.getBean(DiscenteSituacaoDao.class).getMapCodigoDiscenteSituacao();
		
		for(Curso curso : programa.getCursos()) {
			
			HashMap<Character, HashMap<Long, String>> hashDiscenteSitucaoCurso = BeanUtil.getBean(DiscenteSituacaoDao.class).getHashDiscenteSituacaoGrau(curso.getGrauAcademico().getId());
			curso.setHashDiscenteSitucaoCurso(hashDiscenteSitucaoCurso);
			
			//Ano Atual
			HashMap<Character, HashMap<Long, Integer>> hashQuantSituacoes = new HashMap<Character, HashMap<Long, Integer>>();
			
			hashQuantSituacoes.put(TipoCodigoDiscenteSituacao.SAIDA.getId(), 
					BeanUtil.getBean(ProgramaDao.class).getTotalAlunosSituacaoCurso(extrairIds(hashCodigoDicenteSituacao.get(TipoCodigoDiscenteSituacao.SAIDA.getId())), anoBaseConsulta, curso.getId()));
			
			curso.setHashQuantSituacoes(hashQuantSituacoes);
			
			curso.setAlunosAnoAnterior(BeanUtil.getBean(DiscenteDao.class).getTotalDiscenteMatriculadoAno(curso.getId(), anoBaseConsulta, true));
			long qtdMatriculas = BeanUtil.getBean(DiscenteDao.class).getTotalDiscenteMatriculadoAno(curso.getId(), anoBaseConsulta, false);
			qtdMatriculas -= BeanUtil.getBean(DiscenteDao.class).getTotalDiscenteRematriculadoAno(curso.getId(), anoBaseConsulta);
			curso.setQtMatriculas(qtdMatriculas);
			
			//curso.setAlunosSairamEntraram(BeanUtil.getBean(DiscenteDao.class).getTotalDiscenteEntraramSairamAno(curso.getId(), anoBaseConsulta));
		}
	}
	
	/**
	 * Retorna os iDs do discente situação
	 * 
	 * @param lista
	 * @return
	 */
	private static Collection<Long> extrairIds(Collection<DiscenteSituacao> lista){
		Collection<Long> retorno = new ArrayList<Long>();
		for(DiscenteSituacao dc : lista){
			retorno.add(dc.getId());
		}
		return retorno;
	}
	
	/**
	 * Retorna os iDs dos programaCapes das bolsas
	 * 
	 * @param lista
	 * @return
	 */
	public static List<Long> extrairIdsProgramaCapes(Collection<PessoaBolsaLegado> lista){
		List<Long> retorno = new ArrayList<Long>();
		
		if(!isEmpty(lista)){
			for(PessoaBolsaLegado b : lista)
				if(b.getIdProgramaCapes() > 0)
					retorno.add(b.getIdProgramaCapes());
		}
		
		return retorno;
	}
}
