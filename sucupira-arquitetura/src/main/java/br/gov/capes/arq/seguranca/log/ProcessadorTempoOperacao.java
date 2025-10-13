package br.gov.capes.arq.seguranca.log;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.dao.TempoOperacaoDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.seguranca.dominio.TempoOperacao;

@Stateless
public class ProcessadorTempoOperacao {
	
	@Inject
	private TempoOperacaoDao dao;

	public void registrarTempoOperacao(String url, long idPessoa, long tempoExecucao, Date dataExecucao) {
		TempoOperacao tempo = new TempoOperacao();
		tempo.setUrl(url);
		tempo.setIdPessoa(idPessoa);
		tempo.setTempoExecucao(tempoExecucao);
		tempo.setDhExecucao(dataExecucao);
		
		try {
			dao.save(tempo);
		} catch (DAOException e) {
			e.printStackTrace();
		}
		
		
	}
}
