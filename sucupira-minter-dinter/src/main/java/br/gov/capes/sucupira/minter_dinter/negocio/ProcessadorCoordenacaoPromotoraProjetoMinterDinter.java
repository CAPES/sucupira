package br.gov.capes.sucupira.minter_dinter.negocio;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.CoordenadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoCargoCoordenador;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações dos dados da coordenação na ies promotora no cadastro do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorCoordenacaoPromotoraProjetoMinterDinter extends ProcessadorSucupira {
	
	public void cadastrar(PropostaMinterDinter projeto) throws DAOException{
		
		CoordenadorMinterDinter coordenador = projeto.getCoordenadorPromotora();
		coordenador.setProjeto(projeto);
		coordenador.setTipoCargo(new TipoCargoCoordenador(TipoCargoCoordenador.DOCENTE_PERMANENTE_PROGRAMA_IES_PROMOTORA));
		coordenador.setPessoaFisicaPre(null);
		
		save(coordenador);
	}

	public void atualizar(CoordenadorMinterDinter coordenador) {
		
	}

}
