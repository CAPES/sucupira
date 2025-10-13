package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve as 
 * instituições vinculadas à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaIes extends ProcessadorSucupira{
	
	@Inject
	private ProgramaInstituicaoEnsinoDao daoProgramaIes;
	
	/**
	 * Responsável por cadastrar as instituições de ensino da proposta
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{
		validate(proposta);
		
		if(!ValidatorUtil.isEmpty(proposta.getInstituicoesRemovidas())){
			for(PropostaInstituicaoEnsino p : proposta.getInstituicoesRemovidas())
				if(p.getId() > 0)
					remove(p);
			proposta.setInstituicoesRemovidas(new ArrayList<PropostaInstituicaoEnsino>());
		}
		
		for(PropostaInstituicaoEnsino p : proposta.getInstituicoes()){
			p.setProposta(proposta);
			saveOrUpdate(p);
		}
	}
	
	/**
	 * Responsável por validar os dados das instituições de ensino da proposta
	 * 
	 * @throws NegocioException
	 */
	private void validate(PropostaPrograma proposta) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(proposta))
			throw new NegocioException("Dados Obridatórios não preenchidos.");
		
		if (ValidatorUtil.isEmpty(proposta.getInstituicoes()))
			throw new NegocioException("É necessário informar pelo menos uma instituição participante.");
		
		InstituicaoEnsino instituicaoPrincipal = null;
		List<InstituicaoEnsino> instituicoes = new ArrayList<InstituicaoEnsino>();
		List<InstituicaoEnsino> instituicoesPrograma = new ArrayList<InstituicaoEnsino>();
		if (ValidatorUtil.isNotEmpty(proposta.getPrograma())){
			List<ProgramaInstituicaoEnsino> programaIes = daoProgramaIes.findByPrograma(proposta.getPrograma().getId());
			for (ProgramaInstituicaoEnsino pies : programaIes)
				instituicoesPrograma.add(pies.getInstituicaoEnsino());
		}
		
		for (PropostaInstituicaoEnsino propostaIes : proposta.getInstituicoes()){
			
			if (ValidatorUtil.isEmpty(propostaIes.getInstituicao())){
				throw new NegocioException("É necessário informar uma instituição de ensino para associa-la a proposta.");
			} else {
				
				if (propostaIes.isPrincipal()){
					if (instituicaoPrincipal != null)
						throw new NegocioException("Deve existir apenas uma instituição de ensino principal associada à proposta.");
					else
						instituicaoPrincipal = propostaIes.getInstituicao();
				}
				
				if (ValidatorUtil.isNotEmpty(proposta.getPrograma()) && !instituicoesPrograma.contains(propostaIes.getInstituicao()))
					throw new NegocioException("A proposta em forma associativa só pode ser vinculada à programa de pós-graduação que possua as mesmas Instituições do programa em funcionamento.");
				
				if (instituicoes.contains(propostaIes.getInstituicao()))
					throw new NegocioException("A Instituição de Ensino "+propostaIes.getInstituicao().getNomeSigla()+" já encontra-se associada à Proposta.");
				
				instituicoes.add(propostaIes.getInstituicao());
				
			}
		}
		
		if (ValidatorUtil.isNotEmpty(proposta.getPrograma())){
			for (PropostaInstituicaoEnsino propostaIes : proposta.getInstituicoesRemovidas()){
				if (instituicoesPrograma.contains(propostaIes.getInstituicao()))
					throw new NegocioException("A proposta em forma associativa só pode ser vinculada à programa de pós-graduação que possua as mesmas Instituições do programa em funcionamento.");
			}
		}
		
		if (ValidatorUtil.isEmpty(instituicaoPrincipal))
			throw new NegocioException("Deve existir uma instituição de ensino principal associada à proposta.");
	}

}
