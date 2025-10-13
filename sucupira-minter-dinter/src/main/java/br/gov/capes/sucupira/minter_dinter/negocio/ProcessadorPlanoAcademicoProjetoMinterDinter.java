package br.gov.capes.sucupira.minter_dinter.negocio;

import java.util.Date;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador usado nas operações das informações do plano acadêmico do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Stateless
public class ProcessadorPlanoAcademicoProjetoMinterDinter extends ProcessadorSucupira {

	public void cadastrar(PropostaMinterDinter projeto) throws DAOException{
		
		if (getUsuarioLogado() != null)
			projeto.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		else
			projeto.setDsUsuarioUltimaAlteracao(getUsuarioPublico().getLogin());
		projeto.setDhUltimaAlteracao(new Date());
		
		String[] campos = {"tx_objetivo_meta", "tx_criterio_selecao", "tx_planejamento_estagio", 
				"tx_acao_minimizacao_endogenia", "in_uso_tecnologia", "tx_uso_tecnologia", 
				"dh_ultima_alteracao", "ds_usuario_ultima_alteracao"};
		Object[] valores = {projeto.getObjetivos(), projeto.getCriteriosSelecao(), projeto.getPlanejamentoEstagio(), 
				projeto.getAcoesMinimizacaoEndogenia(), projeto.isUsoTecnologia(), projeto.getDsUsoTecnologia(), 
				projeto.getDhUltimaAlteracao(), projeto.getDsUsuarioUltimaAlteracao()};
		
		getGenericDao().updateFields(PropostaMinterDinter.class, projeto.getId(), campos, valores);
		
	}
	
}
