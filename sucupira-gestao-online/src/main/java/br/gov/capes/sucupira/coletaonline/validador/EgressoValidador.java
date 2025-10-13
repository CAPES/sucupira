package br.gov.capes.sucupira.coletaonline.validador;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;

public class EgressoValidador {
	
	@Inject
	private AutorProducaoDao autorProducaoDao;
	
	@Inject
	private MembroProjetoDao membroProjetoDao;
	
	@Inject
	private BancaExaminadoraDao bancaExaminadoraDao;
	
	@Inject
	private DocenteTurmaDao docenteTurmaDao;
	
	
	public void validaRemocao(Egresso egresso) throws NegocioException{
    	
    	String msgErro = "O Trabalho de Conclusão não pôde ser removido, pois o Egresso ";
    	
    	ListaMensagemNegocio lista = new ListaMensagemNegocio();
    	
    	if (autorProducaoDao.existeAutorProducaoByRelacionamentoTipoPapelPessoa(egresso.getRelacionamentoPessoa().getId(), 
    			egresso.getRelacionamentoPessoa().getSubPapel().getTipoPapel().getId(), egresso.getPrograma().getId()))
    		lista.addErro(msgErro+"possui referência com alguma produção intelectual no ano atual ou em outros anos.");
    	
		if(membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, 0, egresso.getId()) > 0)
			lista.addErro(msgErro+"possui referência(s) com projeto(s) de pesquisa no ano atual ou em outros anos.");

		if(bancaExaminadoraDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, 0, egresso.getId()) > 0)
			lista.addErro(msgErro+"possui referência(s) com banca(s) de trabalho de conclusão no ano atual ou em outros anos.");
		
		if(docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, 0, egresso.getId()) > 0)
			lista.addErro(msgErro+"possui referência(s) com turma(s) no programa no ano atual ou em outros anos.");
		
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
    }

}
