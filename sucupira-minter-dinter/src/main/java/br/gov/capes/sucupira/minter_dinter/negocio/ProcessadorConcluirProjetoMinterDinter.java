package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado para conclusão de projetos minter/dinter e criação de programas minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorConcluirProjetoMinterDinter extends ProcessadorSucupira {
	
	@Inject
	private ProcessadorPropostaMinterDinter processador;
	
	public void criarProgramas(List<PropostaMinterDinter> projetos, ListaMensagemNegocio erros) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isEmpty(erros))
			erros = new ListaMensagemNegocio();
		
		Map<Long, Long> mapa = getDao(ProgramaInstituicaoEnsinoDao.class).findProgramasIesByProgramas(SucupiraUtil.getIdsObjetos(projetos, "programa.id"));
		
		for (PropostaMinterDinter p : projetos){
			if (validate(p, erros)){
				ProgramaMinterDinter prog = new ProgramaMinterDinter();
				prog.setCodigoProposta(p.getNumeroAno());
				prog.setFim(null);
				prog.setInicio(null);
				prog.setProgramaIes(new ProgramaInstituicaoEnsino(mapa.get(p.getPrograma().getId())));
				prog.setInstituicaoEnsino(new InstituicaoEnsino(p.getIesPromotora().getId()));
				prog.setTipoPrograma(p.getTipo());
				prog.setDetalhamento(null);
				save(prog);
				
				MinterDinterInstituicao iesReceptora = new MinterDinterInstituicao();
				iesReceptora.setProgramaMinterDinter(prog);
				iesReceptora.setInstituicao(p.getIesReceptora());
				save(iesReceptora);
				
				p.setProgramaCriado(prog);
				processador.atualizarSituacao(p, TipoSituacaoProjeto.PROJETO_RECOMENDADO, TipoSituacaoProjeto.PROJETO_RECOMENDADO_DESC);
			}
		}		
		
	}
	
	private boolean validate(PropostaMinterDinter projeto, ListaMensagemNegocio erros) throws NegocioException, DAOException {
		
		int numErros = erros.getMensagens().size();
		
		ProgramaInstituicaoEnsino progIes = getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoByProgramaInstituicaoEnsino(projeto.getIesPromotora().getId(), projeto.getPrograma().getId());
		if (ValidatorUtil.isEmpty(progIes))
			erros.addErro("Não foi possível identificar a associação entre o programa e a instituição de ensino promotora do projeto "+projeto.getNumeroAno());
		
		List<Long> listaIds = new ArrayList<Long>();
		listaIds.add(projeto.getIesReceptora().getId());
		
//		if (getDao(ProgramaMinterDinterDao.class).existePrograma(0, progIes.getId(), listaIds, new Long(projeto.getTipo().getId()).intValue(),projeto.getNumeroAno()))
//			erros.addErro("Já existe um programa Minter/Dinter implantado com os mesmos dados do projeto " + projeto.getNumeroAno());
		
		return erros.getMensagens().size() == numErros;
	}
	
}
