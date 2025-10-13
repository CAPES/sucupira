package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.negocio.RelacionamentoPessoaHelper;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteBolsaDeclaratoria;

@Stateless
public class ProcessadorDiscenteBolsaDeclaratoria extends ProcessadorPessoa {
	
	@Inject
	private RelacionamentoPessoaHelper relacionamentoHelper;

	public void associarBolsa(Discente discente, DiscenteBolsaDeclaratoria discenteBolsa) throws DAOException {
		
		Date hoje = new Date();

		if (discenteBolsa.getId() == 0)
			discenteBolsa.setDtSituacaoBolsa(hoje);

		discenteBolsa.setDiscente(discente);

		if (discenteBolsa.isCancelada())
			discenteBolsa.setDtSituacaoBolsa(discenteBolsa.getDtFimBolsa());

		discenteBolsa.setDhUltimaAlteracao(hoje);
		discenteBolsa.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

		if (discenteBolsa.getRelacionamento().getId() == 0) {
			discenteBolsa.setRelacionamento(relacionamentoHelper.obterRelacionamento(
					discenteBolsa.getRelacionamento().getSuperPapel().getPessoa(), TipoPapelPessoa.TIPO_AGENCIA_FOMENTO,
					discente.getPessoa(), TipoPapelPessoa.TIPO_PAPEL_VINCULO_TRABALHO,
					TipoRelacionamentoPessoa.TIPO_BOLSA, getUsuarioLogado()));
		} else {

			PapelPessoa papelFinanciador = discenteBolsa.getRelacionamento().getSuperPapel();

			discenteBolsa.setRelacionamento(
					getDao(RelacionamentoPessoaDao.class).findByRelacinamentoPessoa(discenteBolsa.getRelacionamento().getId()));
			discenteBolsa.getRelacionamento().setSuperPapel(papelFinanciador);
			discenteBolsa.getRelacionamento().setDhUltimaAlteracao(hoje);
			discenteBolsa.getRelacionamento().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());

			servicoPessoa.ativarRelacionamento(discenteBolsa.getRelacionamento());
		}
		
		save(discenteBolsa);

	}
	
	public void removerBolsa(DiscenteBolsaDeclaratoria discenteBolsa) throws DAOException {
		
		if(discenteBolsa != null && discenteBolsa.getId() > 0)
			remove(discenteBolsa);
		
	}

}
