package br.gov.capes.sucupira.coletaonline.validador;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

@Named
public class FinanciadorProgramaValidador {
	
	@Inject
	private ProgramaFinanciadorDao programaFinanciadorDao;
	
	@Inject
	private FinanciadorDao financiadorDao;
	
	public void validaDadosObrigatorios(Financiador obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(obj))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Financiador");
		
		if(ValidatorUtil.isEmpty(obj.getProgramasFinanciador()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa de Fomento");
		
		for(ProgramaFinanciador pf : obj.getProgramasFinanciador()){
			if(isEmpty(pf.getProgramaCapes()) && isEmpty(pf.getProgramaExterno())){
				lista.addErro("Existem um ou mais programas de fomentos inconsistentes, favor alterá-los escolhendo um programa de fomento existente.");
				break;
			}
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	public void validaCadastro(Financiador financiador, Programa programa) throws NegocioException, DAOException {
		
		if(isEmpty(financiador.getProgramasFinanciador()))
			throw new NegocioException("É necessário que o financiador tenha pelo menos um programa de fomento.");
		
		
		for(ProgramaFinanciador pf : financiador.getProgramasFinanciador()){
			
			if(isEmpty(pf.getProgramaCapes()) && isEmpty(pf.getProgramaExterno()))
				throw new NegocioException("Existem um ou mais programas de fomentos inconsistentes, favor alterá-los escolhendo um programa de fomento existente.");
			
			if(financiador.isFinanciadorCapes() && (isEmpty(pf.getProgramaCapes()) || !isEmpty(pf.getProgramaExterno())))
				throw new NegocioException("Programa Capes inválido.");
			
			if(!financiador.isFinanciadorCapes() && (!isEmpty(pf.getProgramaCapes()) || isEmpty(pf.getProgramaExterno())))
				throw new NegocioException("Programa de Fomento inválido");
		}
	}
	
	public ListaMensagens validaProgramaFomento(ProgramaFinanciador programaFinanciador, Financiador financiador) throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		if(programaFinanciador.getIdProgramaFomento() > 0) {
			
			for(ProgramaFinanciador pf : financiador.getProgramasFinanciador()){
				if(	(financiador.isFinanciadorCapes() && pf.getProgramaCapes().getId() == programaFinanciador.getIdProgramaFomento()) || 
					(!financiador.isFinanciadorCapes() && pf.getProgramaExterno().getId() == programaFinanciador.getIdProgramaFomento()) ){
					
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Programa de Fomento");
					break;
				}
			}
			
		} else {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Programa de Fomento");
		}
		
		return lista;
	}
	
	public void validateRemocaoFomento(ProgramaFinanciador pf, long idPrograma) throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		boolean isPossuiProjetoPesquisa = programaFinanciadorDao.existeVinculoProjetoPesquisa(pf.getId(), idPrograma);
		boolean isPossuiTrabalhoConclusao = programaFinanciadorDao.existeVinculoTrabalhoConclusao(pf.getId(), idPrograma);
		
		if(isPossuiProjetoPesquisa)
			lista.addErro("O Programa "+pf.getDescricaoFinanciadorProgramaFomento()+" não pôde ser removido, pois possui referência(s) com projeto(s) de pesquisa.");
		
		if(isPossuiTrabalhoConclusao)
			lista.addErro("O Programa "+pf.getDescricaoFinanciadorProgramaFomento()+" não pôde ser removido, pois possui referência(s) com trabalho(s) de conclusão.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	public void validateRemocaoFinanciador(Financiador financiador, long idPrograma) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		boolean isPossuiProjetoPesquisa = financiadorDao.existeVinculoProjetoPesquisa(financiador.getId(), idPrograma);
		boolean isPossuiTrabalhoConclusao = financiadorDao.existeVinculoTrabalhoConclusao(financiador.getId(), idPrograma);
		
		if(isPossuiProjetoPesquisa)
			lista.addErro("O financiador não pôde ser removido, pois possui referência(s) com projeto(s) de pesquisa.");
		
		if(isPossuiTrabalhoConclusao)
			lista.addErro("O financiador não pôde ser removido, pois possui referência(s) com trabalho(s) de conclusão.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
}
