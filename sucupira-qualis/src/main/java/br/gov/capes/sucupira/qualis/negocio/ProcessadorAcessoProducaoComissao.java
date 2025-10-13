package br.gov.capes.sucupira.qualis.negocio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.AcessoProducao;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ConsultorSubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorAcessoProducaoComissao extends ProcessadorSucupira {
	
	@Inject
	private ProcessadorFaseEventoArea processadorFaseEventoArea;
	
	public void cadastrarAcessoComissao(EventoClassificacao evento, AreaAvaliacao area, Map<SubtipoProducao, List<ConsultorSubtipoProducao>> associacoes, List<AcessoProducao> acessos, List<ConsultorSubtipoProducao> comissaoRemovida) throws NegocioException, DAOException{
		for(SubtipoProducao sub : associacoes.keySet()){
			for(ConsultorSubtipoProducao cs : associacoes.get(sub) ){
				getGenericDao().updateField(ComissaoClientelaQualis.class, cs.getConsultor().getId(), "acesso", true);				
				save(cs);								
			}
		}
		
		Collection<Long> idsAcessoPermitido = new ArrayList<Long>();
		Collection<Long> idsAcessoNaoPermitido = new ArrayList<Long>();
		
		for(AcessoProducao a : acessos){
			if(a.isAcessoComissao())
				idsAcessoPermitido.add(a.getId());
			else
				idsAcessoNaoPermitido.add(a.getId());			
		}
		
		if(isNotEmpty(idsAcessoPermitido))
			getGenericDao().updateField(AcessoProducao.class, idsAcessoPermitido, "acessoComissao", true);
		
		if(isNotEmpty(idsAcessoNaoPermitido))
			getGenericDao().updateField(AcessoProducao.class, idsAcessoNaoPermitido, "acessoComissao", false);
		
		removerComissao(comissaoRemovida,associacoes);
		
		processadorFaseEventoArea.atualizaSituacaoAguardandoLiberacaoConsultor(area, evento);		
	}
	
	private void removerComissao(List<ConsultorSubtipoProducao> comissaoRemovida, Map<SubtipoProducao, List<ConsultorSubtipoProducao>> associacoes) throws DAOException{
		
		List<ComissaoClientelaQualis> membrosAindaPresentes = new ArrayList<ComissaoClientelaQualis>();
		for(SubtipoProducao sub : associacoes.keySet()){
			for(ConsultorSubtipoProducao cs : associacoes.get(sub) ){
				if(!membrosAindaPresentes.contains(cs.getConsultor())) {
					membrosAindaPresentes.add(cs.getConsultor());
				}
			}
		}
		
		for(ConsultorSubtipoProducao c : comissaoRemovida){			
			ComissaoClientelaQualis membroRemovido = c.getConsultor();			
			if( ! membrosAindaPresentes.contains(membroRemovido) ) {
				getGenericDao().updateField(ComissaoClientelaQualis.class, membroRemovido.getId(), "acesso", false);
			}			
			remove(c);			
		}
	}
	
}
