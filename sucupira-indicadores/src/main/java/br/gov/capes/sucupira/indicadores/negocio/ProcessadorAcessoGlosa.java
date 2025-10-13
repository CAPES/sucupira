package br.gov.capes.sucupira.indicadores.negocio;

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
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.indicadores.dao.AcessoGlosaDao;
import br.gov.capes.sucupira.indicadores.dominio.AcessoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os acessos à glosa.
 *
 * @author Alysson Lima
 *
 */
@Stateless
public class ProcessadorAcessoGlosa  extends ProcessadorSucupira{

	ListaMensagemNegocio lista;
	
	@Inject
	private ProcessadorFaseEventoGlosaArea processadorFaseEventoGlosaArea;
		
	@Inject
	private AcessoGlosaDao dao;
	
	
	public void liberarAcessoCoordenador(List<FaseEventoGlosaArea> acessos, List<FaseEventoGlosaArea> acessosRemovidos) throws DAOException{
		
		if(ValidatorUtil.isNotEmpty(acessosRemovidos)){
			for(FaseEventoGlosaArea f: acessosRemovidos){
				List<AcessoGlosa> acessosConsultores = dao.findByFase(f);
				
				if(ValidatorUtil.isNotEmpty(acessosConsultores))
					remove(acessosConsultores);
				
				processadorFaseEventoGlosaArea.atualizaSituacaoAberto(f);				
				
			}
		}
				
		
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(FaseEventoGlosaArea f: acessos){
				processadorFaseEventoGlosaArea.atualizaSituacaoLiberadoCoordenador(f);				
			}
		}
		
	}
	
	
	public void liberarAcessoConsultor(FaseEventoGlosaArea fase, Map<RelacionamentoPessoa, List<Programa>> associacoes, Map<RelacionamentoPessoa, List<Programa>> associacoesRemovidas) throws NegocioException, DAOException{
		validateAcessoConsultor(fase, associacoes);
		
		if(ValidatorUtil.isNotEmpty(associacoesRemovidas)){
			for(RelacionamentoPessoa c: associacoesRemovidas.keySet()){
				List<AcessoGlosa> acessosRemover = dao.findExistentesRemover(fase, c.getId(), SucupiraUtil.getIdsObjetos(associacoesRemovidas.get(c)));
				
				if(ValidatorUtil.isNotEmpty(acessosRemover))
					remove(acessosRemover);				
			}
		}
		
		if(ValidatorUtil.isNotEmpty(associacoes)){
			List<Long> idsConsultores = new ArrayList<Long>();
			idsConsultores = SucupiraUtil.getIdsObjetos(associacoes.keySet());
					
			// Id Relacioanmento Pessoa / Id Programa
			Map<Long, List<Long>> acessosExistentes = dao.findAcessosExistentes(fase, idsConsultores);
			List<AcessoGlosa> acessos = new ArrayList<AcessoGlosa>();
			
			for(RelacionamentoPessoa c: associacoes.keySet()){								
				for(Programa p: associacoes.get(c)){
					AcessoGlosa acesso = new AcessoGlosa();
					acesso.setConsultor(c);
					acesso.setPrograma(p);
					acesso.setFaseEvento(fase);
					
					boolean existe = (acessosExistentes.containsKey(c.getId()) && acessosExistentes.get(c.getId()).contains(p.getId()));
						
					if(!existe)
						acessos.add(acesso);
				}
			}
					
			save(acessos);
			
			processadorFaseEventoGlosaArea.atualizaSituacaoLiberadoConsultor(fase);
				
		}
	}
	
	private void validateAcessoConsultor(FaseEventoGlosaArea fase, Map<RelacionamentoPessoa, List<Programa>> associacoes) throws NegocioException{
		lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(fase))
			lista.addErro("Não foi encontrada a área de avaliação.");
				
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
}
